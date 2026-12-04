package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.AttendanceEntity
import com.example.data.db.SalaryRecordEntity
import com.example.data.db.TeacherEntity
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeachersScreen(
    teachers: List<TeacherEntity>,
    attendance: List<AttendanceEntity>,
    salaryRecords: List<SalaryRecordEntity>,
    canEditTeachers: Boolean,
    canProcessSalary: Boolean,
    onPersistPhoto: (Uri) -> String?,
    onSaveTeacher: (TeacherEntity) -> Unit,
    onPaySalary: (TeacherEntity, String, Double, Double) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var viewingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var editingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var salaryTarget by remember { mutableStateOf<TeacherEntity?>(null) }

    val currentMonth = remember { SimpleDateFormat("MMM yyyy", Locale.US).format(Date()) }
    val filtered = remember(teachers, search) {
        teachers.filter {
            search.isBlank() ||
                it.fullName.contains(search, ignoreCase = true) ||
                it.subjects.contains(search, ignoreCase = true) ||
                it.employeeCode.contains(search, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Faculty & Teachers",
                subtitle = "${teachers.size} registered teachers • Salaries & assignments",
                action = {
                    if (canEditTeachers) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier.testTag("add_teacher_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Register")
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search name, subject, or employee code...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Badge,
                    title = "No Faculty Members Found",
                    description = "Tap 'Register' to add a new teacher profile."
                )
            }
        } else {
            items(filtered, key = { it.id }) { teacher ->
                val paidThisMonth = salaryRecords.any {
                    it.teacherId == teacher.id && it.monthLabel == currentMonth && it.status == "PAID"
                }

                CollegeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewingTeacher = teacher }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PersonAvatar(name = teacher.fullName, photoPath = teacher.photoPath, size = 50.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${teacher.employeeCode} • ${teacher.qualification}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                            Text(
                                text = "Subjects: ${teacher.subjects}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            label = if (paidThisMonth) "SALARY PAID" else "SALARY DUE",
                            statusType = if (paidThisMonth) "PAID" else "PENDING"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Classes: ${teacher.assignedClasses}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatCurrency(teacher.monthlySalary) + "/mo",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepNavy
                        )
                    }
                }
            }
        }
    }

    viewingTeacher?.let { teacher ->
        val tAtt = attendance.filter { it.personType == "TEACHER" && it.personId == teacher.id }
        val present = tAtt.count { it.status == "PRESENT" }
        val absent = tAtt.count { it.status == "ABSENT" }
        val leave = tAtt.count { it.status == "LEAVE" }
        val tSalaries = salaryRecords.filter { it.teacherId == teacher.id }

        AlertDialog(
            onDismissRequest = { viewingTeacher = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PersonAvatar(name = teacher.fullName, photoPath = teacher.photoPath, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(teacher.fullName, style = MaterialTheme.typography.titleLarge)
                        Text("${teacher.employeeCode} • ${teacher.qualification}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Subjects: ${teacher.subjects}", style = MaterialTheme.typography.bodyMedium)
                    Text("Assigned Classes: ${teacher.assignedClasses}", style = MaterialTheme.typography.bodySmall)
                    Text("Phone: ${teacher.phone} • Email: ${teacher.email}", style = MaterialTheme.typography.bodySmall)
                    Text("Monthly Base Salary: ${formatCurrency(teacher.monthlySalary)}", style = MaterialTheme.typography.titleSmall, color = DeepNavy)

                    HorizontalDivider()
                    Text("Attendance Record", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Text("Present: $present  •  Absent: $absent  •  Leave: $leave", style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider()
                    Text("Salary History", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    if (tSalaries.isEmpty()) {
                        Text("No salary disbursements recorded yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        tSalaries.take(5).forEach { sal ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sal.monthLabel, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "${formatCurrency(sal.netPayable)} (${sal.status})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (sal.status == "PAID") EmeraldSuccess else RoyalBlue
                                )
                            }
                        }
                    }

                    if (canProcessSalary) {
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = {
                                salaryTarget = teacher
                                viewingTeacher = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pay Monthly Salary")
                        }
                    }
                }
            },
            confirmButton = {
                if (canEditTeachers) {
                    Button(
                        onClick = {
                            editingTeacher = teacher
                            viewingTeacher = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
            },
            dismissButton = { TextButton(onClick = { viewingTeacher = null }) { Text("Close") } }
        )
    }

    if (showCreateDialog || editingTeacher != null) {
        TeacherEditorDialog(
            initial = editingTeacher,
            onPersistPhoto = onPersistPhoto,
            onDismiss = {
                showCreateDialog = false
                editingTeacher = null
            },
            onSave = { t ->
                onSaveTeacher(t)
                showCreateDialog = false
                editingTeacher = null
            }
        )
    }

    salaryTarget?.let { teacher ->
        var bonus by remember { mutableStateOf("0") }
        var deduction by remember { mutableStateOf("0") }
        val bonusVal = bonus.toDoubleOrNull() ?: 0.0
        val deductVal = deduction.toDoubleOrNull() ?: 0.0
        val net = (teacher.monthlySalary + bonusVal - deductVal).coerceAtLeast(0.0)

        AlertDialog(
            onDismissRequest = { salaryTarget = null },
            title = { Text("Process Salary — $currentMonth") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${teacher.fullName} (${teacher.employeeCode})", style = MaterialTheme.typography.titleMedium)
                    Text("Base Salary: ${formatCurrency(teacher.monthlySalary)}", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = bonus,
                        onValueChange = { bonus = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Allowance / Bonus") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deduction,
                        onValueChange = { deduction = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Deduction (Leave/Tax)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Net Payable: ${formatCurrency(net)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldSuccess
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPaySalary(teacher, currentMonth, bonusVal, deductVal)
                        salaryTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) { Text("Confirm Payout") }
            },
            dismissButton = { TextButton(onClick = { salaryTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TeacherEditorDialog(
    initial: TeacherEntity?,
    onPersistPhoto: (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var qualification by remember { mutableStateOf(initial?.qualification ?: "") }
    var subjects by remember { mutableStateOf(initial?.subjects ?: "") }
    var assignedClasses by remember { mutableStateOf(initial?.assignedClasses ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var salary by remember { mutableStateOf(initial?.monthlySalary?.toInt()?.toString() ?: "65000") }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoPath = onPersistPhoto(uri)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Register New Teacher" else "Edit Teacher Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PersonAvatar(name = fullName.ifBlank { "Faculty" }, photoPath = photoPath, size = 50.dp)
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo")
                    }
                }
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subjects, onValueChange = { subjects = it }, label = { Text("Assigned Subjects *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = assignedClasses, onValueChange = { assignedClasses = it }, label = { Text("Assigned Classes *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = it.filter { c -> c.isDigit() } },
                    label = { Text("Monthly Salary *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: TeacherEntity(
                        employeeCode = "",
                        fullName = "",
                        qualification = qualification,
                        subjects = subjects,
                        assignedClasses = assignedClasses,
                        phone = phone,
                        email = email,
                        monthlySalary = salary.toDoubleOrNull() ?: 0.0
                    )).copy(
                        fullName = fullName.trim(),
                        qualification = qualification.trim(),
                        subjects = subjects.trim(),
                        assignedClasses = assignedClasses.trim(),
                        phone = phone.trim(),
                        email = email.trim(),
                        monthlySalary = salary.toDoubleOrNull() ?: 0.0,
                        photoPath = photoPath
                    )
                    onSave(entity)
                },
                enabled = fullName.isNotBlank() && subjects.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
