package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyCareLogEntity
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelIndigoAccent
import com.example.ui.theme.PastelIndigoBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WhatsAppGreen

@Composable
fun DailyCareAndSafetyScreen(
    state: PlaySchoolUiState,
    onSaveCareLog: (DailyCareLogEntity, String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val today = DateUtils.todayIso()
    val teacherBatch = (state.session as? UserSession.Teacher)?.assignedBatch
    var selectedBatch by remember(teacherBatch) { mutableStateOf(teacherBatch ?: "All") }
    var checkoutTarget by remember { mutableStateOf<Pair<StudentEntity, DailyCareLogEntity>?>(null) }
    var noteTarget by remember { mutableStateOf<Pair<StudentEntity, DailyCareLogEntity>?>(null) }

    val batches = remember(state.activeBatches(), teacherBatch) {
        if (teacherBatch != null) listOf(teacherBatch)
        else listOf("All") + state.activeBatches()
    }

    val students = remember(state.filteredStudents, selectedBatch) {
        if (selectedBatch == "All") state.filteredStudents
        else state.filteredStudents.filter { it.batch.equals(selectedBatch, ignoreCase = true) }
    }

    val logsByStudentId = remember(state.filteredDailyCareLogs, today) {
        state.filteredDailyCareLogs.filter { it.date == today }.associateBy { it.studentId }
    }

    val checkedInCount = students.count { !logsByStudentId[it.id]?.checkInTime.isNullOrBlank() }
    val checkedOutCount = students.count { !logsByStudentId[it.id]?.checkOutTime.isNullOrBlank() }
    val allergyCount = students.count { hasAllergy(it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = PastelSkyBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoyalBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Today's Care & Pickup Safety",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBlueDark
                            )
                            Text(
                                text = "${DateUtils.formatDisplay(today)} • Meal, Nap, Mood & 4-Digit Pickup OTP",
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelSkyAccent
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CareStatChip("Checked In", "$checkedInCount/${students.size}", PastelMintBg, PastelMintAccent, Modifier.weight(1f))
                        CareStatChip("Picked Up", "$checkedOutCount", PastelIndigoBg, PastelIndigoAccent, Modifier.weight(1f))
                        CareStatChip("Allergies", "$allergyCount", PastelRoseBg, PastelRoseAccent, Modifier.weight(1f))
                    }
                }
            }
        }

        if (teacherBatch == null) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(batches) { batch ->
                        FilterChip(
                            selected = selectedBatch == batch,
                            onClick = { selectedBatch = batch },
                            label = { Text(batch) },
                            modifier = Modifier.testTag("care_batch_chip_${batch.lowercase()}")
                        )
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ChildCare,
                    title = "No students in this batch",
                    subtitle = "Enroll students first to track daily meals, naps, mood, and safe pickup OTPs."
                )
            }
        } else {
            items(students, key = { it.id }) { student ->
                val existing = logsByStudentId[student.id] ?: DailyCareLogEntity(
                    id = "${student.id}_$today",
                    studentId = student.id,
                    branchId = student.branchId,
                    batch = student.batch,
                    date = today,
                    mealStatus = "FULL",
                    napStatus = "SLEPT_WELL",
                    mood = "HAPPY",
                    pickupOtp = generatePickupOtp(student.id)
                )
                DailyCareStudentCard(
                    student = student,
                    branchName = state.branchName(student.branchId),
                    log = existing,
                    onUpdateLog = { updated, msg -> onSaveCareLog(updated, msg) },
                    onOpenCheckout = { checkoutTarget = student to existing },
                    onEditNote = { noteTarget = student to existing },
                    onShareWhatsApp = {
                        val msg = buildString {
                            appendLine("Namaste ${student.parentName} ji,")
                            appendLine("Today's Daily Care update for ${student.name} (${state.branchName(student.branchId)}):")
                            appendLine("• Meal: ${prettyEnum(existing.mealStatus)}")
                            appendLine("• Nap: ${prettyEnum(existing.napStatus)}")
                            appendLine("• Mood: ${prettyEnum(existing.mood)}")
                            if (existing.checkInTime.isNotBlank()) appendLine("• Check-in: ${existing.checkInTime}")
                            if (existing.pickupOtp.isNotBlank() && existing.checkOutTime.isBlank()) {
                                appendLine("• Safe Pickup OTP: ${existing.pickupOtp} (share only with authorized guardian)")
                            }
                            if (existing.checkOutTime.isNotBlank()) {
                                appendLine("• Checked out at ${existing.checkOutTime} by ${existing.pickedUpBy}")
                            }
                            if (existing.notes.isNotBlank()) appendLine("• Note: ${existing.notes}")
                            appendLine("Thank you! — ${state.settings.brandName}")
                        }
                        val ok = ExternalActions.openWhatsApp(context, student.parentPhone, msg)
                        if (!ok) {
                            ExternalActions.copyToClipboard(context, "Daily Care Update", msg)
                            onFeedback("WhatsApp unavailable — care update copied!")
                        }
                    }
                )
            }
        }
    }

    checkoutTarget?.let { (student, log) ->
        SafePickupDialog(
            student = student,
            log = log,
            onDismiss = { checkoutTarget = null },
            onConfirmCheckout = { pickedBy ->
                onSaveCareLog(
                    log.copy(
                        checkInTime = log.checkInTime.ifBlank { DateUtils.nowTimeOnly() },
                        checkOutTime = DateUtils.nowTimeOnly(),
                        pickedUpBy = pickedBy
                    ),
                    "${student.name} safely picked up by $pickedBy"
                )
                checkoutTarget = null
            }
        )
    }

    noteTarget?.let { (student, log) ->
        var noteText by remember(log.id) { mutableStateOf(log.notes) }
        AlertDialog(
            onDismissRequest = { noteTarget = null },
            title = { Text("Care Note • ${student.name}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Teacher Note for Parent") },
                    placeholder = { Text("e.g., Finished full tiffin, enjoyed painting") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCareLog(log.copy(notes = noteText.trim()), "Care note saved for ${student.name}")
                        noteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CareStatChip(
    label: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF334155))
        }
    }
}

@Composable
private fun DailyCareStudentCard(
    student: StudentEntity,
    branchName: String,
    log: DailyCareLogEntity,
    onUpdateLog: (DailyCareLogEntity, String) -> Unit,
    onOpenCheckout: () -> Unit,
    onEditNote: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val allergyAlert = hasAllergy(student)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (allergyAlert) 1.5.dp else 1.dp,
                color = if (allergyAlert) PastelRoseAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = student.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${student.batch} • $branchName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (log.checkOutTime.isNotBlank()) {
                    StatusPill("APPROVED")
                } else if (log.checkInTime.isNotBlank()) {
                    Surface(color = PastelMintBg, shape = RoundedCornerShape(99.dp)) {
                        Text(
                            text = "In: ${log.checkInTime}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PastelMintAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    StatusPill("PENDING")
                }
            }

            // Safety / Medical Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (allergyAlert) {
                    Surface(color = PastelRoseBg, shape = RoundedCornerShape(8.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = PastelRoseAccent, modifier = Modifier.size(13.dp))
                            Text(
                                text = student.allergies,
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelRoseAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (student.bloodGroup.isNotBlank()) {
                    Surface(color = PastelPeachBg, shape = RoundedCornerShape(8.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Bloodtype, contentDescription = null, tint = PastelPeachAccent, modifier = Modifier.size(13.dp))
                            Text(
                                text = student.bloodGroup,
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelPeachAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (student.authorizedGuardian.isNotBlank()) {
                    Text(
                        text = "Pickup: ${student.authorizedGuardian}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            // Meal row
            CareToggleRow(
                icon = Icons.Default.Restaurant,
                label = "Meal",
                options = listOf("FULL" to "Full", "HALF" to "Half", "SKIPPED" to "Skipped"),
                selected = log.mealStatus,
                activeBg = PastelMintBg,
                activeColor = PastelMintAccent,
                onSelect = { onUpdateLog(log.copy(mealStatus = it), "") }
            )

            // Nap row
            CareToggleRow(
                icon = Icons.Default.Bedtime,
                label = "Nap",
                options = listOf("SLEPT_WELL" to "Good", "SHORT_NAP" to "Short", "AWAKE" to "Awake"),
                selected = log.napStatus,
                activeBg = PastelIndigoBg,
                activeColor = PastelIndigoAccent,
                onSelect = { onUpdateLog(log.copy(napStatus = it), "") }
            )

            // Mood row
            CareToggleRow(
                icon = Icons.Default.Mood,
                label = "Mood",
                options = listOf("HAPPY" to "Happy", "PLAYFUL" to "Playful", "SLEEPY" to "Sleepy", "CRANKY" to "Cranky"),
                selected = log.mood,
                activeBg = PastelAmberBg,
                activeColor = PastelAmberAccent,
                onSelect = { onUpdateLog(log.copy(mood = it), "") }
            )

            // Pickup OTP banner
            Surface(
                color = if (log.checkOutTime.isNotBlank()) PastelMintBg else PastelSkyBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (log.checkOutTime.isNotBlank()) {
                            Text(
                                text = "Checked out at ${log.checkOutTime}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PastelMintAccent
                            )
                            Text(
                                text = "Picked up by: ${log.pickedUpBy.ifBlank { "Authorized Guardian" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF334155)
                            )
                        } else {
                            Text(
                                text = "Pickup OTP: ${log.pickupOtp.ifBlank { "—" }}",
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalBlueDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (log.checkInTime.isBlank()) "Tap Check In to start today's safety log"
                                else "Verify OTP before handing child to guardian",
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelSkyAccent
                            )
                        }
                    }

                    if (log.checkOutTime.isBlank()) {
                        if (log.checkInTime.isBlank()) {
                            Button(
                                onClick = {
                                    val otp = log.pickupOtp.ifBlank { generatePickupOtp(student.id) }
                                    onUpdateLog(
                                        log.copy(checkInTime = DateUtils.nowTimeOnly(), pickupOtp = otp),
                                        "${student.name} checked in • Pickup OTP: $otp"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("care_checkin_${student.id}")
                            ) {
                                Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Check In")
                            }
                        } else {
                            Button(
                                onClick = onOpenCheckout,
                                colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("care_checkout_${student.id}")
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Verify Out")
                            }
                        }
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Checked out", tint = PastelMintAccent)
                    }
                }
            }

            if (log.notes.isNotBlank()) {
                Text(
                    text = "Note: ${log.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditNote,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Note")
                }
                Button(
                    onClick = onShareWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("care_whatsapp_${student.id}")
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send Care Update")
                }
            }
        }
    }
}

@Composable
private fun CareToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    activeBg: Color,
    activeColor: Color,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = activeColor, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(38.dp)
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { (key, title) ->
                val isSelected = selected == key
                Surface(
                    color = if (isSelected) activeBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) activeColor else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelect(key) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) activeColor else Color(0xFF475569),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafePickupDialog(
    student: StudentEntity,
    log: DailyCareLogEntity,
    onDismiss: () -> Unit,
    onConfirmCheckout: (String) -> Unit
) {
    var otpInput by remember { mutableStateOf("") }
    var guardianInput by remember {
        mutableStateOf(student.authorizedGuardian.ifBlank { student.parentName })
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verify Safe Pickup • ${student.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = PastelSkyBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Authorized Guardian: ${student.authorizedGuardian.ifBlank { student.parentName }}",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlueDark
                        )
                        if (student.emergencyContact.isNotBlank()) {
                            Text(
                                text = "Emergency: ${student.emergencyContact}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelSkyAccent
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(4); errorText = null },
                    label = { Text("Enter 4-Digit Pickup OTP") },
                    placeholder = { Text("Shown in Parent Portal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pickup_otp_input")
                )

                OutlinedTextField(
                    value = guardianInput,
                    onValueChange = { guardianInput = it },
                    label = { Text("Picked Up By (Name & Relation)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = PastelRoseAccent)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val expected = log.pickupOtp
                    if (expected.isNotBlank() && otpInput != expected) {
                        errorText = "OTP does not match! Expected OTP is shown on parent's phone."
                    } else if (guardianInput.isBlank()) {
                        errorText = "Please enter who is picking up the child."
                    } else {
                        onConfirmCheckout(guardianInput.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                modifier = Modifier.testTag("confirm_pickup_button")
            ) {
                Text("Confirm Pickup")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun hasAllergy(student: StudentEntity): Boolean =
    student.allergies.isNotBlank() && !student.allergies.equals("None", ignoreCase = true)

private fun generatePickupOtp(studentId: Int): String =
    (((studentId * 3719) + (1000..8999).random()) % 9000 + 1000).toString()

private fun prettyEnum(raw: String): String =
    raw.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
