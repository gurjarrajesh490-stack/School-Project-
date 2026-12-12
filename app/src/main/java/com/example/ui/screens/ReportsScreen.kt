package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.ui.PlaySchoolUiState
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelIndigoAccent
import com.example.ui.theme.PastelLavenderAccent
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.RoyalBlue

@Composable
fun ReportsScreen(
    state: PlaySchoolUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scopedBranches = if (state.effectiveBranchId != null) {
        state.branches.filter { it.id == state.effectiveBranchId }
    } else {
        state.branches
    }

    val activeCount = state.filteredStudents.count { it.status == "ACTIVE" }
    val expiringCount = state.filteredStudents.count { it.status == "EXPIRING_SOON" }
    val dueCount = state.filteredStudents.count { it.status == "DUE" }
    val totalStudents = state.filteredStudents.size.coerceAtLeast(1)

    val newLeads = state.filteredInquiries.count { it.status == "NEW" }
    val visitedLeads = state.filteredInquiries.count { it.status == "VISITED" }
    val convertedLeads = state.filteredInquiries.count { it.status == "CONVERTED" }
    val totalLeads = state.filteredInquiries.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Branch-wise Fee Collection vs Pending Dues
        item {
            ReportCard(
                title = "Fee Collection vs. Pending Dues",
                subtitle = "Branch-wise comparison in ${state.settings.currencySymbol}"
            ) {
                val maxFeeVal = scopedBranches.maxOfOrNull { b ->
                    val col = state.payments.filter { it.branchId == b.id }.sumOf { it.amount }
                    val due = state.students.filter { it.branchId == b.id }.sumOf { it.dueAmount }
                    maxOf(col, due)
                }?.coerceAtLeast(1) ?: 1

                scopedBranches.forEach { branch ->
                    val collected = state.payments.filter { it.branchId == branch.id }.sumOf { it.amount }
                    val pending = state.students.filter { it.branchId == branch.id }.sumOf { it.dueAmount }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(branch.name, style = MaterialTheme.typography.labelLarge)
                        LabeledProgressBar(
                            label = "Collected",
                            valueLabel = DateUtils.formatInr(collected, state.settings.currencySymbol),
                            fraction = collected.toFloat() / maxFeeVal.toFloat(),
                            barColor = PastelMintAccent
                        )
                        LabeledProgressBar(
                            label = "Pending",
                            valueLabel = DateUtils.formatInr(pending, state.settings.currencySymbol),
                            fraction = pending.toFloat() / maxFeeVal.toFloat(),
                            barColor = PastelPeachAccent
                        )
                    }
                }
            }
        }

        // 2. Active vs Expiring vs Due Memberships
        item {
            ReportCard(
                title = "Membership Health",
                subtitle = "${state.filteredStudents.size} enrolled students in scope"
            ) {
                LabeledProgressBar(
                    label = "Active Paid",
                    valueLabel = "$activeCount (${(activeCount * 100) / totalStudents}%)",
                    fraction = activeCount.toFloat() / totalStudents.toFloat(),
                    barColor = PastelMintAccent
                )
                LabeledProgressBar(
                    label = "Expiring Soon",
                    valueLabel = "$expiringCount (${(expiringCount * 100) / totalStudents}%)",
                    fraction = expiringCount.toFloat() / totalStudents.toFloat(),
                    barColor = PastelAmberAccent
                )
                LabeledProgressBar(
                    label = "Pending Due",
                    valueLabel = "$dueCount (${(dueCount * 100) / totalStudents}%)",
                    fraction = dueCount.toFloat() / totalStudents.toFloat(),
                    barColor = PastelRoseAccent
                )
            }
        }

        // 3. Branch-wise Attendance Rate
        item {
            ReportCard(
                title = "Attendance Rate by Branch",
                subtitle = "Based on recorded daily check-ins"
            ) {
                scopedBranches.forEach { branch ->
                    val records = state.attendance.filter { it.branchId == branch.id }
                    val pct = if (records.isEmpty()) 0 else {
                        (records.count { it.status == "PRESENT" } * 100) / records.size
                    }
                    LabeledProgressBar(
                        label = branch.name,
                        valueLabel = "$pct%",
                        fraction = pct / 100f,
                        barColor = RoyalBlue
                    )
                }
            }
        }

        // 4. Admission Inquiry Funnel
        item {
            ReportCard(
                title = "Admission Inquiry Conversions",
                subtitle = "Conversion rate: ${(convertedLeads * 100) / totalLeads}%"
            ) {
                LabeledProgressBar(
                    label = "New Inquiries",
                    valueLabel = "$newLeads",
                    fraction = newLeads.toFloat() / totalLeads.toFloat(),
                    barColor = PastelSkyAccent
                )
                LabeledProgressBar(
                    label = "Campus Visited",
                    valueLabel = "$visitedLeads",
                    fraction = visitedLeads.toFloat() / totalLeads.toFloat(),
                    barColor = PastelLavenderAccent
                )
                LabeledProgressBar(
                    label = "Converted to Students",
                    valueLabel = "$convertedLeads",
                    fraction = convertedLeads.toFloat() / totalLeads.toFloat(),
                    barColor = PastelIndigoAccent
                )
            }
        }
    }
}

@Composable
private fun ReportCard(
    title: String,
    subtitle: String,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun LabeledProgressBar(
    label: String,
    valueLabel: String,
    fraction: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = barColor)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(barColor)
            )
        }
    }
}
