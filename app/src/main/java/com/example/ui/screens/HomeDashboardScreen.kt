package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.ui.AdminModule
import com.example.ui.AdminTab
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.PastelKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelIndigoAccent
import com.example.ui.theme.PastelIndigoBg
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
import com.example.ui.theme.PastelSlateAccent
import com.example.ui.theme.PastelSlateBg
import com.example.ui.theme.PastelTealAccent
import com.example.ui.theme.PastelTealBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft

private data class QuickTileSpec(
    val title: String,
    val icon: ImageVector,
    val bg: Color,
    val accent: Color,
    val testTag: String,
    val badgeCount: Int = 0,
    val onClick: () -> Unit
)

@Composable
fun HomeDashboardScreen(
    state: PlaySchoolUiState,
    onSelectTab: (AdminTab) -> Unit,
    onOpenModule: (AdminModule, Int?) -> Unit
) {
    val activeStudents = state.filteredStudents.size
    val attendancePct = state.todayAttendancePercent()
    val pendingFees = state.totalPendingFees()
    val expiringCount = state.expiringCount()
    val openCallbacks = state.filteredCallbacks.count { !it.isResolved }
    val urgentStudents = state.filteredStudents.filter { it.dueAmount > 0 || it.status == "EXPIRING_SOON" }.take(3)

    val birthdayBadge = state.upcomingBirthdays().count { it.second <= 7 }
    val pendingUpiBadge = state.pendingUpiCount()

    val quickTiles = listOf(
        QuickTileSpec(
            title = "Digital Attendance",
            icon = Icons.AutoMirrored.Filled.FactCheck,
            bg = PastelSkyBg,
            accent = PastelSkyAccent,
            testTag = "tile_attendance",
            onClick = { onSelectTab(AdminTab.ATTENDANCE) }
        ),
        QuickTileSpec(
            title = "Fee & Membership",
            icon = Icons.Default.AccountBalanceWallet,
            bg = PastelMintBg,
            accent = PastelMintAccent,
            testTag = "tile_fees",
            badgeCount = pendingUpiBadge,
            onClick = { onSelectTab(AdminTab.FEES) }
        ),
        QuickTileSpec(
            title = "Daily Care & Safety",
            icon = Icons.Default.ChildCare,
            bg = PastelTealBg,
            accent = PastelTealAccent,
            testTag = "tile_daily_care",
            onClick = { onOpenModule(AdminModule.DAILY_CARE, null) }
        ),
        QuickTileSpec(
            title = "Activities & Learning",
            icon = Icons.Default.Palette,
            bg = PastelPeachBg,
            accent = PastelPeachAccent,
            testTag = "tile_activities",
            onClick = { onOpenModule(AdminModule.ACTIVITIES, null) }
        ),
        QuickTileSpec(
            title = "Teacher Management",
            icon = Icons.Default.SupervisedUserCircle,
            bg = PastelLavenderBg,
            accent = PastelLavenderAccent,
            testTag = "tile_teachers",
            onClick = { onOpenModule(AdminModule.TEACHERS, null) }
        ),
        QuickTileSpec(
            title = "Admission Inquiries",
            icon = Icons.Default.PersonAddAlt1,
            bg = PastelAmberBg,
            accent = PastelAmberAccent,
            testTag = "tile_inquiries",
            badgeCount = state.filteredInquiries.count { it.status == "NEW" },
            onClick = { onOpenModule(AdminModule.INQUIRIES, null) }
        ),
        QuickTileSpec(
            title = "Expenses & Salary",
            icon = Icons.Default.Payments,
            bg = PastelRoseBg,
            accent = PastelRoseAccent,
            testTag = "tile_expenses",
            onClick = { onOpenModule(AdminModule.EXPENSES, null) }
        ),
        QuickTileSpec(
            title = "Birthdays & Wishes",
            icon = Icons.Default.Cake,
            bg = PastelAmberBg,
            accent = PastelAmberAccent,
            testTag = "tile_birthdays",
            badgeCount = birthdayBadge,
            onClick = { onOpenModule(AdminModule.BIRTHDAYS, null) }
        ),
        QuickTileSpec(
            title = "Reports & Insights",
            icon = Icons.Default.BarChart,
            bg = PastelIndigoBg,
            accent = PastelIndigoAccent,
            testTag = "tile_reports",
            onClick = { onOpenModule(AdminModule.REPORTS, null) }
        ),
        QuickTileSpec(
            title = "WhatsApp Reminders",
            icon = Icons.AutoMirrored.Filled.Chat,
            bg = WhatsAppSoft,
            accent = WhatsAppGreen,
            testTag = "tile_whatsapp",
            badgeCount = state.filteredStudents.count { it.dueAmount > 0 || it.status == "EXPIRING_SOON" },
            onClick = { onOpenModule(AdminModule.WHATSAPP, null) }
        ),
        QuickTileSpec(
            title = "Notices & Events",
            icon = Icons.Default.Campaign,
            bg = PastelRoseBg,
            accent = PastelRoseAccent,
            testTag = "tile_notices",
            badgeCount = openCallbacks,
            onClick = { onOpenModule(AdminModule.NOTICES, null) }
        ),
        QuickTileSpec(
            title = "School & Settings",
            icon = Icons.Default.Settings,
            bg = PastelSlateBg,
            accent = PastelSlateAccent,
            testTag = "tile_settings",
            onClick = { onSelectTab(AdminTab.SETTINGS) }
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 2x2 Summary KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelKpiCard(
                        title = "Active Students",
                        value = "$activeStudents",
                        subtitle = "${state.activeBatches().size} Batches",
                        icon = Icons.Default.Groups,
                        bgColor = PastelSkyBg,
                        accentColor = PastelSkyAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_students"),
                        onClick = { onSelectTab(AdminTab.STUDENTS) }
                    )
                    PastelKpiCard(
                        title = "Today's Attendance",
                        value = "$attendancePct%",
                        subtitle = DateUtils.formatShort(DateUtils.todayIso()),
                        icon = Icons.Default.EventAvailable,
                        bgColor = PastelMintBg,
                        accentColor = PastelMintAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_attendance"),
                        onClick = { onSelectTab(AdminTab.ATTENDANCE) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelKpiCard(
                        title = "Pending Fees",
                        value = DateUtils.formatInr(pendingFees, state.settings.currencySymbol),
                        subtitle = "${state.filteredStudents.count { it.dueAmount > 0 }} Due",
                        icon = Icons.Default.AccountBalanceWallet,
                        bgColor = PastelPeachBg,
                        accentColor = PastelPeachAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_pending_fees"),
                        onClick = { onSelectTab(AdminTab.FEES) }
                    )
                    PastelKpiCard(
                        title = "Expiring Soon",
                        value = "$expiringCount",
                        subtitle = "Renewals",
                        icon = Icons.Default.HourglassTop,
                        bgColor = PastelLavenderBg,
                        accentColor = PastelLavenderAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_expiring"),
                        onClick = { onOpenModule(AdminModule.WHATSAPP, null) }
                    )
                }
            }
        }

        // 3x3 Quick Access Colorful Icon Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Access",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = state.branchName(state.effectiveBranchId),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickTiles.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { tile ->
                                QuickAccessTile(
                                    spec = tile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Strip for Fee/Renewal Follow-ups
        if (urgentStudents.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Action Needed • Dues & Renewals",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenModule(AdminModule.WHATSAPP, null) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    urgentStudents.forEach { student ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                    RoundedCornerShape(18.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        StatusPill(status = student.status)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${student.batch} • Due ${DateUtils.formatInr(student.dueAmount, state.settings.currencySymbol)} • Renew ${DateUtils.formatShort(student.expiryDate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = { onOpenModule(AdminModule.WHATSAPP, student.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                        containerColor = WhatsAppSoft,
                                        contentColor = WhatsAppGreen
                                    ),
                                    modifier = Modifier.testTag("home_remind_student_${student.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remind", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Branch Snapshot Banner
        item {
            Surface(
                color = PastelTealBg.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PastelTealAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = PastelTealAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total Collected: ${DateUtils.formatInr(state.totalCollectedFees(), state.settings.currencySymbol)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "${state.filteredTeachers.size} Teachers • ${state.filteredInquiries.size} Admission Leads • ${state.filteredNotices.size} Notices",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }

        item {
            ContactFooter(settings = state.settings)
        }
    }
}

@Composable
private fun QuickAccessTile(
    spec: QuickTileSpec,
    modifier: Modifier = Modifier
) {
    Surface(
        color = spec.bg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = spec.onClick)
            .border(1.dp, spec.accent.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
            .testTag(spec.testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            if (spec.badgeCount > 0) {
                Surface(
                    color = spec.accent,
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "${spec.badgeCount}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = spec.title,
                        tint = spec.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
