package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CollegeDao {
    // Access Accounts
    @Query("SELECT * FROM access_accounts ORDER BY id ASC")
    fun observeAccessAccounts(): Flow<List<AccessAccountEntity>>

    @Query("SELECT * FROM access_accounts ORDER BY id ASC")
    suspend fun getAccessAccountsOnce(): List<AccessAccountEntity>

    @Query("SELECT COUNT(*) FROM access_accounts")
    suspend fun getAccountCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccounts(accounts: List<AccessAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccessAccountEntity)

    // School Settings
    @Query("SELECT * FROM school_settings WHERE id = 1")
    fun observeSettings(): Flow<SchoolSettingsEntity?>

    @Query("SELECT * FROM school_settings WHERE id = 1")
    suspend fun getSettingsOnce(): SchoolSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: SchoolSettingsEntity)

    // Admissions
    @Query("SELECT * FROM admissions ORDER BY appliedAt DESC")
    fun observeAdmissions(): Flow<List<AdmissionEntity>>

    @Query("SELECT * FROM admissions ORDER BY appliedAt DESC")
    suspend fun getAdmissionsOnce(): List<AdmissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmission(admission: AdmissionEntity): Long

    @Update
    suspend fun updateAdmission(admission: AdmissionEntity)

    @Delete
    suspend fun deleteAdmission(admission: AdmissionEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY currentClass ASC, fullName ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY id ASC")
    suspend fun getStudentsOnce(): List<StudentEntity>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getTotalStudentCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY fullName ASC")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers ORDER BY id ASC")
    suspend fun getTeachersOnce(): List<TeacherEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY dateIso DESC, markedAt DESC")
    fun observeAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY id ASC")
    suspend fun getAttendanceOnce(): List<AttendanceEntity>

    @Query("DELETE FROM attendance WHERE personType = :personType AND personId = :personId AND dateIso = :dateIso")
    suspend fun deleteAttendanceForPersonDate(personType: String, personId: Long, dateIso: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceEntity): Long

    @Transaction
    suspend fun saveDailyAttendanceBatch(records: List<AttendanceEntity>) {
        records.forEach { rec ->
            deleteAttendanceForPersonDate(rec.personType, rec.personId, rec.dateIso)
            insertAttendance(rec)
        }
    }

    // Fees
    @Query("SELECT * FROM fee_records ORDER BY createdAt DESC")
    fun observeFeeRecords(): Flow<List<FeeRecordEntity>>

    @Query("SELECT * FROM fee_records ORDER BY id ASC")
    suspend fun getFeeRecordsOnce(): List<FeeRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeRecord(record: FeeRecordEntity): Long

    @Update
    suspend fun updateFeeRecord(record: FeeRecordEntity)

    @Delete
    suspend fun deleteFeeRecord(record: FeeRecordEntity)

    // Salaries
    @Query("SELECT * FROM salary_records ORDER BY id DESC")
    fun observeSalaryRecords(): Flow<List<SalaryRecordEntity>>

    @Query("SELECT * FROM salary_records ORDER BY id ASC")
    suspend fun getSalaryRecordsOnce(): List<SalaryRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryRecord(record: SalaryRecordEntity): Long

    @Update
    suspend fun updateSalaryRecord(record: SalaryRecordEntity)

    // Exams
    @Query("SELECT * FROM exam_records ORDER BY recordedAt DESC")
    fun observeExamRecords(): Flow<List<ExamRecordEntity>>

    @Query("SELECT * FROM exam_records ORDER BY id ASC")
    suspend fun getExamRecordsOnce(): List<ExamRecordEntity>

    @Query("DELETE FROM exam_records WHERE examName = :examName AND studentId = :studentId")
    suspend fun deleteExamForStudent(examName: String, studentId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamRecord(record: ExamRecordEntity): Long

    @Transaction
    suspend fun saveOrReplaceExamRecord(record: ExamRecordEntity) {
        deleteExamForStudent(record.examName, record.studentId)
        insertExamRecord(record)
    }

    // Notices
    @Query("SELECT * FROM notices ORDER BY createdAt DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices ORDER BY id ASC")
    suspend fun getNoticesOnce(): List<NoticeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity): Long

    @Delete
    suspend fun deleteNotice(notice: NoticeEntity)

    // Backup Logs
    @Query("SELECT * FROM backup_logs ORDER BY createdAt DESC LIMIT 30")
    fun observeBackupLogs(): Flow<List<BackupLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackupLog(log: BackupLogEntity): Long

    // Clear and Restore Helpers
    @Query("DELETE FROM access_accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM school_settings")
    suspend fun clearSettings()

    @Query("DELETE FROM admissions")
    suspend fun clearAdmissions()

    @Query("DELETE FROM students")
    suspend fun clearStudents()

    @Query("DELETE FROM teachers")
    suspend fun clearTeachers()

    @Query("DELETE FROM attendance")
    suspend fun clearAttendance()

    @Query("DELETE FROM fee_records")
    suspend fun clearFeeRecords()

    @Query("DELETE FROM salary_records")
    suspend fun clearSalaryRecords()

    @Query("DELETE FROM exam_records")
    suspend fun clearExamRecords()

    @Query("DELETE FROM notices")
    suspend fun clearNotices()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmissions(list: List<AdmissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(list: List<StudentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(list: List<TeacherEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(list: List<AttendanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeRecords(list: List<FeeRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryRecords(list: List<SalaryRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamRecords(list: List<ExamRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(list: List<NoticeEntity>)

    @Transaction
    suspend fun restoreFullSnapshot(
        accounts: List<AccessAccountEntity>,
        settings: SchoolSettingsEntity,
        admissions: List<AdmissionEntity>,
        students: List<StudentEntity>,
        teachers: List<TeacherEntity>,
        attendance: List<AttendanceEntity>,
        fees: List<FeeRecordEntity>,
        salaries: List<SalaryRecordEntity>,
        exams: List<ExamRecordEntity>,
        notices: List<NoticeEntity>
    ) {
        clearAccounts()
        clearSettings()
        clearAdmissions()
        clearStudents()
        clearTeachers()
        clearAttendance()
        clearFeeRecords()
        clearSalaryRecords()
        clearExamRecords()
        clearNotices()

        upsertAccounts(accounts)
        upsertSettings(settings)
        insertAdmissions(admissions)
        insertStudents(students)
        insertTeachers(teachers)
        insertAttendances(attendance)
        insertFeeRecords(fees)
        insertSalaryRecords(salaries)
        insertExamRecords(exams)
        insertNotices(notices)
    }
}
