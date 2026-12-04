package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.ClassCatalog
import com.example.data.db.ExamRecordEntity
import com.example.data.db.GradeCalculator
import com.example.data.db.StudentEntity
import com.example.data.db.SubjectMark
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue

@Composable
fun ExamsScreen(
    examRecords: List<ExamRecordEntity>,
    students: List<StudentEntity>,
    canEnterMarks: Boolean,
    onSaveExamMarks: (examName: String, student: StudentEntity, marks: List<SubjectMark>) -> Unit
) {
    val context = LocalContext.current
    var selectedClass by remember { mutableStateOf("ALL") }
    var showMarksDialog by remember { mutableStateOf(false) }
    var viewingReport by remember { mutableStateOf<ExamRecordEntity?>(null) }

    val filtered = remember(examRecords, selectedClass) {
        if (selectedClass == "ALL") examRecords else examRecords.filter { it.className == selectedClass }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Examination & Results",
                subtitle = "Subject-wise marks, automatic grading & student report cards",
                action = {
                    if (canEnterMarks) {
                        Button(
                            onClick = { showMarksDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier.testTag("enter_marks_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Enter Marks")
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = selectedClass == "ALL", onClick = { selectedClass = "ALL" }, label = { Text("All Classes") })
                ClassCatalog.classes.forEach { cls ->
                    FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Assessment,
                    title = "No Examination Records",
                    description = "Tap 'Enter Marks' to record subject scores and generate report cards."
                )
            }
        } else {
            items(filtered, key = { it.id }) { ex ->
                CollegeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewingReport = ex }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${ex.registrationNumber} • ${ex.className}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                            Text(
                                text = ex.examName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            label = if (ex.passed) "PASS • ${ex.grade}" else "FAIL • F",
                            statusType = if (ex.passed) "PASS" else "FAIL"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Marks: ${ex.totalObtained.toInt()} / ${ex.totalMax.toInt()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${"%.1f".format(ex.percentage)}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ex.passed) EmeraldSuccess else CrimsonError
                        )
                    }
                }
            }
        }
    }

    if (showMarksDialog) {
        MarksEntryDialog(
            students = students.filter { it.status == "ACTIVE" },
            onDismiss = { showMarksDialog = false },
            onSave = { examName, student, marks ->
                onSaveExamMarks(examName, student, marks)
                showMarksDialog = false
            }
        )
    }

    viewingReport?.let { ex ->
        val subjects = remember(ex) { GradeCalculator.decodeSubjectMarks(ex.subjectMarksJson) }
        AlertDialog(
            onDismissRequest = { viewingReport = null },
            title = {
                Column {
                    Text("THE BASICS COLLEGE", style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                    Text("Official Student Report Card", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(ex.examName, style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                    Text("${ex.studentName} (${ex.registrationNumber})", style = MaterialTheme.typography.bodyMedium)
                    Text("Class: ${ex.className}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subject", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                                Text("Obt", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                Text("Max", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                            }
                            HorizontalDivider()
                            subjects.forEach { m ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(m.subject, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f))
                                    Text("${m.obtained.toInt()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.6f))
                                    Text("${m.maxMarks.toInt()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.6f))
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Marks", style = MaterialTheme.typography.titleSmall)
                        Text("${ex.totalObtained.toInt()} / ${ex.totalMax.toInt()}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Percentage & Grade", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${"%.1f".format(ex.percentage)}% (${ex.grade})",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ex.passed) EmeraldSuccess else CrimsonError
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Final Result", style = MaterialTheme.typography.titleSmall)
                        StatusPill(
                            label = if (ex.passed) "PASSED" else "FAILED",
                            statusType = if (ex.passed) "PASS" else "FAIL"
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val reportText = buildString {
                            appendLine("THE BASICS COLLEGE — OFFICIAL REPORT CARD")
                            appendLine("Exam: ${ex.examName}")
                            appendLine("Student: ${ex.studentName} (${ex.registrationNumber})")
                            appendLine("Class: ${ex.className}")
                            appendLine("---")
                            subjects.forEach { appendLine("${it.subject}: ${it.obtained.toInt()} / ${it.maxMarks.toInt()}") }
                            appendLine("---")
                            appendLine("Total: ${ex.totalObtained.toInt()} / ${ex.totalMax.toInt()}")
                            appendLine("Percentage: ${"%.1f".format(ex.percentage)}% | Grade: ${ex.grade} | Result: ${if (ex.passed) "PASS" else "FAIL"}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Report Card - ${ex.studentName}")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Report Card"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            },
            dismissButton = { TextButton(onClick = { viewingReport = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun MarksEntryDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (String, StudentEntity, List<SubjectMark>) -> Unit
) {
    var examName by remember { mutableStateOf("Final Term Examination 2026") }
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }

    val subjectNames = remember(selectedStudent) {
        val cls = selectedStudent?.currentClass ?: ClassCatalog.classes.first()
        ClassCatalog.defaultSubjectsByClass[cls] ?: listOf("Mathematics", "Physics", "English")
    }

    val scoreInputs = remember(selectedStudent) {
        mutableStateListOf<String>().apply {
            repeat(subjectNames.size) { add("80") }
        }
    }

    val liveMarks = subjectNames.mapIndexed { idx, subj ->
        val obt = (scoreInputs.getOrNull(idx)?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
        SubjectMark(subj, obt, 100.0)
    }
    val totalObt = liveMarks.sumOf { it.obtained }
    val totalMax = liveMarks.sumOf { it.maxMarks }.coerceAtLeast(1.0)
    val pct = (totalObt / totalMax) * 100.0
    val (grade, passed) = GradeCalculator.calculateGrade(pct)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter Subject Marks") },
        text = {
            if (students.isEmpty()) {
                Text("No active students available.")
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = examName,
                        onValueChange = { examName = it },
                        label = { Text("Examination Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Student", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.id == st.id,
                                onClick = { selectedStudent = st },
                                label = { Text("${st.fullName} (${st.currentClass})") }
                            )
                        }
                    }

                    subjectNames.forEachIndexed { idx, subj ->
                        OutlinedTextField(
                            value = scoreInputs.getOrNull(idx) ?: "0",
                            onValueChange = { newVal ->
                                val clean = newVal.filter { it.isDigit() }
                                if (idx < scoreInputs.size) scoreInputs[idx] = clean
                            },
                            label = { Text("$subj (out of 100)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider()
                    Text(
                        text = "Auto Result: ${totalObt.toInt()}/${totalMax.toInt()} • ${"%.1f".format(pct)}% • Grade $grade (${if (passed) "PASS" else "FAIL"})",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (passed) EmeraldSuccess else CrimsonError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = selectedStudent ?: return@Button
                    onSave(examName, st, liveMarks)
                },
                enabled = selectedStudent != null && examName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Save Result") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
