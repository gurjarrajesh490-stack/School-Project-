package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ActivityPostEntity
import com.example.data.DateUtils
import com.example.data.TeacherEntity
import com.example.data.UserSession
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExternalActions
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelLavenderAccent
import com.example.ui.theme.PastelLavenderBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue

@Composable
fun ActivitiesScreen(
    state: PlaySchoolUiState,
    onSaveActivity: (ActivityPostEntity) -> Unit,
    onDeleteActivity: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf("All") }
    var showPostDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Rhymes", "Drawing", "Motor Skills", "Meal & Nap", "Homework")
    val filtered = state.filteredActivities.filter {
        selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Palette,
                        title = "No daily activities yet",
                        subtitle = "Post rhymes, art, meal/nap updates, or homework so parents see them live."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { post ->
                    val (bg, fg) = activityColors(post.category)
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(color = bg, shape = RoundedCornerShape(99.dp)) {
                                        Text(
                                            text = post.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = fg,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = post.batch,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteActivity(post.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete activity",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = post.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${state.branchName(post.branchId)} • Posted by ${post.postedBy} • ${DateUtils.formatShort(post.date)} ${post.timeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showPostDialog = true },
            containerColor = RoyalBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_activity_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Post daily activity")
        }
    }

    if (showPostDialog) {
        PostActivityDialog(
            state = state,
            onDismiss = { showPostDialog = false },
            onSave = {
                onSaveActivity(it)
                showPostDialog = false
            }
        )
    }
}

fun activityColors(category: String): Pair<Color, Color> = when (category) {
    "Rhymes" -> PastelSkyBg to PastelSkyAccent
    "Drawing" -> PastelPeachBg to PastelPeachAccent
    "Motor Skills" -> PastelMintBg to PastelMintAccent
    "Meal & Nap" -> PastelAmberBg to PastelAmberAccent
    else -> PastelLavenderBg to PastelLavenderAccent
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostActivityDialog(
    state: PlaySchoolUiState,
    onDismiss: () -> Unit,
    onSave: (ActivityPostEntity) -> Unit
) {
    val teacherSession = state.session as? UserSession.Teacher
    val lockedBranchId = when (val s = state.session) {
        is UserSession.Principal -> s.branchId
        is UserSession.Teacher -> s.branchId
        else -> null
    }
    var branchId by remember {
        mutableIntStateOf(lockedBranchId ?: state.selectedBranchId ?: state.branches.firstOrNull()?.id ?: 1)
    }
    val batches = state.activeBatches()
    var batch by remember { mutableStateOf(teacherSession?.assignedBatch ?: batches.first()) }
    var category by remember { mutableStateOf("Rhymes") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var postedBy by remember {
        mutableStateOf(
            when (state.session) {
                is UserSession.Teacher -> state.activeTeacher?.name ?: "Class Teacher"
                is UserSession.Principal -> state.activeBranch?.principalName ?: "School Principal"
                else -> "Franchise Admin"
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Daily Learning Update") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (lockedBranchId == null && state.branches.isNotEmpty()) {
                    Text("School", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.branches.forEach { b ->
                            FilterChip(selected = branchId == b.id, onClick = { branchId = b.id }, label = { Text(b.name) })
                        }
                    }
                }
                if (teacherSession == null) {
                    Text("Batch", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        batches.forEach { b ->
                            FilterChip(selected = batch == b, onClick = { batch = b }, label = { Text(b) })
                        }
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Rhymes", "Drawing", "Motor Skills", "Meal & Nap", "Homework").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details for Parents *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = postedBy,
                    onValueChange = { postedBy = it },
                    label = { Text("Posted By") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ActivityPostEntity(
                            branchId = branchId,
                            batch = batch,
                            category = category,
                            title = title.trim(),
                            description = description.trim(),
                            postedBy = postedBy.trim().ifBlank { "Teacher" },
                            date = DateUtils.todayIso(),
                            timeLabel = DateUtils.nowTimestampLabel().substringAfter(", ")
                        )
                    )
                },
                enabled = title.isNotBlank() && description.isNotBlank()
            ) { Text("Publish to Parents") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun TeachersScreen(
    state: PlaySchoolUiState,
    onSaveTeacher: (TeacherEntity) -> Unit,
    onDeleteTeacher: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.filteredTeachers.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.SupervisedUserCircle,
                        title = "No teachers assigned",
                        subtitle = "Tap + to create Teacher Login credentials and assign batches."
                    )
                }
            } else {
                items(state.filteredTeachers, key = { it.id }) { teacher ->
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(PastelLavenderBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = teacher.name.removePrefix("Ms. ").removePrefix("Mrs. ").take(2).uppercase(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PastelLavenderAccent
                                        )
                                    }
                                    Column {
                                        Text(teacher.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${teacher.roleTitle} • Batch: ${teacher.assignedBatch}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = state.branchName(teacher.branchId),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                StatusPill(status = teacher.status)
                            }

                            Surface(
                                color = PastelSkyBg.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Key, contentDescription = null, tint = PastelSkyAccent, modifier = Modifier.size(15.dp))
                                        Text(
                                            text = "Login: ${teacher.email} • Pass: ${teacher.password}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF0F172A)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val shareBody = "👩‍🏫 ${state.branchName(teacher.branchId)} — Teacher Login\nName: ${teacher.name}\nBatch: ${teacher.assignedBatch}\nLogin ID: ${teacher.email}\nPassword: ${teacher.password}"
                                            ExternalActions.shareText(context, "Teacher Login Credentials", shareBody)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Share", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = teacher.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("PRESENT" to "Present", "HALF_DAY" to "Half Day", "ON_LEAVE" to "Leave").forEach { (code, label) ->
                                        FilterChip(
                                            selected = teacher.status == code,
                                            onClick = { onSaveTeacher(teacher.copy(status = code)) },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingTeacher = teacher }, modifier = Modifier.size(40.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit teacher", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteTeacher(teacher.id) }, modifier = Modifier.size(40.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete teacher", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = RoyalBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_teacher_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add teacher")
        }
    }

    if (showAddDialog || editingTeacher != null) {
        TeacherFormDialog(
            state = state,
            initial = editingTeacher,
            onDismiss = { showAddDialog = false; editingTeacher = null },
            onSave = {
                onSaveTeacher(it)
                showAddDialog = false
                editingTeacher = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherFormDialog(
    state: PlaySchoolUiState,
    initial: TeacherEntity?,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    val lockedBranchId = (state.session as? UserSession.Principal)?.branchId
    val batches = state.activeBatches()

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var roleTitle by remember { mutableStateOf(initial?.roleTitle ?: "Preschool Educator") }
    var branchId by remember {
        mutableIntStateOf(initial?.branchId ?: lockedBranchId ?: state.selectedBranchId ?: state.branches.firstOrNull()?.id ?: 1)
    }
    var assignedBatch by remember { mutableStateOf(initial?.assignedBatch ?: batches.first()) }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var password by remember { mutableStateOf(initial?.password ?: "teach123") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Teacher Login" else "Edit Teacher") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (initial == null && email.isBlank()) {
                            val slug = it.lowercase().replace(Regex("[^a-z]"), "").take(10)
                            if (slug.length >= 3) email = "$slug@littlebloom.in"
                        }
                    },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = roleTitle, onValueChange = { roleTitle = it }, label = { Text("Role / Designation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (lockedBranchId == null && state.branches.isNotEmpty()) {
                    Text("Assigned School", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.branches.forEach { b ->
                            FilterChip(selected = branchId == b.id, onClick = { branchId = b.id }, label = { Text(b.name) })
                        }
                    }
                }
                Text("Assigned Batch", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    batches.forEach { b ->
                        FilterChip(selected = assignedBatch == b, onClick = { assignedBatch = b }, label = { Text(b) })
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Teacher Login ID / Email *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Teacher Password *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        TeacherEntity(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            branchId = branchId,
                            assignedBatch = assignedBatch,
                            roleTitle = roleTitle.trim().ifBlank { "Teacher" },
                            phone = phone.trim().ifBlank { "9829000000" },
                            email = email.trim().ifBlank { "teacher@littlebloom.in" },
                            password = password.trim().ifBlank { "teach123" },
                            status = initial?.status ?: "PRESENT"
                        )
                    )
                },
                enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank()
            ) { Text("Save Teacher") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
