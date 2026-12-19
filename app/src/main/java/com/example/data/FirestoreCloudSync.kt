package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap

sealed interface CloudSyncStatus {
    data object Idle : CloudSyncStatus
    data class Syncing(val message: String = "Syncing with cloud...") : CloudSyncStatus
    data class Synced(val email: String, val lastSyncedLabel: String) : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}

class FirestoreCloudSync(
    private val db: FirebaseFirestore,
    private val dao: PlaySchoolDao,
    private val userId: String
) {
    private val auth = Firebase.auth
    private val syncJobs = mutableListOf<Job>()
    private val knownExistingPaths = ConcurrentHashMap.newKeySet<String>()

    private fun requireUserId(): String {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank() || currentUid != userId) {
            throw IllegalStateException("Google Sign-In session expired or changed. Please sign in again.")
        }
        return currentUid
    }

    private fun userRoot() = db.collection("users").document(requireUserId())

    fun stopListeners() {
        syncJobs.forEach { it.cancel() }
        syncJobs.clear()
    }

    suspend fun bootstrapAndStartSync(
        scope: CoroutineScope,
        onStatus: (CloudSyncStatus) -> Unit
    ) {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            onStatus(CloudSyncStatus.Error(e.message ?: "Not signed in"))
            return
        }
        val email = auth.currentUser?.email ?: "Google Account"
        onStatus(CloudSyncStatus.Syncing("Connecting cloud backup..."))

        try {
            val branchesPath = "users/$uid/branches"
            val cloudBranches = db.collection(branchesPath).get().await()
            if (cloudBranches.isEmpty) {
                // First time on this Google account: ensure Room is seeded (if empty) then push local data up
                if (dao.getBranchCount() == 0) {
                    SampleDataSeeder.seed(dao)
                }
                onStatus(CloudSyncStatus.Syncing("Backing up school data to cloud..."))
                pushAllLocalDataToCloud()
            } else {
                // Existing cloud vault found (e.g., new phone or replacement teacher device):
                // Hydrate local Room DB from cloud immediately so no demo data overwrites real data!
                onStatus(CloudSyncStatus.Syncing("Restoring school data from cloud..."))
                pullAllFromCloudOnce()
            }
            attachRealtimeListeners(scope, email, onStatus)
            onStatus(CloudSyncStatus.Synced(email, DateUtils.nowTimestampLabel()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$uid")
            if (dao.getBranchCount() == 0) {
                SampleDataSeeder.seed(dao)
            }
            onStatus(CloudSyncStatus.Error("Cloud sync offline: ${e.message ?: "Check internet"}"))
        }
    }

    suspend fun pushAllLocalDataToCloud(): Result<Unit> {
        return try {
            val settings = dao.getSettingsOnce() ?: AppSettingsEntity()
            upsertSettings(settings).getOrThrow()

            dao.observeBranches().first().forEach { upsertBranch(it).getOrThrow() }
            dao.observeStudents().first().forEach { upsertStudent(it).getOrThrow() }
            dao.observePayments().first().forEach { upsertPayment(it).getOrThrow() }
            dao.observeAttendance().first().forEach { upsertAttendance(it).getOrThrow() }
            dao.observeActivities().first().forEach { upsertActivity(it).getOrThrow() }
            dao.observeTeachers().first().forEach { upsertTeacher(it).getOrThrow() }
            dao.observeInquiries().first().forEach { upsertInquiry(it).getOrThrow() }
            dao.observeNotices().first().forEach { upsertNotice(it).getOrThrow() }
            dao.observeReminderLogs().first().forEach { upsertReminderLog(it).getOrThrow() }
            dao.observeCallbackRequests().first().forEach { upsertCallbackRequest(it).getOrThrow() }
            dao.observeDailyCareLogs().first().forEach { upsertDailyCareLog(it).getOrThrow() }
            dao.observeExpenses().first().forEach { upsertExpense(it).getOrThrow() }
            dao.observeUpiRequests().first().forEach { upsertUpiRequest(it).getOrThrow() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }
    }

    private suspend fun pullAllFromCloudOnce() {
        val root = userRoot()
        val settingsSnap = root.collection("settings").document("main").get().await()
        if (settingsSnap.exists()) {
            settingsSnap.toAppSettings()?.let { dao.upsertSettings(it) }
            knownExistingPaths.add(settingsSnap.reference.path)
        }

        val branches = root.collection("branches").get().await()
            .documents.mapNotNull { markKnown(it).toBranch() }
        if (branches.isNotEmpty()) {
            dao.clearBranches()
            dao.insertBranches(branches)
        }

        val students = root.collection("students").get().await()
            .documents.mapNotNull { markKnown(it).toStudent() }
        dao.clearStudents()
        if (students.isNotEmpty()) dao.insertStudents(students)

        val payments = root.collection("fee_payments").get().await()
            .documents.mapNotNull { markKnown(it).toFeePayment() }
        dao.clearPayments()
        if (payments.isNotEmpty()) dao.insertPayments(payments)

        val attendance = root.collection("attendance").get().await()
            .documents.mapNotNull { markKnown(it).toAttendance() }
        dao.clearAttendance()
        if (attendance.isNotEmpty()) dao.upsertAttendanceList(attendance)

        val activities = root.collection("activities").get().await()
            .documents.mapNotNull { markKnown(it).toActivity() }
        dao.clearActivities()
        if (activities.isNotEmpty()) dao.insertActivities(activities)

        val teachers = root.collection("teachers").get().await()
            .documents.mapNotNull { markKnown(it).toTeacher() }
        dao.clearTeachers()
        if (teachers.isNotEmpty()) dao.insertTeachers(teachers)

        val inquiries = root.collection("inquiries").get().await()
            .documents.mapNotNull { markKnown(it).toInquiry() }
        dao.clearInquiries()
        if (inquiries.isNotEmpty()) dao.insertInquiries(inquiries)

        val notices = root.collection("notices").get().await()
            .documents.mapNotNull { markKnown(it).toNotice() }
        dao.clearNotices()
        if (notices.isNotEmpty()) dao.insertNotices(notices)

        val reminders = root.collection("reminder_logs").get().await()
            .documents.mapNotNull { markKnown(it).toReminderLog() }
        dao.clearReminderLogs()
        if (reminders.isNotEmpty()) dao.insertReminderLogs(reminders)

        val callbacks = root.collection("callback_requests").get().await()
            .documents.mapNotNull { markKnown(it).toCallbackRequest() }
        dao.clearCallbackRequests()
        if (callbacks.isNotEmpty()) dao.insertCallbackRequests(callbacks)

        val careLogs = root.collection("daily_care_logs").get().await()
            .documents.mapNotNull { markKnown(it).toDailyCareLog() }
        dao.clearDailyCareLogs()
        if (careLogs.isNotEmpty()) dao.upsertDailyCareLogs(careLogs)

        val expenses = root.collection("expenses").get().await()
            .documents.mapNotNull { markKnown(it).toExpense() }
        dao.clearExpenses()
        if (expenses.isNotEmpty()) dao.insertExpenses(expenses)

        val upiRequests = root.collection("upi_requests").get().await()
            .documents.mapNotNull { markKnown(it).toUpiRequest() }
        dao.clearUpiRequests()
        if (upiRequests.isNotEmpty()) dao.insertUpiRequests(upiRequests)
    }

    private fun attachRealtimeListeners(
        scope: CoroutineScope,
        email: String,
        onStatus: (CloudSyncStatus) -> Unit
    ) {
        stopListeners()
        val root = userRoot()

        fun <T> listenCollection(
            name: String,
            mapper: (DocumentSnapshot) -> T?,
            onUpsert: suspend (List<T>) -> Unit,
            onRemove: (suspend (String) -> Unit)? = null
        ) {
            val path = "users/$userId/$name"
            val job = root.collection(name).snapshots()
                .onEach { snapshot ->
                    val upserts = mutableListOf<T>()
                    val removedIds = mutableListOf<String>()
                    snapshot.documentChanges.forEach { change ->
                        val doc = change.document
                        when (change.type) {
                            com.google.firebase.firestore.DocumentChange.Type.ADDED,
                            com.google.firebase.firestore.DocumentChange.Type.MODIFIED -> {
                                markKnown(doc)
                                mapper(doc)?.let { upserts.add(it) }
                            }
                            com.google.firebase.firestore.DocumentChange.Type.REMOVED -> {
                                knownExistingPaths.remove(doc.reference.path)
                                removedIds.add(doc.id)
                            }
                        }
                    }
                    if (upserts.isNotEmpty()) {
                        onUpsert(upserts)
                    }
                    if (onRemove != null && removedIds.isNotEmpty()) {
                        removedIds.forEach { id -> onRemove(id) }
                    }
                    onStatus(CloudSyncStatus.Synced(email, DateUtils.nowTimestampLabel()))
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                        onStatus(CloudSyncStatus.Error(toLog.message ?: "Sync interrupted"))
                    }
                }
                .launchIn(scope)
            syncJobs.add(job)
        }

        val settingsJob = root.collection("settings").document("main").snapshots()
            .onEach { doc ->
                if (doc.exists()) {
                    markKnown(doc).toAppSettings()?.let { dao.upsertSettings(it) }
                    onStatus(CloudSyncStatus.Synced(email, DateUtils.nowTimestampLabel()))
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(toLog, OperationType.GET, "users/$userId/settings/main")
                }
            }
            .launchIn(scope)
        syncJobs.add(settingsJob)

        listenCollection(
            name = "branches",
            mapper = { it.toBranch() },
            onUpsert = { items -> dao.insertBranches(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteBranch(it) } }
        )
        listenCollection(
            name = "students",
            mapper = { it.toStudent() },
            onUpsert = { items -> dao.insertStudents(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteStudent(it) } }
        )
        listenCollection(
            name = "fee_payments",
            mapper = { it.toFeePayment() },
            onUpsert = { items -> dao.insertPayments(items) }
        )
        listenCollection(
            name = "attendance",
            mapper = { it.toAttendance() },
            onUpsert = { items -> dao.upsertAttendanceList(items) }
        )
        listenCollection(
            name = "activities",
            mapper = { it.toActivity() },
            onUpsert = { items -> dao.insertActivities(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteActivity(it) } }
        )
        listenCollection(
            name = "teachers",
            mapper = { it.toTeacher() },
            onUpsert = { items -> dao.insertTeachers(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteTeacher(it) } }
        )
        listenCollection(
            name = "inquiries",
            mapper = { it.toInquiry() },
            onUpsert = { items -> dao.insertInquiries(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteInquiry(it) } }
        )
        listenCollection(
            name = "notices",
            mapper = { it.toNotice() },
            onUpsert = { items -> dao.insertNotices(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteNotice(it) } }
        )
        listenCollection(
            name = "reminder_logs",
            mapper = { it.toReminderLog() },
            onUpsert = { items -> dao.insertReminderLogs(items) }
        )
        listenCollection(
            name = "callback_requests",
            mapper = { it.toCallbackRequest() },
            onUpsert = { items -> dao.insertCallbackRequests(items) }
        )
        listenCollection(
            name = "daily_care_logs",
            mapper = { it.toDailyCareLog() },
            onUpsert = { items -> dao.upsertDailyCareLogs(items) }
        )
        listenCollection(
            name = "expenses",
            mapper = { it.toExpense() },
            onUpsert = { items -> dao.insertExpenses(items) },
            onRemove = { id -> id.toIntOrNull()?.let { dao.deleteExpense(it) } }
        )
        listenCollection(
            name = "upi_requests",
            mapper = { it.toUpiRequest() },
            onUpsert = { items -> dao.insertUpiRequests(items) }
        )
    }

    private fun markKnown(doc: DocumentSnapshot): DocumentSnapshot {
        knownExistingPaths.add(doc.reference.path)
        return doc
    }

    private suspend fun upsertDoc(
        collection: String,
        docId: String,
        fields: Map<String, Any?>
    ): Result<Unit> {
        val cleanId = docId.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(128).ifBlank { "doc_1" }
        var docPath = "users/$userId/$collection/$cleanId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection(collection).document(cleanId)
            docPath = ref.path
            val base = fields.filterValues { it != null }
            val exists = if (knownExistingPaths.contains(docPath)) {
                true
            } else {
                val snap = ref.get().await()
                if (snap.exists()) {
                    knownExistingPaths.add(docPath)
                    true
                } else {
                    false
                }
            }
            if (!exists) {
                val createPayload = HashMap<String, Any>()
                createPayload["userId"] = uid
                base.forEach { (k, v) -> if (v != null) createPayload[k] = v }
                createPayload["createdAt"] = FieldValue.serverTimestamp()
                createPayload["updatedAt"] = FieldValue.serverTimestamp()
                ref.set(createPayload).await()
                knownExistingPaths.add(docPath)
            } else {
                val updatePayload = HashMap<String, Any>()
                base.forEach { (k, v) -> if (v != null) updatePayload[k] = v }
                updatePayload["updatedAt"] = FieldValue.serverTimestamp()
                ref.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDoc(collection: String, docId: String): Result<Unit> {
        val cleanId = docId.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(128)
        var docPath = "users/$userId/$collection/$cleanId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection(collection).document(cleanId)
            docPath = ref.path
            ref.delete().await()
            knownExistingPaths.remove(docPath)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertSettings(s: AppSettingsEntity): Result<Unit> = upsertDoc(
        collection = "settings",
        docId = "main",
        fields = mapOf(
            "brandName" to s.brandName.trim().ifBlank { "Little Bloom Play Schools" }.take(120),
            "tagline" to s.tagline.take(200),
            "phone" to s.phone.take(30),
            "currencySymbol" to s.currencySymbol.ifBlank { "₹" }.take(8),
            "batchesCsv" to s.batchesCsv.ifBlank { "Playgroup,Nursery,LKG,UKG" }.take(500),
            "plansEncoded" to s.plansEncoded.ifBlank { "Monthly|1499|30" }.take(1000),
            "whatsappTemplateEn" to s.whatsappTemplateEn.take(1500),
            "whatsappTemplateHi" to s.whatsappTemplateHi.take(1500)
        )
    )

    suspend fun upsertBranch(b: BranchEntity): Result<Unit> {
        if (b.id <= 0) return Result.success(Unit)
        val royalty = if (b.royaltyStatus in setOf("PAID", "EXPIRING_SOON", "DUE")) b.royaltyStatus else "PAID"
        return upsertDoc(
            collection = "branches",
            docId = b.id.toString(),
            fields = mapOf(
                "branchNum" to b.id.toLong(),
                "name" to b.name.trim().ifBlank { "School" }.take(120),
                "cityArea" to b.cityArea.take(120),
                "address" to b.address.take(300),
                "phone" to b.phone.take(30),
                "principalName" to b.principalName.take(120),
                "principalEmail" to b.principalEmail.take(120),
                "principalPassword" to b.principalPassword.take(80),
                "franchisePlan" to b.franchisePlan.take(80),
                "franchiseFee" to b.franchiseFee.coerceAtLeast(0).toLong(),
                "franchiseExpiryDate" to b.franchiseExpiryDate.take(20),
                "royaltyStatus" to royalty,
                "upiId" to b.upiId.take(120),
                "batchesCsv" to b.batchesCsv.take(500),
                "plansEncoded" to b.plansEncoded.take(1000),
                "active" to b.isActive
            )
        )
    }

    suspend fun upsertStudent(st: StudentEntity): Result<Unit> {
        if (st.id <= 0) return Result.success(Unit)
        val validStatus = if (st.status in setOf("ACTIVE", "EXPIRING_SOON", "DUE")) st.status else "ACTIVE"
        return upsertDoc(
            collection = "students",
            docId = st.id.toString(),
            fields = mapOf(
                "studentNum" to st.id.toLong(),
                "name" to st.name.trim().ifBlank { "Student" }.take(120),
                "ageYears" to st.ageYears.take(30),
                "branchId" to st.branchId.coerceAtLeast(1).toLong(),
                "batch" to st.batch.ifBlank { "Playgroup" }.take(60),
                "parentName" to st.parentName.take(120),
                "parentPhone" to st.parentPhone.take(30),
                "parentPin" to st.parentPin.take(10),
                "membershipPlan" to st.membershipPlan.take(60),
                "planFee" to st.planFee.coerceAtLeast(0).toLong(),
                "paidAmount" to st.paidAmount.coerceAtLeast(0).toLong(),
                "startDate" to st.startDate.take(20),
                "expiryDate" to st.expiryDate.take(20),
                "status" to validStatus,
                "dob" to st.dob.take(20),
                "bloodGroup" to st.bloodGroup.take(15),
                "allergies" to st.allergies.take(200),
                "emergencyContact" to st.emergencyContact.take(30),
                "authorizedGuardian" to st.authorizedGuardian.take(120)
            )
        )
    }

    suspend fun upsertPayment(p: FeePaymentEntity): Result<Unit> {
        if (p.id <= 0) return Result.success(Unit)
        return upsertDoc(
            collection = "fee_payments",
            docId = p.id.toString(),
            fields = mapOf(
                "paymentNum" to p.id.toLong(),
                "receiptNo" to p.receiptNo.ifBlank { "LB-${p.id}" }.take(60),
                "studentId" to p.studentId.coerceAtLeast(0).toLong(),
                "studentName" to p.studentName.take(120),
                "branchId" to p.branchId.coerceAtLeast(1).toLong(),
                "amount" to p.amount.coerceAtLeast(0).toLong(),
                "paymentMode" to p.paymentMode.take(40),
                "paymentDate" to p.paymentDate.take(20),
                "planName" to p.planName.take(60),
                "remarks" to p.remarks.take(300)
            )
        )
    }

    suspend fun upsertAttendance(a: AttendanceEntity): Result<Unit> {
        val validStatus = if (a.status in setOf("PRESENT", "ABSENT", "LEAVE")) a.status else "PRESENT"
        return upsertDoc(
            collection = "attendance",
            docId = a.id,
            fields = mapOf(
                "studentId" to a.studentId.coerceAtLeast(1).toLong(),
                "branchId" to a.branchId.coerceAtLeast(1).toLong(),
                "batch" to a.batch.take(60),
                "date" to a.date.take(20),
                "status" to validStatus
            )
        )
    }

    suspend fun upsertActivity(a: ActivityPostEntity): Result<Unit> {
        if (a.id <= 0) return Result.success(Unit)
        return upsertDoc(
            collection = "activities",
            docId = a.id.toString(),
            fields = mapOf(
                "activityNum" to a.id.toLong(),
                "branchId" to a.branchId.coerceAtLeast(1).toLong(),
                "batch" to a.batch.take(60),
                "category" to a.category.take(60),
                "title" to a.title.trim().ifBlank { "Activity" }.take(160),
                "description" to a.description.take(1200),
                "postedBy" to a.postedBy.take(120),
                "date" to a.date.take(20),
                "timeLabel" to a.timeLabel.take(40)
            )
        )
    }

    suspend fun upsertTeacher(t: TeacherEntity): Result<Unit> {
        if (t.id <= 0) return Result.success(Unit)
        val validStatus = if (t.status in setOf("PRESENT", "ON_LEAVE", "HALF_DAY")) t.status else "PRESENT"
        return upsertDoc(
            collection = "teachers",
            docId = t.id.toString(),
            fields = mapOf(
                "teacherNum" to t.id.toLong(),
                "name" to t.name.trim().ifBlank { "Teacher" }.take(120),
                "branchId" to t.branchId.coerceAtLeast(1).toLong(),
                "assignedBatch" to t.assignedBatch.take(60),
                "roleTitle" to t.roleTitle.take(80),
                "phone" to t.phone.take(30),
                "email" to t.email.take(120),
                "password" to t.password.take(80),
                "status" to validStatus
            )
        )
    }

    suspend fun upsertInquiry(i: InquiryEntity): Result<Unit> {
        if (i.id <= 0) return Result.success(Unit)
        val validStatus = if (i.status in setOf("NEW", "VISITED", "CONVERTED")) i.status else "NEW"
        return upsertDoc(
            collection = "inquiries",
            docId = i.id.toString(),
            fields = mapOf(
                "inquiryNum" to i.id.toLong(),
                "childName" to i.childName.trim().ifBlank { "Child" }.take(120),
                "ageYears" to i.ageYears.take(30),
                "parentName" to i.parentName.take(120),
                "parentPhone" to i.parentPhone.take(30),
                "preferredBranchId" to i.preferredBranchId.coerceAtLeast(1).toLong(),
                "preferredBatch" to i.preferredBatch.take(60),
                "followUpDate" to i.followUpDate.take(20),
                "status" to validStatus,
                "notes" to i.notes.take(600)
            )
        )
    }

    suspend fun upsertNotice(n: NoticeEntity): Result<Unit> {
        if (n.id <= 0) return Result.success(Unit)
        val fields = mutableMapOf<String, Any?>(
            "noticeNum" to n.id.toLong(),
            "title" to n.title.trim().ifBlank { "Notice" }.take(160),
            "message" to n.message.take(1500),
            "eventDate" to n.eventDate.take(20),
            "category" to n.category.take(40),
            "postedDate" to n.postedDate.take(20)
        )
        if (n.branchId != null && n.branchId >= 1) {
            fields["branchId"] = n.branchId.toLong()
        }
        return upsertDoc("notices", n.id.toString(), fields)
    }

    suspend fun upsertReminderLog(r: ReminderLogEntity): Result<Unit> {
        if (r.id <= 0) return Result.success(Unit)
        val lang = if (r.language == "HI") "HI" else "EN"
        return upsertDoc(
            collection = "reminder_logs",
            docId = r.id.toString(),
            fields = mapOf(
                "logNum" to r.id.toLong(),
                "studentId" to r.studentId.coerceAtLeast(0).toLong(),
                "studentName" to r.studentName.take(120),
                "parentPhone" to r.parentPhone.take(30),
                "language" to lang,
                "message" to r.message.take(2000),
                "sentAt" to r.sentAt.take(60)
            )
        )
    }

    suspend fun upsertCallbackRequest(c: CallbackRequestEntity): Result<Unit> {
        if (c.id <= 0) return Result.success(Unit)
        return upsertDoc(
            collection = "callback_requests",
            docId = c.id.toString(),
            fields = mapOf(
                "requestNum" to c.id.toLong(),
                "studentId" to c.studentId.coerceAtLeast(0).toLong(),
                "studentName" to c.studentName.take(120),
                "branchId" to c.branchId.coerceAtLeast(1).toLong(),
                "parentName" to c.parentName.take(120),
                "parentPhone" to c.parentPhone.take(30),
                "requestType" to c.requestType.take(60),
                "note" to c.note.take(600),
                "requestedAtLabel" to c.createdAt.take(60),
                "resolved" to c.isResolved
            )
        )
    }

    suspend fun upsertDailyCareLog(l: DailyCareLogEntity): Result<Unit> = upsertDoc(
        collection = "daily_care_logs",
        docId = l.id,
        fields = mapOf(
            "studentId" to l.studentId.coerceAtLeast(1).toLong(),
            "branchId" to l.branchId.coerceAtLeast(1).toLong(),
            "batch" to l.batch.take(60),
            "date" to l.date.take(20),
            "mealStatus" to l.mealStatus.take(30),
            "napStatus" to l.napStatus.take(30),
            "mood" to l.mood.take(30),
            "checkInTime" to l.checkInTime.take(40),
            "checkOutTime" to l.checkOutTime.take(40),
            "pickedUpBy" to l.pickedUpBy.take(120),
            "pickupOtp" to l.pickupOtp.take(10),
            "notes" to l.notes.take(500)
        )
    )

    suspend fun upsertExpense(e: ExpenseEntity): Result<Unit> {
        if (e.id <= 0) return Result.success(Unit)
        return upsertDoc(
            collection = "expenses",
            docId = e.id.toString(),
            fields = mapOf(
                "expenseNum" to e.id.toLong(),
                "branchId" to e.branchId.coerceAtLeast(1).toLong(),
                "title" to e.title.trim().ifBlank { "Expense" }.take(160),
                "category" to e.category.take(60),
                "amount" to e.amount.coerceAtLeast(0).toLong(),
                "date" to e.date.take(20),
                "paidTo" to e.paidTo.take(120),
                "paymentMode" to e.paymentMode.take(40),
                "notes" to e.notes.take(500)
            )
        )
    }

    suspend fun upsertUpiRequest(u: UpiPaymentRequestEntity): Result<Unit> {
        if (u.id <= 0) return Result.success(Unit)
        val validStatus = if (u.status in setOf("PENDING", "APPROVED", "REJECTED")) u.status else "PENDING"
        return upsertDoc(
            collection = "upi_requests",
            docId = u.id.toString(),
            fields = mapOf(
                "requestNum" to u.id.toLong(),
                "studentId" to u.studentId.coerceAtLeast(0).toLong(),
                "studentName" to u.studentName.take(120),
                "branchId" to u.branchId.coerceAtLeast(1).toLong(),
                "amount" to u.amount.coerceAtLeast(0).toLong(),
                "utrNumber" to u.utrNumber.take(80),
                "submittedAt" to u.submittedAt.take(60),
                "status" to validStatus,
                "note" to u.note.take(500)
            )
        )
    }

    suspend fun replaceCloudWithCurrentLocal(): Result<Unit> {
        return try {
            val root = userRoot()
            val collections = listOf(
                "branches", "students", "fee_payments", "attendance",
                "activities", "teachers", "inquiries", "notices",
                "reminder_logs", "callback_requests", "daily_care_logs",
                "expenses", "upi_requests"
            )
            collections.forEach { col ->
                val snap = root.collection(col).get().await()
                snap.documents.forEach { doc ->
                    doc.reference.delete().await()
                    knownExistingPaths.remove(doc.reference.path)
                }
            }
            pushAllLocalDataToCloud()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }
    }

    // Safe Raw Map Deserializers with Number Coercion
    private fun DocumentSnapshot.numInt(key: String, default: Int = 0): Int =
        (data?.get(key) as? Number)?.toInt() ?: default

    private fun DocumentSnapshot.str(key: String, default: String = ""): String =
        (data?.get(key) as? String) ?: default

    private fun DocumentSnapshot.bool(key: String, default: Boolean = false): Boolean =
        (data?.get(key) as? Boolean) ?: default

    private fun DocumentSnapshot.toAppSettings(): AppSettingsEntity? {
        if (!exists()) return null
        return AppSettingsEntity(
            id = 1,
            brandName = str("brandName", "Little Bloom Play Schools"),
            tagline = str("tagline", "Multi-School Playgroup Franchise & Membership Suite"),
            phone = str("phone", "7230039578"),
            website = "",
            currencySymbol = str("currencySymbol", "₹"),
            batchesCsv = str("batchesCsv", "Playgroup,Nursery,LKG,UKG"),
            plansEncoded = str("plansEncoded", "Monthly|1499|30;Quarterly|4200|90;Half-Yearly|8000|180;Annual|15000|365"),
            whatsappTemplateEn = str("whatsappTemplateEn"),
            whatsappTemplateHi = str("whatsappTemplateHi")
        )
    }

    private fun DocumentSnapshot.toBranch(): BranchEntity? {
        val num = numInt("branchNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return BranchEntity(
            id = num,
            name = str("name"),
            cityArea = str("cityArea"),
            address = str("address"),
            phone = str("phone"),
            principalName = str("principalName"),
            principalEmail = str("principalEmail", "principal@littlebloom.in"),
            principalPassword = str("principalPassword", "bloom123"),
            franchisePlan = str("franchisePlan", "Pro Multi-Batch"),
            franchiseFee = numInt("franchiseFee", 2500),
            franchiseExpiryDate = str("franchiseExpiryDate", DateUtils.offsetDaysIso(30)),
            royaltyStatus = str("royaltyStatus", "PAID"),
            upiId = str("upiId", "littlebloom@upi"),
            batchesCsv = str("batchesCsv", "Playgroup,Nursery,LKG,UKG"),
            plansEncoded = str("plansEncoded", "Monthly|1499|30;Quarterly|4200|90;Half-Yearly|8000|180;Annual|15000|365"),
            isActive = bool("active", true)
        )
    }

    private fun DocumentSnapshot.toStudent(): StudentEntity? {
        val num = numInt("studentNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return StudentEntity(
            id = num,
            name = str("name"),
            ageYears = str("ageYears"),
            branchId = numInt("branchId", 1),
            batch = str("batch", "Playgroup"),
            parentName = str("parentName"),
            parentPhone = str("parentPhone"),
            parentPin = str("parentPin", "1234"),
            membershipPlan = str("membershipPlan", "Monthly"),
            planFee = numInt("planFee", 0),
            paidAmount = numInt("paidAmount", 0),
            startDate = str("startDate"),
            expiryDate = str("expiryDate"),
            status = str("status", "ACTIVE"),
            dob = str("dob"),
            bloodGroup = str("bloodGroup"),
            allergies = str("allergies"),
            emergencyContact = str("emergencyContact"),
            authorizedGuardian = str("authorizedGuardian")
        )
    }

    private fun DocumentSnapshot.toFeePayment(): FeePaymentEntity? {
        val num = numInt("paymentNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return FeePaymentEntity(
            id = num,
            receiptNo = str("receiptNo"),
            studentId = numInt("studentId", 0),
            studentName = str("studentName"),
            branchId = numInt("branchId", 1),
            amount = numInt("amount", 0),
            paymentMode = str("paymentMode", "UPI"),
            paymentDate = str("paymentDate"),
            planName = str("planName"),
            remarks = str("remarks")
        )
    }

    private fun DocumentSnapshot.toAttendance(): AttendanceEntity? {
        val sid = numInt("studentId", 0)
        if (sid <= 0) return null
        return AttendanceEntity(
            id = id,
            studentId = sid,
            branchId = numInt("branchId", 1),
            batch = str("batch"),
            date = str("date"),
            status = str("status", "PRESENT")
        )
    }

    private fun DocumentSnapshot.toActivity(): ActivityPostEntity? {
        val num = numInt("activityNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return ActivityPostEntity(
            id = num,
            branchId = numInt("branchId", 1),
            batch = str("batch"),
            category = str("category"),
            title = str("title"),
            description = str("description"),
            postedBy = str("postedBy"),
            date = str("date"),
            timeLabel = str("timeLabel")
        )
    }

    private fun DocumentSnapshot.toTeacher(): TeacherEntity? {
        val num = numInt("teacherNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return TeacherEntity(
            id = num,
            name = str("name"),
            branchId = numInt("branchId", 1),
            assignedBatch = str("assignedBatch"),
            roleTitle = str("roleTitle"),
            phone = str("phone"),
            email = str("email"),
            password = str("password", "teach123"),
            status = str("status", "PRESENT")
        )
    }

    private fun DocumentSnapshot.toInquiry(): InquiryEntity? {
        val num = numInt("inquiryNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return InquiryEntity(
            id = num,
            childName = str("childName"),
            ageYears = str("ageYears"),
            parentName = str("parentName"),
            parentPhone = str("parentPhone"),
            preferredBranchId = numInt("preferredBranchId", 1),
            preferredBatch = str("preferredBatch"),
            followUpDate = str("followUpDate"),
            status = str("status", "NEW"),
            notes = str("notes")
        )
    }

    private fun DocumentSnapshot.toNotice(): NoticeEntity? {
        val num = numInt("noticeNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        val branchRaw = data?.get("branchId") as? Number
        return NoticeEntity(
            id = num,
            branchId = branchRaw?.toInt(),
            title = str("title"),
            message = str("message"),
            eventDate = str("eventDate"),
            category = str("category"),
            postedDate = str("postedDate")
        )
    }

    private fun DocumentSnapshot.toReminderLog(): ReminderLogEntity? {
        val num = numInt("logNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return ReminderLogEntity(
            id = num,
            studentId = numInt("studentId", 0),
            studentName = str("studentName"),
            parentPhone = str("parentPhone"),
            language = str("language", "EN"),
            message = str("message"),
            sentAt = str("sentAt")
        )
    }

    private fun DocumentSnapshot.toCallbackRequest(): CallbackRequestEntity? {
        val num = numInt("requestNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return CallbackRequestEntity(
            id = num,
            studentId = numInt("studentId", 0),
            studentName = str("studentName"),
            branchId = numInt("branchId", 1),
            parentName = str("parentName"),
            parentPhone = str("parentPhone"),
            requestType = str("requestType"),
            note = str("note"),
            createdAt = str("requestedAtLabel"),
            isResolved = bool("resolved", false)
        )
    }

    private fun DocumentSnapshot.toDailyCareLog(): DailyCareLogEntity? {
        val sid = numInt("studentId", 0)
        if (sid <= 0) return null
        return DailyCareLogEntity(
            id = id,
            studentId = sid,
            branchId = numInt("branchId", 1),
            batch = str("batch"),
            date = str("date"),
            mealStatus = str("mealStatus", "FULL"),
            napStatus = str("napStatus", "SLEPT_WELL"),
            mood = str("mood", "HAPPY"),
            checkInTime = str("checkInTime"),
            checkOutTime = str("checkOutTime"),
            pickedUpBy = str("pickedUpBy"),
            pickupOtp = str("pickupOtp"),
            notes = str("notes")
        )
    }

    private fun DocumentSnapshot.toExpense(): ExpenseEntity? {
        val num = numInt("expenseNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return ExpenseEntity(
            id = num,
            branchId = numInt("branchId", 1),
            title = str("title"),
            category = str("category"),
            amount = numInt("amount", 0),
            date = str("date"),
            paidTo = str("paidTo"),
            paymentMode = str("paymentMode", "Cash"),
            notes = str("notes")
        )
    }

    private fun DocumentSnapshot.toUpiRequest(): UpiPaymentRequestEntity? {
        val num = numInt("requestNum", id.toIntOrNull() ?: 0)
        if (num <= 0) return null
        return UpiPaymentRequestEntity(
            id = num,
            studentId = numInt("studentId", 0),
            studentName = str("studentName"),
            branchId = numInt("branchId", 1),
            amount = numInt("amount", 0),
            utrNumber = str("utrNumber"),
            submittedAt = str("submittedAt"),
            status = str("status", "PENDING"),
            note = str("note")
        )
    }
}
