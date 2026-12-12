package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAddAlt1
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CallbackRequestEntity
import com.example.data.DateUtils
import com.example.data.InquiryEntity
import com.example.data.MembershipPlanOption
import com.example.data.NoticeEntity
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft

@Composable
fun InquiriesScreen(
    state: PlaySchoolUiState,
    onSaveInquiry: (InquiryEntity) -> Unit,
    onDeleteInquiry: (Int) -> Unit,
    onConvertInquiry: (InquiryEntity, MembershipPlanOption) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var convertTarget by remember { mutableStateOf<InquiryEntity?>(null) }

    val filtered = state.filteredInquiries.filter {
        statusFilter == "All" || it.status.equals(statusFilter, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "NEW", "VISITED", "CONVERTED").forEach { st ->
                        val label = when (st) {
                            "NEW" -> "New (${state.filteredInquiries.count { it.status == "NEW" }})"
                            "VISITED" -> "Visited (${state.filteredInquiries.count { it.status == "VISITED" }})"
                            "CONVERTED" -> "Converted (${state.filteredInquiries.count { it.status == "CONVERTED" }})"
                            else -> "All (${state.filteredInquiries.size})"
                        }
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.PersonAddAlt1,
                        title = "No admission leads",
                        subtitle = "Track walk-ins and phone inquiries, follow up on WhatsApp, and convert to students in 1 tap."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { inquiry ->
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
                                    Text("${inquiry.childName} (${inquiry.ageYears})", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Parent: ${inquiry.parentName} • ${inquiry.parentPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(status = inquiry.status)
                            }

                            Text(
                                text = "${state.branchName(inquiry.preferredBranchId)} • ${inquiry.preferredBatch} • Follow-up: ${DateUtils.formatDisplay(inquiry.followUpDate)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (inquiry.notes.isNotBlank()) {
                                Text(
                                    text = inquiry.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        val msg = "Namaste ${inquiry.parentName} ji! Greetings from ${state.settings.brandName} (${state.branchName(inquiry.preferredBranchId)}). Following up on ${inquiry.childName}'s admission inquiry for ${inquiry.preferredBatch}. We would love to welcome you for a campus visit!"
                                        ExternalActions.openWhatsApp(context, inquiry.parentPhone, msg)
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = WhatsAppSoft,
                                        contentColor = WhatsAppGreen
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", style = MaterialTheme.typography.labelMedium)
                                }

                                if (inquiry.status == "NEW") {
                                    FilledTonalButton(
                                        onClick = { onSaveInquiry(inquiry.copy(status = "VISITED")) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Mark Visited", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                if (inquiry.status != "CONVERTED") {
                                    Button(
                                        onClick = { convertTarget = inquiry },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("convert_inquiry_${inquiry.id}")
                                    ) {
                                        Icon(Icons.Default.HowToReg, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Enroll", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                IconButton(onClick = { onDeleteInquiry(inquiry.id) }, modifier = Modifier.size(38.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete inquiry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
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
                .testTag("add_inquiry_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add admission inquiry")
        }
    }

    if (showAddDialog) {
        AddInquiryDialog(
            state = state,
            onDismiss = { showAddDialog = false },
            onSave = { onSaveInquiry(it); showAddDialog = false }
        )
    }

    if (convertTarget != null) {
        val plans = state.settings.planList()
        var chosenPlan by remember { mutableStateOf(plans.first()) }
        AlertDialog(
            onDismissRequest = { convertTarget = null },
            title = { Text("Enroll ${convertTarget!!.childName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose a membership plan to convert this inquiry into an active student record:")
                    plans.forEach { plan ->
                        FilterChip(
                            selected = chosenPlan.name == plan.name,
                            onClick = { chosenPlan = plan },
                            label = { Text("${plan.name} — ${DateUtils.formatInr(plan.fee, state.settings.currencySymbol)}") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onConvertInquiry(convertTarget!!, chosenPlan)
                    convertTarget = null
                }) { Text("Confirm Enrollment") }
            },
            dismissButton = {
                TextButton(onClick = { convertTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddInquiryDialog(
    state: PlaySchoolUiState,
    onDismiss: () -> Unit,
    onSave: (InquiryEntity) -> Unit
) {
    val lockedBranchId = (state.session as? UserSession.BranchAdmin)?.branchId
    val batches = state.settings.batchList().ifEmpty { listOf("Playgroup", "Nursery", "LKG", "UKG") }

    var childName by remember { mutableStateOf("") }
    var ageYears by remember { mutableStateOf("3.0 yrs") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var branchId by remember { mutableIntStateOf(lockedBranchId ?: state.selectedBranchId ?: state.branches.firstOrNull()?.id ?: 1) }
    var batch by remember { mutableStateOf(batches.first()) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Admission Inquiry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = childName, onValueChange = { childName = it }, label = { Text("Child Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ageYears, onValueChange = { ageYears = it }, label = { Text("Age") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Parent Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("Parent Phone *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (lockedBranchId == null && state.branches.isNotEmpty()) {
                    Text("Preferred Branch", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.branches.forEach { b ->
                            FilterChip(selected = branchId == b.id, onClick = { branchId = b.id }, label = { Text(b.name) })
                        }
                    }
                }
                Text("Preferred Batch", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    batches.forEach { b ->
                        FilterChip(selected = batch == b, onClick = { batch = b }, label = { Text(b) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Preferences") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        InquiryEntity(
                            childName = childName.trim(),
                            ageYears = ageYears.trim().ifBlank { "3 yrs" },
                            parentName = parentName.trim(),
                            parentPhone = parentPhone.trim().ifBlank { "9829000000" },
                            preferredBranchId = branchId,
                            preferredBatch = batch,
                            followUpDate = DateUtils.offsetDaysIso(1),
                            status = "NEW",
                            notes = notes.trim()
                        )
                    )
                },
                enabled = childName.isNotBlank() && parentName.isNotBlank()
            ) { Text("Save Inquiry") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun NoticesScreen(
    state: PlaySchoolUiState,
    onSaveNotice: (NoticeEntity) -> Unit,
    onDeleteNotice: (Int) -> Unit,
    onResolveCallback: (CallbackRequestEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Parent Renewal & Callback Requests Inbox
            if (state.filteredCallbacks.isNotEmpty()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PastelRoseAccent)
                        Text(
                            text = "Parent Renewal / Callback Requests",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                items(state.filteredCallbacks, key = { "cb_${it.id}" }) { req ->
                    Surface(
                        color = if (req.isResolved) MaterialTheme.colorScheme.surface else PastelAmberBg.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${req.requestType} • ${req.studentName}", style = MaterialTheme.typography.titleSmall)
                                StatusPill(status = if (req.isResolved) "RESOLVED" else "NEW")
                            }
                            Text(
                                text = "Parent: ${req.parentName} (${req.parentPhone}) • ${state.branchName(req.branchId)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = req.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!req.isResolved) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = {
                                            ExternalActions.openWhatsApp(
                                                context,
                                                req.parentPhone,
                                                "Namaste ${req.parentName} ji, reaching out from ${state.settings.brandName} regarding your ${req.requestType} for ${req.studentName}."
                                            )
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = WhatsAppSoft,
                                            contentColor = WhatsAppGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reply WhatsApp", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = { onResolveCallback(req) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Resolve", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "School Notices & Upcoming Events (${state.filteredNotices.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.filteredNotices.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Campaign,
                        title = "No notices published",
                        subtitle = "Tap + to announce events, PTM dates, or holiday circulars."
                    )
                }
            } else {
                items(state.filteredNotices, key = { it.id }) { notice ->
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
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(color = PastelRoseBg, shape = RoundedCornerShape(99.dp)) {
                                        Text(
                                            text = notice.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PastelRoseAccent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = DateUtils.formatDisplay(notice.eventDate),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteNotice(notice.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete notice", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(notice.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = notice.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Scope: ${state.branchName(notice.branchId)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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
                .testTag("add_notice_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Publish notice")
        }
    }

    if (showAddDialog) {
        AddNoticeDialog(
            state = state,
            onDismiss = { showAddDialog = false },
            onSave = { onSaveNotice(it); showAddDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddNoticeDialog(
    state: PlaySchoolUiState,
    onDismiss: () -> Unit,
    onSave: (NoticeEntity) -> Unit
) {
    val lockedBranchId = (state.session as? UserSession.BranchAdmin)?.branchId
    var branchId by remember { mutableStateOf<Int?>(lockedBranchId ?: state.selectedBranchId) }
    var category by remember { mutableStateOf("Event") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var eventDaysFromNow by remember { mutableIntStateOf(3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Notice / Event") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Event", "PTM", "Circular", "Holiday").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                if (lockedBranchId == null) {
                    Text("Audience", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = branchId == null, onClick = { branchId = null }, label = { Text("All Branches") })
                        state.branches.forEach { b ->
                            FilterChip(selected = branchId == b.id, onClick = { branchId = b.id }, label = { Text(b.name) })
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Announcement Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Today", 2 to "+2 Days", 7 to "+1 Week").forEach { (d, lbl) ->
                        FilterChip(selected = eventDaysFromNow == d, onClick = { eventDaysFromNow = d }, label = { Text(lbl) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        NoticeEntity(
                            branchId = branchId,
                            title = title.trim(),
                            message = message.trim(),
                            eventDate = DateUtils.offsetDaysIso(eventDaysFromNow),
                            category = category,
                            postedDate = DateUtils.todayIso()
                        )
                    )
                },
                enabled = title.isNotBlank() && message.isNotBlank()
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
