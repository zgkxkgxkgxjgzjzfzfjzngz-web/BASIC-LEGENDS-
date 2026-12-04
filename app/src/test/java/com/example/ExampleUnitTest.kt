package com.example

import com.example.data.db.GradeCalculator
import com.example.data.db.SubjectMark
import com.example.security.AppModule
import com.example.security.SecurityUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `salted password hashing verifies valid password and rejects invalid`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword("1", salt)
        assertTrue(SecurityUtils.verifyPassword("1", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("2", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("", salt, hash))
    }

    @Test
    fun `permissions encode and decode roundtrip`() {
        val modules = setOf(AppModule.DASHBOARD, AppModule.FEES, AppModule.EXAMS)
        val encoded = SecurityUtils.encodePermissions(modules)
        val decoded = SecurityUtils.parsePermissions(encoded)
        assertEquals(modules, decoded)
    }

    @Test
    fun `grade calculator computes accurate grades and pass fail`() {
        assertEquals("A+" to true, GradeCalculator.calculateGrade(88.0))
        assertEquals("A" to true, GradeCalculator.calculateGrade(76.0))
        assertEquals("B" to true, GradeCalculator.calculateGrade(66.0))
        assertEquals("C" to true, GradeCalculator.calculateGrade(55.0))
        assertEquals("D" to true, GradeCalculator.calculateGrade(42.0))
        assertEquals("F" to false, GradeCalculator.calculateGrade(35.0))
    }
}
