package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaySchoolRepository(private val dao: PlaySchoolDao) {

    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }
    val branches: Flow<List<BranchEntity>> = dao.observeBranches()
    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val payments: Flow<List<FeePaymentEntity>> = dao.observePayments()
    val attendance: Flow<List<AttendanceEntity>> = dao.observeAttendance()
    val activities: Flow<List<ActivityPostEntity>> = dao.observeActivities()
    val teachers: Flow<List<TeacherEntity>> = dao.observeTeachers()
    val inquiries: Flow<List<InquiryEntity>> = dao.observeInquiries()
    val notices: Flow<List<NoticeEntity>> = dao.observeNotices()
    val reminderLogs: Flow<List<ReminderLogEntity>> = dao.observeReminderLogs()
    val callbackRequests: Flow<List<CallbackRequestEntity>> = dao.observeCallbackRequests()

    suspend fun ensureSeeded() {
        if (dao.getBranchCount() == 0) {
            SampleDataSeeder.seed(dao)
        } else {
            val existing = dao.getSettingsOnce()
            if (existing != null && (existing.phone == "+91 98765 43210" || existing.website == "littlebloom.in")) {
                dao.upsertSettings(
                    existing.copy(
                        phone = if (existing.phone == "+91 98765 43210") "7230039578" else existing.phone,
                        website = ""
                    )
                )
            }
        }
    }

    suspend fun resetDemoData() {
        dao.clearCallbackRequests()
        dao.clearReminderLogs()
        dao.clearNotices()
        dao.clearInquiries()
        dao.clearTeachers()
        dao.clearActivities()
        dao.clearAttendance()
        dao.clearPayments()
        dao.clearStudents()
        dao.clearBranches()
        dao.clearSettings()
        SampleDataSeeder.seed(dao)
    }

    suspend fun saveSettings(settings: AppSettingsEntity) = dao.upsertSettings(settings)

    suspend fun saveBranch(branch: BranchEntity) {
        if (branch.id == 0) dao.insertBranch(branch) else dao.updateBranch(branch)
    }

    suspend fun deleteBranch(id: Int) = dao.deleteBranch(id)

    suspend fun saveStudent(student: StudentEntity) {
        if (student.id == 0) dao.insertStudent(student) else dao.updateStudent(student)
    }

    suspend fun deleteStudent(id: Int) = dao.deleteStudent(id)

    suspend fun recordPayment(
        student: StudentEntity,
        amount: Int,
        paymentMode: String,
        remarks: String
    ): FeePaymentEntity {
        val newPaid = student.paidAmount + amount
        val newStatus = when {
            newPaid < student.planFee -> "DUE"
            student.status == "EXPIRING_SOON" -> "EXPIRING_SOON"
            else -> "ACTIVE"
        }
        dao.updateStudent(student.copy(paidAmount = newPaid, status = newStatus))
        val receiptNo = "LB-${DateUtils.todayIso().take(4)}-${(1000..9999).random()}"
        val payment = FeePaymentEntity(
            receiptNo = receiptNo,
            studentId = student.id,
            studentName = student.name,
            branchId = student.branchId,
            amount = amount,
            paymentMode = paymentMode,
            paymentDate = DateUtils.todayIso(),
            planName = student.membershipPlan,
            remarks = remarks.ifBlank { "${student.membershipPlan} Fee Payment" }
        )
        val insertedId = dao.insertPayment(payment).toInt()
        return payment.copy(id = insertedId)
    }

    suspend fun markAttendance(student: StudentEntity, date: String, status: String) {
        dao.upsertAttendance(
            AttendanceEntity(
                id = "${student.id}_$date",
                studentId = student.id,
                branchId = student.branchId,
                batch = student.batch,
                date = date,
                status = status
            )
        )
    }

    suspend fun markAllPresent(students: List<StudentEntity>, date: String) {
        val records = students.map { s ->
            AttendanceEntity(
                id = "${s.id}_$date",
                studentId = s.id,
                branchId = s.branchId,
                batch = s.batch,
                date = date,
                status = "PRESENT"
            )
        }
        dao.upsertAttendanceList(records)
    }

    suspend fun saveActivity(activity: ActivityPostEntity) = dao.insertActivity(activity)
    suspend fun deleteActivity(id: Int) = dao.deleteActivity(id)

    suspend fun saveTeacher(teacher: TeacherEntity) {
        if (teacher.id == 0) dao.insertTeacher(teacher) else dao.updateTeacher(teacher)
    }

    suspend fun deleteTeacher(id: Int) = dao.deleteTeacher(id)

    suspend fun saveInquiry(inquiry: InquiryEntity) {
        if (inquiry.id == 0) dao.insertInquiry(inquiry) else dao.updateInquiry(inquiry)
    }

    suspend fun deleteInquiry(id: Int) = dao.deleteInquiry(id)

    suspend fun convertInquiryToStudent(
        inquiry: InquiryEntity,
        plan: MembershipPlanOption
    ) {
        val start = DateUtils.todayIso()
        val expiry = DateUtils.addDaysToIso(start, plan.durationDays)
        val student = StudentEntity(
            name = inquiry.childName,
            ageYears = inquiry.ageYears,
            branchId = inquiry.preferredBranchId,
            batch = inquiry.preferredBatch,
            parentName = inquiry.parentName,
            parentPhone = inquiry.parentPhone,
            parentPin = "1234",
            membershipPlan = plan.name,
            planFee = plan.fee,
            paidAmount = 0,
            startDate = start,
            expiryDate = expiry,
            status = "DUE"
        )
        dao.insertStudent(student)
        dao.updateInquiry(inquiry.copy(status = "CONVERTED"))
    }

    suspend fun saveNotice(notice: NoticeEntity) = dao.insertNotice(notice)
    suspend fun deleteNotice(id: Int) = dao.deleteNotice(id)

    suspend fun logReminderSent(
        student: StudentEntity,
        language: String,
        message: String
    ) {
        dao.insertReminderLog(
            ReminderLogEntity(
                studentId = student.id,
                studentName = student.name,
                parentPhone = student.parentPhone,
                language = language,
                message = message,
                sentAt = DateUtils.nowTimestampLabel()
            )
        )
    }

    suspend fun submitCallbackRequest(request: CallbackRequestEntity) {
        dao.insertCallbackRequest(request)
    }

    suspend fun resolveCallbackRequest(request: CallbackRequestEntity) {
        dao.updateCallbackRequest(request.copy(isResolved = true))
    }

    fun buildReminderMessage(
        settings: AppSettingsEntity,
        student: StudentEntity,
        branchName: String,
        language: String
    ): String {
        val template = if (language == "HI") settings.whatsappTemplateHi else settings.whatsappTemplateEn
        val dueText = if (student.dueAmount > 0) {
            DateUtils.formatInr(student.dueAmount, settings.currencySymbol)
        } else {
            DateUtils.formatInr(student.planFee, settings.currencySymbol) + " (Renewal)"
        }
        return template
            .replace("{parent_name}", student.parentName)
            .replace("{child_name}", student.name)
            .replace("{school_name}", settings.brandName)
            .replace("{branch_name}", branchName)
            .replace("{due_amount}", dueText)
            .replace("{renewal_date}", DateUtils.formatDisplay(student.expiryDate))
    }
}
