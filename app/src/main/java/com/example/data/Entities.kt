package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val brandName: String = "Little Bloom Play Schools",
    val tagline: String = "Multi-School Playgroup Franchise & Membership Suite",
    val phone: String = "7230039578",
    val website: String = "",
    val currencySymbol: String = "₹",
    val batchesCsv: String = "Playgroup,Nursery,LKG,UKG",
    val plansEncoded: String = "Monthly|1499|30;Quarterly|4200|90;Half-Yearly|8000|180;Annual|15000|365",
    val whatsappTemplateEn: String = "Namaste {parent_name} ji, this is a gentle reminder from {school_name} ({branch_name}) for {child_name}. Pending fee amount: {due_amount} | Membership renewal date: {renewal_date}. Please pay via UPI/Cash at your convenience. Thank you!",
    val whatsappTemplateHi: String = "नमस्ते {parent_name} जी, {school_name} ({branch_name}) की ओर से {child_name} के लिए एक विनम्र सूचना है। बकाया शुल्क राशि: {due_amount} | सदस्यता नवीनीकरण तिथि: {renewal_date}। कृपया सुविधानुसार शुल्क जमा करें। धन्यवाद!"
) {
    fun batchList(): List<String> = parseBatches(batchesCsv)
    fun planList(): List<MembershipPlanOption> = parsePlans(plansEncoded)
}

fun parseBatches(csv: String): List<String> =
    csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty {
        listOf("Playgroup", "Nursery", "LKG", "UKG")
    }

fun parsePlans(encoded: String): List<MembershipPlanOption> =
    encoded.split(";").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size >= 3) {
            MembershipPlanOption(
                name = parts[0].trim(),
                fee = parts[1].trim().toIntOrNull() ?: 1499,
                durationDays = parts[2].trim().toIntOrNull() ?: 30
            )
        } else null
    }.ifEmpty {
        listOf(
            MembershipPlanOption("Monthly", 1499, 30),
            MembershipPlanOption("Quarterly", 4200, 90),
            MembershipPlanOption("Half-Yearly", 8000, 180),
            MembershipPlanOption("Annual", 15000, 365)
        )
    }

data class MembershipPlanOption(
    val name: String,
    val fee: Int,
    val durationDays: Int
)

@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val cityArea: String,
    val address: String,
    val phone: String,
    val principalName: String,
    val principalEmail: String = "principal@littlebloom.in",
    val principalPassword: String = "bloom123",
    val franchisePlan: String = "Pro Multi-Batch",
    val batchesCsv: String = "Playgroup,Nursery,LKG,UKG",
    val plansEncoded: String = "Monthly|1499|30;Quarterly|4200|90;Half-Yearly|8000|180;Annual|15000|365",
    val isActive: Boolean = true
) {
    fun batchList(): List<String> = parseBatches(batchesCsv)
    fun planList(): List<MembershipPlanOption> = parsePlans(plansEncoded)
}

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val ageYears: String,
    val branchId: Int,
    val batch: String,
    val parentName: String,
    val parentPhone: String,
    val parentPin: String,
    val membershipPlan: String,
    val planFee: Int,
    val paidAmount: Int,
    val startDate: String,
    val expiryDate: String,
    val status: String // ACTIVE, EXPIRING_SOON, DUE
) {
    val dueAmount: Int get() = (planFee - paidAmount).coerceAtLeast(0)
}

@Entity(tableName = "fee_payments")
data class FeePaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val receiptNo: String,
    val studentId: Int,
    val studentName: String,
    val branchId: Int,
    val amount: Int,
    val paymentMode: String, // UPI, Cash, Bank Transfer
    val paymentDate: String,
    val planName: String,
    val remarks: String
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey val id: String, // "${studentId}_${date}"
    val studentId: Int,
    val branchId: Int,
    val batch: String,
    val date: String, // yyyy-MM-dd
    val status: String // PRESENT, ABSENT, LEAVE
)

@Entity(tableName = "activities")
data class ActivityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val branchId: Int,
    val batch: String,
    val category: String, // Rhymes, Drawing, Motor Skills, Meal & Nap, Homework
    val title: String,
    val description: String,
    val postedBy: String,
    val date: String,
    val timeLabel: String
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val branchId: Int,
    val assignedBatch: String,
    val roleTitle: String,
    val phone: String,
    val email: String,
    val password: String = "teach123",
    val status: String // PRESENT, ON_LEAVE, HALF_DAY
)

@Entity(tableName = "inquiries")
data class InquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val childName: String,
    val ageYears: String,
    val parentName: String,
    val parentPhone: String,
    val preferredBranchId: Int,
    val preferredBatch: String,
    val followUpDate: String,
    val status: String, // NEW, VISITED, CONVERTED
    val notes: String
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val branchId: Int?, // null = All Schools
    val title: String,
    val message: String,
    val eventDate: String,
    val category: String, // Event, Holiday, Circular, PTM
    val postedDate: String
)

@Entity(tableName = "reminder_logs")
data class ReminderLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val parentPhone: String,
    val language: String, // EN, HI
    val message: String,
    val sentAt: String
)

@Entity(tableName = "callback_requests")
data class CallbackRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val branchId: Int,
    val parentName: String,
    val parentPhone: String,
    val requestType: String, // Renewal Request, Callback Request
    val note: String,
    val createdAt: String,
    val isResolved: Boolean = false
)

sealed interface UserSession {
    data object LoggedOut : UserSession
    data object FranchiseOwner : UserSession
    data class Principal(val branchId: Int) : UserSession
    data class Teacher(val teacherId: Int, val branchId: Int, val assignedBatch: String) : UserSession
    data class Parent(val studentId: Int, val parentPhone: String) : UserSession
}
