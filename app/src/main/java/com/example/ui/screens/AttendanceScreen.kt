package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.RoyalBlue

@Composable
fun AttendanceScreen(
    state: PlaySchoolUiState,
    onMarkAttendance: (StudentEntity, String, String) -> Unit,
    onMarkAllPresent: (List<StudentEntity>, String) -> Unit
) {
    val dateOptions = remember { (0 downTo -6).map { DateUtils.offsetDaysIso(it) } }
    var selectedDate by remember { mutableStateOf(dateOptions.first()) }
    var selectedBatch by remember { mutableStateOf("All") }

    val teacherBatch = (state.session as? com.example.data.UserSession.Teacher)?.assignedBatch
    val batches = if (teacherBatch != null) listOf(teacherBatch) else listOf("All") + state.activeBatches()
    val students = state.filteredStudents.filter {
        teacherBatch != null || selectedBatch == "All" || it.batch.equals(selectedBatch, ignoreCase = true)
    }

    val recordMap = state.filteredAttendance
        .filter { it.date == selectedDate }
        .associateBy { it.studentId }

    val presentCount = students.count { recordMap[it.id]?.status == "PRESENT" }
    val absentCount = students.count { recordMap[it.id]?.status == "ABSENT" }
    val leaveCount = students.count { recordMap[it.id]?.status == "LEAVE" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date Picker Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Select Date • ${DateUtils.formatDisplay(selectedDate)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dateOptions.forEachIndexed { idx, iso ->
                        val label = when (idx) {
                            0 -> "Today (${DateUtils.formatShort(iso)})"
                            1 -> "Yesterday"
                            else -> DateUtils.formatShort(iso)
                        }
                        FilterChip(
                            selected = selectedDate == iso,
                            onClick = { selectedDate = iso },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Batch Filter + Mark All Present
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    batches.forEach { batch ->
                        FilterChip(
                            selected = selectedBatch == batch,
                            onClick = { selectedBatch = batch },
                            label = { Text(batch) }
                        )
                    }
                }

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
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniCounter("Present", presentCount, PastelMintAccent)
                            MiniCounter("Absent", absentCount, PastelRoseAccent)
                            MiniCounter("Leave", leaveCount, PastelAmberAccent)
                        }
                        Button(
                            onClick = { onMarkAllPresent(students, selectedDate) },
                            enabled = students.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("mark_all_present_button")
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mark All", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.FactCheck,
                    title = "No students in this batch",
                    subtitle = "Select another batch or branch to mark daily attendance."
                )
            }
        } else {
            items(students, key = { it.id }) { student ->
                val currentStatus = recordMap[student.id]?.status ?: "UNMARKED"
                val monthlyPct = state.monthlyAttendancePercentForStudent(student.id)

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${student.batch} • ${state.branchName(student.branchId)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "Month: $monthlyPct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AttendanceOptionPill(
                                label = "Present",
                                selected = currentStatus == "PRESENT",
                                selectedBg = PastelMintBg,
                                selectedFg = PastelMintAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("att_present_${student.id}"),
                                onClick = { onMarkAttendance(student, selectedDate, "PRESENT") }
                            )
                            AttendanceOptionPill(
                                label = "Absent",
                                selected = currentStatus == "ABSENT",
                                selectedBg = PastelRoseBg,
                                selectedFg = PastelRoseAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("att_absent_${student.id}"),
                                onClick = { onMarkAttendance(student, selectedDate, "ABSENT") }
                            )
                            AttendanceOptionPill(
                                label = "Leave",
                                selected = currentStatus == "LEAVE",
                                selectedBg = PastelAmberBg,
                                selectedFg = PastelAmberAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("att_leave_${student.id}"),
                                onClick = { onMarkAttendance(student, selectedDate, "LEAVE") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCounter(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AttendanceOptionPill(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) selectedFg else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
