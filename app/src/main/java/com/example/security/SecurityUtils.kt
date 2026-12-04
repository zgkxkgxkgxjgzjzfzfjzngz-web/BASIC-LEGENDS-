package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

enum class AppModule(val label: String, val description: String) {
    DASHBOARD("Dashboard", "Overview metrics, charts, and notices"),
    ADMISSIONS("Admissions", "Online admission forms and approvals"),
    STUDENTS("Students", "Student profiles, promotion, and transfer"),
    TEACHERS("Teachers", "Faculty profiles, assignments, and salaries"),
    ATTENDANCE("Attendance", "Daily attendance & monthly reports"),
    FEES("Fees & Finance", "Vouchers, receipts, scholarships & pending fees"),
    EXAMS("Examinations", "Marks entry, grading, and report cards"),
    ADMIN_SETTINGS("Admin Control", "School settings, passwords & permissions"),
    BACKUPS("Backups & Data", "Auto-backup, export & restore database")
}

object SecurityUtils {
    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$password".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return hashed.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
        if (password.isBlank()) return false
        return hashPassword(password, salt) == expectedHash
    }

    fun parsePermissions(csv: String): Set<AppModule> {
        return csv.split(",")
            .mapNotNull { token ->
                val trimmed = token.trim()
                if (trimmed.isEmpty()) null
                else AppModule.entries.firstOrNull { it.name == trimmed }
            }
            .toSet()
    }

    fun encodePermissions(modules: Set<AppModule>): String {
        return modules.joinToString(",") { it.name }
    }

    fun defaultPermissionsForSlot(slotId: Int): Set<AppModule> = when (slotId) {
        1 -> AppModule.entries.toSet()
        2 -> setOf(
            AppModule.DASHBOARD,
            AppModule.ADMISSIONS,
            AppModule.STUDENTS,
            AppModule.TEACHERS,
            AppModule.ATTENDANCE,
            AppModule.EXAMS
        )
        3 -> setOf(
            AppModule.DASHBOARD,
            AppModule.STUDENTS,
            AppModule.TEACHERS,
            AppModule.FEES
        )
        4 -> setOf(
            AppModule.DASHBOARD,
            AppModule.STUDENTS,
            AppModule.ATTENDANCE,
            AppModule.EXAMS
        )
        else -> setOf(
            AppModule.DASHBOARD,
            AppModule.ADMISSIONS,
            AppModule.STUDENTS,
            AppModule.ATTENDANCE
        )
    }

    fun defaultRoleName(slotId: Int): String = when (slotId) {
        1 -> "Super Administrator"
        2 -> "Principal / Academic Head"
        3 -> "Accounts & Fee Officer"
        4 -> "Faculty / Teacher Portal"
        else -> "Admissions & Front Desk"
    }

    fun defaultPasswordForSlot(slotId: Int): String = slotId.toString()
}
