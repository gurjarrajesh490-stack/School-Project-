package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft

@Composable
fun StudentsScreen(
    state: PlaySchoolUiState,
    onSaveStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (Int) -> Unit,
    onQuickCollectFee: (StudentEntity) -> Unit,
    onQuickWhatsApp: (StudentEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBatch by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val batches = listOf("All") + state.activeBatches()
    val filtered = state.filteredStudents.filter { student ->
        val matchesQuery = searchQuery.isBlank() ||
            student.name.contains(searchQuery, ignoreCase = true) ||
            student.parentName.contains(searchQuery, ignoreCase = true) ||
            student.parentPhone.contains(searchQuery)
        val matchesBatch = selectedBatch == "All" || student.batch.equals(selectedBatch, ignoreCase = true)
        val matchesStatus = when (selectedStatus) {
            "Active" -> student.status == "ACTIVE"
            "Expiring" -> student.status == "EXPIRING_SOON"
            "Due" -> student.status == "DUE" || student.dueAmount > 0
            else -> true
        }
        matchesQuery && matchesBatch && matchesStatus
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search child, parent, or mobile…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("students_search_input")
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        batches.forEach { batch ->
                            FilterChip(
                                selected = selectedBatch == batch,
                                onClick = { selectedBatch = batch },
                                label = { Text(batch) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Active", "Expiring", "Due").forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Groups,
                        title = "No matching students",
                        subtitle = "Tap + Enroll Student to add a child to this branch."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { student ->
                    StudentCard(
                        student = student,
                        branchName = state.branchName(student.branchId),
                        currency = state.settings.currencySymbol,
                        attendancePct = state.monthlyAttendancePercentForStudent(student.id),
                        onEdit = { editingStudent = student },
                        onDelete = { onDeleteStudent(student.id) },
                        onCollectFee = { onQuickCollectFee(student) },
                        onRemind = { onQuickWhatsApp(student) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = RoyalBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_student_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Enroll student")
        }
    }

    if (showAddDialog || editingStudent != null) {
        StudentFormDialog(
            state = state,
            initial = editingStudent,
            onDismiss = {
                showAddDialog = false
                editingStudent = null
            },
            onSave = { student ->
                onSaveStudent(student)
                showAddDialog = false
                editingStudent = null
            }
        )
    }
}

@Composable
private fun StudentCard(
    student: StudentEntity,
    branchName: String,
    currency: String,
    attendancePct: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCollectFee: () -> Unit,
    onRemind: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PastelSkyBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.name.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = PastelSkyAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${student.batch} • ${student.ageYears} • $branchName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusPill(status = student.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Parent: ${student.parentName}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "WhatsApp: ${student.parentPhone} • PIN: ${student.parentPin}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${student.membershipPlan} Plan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Renew: ${DateUtils.formatShort(student.expiryDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (student.bloodGroup.isNotBlank() || student.dob.isNotBlank() ||
                (student.allergies.isNotBlank() && !student.allergies.equals("None", ignoreCase = true))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (student.dob.isNotBlank()) {
                        Surface(color = PastelAmberBg, shape = RoundedCornerShape(8.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Cake, contentDescription = null, tint = PastelAmberAccent, modifier = Modifier.size(12.dp))
                                Text(DateUtils.formatShort(student.dob), style = MaterialTheme.typography.labelSmall, color = PastelAmberAccent)
                            }
                        }
                    }
                    if (student.bloodGroup.isNotBlank()) {
                        Surface(color = PastelPeachBg, shape = RoundedCornerShape(8.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Bloodtype, contentDescription = null, tint = PastelPeachAccent, modifier = Modifier.size(12.dp))
                                Text(student.bloodGroup, style = MaterialTheme.typography.labelSmall, color = PastelPeachAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (student.allergies.isNotBlank() && !student.allergies.equals("None", ignoreCase = true)) {
                        Surface(color = PastelRoseBg, shape = RoundedCornerShape(8.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = PastelRoseAccent, modifier = Modifier.size(12.dp))
                                Text(student.allergies, style = MaterialTheme.typography.labelSmall, color = PastelRoseAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Paid: ${DateUtils.formatInr(student.paidAmount, currency)} / ${DateUtils.formatInr(student.planFee, currency)}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = if (student.dueAmount > 0) "Due: ${DateUtils.formatInr(student.dueAmount, currency)}" else "Attendance: $attendancePct%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (student.dueAmount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onCollectFee,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("student_pay_${student.id}")
                ) {
                    Icon(Icons.Default.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Collect Fee", style = MaterialTheme.typography.labelMedium)
                }

                FilledTonalButton(
                    onClick = onRemind,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = WhatsAppSoft,
                        contentColor = WhatsAppGreen
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("student_whatsapp_${student.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remind", style = MaterialTheme.typography.labelMedium)
                }

                IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit student")
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete student", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentFormDialog(
    state: PlaySchoolUiState,
    initial: StudentEntity?,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    val plans = state.activePlans()
    val batches = state.activeBatches()
    val lockedBranchId = (state.session as? UserSession.Principal)?.branchId
    val defaultBranchId = initial?.branchId
        ?: lockedBranchId
        ?: state.selectedBranchId
        ?: state.branches.firstOrNull()?.id ?: 1

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var ageYears by remember { mutableStateOf(initial?.ageYears ?: "3.0 yrs") }
    var branchId by remember { mutableIntStateOf(defaultBranchId) }
    var batch by remember { mutableStateOf(initial?.batch ?: batches.first()) }
    var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone ?: "") }
    var parentPin by remember { mutableStateOf(initial?.parentPin ?: "1234") }
    var selectedPlanName by remember { mutableStateOf(initial?.membershipPlan ?: plans.first().name) }
    var paidAmountText by remember { mutableStateOf((initial?.paidAmount ?: 0).toString()) }
    var startDate by remember { mutableStateOf(initial?.startDate ?: DateUtils.todayIso()) }
    var dob by remember { mutableStateOf(initial?.dob ?: "") }
    var bloodGroup by remember { mutableStateOf(initial?.bloodGroup ?: "") }
    var allergies by remember { mutableStateOf(initial?.allergies ?: "") }
    var emergencyContact by remember { mutableStateOf(initial?.emergencyContact ?: "") }
    var authorizedGuardian by remember { mutableStateOf(initial?.authorizedGuardian ?: "") }

    val selectedPlan = plans.find { it.name == selectedPlanName } ?: plans.first()
    val computedExpiry = if (initial != null && initial.membershipPlan == selectedPlan.name) {
        initial.expiryDate
    } else {
        DateUtils.addDaysToIso(startDate, selectedPlan.durationDays)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Enroll New Student" else "Edit Student Profile") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageYears,
                    onValueChange = { ageYears = it },
                    label = { Text("Age (e.g. 3.5 yrs)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (lockedBranchId == null && state.branches.isNotEmpty()) {
                    Text("Branch", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.branches.forEach { b ->
                            FilterChip(
                                selected = branchId == b.id,
                                onClick = { branchId = b.id },
                                label = { Text(b.name, maxLines = 1) }
                            )
                        }
                    }
                }

                Text("Batch", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    batches.forEach { b ->
                        FilterChip(
                            selected = batch == b,
                            onClick = { batch = b },
                            label = { Text(b) }
                        )
                    }
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Parent Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = parentPhone,
                        onValueChange = { parentPhone = it },
                        label = { Text("WhatsApp No. *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = parentPin,
                        onValueChange = { if (it.length <= 4) parentPin = it },
                        label = { Text("4-Digit PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Membership Plan", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    plans.forEach { plan ->
                        FilterChip(
                            selected = selectedPlanName == plan.name,
                            onClick = { selectedPlanName = plan.name },
                            label = { Text("${plan.name} ${DateUtils.formatInr(plan.fee, state.settings.currencySymbol)}") }
                        )
                    }
                }

                OutlinedTextField(
                    value = paidAmountText,
                    onValueChange = { paidAmountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Paid Amount (${state.settings.currencySymbol}) out of ${selectedPlan.fee}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Safety & Medical Profile", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("DOB (yyyy-MM-dd)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it.uppercase().take(4) },
                        label = { Text("Blood Grp") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies / Medical Notes") },
                    placeholder = { Text("e.g., Peanut Allergy, or None") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = authorizedGuardian,
                    onValueChange = { authorizedGuardian = it },
                    label = { Text("Authorized Pickup Guardian") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { emergencyContact = it },
                    label = { Text("Emergency Contact Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Start: ${DateUtils.formatDisplay(startDate)} • Renewal: ${DateUtils.formatDisplay(computedExpiry)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || parentName.isBlank()) return@Button
                    val paid = paidAmountText.toIntOrNull() ?: 0
                    val status = when {
                        paid < selectedPlan.fee -> "DUE"
                        initial?.status == "EXPIRING_SOON" -> "EXPIRING_SOON"
                        else -> "ACTIVE"
                    }
                    onSave(
                        StudentEntity(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            ageYears = ageYears.trim().ifBlank { "3 yrs" },
                            branchId = branchId,
                            batch = batch,
                            parentName = parentName.trim(),
                            parentPhone = parentPhone.trim().ifBlank { "9829000000" },
                            parentPin = parentPin.trim().padEnd(4, '0').take(4),
                            membershipPlan = selectedPlan.name,
                            planFee = selectedPlan.fee,
                            paidAmount = paid.coerceAtMost(selectedPlan.fee),
                            startDate = startDate,
                            expiryDate = computedExpiry,
                            status = status,
                            dob = dob.trim(),
                            bloodGroup = bloodGroup.trim(),
                            allergies = allergies.trim(),
                            emergencyContact = emergencyContact.trim(),
                            authorizedGuardian = authorizedGuardian.trim()
                        )
                    )
                },
                enabled = name.isNotBlank() && parentName.isNotBlank()
            ) {
                Text(if (initial == null) "Enroll" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
