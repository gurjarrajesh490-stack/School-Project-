package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityPostEntity
import com.example.data.DailyCareLogEntity
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.TeacherTab
import com.example.ui.components.ContactFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PastelKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WarmYellow

@Composable
fun TeacherPortalScreen(
    state: PlaySchoolUiState,
    onSelectTab: (TeacherTab) -> Unit,
    onMarkAttendance: (StudentEntity, String, String) -> Unit,
    onMarkAllPresent: (List<StudentEntity>, String) -> Unit,
    onSaveCareLog: (DailyCareLogEntity, String) -> Unit = { _, _ -> },
    onSaveActivity: (ActivityPostEntity) -> Unit,
    onDeleteActivity: (Int) -> Unit,
    onFeedback: (String) -> Unit = {},
    onLogout: () -> Unit
) {
    val teacherSession = state.session as? UserSession.Teacher ?: return
    val teacher = state.activeTeacher
    val schoolName = state.branchName(teacherSession.branchId)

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
                        Text(
                            text = schoolName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = "TEACHER • ${teacherSession.assignedBatch.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = teacher?.name ?: "Class Teacher",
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
                            .testTag("teacher_logout_button")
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
            NavigationBar(windowInsets = WindowInsets.navigationBars) {
                val navItems = listOf(
                    Triple(TeacherTab.HOME, "Home", Icons.Default.Home),
                    Triple(TeacherTab.ATTENDANCE, "Attendance", Icons.AutoMirrored.Filled.FactCheck),
                    Triple(TeacherTab.CARE, "Care", Icons.Default.ChildCare),
                    Triple(TeacherTab.ACTIVITIES, "Activities", Icons.Default.Palette),
                    Triple(TeacherTab.STUDENTS, "Batch", Icons.Default.Groups)
                )
                navItems.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = state.activeTeacherTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("teacher_nav_${tab.name.lowercase()}")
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
            when (state.activeTeacherTab) {
                TeacherTab.HOME -> TeacherHomeTab(
                    state = state,
                    assignedBatch = teacherSession.assignedBatch,
                    onGoAttendance = { onSelectTab(TeacherTab.ATTENDANCE) },
                    onGoActivities = { onSelectTab(TeacherTab.ACTIVITIES) }
                )

                TeacherTab.ATTENDANCE -> AttendanceScreen(
                    state = state,
                    onMarkAttendance = onMarkAttendance,
                    onMarkAllPresent = onMarkAllPresent
                )

                TeacherTab.CARE -> DailyCareAndSafetyScreen(
                    state = state,
                    onSaveCareLog = onSaveCareLog,
                    onFeedback = onFeedback,
                    onBack = { onSelectTab(TeacherTab.HOME) }
                )

                TeacherTab.ACTIVITIES -> ActivitiesScreen(
                    state = state,
                    onSaveActivity = onSaveActivity,
                    onDeleteActivity = onDeleteActivity,
                    onBack = { onSelectTab(TeacherTab.HOME) }
                )

                TeacherTab.STUDENTS -> TeacherBatchRosterTab(state = state, assignedBatch = teacherSession.assignedBatch)
            }
        }
    }
}

@Composable
private fun TeacherHomeTab(
    state: PlaySchoolUiState,
    assignedBatch: String,
    onGoAttendance: () -> Unit,
    onGoActivities: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PastelKpiCard(
                    title = "$assignedBatch Students",
                    value = "${state.filteredStudents.size}",
                    subtitle = "Assigned Batch",
                    icon = Icons.Default.Groups,
                    bgColor = PastelSkyBg,
                    accentColor = PastelSkyAccent,
                    modifier = Modifier.weight(1f)
                )
                PastelKpiCard(
                    title = "Today's Attendance",
                    value = "${state.todayAttendancePercent()}%",
                    subtitle = DateUtils.formatShort(DateUtils.todayIso()),
                    icon = Icons.AutoMirrored.Filled.FactCheck,
                    bgColor = PastelMintBg,
                    accentColor = PastelMintAccent,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAttendance
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onGoAttendance,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mark Attendance")
                }
                Button(
                    onClick = onGoActivities,
                    colors = ButtonDefaults.buttonColors(containerColor = PastelPeachAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post Activity")
                }
            }
        }

        item {
            Text(
                text = "Recent $assignedBatch Updates (${state.filteredActivities.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (state.filteredActivities.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Palette,
                    title = "No classroom updates yet",
                    subtitle = "Post daily rhymes, art, or meal/nap reports for parents of $assignedBatch."
                )
            }
        } else {
            items(state.filteredActivities.take(4), key = { it.id }) { post ->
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
                            Text(post.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Surface(color = PastelPeachBg, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = post.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PastelPeachAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = post.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { ContactFooter(settings = state.settings) }
    }
}

@Composable
private fun TeacherBatchRosterTab(
    state: PlaySchoolUiState,
    assignedBatch: String
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "$assignedBatch Batch Roster (${state.filteredStudents.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.filteredStudents.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Groups,
                    title = "No students in $assignedBatch",
                    subtitle = "Students enrolled by your Principal in $assignedBatch will appear here."
                )
            }
        } else {
            items(state.filteredStudents, key = { it.id }) { student ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${student.name} (${student.ageYears})", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Parent: ${student.parentName} • ${student.parentPhone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(status = student.status)
                            Text(
                                text = "Month: ${state.monthlyAttendancePercentForStudent(student.id)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }
        }
    }
}
