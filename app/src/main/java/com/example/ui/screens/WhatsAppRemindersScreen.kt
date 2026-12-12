package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft

@Composable
fun WhatsAppRemindersScreen(
    state: PlaySchoolUiState,
    buildMessage: (StudentEntity, String) -> String,
    onLogReminderSent: (StudentEntity, String, String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var filterMode by remember { mutableStateOf("Action Needed") }
    var language by remember { mutableStateOf("EN") }

    val candidates = state.filteredStudents.filter { s ->
        when (filterMode) {
            "Pending Dues" -> s.dueAmount > 0
            "Expiring Soon" -> s.status == "EXPIRING_SOON"
            "All Students" -> true
            else -> s.dueAmount > 0 || s.status == "EXPIRING_SOON"
        }
    }

    var selectedStudentId by remember(state.preselectedReminderStudentId, candidates) {
        mutableStateOf(
            state.preselectedReminderStudentId
                ?: candidates.firstOrNull()?.id
                ?: state.filteredStudents.firstOrNull()?.id
        )
    }

    val selectedStudent = state.filteredStudents.find { it.id == selectedStudentId }
        ?: candidates.firstOrNull()

    var editableMessage by remember { mutableStateOf("") }

    LaunchedEffect(selectedStudent, language, state.settings) {
        if (selectedStudent != null) {
            editableMessage = buildMessage(selectedStudent, language)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Action Needed", "Pending Dues", "Expiring Soon", "All Students").forEach { mode ->
                    FilterChip(
                        selected = filterMode == mode,
                        onClick = { filterMode = mode },
                        label = { Text(mode) }
                    )
                }
            }
        }

        // Recipient Selector
        if (candidates.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    title = "All caught up!",
                    subtitle = "No students match '$filterMode' in this branch."
                )
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Student (${candidates.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        candidates.forEach { student ->
                            val isSelected = selectedStudent?.id == student.id
                            Surface(
                                color = if (isSelected) WhatsAppSoft else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedStudentId = student.id }
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) WhatsAppGreen else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .testTag("reminder_student_${student.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF0F172A)
                                        )
                                        StatusPill(status = student.status)
                                    }
                                    Text(
                                        text = "Due: ${DateUtils.formatInr(student.dueAmount, state.settings.currencySymbol)} • ${student.parentPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer Card
        if (selectedStudent != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, WhatsAppGreen.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "WhatsApp Reminder Composer",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "To: ${selectedStudent.parentName} (+91 ${selectedStudent.parentPhone})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = language == "EN",
                                onClick = { language = "EN" },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("lang_en_button")
                            ) { Text("English") }
                            SegmentedButton(
                                selected = language == "HI",
                                onClick = { language = "HI" },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("lang_hi_button")
                            ) { Text("हिन्दी (Hindi)") }
                        }

                        OutlinedTextField(
                            value = editableMessage,
                            onValueChange = { editableMessage = it },
                            label = { Text("Editable Message Preview") },
                            minLines = 4,
                            maxLines = 7,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whatsapp_message_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ExternalActions.copyToClipboard(context, "WhatsApp Reminder", editableMessage)
                                    onFeedback("Reminder message copied to clipboard")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copy_whatsapp_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy")
                            }

                            Button(
                                onClick = {
                                    val opened = ExternalActions.openWhatsApp(context, selectedStudent.parentPhone, editableMessage)
                                    onLogReminderSent(selectedStudent, language, editableMessage)
                                    if (!opened) {
                                        onFeedback("Logged reminder (install WhatsApp/browser to launch directly)")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("send_whatsapp_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send via WhatsApp")
                            }
                        }

                        OutlinedButton(
                            onClick = { onLogReminderSent(selectedStudent, language, editableMessage) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mark_reminder_sent_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = PastelMintAccent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Reminder Sent (Log Only)")
                        }
                    }
                }
            }
        }

        // Sent Reminder Log History
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Sent Reminder Log (${state.reminderLogs.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        items(state.reminderLogs, key = { it.id }) { log ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${log.studentName} • ${log.parentPhone}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Surface(color = WhatsAppSoft, shape = RoundedCornerShape(99.dp)) {
                            Text(
                                text = log.language,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = log.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Sent: ${log.sentAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
