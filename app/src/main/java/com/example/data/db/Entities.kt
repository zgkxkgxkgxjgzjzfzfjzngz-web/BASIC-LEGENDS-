package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

object ClassCatalog {
    val classes = listOf(
        "Grade 9",
        "Grade 10",
        "1st Year (FSc)",
        "2nd Year (ICS)",
        "BS Computer Science"
    )
    val sections = listOf("A", "B", "C")
    val defaultSubjectsByClass = mapOf(
        "Grade 9" to listOf("Mathematics", "Physics", "Chemistry", "English", "Computer Science"),
        "Grade 10" to listOf("Mathematics", "Physics", "Chemistry", "English", "Computer Science"),
        "1st Year (FSc)" to listOf("Mathematics", "Physics", "Chemistry", "English", "Urdu"),
        "2nd Year (ICS)" to listOf("Mathematics", "Physics", "Computer Science", "English", "Pakistan Studies"),
        "BS Computer Science" to listOf("Data Structures", "Operating Systems", "Database Systems", "Software Engineering", "Linear Algebra")
    )

    fun nextClass(current: String): String? {
        val idx = classes.indexOf(current)
        return if (idx in 0 until classes.lastIndex) classes[idx + 1] else null
    }
}

data class SubjectMark(
    val subject: String,
    val obtained: Double,
    val maxMarks: Double
)

object GradeCalculator {
    fun calculateGrade(percentage: Double): Pair<String, Boolean> {
        return when {
            percentage >= 85.0 -> "A+" to true
            percentage >= 75.0 -> "A" to true
            percentage >= 65.0 -> "B" to true
            percentage >= 50.0 -> "C" to true
            percentage >= 40.0 -> "D" to true
            else -> "F" to false
        }
    }

    fun encodeSubjectMarks(marks: List<SubjectMark>): String {
        val arr = JSONArray()
        marks.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("subject", m.subject)
                    put("obtained", m.obtained)
                    put("maxMarks", m.maxMarks)
                }
            )
        }
        return arr.toString()
    }

    fun decodeSubjectMarks(json: String): List<SubjectMark> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                SubjectMark(
                    subject = obj.optString("subject", ""),
                    obtained = obj.optDouble("obtained", 0.0),
                    maxMarks = obj.optDouble("maxMarks", 100.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Entity(tableName = "access_accounts")
data class AccessAccountEntity(
    @PrimaryKey val id: Int, // 1..5
    val roleName: String,
    val passwordHash: String,
    val salt: String,
    val isEnabled: Boolean = true,
    val isCustomPassword: Boolean = false,
    val permissionsCsv: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "school_settings")
data class SchoolSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val collegeName: String = "THE BASICS COLLEGE",
    val motto: String = "Excellence in Knowledge & Character",
    val academicSession: String = "2026–2027",
    val contactPhone: String = "+92 300 4518900",
    val contactEmail: String = "office@basicscollege.edu",
    val campusAddress: String = "Main Knowledge Avenue, Sector B",
    val feeGrade9: Double = 4500.0,
    val feeGrade10: Double = 5000.0,
    val feeFirstYear: Double = 6500.0,
    val feeSecondYear: Double = 7000.0,
    val feeBscs: Double = 12000.0,
    val autoBackupEnabled: Boolean = true,
    val lastBackupAt: Long = 0L
) {
    fun feeForClass(className: String): Double = when (className) {
        "Grade 9" -> feeGrade9
        "Grade 10" -> feeGrade10
        "1st Year (FSc)" -> feeFirstYear
        "2nd Year (ICS)" -> feeSecondYear
        "BS Computer Science" -> feeBscs
        else -> 5000.0
    }
}

@Entity(tableName = "admissions")
data class AdmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicationNo: String,
    val studentName: String,
    val dateOfBirth: String,
    val gender: String,
    val phone: String,
    val email: String,
    val address: String,
    val guardianName: String,
    val guardianRelation: String,
    val guardianPhone: String,
    val guardianIdNumber: String,
    val targetClass: String,
    val section: String,
    val photoPath: String? = null,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val remarks: String = "",
    val generatedRegNo: String? = null,
    val appliedAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registrationNumber: String,
    val fullName: String,
    val dateOfBirth: String,
    val gender: String,
    val phone: String,
    val email: String,
    val address: String,
    val guardianName: String,
    val guardianRelation: String,
    val guardianPhone: String,
    val guardianIdNumber: String,
    val currentClass: String,
    val section: String,
    val photoPath: String? = null,
    val status: String = "ACTIVE", // ACTIVE, TRANSFERRED, GRADUATED
    val scholarshipPercent: Double = 0.0,
    val enrolledAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val fullName: String,
    val qualification: String,
    val subjects: String,
    val assignedClasses: String,
    val phone: String,
    val email: String,
    val monthlySalary: Double,
    val photoPath: String? = null,
    val status: String = "ACTIVE", // ACTIVE, ON_LEAVE, INACTIVE
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personType: String, // STUDENT or TEACHER
    val personId: Long,
    val personName: String,
    val groupLabel: String, // className or subjects
    val dateIso: String, // yyyy-MM-dd
    val monthKey: String, // yyyy-MM
    val status: String, // PRESENT, ABSENT, LEAVE
    val markedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fee_records")
data class FeeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voucherNumber: String,
    val receiptNumber: String? = null,
    val studentId: Long,
    val studentName: String,
    val registrationNumber: String,
    val className: String,
    val monthLabel: String, // e.g., "Dec 2026"
    val tuitionAmount: Double,
    val extraCharges: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalPayable: Double,
    val paidAmount: Double = 0.0,
    val status: String = "PENDING", // PENDING, PARTIAL, PAID
    val dueDateIso: String,
    val paidAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "salary_records")
data class SalaryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teacherId: Long,
    val teacherName: String,
    val employeeCode: String,
    val monthLabel: String,
    val baseSalary: Double,
    val bonus: Double = 0.0,
    val deduction: Double = 0.0,
    val netPayable: Double,
    val status: String = "PENDING", // PENDING, PAID
    val paidAt: Long? = null
)

@Entity(tableName = "exam_records")
data class ExamRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examName: String,
    val className: String,
    val studentId: Long,
    val studentName: String,
    val registrationNumber: String,
    val subjectMarksJson: String,
    val totalObtained: Double,
    val totalMax: Double,
    val percentage: Double,
    val grade: String,
    val passed: Boolean,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String = "GENERAL", // GENERAL, EXAMS, FEES, ADMISSIONS
    val postedByRole: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "backup_logs")
data class BackupLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // AUTO, EXPORT, RESTORE
    val summary: String,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
