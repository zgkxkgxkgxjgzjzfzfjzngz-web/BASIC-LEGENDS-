package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.db.AccessAccountEntity
import com.example.security.AppModule
import com.example.security.SecurityUtils
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LightBlueContainer
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.CollegeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPortalShell(
    account: AccessAccountEntity,
    viewModel: CollegeViewModel
) {
    val permittedSet = remember(account.permissionsCsv) {
        SecurityUtils.parsePermissions(account.permissionsCsv)
    }
    val permittedList = remember(permittedSet) {
        AppModule.entries.filter { it in permittedSet }
    }

    var currentModule by remember(account.id) {
        mutableStateOf(permittedList.firstOrNull() ?: AppModule.DASHBOARD)
    }
    LaunchedEffect(permittedSet) {
        if (currentModule !in permittedSet) {
            currentModule = permittedList.firstOrNull() ?: AppModule.DASHBOARD
        }
    }

    // Return to Dashboard on hardware/gesture Back from any secondary module
    BackHandler(enabled = currentModule != AppModule.DASHBOARD && AppModule.DASHBOARD in permittedSet) {
        currentModule = AppModule.DASHBOARD
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val admissions by viewModel.admissions.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val attendance by viewModel.attendance.collectAsStateWithLifecycle()
    val feeRecords by viewModel.feeRecords.collectAsStateWithLifecycle()
    val salaryRecords by viewModel.salaryRecords.collectAsStateWithLifecycle()
    val examRecords by viewModel.examRecords.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val backupLogs by viewModel.backupLogs.collectAsStateWithLifecycle()

    var showModulesSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_college_crest),
                                contentDescription = "College Crest",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentModule.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${settings.collegeName} • ${account.roleName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBFDBFE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Lock & Sign Out"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    val primaryTabs = permittedList.take(4)
                    val hasMore = permittedList.size > 4
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        primaryTabs.forEach { module ->
                            val selected = currentModule == module
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentModule = module },
                                icon = { Icon(moduleIcon(module), contentDescription = module.label) },
                                label = {
                                    Text(
                                        text = shortLabel(module),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepNavy,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = LightBlueContainer
                                ),
                                modifier = Modifier.testTag("nav_${module.name.lowercase()}")
                            )
                        }
                        if (hasMore) {
                            val moreSelected = currentModule !in primaryTabs
                            NavigationBarItem(
                                selected = moreSelected,
                                onClick = { showModulesSheet = true },
                                icon = { Icon(Icons.Default.Apps, contentDescription = "All Modules") },
                                label = { Text("Modules", maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepNavy,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = LightBlueContainer
                                ),
                                modifier = Modifier.testTag("nav_modules_more")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            permittedList.forEach { module ->
                                NavigationRailItem(
                                    selected = currentModule == module,
                                    onClick = { currentModule = module },
                                    icon = { Icon(moduleIcon(module), contentDescription = module.label) },
                                    label = { Text(shortLabel(module), maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = DeepNavy,
                                        selectedTextColor = DeepNavy,
                                        indicatorColor = LightBlueContainer
                                    ),
                                    modifier = Modifier.testTag("rail_${module.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 1040.dp).fillMaxSize()) {
                        Crossfade(targetState = currentModule, label = "module_switch") { mod ->
                            when (mod) {
                                AppModule.DASHBOARD -> DashboardScreen(
                                    metrics = metrics,
                                    settings = settings,
                                    notices = notices,
                                    roleName = account.roleName,
                                    permittedModules = permittedSet,
                                    onNavigateToModule = { if (it in permittedSet) currentModule = it },
                                    onAddNotice = { t, m, c -> viewModel.addNotice(t, m, c) },
                                    onDeleteNotice = { viewModel.deleteNotice(it) }
                                )

                                AppModule.ADMISSIONS -> AdmissionsScreen(
                                    admissions = admissions,
                                    canApproveOrReject = account.id == 1 || account.id == 2 || AppModule.ADMIN_SETTINGS in permittedSet,
                                    onPersistPhoto = { uri -> viewModel.persistPhoto(uri, "adm") },
                                    onSubmitAdmission = { n, d, g, p, e, a, gn, gr, gp, gi, tc, sec, ph ->
                                        viewModel.submitAdmission(n, d, g, p, e, a, gn, gr, gp, gi, tc, sec, ph)
                                    },
                                    onApprove = { adm, sch -> viewModel.approveAdmission(adm, sch) },
                                    onReject = { adm, rem -> viewModel.rejectAdmission(adm, rem) }
                                )

                                AppModule.STUDENTS -> StudentsScreen(
                                    students = students,
                                    attendance = attendance,
                                    fees = feeRecords,
                                    exams = examRecords,
                                    canEdit = account.id in listOf(1, 2, 5) || AppModule.ADMIN_SETTINGS in permittedSet,
                                    onPersistPhoto = { uri -> viewModel.persistPhoto(uri, "stu") },
                                    onSaveStudent = { viewModel.saveStudent(it) },
                                    onPromoteStudent = { viewModel.promoteStudent(it) },
                                    onTransferStudent = { viewModel.transferStudent(it) }
                                )

                                AppModule.TEACHERS -> TeachersScreen(
                                    teachers = teachers,
                                    attendance = attendance,
                                    salaryRecords = salaryRecords,
                                    canEditTeachers = account.id in listOf(1, 2) || AppModule.ADMIN_SETTINGS in permittedSet,
                                    canProcessSalary = account.id in listOf(1, 3) || AppModule.FEES in permittedSet,
                                    onPersistPhoto = { uri -> viewModel.persistPhoto(uri, "tch") },
                                    onSaveTeacher = { viewModel.saveTeacher(it) },
                                    onPaySalary = { t, m, b, d -> viewModel.paySalary(t, m, b, d) }
                                )

                                AppModule.ATTENDANCE -> AttendanceScreen(
                                    students = students,
                                    teachers = teachers,
                                    attendanceHistory = attendance,
                                    canEdit = account.id in listOf(1, 2, 4),
                                    onSaveDailyAttendance = { viewModel.saveDailyAttendance(it) }
                                )

                                AppModule.FEES -> FeesScreen(
                                    feeRecords = feeRecords,
                                    students = students,
                                    settings = settings,
                                    canModifyFees = account.id in listOf(1, 3) || AppModule.FEES in permittedSet,
                                    onCreateVoucher = { st, m, t, ex, d, due ->
                                        viewModel.createFeeVoucher(st, m, t, ex, d, due)
                                    },
                                    onSubmitPayment = { rec, amt -> viewModel.submitFeePayment(rec, amt) }
                                )

                                AppModule.EXAMS -> ExamsScreen(
                                    examRecords = examRecords,
                                    students = students,
                                    canEnterMarks = account.id in listOf(1, 2, 4) || AppModule.EXAMS in permittedSet,
                                    onSaveExamMarks = { exName, st, marks ->
                                        viewModel.saveExamMarks(exName, st, marks)
                                    }
                                )

                                AppModule.ADMIN_SETTINGS, AppModule.BACKUPS -> AdminControlScreen(
                                    accounts = accounts,
                                    settings = settings,
                                    backupLogs = backupLogs,
                                    canManageSettings = AppModule.ADMIN_SETTINGS in permittedSet,
                                    canManageBackups = AppModule.BACKUPS in permittedSet || AppModule.ADMIN_SETTINGS in permittedSet,
                                    onUpdatePassword = { slot, pwd -> viewModel.updateAccountPassword(slot, pwd) },
                                    onResetPassword = { slot -> viewModel.resetAccountPassword(slot) },
                                    onUpdatePermissions = { slot, name, en, mods ->
                                        viewModel.updateAccountPermissions(slot, name, en, mods)
                                    },
                                    onSaveSettings = { viewModel.saveSettings(it) },
                                    onRunManualBackup = { viewModel.runManualBackup() },
                                    onExportBackup = { uri -> viewModel.exportBackup(uri) },
                                    onRestoreBackup = { uri -> viewModel.restoreBackup(uri) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showModulesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showModulesSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Permitted Modules (${account.roleName})",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepNavy
                )
                Spacer(Modifier.height(4.dp))
                permittedList.forEach { module ->
                    val isCurrent = currentModule == module
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) LightBlueContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentModule = module
                                showModulesSheet = false
                            }
                            .testTag("sheet_nav_${module.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(moduleIcon(module), contentDescription = module.label, tint = DeepNavy)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(module.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = DeepNavy)
                                Text(module.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

private fun moduleIcon(module: AppModule): ImageVector = when (module) {
    AppModule.DASHBOARD -> Icons.Default.Dashboard
    AppModule.ADMISSIONS -> Icons.Default.HowToReg
    AppModule.STUDENTS -> Icons.Default.School
    AppModule.TEACHERS -> Icons.Default.Badge
    AppModule.ATTENDANCE -> Icons.Default.FactCheck
    AppModule.FEES -> Icons.Default.AccountBalanceWallet
    AppModule.EXAMS -> Icons.Default.Assessment
    AppModule.ADMIN_SETTINGS -> Icons.Default.AdminPanelSettings
    AppModule.BACKUPS -> Icons.Default.Backup
}

private fun shortLabel(module: AppModule): String = when (module) {
    AppModule.DASHBOARD -> "Home"
    AppModule.ADMISSIONS -> "Admit"
    AppModule.STUDENTS -> "Students"
    AppModule.TEACHERS -> "Faculty"
    AppModule.ATTENDANCE -> "Attend"
    AppModule.FEES -> "Fees"
    AppModule.EXAMS -> "Exams"
    AppModule.ADMIN_SETTINGS -> "Admin"
    AppModule.BACKUPS -> "Backups"
}
