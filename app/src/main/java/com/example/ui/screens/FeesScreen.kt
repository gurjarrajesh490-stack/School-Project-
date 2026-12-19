package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.FeePaymentEntity
import com.example.data.StudentEntity
import com.example.data.UpiPaymentRequestEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PastelKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft

@Composable
fun FeesScreen(
    state: PlaySchoolUiState,
    preselectedStudentForPayment: StudentEntity? = null,
    onClearPreselectedPayment: () -> Unit = {},
    onRecordPayment: (StudentEntity, Int, String, String) -> Unit,
    onApproveUpiRequest: (UpiPaymentRequestEntity) -> Unit = {},
    onRejectUpiRequest: (UpiPaymentRequestEntity) -> Unit = {},
    onViewReceipt: (FeePaymentEntity) -> Unit,
    onQuickWhatsApp: (StudentEntity) -> Unit
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Dues, 1 = Receipts, 2 = UPI
    var paymentTarget by remember(preselectedStudentForPayment) {
        mutableStateOf(preselectedStudentForPayment)
    }
    val pendingUpiCount = state.pendingUpiCount()

    val sortedStudents = state.filteredStudents.sortedByDescending { it.dueAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PastelKpiCard(
                    title = "Fee Collected",
                    value = DateUtils.formatInr(state.totalCollectedFees(), state.settings.currencySymbol),
                    subtitle = "${state.filteredPayments.size} Receipts",
                    icon = Icons.Default.AccountBalanceWallet,
                    bgColor = PastelMintBg,
                    accentColor = PastelMintAccent,
                    modifier = Modifier.weight(1f)
                )
                PastelKpiCard(
                    title = "Pending Dues",
                    value = DateUtils.formatInr(state.totalPendingFees(), state.settings.currencySymbol),
                    subtitle = "${state.filteredStudents.count { it.dueAmount > 0 }} Students",
                    icon = Icons.Default.WarningAmber,
                    bgColor = PastelPeachBg,
                    accentColor = PastelPeachAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pendingUpiCount > 0 && activeSubTab != 2) {
            item {
                Surface(
                    color = PastelAmberBg,
                    shape = RoundedCornerShape(16.dp),
                    onClick = { activeSubTab = 2 },
                    modifier = Modifier.fillMaxWidth().testTag("upi_pending_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = PastelAmberAccent)
                            Column {
                                Text(
                                    text = "$pendingUpiCount Pending UPI Payment${if (pendingUpiCount > 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Tap to verify UTR & auto-generate receipt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PastelAmberAccent
                                )
                            }
                        }
                        Text("Review", style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("fees_tab_dues")
                ) {
                    Text("Dues (${sortedStudents.size})", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("fees_tab_receipts")
                ) {
                    Text("Receipts (${state.filteredPayments.size})", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeSubTab == 2,
                    onClick = { activeSubTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("fees_tab_upi")
                ) {
                    Text(if (pendingUpiCount > 0) "UPI ($pendingUpiCount)" else "UPI", maxLines = 1)
                }
            }
        }

        if (activeSubTab == 0) {
            if (sortedStudents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "No student fee accounts",
                        subtitle = "Enroll students to track membership fees and receipts."
                    )
                }
            } else {
                items(sortedStudents, key = { it.id }) { student ->
                    val progress = if (student.planFee > 0) {
                        (student.paidAmount.toFloat() / student.planFee.toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${student.batch} • ${student.membershipPlan} • Renew ${DateUtils.formatShort(student.expiryDate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(status = student.status)
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = if (student.dueAmount == 0) PastelMintAccent else RoyalBlue,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Paid: ${DateUtils.formatInr(student.paidAmount, state.settings.currencySymbol)} / ${DateUtils.formatInr(student.planFee, state.settings.currencySymbol)}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = if (student.dueAmount > 0) "Due: ${DateUtils.formatInr(student.dueAmount, state.settings.currencySymbol)}" else "Fully Paid",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (student.dueAmount > 0) MaterialTheme.colorScheme.error else PastelMintAccent
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { paymentTarget = student },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("record_fee_${student.id}")
                                ) {
                                    Icon(Icons.Default.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (student.dueAmount > 0) "Record Payment" else "Add Renewal Fee", style = MaterialTheme.typography.labelMedium)
                                }
                                if (student.dueAmount > 0 || student.status == "EXPIRING_SOON") {
                                    FilledTonalButton(
                                        onClick = { onQuickWhatsApp(student) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = WhatsAppSoft,
                                            contentColor = WhatsAppGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("fees_remind_${student.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remind", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == 1) {
            if (state.filteredPayments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "No receipts yet",
                        subtitle = "Recorded payments automatically generate branded printable receipts."
                    )
                }
            } else {
                items(state.filteredPayments, key = { it.id }) { payment ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(payment.studentName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${payment.receiptNo} • ${payment.paymentMode} • ${DateUtils.formatDisplay(payment.paymentDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${payment.planName} — ${payment.remarks}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = DateUtils.formatInr(payment.amount, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PastelMintAccent
                                )
                                OutlinedButton(
                                    onClick = { onViewReceipt(payment) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("open_receipt_${payment.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Receipt", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val requests = state.filteredUpiRequests
            if (requests.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.QrCode2,
                        title = "No UPI payment proofs yet",
                        subtitle = "When parents pay via UPI and submit their UTR number, it appears here for 1-tap approval."
                    )
                }
            } else {
                items(requests, key = { it.id }) { req ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (req.status == "PENDING") 1.5.dp else 1.dp,
                                color = if (req.status == "PENDING") PastelAmberAccent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.studentName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${state.branchName(req.branchId)} • ${req.submittedAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(status = req.status)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "UTR: ${req.utrNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalBlue
                                )
                                Text(
                                    text = DateUtils.formatInr(req.amount, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PastelMintAccent
                                )
                            }
                            if (req.note.isNotBlank()) {
                                Text(
                                    text = req.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (req.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onRejectUpiRequest(req) },
                                        modifier = Modifier.weight(1f).testTag("reject_upi_${req.id}")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = PastelRoseAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", color = PastelRoseAccent)
                                    }
                                    Button(
                                        onClick = { onApproveUpiRequest(req) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                                        modifier = Modifier.weight(1.4f).testTag("approve_upi_${req.id}")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve & Receipt")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (paymentTarget != null) {
        RecordPaymentDialog(
            student = paymentTarget!!,
            currency = state.settings.currencySymbol,
            onDismiss = {
                paymentTarget = null
                onClearPreselectedPayment()
            },
            onConfirm = { amount, mode, remarks ->
                onRecordPayment(paymentTarget!!, amount, mode, remarks)
                paymentTarget = null
                onClearPreselectedPayment()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordPaymentDialog(
    student: StudentEntity,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String) -> Unit
) {
    val suggested = if (student.dueAmount > 0) student.dueAmount else student.planFee
    var amountText by remember { mutableStateOf(suggested.toString()) }
    var paymentMode by remember { mutableStateOf("UPI") }
    var remarks by remember { mutableStateOf("${student.membershipPlan} Tuition Payment") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Fee Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${student.name} (${student.batch})\nPending Due: ${DateUtils.formatInr(student.dueAmount, currency)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount ($currency) — Full or Partial") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_amount_input")
                )
                if (student.dueAmount > 500) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { amountText = (student.dueAmount / 2).toString() }) {
                            Text("50% Partial")
                        }
                        TextButton(onClick = { amountText = student.dueAmount.toString() }) {
                            Text("Full Due")
                        }
                    }
                }
                Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "Cash", "Bank Transfer").forEach { mode ->
                        FilterChip(
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks / UPI Ref") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val amt = amountText.toIntOrNull() ?: 0
            Button(
                onClick = { if (amt > 0) onConfirm(amt, paymentMode, remarks) },
                enabled = amt > 0,
                modifier = Modifier.testTag("confirm_payment_button")
            ) {
                Text("Save & Generate Receipt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
