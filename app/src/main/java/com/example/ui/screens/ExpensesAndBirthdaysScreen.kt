package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.example.data.DateUtils
import com.example.data.ExpenseEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.PastelKpiCard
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
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WarmYellow
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ExpensesScreen(
    state: PlaySchoolUiState,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (Int) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val categories = listOf("All", "Salary", "Rent", "Snacks", "Stationery", "Utilities")
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.filteredExpenses, selectedCategory) {
        if (selectedCategory == "All") state.filteredExpenses
        else state.filteredExpenses.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val collected = state.totalCollectedFees()
    val totalExp = state.totalExpenses()
    val net = collected - totalExp

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = RoyalBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_expense_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelKpiCard(
                        title = "Fee Collected",
                        value = DateUtils.formatInr(collected, state.settings.currencySymbol),
                        subtitle = "Income",
                        icon = Icons.Default.TrendingUp,
                        bgColor = PastelMintBg,
                        accentColor = PastelMintAccent,
                        modifier = Modifier.weight(1f)
                    )
                    PastelKpiCard(
                        title = "Total Expenses",
                        value = DateUtils.formatInr(totalExp, state.settings.currencySymbol),
                        subtitle = "${state.filteredExpenses.size} entries",
                        icon = Icons.Default.TrendingDown,
                        bgColor = PastelRoseBg,
                        accentColor = PastelRoseAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    color = if (net >= 0) PastelSkyBg else PastelRoseBg,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (net >= 0) "Net Profit / Balance" else "Net Deficit",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (net >= 0) PastelSkyAccent else PastelRoseAccent
                            )
                            Text(
                                text = DateUtils.formatInr(net, state.settings.currencySymbol),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (net >= 0) RoyalBlueDark else PastelRoseAccent
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val csv = buildString {
                                    appendLine("Date,Title,Category,School,PaidTo,Mode,Amount,Notes")
                                    state.filteredExpenses.forEach { e ->
                                        appendLine(
                                            listOf(
                                                e.date,
                                                csvCell(e.title),
                                                e.category,
                                                csvCell(state.branchName(e.branchId)),
                                                csvCell(e.paidTo),
                                                e.paymentMode,
                                                e.amount.toString(),
                                                csvCell(e.notes)
                                            ).joinToString(",")
                                        )
                                    }
                                }
                                ExternalActions.shareText(context, "Expenses Report CSV", csv)
                                onFeedback("Sharing Expenses CSV…")
                            },
                            modifier = Modifier.testTag("export_expenses_csv_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CSV")
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("expense_cat_${cat.lowercase()}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "No expenses recorded",
                        subtitle = "Tap + to track staff salaries, rent, snacks, stationery, or utility bills."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { exp ->
                    ExpenseCard(
                        expense = exp,
                        branchName = state.branchName(exp.branchId),
                        currency = state.settings.currencySymbol,
                        onDelete = { onDeleteExpense(exp.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            state = state,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveExpense(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ExpenseCard(
    expense: ExpenseEntity,
    branchName: String,
    currency: String,
    onDelete: () -> Unit
) {
    val (bg, accent) = when (expense.category.lowercase()) {
        "salary" -> PastelLavenderBg to PastelLavenderAccent
        "rent" -> PastelAmberBg to PastelAmberAccent
        "snacks" -> PastelPeachBg to PastelPeachAccent
        "stationery" -> PastelSkyBg to PastelSkyAccent
        else -> PastelRoseBg to PastelRoseAccent
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = expense.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${expense.category} • ${DateUtils.formatDisplay(expense.date)} • ${expense.paymentMode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Paid to: ${expense.paidTo.ifBlank { "-" }} • $branchName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-${DateUtils.formatInr(expense.amount, currency)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = PastelRoseAccent,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete expense", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun AddExpenseDialog(
    state: PlaySchoolUiState,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    val defaultBranchId = state.effectiveBranchId ?: state.branches.firstOrNull()?.id ?: 1
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Salary") }
    var amountText by remember { mutableStateOf("") }
    var paidTo by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("UPI") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val cats = listOf("Salary", "Rent", "Snacks", "Stationery", "Utilities")
    val modes = listOf("UPI", "Cash", "Bank Transfer")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Expense / Salary") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = { Text("Expense Title") },
                    placeholder = { Text("e.g., Teacher Monthly Salary") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text("Amount (${state.settings.currencySymbol})") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )
                OutlinedTextField(
                    value = paidTo,
                    onValueChange = { paidTo = it },
                    label = { Text("Paid To") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    modes.forEach { mode ->
                        FilterChip(
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = PastelRoseAccent) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    if (title.isBlank() || amt <= 0) {
                        error = "Please enter title and valid amount."
                    } else {
                        onSave(
                            ExpenseEntity(
                                branchId = defaultBranchId,
                                title = title.trim(),
                                category = category,
                                amount = amt,
                                date = DateUtils.todayIso(),
                                paidTo = paidTo.trim(),
                                paymentMode = paymentMode,
                                notes = notes.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier.testTag("save_expense_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BirthdaysScreen(
    state: PlaySchoolUiState,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var language by remember { mutableStateOf("EN") }
    val birthdays = remember(state.filteredStudents) { state.upcomingBirthdays() }
    val todayCount = birthdays.count { it.second == 0 }
    val weekCount = birthdays.count { it.second in 1..7 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = PastelAmberBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(WarmYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Celebration, contentDescription = null, tint = RoyalBlueDark, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student Birthdays & Wishes",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalBlueDark
                        )
                        Text(
                            text = "Today: $todayCount • This Week: $weekCount • Upcoming: ${birthdays.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PastelAmberAccent
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = language == "EN",
                    onClick = { language = "EN" },
                    label = { Text("English Wish") },
                    modifier = Modifier.testTag("bday_lang_en")
                )
                FilterChip(
                    selected = language == "HI",
                    onClick = { language = "HI" },
                    label = { Text("हिंदी शुभकामना") },
                    modifier = Modifier.testTag("bday_lang_hi")
                )
            }
        }

        if (birthdays.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Cake,
                    title = "No DOB records yet",
                    subtitle = "Add student Date of Birth inside Students to see upcoming birthdays and send 1-tap WhatsApp wishes."
                )
            }
        } else {
            items(birthdays, key = { it.first.id }) { (student, daysLeft) ->
                val isToday = daysLeft == 0
                val isSoon = daysLeft in 1..7
                val branchName = state.branchName(student.branchId)
                val wishText = if (language == "HI") {
                    "जन्मदिन मुबारक हो प्यारे ${student.name}! 🎂🎉 ${state.settings.brandName} ($branchName) परिवार की ओर से आपको खुशियों, अच्छे स्वास्थ्य और उज्जवल भविष्य की ढेर सारी शुभकामनाएं। नमस्ते ${student.parentName} जी!"
                } else {
                    "Happy Birthday, dear ${student.name}! 🎂🎉 Wishing you a joyful year filled with smiles, learning, and fun from the entire ${state.settings.brandName} ($branchName) family. Warm regards to ${student.parentName} ji!"
                }

                Surface(
                    color = if (isToday) PastelRoseBg else if (isSoon) PastelAmberBg else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isToday) 1.5.dp else 1.dp,
                            color = if (isToday) PastelRoseAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) PastelRoseAccent else PastelLavenderBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Cake,
                                        contentDescription = null,
                                        tint = if (isToday) Color.White else PastelLavenderAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(text = student.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${student.batch} • DOB: ${DateUtils.formatShort(student.dob)} • $branchName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                color = if (isToday) PastelRoseAccent else if (isSoon) PastelAmberAccent else PastelSkyBg,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = when {
                                        isToday -> "TODAY!"
                                        daysLeft == 1 -> "Tomorrow"
                                        else -> "In $daysLeft days"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday || isSoon) Color.White else PastelSkyAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ExternalActions.copyToClipboard(context, "Birthday Wish", wishText)
                                    onFeedback("Birthday wish copied for ${student.name}")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                            Button(
                                onClick = {
                                    val ok = ExternalActions.openWhatsApp(context, student.parentPhone, wishText)
                                    if (!ok) {
                                        ExternalActions.copyToClipboard(context, "Birthday Wish", wishText)
                                        onFeedback("WhatsApp unavailable — wish copied!")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("send_bday_wish_${student.id}")
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp Wish")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun csvCell(value: String): String =
    "\"${value.replace("\"", "\"\"")}\""
