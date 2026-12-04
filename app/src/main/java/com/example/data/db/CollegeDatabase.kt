package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.security.SecurityUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
    entities = [
        AccessAccountEntity::class,
        SchoolSettingsEntity::class,
        AdmissionEntity::class,
        StudentEntity::class,
        TeacherEntity::class,
        AttendanceEntity::class,
        FeeRecordEntity::class,
        SalaryRecordEntity::class,
        ExamRecordEntity::class,
        NoticeEntity::class,
        BackupLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CollegeDatabase : RoomDatabase() {
    abstract fun collegeDao(): CollegeDao

    companion object {
        @Volatile
        private var INSTANCE: CollegeDatabase? = null

        fun getInstance(context: Context): CollegeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CollegeDatabase::class.java,
                    "basics_college_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    suspend fun seedIfEmpty(dao: CollegeDao) {
        if (dao.getAccountCount() > 0) return

        val now = System.currentTimeMillis()
        val accounts = (1..5).map { slot ->
            val salt = SecurityUtils.generateSalt()
            val defaultPwd = SecurityUtils.defaultPasswordForSlot(slot)
            AccessAccountEntity(
                id = slot,
                roleName = SecurityUtils.defaultRoleName(slot),
                passwordHash = SecurityUtils.hashPassword(defaultPwd, salt),
                salt = salt,
                isEnabled = true,
                isCustomPassword = false,
                permissionsCsv = SecurityUtils.encodePermissions(SecurityUtils.defaultPermissionsForSlot(slot)),
                updatedAt = now
            )
        }

        val settings = SchoolSettingsEntity(id = 1)

        val students = listOf(
            StudentEntity(1, "TBC-2026-0001", "Aarav Sharma", "2010-04-12", "Male", "0301-4421901", "aarav.s@student.tbc.edu", "14 Iqbal Block", "Rajesh Sharma", "Father", "0300-4421900", "35202-1122334-1", "Grade 9", "A", null, "ACTIVE", 10.0, now - 86400000L * 90),
            StudentEntity(2, "TBC-2026-0002", "Zoya Khan", "2010-08-22", "Female", "0302-5519201", "zoya.k@student.tbc.edu", "28 Garden Town", "Tariq Khan", "Father", "0321-5519200", "35202-2233445-3", "Grade 9", "A", null, "ACTIVE", 25.0, now - 86400000L * 88),
            StudentEntity(3, "TBC-2026-0003", "Hamza Ali", "2009-02-17", "Male", "0304-8812311", "hamza.a@student.tbc.edu", "7 Model Avenue", "Imran Ali", "Father", "0333-8812310", "35202-3344556-5", "Grade 10", "A", null, "ACTIVE", 0.0, now - 86400000L * 85),
            StudentEntity(4, "TBC-2026-0004", "Ayesha Noor", "2009-11-05", "Female", "0312-9920111", "ayesha.n@student.tbc.edu", "42 Canal View", "Noor Ahmed", "Father", "0300-9920110", "35202-4455667-7", "Grade 10", "B", null, "ACTIVE", 15.0, now - 86400000L * 84),
            StudentEntity(5, "TBC-2026-0005", "Bilal Raza", "2008-06-19", "Male", "0331-6743201", "bilal.r@student.tbc.edu", "91 Crescent Lane", "Asif Raza", "Father", "0332-6743200", "35202-5566778-9", "1st Year (FSc)", "A", null, "ACTIVE", 0.0, now - 86400000L * 70),
            StudentEntity(6, "TBC-2026-0006", "Hira Fatima", "2008-09-14", "Female", "0345-2345611", "hira.f@student.tbc.edu", "19 Gulberg III", "Salman Malik", "Father", "0301-2345610", "35202-6677889-1", "1st Year (FSc)", "A", null, "ACTIVE", 20.0, now - 86400000L * 68),
            StudentEntity(7, "TBC-2026-0007", "Usman Tariq", "2007-01-30", "Male", "0300-7711223", "usman.t@student.tbc.edu", "55 Cavalry Ground", "Tariq Mehmood", "Father", "0300-7711220", "35202-7788990-3", "2nd Year (ICS)", "A", null, "ACTIVE", 0.0, now - 86400000L * 65),
            StudentEntity(8, "TBC-2026-0008", "Maryam Siddiqui", "2007-05-11", "Female", "0322-3344551", "maryam.s@student.tbc.edu", "11 Johar Town", "Kamran Siddiqui", "Father", "0322-3344550", "35202-8899001-5", "2nd Year (ICS)", "B", null, "ACTIVE", 50.0, now - 86400000L * 62),
            StudentEntity(9, "TBC-2026-0009", "Saad Qureshi", "2006-03-08", "Male", "0334-1122991", "saad.q@student.tbc.edu", "88 DHA Phase 4", "Farooq Qureshi", "Father", "0334-1122990", "35202-9900112-7", "BS Computer Science", "A", null, "ACTIVE", 10.0, now - 86400000L * 50),
            StudentEntity(10, "TBC-2026-0010", "Eman Zahra", "2006-07-27", "Female", "0306-4455881", "eman.z@student.tbc.edu", "33 Bahria Town", "Wasim Haider", "Father", "0306-4455880", "35202-1010101-9", "BS Computer Science", "A", null, "ACTIVE", 0.0, now - 86400000L * 45)
        )

        val teachers = listOf(
            TeacherEntity(1, "FAC-101", "Prof. Khalid Mahmood", "M.Phil Mathematics", "Mathematics, Linear Algebra", "Grade 10, 1st Year (FSc), BS Computer Science", "0300-8844101", "khalid.m@basicscollege.edu", 85000.0, null, "ACTIVE", now - 86400000L * 300),
            TeacherEntity(2, "FAC-102", "Dr. Sanaullah Baig", "PhD Physics", "Physics", "Grade 9, Grade 10, 1st Year (FSc), 2nd Year (ICS)", "0321-8844102", "sanaullah.b@basicscollege.edu", 95000.0, null, "ACTIVE", now - 86400000L * 280),
            TeacherEntity(3, "FAC-103", "Ms. Nadia Farooq", "MS Computer Science", "Computer Science, Data Structures, Database Systems", "Grade 9, 2nd Year (ICS), BS Computer Science", "0333-8844103", "nadia.f@basicscollege.edu", 78000.0, null, "ACTIVE", now - 86400000L * 240),
            TeacherEntity(4, "FAC-104", "Mr. Adeel Hassan", "MA English Literature", "English", "Grade 9, Grade 10, 1st Year (FSc), 2nd Year (ICS)", "0345-8844104", "adeel.h@basicscollege.edu", 68000.0, null, "ACTIVE", now - 86400000L * 200),
            TeacherEntity(5, "FAC-105", "Mrs. Bushra Javed", "M.Sc Chemistry", "Chemistry, Urdu", "Grade 9, Grade 10, 1st Year (FSc)", "0302-8844105", "bushra.j@basicscollege.edu", 72000.0, null, "ACTIVE", now - 86400000L * 180)
        )

        val admissions = listOf(
            AdmissionEntity(1, "ADM-2026-0101", "Daniyal Akhtar", "2010-06-15", "Male", "0305-2211441", "daniyal@mail.com", "15 Shadman Colony", "Akhtar Hussain", "Father", "0305-2211440", "35201-4455112-3", "Grade 9", "A", null, "PENDING", "", null, now - 86400000L * 2, null),
            AdmissionEntity(2, "ADM-2026-0102", "Laiba Iqbal", "2008-12-03", "Female", "0315-7766551", "laiba@mail.com", "23 Faisal Town", "Iqbal Yousaf", "Father", "0315-7766550", "35201-9988776-4", "1st Year (FSc)", "B", null, "PENDING", "", null, now - 86400000L, null),
            AdmissionEntity(3, "ADM-2026-0103", "Rayyan Siddique", "2006-09-20", "Male", "0336-3322111", "rayyan@mail.com", "9 Wapda Town", "Siddique Anwar", "Father", "0336-3322110", "35201-1231231-5", "BS Computer Science", "A", null, "PENDING", "", null, now - 3600000L * 5, null)
        )

        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val monthLabelFmt = SimpleDateFormat("MMM yyyy", Locale.US)
        val cal = Calendar.getInstance()
        val todayIso = dateFmt.format(cal.time)
        val todayMonthKey = monthKeyFmt.format(cal.time)
        val currentMonthLabel = monthLabelFmt.format(cal.time)

        val calPrev = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayIso = dateFmt.format(calPrev.time)
        val yesterdayMonthKey = monthKeyFmt.format(calPrev.time)

        val attendanceList = mutableListOf<AttendanceEntity>()
        students.forEachIndexed { idx, s ->
            val stToday = if (idx == 4) "ABSENT" else if (idx == 8) "LEAVE" else "PRESENT"
            attendanceList.add(AttendanceEntity(0, "STUDENT", s.id, s.fullName, s.currentClass, todayIso, todayMonthKey, stToday, now))
            val stYesterday = if (idx == 2) "ABSENT" else "PRESENT"
            attendanceList.add(AttendanceEntity(0, "STUDENT", s.id, s.fullName, s.currentClass, yesterdayIso, yesterdayMonthKey, stYesterday, now - 86400000L))
        }
        teachers.forEachIndexed { idx, t ->
            val stToday = if (idx == 4) "LEAVE" else "PRESENT"
            attendanceList.add(AttendanceEntity(0, "TEACHER", t.id, t.fullName, t.subjects, todayIso, todayMonthKey, stToday, now))
            attendanceList.add(AttendanceEntity(0, "TEACHER", t.id, t.fullName, t.subjects, yesterdayIso, yesterdayMonthKey, "PRESENT", now - 86400000L))
        }

        val feeRecords = students.mapIndexed { idx, s ->
            val tuition = settings.feeForClass(s.currentClass)
            val discount = (tuition * (s.scholarshipPercent / 100.0))
            val total = (tuition - discount).coerceAtLeast(0.0)
            val (paid, status, receipt) = when {
                idx % 3 == 0 -> Triple(total, "PAID", "RCP-2026-${1001 + idx}")
                idx % 3 == 1 -> Triple(total / 2.0, "PARTIAL", "RCP-2026-${1001 + idx}")
                else -> Triple(0.0, "PENDING", null)
            }
            FeeRecordEntity(
                id = 0,
                voucherNumber = "VCH-2026-${2001 + idx}",
                receiptNumber = receipt,
                studentId = s.id,
                studentName = s.fullName,
                registrationNumber = s.registrationNumber,
                className = s.currentClass,
                monthLabel = currentMonthLabel,
                tuitionAmount = tuition,
                extraCharges = 0.0,
                discountAmount = discount,
                totalPayable = total,
                paidAmount = paid,
                status = status,
                dueDateIso = todayIso,
                paidAt = if (paid > 0) now - 86400000L * (idx + 1) else null,
                createdAt = now - 86400000L * 10
            )
        }

        val salaryRecords = teachers.mapIndexed { idx, t ->
            val bonus = if (idx == 0) 5000.0 else 0.0
            val paid = idx < 3
            SalaryRecordEntity(
                id = 0,
                teacherId = t.id,
                teacherName = t.fullName,
                employeeCode = t.employeeCode,
                monthLabel = currentMonthLabel,
                baseSalary = t.monthlySalary,
                bonus = bonus,
                deduction = 0.0,
                netPayable = t.monthlySalary + bonus,
                status = if (paid) "PAID" else "PENDING",
                paidAt = if (paid) now - 86400000L * 2 else null
            )
        }

        val exams = students.take(6).mapIndexed { idx, s ->
            val subjects = ClassCatalog.defaultSubjectsByClass[s.currentClass] ?: listOf("Mathematics", "Physics", "English")
            val marks = subjects.mapIndexed { sIdx, subj ->
                val score = (72 + ((idx * 5 + sIdx * 7) % 24)).toDouble()
                SubjectMark(subj, score, 100.0)
            }
            val obtained = marks.sumOf { it.obtained }
            val max = marks.sumOf { it.maxMarks }
            val pct = if (max > 0) (obtained / max) * 100.0 else 0.0
            val (grade, passed) = GradeCalculator.calculateGrade(pct)
            ExamRecordEntity(
                id = 0,
                examName = "Mid-Term Examination 2026",
                className = s.currentClass,
                studentId = s.id,
                studentName = s.fullName,
                registrationNumber = s.registrationNumber,
                subjectMarksJson = GradeCalculator.encodeSubjectMarks(marks),
                totalObtained = obtained,
                totalMax = max,
                percentage = pct,
                grade = grade,
                passed = passed,
                recordedAt = now - 86400000L * 4
            )
        }

        val notices = listOf(
            NoticeEntity(1, "Mid-Term Report Cards Published", "Report cards for Grade 9 through BS Computer Science are now available in the Examination portal.", "EXAMS", "Super Administrator", now - 3600000L * 18),
            NoticeEntity(2, "Monthly Fee Voucher Deadline", "Parents and students are requested to clear pending tuition vouchers before the 10th of this month.", "FEES", "Accounts & Fee Officer", now - 3600000L * 12),
            NoticeEntity(3, "Spring 2027 Online Admissions Open", "New admission applications are being accepted online with scholarship assessment.", "ADMISSIONS", "Principal / Academic Head", now - 3600000L * 4)
        )

        dao.restoreFullSnapshot(
            accounts = accounts,
            settings = settings,
            admissions = admissions,
            students = students,
            teachers = teachers,
            attendance = attendanceList,
            fees = feeRecords,
            salaries = salaryRecords,
            exams = exams,
            notices = notices
        )
        dao.insertBackupLog(
            BackupLogEntity(
                type = "AUTO",
                summary = "Initial institutional dataset & 5 role accounts initialized",
                filePath = "internal/auto_backup.json",
                createdAt = now
            )
        )
    }
}
