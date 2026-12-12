package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityPostEntity
import com.example.data.AppSettingsEntity
import com.example.data.AttendanceEntity
import com.example.data.BranchEntity
import com.example.data.CallbackRequestEntity
import com.example.data.DateUtils
import com.example.data.FeePaymentEntity
import com.example.data.InquiryEntity
import com.example.data.MembershipPlanOption
import com.example.data.NoticeEntity
import com.example.data.PlaySchoolDatabase
import com.example.data.PlaySchoolRepository
import com.example.data.ReminderLogEntity
import com.example.data.StudentEntity
import com.example.data.TeacherEntity
import com.example.data.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdminTab(val label: String) {
    HOME("Home"),
    STUDENTS("Students"),
    FEES("Fees"),
    ATTENDANCE("Attendance"),
    SETTINGS("Settings")
}

enum class AdminModule(val title: String) {
    ACTIVITIES("Activities & Learning"),
    TEACHERS("Teacher Management"),
    INQUIRIES("Admission Inquiries"),
    REPORTS("Reports & Insights"),
    WHATSAPP("WhatsApp Reminders"),
    NOTICES("Notices & Events")
}

enum class TeacherTab(val label: String) {
    HOME("Home"),
    ATTENDANCE("Attendance"),
    ACTIVITIES("Activities"),
    STUDENTS("My Batch")
}

enum class ParentTab(val label: String) {
    OVERVIEW("Overview"),
    ATTENDANCE("Attendance"),
    FEES("Fees"),
    ACTIVITIES("Activities")
}

data class PlaySchoolUiState(
    val isReady: Boolean = false,
    val session: UserSession = UserSession.LoggedOut,
    val selectedBranchId: Int? = null, // null = Master Franchise Overview (FranchiseOwner only)
    val activeAdminTab: AdminTab = AdminTab.HOME,
    val activeModule: AdminModule? = null,
    val activeTeacherTab: TeacherTab = TeacherTab.HOME,
    val activeParentTab: ParentTab = ParentTab.OVERVIEW,
    val preselectedReminderStudentId: Int? = null,
    val receiptModalPayment: FeePaymentEntity? = null,
    val snackbarMessage: String? = null,
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val branches: List<BranchEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val payments: List<FeePaymentEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val activities: List<ActivityPostEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val inquiries: List<InquiryEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val reminderLogs: List<ReminderLogEntity> = emptyList(),
    val callbackRequests: List<CallbackRequestEntity> = emptyList()
) {
    val effectiveBranchId: Int?
        get() = when (val s = session) {
            is UserSession.Principal -> s.branchId
            is UserSession.Teacher -> s.branchId
            is UserSession.FranchiseOwner -> selectedBranchId
            is UserSession.Parent -> students.find { it.id == s.studentId }?.branchId
            UserSession.LoggedOut -> null
        }

    val activeBranch: BranchEntity?
        get() = effectiveBranchId?.let { id -> branches.find { it.id == id } }

    fun activeBatches(): List<String> =
        activeBranch?.batchList() ?: settings.batchList()

    fun activePlans(): List<MembershipPlanOption> =
        activeBranch?.planList() ?: settings.planList()

    val filteredStudents: List<StudentEntity>
        get() {
            val byBranch = effectiveBranchId?.let { bid -> students.filter { it.branchId == bid } } ?: students
            return when (val s = session) {
                is UserSession.Teacher -> byBranch.filter { it.batch.equals(s.assignedBatch, ignoreCase = true) }
                else -> byBranch
            }
        }

    val filteredPayments: List<FeePaymentEntity>
        get() = effectiveBranchId?.let { bid -> payments.filter { it.branchId == bid } } ?: payments

    val filteredAttendance: List<AttendanceEntity>
        get() {
            val byBranch = effectiveBranchId?.let { bid -> attendance.filter { it.branchId == bid } } ?: attendance
            return when (val s = session) {
                is UserSession.Teacher -> byBranch.filter { it.batch.equals(s.assignedBatch, ignoreCase = true) }
                else -> byBranch
            }
        }

    val filteredActivities: List<ActivityPostEntity>
        get() {
            val byBranch = effectiveBranchId?.let { bid -> activities.filter { it.branchId == bid } } ?: activities
            return when (val s = session) {
                is UserSession.Teacher -> byBranch.filter { it.batch.equals(s.assignedBatch, ignoreCase = true) }
                else -> byBranch
            }
        }

    val filteredTeachers: List<TeacherEntity>
        get() = effectiveBranchId?.let { bid -> teachers.filter { it.branchId == bid } } ?: teachers

    val filteredInquiries: List<InquiryEntity>
        get() = effectiveBranchId?.let { bid -> inquiries.filter { it.preferredBranchId == bid } } ?: inquiries

    val filteredNotices: List<NoticeEntity>
        get() = effectiveBranchId?.let { bid -> notices.filter { it.branchId == null || it.branchId == bid } } ?: notices

    val filteredCallbacks: List<CallbackRequestEntity>
        get() = effectiveBranchId?.let { bid -> callbackRequests.filter { it.branchId == bid } } ?: callbackRequests

    fun branchName(branchId: Int?): String =
        if (branchId == null) "All Franchise Schools"
        else branches.find { it.id == branchId }?.name ?: "School #$branchId"

    fun branchById(branchId: Int): BranchEntity? = branches.find { it.id == branchId }

    fun todayAttendancePercent(): Int {
        val today = DateUtils.todayIso()
        val scopedStudents = filteredStudents
        if (scopedStudents.isEmpty()) return 0
        val studentIds = scopedStudents.map { it.id }.toSet()
        val todayRecords = filteredAttendance.filter { it.date == today && it.studentId in studentIds }
        if (todayRecords.isEmpty()) return 0
        val presentCount = todayRecords.count { it.status == "PRESENT" }
        return ((presentCount * 100.0) / todayRecords.size).toInt()
    }

    fun monthlyAttendancePercentForStudent(studentId: Int): Int {
        val monthPrefix = DateUtils.currentMonthPrefix()
        val records = attendance.filter { it.studentId == studentId && it.date.startsWith(monthPrefix) }
        if (records.isEmpty()) return 100
        val present = records.count { it.status == "PRESENT" }
        return ((present * 100.0) / records.size).toInt()
    }

    fun totalPendingFees(): Int = filteredStudents.sumOf { it.dueAmount }
    fun totalCollectedFees(): Int = filteredPayments.sumOf { it.amount }
    fun expiringCount(): Int = filteredStudents.count { it.status == "EXPIRING_SOON" }

    val activeParentStudent: StudentEntity?
        get() = (session as? UserSession.Parent)?.let { p ->
            students.find { it.id == p.studentId }
        }

    val activeTeacher: TeacherEntity?
        get() = (session as? UserSession.Teacher)?.let { t ->
            teachers.find { it.id == t.teacherId }
        }
}

private data class NavState(
    val isReady: Boolean = false,
    val session: UserSession = UserSession.LoggedOut,
    val selectedBranchId: Int? = null,
    val activeAdminTab: AdminTab = AdminTab.HOME,
    val activeModule: AdminModule? = null,
    val activeTeacherTab: TeacherTab = TeacherTab.HOME,
    val activeParentTab: ParentTab = ParentTab.OVERVIEW,
    val preselectedReminderStudentId: Int? = null,
    val receiptModalPayment: FeePaymentEntity? = null,
    val snackbarMessage: String? = null
)

class PlaySchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlaySchoolRepository(PlaySchoolDatabase.getInstance(application).dao())
    private val navState = MutableStateFlow(NavState())

    private val coreDataFlow = combine(
        repository.settings,
        repository.branches,
        repository.students,
        repository.payments,
        repository.attendance
    ) { settings, branches, students, payments, attendance ->
        CoreDataBundle(settings, branches, students, payments, attendance)
    }

    private val extraDataFlow = combine(
        repository.activities,
        repository.teachers,
        repository.inquiries,
        repository.notices,
        repository.reminderLogs
    ) { activities, teachers, inquiries, notices, reminderLogs ->
        ExtraDataBundle(activities, teachers, inquiries, notices, reminderLogs)
    }

    val uiState: StateFlow<PlaySchoolUiState> = combine(
        navState,
        coreDataFlow,
        extraDataFlow,
        repository.callbackRequests
    ) { nav, core, extra, callbacks ->
        PlaySchoolUiState(
            isReady = nav.isReady,
            session = nav.session,
            selectedBranchId = nav.selectedBranchId,
            activeAdminTab = nav.activeAdminTab,
            activeModule = nav.activeModule,
            activeTeacherTab = nav.activeTeacherTab,
            activeParentTab = nav.activeParentTab,
            preselectedReminderStudentId = nav.preselectedReminderStudentId,
            receiptModalPayment = nav.receiptModalPayment,
            snackbarMessage = nav.snackbarMessage,
            settings = core.settings,
            branches = core.branches,
            students = core.students,
            payments = core.payments,
            attendance = core.attendance,
            activities = extra.activities,
            teachers = extra.teachers,
            inquiries = extra.inquiries,
            notices = extra.notices,
            reminderLogs = extra.reminderLogs,
            callbackRequests = callbacks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlaySchoolUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            navState.value = navState.value.copy(isReady = true)
        }
    }

    // 4-Role Session Login
    fun loginAsFranchiseOwner() {
        navState.value = navState.value.copy(
            session = UserSession.FranchiseOwner,
            selectedBranchId = null,
            activeAdminTab = AdminTab.HOME,
            activeModule = null
        )
    }

    fun loginAsPrincipalByCredentials(loginId: String, password: String): String? {
        val idClean = loginId.trim().lowercase()
        val passClean = password.trim()
        val match = uiState.value.branches.find {
            it.principalEmail.trim().lowercase() == idClean && it.principalPassword == passClean
        } ?: return "Invalid Principal Login ID or Password. Check credentials shared by Franchise Owner."
        if (!match.isActive) {
            return "${match.name} is currently Suspended. Please contact the Franchise Owner."
        }
        navState.value = navState.value.copy(
            session = UserSession.Principal(match.id),
            selectedBranchId = match.id,
            activeAdminTab = AdminTab.HOME,
            activeModule = null
        )
        return null
    }

    fun loginAsPrincipalDirect(branch: BranchEntity): String? {
        if (!branch.isActive) {
            return "${branch.name} is currently Suspended by the Franchise Owner."
        }
        navState.value = navState.value.copy(
            session = UserSession.Principal(branch.id),
            selectedBranchId = branch.id,
            activeAdminTab = AdminTab.HOME,
            activeModule = null
        )
        return null
    }

    fun loginAsTeacherByCredentials(loginId: String, password: String): String? {
        val idClean = loginId.trim().lowercase()
        val passClean = password.trim()
        val match = uiState.value.teachers.find {
            it.email.trim().lowercase() == idClean && it.password == passClean
        } ?: return "Invalid Teacher Login ID or Password. Ask your School Principal for credentials."
        val school = uiState.value.branches.find { it.id == match.branchId }
        if (school != null && !school.isActive) {
            return "${school.name} is currently Suspended. Login disabled."
        }
        navState.value = navState.value.copy(
            session = UserSession.Teacher(match.id, match.branchId, match.assignedBatch),
            selectedBranchId = match.branchId,
            activeTeacherTab = TeacherTab.HOME
        )
        return null
    }

    fun loginAsTeacherDirect(teacher: TeacherEntity): String? {
        val school = uiState.value.branches.find { it.id == teacher.branchId }
        if (school != null && !school.isActive) {
            return "${school.name} is currently Suspended."
        }
        navState.value = navState.value.copy(
            session = UserSession.Teacher(teacher.id, teacher.branchId, teacher.assignedBatch),
            selectedBranchId = teacher.branchId,
            activeTeacherTab = TeacherTab.HOME
        )
        return null
    }

    fun loginAsParentByCredentials(phone: String, pin: String): String? {
        val cleanedPhone = phone.filter { it.isDigit() }.takeLast(10)
        val cleanedPin = pin.trim()
        val match = uiState.value.students.find {
            it.parentPhone.filter { ch -> ch.isDigit() }.takeLast(10) == cleanedPhone &&
                it.parentPin == cleanedPin
        }
        return if (match != null) {
            navState.value = navState.value.copy(
                session = UserSession.Parent(match.id, match.parentPhone),
                activeParentTab = ParentTab.OVERVIEW
            )
            null
        } else {
            "Invalid phone number or 4-digit PIN. Try a demo child below!"
        }
    }

    fun loginAsParentStudent(student: StudentEntity) {
        navState.value = navState.value.copy(
            session = UserSession.Parent(student.id, student.parentPhone),
            activeParentTab = ParentTab.OVERVIEW
        )
    }

    fun logout() {
        navState.value = navState.value.copy(
            session = UserSession.LoggedOut,
            activeModule = null,
            selectedBranchId = null,
            preselectedReminderStudentId = null,
            receiptModalPayment = null
        )
    }

    fun selectBranch(branchId: Int?) {
        if (navState.value.session is UserSession.FranchiseOwner) {
            navState.value = navState.value.copy(
                selectedBranchId = branchId,
                activeAdminTab = AdminTab.HOME,
                activeModule = null
            )
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        navState.value = navState.value.copy(
            activeAdminTab = tab,
            activeModule = null,
            preselectedReminderStudentId = null
        )
    }

    fun openModule(module: AdminModule, reminderStudentId: Int? = null) {
        navState.value = navState.value.copy(
            activeModule = module,
            preselectedReminderStudentId = reminderStudentId
        )
    }

    fun closeModule() {
        navState.value = navState.value.copy(
            activeModule = null,
            preselectedReminderStudentId = null
        )
    }

    fun selectTeacherTab(tab: TeacherTab) {
        navState.value = navState.value.copy(activeTeacherTab = tab)
    }

    fun selectParentTab(tab: ParentTab) {
        navState.value = navState.value.copy(activeParentTab = tab)
    }

    fun showReceipt(payment: FeePaymentEntity?) {
        navState.value = navState.value.copy(receiptModalPayment = payment)
    }

    fun showMessage(msg: String) {
        navState.value = navState.value.copy(snackbarMessage = msg)
    }

    fun clearMessage() {
        navState.value = navState.value.copy(snackbarMessage = null)
    }

    // Domain Actions
    fun saveSettings(settings: AppSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            showMessage("Settings saved")
        }
    }

    fun saveBranch(branch: BranchEntity) {
        viewModelScope.launch {
            repository.saveBranch(branch)
            showMessage(if (branch.id == 0) "Franchise school created!" else "School updated")
        }
    }

    fun toggleBranchStatus(branch: BranchEntity) {
        viewModelScope.launch {
            val next = !branch.isActive
            repository.saveBranch(branch.copy(isActive = next))
            showMessage("${branch.name} is now ${if (next) "Active" else "Suspended"}")
        }
    }

    fun deleteBranch(id: Int) {
        viewModelScope.launch {
            if (uiState.value.branches.size <= 1) {
                showMessage("At least one franchise school is required")
                return@launch
            }
            repository.deleteBranch(id)
            if (navState.value.selectedBranchId == id) {
                navState.value = navState.value.copy(selectedBranchId = null)
            }
            showMessage("School removed")
        }
    }

    fun saveStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.saveStudent(student)
            showMessage(if (student.id == 0) "Student enrolled" else "Student updated")
        }
    }

    fun deleteStudent(id: Int) {
        viewModelScope.launch {
            repository.deleteStudent(id)
            showMessage("Student removed")
        }
    }

    fun recordPayment(student: StudentEntity, amount: Int, mode: String, remarks: String) {
        viewModelScope.launch {
            val receipt = repository.recordPayment(student, amount, mode, remarks)
            navState.value = navState.value.copy(
                receiptModalPayment = receipt,
                snackbarMessage = "Payment recorded • Receipt ${receipt.receiptNo}"
            )
        }
    }

    fun markAttendance(student: StudentEntity, date: String, status: String) {
        viewModelScope.launch {
            repository.markAttendance(student, date, status)
        }
    }

    fun markAllPresent(students: List<StudentEntity>, date: String) {
        viewModelScope.launch {
            repository.markAllPresent(students, date)
            showMessage("Marked ${students.size} students present")
        }
    }

    fun saveActivity(activity: ActivityPostEntity) {
        viewModelScope.launch {
            repository.saveActivity(activity)
            showMessage("Daily activity posted")
        }
    }

    fun deleteActivity(id: Int) {
        viewModelScope.launch {
            repository.deleteActivity(id)
            showMessage("Activity deleted")
        }
    }

    fun saveTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.saveTeacher(teacher)
            showMessage(if (teacher.id == 0) "Teacher login created" else "Teacher updated")
        }
    }

    fun deleteTeacher(id: Int) {
        viewModelScope.launch {
            repository.deleteTeacher(id)
            showMessage("Teacher removed")
        }
    }

    fun saveInquiry(inquiry: InquiryEntity) {
        viewModelScope.launch {
            repository.saveInquiry(inquiry)
            showMessage(if (inquiry.id == 0) "Inquiry logged" else "Inquiry updated")
        }
    }

    fun deleteInquiry(id: Int) {
        viewModelScope.launch {
            repository.deleteInquiry(id)
            showMessage("Inquiry deleted")
        }
    }

    fun convertInquiry(inquiry: InquiryEntity, plan: MembershipPlanOption) {
        viewModelScope.launch {
            repository.convertInquiryToStudent(inquiry, plan)
            showMessage("${inquiry.childName} enrolled into ${inquiry.preferredBatch}!")
        }
    }

    fun saveNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.saveNotice(notice)
            showMessage("Notice published")
        }
    }

    fun deleteNotice(id: Int) {
        viewModelScope.launch {
            repository.deleteNotice(id)
            showMessage("Notice removed")
        }
    }

    fun buildReminderMessage(student: StudentEntity, language: String): String {
        val state = uiState.value
        return repository.buildReminderMessage(
            settings = state.settings,
            student = student,
            branchName = state.branchName(student.branchId),
            language = language
        )
    }

    fun logReminderSent(student: StudentEntity, language: String, message: String) {
        viewModelScope.launch {
            repository.logReminderSent(student, language, message)
            showMessage("Reminder logged for ${student.parentName}")
        }
    }

    fun submitParentCallback(student: StudentEntity, type: String, note: String) {
        viewModelScope.launch {
            repository.submitCallbackRequest(
                CallbackRequestEntity(
                    studentId = student.id,
                    studentName = student.name,
                    branchId = student.branchId,
                    parentName = student.parentName,
                    parentPhone = student.parentPhone,
                    requestType = type,
                    note = note.ifBlank { "Parent requested $type via Parent Portal" },
                    createdAt = DateUtils.nowTimestampLabel(),
                    isResolved = false
                )
            )
            showMessage("$type submitted! School Principal will contact you shortly.")
        }
    }

    fun resolveCallback(request: CallbackRequestEntity) {
        viewModelScope.launch {
            repository.resolveCallbackRequest(request)
            showMessage("Marked callback request resolved")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            navState.value = navState.value.copy(
                selectedBranchId = null,
                activeModule = null,
                snackbarMessage = "Franchise demo data reset to defaults"
            )
        }
    }
}

private data class CoreDataBundle(
    val settings: AppSettingsEntity,
    val branches: List<BranchEntity>,
    val students: List<StudentEntity>,
    val payments: List<FeePaymentEntity>,
    val attendance: List<AttendanceEntity>
)

private data class ExtraDataBundle(
    val activities: List<ActivityPostEntity>,
    val teachers: List<TeacherEntity>,
    val inquiries: List<InquiryEntity>,
    val notices: List<NoticeEntity>,
    val reminderLogs: List<ReminderLogEntity>
)
