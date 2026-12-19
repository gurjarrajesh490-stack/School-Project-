package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaySchoolDao {
    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Branches
    @Query("SELECT * FROM branches ORDER BY id ASC")
    fun observeBranches(): Flow<List<BranchEntity>>

    @Query("SELECT COUNT(*) FROM branches")
    suspend fun getBranchCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranch(branch: BranchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<BranchEntity>)

    @Update
    suspend fun updateBranch(branch: BranchEntity)

    @Query("DELETE FROM branches WHERE id = :id")
    suspend fun deleteBranch(id: Int)

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Int): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudent(id: Int)

    // Fee Payments
    @Query("SELECT * FROM fee_payments ORDER BY id DESC")
    fun observePayments(): Flow<List<FeePaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: FeePaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<FeePaymentEntity>)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceList(records: List<AttendanceEntity>)

    // Activities
    @Query("SELECT * FROM activities ORDER BY id DESC")
    fun observeActivities(): Flow<List<ActivityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<ActivityPostEntity>)

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteActivity(id: Int)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(teachers: List<TeacherEntity>)

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Query("DELETE FROM teachers WHERE id = :id")
    suspend fun deleteTeacher(id: Int)

    // Admission Inquiries
    @Query("SELECT * FROM inquiries ORDER BY id DESC")
    fun observeInquiries(): Flow<List<InquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: InquiryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiries(inquiries: List<InquiryEntity>)

    @Update
    suspend fun updateInquiry(inquiry: InquiryEntity)

    @Query("DELETE FROM inquiries WHERE id = :id")
    suspend fun deleteInquiry(id: Int)

    // Notices & Events
    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNotice(id: Int)

    // Reminder Logs
    @Query("SELECT * FROM reminder_logs ORDER BY id DESC")
    fun observeReminderLogs(): Flow<List<ReminderLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminderLog(log: ReminderLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminderLogs(logs: List<ReminderLogEntity>)

    // Parent Callback / Renewal Requests
    @Query("SELECT * FROM callback_requests ORDER BY id DESC")
    fun observeCallbackRequests(): Flow<List<CallbackRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallbackRequest(request: CallbackRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallbackRequests(requests: List<CallbackRequestEntity>)

    @Update
    suspend fun updateCallbackRequest(request: CallbackRequestEntity)

    // Daily Care & Pickup Safety Logs
    @Query("SELECT * FROM daily_care_logs ORDER BY date DESC")
    fun observeDailyCareLogs(): Flow<List<DailyCareLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCareLog(log: DailyCareLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCareLogs(logs: List<DailyCareLogEntity>)

    // Expenses & Staff Salaries
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: Int)

    // UPI Payment Verification Requests
    @Query("SELECT * FROM upi_payment_requests ORDER BY id DESC")
    fun observeUpiRequests(): Flow<List<UpiPaymentRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpiRequest(request: UpiPaymentRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpiRequests(requests: List<UpiPaymentRequestEntity>)

    @Update
    suspend fun updateUpiRequest(request: UpiPaymentRequestEntity)

    // Clear all for Reset Demo Data
    @Query("DELETE FROM app_settings")
    suspend fun clearSettings()
    @Query("DELETE FROM branches")
    suspend fun clearBranches()
    @Query("DELETE FROM students")
    suspend fun clearStudents()
    @Query("DELETE FROM fee_payments")
    suspend fun clearPayments()
    @Query("DELETE FROM attendance")
    suspend fun clearAttendance()
    @Query("DELETE FROM activities")
    suspend fun clearActivities()
    @Query("DELETE FROM teachers")
    suspend fun clearTeachers()
    @Query("DELETE FROM inquiries")
    suspend fun clearInquiries()
    @Query("DELETE FROM notices")
    suspend fun clearNotices()
    @Query("DELETE FROM reminder_logs")
    suspend fun clearReminderLogs()
    @Query("DELETE FROM callback_requests")
    suspend fun clearCallbackRequests()
    @Query("DELETE FROM daily_care_logs")
    suspend fun clearDailyCareLogs()
    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()
    @Query("DELETE FROM upi_payment_requests")
    suspend fun clearUpiRequests()
}
