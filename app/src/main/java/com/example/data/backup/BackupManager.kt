package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.data.db.AccessAccountEntity
import com.example.data.db.AdmissionEntity
import com.example.data.db.AttendanceEntity
import com.example.data.db.CollegeDao
import com.example.data.db.ExamRecordEntity
import com.example.data.db.FeeRecordEntity
import com.example.data.db.NoticeEntity
import com.example.data.db.SalaryRecordEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.data.db.StudentEntity
import com.example.data.db.TeacherEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class BackupManager(private val context: Context) {

    fun savePickedPhotoToInternalStorage(uri: Uri, prefix: String): String? {
        return try {
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val dest = File(dir, "${prefix}_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportJsonString(dao: CollegeDao): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val settings = dao.getSettingsOnce() ?: SchoolSettingsEntity()
        root.put("settings", JSONObject().apply {
            put("id", settings.id)
            put("collegeName", settings.collegeName)
            put("motto", settings.motto)
            put("academicSession", settings.academicSession)
            put("contactPhone", settings.contactPhone)
            put("contactEmail", settings.contactEmail)
            put("campusAddress", settings.campusAddress)
            put("feeGrade9", settings.feeGrade9)
            put("feeGrade10", settings.feeGrade10)
            put("feeFirstYear", settings.feeFirstYear)
            put("feeSecondYear", settings.feeSecondYear)
            put("feeBscs", settings.feeBscs)
            put("autoBackupEnabled", settings.autoBackupEnabled)
            put("lastBackupAt", settings.lastBackupAt)
        })

        root.put("accounts", JSONArray().apply {
            dao.getAccessAccountsOnce().forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("roleName", a.roleName)
                    put("passwordHash", a.passwordHash)
                    put("salt", a.salt)
                    put("isEnabled", a.isEnabled)
                    put("isCustomPassword", a.isCustomPassword)
                    put("permissionsCsv", a.permissionsCsv)
                    put("updatedAt", a.updatedAt)
                })
            }
        })

        root.put("admissions", JSONArray().apply {
            dao.getAdmissionsOnce().forEach { ad ->
                put(JSONObject().apply {
                    put("id", ad.id)
                    put("applicationNo", ad.applicationNo)
                    put("studentName", ad.studentName)
                    put("dateOfBirth", ad.dateOfBirth)
                    put("gender", ad.gender)
                    put("phone", ad.phone)
                    put("email", ad.email)
                    put("address", ad.address)
                    put("guardianName", ad.guardianName)
                    put("guardianRelation", ad.guardianRelation)
                    put("guardianPhone", ad.guardianPhone)
                    put("guardianIdNumber", ad.guardianIdNumber)
                    put("targetClass", ad.targetClass)
                    put("section", ad.section)
                    put("photoPath", ad.photoPath ?: "")
                    put("status", ad.status)
                    put("remarks", ad.remarks)
                    put("generatedRegNo", ad.generatedRegNo ?: "")
                    put("appliedAt", ad.appliedAt)
                    put("reviewedAt", ad.reviewedAt ?: -1L)
                })
            }
        })

        root.put("students", JSONArray().apply {
            dao.getStudentsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("registrationNumber", s.registrationNumber)
                    put("fullName", s.fullName)
                    put("dateOfBirth", s.dateOfBirth)
                    put("gender", s.gender)
                    put("phone", s.phone)
                    put("email", s.email)
                    put("address", s.address)
                    put("guardianName", s.guardianName)
                    put("guardianRelation", s.guardianRelation)
                    put("guardianPhone", s.guardianPhone)
                    put("guardianIdNumber", s.guardianIdNumber)
                    put("currentClass", s.currentClass)
                    put("section", s.section)
                    put("photoPath", s.photoPath ?: "")
                    put("status", s.status)
                    put("scholarshipPercent", s.scholarshipPercent)
                    put("enrolledAt", s.enrolledAt)
                })
            }
        })

        root.put("teachers", JSONArray().apply {
            dao.getTeachersOnce().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("employeeCode", t.employeeCode)
                    put("fullName", t.fullName)
                    put("qualification", t.qualification)
                    put("subjects", t.subjects)
                    put("assignedClasses", t.assignedClasses)
                    put("phone", t.phone)
                    put("email", t.email)
                    put("monthlySalary", t.monthlySalary)
                    put("photoPath", t.photoPath ?: "")
                    put("status", t.status)
                    put("joinedAt", t.joinedAt)
                })
            }
        })

        root.put("attendance", JSONArray().apply {
            dao.getAttendanceOnce().forEach { att ->
                put(JSONObject().apply {
                    put("id", att.id)
                    put("personType", att.personType)
                    put("personId", att.personId)
                    put("personName", att.personName)
                    put("groupLabel", att.groupLabel)
                    put("dateIso", att.dateIso)
                    put("monthKey", att.monthKey)
                    put("status", att.status)
                    put("markedAt", att.markedAt)
                })
            }
        })

        root.put("fees", JSONArray().apply {
            dao.getFeeRecordsOnce().forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("voucherNumber", f.voucherNumber)
                    put("receiptNumber", f.receiptNumber ?: "")
                    put("studentId", f.studentId)
                    put("studentName", f.studentName)
                    put("registrationNumber", f.registrationNumber)
                    put("className", f.className)
                    put("monthLabel", f.monthLabel)
                    put("tuitionAmount", f.tuitionAmount)
                    put("extraCharges", f.extraCharges)
                    put("discountAmount", f.discountAmount)
                    put("totalPayable", f.totalPayable)
                    put("paidAmount", f.paidAmount)
                    put("status", f.status)
                    put("dueDateIso", f.dueDateIso)
                    put("paidAt", f.paidAt ?: -1L)
                    put("createdAt", f.createdAt)
                })
            }
        })

        root.put("salaries", JSONArray().apply {
            dao.getSalaryRecordsOnce().forEach { sr ->
                put(JSONObject().apply {
                    put("id", sr.id)
                    put("teacherId", sr.teacherId)
                    put("teacherName", sr.teacherName)
                    put("employeeCode", sr.employeeCode)
                    put("monthLabel", sr.monthLabel)
                    put("baseSalary", sr.baseSalary)
                    put("bonus", sr.bonus)
                    put("deduction", sr.deduction)
                    put("netPayable", sr.netPayable)
                    put("status", sr.status)
                    put("paidAt", sr.paidAt ?: -1L)
                })
            }
        })

        root.put("exams", JSONArray().apply {
            dao.getExamRecordsOnce().forEach { ex ->
                put(JSONObject().apply {
                    put("id", ex.id)
                    put("examName", ex.examName)
                    put("className", ex.className)
                    put("studentId", ex.studentId)
                    put("studentName", ex.studentName)
                    put("registrationNumber", ex.registrationNumber)
                    put("subjectMarksJson", ex.subjectMarksJson)
                    put("totalObtained", ex.totalObtained)
                    put("totalMax", ex.totalMax)
                    put("percentage", ex.percentage)
                    put("grade", ex.grade)
                    put("passed", ex.passed)
                    put("recordedAt", ex.recordedAt)
                })
            }
        })

        root.put("notices", JSONArray().apply {
            dao.getNoticesOnce().forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("message", n.message)
                    put("category", n.category)
                    put("postedByRole", n.postedByRole)
                    put("createdAt", n.createdAt)
                })
            }
        })

        root.toString(2)
    }

    suspend fun writeAutoBackupFile(dao: CollegeDao): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "auto_backup.json")
        val json = exportJsonString(dao)
        file.writeText(json, Charsets.UTF_8)
        file.absolutePath
    }

    suspend fun writeToUri(uri: Uri, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open destination file")
            Unit
        }
    }

    suspend fun readFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read selected backup file")
        }
    }

    suspend fun restoreFromJson(dao: CollegeDao, jsonStr: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonStr)
            require(root.has("accounts") && root.has("students") && root.has("settings")) {
                "Invalid backup file format"
            }

            val sObj = root.getJSONObject("settings")
            val settings = SchoolSettingsEntity(
                id = 1,
                collegeName = sObj.optString("collegeName", "THE BASICS COLLEGE"),
                motto = sObj.optString("motto", "Excellence in Knowledge & Character"),
                academicSession = sObj.optString("academicSession", "2026–2027"),
                contactPhone = sObj.optString("contactPhone", ""),
                contactEmail = sObj.optString("contactEmail", ""),
                campusAddress = sObj.optString("campusAddress", ""),
                feeGrade9 = sObj.optDouble("feeGrade9", 4500.0),
                feeGrade10 = sObj.optDouble("feeGrade10", 5000.0),
                feeFirstYear = sObj.optDouble("feeFirstYear", 6500.0),
                feeSecondYear = sObj.optDouble("feeSecondYear", 7000.0),
                feeBscs = sObj.optDouble("feeBscs", 12000.0),
                autoBackupEnabled = sObj.optBoolean("autoBackupEnabled", true),
                lastBackupAt = System.currentTimeMillis()
            )

            val accArr = root.getJSONArray("accounts")
            val accounts = List(accArr.length()) { i ->
                val o = accArr.getJSONObject(i)
                AccessAccountEntity(
                    id = o.getInt("id"),
                    roleName = o.getString("roleName"),
                    passwordHash = o.getString("passwordHash"),
                    salt = o.getString("salt"),
                    isEnabled = o.optBoolean("isEnabled", true),
                    isCustomPassword = o.optBoolean("isCustomPassword", false),
                    permissionsCsv = o.getString("permissionsCsv"),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            }

            val adArr = root.optJSONArray("admissions") ?: JSONArray()
            val admissions = List(adArr.length()) { i ->
                val o = adArr.getJSONObject(i)
                val rev = o.optLong("reviewedAt", -1L)
                AdmissionEntity(
                    id = o.optLong("id", 0),
                    applicationNo = o.getString("applicationNo"),
                    studentName = o.getString("studentName"),
                    dateOfBirth = o.optString("dateOfBirth", ""),
                    gender = o.optString("gender", "Male"),
                    phone = o.optString("phone", ""),
                    email = o.optString("email", ""),
                    address = o.optString("address", ""),
                    guardianName = o.optString("guardianName", ""),
                    guardianRelation = o.optString("guardianRelation", "Father"),
                    guardianPhone = o.optString("guardianPhone", ""),
                    guardianIdNumber = o.optString("guardianIdNumber", ""),
                    targetClass = o.getString("targetClass"),
                    section = o.optString("section", "A"),
                    photoPath = o.optString("photoPath", "").ifBlank { null },
                    status = o.optString("status", "PENDING"),
                    remarks = o.optString("remarks", ""),
                    generatedRegNo = o.optString("generatedRegNo", "").ifBlank { null },
                    appliedAt = o.optLong("appliedAt", System.currentTimeMillis()),
                    reviewedAt = if (rev > 0) rev else null
                )
            }

            val stArr = root.getJSONArray("students")
            val students = List(stArr.length()) { i ->
                val o = stArr.getJSONObject(i)
                StudentEntity(
                    id = o.optLong("id", 0),
                    registrationNumber = o.getString("registrationNumber"),
                    fullName = o.getString("fullName"),
                    dateOfBirth = o.optString("dateOfBirth", ""),
                    gender = o.optString("gender", "Male"),
                    phone = o.optString("phone", ""),
                    email = o.optString("email", ""),
                    address = o.optString("address", ""),
                    guardianName = o.optString("guardianName", ""),
                    guardianRelation = o.optString("guardianRelation", "Father"),
                    guardianPhone = o.optString("guardianPhone", ""),
                    guardianIdNumber = o.optString("guardianIdNumber", ""),
                    currentClass = o.getString("currentClass"),
                    section = o.optString("section", "A"),
                    photoPath = o.optString("photoPath", "").ifBlank { null },
                    status = o.optString("status", "ACTIVE"),
                    scholarshipPercent = o.optDouble("scholarshipPercent", 0.0),
                    enrolledAt = o.optLong("enrolledAt", System.currentTimeMillis())
                )
            }

            val tArr = root.optJSONArray("teachers") ?: JSONArray()
            val teachers = List(tArr.length()) { i ->
                val o = tArr.getJSONObject(i)
                TeacherEntity(
                    id = o.optLong("id", 0),
                    employeeCode = o.getString("employeeCode"),
                    fullName = o.getString("fullName"),
                    qualification = o.optString("qualification", ""),
                    subjects = o.optString("subjects", ""),
                    assignedClasses = o.optString("assignedClasses", ""),
                    phone = o.optString("phone", ""),
                    email = o.optString("email", ""),
                    monthlySalary = o.optDouble("monthlySalary", 0.0),
                    photoPath = o.optString("photoPath", "").ifBlank { null },
                    status = o.optString("status", "ACTIVE"),
                    joinedAt = o.optLong("joinedAt", System.currentTimeMillis())
                )
            }

            val attArr = root.optJSONArray("attendance") ?: JSONArray()
            val attendance = List(attArr.length()) { i ->
                val o = attArr.getJSONObject(i)
                AttendanceEntity(
                    id = o.optLong("id", 0),
                    personType = o.getString("personType"),
                    personId = o.getLong("personId"),
                    personName = o.getString("personName"),
                    groupLabel = o.optString("groupLabel", ""),
                    dateIso = o.getString("dateIso"),
                    monthKey = o.getString("monthKey"),
                    status = o.getString("status"),
                    markedAt = o.optLong("markedAt", System.currentTimeMillis())
                )
            }

            val fArr = root.optJSONArray("fees") ?: JSONArray()
            val fees = List(fArr.length()) { i ->
                val o = fArr.getJSONObject(i)
                val paidAt = o.optLong("paidAt", -1L)
                FeeRecordEntity(
                    id = o.optLong("id", 0),
                    voucherNumber = o.getString("voucherNumber"),
                    receiptNumber = o.optString("receiptNumber", "").ifBlank { null },
                    studentId = o.getLong("studentId"),
                    studentName = o.getString("studentName"),
                    registrationNumber = o.getString("registrationNumber"),
                    className = o.getString("className"),
                    monthLabel = o.getString("monthLabel"),
                    tuitionAmount = o.optDouble("tuitionAmount", 0.0),
                    extraCharges = o.optDouble("extraCharges", 0.0),
                    discountAmount = o.optDouble("discountAmount", 0.0),
                    totalPayable = o.optDouble("totalPayable", 0.0),
                    paidAmount = o.optDouble("paidAmount", 0.0),
                    status = o.optString("status", "PENDING"),
                    dueDateIso = o.optString("dueDateIso", ""),
                    paidAt = if (paidAt > 0) paidAt else null,
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            val salArr = root.optJSONArray("salaries") ?: JSONArray()
            val salaries = List(salArr.length()) { i ->
                val o = salArr.getJSONObject(i)
                val paidAt = o.optLong("paidAt", -1L)
                SalaryRecordEntity(
                    id = o.optLong("id", 0),
                    teacherId = o.getLong("teacherId"),
                    teacherName = o.getString("teacherName"),
                    employeeCode = o.getString("employeeCode"),
                    monthLabel = o.getString("monthLabel"),
                    baseSalary = o.optDouble("baseSalary", 0.0),
                    bonus = o.optDouble("bonus", 0.0),
                    deduction = o.optDouble("deduction", 0.0),
                    netPayable = o.optDouble("netPayable", 0.0),
                    status = o.optString("status", "PENDING"),
                    paidAt = if (paidAt > 0) paidAt else null
                )
            }

            val exArr = root.optJSONArray("exams") ?: JSONArray()
            val exams = List(exArr.length()) { i ->
                val o = exArr.getJSONObject(i)
                ExamRecordEntity(
                    id = o.optLong("id", 0),
                    examName = o.getString("examName"),
                    className = o.getString("className"),
                    studentId = o.getLong("studentId"),
                    studentName = o.getString("studentName"),
                    registrationNumber = o.getString("registrationNumber"),
                    subjectMarksJson = o.getString("subjectMarksJson"),
                    totalObtained = o.optDouble("totalObtained", 0.0),
                    totalMax = o.optDouble("totalMax", 100.0),
                    percentage = o.optDouble("percentage", 0.0),
                    grade = o.optString("grade", "F"),
                    passed = o.optBoolean("passed", false),
                    recordedAt = o.optLong("recordedAt", System.currentTimeMillis())
                )
            }

            val nArr = root.optJSONArray("notices") ?: JSONArray()
            val notices = List(nArr.length()) { i ->
                val o = nArr.getJSONObject(i)
                NoticeEntity(
                    id = o.optLong("id", 0),
                    title = o.getString("title"),
                    message = o.getString("message"),
                    category = o.optString("category", "GENERAL"),
                    postedByRole = o.optString("postedByRole", "Admin"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            dao.restoreFullSnapshot(
                accounts = accounts,
                settings = settings,
                admissions = admissions,
                students = students,
                teachers = teachers,
                attendance = attendance,
                fees = fees,
                salaries = salaries,
                exams = exams,
                notices = notices
            )
            "Restored ${students.size} students, ${teachers.size} teachers, ${fees.size} fee records"
        }
    }

    fun getAutoBackupFile(): File? {
        val file = File(context.filesDir, "backups/auto_backup.json")
        return if (file.exists()) file else null
    }
}
