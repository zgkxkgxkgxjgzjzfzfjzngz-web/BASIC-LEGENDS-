package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.AccessAccountEntity
import com.example.data.db.AdmissionEntity
import com.example.data.db.AttendanceEntity
import com.example.data.db.BackupLogEntity
import com.example.data.db.ExamRecordEntity
import com.example.data.db.FeeRecordEntity
import com.example.data.db.NoticeEntity
import com.example.data.db.SalaryRecordEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.data.db.StudentEntity
import com.example.data.db.SubjectMark
import com.example.data.db.TeacherEntity
import com.example.data.repository.CollegeRepository
import com.example.security.AppModule
import com.example.security.SecurityUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DashboardMetrics(
    val totalActiveStudents: Int = 0,
    val totalActiveTeachers: Int = 0,
    val todayStudentPresent: Int = 0,
    val todayStudentTotal: Int = 0,
    val todayTeacherPresent: Int = 0,
    val todayTeacherTotal: Int = 0,
    val totalFeeCollected: Double = 0.0,
    val totalPendingFees: Double = 0.0,
    val pendingAdmissions: Int = 0,
    val classCounts: List<Pair<String, Int>> = emptyList(),
    val feeStatusTotals: Triple<Double, Double, Double> = Triple(0.0, 0.0, 0.0) // Paid, Partial, Pending
)

class CollegeViewModel(private val repository: CollegeRepository) : ViewModel() {

    private val _splashFinished = MutableStateFlow(false)
    val splashFinished: StateFlow<Boolean> = _splashFinished.asStateFlow()

    private val _activeAccount = MutableStateFlow<AccessAccountEntity?>(null)
    val activeAccount: StateFlow<AccessAccountEntity?> = _activeAccount.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    val accounts: StateFlow<List<AccessAccountEntity>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<SchoolSettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SchoolSettingsEntity())

    val admissions: StateFlow<List<AdmissionEntity>> = repository.admissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val students: StateFlow<List<StudentEntity>> = repository.students
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val teachers: StateFlow<List<TeacherEntity>> = repository.teachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val attendance: StateFlow<List<AttendanceEntity>> = repository.attendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val feeRecords: StateFlow<List<FeeRecordEntity>> = repository.feeRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val salaryRecords: StateFlow<List<SalaryRecordEntity>> = repository.salaryRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val examRecords: StateFlow<List<ExamRecordEntity>> = repository.examRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notices: StateFlow<List<NoticeEntity>> = repository.notices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val backupLogs: StateFlow<List<BackupLogEntity>> = repository.backupLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        students,
        teachers,
        attendance,
        feeRecords,
        admissions
    ) { studentList, teacherList, attList, feeList, admList ->
        val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val activeStudents = studentList.filter { it.status == "ACTIVE" }
        val activeTeachers = teacherList.filter { it.status == "ACTIVE" }

        val todayStudentAtt = attList.filter { it.personType == "STUDENT" && it.dateIso == todayIso }
        val todayTeacherAtt = attList.filter { it.personType == "TEACHER" && it.dateIso == todayIso }

        val collected = feeList.sumOf { it.paidAmount }
        val pending = feeList.sumOf { (it.totalPayable - it.paidAmount).coerceAtLeast(0.0) }

        val paidFull = feeList.filter { it.status == "PAID" }.sumOf { it.paidAmount }
        val paidPartial = feeList.filter { it.status == "PARTIAL" }.sumOf { it.paidAmount }
        val pendingOnly = feeList.sumOf { (it.totalPayable - it.paidAmount).coerceAtLeast(0.0) }

        val classBreakdown = activeStudents
            .groupBy { it.currentClass }
            .map { (cls, list) -> cls to list.size }

        DashboardMetrics(
            totalActiveStudents = activeStudents.size,
            totalActiveTeachers = activeTeachers.size,
            todayStudentPresent = todayStudentAtt.count { it.status == "PRESENT" },
            todayStudentTotal = todayStudentAtt.size.coerceAtLeast(activeStudents.size),
            todayTeacherPresent = todayTeacherAtt.count { it.status == "PRESENT" },
            todayTeacherTotal = todayTeacherAtt.size.coerceAtLeast(activeTeachers.size),
            totalFeeCollected = collected,
            totalPendingFees = pending,
            pendingAdmissions = admList.count { it.status == "PENDING" },
            classCounts = classBreakdown,
            feeStatusTotals = Triple(paidFull, paidPartial, pendingOnly)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DashboardMetrics())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        // Keep activeAccount synchronized if Admin updates permissions while logged in
        viewModelScope.launch {
            accounts.collect { list ->
                val current = _activeAccount.value
                if (current != null) {
                    val refreshed = list.firstOrNull { it.id == current.id }
                    if (refreshed != null && refreshed.isEnabled) {
                        _activeAccount.value = refreshed
                    } else if (refreshed != null && !refreshed.isEnabled) {
                        _activeAccount.value = null
                    }
                }
            }
        }
    }

    fun markSplashFinished() {
        _splashFinished.value = true
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun loginWithPassword(password: String) {
        if (_isAuthenticating.value) return
        viewModelScope.launch {
            _isAuthenticating.value = true
            _loginError.value = null
            val account = repository.authenticatePassword(password)
            if (account != null) {
                _activeAccount.value = account
            } else {
                _loginError.value = "Invalid or disabled access password. Please try again."
            }
            _isAuthenticating.value = false
        }
    }

    fun logout() {
        _activeAccount.value = null
        _loginError.value = null
    }

    fun permittedModules(): List<AppModule> {
        val acc = _activeAccount.value ?: return emptyList()
        val set = SecurityUtils.parsePermissions(acc.permissionsCsv)
        return AppModule.entries.filter { it in set }
    }

    fun hasPermission(module: AppModule): Boolean {
        val acc = _activeAccount.value ?: return false
        return module in SecurityUtils.parsePermissions(acc.permissionsCsv)
    }

    fun persistPhoto(uri: Uri, prefix: String): String? =
        repository.persistPhoto(uri, prefix)

    // Admissions
    fun submitAdmission(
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
    ) {
        viewModelScope.launch {
            val appNo = repository.submitAdmission(
                studentName, dob, gender, phone, email, address,
                guardianName, guardianRelation, guardianPhone, guardianId,
                targetClass, section, photoPath
            )
            _snackbarMessage.tryEmit("Admission submitted: $appNo")
        }
    }

    fun approveAdmission(admission: AdmissionEntity, scholarshipPercent: Double) {
        viewModelScope.launch {
            val regNo = repository.approveAdmission(admission, scholarshipPercent)
            _snackbarMessage.tryEmit("Approved! Assigned Registration No: $regNo")
        }
    }

    fun rejectAdmission(admission: AdmissionEntity, remarks: String) {
        viewModelScope.launch {
            repository.rejectAdmission(admission, remarks)
            _snackbarMessage.tryEmit("Application ${admission.applicationNo} rejected")
        }
    }

    // Students
    fun saveStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.addOrUpdateStudent(student)
            _snackbarMessage.tryEmit("Student record saved for ${student.fullName}")
        }
    }

    fun promoteStudent(student: StudentEntity) {
        viewModelScope.launch {
            val msg = repository.promoteStudent(student)
            _snackbarMessage.tryEmit("${student.fullName}: $msg")
        }
    }

    fun transferStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.transferStudent(student)
            _snackbarMessage.tryEmit("${student.fullName} marked as Transferred")
        }
    }

    // Teachers
    fun saveTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.addOrUpdateTeacher(teacher)
            _snackbarMessage.tryEmit("Faculty profile saved for ${teacher.fullName}")
        }
    }

    fun paySalary(teacher: TeacherEntity, monthLabel: String, bonus: Double, deduction: Double) {
        viewModelScope.launch {
            repository.payTeacherSalary(teacher, monthLabel, bonus, deduction)
            _snackbarMessage.tryEmit("Salary processed for ${teacher.fullName}")
        }
    }

    // Attendance
    fun saveDailyAttendance(records: List<AttendanceEntity>) {
        viewModelScope.launch {
            repository.saveAttendanceBatch(records)
            _snackbarMessage.tryEmit("Saved attendance for ${records.size} entries")
        }
    }

    // Fees
    fun createFeeVoucher(
        student: StudentEntity,
        monthLabel: String,
        tuitionAmount: Double,
        extraCharges: Double,
        discountAmount: Double,
        dueDateIso: String
    ) {
        viewModelScope.launch {
            repository.createFeeVoucher(student, monthLabel, tuitionAmount, extraCharges, discountAmount, dueDateIso)
            _snackbarMessage.tryEmit("Fee voucher generated for ${student.fullName}")
        }
    }

    fun submitFeePayment(record: FeeRecordEntity, amount: Double) {
        viewModelScope.launch {
            repository.submitFeePayment(record, amount)
            _snackbarMessage.tryEmit("Payment recorded for ${record.studentName}")
        }
    }

    // Exams
    fun saveExamMarks(examName: String, student: StudentEntity, marks: List<SubjectMark>) {
        viewModelScope.launch {
            repository.saveExamMarks(examName, student, marks)
            _snackbarMessage.tryEmit("Report card updated for ${student.fullName}")
        }
    }

    // Notices
    fun addNotice(title: String, message: String, category: String) {
        val role = _activeAccount.value?.roleName ?: "Administrator"
        viewModelScope.launch {
            repository.addNotice(title, message, category, role)
            _snackbarMessage.tryEmit("Notice published")
        }
    }

    fun deleteNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
            _snackbarMessage.tryEmit("Notice removed")
        }
    }

    // Admin Control & Security
    fun updateAccountPassword(slotId: Int, newPassword: String) {
        viewModelScope.launch {
            val res = repository.updateAccountPassword(slotId, newPassword)
            res.onSuccess {
                _snackbarMessage.tryEmit("Password updated securely for Access Slot $slotId")
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.message ?: "Failed to update password")
            }
        }
    }

    fun resetAccountPassword(slotId: Int) {
        viewModelScope.launch {
            val res = repository.resetAccountPasswordToDefault(slotId)
            res.onSuccess {
                _snackbarMessage.tryEmit("Password reset for Access Slot $slotId")
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.message ?: "Failed to reset password")
            }
        }
    }

    fun updateAccountPermissions(
        slotId: Int,
        roleName: String,
        isEnabled: Boolean,
        modules: Set<AppModule>
    ) {
        viewModelScope.launch {
            repository.updateAccountPermissions(slotId, roleName, isEnabled, modules)
            _snackbarMessage.tryEmit("Permissions updated for $roleName")
        }
    }

    fun saveSettings(updated: SchoolSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(updated)
            _snackbarMessage.tryEmit("School settings saved")
        }
    }

    fun runManualBackup() {
        viewModelScope.launch {
            repository.runManualBackup()
            _snackbarMessage.tryEmit("Backup snapshot saved successfully")
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            repository.exportBackupToUri(uri)
                .onSuccess { _snackbarMessage.tryEmit("Database backup exported") }
                .onFailure { _snackbarMessage.tryEmit(it.message ?: "Export failed") }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            repository.restoreBackupFromUri(uri)
                .onSuccess { summary -> _snackbarMessage.tryEmit(summary) }
                .onFailure { _snackbarMessage.tryEmit(it.message ?: "Restore failed") }
        }
    }

    class Factory(private val repository: CollegeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CollegeViewModel(repository) as T
        }
    }
}
