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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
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
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.RoyalBlue

@Composable
fun SettingsScreen(
    state: PlaySchoolUiState,
    onSaveSettings: (AppSettingsEntity) -> Unit,
    onSaveBranch: (BranchEntity) -> Unit,
    onDeleteBranch: (Int) -> Unit,
    onResetDemoData: () -> Unit
) {
    val isSuperAdmin = state.session is UserSession.SuperAdmin

    var brandName by remember(state.settings) { mutableStateOf(state.settings.brandName) }
    var tagline by remember(state.settings) { mutableStateOf(state.settings.tagline) }
    var phone by remember(state.settings) { mutableStateOf(state.settings.phone) }
    var website by remember(state.settings) { mutableStateOf(state.settings.website) }
    var batchesCsv by remember(state.settings) { mutableStateOf(state.settings.batchesCsv) }

    val existingPlans = state.settings.planList()
    var monthlyFee by remember(state.settings) { mutableStateOf((existingPlans.getOrNull(0)?.fee ?: 1499).toString()) }
    var quarterlyFee by remember(state.settings) { mutableStateOf((existingPlans.getOrNull(1)?.fee ?: 4200).toString()) }
    var halfYearlyFee by remember(state.settings) { mutableStateOf((existingPlans.getOrNull(2)?.fee ?: 8000).toString()) }
    var annualFee by remember(state.settings) { mutableStateOf((existingPlans.getOrNull(3)?.fee ?: 15000).toString()) }

    var templateEn by remember(state.settings) { mutableStateOf(state.settings.whatsappTemplateEn) }
    var templateHi by remember(state.settings) { mutableStateOf(state.settings.whatsappTemplateHi) }

    var editingBranch by remember { mutableStateOf<BranchEntity?>(null) }
    var showAddBranch by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Brand & Identity Customization
        item {
            SettingsCard(title = "School Identity & Contact Info") {
                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text("Organization / Brand Name") },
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
                    label = { Text("Contact Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Multi-Branch Setup
        item {
            SettingsCard(
                title = "Branches (${state.branches.size})",
                action = if (isSuperAdmin) {
                    {
                        FilledTonalButton(
                            onClick = { showAddBranch = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_branch_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Branch", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else null
            ) {
                state.branches.forEach { branch ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(branch.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${branch.cityArea} • ${branch.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Head: ${branch.principalName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (isSuperAdmin) {
                                Row {
                                    IconButton(onClick = { editingBranch = branch }, modifier = Modifier.size(38.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit branch", modifier = Modifier.size(18.dp))
                                    }
                                    if (state.branches.size > 1) {
                                        IconButton(onClick = { onDeleteBranch(branch.id) }, modifier = Modifier.size(38.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete branch", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Batches & Membership Fee Plans
        item {
            SettingsCard(title = "Class Batches & Fee Plans (₹)") {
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

        // 4. WhatsApp Templates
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

        // Save + Reset Buttons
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
                        onSaveSettings(
                            state.settings.copy(
                                brandName = brandName.trim().ifBlank { "Little Bloom Play Schools" },
                                tagline = tagline.trim(),
                                phone = phone.trim(),
                                website = website.trim(),
                                batchesCsv = batchesCsv.trim().ifBlank { "Playgroup,Nursery,LKG,UKG" },
                                plansEncoded = encodedPlans,
                                whatsappTemplateEn = templateEn.trim(),
                                whatsappTemplateHi = templateHi.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_settings_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Customization & Settings")
                }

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

        item { ContactFooter(settings = state.settings) }
    }

    if (showAddBranch || editingBranch != null) {
        BranchFormDialog(
            initial = editingBranch,
            onDismiss = { showAddBranch = false; editingBranch = null },
            onSave = {
                onSaveBranch(it)
                showAddBranch = false
                editingBranch = null
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Demo Data?") },
            text = { Text("This restores the default 3 Jaipur branches, 12 sample students, teachers, receipts, attendance, inquiries, and branding.") },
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

@Composable
private fun BranchFormDialog(
    initial: BranchEntity?,
    onDismiss: () -> Unit,
    onSave: (BranchEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var cityArea by remember { mutableStateOf(initial?.cityArea ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "+91 ") }
    var principal by remember { mutableStateOf(initial?.principalName ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add New Branch" else "Edit Branch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Branch Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cityArea, onValueChange = { cityArea = it }, label = { Text("Area / City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address (for Receipts)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Branch Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = principal, onValueChange = { principal = it }, label = { Text("Branch Head / Principal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BranchEntity(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            cityArea = cityArea.trim().ifBlank { "Jaipur" },
                            address = address.trim().ifBlank { cityArea.trim() },
                            phone = phone.trim(),
                            principalName = principal.trim().ifBlank { "Branch Coordinator" }
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Save Branch") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
