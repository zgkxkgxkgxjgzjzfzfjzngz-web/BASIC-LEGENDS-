package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.NoticeEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.security.AppModule
import com.example.ui.components.ClassEnrollmentBarChart
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeeDistributionRingChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightBlueContainer
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyAzure
import com.example.ui.viewmodel.DashboardMetrics

@Composable
fun DashboardScreen(
    metrics: DashboardMetrics,
    settings: SchoolSettingsEntity,
    notices: List<NoticeEntity>,
    roleName: String,
    permittedModules: Set<AppModule>,
    onNavigateToModule: (AppModule) -> Unit,
    onAddNotice: (title: String, message: String, category: String) -> Unit,
    onDeleteNotice: (NoticeEntity) -> Unit
) {
    var showAddNoticeDialog by remember { mutableStateOf(false) }

    val attendancePct = if (metrics.todayStudentTotal > 0) {
        ((metrics.todayStudentPresent.toFloat() / metrics.todayStudentTotal.toFloat()) * 100).toInt()
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_banner),
                        contentDescription = "The Basics College Campus",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MidnightNavy.copy(alpha = 0.92f),
                                        DeepNavy.copy(alpha = 0.78f),
                                        RoyalBlue.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SkyAzure.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Session ${settings.academicSession}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = roleName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = settings.collegeName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = settings.motto,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    }
                }
            }
        }

        // Quick Module Shortcuts
        item {
            val shortcuts = listOfNotNull(
                if (AppModule.ADMISSIONS in permittedModules) Triple(AppModule.ADMISSIONS, "Admissions", Icons.Default.PersonAdd) else null,
                if (AppModule.ATTENDANCE in permittedModules) Triple(AppModule.ATTENDANCE, "Attendance", Icons.Default.FactCheck) else null,
                if (AppModule.FEES in permittedModules) Triple(AppModule.FEES, "Collect Fee", Icons.Default.AccountBalanceWallet) else null,
                if (AppModule.EXAMS in permittedModules) Triple(AppModule.EXAMS, "Exams", Icons.Default.Assessment) else null,
                if (AppModule.STUDENTS in permittedModules) Triple(AppModule.STUDENTS, "Students", Icons.Default.School) else null,
                if (AppModule.TEACHERS in permittedModules) Triple(AppModule.TEACHERS, "Teachers", Icons.Default.Badge) else null
            )
            if (shortcuts.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    shortcuts.forEach { (module, title, icon) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LightBlueContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clickable { onNavigateToModule(module) }
                                .testTag("quick_nav_${module.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Icon(icon, contentDescription = title, tint = DeepNavy, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(title, style = MaterialTheme.typography.labelLarge, color = DeepNavy)
                            }
                        }
                    }
                }
            }
        }

        // 6 KPI Cards Grid
        item {
            SectionHeader(
                title = "Institutional Overview",
                subtitle = "Live statistics across campus departments"
            )
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth > 680.dp) 3 else 2
                val kpis = listOf(
                    KpiItem("Total Students", "${metrics.totalActiveStudents}", "Active Enrolled", Icons.Default.People, DeepNavy, AppModule.STUDENTS),
                    KpiItem("Total Teachers", "${metrics.totalActiveTeachers}", "Faculty Members", Icons.Default.Badge, RoyalBlue, AppModule.TEACHERS),
                    KpiItem("Today's Attendance", "$attendancePct%", "${metrics.todayStudentPresent}/${metrics.todayStudentTotal} Students • ${metrics.todayTeacherPresent}/${metrics.todayTeacherTotal} Staff", Icons.Default.CheckCircle, EmeraldSuccess, AppModule.ATTENDANCE),
                    KpiItem("Fee Collected", formatCurrency(metrics.totalFeeCollected), "Total Received", Icons.Default.AccountBalanceWallet, AcademicBlue, AppModule.FEES),
                    KpiItem("Pending Fees", formatCurrency(metrics.totalPendingFees), "Outstanding Dues", Icons.Default.PendingActions, AmberWarning, AppModule.FEES),
                    KpiItem("New Admissions", "${metrics.pendingAdmissions}", "Awaiting Review", Icons.Default.HowToReg, SkyAzure, AppModule.ADMISSIONS)
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    kpis.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                KpiCard(
                                    item = item,
                                    canOpen = item.targetModule in permittedModules,
                                    onClick = { onNavigateToModule(item.targetModule) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Monthly Statistics & Charts
        item {
            SectionHeader(
                title = "Monthly Analytics",
                subtitle = "Enrollment distribution & fee recovery"
            )
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val sideBySide = maxWidth > 720.dp
                if (sideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CollegeCard(modifier = Modifier.weight(1f)) {
                            Text("Class-wise Enrollment", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                            Spacer(Modifier.height(12.dp))
                            ClassEnrollmentBarChart(data = metrics.classCounts)
                        }
                        CollegeCard(modifier = Modifier.weight(1f)) {
                            Text("Fee Collection Breakdown", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                            Spacer(Modifier.height(12.dp))
                            FeeDistributionRingChart(
                                paidFull = metrics.feeStatusTotals.first,
                                paidPartial = metrics.feeStatusTotals.second,
                                pending = metrics.feeStatusTotals.third
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CollegeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Class-wise Enrollment", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                            Spacer(Modifier.height(12.dp))
                            ClassEnrollmentBarChart(data = metrics.classCounts)
                        }
                        CollegeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Fee Collection Breakdown", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                            Spacer(Modifier.height(12.dp))
                            FeeDistributionRingChart(
                                paidFull = metrics.feeStatusTotals.first,
                                paidPartial = metrics.feeStatusTotals.second,
                                pending = metrics.feeStatusTotals.third
                            )
                        }
                    }
                }
            }
        }

        // Important Notifications
        item {
            SectionHeader(
                title = "Important Notifications",
                subtitle = "Campus announcements & official circulars",
                action = {
                    if (AppModule.ADMIN_SETTINGS in permittedModules || AppModule.ADMISSIONS in permittedModules) {
                        Button(
                            onClick = { showAddNoticeDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_notice_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Post Notice", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            if (notices.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Campaign,
                    title = "No Active Notices",
                    description = "Campus announcements posted by administration will appear here."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    notices.forEach { notice ->
                        CollegeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(label = notice.category, statusType = notice.category)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatDateShort(notice.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (AppModule.ADMIN_SETTINGS in permittedModules) {
                                        IconButton(
                                            onClick = { onDeleteNotice(notice) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete notice",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = notice.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Issued by ${notice.postedByRole}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddNoticeDialog) {
        AddNoticeDialog(
            onDismiss = { showAddNoticeDialog = false },
            onSave = { title, msg, cat ->
                onAddNotice(title, msg, cat)
                showAddNoticeDialog = false
            }
        )
    }
}

private data class KpiItem(
    val title: String,
    val value: String,
    val caption: String,
    val icon: ImageVector,
    val accent: Color,
    val targetModule: AppModule
)

@Composable
private fun KpiCard(
    item: KpiItem,
    canOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CollegeCard(
        modifier = modifier.then(if (canOpen) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = item.accent.copy(alpha = 0.12f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = item.caption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddNoticeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("GENERAL") }
    val categories = listOf("GENERAL", "EXAMS", "FEES", "ADMISSIONS")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Official Notice", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Details / Announcement") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, message, category) },
                enabled = title.isNotBlank() && message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
