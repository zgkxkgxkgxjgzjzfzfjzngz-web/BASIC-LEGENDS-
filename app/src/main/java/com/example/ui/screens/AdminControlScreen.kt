package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.db.AccessAccountEntity
import com.example.data.db.BackupLogEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.security.AppModule
import com.example.security.SecurityUtils
import com.example.ui.components.CollegeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDateShort
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminControlScreen(
    accounts: List<AccessAccountEntity>,
    settings: SchoolSettingsEntity,
    backupLogs: List<BackupLogEntity>,
    canManageSettings: Boolean,
    canManageBackups: Boolean,
    onUpdatePassword: (slotId: Int, newPassword: String) -> Unit,
    onResetPassword: (slotId: Int) -> Unit,
    onUpdatePermissions: (slotId: Int, roleName: String, enabled: Boolean, modules: Set<AppModule>) -> Unit,
    onSaveSettings: (SchoolSettingsEntity) -> Unit,
    onRunManualBackup: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri) -> Unit
) {
    var passwordTarget by remember { mutableStateOf<AccessAccountEntity?>(null) }
    var permissionTarget by remember { mutableStateOf<AccessAccountEntity?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreBackup(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (canManageSettings) {
            item {
                SectionHeader(
                    title = "Password & Permission Control",
                    subtitle = "5 access slots • Passwords are salted & hashed, never displayed"
                )
            }

            items(accounts, key = { it.id }) { account ->
                val activeModules = remember(account.permissionsCsv) {
                    SecurityUtils.parsePermissions(account.permissionsCsv)
                }
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Password ${account.id} • ${account.roleName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepNavy
                            )
                            Text(
                                text = "${activeModules.size} modules permitted • ${if (account.isCustomPassword) "Custom Password Set" else "Protected Hash Active"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            label = if (account.isEnabled) "ACTIVE" else "DISABLED",
                            statusType = if (account.isEnabled) "ACTIVE" else "DISABLED"
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { passwordTarget = account },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier.weight(1f).testTag("change_pwd_${account.id}")
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Password", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onResetPassword(account.id) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { permissionTarget = account },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Access", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item {
                SchoolSettingsCard(settings = settings, onSave = onSaveSettings)
            }
        }

        if (canManageBackups) {
            item {
                SectionHeader(
                    title = "Database Backups & Security",
                    subtitle = "Automatic snapshots, JSON export & full database restore"
                )
                Spacer(Modifier.height(8.dp))
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Automatic Local Backup", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Last backup: ${formatDateShort(settings.lastBackupAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                        }
                        Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onRunManualBackup,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        modifier = Modifier.fillMaxWidth().testTag("run_backup_button")
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Run Backup Snapshot Now")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportLauncher.launch("the_basics_college_backup_$stamp.json")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("export_backup_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                restoreLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("restore_backup_button")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore JSON")
                        }
                    }
                }
            }

            item {
                Text("Recent Security & Backup Activity", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
            }
            items(backupLogs.take(10), key = { it.id }) { log ->
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = log.type, statusType = if (log.type == "RESTORE") "EXAMS" else "ACTIVE")
                        Text(formatDateShort(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(log.summary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    passwordTarget?.let { acc ->
        var newPwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }
        val mismatch = confirmPwd.isNotEmpty() && newPwd != confirmPwd

        AlertDialog(
            onDismissRequest = { passwordTarget = null },
            title = { Text("Change Password — Slot ${acc.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Role: ${acc.roleName}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPwd,
                        onValueChange = { confirmPwd = it },
                        label = { Text("Confirm New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatch,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (mismatch) {
                        Text("Passwords do not match", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePassword(acc.id, newPwd)
                        passwordTarget = null
                    },
                    enabled = newPwd.isNotBlank() && newPwd == confirmPwd,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Update Password") }
            },
            dismissButton = { TextButton(onClick = { passwordTarget = null }) { Text("Cancel") } }
        )
    }

    permissionTarget?.let { acc ->
        var roleName by remember { mutableStateOf(acc.roleName) }
        var enabled by remember { mutableStateOf(acc.isEnabled) }
        val selectedModules = remember {
            mutableStateListOf<AppModule>().apply {
                addAll(SecurityUtils.parsePermissions(acc.permissionsCsv))
            }
        }

        AlertDialog(
            onDismissRequest = { permissionTarget = null },
            title = { Text("Permissions — Password ${acc.id}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = roleName,
                        onValueChange = { roleName = it },
                        label = { Text("Role Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (acc.id != 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Account Enabled", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = enabled, onCheckedChange = { enabled = it })
                        }
                    }
                    HorizontalDivider()
                    Text("Permitted Modules", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    AppModule.entries.forEach { module ->
                        val checked = module in selectedModules
                        val lockedForSlot1 = acc.id == 1
                        val lockedDash = module == AppModule.DASHBOARD
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                enabled = !lockedForSlot1 && !lockedDash,
                                onCheckedChange = { isChecked ->
                                    if (isChecked && module !in selectedModules) selectedModules.add(module)
                                    else if (!isChecked) selectedModules.remove(module)
                                }
                            )
                            Column {
                                Text(module.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(module.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePermissions(acc.id, roleName, enabled, selectedModules.toSet())
                        permissionTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Save Access") }
            },
            dismissButton = { TextButton(onClick = { permissionTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SchoolSettingsCard(
    settings: SchoolSettingsEntity,
    onSave: (SchoolSettingsEntity) -> Unit
) {
    var collegeName by remember(settings) { mutableStateOf(settings.collegeName) }
    var motto by remember(settings) { mutableStateOf(settings.motto) }
    var session by remember(settings) { mutableStateOf(settings.academicSession) }
    var phone by remember(settings) { mutableStateOf(settings.contactPhone) }
    var fee9 by remember(settings) { mutableStateOf(settings.feeGrade9.toInt().toString()) }
    var fee10 by remember(settings) { mutableStateOf(settings.feeGrade10.toInt().toString()) }
    var fee1st by remember(settings) { mutableStateOf(settings.feeFirstYear.toInt().toString()) }
    var fee2nd by remember(settings) { mutableStateOf(settings.feeSecondYear.toInt().toString()) }
    var feeBscs by remember(settings) { mutableStateOf(settings.feeBscs.toInt().toString()) }
    var autoBackup by remember(settings) { mutableStateOf(settings.autoBackupEnabled) }

    CollegeCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DeepNavy)
            Spacer(Modifier.width(8.dp))
            Text("School & Fee Structure Settings", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = collegeName, onValueChange = { collegeName = it }, label = { Text("Institution Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = motto, onValueChange = { motto = it }, label = { Text("Motto / Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = session, onValueChange = { session = it }, label = { Text("Academic Session") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fee9, onValueChange = { fee9 = it.filter(Char::isDigit) }, label = { Text("Grade 9 Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = fee10, onValueChange = { fee10 = it.filter(Char::isDigit) }, label = { Text("Grade 10 Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fee1st, onValueChange = { fee1st = it.filter(Char::isDigit) }, label = { Text("1st Year Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = fee2nd, onValueChange = { fee2nd = it.filter(Char::isDigit) }, label = { Text("2nd Year Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = feeBscs, onValueChange = { feeBscs = it.filter(Char::isDigit) }, label = { Text("BS Computer Science Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Enable Automatic Data Backup", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = autoBackup, onCheckedChange = { autoBackup = it })
            }

            Button(
                onClick = {
                    onSave(
                        settings.copy(
                            collegeName = collegeName.ifBlank { "THE BASICS COLLEGE" },
                            motto = motto,
                            academicSession = session,
                            contactPhone = phone,
                            feeGrade9 = fee9.toDoubleOrNull() ?: settings.feeGrade9,
                            feeGrade10 = fee10.toDoubleOrNull() ?: settings.feeGrade10,
                            feeFirstYear = fee1st.toDoubleOrNull() ?: settings.feeFirstYear,
                            feeSecondYear = fee2nd.toDoubleOrNull() ?: settings.feeSecondYear,
                            feeBscs = feeBscs.toDoubleOrNull() ?: settings.feeBscs,
                            autoBackupEnabled = autoBackup
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save School Settings")
            }
        }
    }
}
