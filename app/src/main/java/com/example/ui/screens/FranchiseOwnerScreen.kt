package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BranchEntity
import com.example.data.DateUtils
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.ExternalActions
import com.example.ui.components.PastelKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelLavenderAccent
import com.example.ui.theme.PastelLavenderBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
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
fun FranchiseOwnerOverviewScreen(
    state: PlaySchoolUiState,
    onCreateOrUpdateSchool: (BranchEntity) -> Unit,
    onToggleSchoolStatus: (BranchEntity) -> Unit,
    onRenewSchool: (BranchEntity, Int) -> Unit = { _, _ -> },
    onOpenSchoolWorkspace: (Int) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingSchool by remember { mutableStateOf<BranchEntity?>(null) }

    val activeSchools = state.branches.count { it.isActive }
    val suspendedSchools = state.branches.count { !it.isActive }
    val totalStudents = state.students.size
    val totalCollection = state.payments.sumOf { it.amount }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Franchise High-Level Overview KPIs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PastelKpiCard(
                            title = "Active Schools",
                            value = "$activeSchools",
                            subtitle = "${state.branches.size} Total",
                            icon = Icons.Default.Apartment,
                            bgColor = PastelSkyBg,
                            accentColor = PastelSkyAccent,
                            modifier = Modifier.weight(1f)
                        )
                        PastelKpiCard(
                            title = "Franchise Students",
                            value = "$totalStudents",
                            subtitle = "All Schools",
                            icon = Icons.Default.Groups,
                            bgColor = PastelMintBg,
                            accentColor = PastelMintAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PastelKpiCard(
                            title = "Total Collection",
                            value = DateUtils.formatInr(totalCollection, state.settings.currencySymbol),
                            subtitle = "${state.payments.size} Receipts",
                            icon = Icons.Default.AccountBalanceWallet,
                            bgColor = PastelLavenderBg,
                            accentColor = PastelLavenderAccent,
                            modifier = Modifier.weight(1f)
                        )
                        PastelKpiCard(
                            title = "Suspended",
                            value = "$suspendedSchools",
                            subtitle = if (suspendedSchools == 0) "All Healthy" else "Paused",
                            icon = Icons.Default.Block,
                            bgColor = PastelPeachBg,
                            accentColor = PastelPeachAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Franchise Schools & Principal Access",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Create schools, share Principal credentials, or pause access",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(state.branches, key = { it.id }) { school ->
                val schoolStudents = state.students.count { it.branchId == school.id }
                val schoolTeachers = state.teachers.count { it.branchId == school.id }
                val schoolFees = state.payments.filter { it.branchId == school.id }.sumOf { it.amount }

                val credentialText = buildString {
                    appendLine("🏫 ${state.settings.brandName} — Principal Portal Access")
                    appendLine("School: ${school.name} (${school.cityArea})")
                    appendLine("Franchise Plan: ${school.franchisePlan}")
                    appendLine("Principal: ${school.principalName}")
                    appendLine("Login ID: ${school.principalEmail}")
                    appendLine("Password: ${school.principalPassword}")
                    appendLine("Status: ${if (school.isActive) "Active" else "Suspended"}")
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (school.isActive) MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            else PastelRoseAccent.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(school.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${school.cityArea} • ${school.principalName} (${school.phone})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = school.franchisePlan,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    StatusPill(status = if (school.isActive) "ACTIVE" else "DUE")
                                }
                            }
                            IconButton(
                                onClick = { editingSchool = school },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit school")
                            }
                        }

                        // Stats Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$schoolStudents Students", style = MaterialTheme.typography.labelMedium)
                            Text("$schoolTeachers Teachers", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "Fees: ${DateUtils.formatInr(schoolFees, state.settings.currencySymbol)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PastelMintAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Franchise Royalty & Subscription Tracker
                        Surface(
                            color = when (school.royaltyStatus.uppercase()) {
                                "DUE" -> PastelRoseBg.copy(alpha = 0.7f)
                                "EXPIRING_SOON" -> PastelAmberBg.copy(alpha = 0.8f)
                                else -> PastelMintBg.copy(alpha = 0.65f)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Royalty: ${DateUtils.formatInr(school.franchiseFee, state.settings.currencySymbol)}/mo",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = "Valid till: ${DateUtils.formatDisplay(school.franchiseExpiryDate)} • UPI: ${school.upiId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF334155)
                                        )
                                    }
                                    StatusPill(status = school.royaltyStatus)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onRenewSchool(school, 30) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).testTag("renew_30_${school.id}")
                                    ) {
                                        Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("+30d", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { onRenewSchool(school, 365) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).testTag("renew_365_${school.id}")
                                    ) {
                                        Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("+1 Yr", style = MaterialTheme.typography.labelSmall)
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            val reminder = "Namaste ${school.principalName} ji, your ${state.settings.brandName} franchise royalty (${DateUtils.formatInr(school.franchiseFee, state.settings.currencySymbol)}) for ${school.name} is due/renewal on ${DateUtils.formatDisplay(school.franchiseExpiryDate)}. Please renew to keep school access active. Support: ${state.settings.phone}"
                                            val ok = ExternalActions.openWhatsApp(context, school.phone, reminder)
                                            if (!ok) {
                                                ExternalActions.copyToClipboard(context, "Royalty Reminder", reminder)
                                                onFeedback("WhatsApp unavailable — royalty reminder copied!")
                                            }
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = WhatsAppSoft,
                                            contentColor = WhatsAppGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Remind", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        // Principal Login Credentials Box
                        Surface(
                            color = PastelSkyBg.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = null,
                                        tint = PastelSkyAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Principal Login Credentials",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PastelSkyAccent
                                    )
                                }
                                Text(
                                    text = "Login ID: ${school.principalEmail}\nPassword: ${school.principalPassword}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF0F172A)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            ExternalActions.copyToClipboard(context, "Principal Login", credentialText)
                                            onFeedback("Copied login credentials for ${school.name}")
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy", style = MaterialTheme.typography.labelMedium)
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            ExternalActions.openWhatsApp(context, school.phone, credentialText)
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = WhatsAppSoft,
                                            contentColor = WhatsAppGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("WhatsApp", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            ExternalActions.shareText(context, "${school.name} Login Credentials", credentialText)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share credentials", modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }

                        // Actions: Suspend/Activate + Inspect Workspace
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onToggleSchoolStatus(school) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (school.isActive) PastelRoseBg else PastelMintBg,
                                    contentColor = if (school.isActive) PastelRoseAccent else PastelMintAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("toggle_school_status_${school.id}")
                            ) {
                                Icon(
                                    imageVector = if (school.isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (school.isActive) "Suspend" else "Activate")
                            }

                            Button(
                                onClick = { onOpenSchoolWorkspace(school.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("open_school_workspace_${school.id}")
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open School")
                            }
                        }
                    }
                }
            }

            item { ContactFooter(settings = state.settings) }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = RoyalBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_franchise_school_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create franchise school")
        }
    }

    if (showCreateDialog || editingSchool != null) {
        FranchiseSchoolDialog(
            initial = editingSchool,
            onDismiss = { showCreateDialog = false; editingSchool = null },
            onSave = {
                onCreateOrUpdateSchool(it)
                showCreateDialog = false
                editingSchool = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FranchiseSchoolDialog(
    initial: BranchEntity?,
    onDismiss: () -> Unit,
    onSave: (BranchEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var cityArea by remember { mutableStateOf(initial?.cityArea ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var principalName by remember { mutableStateOf(initial?.principalName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var franchisePlan by remember { mutableStateOf(initial?.franchisePlan ?: "Pro Multi-Batch") }
    var franchiseFeeText by remember { mutableStateOf((initial?.franchiseFee ?: 2500).toString()) }
    var franchiseExpiryDate by remember { mutableStateOf(initial?.franchiseExpiryDate ?: DateUtils.offsetDaysIso(30)) }
    var royaltyStatus by remember { mutableStateOf(initial?.royaltyStatus ?: "PAID") }
    var upiId by remember { mutableStateOf(initial?.upiId ?: "littlebloom@upi") }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }
    var principalEmail by remember {
        mutableStateOf(initial?.principalEmail ?: "school${(100..999).random()}@littlebloom.in")
    }
    var principalPassword by remember {
        mutableStateOf(initial?.principalPassword ?: "bloom${(100..999).random()}")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Franchise School" else "Edit Franchise School") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (initial == null) {
                            val slug = it.lowercase().replace(Regex("[^a-z0-9]"), "").take(12)
                            if (slug.isNotEmpty()) principalEmail = "$slug@littlebloom.in"
                        }
                    },
                    label = { Text("School Name *") },
                    placeholder = { Text("e.g. Little Bloom - Udaipur") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cityArea,
                    onValueChange = { cityArea = it },
                    label = { Text("City / Area *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Campus Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = principalName,
                    onValueChange = { principalName = it },
                    label = { Text("Contact Person / Principal *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Franchise Plan", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Standard Franchise", "Pro Multi-Batch", "Enterprise Campus").forEach { plan ->
                        FilterChip(
                            selected = franchisePlan == plan,
                            onClick = { franchisePlan = plan },
                            label = { Text(plan) }
                        )
                    }
                }

                Text("School Status", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isActive,
                        onClick = { isActive = true },
                        label = { Text("Active") },
                        leadingIcon = { Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = !isActive,
                        onClick = { isActive = false },
                        label = { Text("Suspended") },
                        leadingIcon = { Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                Text("Royalty & School UPI", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = franchiseFeeText,
                        onValueChange = { franchiseFeeText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Royalty ₹/mo") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = franchiseExpiryDate,
                        onValueChange = { franchiseExpiryDate = it },
                        label = { Text("Expiry Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PAID", "EXPIRING_SOON", "DUE").forEach { st ->
                        FilterChip(
                            selected = royaltyStatus == st,
                            onClick = { royaltyStatus = st },
                            label = { Text(st.replace("_", " ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("School UPI ID (for Parent QR Pay)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Principal Login Credentials", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = principalEmail,
                    onValueChange = { principalEmail = it },
                    label = { Text("Principal Login ID / Email *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = principalPassword,
                    onValueChange = { principalPassword = it },
                    label = { Text("Principal Password *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BranchEntity(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            cityArea = cityArea.trim().ifBlank { "India" },
                            address = address.trim().ifBlank { cityArea.trim() },
                            phone = phone.trim().ifBlank { "7230039578" },
                            principalName = principalName.trim().ifBlank { "School Principal" },
                            principalEmail = principalEmail.trim(),
                            principalPassword = principalPassword.trim().ifBlank { "bloom123" },
                            franchisePlan = franchisePlan,
                            franchiseFee = franchiseFeeText.toIntOrNull() ?: 2500,
                            franchiseExpiryDate = franchiseExpiryDate.trim().ifBlank { DateUtils.offsetDaysIso(30) },
                            royaltyStatus = royaltyStatus,
                            upiId = upiId.trim().ifBlank { "littlebloom@upi" },
                            batchesCsv = initial?.batchesCsv ?: "Playgroup,Nursery,LKG,UKG",
                            plansEncoded = initial?.plansEncoded
                                ?: "Monthly|1499|30;Quarterly|4200|90;Half-Yearly|8000|180;Annual|15000|365",
                            isActive = isActive
                        )
                    )
                },
                enabled = name.isNotBlank() && principalEmail.isNotBlank() && principalPassword.isNotBlank()
            ) { Text(if (initial == null) "Create School" else "Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
