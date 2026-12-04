package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.AttendanceEntity
import com.example.data.db.ClassCatalog
import com.example.data.db.StudentEntity
import com.example.data.db.TeacherEntity
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AttendanceScreen(
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    attendanceHistory: List<AttendanceEntity>,
    canEdit: Boolean,
    onSaveDailyAttendance: (List<AttendanceEntity>) -> Unit
) {
    var modeTab by remember { mutableStateOf(0) } // 0 = Daily Marking, 1 = Monthly Report
    var targetType by remember { mutableStateOf("STUDENT") } // STUDENT or TEACHER
    var selectedClass by remember { mutableStateOf("ALL") }
    var dayOffset by remember { mutableStateOf(0) }
    var monthOffset by remember { mutableStateOf(0) }

    val dateIso = remember(dayOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    val dateDisplay = remember(dayOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(cal.time)
    }
    val monthKeyForDay = dateIso.take(7)

    val reportMonthKey = remember(monthOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.MONTH, monthOffset) }
        SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    }
    val reportMonthLabel = remember(monthOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.MONTH, monthOffset) }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }

    val activeStudents = remember(students, selectedClass) {
        students.filter { it.status == "ACTIVE" && (selectedClass == "ALL" || it.currentClass == selectedClass) }
    }
    val activeTeachers = remember(teachers) {
        teachers.filter { it.status == "ACTIVE" }
    }

    val draftStatuses = remember { mutableStateMapOf<Long, String>() }

    LaunchedEffect(dateIso, targetType, attendanceHistory, activeStudents, activeTeachers) {
        draftStatuses.clear()
        val existing = attendanceHistory.filter { it.personType == targetType && it.dateIso == dateIso }
        if (targetType == "STUDENT") {
            activeStudents.forEach { s ->
                draftStatuses[s.id] = existing.firstOrNull { it.personId == s.id }?.status ?: "PRESENT"
            }
        } else {
            activeTeachers.forEach { t ->
                draftStatuses[t.id] = existing.firstOrNull { it.personId == t.id }?.status ?: "PRESENT"
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Attendance Management",
                subtitle = "Daily student & faculty roll call with monthly analytics"
            )
            Spacer(Modifier.height(10.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("Daily Marking") }
                SegmentedButton(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("Monthly Report") }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = targetType == "STUDENT",
                    onClick = { targetType = "STUDENT" },
                    label = { Text("Students") }
                )
                FilterChip(
                    selected = targetType == "TEACHER",
                    onClick = { targetType = "TEACHER" },
                    label = { Text("Teachers") }
                )
            }

            if (targetType == "STUDENT") {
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
        }

        if (modeTab == 0) {
            item {
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { dayOffset -= 1 }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(dateDisplay, style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                            Text("Date Key: $dateIso", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { if (dayOffset < 0) dayOffset += 1 }, enabled = dayOffset < 0) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                        }
                    }

                    if (canEdit) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (targetType == "STUDENT") activeStudents.forEach { draftStatuses[it.id] = "PRESENT" }
                                    else activeTeachers.forEach { draftStatuses[it.id] = "PRESENT" }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("All Present")
                            }
                            Button(
                                onClick = {
                                    val records = if (targetType == "STUDENT") {
                                        activeStudents.map { s ->
                                            AttendanceEntity(
                                                personType = "STUDENT",
                                                personId = s.id,
                                                personName = s.fullName,
                                                groupLabel = s.currentClass,
                                                dateIso = dateIso,
                                                monthKey = monthKeyForDay,
                                                status = draftStatuses[s.id] ?: "PRESENT"
                                            )
                                        }
                                    } else {
                                        activeTeachers.map { t ->
                                            AttendanceEntity(
                                                personType = "TEACHER",
                                                personId = t.id,
                                                personName = t.fullName,
                                                groupLabel = t.subjects,
                                                dateIso = dateIso,
                                                monthKey = monthKeyForDay,
                                                status = draftStatuses[t.id] ?: "PRESENT"
                                            )
                                        }
                                    }
                                    onSaveDailyAttendance(records)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                modifier = Modifier.weight(1f).testTag("save_attendance_button")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Roll")
                            }
                        }
                    }
                }
            }

            if (targetType == "STUDENT") {
                if (activeStudents.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Default.FactCheck, "No Active Students", "Select a class with active students.")
                    }
                } else {
                    items(activeStudents, key = { "stu_${it.id}" }) { student ->
                        AttendanceRowCard(
                            name = student.fullName,
                            subtitle = "${student.registrationNumber} • ${student.currentClass}",
                            photoPath = student.photoPath,
                            selectedStatus = draftStatuses[student.id] ?: "PRESENT",
                            enabled = canEdit,
                            onSelectStatus = { draftStatuses[student.id] = it }
                        )
                    }
                }
            } else {
                if (activeTeachers.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Default.FactCheck, "No Active Teachers", "Register faculty members first.")
                    }
                } else {
                    items(activeTeachers, key = { "tch_${it.id}" }) { teacher ->
                        AttendanceRowCard(
                            name = teacher.fullName,
                            subtitle = "${teacher.employeeCode} • ${teacher.subjects}",
                            photoPath = teacher.photoPath,
                            selectedStatus = draftStatuses[teacher.id] ?: "PRESENT",
                            enabled = canEdit,
                            onSelectStatus = { draftStatuses[teacher.id] = it }
                        )
                    }
                }
            }
        } else {
            // Monthly Report
            item {
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { monthOffset -= 1 }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Text(reportMonthLabel, style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                        IconButton(onClick = { if (monthOffset < 0) monthOffset += 1 }, enabled = monthOffset < 0) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }
                }
            }

            val people = if (targetType == "STUDENT") {
                activeStudents.map { Triple(it.id, it.fullName, "${it.registrationNumber} • ${it.currentClass}") }
            } else {
                activeTeachers.map { Triple(it.id, it.fullName, "${it.employeeCode} • ${it.subjects}") }
            }

            if (people.isEmpty()) {
                item {
                    EmptyStateCard(Icons.Default.CheckCircle, "No Records", "No active records for monthly report.")
                }
            } else {
                items(people, key = { "rep_${targetType}_${it.first}" }) { (id, name, sub) ->
                    val recs = attendanceHistory.filter {
                        it.personType == targetType && it.personId == id && it.monthKey == reportMonthKey
                    }
                    val p = recs.count { it.status == "PRESENT" }
                    val a = recs.count { it.status == "ABSENT" }
                    val l = recs.count { it.status == "LEAVE" }
                    val total = recs.size
                    val pct = if (total > 0) (p.toFloat() / total.toFloat()) else 0f

                    CollegeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleMedium)
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                            }
                            Text(
                                text = "${(pct * 100).toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (pct >= 0.75f) EmeraldSuccess else AmberWarning
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                            color = if (pct >= 0.75f) EmeraldSuccess else AmberWarning,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Present: $p   •   Absent: $a   •   Leave: $l   •   Marked Days: $total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceRowCard(
    name: String,
    subtitle: String,
    photoPath: String?,
    selectedStatus: String,
    enabled: Boolean,
    onSelectStatus: (String) -> Unit
) {
    CollegeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonAvatar(name = name, photoPath = photoPath, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("PRESENT", EmeraldSoft, EmeraldSuccess),
                Triple("ABSENT", CrimsonSoft, CrimsonError),
                Triple("LEAVE", AmberSoft, AmberWarning)
            ).forEach { (status, bg, fg) ->
                val isSelected = selectedStatus == status
                FilterChip(
                    selected = isSelected,
                    onClick = { if (enabled) onSelectStatus(status) },
                    enabled = enabled,
                    label = {
                        Text(
                            text = status,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = bg,
                        selectedLabelColor = fg
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
