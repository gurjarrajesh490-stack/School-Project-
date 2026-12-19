package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.StudentEntity
import com.example.data.UserSession
import com.example.data.signOutGoogle
import com.example.ui.AdminModule
import com.example.ui.AdminTab
import com.example.ui.PlaySchoolUiState
import com.example.ui.PlaySchoolViewModel
import com.example.ui.components.AdminTopHeader
import com.example.ui.components.FeeReceiptDialog
import com.example.ui.screens.ActivitiesScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.BirthdaysScreen
import com.example.ui.screens.CloudAuthScreen
import com.example.ui.screens.DailyCareAndSafetyScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.FranchiseOwnerOverviewScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InquiriesScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.ParentPortalScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.TeacherPortalScreen
import com.example.ui.screens.TeachersScreen
import com.example.ui.screens.WhatsAppRemindersScreen
import com.example.ui.theme.LittleBloomTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittleBloomTheme {
                LittleBloomApp()
            }
        }
    }
}

@Composable
private fun LittleBloomApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        CloudAuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        val context = LocalContext.current
        val app = context.applicationContext as android.app.Application
        val firestore = remember(app) {
            FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
        }
        key(uid) {
            val vm: PlaySchoolViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer { PlaySchoolViewModel(app, firestore, uid) }
                }
            )
            LittleBloomSignedInApp(viewModel = vm)
        }
    }
}

@Composable
private fun LittleBloomSignedInApp(
    viewModel: PlaySchoolViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    if (!state.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.session) {
            UserSession.LoggedOut -> {
                LoginScreen(
                    state = state,
                    onLoginFranchiseOwner = viewModel::loginAsFranchiseOwner,
                    onLoginPrincipalCredentials = viewModel::loginAsPrincipalByCredentials,
                    onLoginPrincipalDirect = viewModel::loginAsPrincipalDirect,
                    onLoginTeacherCredentials = viewModel::loginAsTeacherByCredentials,
                    onLoginTeacherDirect = viewModel::loginAsTeacherDirect,
                    onLoginParentCredentials = viewModel::loginAsParentByCredentials,
                    onLoginParentStudent = viewModel::loginAsParentStudent
                )
            }

            is UserSession.Teacher -> {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { _ ->
                    TeacherPortalScreen(
                        state = state,
                        onSelectTab = viewModel::selectTeacherTab,
                        onMarkAttendance = viewModel::markAttendance,
                        onMarkAllPresent = viewModel::markAllPresent,
                        onSaveCareLog = viewModel::saveDailyCareLog,
                        onSaveActivity = viewModel::saveActivity,
                        onDeleteActivity = viewModel::deleteActivity,
                        onFeedback = viewModel::showMessage,
                        onLogout = viewModel::logout
                    )
                }
            }

            is UserSession.Parent -> {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { _ ->
                    ParentPortalScreen(
                        state = state,
                        onSelectTab = viewModel::selectParentTab,
                        onViewReceipt = viewModel::showReceipt,
                        onSubmitCallback = viewModel::submitParentCallback,
                        onSubmitUpiRequest = viewModel::submitUpiRequest,
                        onFeedback = viewModel::showMessage,
                        onLogout = viewModel::logout
                    )
                }
            }

            is UserSession.FranchiseOwner, is UserSession.Principal -> {
                AdminShell(
                    state = state,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        }

        // Global Branded Printable Fee Receipt Modal
        val activeReceipt = state.receiptModalPayment
        if (activeReceipt != null) {
            FeeReceiptDialog(
                settings = state.settings,
                payment = activeReceipt,
                branch = state.branchById(activeReceipt.branchId),
                student = state.students.find { it.id == activeReceipt.studentId },
                onDismiss = { viewModel.showReceipt(null) },
                onFeedback = viewModel::showMessage
            )
        }
    }
}

@Composable
private fun AdminShell(
    state: PlaySchoolUiState,
    viewModel: PlaySchoolViewModel,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var preselectedFeeStudent by remember { mutableStateOf<StudentEntity?>(null) }
    val isMasterOverview = state.session is UserSession.FranchiseOwner && state.selectedBranchId == null

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AdminTopHeader(
                settings = state.settings,
                session = state.session,
                branches = state.branches,
                selectedBranchId = state.selectedBranchId,
                onSelectBranch = viewModel::selectBranch,
                onLogout = viewModel::logout,
                moduleTitle = state.activeModule?.title,
                onBack = if (state.activeModule != null) viewModel::closeModule else null
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple(AdminTab.HOME, stringResource(R.string.nav_home), Icons.Default.Home),
                    Triple(AdminTab.STUDENTS, stringResource(R.string.nav_students), Icons.Default.Groups),
                    Triple(AdminTab.FEES, stringResource(R.string.nav_fees), Icons.Default.AccountBalanceWallet),
                    Triple(AdminTab.ATTENDANCE, stringResource(R.string.nav_attendance), Icons.AutoMirrored.Filled.FactCheck),
                    Triple(AdminTab.SETTINGS, stringResource(R.string.nav_settings), Icons.Default.Settings)
                )
                tabs.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = state.activeModule == null && state.activeAdminTab == tab,
                        onClick = { viewModel.selectAdminTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("admin_nav_${tab.name.lowercase()}")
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
            val module = state.activeModule
            if (module != null) {
                when (module) {
                    AdminModule.DAILY_CARE -> DailyCareAndSafetyScreen(
                        state = state,
                        onSaveCareLog = viewModel::saveDailyCareLog,
                        onFeedback = viewModel::showMessage,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.ACTIVITIES -> ActivitiesScreen(
                        state = state,
                        onSaveActivity = viewModel::saveActivity,
                        onDeleteActivity = viewModel::deleteActivity,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.TEACHERS -> TeachersScreen(
                        state = state,
                        onSaveTeacher = viewModel::saveTeacher,
                        onDeleteTeacher = viewModel::deleteTeacher,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.INQUIRIES -> InquiriesScreen(
                        state = state,
                        onSaveInquiry = viewModel::saveInquiry,
                        onDeleteInquiry = viewModel::deleteInquiry,
                        onConvertInquiry = viewModel::convertInquiry,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.EXPENSES -> ExpensesScreen(
                        state = state,
                        onSaveExpense = viewModel::saveExpense,
                        onDeleteExpense = viewModel::deleteExpense,
                        onFeedback = viewModel::showMessage,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.BIRTHDAYS -> BirthdaysScreen(
                        state = state,
                        onFeedback = viewModel::showMessage,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.REPORTS -> ReportsScreen(
                        state = state,
                        onFeedback = viewModel::showMessage,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.WHATSAPP -> WhatsAppRemindersScreen(
                        state = state,
                        buildMessage = viewModel::buildReminderMessage,
                        onLogReminderSent = viewModel::logReminderSent,
                        onFeedback = viewModel::showMessage,
                        onBack = viewModel::closeModule
                    )

                    AdminModule.NOTICES -> NoticesScreen(
                        state = state,
                        onSaveNotice = viewModel::saveNotice,
                        onDeleteNotice = viewModel::deleteNotice,
                        onResolveCallback = viewModel::resolveCallback,
                        onBack = viewModel::closeModule
                    )
                }
            } else {
                when (state.activeAdminTab) {
                    AdminTab.HOME -> {
                        if (isMasterOverview) {
                            FranchiseOwnerOverviewScreen(
                                state = state,
                                onCreateOrUpdateSchool = viewModel::saveBranch,
                                onToggleSchoolStatus = viewModel::toggleBranchStatus,
                                onRenewSchool = viewModel::renewFranchiseSchool,
                                onOpenSchoolWorkspace = { schoolId -> viewModel.selectBranch(schoolId) },
                                onFeedback = viewModel::showMessage
                            )
                        } else {
                            HomeDashboardScreen(
                                state = state,
                                onSelectTab = viewModel::selectAdminTab,
                                onOpenModule = viewModel::openModule
                            )
                        }
                    }

                    AdminTab.STUDENTS -> StudentsScreen(
                        state = state,
                        onSaveStudent = viewModel::saveStudent,
                        onDeleteStudent = viewModel::deleteStudent,
                        onQuickCollectFee = { student ->
                            preselectedFeeStudent = student
                            viewModel.selectAdminTab(AdminTab.FEES)
                        },
                        onQuickWhatsApp = { student ->
                            viewModel.openModule(AdminModule.WHATSAPP, student.id)
                        }
                    )

                    AdminTab.FEES -> FeesScreen(
                        state = state,
                        preselectedStudentForPayment = preselectedFeeStudent,
                        onClearPreselectedPayment = { preselectedFeeStudent = null },
                        onRecordPayment = viewModel::recordPayment,
                        onApproveUpiRequest = viewModel::approveUpiRequest,
                        onRejectUpiRequest = viewModel::rejectUpiRequest,
                        onViewReceipt = viewModel::showReceipt,
                        onQuickWhatsApp = { student ->
                            viewModel.openModule(AdminModule.WHATSAPP, student.id)
                        }
                    )

                    AdminTab.ATTENDANCE -> AttendanceScreen(
                        state = state,
                        onMarkAttendance = viewModel::markAttendance,
                        onMarkAllPresent = viewModel::markAllPresent
                    )

                    AdminTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onSaveSettings = viewModel::saveSettings,
                        onSaveBranch = viewModel::saveBranch,
                        onToggleBranchStatus = viewModel::toggleBranchStatus,
                        onDeleteBranch = viewModel::deleteBranch,
                        onResetDemoData = viewModel::resetDemoData,
                        onSyncNow = viewModel::syncNow,
                        onSignOutGoogle = {
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onBeforeSignOut = { viewModel.stopCloudListeners() }
                            )
                        }
                    )
                }
            }
        }
    }
}
