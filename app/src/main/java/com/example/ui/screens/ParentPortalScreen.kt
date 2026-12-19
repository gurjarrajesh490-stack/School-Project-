package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.FeePaymentEntity
import com.example.data.StudentEntity
import com.example.ui.ParentTab
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.PastelKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UpiQrCard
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
fun ParentPortalScreen(
    state: PlaySchoolUiState,
    onSelectTab: (ParentTab) -> Unit,
    onViewReceipt: (FeePaymentEntity) -> Unit,
    onSubmitCallback: (StudentEntity, String, String) -> Unit,
    onSubmitUpiRequest: (StudentEntity, Int, String, String) -> Unit = { _, _, _, _ -> },
    onFeedback: (String) -> Unit = {},
    onLogout: () -> Unit
) {
    val student = state.activeParentStudent
    if (student == null) {
        EmptyStateCard(
            icon = Icons.Default.ChildCare,
            title = "Student profile unavailable",
            subtitle = "Please sign in again from the Parent Portal login."
        )
        return
    }

    val branch = state.branchById(student.branchId)
    var showCallbackDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(RoyalBlue, RoyalBlueDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.settings.brandName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = "PARENT PORTAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "${student.name} • ${branch?.name ?: ""}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .testTag("parent_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_logout),
                            tint = Color.White
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars
            ) {
                val navItems = listOf(
                    Triple(ParentTab.OVERVIEW, stringResource(R.string.parent_nav_overview), Icons.Default.ChildCare),
                    Triple(ParentTab.ATTENDANCE, stringResource(R.string.parent_nav_attendance), Icons.Default.CalendarMonth),
                    Triple(ParentTab.FEES, stringResource(R.string.parent_nav_fees), Icons.Default.AccountBalanceWallet),
                    Triple(ParentTab.ACTIVITIES, stringResource(R.string.parent_nav_activities), Icons.Default.Palette)
                )
                navItems.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = state.activeParentTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("parent_nav_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.activeParentTab) {
                ParentTab.OVERVIEW -> ParentOverviewTab(
                    state = state,
                    student = student,
                    onRequestCallback = { showCallbackDialog = true }
                )

                ParentTab.ATTENDANCE -> ParentAttendanceTab(
                    state = state,
                    student = student
                )

                ParentTab.FEES -> ParentFeesTab(
                    state = state,
                    student = student,
                    onViewReceipt = onViewReceipt,
                    onRequestRenewal = { showCallbackDialog = true },
                    onSubmitUpiRequest = onSubmitUpiRequest,
                    onFeedback = onFeedback
                )

                ParentTab.ACTIVITIES -> ParentActivitiesTab(
                    state = state,
                    student = student
                )
            }
        }
    }

    if (showCallbackDialog) {
        ParentCallbackDialog(
            state = state,
            student = student,
            onDismiss = { showCallbackDialog = false },
            onSubmit = { type, note ->
                onSubmitCallback(student, type, note)
                showCallbackDialog = false
            }
        )
    }
}

@Composable
private fun ParentOverviewTab(
    state: PlaySchoolUiState,
    student: StudentEntity,
    onRequestCallback: () -> Unit
) {
    val branch = state.branchById(student.branchId)
    val attendancePct = state.monthlyAttendancePercentForStudent(student.id)
    val childNotices = state.notices.filter { it.branchId == null || it.branchId == student.branchId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Child Profile Hero Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_parent_banner_1797083956633),
                            contentDescription = stringResource(R.string.cd_parent_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "${student.batch} • ${student.ageYears}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmYellow
                                )
                            }
                            StatusPill(status = student.status)
                        }
                    }

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${branch?.name ?: "Play School"} — ${branch?.cityArea ?: ""}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalBlue
                        )
                        Text(
                            text = "Parent: ${student.parentName} • Registered Mobile: ${student.parentPhone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (branch != null) {
                            Text(
                                text = "Branch Head: ${branch.principalName} • ${branch.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // KPI Snapshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PastelKpiCard(
                    title = "Monthly Attendance",
                    value = "$attendancePct%",
                    subtitle = DateUtils.currentMonthTitle().take(3),
                    icon = Icons.Default.CalendarMonth,
                    bgColor = PastelMintBg,
                    accentColor = PastelMintAccent,
                    modifier = Modifier.weight(1f)
                )
                PastelKpiCard(
                    title = "Membership Plan",
                    value = student.membershipPlan,
                    subtitle = "Renew ${DateUtils.formatShort(student.expiryDate)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    bgColor = PastelLavenderBg,
                    accentColor = PastelLavenderAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Daily Care & Safety Pickup OTP card
        item {
            val today = DateUtils.todayIso()
            val todayCare = state.dailyCareLogs.find { it.studentId == student.id && it.date == today }
            Surface(
                color = PastelSkyBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RoyalBlue.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                            Text("Today's Daily Care & Safety", style = MaterialTheme.typography.titleSmall, color = RoyalBlueDark)
                        }
                        if (todayCare?.pickupOtp?.isNotBlank() == true) {
                            Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = "OTP: ${todayCare.pickupOtp}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (todayCare != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(todayCare.mealStatus, modifier = Modifier.weight(1f))
                            StatusPill(todayCare.napStatus, modifier = Modifier.weight(1f))
                            StatusPill(todayCare.mood, modifier = Modifier.weight(1f))
                        }
                        Text(
                            text = buildString {
                                if (todayCare.checkInTime.isNotBlank()) append("Checked In: ${todayCare.checkInTime}")
                                if (todayCare.checkOutTime.isNotBlank()) append(" • Picked Up: ${todayCare.checkOutTime} (${todayCare.pickedUpBy})")
                            }.ifBlank { "Child care log initialized for today." },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                        if (todayCare.notes.isNotBlank()) {
                            Text(
                                text = "Teacher Note: ${todayCare.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PastelSkyAccent
                            )
                        }
                    } else {
                        Text(
                            text = "Today's meal, nap, mood & safe pickup OTP will appear once teacher checks in ${student.name}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }

                    // Medical & Guardian Info Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (student.bloodGroup.isNotBlank()) {
                            Surface(color = PastelPeachBg, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Default.Bloodtype, contentDescription = null, tint = PastelPeachAccent, modifier = Modifier.size(13.dp))
                                    Text(student.bloodGroup, style = MaterialTheme.typography.labelSmall, color = PastelPeachAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (student.allergies.isNotBlank() && !student.allergies.equals("None", ignoreCase = true)) {
                            Surface(color = PastelRoseBg, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = PastelRoseAccent, modifier = Modifier.size(13.dp))
                                    Text(student.allergies, style = MaterialTheme.typography.labelSmall, color = PastelRoseAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (student.authorizedGuardian.isNotBlank()) {
                        Text(
                            text = "Authorized Pickup: ${student.authorizedGuardian}" +
                                if (student.emergencyContact.isNotBlank()) " • Emergency: ${student.emergencyContact}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        // Request Renewal / Callback CTA
        item {
            Button(
                onClick = onRequestCallback,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("parent_request_callback_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.PhoneCallback, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Request Renewal / Callback", style = MaterialTheme.typography.titleMedium)
            }
        }

        // Upcoming Notices for Child's Branch
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = PastelRoseAccent)
                Text("Upcoming Notices & Events", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(childNotices, key = { it.id }) { notice ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(notice.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(
                            text = DateUtils.formatShort(notice.eventDate),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalBlue
                        )
                    }
                    Text(
                        text = notice.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { ContactFooter(settings = state.settings) }
    }
}

@Composable
private fun ParentAttendanceTab(
    state: PlaySchoolUiState,
    student: StudentEntity
) {
    val monthPrefix = DateUtils.currentMonthPrefix()
    val childRecords = state.attendance.filter {
        it.studentId == student.id && it.date.startsWith(monthPrefix)
    }.associateBy { it.date }

    val presentDays = childRecords.values.count { it.status == "PRESENT" }
    val absentDays = childRecords.values.count { it.status == "ABSENT" }
    val leaveDays = childRecords.values.count { it.status == "LEAVE" }
    val monthDays = remember { DateUtils.currentMonthDays() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = PastelSkyBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = DateUtils.currentMonthTitle(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Present: $presentDays • Absent: $absentDays • Leave: $leaveDays",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }
                    Text(
                        text = "${state.monthlyAttendancePercentForStudent(student.id)}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PastelSkyAccent
                    )
                }
            }
        }

        // Calendar Grid
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Attendance Calendar", style = MaterialTheme.typography.titleMedium)

                    monthDays.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            week.forEach { (dayNum, iso) ->
                                val status = childRecords[iso]?.status
                                val (bg, fg) = when (status) {
                                    "PRESENT" -> PastelMintBg to PastelMintAccent
                                    "ABSENT" -> PastelRoseBg to PastelRoseAccent
                                    "LEAVE" -> PastelAmberBg to PastelAmberAccent
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) to MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = fg,
                                            textAlign = TextAlign.Center
                                        )
                                        if (status != null) {
                                            Text(
                                                text = status.take(1),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = fg
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot("P = Present", PastelMintAccent)
                        LegendDot("A = Absent", PastelRoseAccent)
                        LegendDot("L = Leave", PastelAmberAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ParentFeesTab(
    state: PlaySchoolUiState,
    student: StudentEntity,
    onViewReceipt: (FeePaymentEntity) -> Unit,
    onRequestRenewal: () -> Unit,
    onSubmitUpiRequest: (StudentEntity, Int, String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val branch = state.branchById(student.branchId)
    val myReceipts = state.payments.filter { it.studentId == student.id }
    val myUpiRequests = state.upiRequests.filter { it.studentId == student.id }
    val schoolUpiId = branch?.upiId?.ifBlank { "littlebloom@upi" } ?: "littlebloom@upi"
    val payableAmount = if (student.dueAmount > 0) student.dueAmount else student.planFee
    var showUtrDialog by remember { mutableStateOf(false) }

    val progress = if (student.planFee > 0) {
        (student.paidAmount.toFloat() / student.planFee.toFloat()).coerceIn(0f, 1f)
    } else 1f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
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
                        Column {
                            Text("${student.membershipPlan} Membership", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Valid: ${DateUtils.formatDisplay(student.startDate)} → ${DateUtils.formatDisplay(student.expiryDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(status = student.status)
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = if (student.dueAmount == 0) PastelMintAccent else RoyalBlue
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Paid: ${DateUtils.formatInr(student.paidAmount, state.settings.currencySymbol)} / ${DateUtils.formatInr(student.planFee, state.settings.currencySymbol)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = if (student.dueAmount > 0) "Balance: ${DateUtils.formatInr(student.dueAmount, state.settings.currencySymbol)}" else "Paid in Full",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (student.dueAmount > 0) MaterialTheme.colorScheme.error else PastelMintAccent
                        )
                    }

                    Button(
                        onClick = onRequestRenewal,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.PhoneCallback, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Request Renewal / Payment Callback")
                    }
                }
            }
        }

        // School UPI QR Pay & UTR Proof Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UpiQrCard(
                    upiId = schoolUpiId,
                    payeeName = branch?.name ?: state.settings.brandName,
                    amount = payableAmount,
                    currencySymbol = state.settings.currencySymbol,
                    onCopyUpi = {
                        ExternalActions.copyToClipboard(context, "School UPI ID", schoolUpiId)
                        onFeedback("UPI ID copied: $schoolUpiId")
                    },
                    onOpenUpiApp = {
                        val ok = ExternalActions.openUpiApp(
                            context = context,
                            upiId = schoolUpiId,
                            payeeName = branch?.name ?: state.settings.brandName,
                            amount = payableAmount,
                            note = "${student.name} ${student.membershipPlan} Fee"
                        )
                        if (!ok) {
                            ExternalActions.copyToClipboard(context, "School UPI ID", schoolUpiId)
                            onFeedback("No UPI app found — UPI ID copied!")
                        }
                    }
                )
                OutlinedButton(
                    onClick = { showUtrDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("parent_submit_utr_button")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Already Paid? Submit UTR / Payment Proof")
                }
            }
        }

        if (myUpiRequests.isNotEmpty()) {
            item {
                Text("My UPI Payment Proofs (${myUpiRequests.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(myUpiRequests, key = { "upi_${it.id}" }) { req ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("UTR: ${req.utrNumber}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                            Text(
                                text = "${DateUtils.formatInr(req.amount, state.settings.currencySymbol)} • ${req.submittedAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(status = req.status)
                    }
                }
            }
        }

        item {
            Text("Printable Fee Receipts (${myReceipts.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (myReceipts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "No fee receipts yet",
                    subtitle = "Receipts appear here immediately once your fee payment is recorded by the school."
                )
            }
        } else {
            items(myReceipts, key = { it.id }) { receipt ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(receipt.receiptNo, style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                            Text(
                                text = "${receipt.planName} • ${receipt.paymentMode} • ${DateUtils.formatDisplay(receipt.paymentDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = DateUtils.formatInr(receipt.amount, state.settings.currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                color = PastelMintAccent
                            )
                            OutlinedButton(
                                onClick = { onViewReceipt(receipt) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("parent_receipt_${receipt.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("View / Print", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUtrDialog) {
        var amountText by remember { mutableStateOf(payableAmount.toString()) }
        var utrText by remember { mutableStateOf("") }
        var noteText by remember { mutableStateOf("Paid via UPI") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showUtrDialog = false },
            title = { Text("Submit UPI Payment Proof") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the 12-digit UTR / Transaction ID after paying to $schoolUpiId.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; err = null },
                        label = { Text("Amount Paid (${state.settings.currencySymbol})") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = utrText,
                        onValueChange = { utrText = it.trim(); err = null },
                        label = { Text("UTR / Ref Number") },
                        placeholder = { Text("e.g., 435612897654") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("parent_utr_input")
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    err?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = PastelRoseAccent) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toIntOrNull() ?: 0
                        if (amt <= 0 || utrText.length < 6) {
                            err = "Please enter a valid amount and UTR number (min 6 chars)."
                        } else {
                            onSubmitUpiRequest(student, amt, utrText, noteText)
                            showUtrDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier.testTag("confirm_utr_submit_button")
                ) {
                    Text("Send for Approval")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUtrDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ParentActivitiesTab(
    state: PlaySchoolUiState,
    student: StudentEntity
) {
    val myActivities = state.activities.filter {
        it.branchId == student.branchId && it.batch.equals(student.batch, ignoreCase = true)
    }.ifEmpty {
        state.activities.filter { it.branchId == student.branchId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Daily Learning Feed • ${student.batch}",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (myActivities.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Palette,
                    title = "No classroom updates yet",
                    subtitle = "Rhymes, drawing, meal/nap reports, and homework posted by teachers will appear here."
                )
            }
        } else {
            items(myActivities, key = { it.id }) { post ->
                val (bg, fg) = activityColors(post.category)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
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
                            Surface(color = bg, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = post.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${DateUtils.formatShort(post.date)} • ${post.timeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(post.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = post.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Shared by ${post.postedBy}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentCallbackDialog(
    state: PlaySchoolUiState,
    student: StudentEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    val context = LocalContext.current
    val branch = state.branchById(student.branchId)
    var requestType by remember { mutableStateOf("Renewal Request") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Renewal / Callback") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Notify ${branch?.name ?: state.settings.brandName} for ${student.name}'s membership renewal or fee query.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = requestType == "Renewal Request",
                        onClick = { requestType = "Renewal Request" },
                        label = { Text("Renewal") }
                    )
                    FilterChip(
                        selected = requestType == "Callback Request",
                        onClick = { requestType = "Callback Request" },
                        label = { Text("Callback") }
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Preferred Plan / Note (optional)") },
                    placeholder = { Text("e.g. Interested in Quarterly Plan renewal") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        val msg = "Namaste ${state.settings.brandName}, I am ${student.parentName} (parent of ${student.name}, ${student.batch}). I would like to submit a $requestType. ${note.trim()}"
                        ExternalActions.openWhatsApp(context, branch?.phone ?: state.settings.phone, msg)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Also Ping School on WhatsApp", color = WhatsAppGreen)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(requestType, note) },
                modifier = Modifier.testTag("submit_callback_button")
            ) { Text("Send Request") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
