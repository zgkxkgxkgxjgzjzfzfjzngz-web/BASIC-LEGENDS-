package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.FeeRecordEntity
import com.example.data.db.SchoolSettingsEntity
import com.example.data.db.StudentEntity
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightBlueContainer
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FeesScreen(
    feeRecords: List<FeeRecordEntity>,
    students: List<StudentEntity>,
    settings: SchoolSettingsEntity,
    canModifyFees: Boolean,
    onCreateVoucher: (
        student: StudentEntity,
        monthLabel: String,
        tuitionAmount: Double,
        extraCharges: Double,
        discountAmount: Double,
        dueDateIso: String
    ) -> Unit,
    onSubmitPayment: (FeeRecordEntity, Double) -> Unit
) {
    val context = LocalContext.current
    var filterStatus by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var payTarget by remember { mutableStateOf<FeeRecordEntity?>(null) }
    var receiptTarget by remember { mutableStateOf<FeeRecordEntity?>(null) }

    val totalCollected = remember(feeRecords) { feeRecords.sumOf { it.paidAmount } }
    val totalPending = remember(feeRecords) { feeRecords.sumOf { (it.totalPayable - it.paidAmount).coerceAtLeast(0.0) } }

    val filtered = remember(feeRecords, filterStatus) {
        if (filterStatus == "ALL") feeRecords else feeRecords.filter { it.status == filterStatus }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Fees & Finance",
                subtitle = "Vouchers, fee submission, scholarships & official receipts",
                action = {
                    if (canModifyFees) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier.testTag("create_voucher_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Voucher")
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CollegeCard(modifier = Modifier.weight(1f), containerColor = LightBlueContainer.copy(alpha = 0.6f)) {
                    Text("Collected", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                    Text(formatCurrency(totalCollected), style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                }
                CollegeCard(modifier = Modifier.weight(1f), containerColor = LightBlueContainer.copy(alpha = 0.6f)) {
                    Text("Pending Dues", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                    Text(formatCurrency(totalPending), style = MaterialTheme.typography.titleLarge, color = AmberWarning)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "PENDING", "PARTIAL", "PAID").forEach { st ->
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
                    icon = Icons.Default.AccountBalanceWallet,
                    title = "No Fee Vouchers Found",
                    description = "Generate a monthly fee voucher using the New Voucher button."
                )
            }
        } else {
            items(filtered, key = { it.id }) { rec ->
                val balance = (rec.totalPayable - rec.paidAmount).coerceAtLeast(0.0)
                CollegeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${rec.registrationNumber} • ${rec.className} • ${rec.monthLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalBlue
                            )
                            Text(
                                text = "Voucher: ${rec.voucherNumber}" + (rec.receiptNumber?.let { " • Receipt: $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(label = rec.status, statusType = rec.status)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Payable: ${formatCurrency(rec.totalPayable)}", style = MaterialTheme.typography.bodySmall)
                        Text("Paid: ${formatCurrency(rec.paidAmount)}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                        Text(
                            "Due: ${formatCurrency(balance)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (balance > 0) CrimsonError else EmeraldSuccess
                        )
                    }
                    if (rec.discountAmount > 0) {
                        Text(
                            text = "Scholarship/Discount Applied: -${formatCurrency(rec.discountAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { receiptTarget = rec },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (rec.status == "PAID") "Receipt" else "Voucher")
                        }
                        if (canModifyFees && balance > 0) {
                            Button(
                                onClick = { payTarget = rec },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier.weight(1f).testTag("pay_fee_${rec.id}")
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Collect Fee")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateFeeVoucherDialog(
            students = students.filter { it.status == "ACTIVE" },
            settings = settings,
            onDismiss = { showCreateDialog = false },
            onSave = { student, month, tuition, extra, discount, due ->
                onCreateVoucher(student, month, tuition, extra, discount, due)
                showCreateDialog = false
            }
        )
    }

    payTarget?.let { rec ->
        val balance = (rec.totalPayable - rec.paidAmount).coerceAtLeast(0.0)
        var amountInput by remember { mutableStateOf(balance.toInt().toString()) }
        val amountVal = amountInput.toDoubleOrNull() ?: 0.0

        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text("Fee Submission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${rec.studentName} (${rec.voucherNumber})", style = MaterialTheme.typography.titleMedium)
                    Text("Remaining Balance: ${formatCurrency(balance)}", style = MaterialTheme.typography.bodyMedium, color = RoyalBlue)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount Paying Now") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (amountVal > 0) {
                            onSubmitPayment(rec, amountVal)
                            payTarget = null
                        }
                    },
                    enabled = amountVal > 0 && amountVal <= balance + 0.01,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) { Text("Confirm Payment") }
            },
            dismissButton = { TextButton(onClick = { payTarget = null }) { Text("Cancel") } }
        )
    }

    receiptTarget?.let { rec ->
        val balance = (rec.totalPayable - rec.paidAmount).coerceAtLeast(0.0)
        AlertDialog(
            onDismissRequest = { receiptTarget = null },
            title = {
                Column {
                    Text("THE BASICS COLLEGE", style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                    Text(
                        text = if (rec.receiptNumber != null) "Official Fee Receipt" else "Official Fee Voucher",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBlue
                    )
                }
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReceiptLine("Voucher No", rec.voucherNumber)
                        if (rec.receiptNumber != null) ReceiptLine("Receipt No", rec.receiptNumber)
                        ReceiptLine("Student", rec.studentName)
                        ReceiptLine("Reg No", rec.registrationNumber)
                        ReceiptLine("Class", rec.className)
                        ReceiptLine("Billing Month", rec.monthLabel)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        ReceiptLine("Tuition Fee", formatCurrency(rec.tuitionAmount))
                        ReceiptLine("Exam / Lab Charges", formatCurrency(rec.extraCharges))
                        ReceiptLine("Scholarship / Discount", "-${formatCurrency(rec.discountAmount)}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        ReceiptLine("Total Payable", formatCurrency(rec.totalPayable), bold = true)
                        ReceiptLine("Amount Paid", formatCurrency(rec.paidAmount), bold = true)
                        ReceiptLine("Balance Due", formatCurrency(balance), bold = true)
                        ReceiptLine("Status", rec.status)
                        if (rec.paidAt != null) ReceiptLine("Paid On", formatDateShort(rec.paidAt))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareText = buildString {
                            appendLine("THE BASICS COLLEGE — FEE ${if (rec.receiptNumber != null) "RECEIPT" else "VOUCHER"}")
                            appendLine("Voucher: ${rec.voucherNumber}")
                            if (rec.receiptNumber != null) appendLine("Receipt: ${rec.receiptNumber}")
                            appendLine("Student: ${rec.studentName} (${rec.registrationNumber})")
                            appendLine("Class: ${rec.className} | Month: ${rec.monthLabel}")
                            appendLine("Total Payable: ${formatCurrency(rec.totalPayable)}")
                            appendLine("Paid: ${formatCurrency(rec.paidAmount)} | Due: ${formatCurrency(balance)}")
                            appendLine("Status: ${rec.status}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Fee Voucher ${rec.voucherNumber}")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Receipt"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            },
            dismissButton = { TextButton(onClick = { receiptTarget = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun ReceiptLine(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CreateFeeVoucherDialog(
    students: List<StudentEntity>,
    settings: SchoolSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (StudentEntity, String, Double, Double, Double, String) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var monthLabel by remember { mutableStateOf(SimpleDateFormat("MMM yyyy", Locale.US).format(Date())) }
    var extraCharges by remember { mutableStateOf("0") }
    var customDiscount by remember {
        val s = selectedStudent
        val initDisc = if (s != null) settings.feeForClass(s.currentClass) * (s.scholarshipPercent / 100.0) else 0.0
        mutableStateOf(initDisc.toInt().toString())
    }
    var dueDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 86400000L * 10))) }

    val tuition = selectedStudent?.let { settings.feeForClass(it.currentClass) } ?: 0.0
    val extra = extraCharges.toDoubleOrNull() ?: 0.0
    val discount = customDiscount.toDoubleOrNull() ?: 0.0
    val netTotal = (tuition + extra - discount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generate Fee Voucher") },
        text = {
            if (students.isEmpty()) {
                Text("No active students available.")
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Select Student", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.id == st.id,
                                onClick = {
                                    selectedStudent = st
                                    val autoDisc = settings.feeForClass(st.currentClass) * (st.scholarshipPercent / 100.0)
                                    customDiscount = autoDisc.toInt().toString()
                                },
                                label = { Text("${st.fullName} (${st.currentClass})") }
                            )
                        }
                    }
                    OutlinedTextField(value = monthLabel, onValueChange = { monthLabel = it }, label = { Text("Billing Month") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Class Tuition (Auto): ${formatCurrency(tuition)}", style = MaterialTheme.typography.bodyMedium, color = RoyalBlue)
                    OutlinedTextField(
                        value = extraCharges,
                        onValueChange = { extraCharges = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Lab / Exam / Misc Charges") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customDiscount,
                        onValueChange = { customDiscount = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Discount / Scholarship Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Net Payable: ${formatCurrency(netTotal)}", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = selectedStudent ?: return@Button
                    onSave(st, monthLabel, tuition, extra, discount, dueDate)
                },
                enabled = selectedStudent != null && monthLabel.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Generate") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
