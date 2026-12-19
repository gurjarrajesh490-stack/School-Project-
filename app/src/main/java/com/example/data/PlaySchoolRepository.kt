package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaySchoolRepository(
    private val dao: PlaySchoolDao,
    val cloudSync: FirestoreCloudSync? = null
) {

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
    val dailyCareLogs: Flow<List<DailyCareLogEntity>> = dao.observeDailyCareLogs()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val upiRequests: Flow<List<UpiPaymentRequestEntity>> = dao.observeUpiRequests()

    suspend fun ensureSeeded() {
        if (dao.getBranchCount() == 0) {
            SampleDataSeeder.seed(dao)
        } else {
            val existing = dao.getSettingsOnce()
            if (existing != null && (existing.phone == "+91 98765 43210" || existing.website == "littlebloom.in")) {
                val updated = existing.copy(
                    phone = if (existing.phone == "+91 98765 43210") "7230039578" else existing.phone,
                    website = ""
                )
                dao.upsertSettings(updated)
                cloudSync?.upsertSettings(updated)
            }
        }
    }

    suspend fun resetDemoData(): Result<Unit> {
        dao.clearDailyCareLogs()
        dao.clearExpenses()
        dao.clearUpiRequests()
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
        return cloudSync?.replaceCloudWithCurrentLocal() ?: Result.success(Unit)
    }

    suspend fun saveSettings(settings: AppSettingsEntity): Result<Unit> {
        val clean = settings.copy(website = "")
        dao.upsertSettings(clean)
        return cloudSync?.upsertSettings(clean) ?: Result.success(Unit)
    }

    suspend fun saveBranch(branch: BranchEntity): Result<Unit> {
        val saved = if (branch.id == 0) {
            val newId = dao.insertBranch(branch).toInt()
            branch.copy(id = newId)
        } else {
            dao.updateBranch(branch)
            branch
        }
        return cloudSync?.upsertBranch(saved) ?: Result.success(Unit)
    }

    suspend fun deleteBranch(id: Int): Result<Unit> {
        dao.deleteBranch(id)
        return cloudSync?.deleteDoc("branches", id.toString()) ?: Result.success(Unit)
    }

    suspend fun saveStudent(student: StudentEntity): Result<Unit> {
        val saved = if (student.id == 0) {
            val newId = dao.insertStudent(student).toInt()
            student.copy(id = newId)
        } else {
            dao.updateStudent(student)
            student
        }
        return cloudSync?.upsertStudent(saved) ?: Result.success(Unit)
    }

    suspend fun deleteStudent(id: Int): Result<Unit> {
        dao.deleteStudent(id)
        return cloudSync?.deleteDoc("students", id.toString()) ?: Result.success(Unit)
    }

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
        val updatedStudent = student.copy(paidAmount = newPaid, status = newStatus)
        dao.updateStudent(updatedStudent)
        cloudSync?.upsertStudent(updatedStudent)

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
        val saved = payment.copy(id = insertedId)
        cloudSync?.upsertPayment(saved)
        return saved
    }

    suspend fun markAttendance(student: StudentEntity, date: String, status: String): Result<Unit> {
        val record = AttendanceEntity(
            id = "${student.id}_$date",
            studentId = student.id,
            branchId = student.branchId,
            batch = student.batch,
            date = date,
            status = status
        )
        dao.upsertAttendance(record)
        return cloudSync?.upsertAttendance(record) ?: Result.success(Unit)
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
        cloudSync?.let { sync -> records.forEach { sync.upsertAttendance(it) } }
    }

    suspend fun saveActivity(activity: ActivityPostEntity): Result<Unit> {
        val newId = dao.insertActivity(activity).toInt()
        return cloudSync?.upsertActivity(activity.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun deleteActivity(id: Int): Result<Unit> {
        dao.deleteActivity(id)
        return cloudSync?.deleteDoc("activities", id.toString()) ?: Result.success(Unit)
    }

    suspend fun saveTeacher(teacher: TeacherEntity): Result<Unit> {
        val saved = if (teacher.id == 0) {
            val newId = dao.insertTeacher(teacher).toInt()
            teacher.copy(id = newId)
        } else {
            dao.updateTeacher(teacher)
            teacher
        }
        return cloudSync?.upsertTeacher(saved) ?: Result.success(Unit)
    }

    suspend fun deleteTeacher(id: Int): Result<Unit> {
        dao.deleteTeacher(id)
        return cloudSync?.deleteDoc("teachers", id.toString()) ?: Result.success(Unit)
    }

    suspend fun saveInquiry(inquiry: InquiryEntity): Result<Unit> {
        val saved = if (inquiry.id == 0) {
            val newId = dao.insertInquiry(inquiry).toInt()
            inquiry.copy(id = newId)
        } else {
            dao.updateInquiry(inquiry)
            inquiry
        }
        return cloudSync?.upsertInquiry(saved) ?: Result.success(Unit)
    }

    suspend fun deleteInquiry(id: Int): Result<Unit> {
        dao.deleteInquiry(id)
        return cloudSync?.deleteDoc("inquiries", id.toString()) ?: Result.success(Unit)
    }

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
        val newStudentId = dao.insertStudent(student).toInt()
        cloudSync?.upsertStudent(student.copy(id = newStudentId))

        val converted = inquiry.copy(status = "CONVERTED")
        dao.updateInquiry(converted)
        cloudSync?.upsertInquiry(converted)
    }

    suspend fun saveNotice(notice: NoticeEntity): Result<Unit> {
        val newId = dao.insertNotice(notice).toInt()
        return cloudSync?.upsertNotice(notice.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun deleteNotice(id: Int): Result<Unit> {
        dao.deleteNotice(id)
        return cloudSync?.deleteDoc("notices", id.toString()) ?: Result.success(Unit)
    }

    suspend fun logReminderSent(
        student: StudentEntity,
        language: String,
        message: String
    ): Result<Unit> {
        val log = ReminderLogEntity(
            studentId = student.id,
            studentName = student.name,
            parentPhone = student.parentPhone,
            language = language,
            message = message,
            sentAt = DateUtils.nowTimestampLabel()
        )
        val newId = dao.insertReminderLog(log).toInt()
        return cloudSync?.upsertReminderLog(log.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun submitCallbackRequest(request: CallbackRequestEntity): Result<Unit> {
        val newId = dao.insertCallbackRequest(request).toInt()
        return cloudSync?.upsertCallbackRequest(request.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun resolveCallbackRequest(request: CallbackRequestEntity): Result<Unit> {
        val resolved = request.copy(isResolved = true)
        dao.updateCallbackRequest(resolved)
        return cloudSync?.upsertCallbackRequest(resolved) ?: Result.success(Unit)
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

    // Daily Care & Safety Pickup
    suspend fun saveDailyCareLog(log: DailyCareLogEntity): Result<Unit> {
        dao.upsertDailyCareLog(log)
        return cloudSync?.upsertDailyCareLog(log) ?: Result.success(Unit)
    }

    // Expenses & Staff Salaries
    suspend fun saveExpense(expense: ExpenseEntity): Result<Unit> {
        val newId = dao.insertExpense(expense).toInt()
        return cloudSync?.upsertExpense(expense.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun deleteExpense(id: Int): Result<Unit> {
        dao.deleteExpense(id)
        return cloudSync?.deleteDoc("expenses", id.toString()) ?: Result.success(Unit)
    }

    // UPI Payment Verification
    suspend fun submitUpiRequest(request: UpiPaymentRequestEntity): Result<Unit> {
        val newId = dao.insertUpiRequest(request).toInt()
        return cloudSync?.upsertUpiRequest(request.copy(id = newId)) ?: Result.success(Unit)
    }

    suspend fun approveUpiRequest(request: UpiPaymentRequestEntity, student: StudentEntity): FeePaymentEntity {
        val receipt = recordPayment(
            student = student,
            amount = request.amount,
            paymentMode = "UPI",
            remarks = "UPI Verified • UTR: ${request.utrNumber}"
        )
        val approved = request.copy(status = "APPROVED")
        dao.updateUpiRequest(approved)
        cloudSync?.upsertUpiRequest(approved)
        return receipt
    }

    suspend fun rejectUpiRequest(request: UpiPaymentRequestEntity): Result<Unit> {
        val rejected = request.copy(status = "REJECTED")
        dao.updateUpiRequest(rejected)
        return cloudSync?.upsertUpiRequest(rejected) ?: Result.success(Unit)
    }

    // Franchise Royalty Renewal
    suspend fun renewFranchiseSchool(branch: BranchEntity, daysToAdd: Int): Result<Unit> {
        val baseDate = if (DateUtils.offsetDaysIso(0) > branch.franchiseExpiryDate) {
            DateUtils.todayIso()
        } else {
            branch.franchiseExpiryDate
        }
        val newExpiry = DateUtils.addDaysToIso(baseDate, daysToAdd)
        val updated = branch.copy(
            franchiseExpiryDate = newExpiry,
            royaltyStatus = "PAID",
            isActive = true
        )
        dao.updateBranch(updated)
        return cloudSync?.upsertBranch(updated) ?: Result.success(Unit)
    }
}
