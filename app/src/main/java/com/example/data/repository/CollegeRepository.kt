package com.example.data.repository

import android.net.Uri
import com.example.data.backup.BackupManager
import com.example.data.db.AccessAccountEntity
import com.example.data.db.AdmissionEntity
import com.example.data.db.AttendanceEntity
import com.example.data.db.BackupLogEntity
import com.example.data.db.ClassCatalog
import com.example.data.db.CollegeDao
import com.example.data.db.ExamRecordEntity
import com.example.data.db.FeeRecordEntity
import com.example.data.db.GradeCalculator
import com.example.data.db.NoticeEntity
import com.example.data.db.SalaryRecordEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.data.db.SeedData
import com.example.data.db.StudentEntity
import com.example.data.db.SubjectMark
import com.example.data.db.TeacherEntity
import com.example.security.AppModule
import com.example.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CollegeRepository(
    private val dao: CollegeDao,
    private val backupManager: BackupManager
) {
    val accounts: Flow<List<AccessAccountEntity>> = dao.observeAccessAccounts()
    val settings: Flow<SchoolSettingsEntity> = dao.observeSettings().map { it ?: SchoolSettingsEntity() }
    val admissions: Flow<List<AdmissionEntity>> = dao.observeAdmissions()
    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val teachers: Flow<List<TeacherEntity>> = dao.observeTeachers()
    val attendance: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val feeRecords: Flow<List<FeeRecordEntity>> = dao.observeFeeRecords()
    val salaryRecords: Flow<List<SalaryRecordEntity>> = dao.observeSalaryRecords()
    val examRecords: Flow<List<ExamRecordEntity>> = dao.observeExamRecords()
    val notices: Flow<List<NoticeEntity>> = dao.observeNotices()
    val backupLogs: Flow<List<BackupLogEntity>> = dao.observeBackupLogs()

    suspend fun ensureInitialized() {
        SeedData.seedIfEmpty(dao)
    }

    suspend fun authenticatePassword(password: String): AccessAccountEntity? {
        ensureInitialized()
        val trimmed = password.trim()
        if (trimmed.isEmpty()) return null
        val list = dao.getAccessAccountsOnce()
        return list.firstOrNull { account ->
            account.isEnabled && SecurityUtils.verifyPassword(trimmed, account.salt, account.passwordHash)
        }
    }

    suspend fun updateAccountPassword(slotId: Int, newPassword: String): Result<Unit> = runCatching {
        require(newPassword.isNotBlank()) { "Password cannot be blank" }
        val accounts = dao.getAccessAccountsOnce()
        val target = accounts.firstOrNull { it.id == slotId } ?: error("Account not found")
        // Ensure no duplicate password collides with another account
        val duplicate = accounts.any { it.id != slotId && SecurityUtils.verifyPassword(newPassword.trim(), it.salt, it.passwordHash) }
        require(!duplicate) { "This password is already assigned to another access level" }

        val newSalt = SecurityUtils.generateSalt()
        val updated = target.copy(
            passwordHash = SecurityUtils.hashPassword(newPassword.trim(), newSalt),
            salt = newSalt,
            isCustomPassword = newPassword.trim() != SecurityUtils.defaultPasswordForSlot(slotId),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertAccount(updated)
        maybeAutoBackup("Password updated for Slot $slotId")
    }

    suspend fun resetAccountPasswordToDefault(slotId: Int): Result<Unit> = runCatching {
        val defaultPwd = SecurityUtils.defaultPasswordForSlot(slotId)
        val accounts = dao.getAccessAccountsOnce()
        val duplicate = accounts.any { it.id != slotId && SecurityUtils.verifyPassword(defaultPwd, it.salt, it.passwordHash) }
        require(!duplicate) { "Default password collides with another slot; change that slot first" }
        val target = accounts.firstOrNull { it.id == slotId } ?: error("Account not found")
        val newSalt = SecurityUtils.generateSalt()
        dao.upsertAccount(
            target.copy(
                passwordHash = SecurityUtils.hashPassword(defaultPwd, newSalt),
                salt = newSalt,
                isCustomPassword = false,
                updatedAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Password reset for Slot $slotId")
    }

    suspend fun updateAccountPermissions(
        slotId: Int,
        roleName: String,
        isEnabled: Boolean,
        modules: Set<AppModule>
    ) {
        val target = dao.getAccessAccountsOnce().firstOrNull { it.id == slotId } ?: return
        val safeModules = if (slotId == 1) AppModule.entries.toSet() else modules + AppModule.DASHBOARD
        val safeEnabled = if (slotId == 1) true else isEnabled
        dao.upsertAccount(
            target.copy(
                roleName = roleName.ifBlank { target.roleName },
                isEnabled = safeEnabled,
                permissionsCsv = SecurityUtils.encodePermissions(safeModules),
                updatedAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Permissions updated for ${target.roleName}")
    }

    suspend fun saveSettings(updated: SchoolSettingsEntity) {
        dao.upsertSettings(updated)
        maybeAutoBackup("School settings updated")
    }

    fun persistPhoto(uri: Uri, prefix: String): String? =
        backupManager.savePickedPhotoToInternalStorage(uri, prefix)

    // Admissions
    suspend fun submitAdmission(
        studentName: String,
        dob: String,
        gender: String,
        phone: String,
        email: String,
        address: String,
        guardianName: String,
        guardianRelation: String,
        guardianPhone: String,
        guardianId: String,
        targetClass: String,
        section: String,
        photoPath: String?
    ): String {
        val existing = dao.getAdmissionsOnce()
        val nextNum = 101 + existing.size
        val appNo = "ADM-2026-%04d".format(nextNum)
        dao.insertAdmission(
            AdmissionEntity(
                applicationNo = appNo,
                studentName = studentName.trim(),
                dateOfBirth = dob.trim(),
                gender = gender,
                phone = phone.trim(),
                email = email.trim(),
                address = address.trim(),
                guardianName = guardianName.trim(),
                guardianRelation = guardianRelation,
                guardianPhone = guardianPhone.trim(),
                guardianIdNumber = guardianId.trim(),
                targetClass = targetClass,
                section = section,
                photoPath = photoPath,
                status = "PENDING"
            )
        )
        maybeAutoBackup("New admission $appNo submitted")
        return appNo
    }

    suspend fun approveAdmission(admission: AdmissionEntity, scholarshipPercent: Double = 0.0): String {
        val allStudents = dao.getStudentsOnce()
        val regNo = "TBC-2026-%04d".format(allStudents.size + 1)
        val studentId = dao.insertStudent(
            StudentEntity(
                registrationNumber = regNo,
                fullName = admission.studentName,
                dateOfBirth = admission.dateOfBirth,
                gender = admission.gender,
                phone = admission.phone,
                email = admission.email,
                address = admission.address,
                guardianName = admission.guardianName,
                guardianRelation = admission.guardianRelation,
                guardianPhone = admission.guardianPhone,
                guardianIdNumber = admission.guardianIdNumber,
                currentClass = admission.targetClass,
                section = admission.section,
                photoPath = admission.photoPath,
                status = "ACTIVE",
                scholarshipPercent = scholarshipPercent
            )
        )

        dao.updateAdmission(
            admission.copy(
                status = "APPROVED",
                generatedRegNo = regNo,
                remarks = "Approved & assigned Reg# $regNo",
                reviewedAt = System.currentTimeMillis()
            )
        )

        val settings = dao.getSettingsOnce() ?: SchoolSettingsEntity()
        val tuition = settings.feeForClass(admission.targetClass)
        val discount = tuition * (scholarshipPercent / 100.0)
        val admissionFee = 2000.0
        val total = (tuition + admissionFee - discount).coerceAtLeast(0.0)
        val monthLabel = SimpleDateFormat("MMM yyyy", Locale.US).format(Date())
        val dueIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 86400000L * 7))
        val voucherCount = dao.getFeeRecordsOnce().size + 1

        dao.insertFeeRecord(
            FeeRecordEntity(
                voucherNumber = "VCH-2026-%04d".format(2000 + voucherCount),
                studentId = studentId,
                studentName = admission.studentName,
                registrationNumber = regNo,
                className = admission.targetClass,
                monthLabel = "$monthLabel (Admission)",
                tuitionAmount = tuition,
                extraCharges = admissionFee,
                discountAmount = discount,
                totalPayable = total,
                paidAmount = 0.0,
                status = "PENDING",
                dueDateIso = dueIso
            )
        )
        maybeAutoBackup("Admission approved ($regNo)")
        return regNo
    }

    suspend fun rejectAdmission(admission: AdmissionEntity, remarks: String) {
        dao.updateAdmission(
            admission.copy(
                status = "REJECTED",
                remarks = remarks.ifBlank { "Application declined by administration" },
                reviewedAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Admission ${admission.applicationNo} rejected")
    }

    // Students
    suspend fun addOrUpdateStudent(student: StudentEntity) {
        if (student.id == 0L) {
            val count = dao.getTotalStudentCount() + 1
            val reg = student.registrationNumber.ifBlank { "TBC-2026-%04d".format(count) }
            dao.insertStudent(student.copy(registrationNumber = reg))
        } else {
            dao.updateStudent(student)
        }
        maybeAutoBackup("Student ${student.fullName} saved")
    }

    suspend fun promoteStudent(student: StudentEntity): String {
        val next = ClassCatalog.nextClass(student.currentClass)
        return if (next != null) {
            dao.updateStudent(student.copy(currentClass = next, status = "ACTIVE"))
            maybeAutoBackup("Promoted ${student.fullName} to $next")
            "Promoted to $next"
        } else {
            dao.updateStudent(student.copy(status = "GRADUATED"))
            maybeAutoBackup("Graduated ${student.fullName}")
            "Marked as Graduated"
        }
    }

    suspend fun transferStudent(student: StudentEntity) {
        dao.updateStudent(student.copy(status = "TRANSFERRED"))
        maybeAutoBackup("Transferred ${student.fullName}")
    }

    // Teachers
    suspend fun addOrUpdateTeacher(teacher: TeacherEntity) {
        if (teacher.id == 0L) {
            val count = dao.getTeachersOnce().size + 101
            val code = teacher.employeeCode.ifBlank { "FAC-$count" }
            dao.insertTeacher(teacher.copy(employeeCode = code))
        } else {
            dao.updateTeacher(teacher)
        }
        maybeAutoBackup("Teacher ${teacher.fullName} saved")
    }

    suspend fun payTeacherSalary(
        teacher: TeacherEntity,
        monthLabel: String,
        bonus: Double,
        deduction: Double
    ) {
        val net = (teacher.monthlySalary + bonus - deduction).coerceAtLeast(0.0)
        dao.insertSalaryRecord(
            SalaryRecordEntity(
                teacherId = teacher.id,
                teacherName = teacher.fullName,
                employeeCode = teacher.employeeCode,
                monthLabel = monthLabel,
                baseSalary = teacher.monthlySalary,
                bonus = bonus,
                deduction = deduction,
                netPayable = net,
                status = "PAID",
                paidAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Salary paid to ${teacher.fullName}")
    }

    // Attendance
    suspend fun saveAttendanceBatch(records: List<AttendanceEntity>) {
        dao.saveDailyAttendanceBatch(records)
        maybeAutoBackup("Saved ${records.size} attendance records")
    }

    // Fees
    suspend fun createFeeVoucher(
        student: StudentEntity,
        monthLabel: String,
        tuitionAmount: Double,
        extraCharges: Double,
        discountAmount: Double,
        dueDateIso: String
    ) {
        val total = (tuitionAmount + extraCharges - discountAmount).coerceAtLeast(0.0)
        val count = dao.getFeeRecordsOnce().size + 1
        dao.insertFeeRecord(
            FeeRecordEntity(
                voucherNumber = "VCH-2026-%04d".format(2000 + count),
                studentId = student.id,
                studentName = student.fullName,
                registrationNumber = student.registrationNumber,
                className = student.currentClass,
                monthLabel = monthLabel,
                tuitionAmount = tuitionAmount,
                extraCharges = extraCharges,
                discountAmount = discountAmount,
                totalPayable = total,
                paidAmount = 0.0,
                status = "PENDING",
                dueDateIso = dueDateIso
            )
        )
        maybeAutoBackup("Fee voucher created for ${student.fullName}")
    }

    suspend fun submitFeePayment(record: FeeRecordEntity, paymentAmount: Double) {
        val newPaid = (record.paidAmount + paymentAmount).coerceAtMost(record.totalPayable)
        val newStatus = when {
            newPaid >= record.totalPayable - 0.01 -> "PAID"
            newPaid > 0.0 -> "PARTIAL"
            else -> "PENDING"
        }
        val receipt = record.receiptNumber ?: "RCP-2026-${1000 + dao.getFeeRecordsOnce().size + 1}"
        dao.updateFeeRecord(
            record.copy(
                paidAmount = newPaid,
                status = newStatus,
                receiptNumber = receipt,
                paidAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Fee payment recorded (${record.voucherNumber})")
    }

    // Exams
    suspend fun saveExamMarks(
        examName: String,
        student: StudentEntity,
        marks: List<SubjectMark>
    ) {
        val obtained = marks.sumOf { it.obtained }
        val max = marks.sumOf { it.maxMarks }.coerceAtLeast(1.0)
        val pct = (obtained / max) * 100.0
        val (grade, passed) = GradeCalculator.calculateGrade(pct)
        dao.saveOrReplaceExamRecord(
            ExamRecordEntity(
                examName = examName.trim(),
                className = student.currentClass,
                studentId = student.id,
                studentName = student.fullName,
                registrationNumber = student.registrationNumber,
                subjectMarksJson = GradeCalculator.encodeSubjectMarks(marks),
                totalObtained = obtained,
                totalMax = max,
                percentage = pct,
                grade = grade,
                passed = passed,
                recordedAt = System.currentTimeMillis()
            )
        )
        maybeAutoBackup("Exam marks saved for ${student.fullName}")
    }

    // Notices
    suspend fun addNotice(title: String, message: String, category: String, postedBy: String) {
        dao.insertNotice(
            NoticeEntity(
                title = title.trim(),
                message = message.trim(),
                category = category,
                postedByRole = postedBy
            )
        )
        maybeAutoBackup("Notice posted: $title")
    }

    suspend fun deleteNotice(notice: NoticeEntity) {
        dao.deleteNotice(notice)
    }

    // Backups
    private suspend fun maybeAutoBackup(reason: String) {
        val s = dao.getSettingsOnce() ?: SchoolSettingsEntity()
        if (!s.autoBackupEnabled) return
        val path = backupManager.writeAutoBackupFile(dao)
        val now = System.currentTimeMillis()
        dao.upsertSettings(s.copy(lastBackupAt = now))
        dao.insertBackupLog(
            BackupLogEntity(
                type = "AUTO",
                summary = reason,
                filePath = path,
                createdAt = now
            )
        )
    }

    suspend fun runManualBackup(): String {
        val path = backupManager.writeAutoBackupFile(dao)
        val now = System.currentTimeMillis()
        val s = dao.getSettingsOnce() ?: SchoolSettingsEntity()
        dao.upsertSettings(s.copy(lastBackupAt = now))
        dao.insertBackupLog(
            BackupLogEntity(
                type = "AUTO",
                summary = "Manual snapshot saved locally",
                filePath = path,
                createdAt = now
            )
        )
        return path
    }

    suspend fun exportBackupToUri(uri: Uri): Result<Unit> {
        val json = backupManager.exportJsonString(dao)
        return backupManager.writeToUri(uri, json).onSuccess {
            dao.insertBackupLog(
                BackupLogEntity(
                    type = "EXPORT",
                    summary = "Full database exported to user storage",
                    filePath = uri.toString()
                )
            )
        }
    }

    suspend fun restoreBackupFromUri(uri: Uri): Result<String> {
        val jsonRes = backupManager.readFromUri(uri)
        if (jsonRes.isFailure) return Result.failure(jsonRes.exceptionOrNull() ?: Exception("Read failed"))
        val res = backupManager.restoreFromJson(dao, jsonRes.getOrThrow())
        res.onSuccess { summary ->
            dao.insertBackupLog(
                BackupLogEntity(
                    type = "RESTORE",
                    summary = summary,
                    filePath = uri.toString()
                )
            )
        }
        return res
    }
}
