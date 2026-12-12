package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.StudentEntity
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    state: PlaySchoolUiState,
    onLoginSuperAdmin: () -> Unit,
    onLoginBranchAdmin: (Int) -> Unit,
    onLoginParentCredentials: (String, String) -> String?,
    onLoginParentStudent: (StudentEntity) -> Unit
) {
    var selectedRoleTab by remember { mutableIntStateOf(0) } // 0=SuperAdmin, 1=BranchAdmin, 2=Parent
    var selectedBranchId by remember(state.branches) {
        mutableIntStateOf(state.branches.getOrNull(1)?.id ?: state.branches.firstOrNull()?.id ?: 1)
    }
    var parentPhone by remember { mutableStateOf("") }
    var parentPin by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }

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
                .height(250.dp)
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
                                RoyalBlueDark.copy(alpha = 0.55f),
                                RoyalBlueDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Surface(
                    color = WarmYellow,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = RoyalBlueDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${state.branches.size} Branches • Multi-Branch Play School Suite",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueDark
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.settings.brandName,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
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
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Select Role to Continue",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // 3 Role Picker Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleTile(
                    title = "Super Admin",
                    subtitle = "All Branches",
                    icon = Icons.Default.AdminPanelSettings,
                    selected = selectedRoleTab == 0,
                    bg = PastelSkyBg,
                    accent = PastelSkyAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("role_tab_super_admin"),
                    onClick = { selectedRoleTab = 0; loginError = null }
                )
                RoleTile(
                    title = "Branch Admin",
                    subtitle = "Teacher / Staff",
                    icon = Icons.Default.Apartment,
                    selected = selectedRoleTab == 1,
                    bg = PastelPeachBg,
                    accent = PastelPeachAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("role_tab_branch_admin"),
                    onClick = { selectedRoleTab = 1; loginError = null }
                )
                RoleTile(
                    title = "Parent Portal",
                    subtitle = "Phone + PIN",
                    icon = Icons.Default.FamilyRestroom,
                    selected = selectedRoleTab == 2,
                    bg = PastelLavenderBg,
                    accent = PastelLavenderAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("role_tab_parent"),
                    onClick = { selectedRoleTab = 2; loginError = null }
                )
            }

            // Role Login Panel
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (selectedRoleTab) {
                        0 -> {
                            Text(
                                text = "Super Admin / Owner Access",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Switch across all ${state.branches.size} branches, view consolidated fee & attendance insights, manage staff, customize branding, and send WhatsApp fee reminders.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onLoginSuperAdmin,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("demo_login_super_admin_button")
                            ) {
                                Text(
                                    text = "Demo Login as Super Admin",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = "Branch Admin / Teacher Access",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Locked to the selected branch to mark daily attendance, post learning activities, collect fees, and manage admission inquiries.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.branches.forEach { branch ->
                                    FilterChip(
                                        selected = selectedBranchId == branch.id,
                                        onClick = { selectedBranchId = branch.id },
                                        label = { Text(branch.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PastelPeachBg,
                                            selectedLabelColor = PastelPeachAccent
                                        )
                                    )
                                }
                            }
                            Button(
                                onClick = { onLoginBranchAdmin(selectedBranchId) },
                                colors = ButtonDefaults.buttonColors(containerColor = PastelPeachAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("demo_login_branch_admin_button")
                            ) {
                                Text(
                                    text = "Login to ${state.branchName(selectedBranchId)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        2 -> {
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
                                    .height(52.dp)
                                    .testTag("parent_login_submit_button")
                            ) {
                                Text(
                                    text = "Sign In to Parent Portal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Quick Demo Child Selector (1-Tap Test)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.students.take(4).forEach { student ->
                                    Surface(
                                        color = PastelMintBg.copy(alpha = 0.65f),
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
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(PastelMintAccent.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ChildCare,
                                                        contentDescription = null,
                                                        tint = PastelMintAccent,
                                                        modifier = Modifier.size(20.dp)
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
                                                color = PastelMintAccent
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
            Spacer(modifier = Modifier.height(12.dp))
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
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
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
