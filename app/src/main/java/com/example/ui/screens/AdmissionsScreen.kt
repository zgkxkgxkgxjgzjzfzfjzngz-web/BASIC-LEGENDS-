package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.AdmissionEntity
import com.example.data.db.ClassCatalog
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDateShort
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue

@Composable
fun AdmissionsScreen(
    admissions: List<AdmissionEntity>,
    canApproveOrReject: Boolean,
    onPersistPhoto: (Uri) -> String?,
    onSubmitAdmission: (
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
    ) -> Unit,
    onApprove: (AdmissionEntity, Double) -> Unit,
    onReject: (AdmissionEntity, String) -> Unit
) {
    var filterStatus by remember { mutableStateOf("ALL") }
    var showFormDialog by remember { mutableStateOf(false) }
    var approveTarget by remember { mutableStateOf<AdmissionEntity?>(null) }
    var rejectTarget by remember { mutableStateOf<AdmissionEntity?>(null) }

    val filtered = remember(admissions, filterStatus) {
        if (filterStatus == "ALL") admissions else admissions.filter { it.status == filterStatus }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Online Admissions",
                subtitle = "${admissions.count { it.status == "PENDING" }} pending review • Auto Registration #",
                action = {
                    Button(
                        onClick = { showFormDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        modifier = Modifier.testTag("new_admission_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Apply Online")
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "PENDING", "APPROVED", "REJECTED").forEach { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = st },
                        label = { Text(st) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.HowToReg,
                    title = "No Admission Applications",
                    description = "Tap 'Apply Online' to submit a new student admission form."
                )
            }
        } else {
            items(filtered, key = { it.id }) { app ->
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PersonAvatar(name = app.studentName, photoPath = app.photoPath, size = 52.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${app.applicationNo} • ${app.targetClass} (${app.section})",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                            Text(
                                text = "Applied ${formatDateShort(app.appliedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(label = app.status, statusType = app.status)
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Guardian: ${app.guardianName} (${app.guardianRelation}) • ${app.guardianPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (app.generatedRegNo != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Assigned Reg#: ${app.generatedRegNo}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                    }
                    if (app.remarks.isNotBlank() && app.status == "REJECTED") {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Remarks: ${app.remarks}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError
                        )
                    }

                    if (app.status == "PENDING" && canApproveOrReject) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { rejectTarget = app },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("reject_admission_${app.id}")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reject", color = CrimsonError)
                            }
                            Button(
                                onClick = { approveTarget = app },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier.weight(1f).testTag("approve_admission_${app.id}")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Approve")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        OnlineAdmissionDialog(
            onPersistPhoto = onPersistPhoto,
            onDismiss = { showFormDialog = false },
            onSubmit = { name, dob, gender, phone, email, address, gName, gRel, gPhone, gId, cls, sec, photo ->
                onSubmitAdmission(name, dob, gender, phone, email, address, gName, gRel, gPhone, gId, cls, sec, photo)
                showFormDialog = false
            }
        )
    }

    approveTarget?.let { target ->
        var scholarship by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { approveTarget = null },
            title = { Text("Approve Admission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Approving ${target.studentName} for ${target.targetClass} (${target.section}) will automatically generate an official Registration Number, create their student profile, and issue the initial fee voucher.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = scholarship,
                        onValueChange = { scholarship = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Scholarship / Discount (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pct = scholarship.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                        onApprove(target, pct)
                        approveTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) { Text("Confirm & Enroll") }
            },
            dismissButton = {
                TextButton(onClick = { approveTarget = null }) { Text("Cancel") }
            }
        )
    }

    rejectTarget?.let { target ->
        var remarks by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("Reject Application") },
            text = {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Reason / Remarks (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReject(target, remarks)
                        rejectTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) { Text("Reject Application", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun OnlineAdmissionDialog(
    onPersistPhoto: (Uri) -> String?,
    onDismiss: () -> Unit,
    onSubmit: (
        String, String, String, String, String, String,
        String, String, String, String, String, String, String?
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2010-05-15") }
    var gender by remember { mutableStateOf("Male") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gName by remember { mutableStateOf("") }
    var gRel by remember { mutableStateOf("Father") }
    var gPhone by remember { mutableStateOf("") }
    var gId by remember { mutableStateOf("") }
    var targetClass by remember { mutableStateOf(ClassCatalog.classes.first()) }
    var section by remember { mutableStateOf("A") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoPath = onPersistPhoto(uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Online Admission Form", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PersonAvatar(name = name.ifBlank { "Student" }, photoPath = photoPath, size = 56.dp)
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoPath == null) "Upload Photo" else "Change Photo")
                    }
                }

                Text("Student Information", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admission_name_input"))
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Student Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Home Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Class & Section", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClassCatalog.classes.forEach { cls ->
                        FilterChip(selected = targetClass == cls, onClick = { targetClass = cls }, label = { Text(cls) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClassCatalog.sections.forEach { sec ->
                        FilterChip(selected = section == sec, onClick = { section = sec }, label = { Text("Sec $sec") })
                    }
                }

                Text("Parent / Guardian Details", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                OutlinedTextField(value = gName, onValueChange = { gName = it }, label = { Text("Guardian Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admission_guardian_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Father", "Mother", "Guardian").forEach { rel ->
                        FilterChip(selected = gRel == rel, onClick = { gRel = rel }, label = { Text(rel) })
                    }
                }
                OutlinedTextField(value = gPhone, onValueChange = { gPhone = it }, label = { Text("Guardian Phone *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admission_guardian_phone_input"))
                OutlinedTextField(value = gId, onValueChange = { gId = it }, label = { Text("Guardian ID / CNIC") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(name, dob, gender, phone, email, address, gName, gRel, gPhone, gId, targetClass, section, photoPath)
                },
                enabled = name.isNotBlank() && gName.isNotBlank() && gPhone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                modifier = Modifier.testTag("submit_admission_button")
            ) {
                Text("Submit Application")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
