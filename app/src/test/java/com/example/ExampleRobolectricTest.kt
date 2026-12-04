package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.db.CollegeDatabase
import com.example.data.db.SubjectMark
import com.example.data.repository.CollegeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: CollegeDatabase
    private lateinit var backupManager: BackupManager
    private lateinit var repository: CollegeRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, CollegeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        backupManager = BackupManager(context)
        repository = CollegeRepository(db.collegeDao(), backupManager)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name matches The Basics College`() {
        assertEquals("The Basics College", context.getString(R.string.app_name))
    }

    @Test
    fun `five passwords authenticate roles and admin can update password`() = runBlocking {
        repository.ensureInitialized()

        for (slot in 1..5) {
            val acc = repository.authenticatePassword(slot.toString())
            assertNotNull("Expected slot $slot to authenticate", acc)
            assertEquals(slot, acc!!.id)
        }
        assertNull(repository.authenticatePassword("wrong_pass"))

        val updateRes = repository.updateAccountPassword(2, "9988")
        assertTrue(updateRes.isSuccess)
        assertNull(repository.authenticatePassword("2"))
        assertEquals(2, repository.authenticatePassword("9988")?.id)

        // Duplicate password check
        val dupRes = repository.updateAccountPassword(3, "9988")
        assertTrue(dupRes.isFailure)
    }

    @Test
    fun `admission approval generates registration number student and fee voucher`() = runBlocking {
        repository.ensureInitialized()
        val initialStudents = repository.students.first().size
        val initialFees = repository.feeRecords.first().size

        val appNo = repository.submitAdmission(
            studentName = "Hassan Raza",
            dob = "2010-03-10",
            gender = "Male",
            phone = "0300-1112233",
            email = "hassan@mail.com",
            address = "10 Park Road",
            guardianName = "Raza Ahmad",
            guardianRelation = "Father",
            guardianPhone = "0300-1112230",
            guardianId = "35202-0000001-1",
            targetClass = "Grade 10",
            section = "A",
            photoPath = null
        )

        val pending = repository.admissions.first().first { it.applicationNo == appNo }
        val regNo = repository.approveAdmission(pending, scholarshipPercent = 10.0)
        assertTrue(regNo.startsWith("TBC-2026-"))

        val studentsAfter = repository.students.first()
        assertEquals(initialStudents + 1, studentsAfter.size)
        val createdStudent = studentsAfter.first { it.registrationNumber == regNo }

        val feesAfter = repository.feeRecords.first()
        assertEquals(initialFees + 1, feesAfter.size)
        val voucher = feesAfter.first { it.studentId == createdStudent.id }
        assertEquals("PENDING", voucher.status)

        repository.submitFeePayment(voucher, voucher.totalPayable)
        val paidVoucher = repository.feeRecords.first().first { it.id == voucher.id }
        assertEquals("PAID", paidVoucher.status)

        repository.saveExamMarks(
            examName = "Test Exam",
            student = createdStudent,
            marks = listOf(SubjectMark("Mathematics", 90.0, 100.0), SubjectMark("Physics", 80.0, 100.0))
        )
        val exam = repository.examRecords.first().first { it.studentId == createdStudent.id }
        assertEquals("A+", exam.grade)
        assertTrue(exam.passed)
        val decodedMarks = com.example.data.db.GradeCalculator.decodeSubjectMarks(exam.subjectMarksJson)
        assertEquals(2, decodedMarks.size)

        // Backup JSON roundtrip
        val json = backupManager.exportJsonString(db.collegeDao())
        val restoreRes = backupManager.restoreFromJson(db.collegeDao(), json)
        assertTrue(restoreRes.isSuccess)
    }
}
