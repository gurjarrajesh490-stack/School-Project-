package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BranchEntity
import com.example.data.StudentEntity
import com.example.data.TeacherEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelLavenderAccent
import com.example.ui.theme.PastelLavenderBg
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
fun LoginScreen(
    state: PlaySchoolUiState,
    onLoginFranchiseOwner: () -> Unit,
    onLoginPrincipalCredentials: (String, String) -> String?,
    onLoginPrincipalDirect: (BranchEntity) -> String?,
    onLoginTeacherCredentials: (String, String) -> String?,
    onLoginTeacherDirect: (TeacherEntity) -> String?,
    onLoginParentCredentials: (String, String) -> String?,
    onLoginParentStudent: (StudentEntity) -> Unit
) {
    // 0 = Franchise Owner, 1 = School Principal, 2 = Teacher, 3 = Parent
    var selectedRoleTab by remember { mutableIntStateOf(0) }

    var principalId by remember { mutableStateOf("") }
    var principalPassword by remember { mutableStateOf("") }

    var teacherId by remember { mutableStateOf("") }
    var teacherPassword by remember { mutableStateOf("") }

    var parentPhone by remember { mutableStateOf("") }
    var parentPin by remember { mutableStateOf("") }

    var loginError by remember { mutableStateOf<String?>(null) }

    val activeSchoolsCount = state.branches.count { it.isActive }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Hero Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_school_hero_1797083957916),
                contentDescription = stringResource(R.string.cd_school_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                RoyalBlueDark.copy(alpha = 0.52f),
                                RoyalBlueDark.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = RoyalBlueDark,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$activeSchoolsCount Active Franchise Schools • SaaS Suite",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueDark
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.settings.brandName,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = state.settings.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Select Role to Sign In",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // 2x2 Role Picker Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleTile(
                        title = "Franchise Owner",
                        subtitle = "Master Admin",
                        icon = Icons.Default.AdminPanelSettings,
                        selected = selectedRoleTab == 0,
                        bg = PastelSkyBg,
                        accent = PastelSkyAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_franchise_owner"),
                        onClick = { selectedRoleTab = 0; loginError = null }
                    )
                    RoleTile(
                        title = "School Principal",
                        subtitle = "Franchise Admin",
                        icon = Icons.Default.Apartment,
                        selected = selectedRoleTab == 1,
                        bg = PastelPeachBg,
                        accent = PastelPeachAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_principal"),
                        onClick = { selectedRoleTab = 1; loginError = null }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleTile(
                        title = "Teacher",
                        subtitle = "Batch Staff",
                        icon = Icons.Default.SupervisedUserCircle,
                        selected = selectedRoleTab == 2,
                        bg = PastelMintBg,
                        accent = PastelMintAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_teacher"),
                        onClick = { selectedRoleTab = 2; loginError = null }
                    )
                    RoleTile(
                        title = "Parent Portal",
                        subtitle = "Phone + PIN",
                        icon = Icons.Default.FamilyRestroom,
                        selected = selectedRoleTab == 3,
                        bg = PastelLavenderBg,
                        accent = PastelLavenderAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_parent"),
                        onClick = { selectedRoleTab = 3; loginError = null }
                    )
                }
            }

            // Active Role Login Panel
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedRoleTab) {
                        0 -> {
                            Text(
                                text = "Franchise Owner / Master Admin",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Create new playgroup franchise schools, generate & share Principal login credentials, monitor total franchise enrollment, and activate or suspend schools.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onLoginFranchiseOwner,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("demo_login_franchise_owner_button")
                            ) {
                                Text(
                                    text = "1-Click Demo Login: Franchise Owner",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = "School Principal Login",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = principalId,
                                onValueChange = { principalId = it; loginError = null },
                                label = { Text("Principal Login ID / Email") },
                                placeholder = { Text("e.g. jaipur@littlebloom.in") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("principal_email_input")
                            )
                            OutlinedTextField(
                                value = principalPassword,
                                onValueChange = { principalPassword = it; loginError = null },
                                label = { Text("Password") },
                                placeholder = { Text("e.g. bloom123") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("principal_password_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginPrincipalCredentials(principalId, principalPassword)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PastelPeachAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("principal_login_submit_button")
                            ) {
                                Text("Sign In as School Principal", color = Color.White)
                            }

                            Text(
                                text = "Quick 1-Click Demo Principal Logins",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.branches.forEach { school ->
                                    Surface(
                                        color = PastelPeachBg.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { loginError = onLoginPrincipalDirect(school) }
                                            .testTag("demo_principal_${school.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = school.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = Color(0xFF0F172A),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (!school.isActive) {
                                                        StatusPill(status = "DUE")
                                                    }
                                                }
                                                Text(
                                                    text = "${school.principalEmail} • Pass: ${school.principalPassword}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF334155),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = if (school.isActive) "Login" else "Suspended",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (school.isActive) PastelPeachAccent else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = "Teacher Login (Created by Principal)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = teacherId,
                                onValueChange = { teacherId = it; loginError = null },
                                label = { Text("Teacher Login ID / Email") },
                                placeholder = { Text("e.g. shalini@littlebloom.in") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("teacher_email_input")
                            )
                            OutlinedTextField(
                                value = teacherPassword,
                                onValueChange = { teacherPassword = it; loginError = null },
                                label = { Text("Password") },
                                placeholder = { Text("e.g. teach123") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("teacher_password_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginTeacherCredentials(teacherId, teacherPassword)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PastelMintAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("teacher_login_submit_button")
                            ) {
                                Text("Sign In as Teacher", color = Color.White)
                            }

                            Text(
                                text = "Quick 1-Click Demo Teacher Logins",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.teachers.take(3).forEach { teacher ->
                                    Surface(
                                        color = PastelMintBg.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { loginError = onLoginTeacherDirect(teacher) }
                                            .testTag("demo_teacher_${teacher.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${teacher.name} (${teacher.assignedBatch})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = Color(0xFF0F172A)
                                                )
                                                Text(
                                                    text = "${state.branchName(teacher.branchId)} • ${teacher.email} • ${teacher.password}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF334155),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "Login",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PastelMintAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            Text(
                                text = "Parent Portal Login",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = parentPhone,
                                onValueChange = { parentPhone = it; loginError = null },
                                label = { Text("Parent Mobile Number") },
                                placeholder = { Text("e.g. 9829011223") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_phone_input")
                            )
                            OutlinedTextField(
                                value = parentPin,
                                onValueChange = { if (it.length <= 4) { parentPin = it; loginError = null } },
                                label = { Text("4-Digit Parent PIN") },
                                placeholder = { Text("e.g. 1234") },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_pin_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginParentCredentials(parentPhone, parentPin)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PastelLavenderAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("parent_login_submit_button")
                            ) {
                                Text("Sign In to Parent Portal", color = Color.White)
                            }

                            Text(
                                text = "Quick 1-Click Demo Parent Logins",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.students.take(3).forEach { student ->
                                    Surface(
                                        color = PastelLavenderBg.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onLoginParentStudent(student) }
                                            .testTag("demo_child_${student.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(PastelLavenderAccent.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ChildCare,
                                                        contentDescription = null,
                                                        tint = PastelLavenderAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = "${student.name} (${student.batch})",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        text = "${state.branchName(student.branchId)} • ${student.parentPhone} • PIN ${student.parentPin}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFF334155),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Open",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PastelLavenderAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ContactFooter(settings = state.settings)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun RoleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) bg else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
