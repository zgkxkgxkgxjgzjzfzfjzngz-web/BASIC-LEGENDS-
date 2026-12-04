package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import com.example.data.db.ClassCatalog
import com.example.data.db.ExamRecordEntity
import com.example.data.db.FeeRecordEntity
import com.example.data.db.StudentEntity
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue

@Composable
fun StudentsScreen(
    students: List<StudentEntity>,
    attendance: List<AttendanceEntity>,
    fees: List<FeeRecordEntity>,
    exams: List<ExamRecordEntity>,
    canEdit: Boolean,
    onPersistPhoto: (Uri) -> String?,
    onSaveStudent: (StudentEntity) -> Unit,
    onPromoteStudent: (StudentEntity) -> Unit,
    onTransferStudent: (StudentEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("ALL") }
    var selectedStatus by remember { mutableStateOf("ACTIVE") }
    var viewingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(students, search, selectedClass, selectedStatus) {
        students.filter { s ->
            val matchQuery = search.isBlank() ||
                s.fullName.contains(search, ignoreCase = true) ||
                s.registrationNumber.contains(search, ignoreCase = true)
            val matchClass = selectedClass == "ALL" || s.currentClass == selectedClass
            val matchStatus = selectedStatus == "ALL" || s.status == selectedStatus
            matchQuery && matchClass && matchStatus
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Student Directory",
                subtitle = "${students.count { it.status == "ACTIVE" }} active students across ${ClassCatalog.classes.size} classes",
                action = {
                    if (canEdit) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier.testTag("add_student_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search name or registration no...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("student_search_input")
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = selectedClass == "ALL", onClick = { selectedClass = "ALL" }, label = { Text("All Classes") })
                ClassCatalog.classes.forEach { cls ->
                    FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) })
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("ACTIVE", "TRANSFERRED", "GRADUATED", "ALL").forEach { st ->
                    FilterChip(selected = selectedStatus == st, onClick = { selectedStatus = st }, label = { Text(st) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.School,
                    title = "No Matching Students",
                    description = "Try clearing filters or enroll a new student."
                )
            }
        } else {
            items(filtered, key = { it.id }) { student ->
                val studentFees = fees.filter { it.studentId == student.id }
                val pendingBalance = studentFees.sumOf { (it.totalPayable - it.paidAmount).coerceAtLeast(0.0) }

                CollegeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewingStudent = student }
                        .testTag("student_card_${student.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PersonAvatar(name = student.fullName, photoPath = student.photoPath, size = 50.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${student.registrationNumber} • ${student.currentClass} (${student.section})",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                            Text(
                                text = "Guardian: ${student.guardianName} (${student.guardianPhone})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(label = student.status, statusType = student.status)
                    }
                    if (pendingBalance > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Pending Fee Balance: ${formatCurrency(pendingBalance)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonError
                        )
                    }
                }
            }
        }
    }

    viewingStudent?.let { student ->
        val sAtt = attendance.filter { it.personType == "STUDENT" && it.personId == student.id }
        val present = sAtt.count { it.status == "PRESENT" }
        val absent = sAtt.count { it.status == "ABSENT" }
        val leave = sAtt.count { it.status == "LEAVE" }
        val sFees = fees.filter { it.studentId == student.id }
        val paidTotal = sFees.sumOf { it.paidAmount }
        val dueTotal = sFees.sumOf { (it.totalPayable - it.paidAmount).coerceAtLeast(0.0) }
        val sExams = exams.filter { it.studentId == student.id }

        AlertDialog(
            onDismissRequest = { viewingStudent = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PersonAvatar(name = student.fullName, photoPath = student.photoPath, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(student.fullName, style = MaterialTheme.typography.titleLarge)
                        Text(student.registrationNumber, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("${student.currentClass} (${student.section})", "INFO")
                        StatusPill(student.status, student.status)
                    }
                    HorizontalDivider()
                    Text("Personal & Guardian Contact", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Text("DOB: ${student.dateOfBirth} • Gender: ${student.gender}", style = MaterialTheme.typography.bodySmall)
                    Text("Student Phone: ${student.phone.ifBlank { "N/A" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Guardian: ${student.guardianName} (${student.guardianRelation})", style = MaterialTheme.typography.bodySmall)
                    Text("Guardian Phone: ${student.guardianPhone}", style = MaterialTheme.typography.bodySmall)
                    Text("Address: ${student.address.ifBlank { "N/A" }}", style = MaterialTheme.typography.bodySmall)
                    if (student.scholarshipPercent > 0) {
                        Text("Scholarship: ${student.scholarshipPercent.toInt()}%", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                    }

                    HorizontalDivider()
                    Text("Attendance Summary", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Text("Present: $present  •  Absent: $absent  •  Leave: $leave", style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider()
                    Text("Fee Account", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Text("Total Paid: ${formatCurrency(paidTotal)}  •  Pending: ${formatCurrency(dueTotal)}", style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider()
                    Text("Examination Results", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    if (sExams.isEmpty()) {
                        Text("No exam results recorded yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        sExams.forEach { ex ->
                            Text(
                                text = "${ex.examName}: ${"%.1f".format(ex.percentage)}% (Grade ${ex.grade})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (canEdit && student.status == "ACTIVE") {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onPromoteStudent(student)
                                    viewingStudent = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Promote")
                            }
                            OutlinedButton(
                                onClick = {
                                    onTransferStudent(student)
                                    viewingStudent = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Transfer", color = CrimsonError)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (canEdit) {
                    Button(
                        onClick = {
                            editingStudent = student
                            viewingStudent = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit Profile")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewingStudent = null }) { Text("Close") }
            }
        )
    }

    if (showCreateDialog || editingStudent != null) {
        StudentEditorDialog(
            initial = editingStudent,
            onPersistPhoto = onPersistPhoto,
            onDismiss = {
                showCreateDialog = false
                editingStudent = null
            },
            onSave = { updated ->
                onSaveStudent(updated)
                showCreateDialog = false
                editingStudent = null
            }
        )
    }
}

@Composable
private fun StudentEditorDialog(
    initial: StudentEntity?,
    onPersistPhoto: (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var dob by remember { mutableStateOf(initial?.dateOfBirth ?: "2010-01-01") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Male") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var gName by remember { mutableStateOf(initial?.guardianName ?: "") }
    var gRel by remember { mutableStateOf(initial?.guardianRelation ?: "Father") }
    var gPhone by remember { mutableStateOf(initial?.guardianPhone ?: "") }
    var gId by remember { mutableStateOf(initial?.guardianIdNumber ?: "") }
    var currentClass by remember { mutableStateOf(initial?.currentClass ?: ClassCatalog.classes.first()) }
    var section by remember { mutableStateOf(initial?.section ?: "A") }
    var scholarship by remember { mutableStateOf((initial?.scholarshipPercent ?: 0.0).toInt().toString()) }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoPath = onPersistPhoto(uri)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Enroll Student" else "Edit Student Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PersonAvatar(name = fullName.ifBlank { "Student" }, photoPath = photoPath, size = 52.dp)
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo")
                    }
                }
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClassCatalog.classes.forEach { cls ->
                        FilterChip(selected = currentClass == cls, onClick = { currentClass = cls }, label = { Text(cls) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClassCatalog.sections.forEach { sec ->
                        FilterChip(selected = section == sec, onClick = { section = sec }, label = { Text("Sec $sec") })
                    }
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Student Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gName, onValueChange = { gName = it }, label = { Text("Guardian Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gPhone, onValueChange = { gPhone = it }, label = { Text("Guardian Phone *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = scholarship,
                    onValueChange = { scholarship = it.filter { c -> c.isDigit() } },
                    label = { Text("Scholarship %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: StudentEntity(
                        registrationNumber = "",
                        fullName = "",
                        dateOfBirth = dob,
                        gender = gender,
                        phone = phone,
                        email = email,
                        address = address,
                        guardianName = gName,
                        guardianRelation = gRel,
                        guardianPhone = gPhone,
                        guardianIdNumber = gId,
                        currentClass = currentClass,
                        section = section
                    )).copy(
                        fullName = fullName.trim(),
                        dateOfBirth = dob.trim(),
                        gender = gender,
                        phone = phone.trim(),
                        email = email.trim(),
                        address = address.trim(),
                        guardianName = gName.trim(),
                        guardianRelation = gRel,
                        guardianPhone = gPhone.trim(),
                        guardianIdNumber = gId.trim(),
                        currentClass = currentClass,
                        section = section,
                        photoPath = photoPath,
                        scholarshipPercent = (scholarship.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
                    )
                    onSave(entity)
                },
                enabled = fullName.isNotBlank() && gName.isNotBlank() && gPhone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
