package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.BranchEntity
import com.example.data.CloudSyncStatus
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue

@Composable
fun SettingsScreen(
    state: PlaySchoolUiState,
    onSaveSettings: (AppSettingsEntity) -> Unit,
    onSaveBranch: (BranchEntity) -> Unit,
    onToggleBranchStatus: (BranchEntity) -> Unit,
    onDeleteBranch: (Int) -> Unit,
    onResetDemoData: () -> Unit,
    onSyncNow: () -> Unit = {},
    onSignOutGoogle: () -> Unit = {}
) {
    val isOwner = state.session is UserSession.FranchiseOwner
    val currentSchool = state.activeBranch

    var brandName by remember(state.settings) { mutableStateOf(state.settings.brandName) }
    var tagline by remember(state.settings) { mutableStateOf(state.settings.tagline) }
    var phone by remember(state.settings) { mutableStateOf(state.settings.phone) }

    // School-specific or global batches & fee plans
    var batchesCsv by remember(state.settings, currentSchool) {
        mutableStateOf(currentSchool?.batchesCsv ?: state.settings.batchesCsv)
    }
    val existingPlans = currentSchool?.planList() ?: state.settings.planList()
    var monthlyFee by remember(state.settings, currentSchool) { mutableStateOf((existingPlans.getOrNull(0)?.fee ?: 1499).toString()) }
    var quarterlyFee by remember(state.settings, currentSchool) { mutableStateOf((existingPlans.getOrNull(1)?.fee ?: 4200).toString()) }
    var halfYearlyFee by remember(state.settings, currentSchool) { mutableStateOf((existingPlans.getOrNull(2)?.fee ?: 8000).toString()) }
    var annualFee by remember(state.settings, currentSchool) { mutableStateOf((existingPlans.getOrNull(3)?.fee ?: 15000).toString()) }

    // Principal school profile fields
    var schoolName by remember(currentSchool) { mutableStateOf(currentSchool?.name ?: "") }
    var schoolArea by remember(currentSchool) { mutableStateOf(currentSchool?.cityArea ?: "") }
    var schoolAddress by remember(currentSchool) { mutableStateOf(currentSchool?.address ?: "") }
    var schoolPhone by remember(currentSchool) { mutableStateOf(currentSchool?.phone ?: "") }
    var schoolUpiId by remember(currentSchool) { mutableStateOf(currentSchool?.upiId ?: "littlebloom@upi") }

    var templateEn by remember(state.settings) { mutableStateOf(state.settings.whatsappTemplateEn) }
    var templateHi by remember(state.settings) { mutableStateOf(state.settings.whatsappTemplateHi) }

    var editingSchool by remember { mutableStateOf<BranchEntity?>(null) }
    var showAddSchool by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cloud Backup & Sync Card (visible to Owner & Principal)
        item {
            val status = state.cloudSyncStatus
            val (badgeColor, badgeBg, label, detail) = when (status) {
                is CloudSyncStatus.Synced -> Quad(
                    PastelMintAccent, PastelMintBg, "Cloud Synced",
                    "Account: ${status.email}\nLast synced: ${status.lastSyncedLabel}"
                )
                is CloudSyncStatus.Syncing -> Quad(
                    PastelSkyAccent, PastelSkyBg, "Syncing...",
                    status.message
                )
                is CloudSyncStatus.Error -> Quad(
                    PastelRoseAccent, PastelRoseBg, "Sync Error",
                    status.message
                )
                CloudSyncStatus.Idle -> Quad(
                    PastelSkyAccent, PastelSkyBg, "Ready",
                    "Connected to Firebase Cloud Sync"
                )
            }
            SettingsCard(
                title = "Cloud Backup & Sync",
                action = {
                    Surface(color = badgeBg, shape = RoundedCornerShape(99.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (status) {
                                    is CloudSyncStatus.Error -> Icons.Default.CloudOff
                                    is CloudSyncStatus.Syncing -> Icons.Default.Sync
                                    else -> Icons.Default.CloudDone
                                },
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(label, style = MaterialTheme.typography.labelSmall, color = badgeColor)
                        }
                    }
                }
            ) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "New phone ya teacher change hone par isi Google account se sign-in karte hi sara school data wapas aa jayega.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onSyncNow,
                        modifier = Modifier.weight(1f).testTag("sync_now_button")
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now")
                    }
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PastelRoseAccent),
                        modifier = Modifier.weight(1f).testTag("sign_out_google_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }
        }

        if (isOwner) {
            // Franchise Brand Identity
            item {
                SettingsCard(title = "Franchise Brand Identity") {
                    OutlinedTextField(
                        value = brandName,
                        onValueChange = { brandName = it },
                        label = { Text("Franchise Brand Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_brand_name")
                    )
                    OutlinedTextField(
                        value = tagline,
                        onValueChange = { tagline = it },
                        label = { Text("App Tagline") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Support Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Franchise Schools Control List
            item {
                SettingsCard(
                    title = "Franchise Schools (${state.branches.size})",
                    action = {
                        FilledTonalButton(
                            onClick = { showAddSchool = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_branch_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New School", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                ) {
                    state.branches.forEach { school ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(school.name, style = MaterialTheme.typography.titleSmall)
                                        StatusPill(status = if (school.isActive) "ACTIVE" else "DUE")
                                    }
                                    Text(
                                        text = "${school.cityArea} • ${school.franchisePlan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Login: ${school.principalEmail} • Pass: ${school.principalPassword}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onToggleBranchStatus(school) }, modifier = Modifier.size(36.dp)) {
                                        Icon(
                                            imageVector = if (school.isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                                            contentDescription = if (school.isActive) "Suspend school" else "Activate school",
                                            tint = if (school.isActive) PastelRoseAccent else PastelMintAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { editingSchool = school }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit school", modifier = Modifier.size(18.dp))
                                    }
                                    if (state.branches.size > 1) {
                                        IconButton(onClick = { onDeleteBranch(school.id) }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete school", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (currentSchool != null) {
            // School Principal's Own School Settings
            item {
                SettingsCard(title = "My School Details (${currentSchool.franchisePlan})") {
                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it },
                        label = { Text("School Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schoolArea,
                        onValueChange = { schoolArea = it },
                        label = { Text("City / Area") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schoolAddress,
                        onValueChange = { schoolAddress = it },
                        label = { Text("Campus Address (Printed on Receipts)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schoolPhone,
                        onValueChange = { schoolPhone = it },
                        label = { Text("School Contact Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schoolUpiId,
                        onValueChange = { schoolUpiId = it },
                        label = { Text("School UPI ID (Parent Fee Payments)") },
                        placeholder = { Text("e.g., littlebloom@upi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_school_upi")
                    )
                }
            }
        }

        // Batches & Membership Fee Plans
        item {
            SettingsCard(
                title = if (currentSchool != null && !isOwner) "My School Batches & Fee Plans (₹)" else "Default Batches & Fee Plans (₹)"
            ) {
                OutlinedTextField(
                    value = batchesCsv,
                    onValueChange = { batchesCsv = it },
                    label = { Text("Class Batches (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthlyFee,
                        onValueChange = { monthlyFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = quarterlyFee,
                        onValueChange = { quarterlyFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Quarterly (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = halfYearlyFee,
                        onValueChange = { halfYearlyFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Half-Yearly (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = annualFee,
                        onValueChange = { annualFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Annual (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // WhatsApp Templates
        item {
            SettingsCard(title = "WhatsApp Reminder Templates") {
                Text(
                    text = "Variables: {parent_name}, {child_name}, {school_name}, {branch_name}, {due_amount}, {renewal_date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = templateEn,
                    onValueChange = { templateEn = it },
                    label = { Text("English Template") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = templateHi,
                    onValueChange = { templateHi = it },
                    label = { Text("Hindi Template (हिन्दी)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Save + Reset
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val encodedPlans = listOf(
                            "Monthly|${monthlyFee.toIntOrNull() ?: 1499}|30",
                            "Quarterly|${quarterlyFee.toIntOrNull() ?: 4200}|90",
                            "Half-Yearly|${halfYearlyFee.toIntOrNull() ?: 8000}|180",
                            "Annual|${annualFee.toIntOrNull() ?: 15000}|365"
                        ).joinToString(";")
                        val cleanBatches = batchesCsv.trim().ifBlank { "Playgroup,Nursery,LKG,UKG" }

                        if (!isOwner && currentSchool != null) {
                            onSaveBranch(
                                currentSchool.copy(
                                    name = schoolName.trim().ifBlank { currentSchool.name },
                                    cityArea = schoolArea.trim(),
                                    address = schoolAddress.trim(),
                                    phone = schoolPhone.trim(),
                                    upiId = schoolUpiId.trim().ifBlank { "littlebloom@upi" },
                                    batchesCsv = cleanBatches,
                                    plansEncoded = encodedPlans
                                )
                            )
                            onSaveSettings(
                                state.settings.copy(
                                    whatsappTemplateEn = templateEn.trim(),
                                    whatsappTemplateHi = templateHi.trim()
                                )
                            )
                        } else {
                            onSaveSettings(
                                state.settings.copy(
                                    brandName = brandName.trim().ifBlank { "Little Bloom Play Schools" },
                                    tagline = tagline.trim(),
                                    phone = phone.trim().ifBlank { "7230039578" },
                                    batchesCsv = cleanBatches,
                                    plansEncoded = encodedPlans,
                                    whatsappTemplateEn = templateEn.trim(),
                                    whatsappTemplateHi = templateHi.trim()
                                )
                            )
                            if (currentSchool != null) {
                                onSaveBranch(
                                    currentSchool.copy(
                                        upiId = schoolUpiId.trim().ifBlank { "littlebloom@upi" },
                                        batchesCsv = cleanBatches,
                                        plansEncoded = encodedPlans
                                    )
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_settings_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Settings")
                }

                if (isOwner) {
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PastelRoseAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_demo_data_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Demo Data")
                    }
                }
            }
        }

        item { ContactFooter(settings = state.settings) }
    }

    if (showAddSchool || editingSchool != null) {
        FranchiseSchoolDialog(
            initial = editingSchool,
            onDismiss = { showAddSchool = false; editingSchool = null },
            onSave = {
                onSaveBranch(it)
                showAddSchool = false
                editingSchool = null
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Franchise Demo Data?") },
            text = { Text("This restores the default 3 playgroup franchise schools, Principal & Teacher logins, 12 students, receipts, attendance, inquiries, and branding.") },
            confirmButton = {
                Button(
                    onClick = { onResetDemoData(); confirmReset = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelRoseAccent)
                ) { Text("Reset Now", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                action?.invoke()
            }
            content()
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
