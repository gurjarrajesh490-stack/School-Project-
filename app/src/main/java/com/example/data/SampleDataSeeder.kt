package com.example.data

object SampleDataSeeder {

    suspend fun seed(dao: PlaySchoolDao) {
        dao.upsertSettings(AppSettingsEntity())

        val branches = listOf(
            BranchEntity(
                id = 1,
                name = "Little Bloom - Jaipur Central",
                cityArea = "C-Scheme, Jaipur",
                address = "Plot 24, Ashok Marg, C-Scheme, Jaipur, RJ 302001",
                phone = "7230039578",
                principalName = "Mrs. Meenakshi Sharma",
                principalEmail = "jaipur@littlebloom.in",
                principalPassword = "bloom123",
                franchisePlan = "Enterprise Campus",
                franchiseFee = 4999,
                franchiseExpiryDate = DateUtils.offsetDaysIso(42),
                royaltyStatus = "PAID",
                upiId = "littlebloom.jaipur@okicici",
                isActive = true
            ),
            BranchEntity(
                id = 2,
                name = "Little Bloom - Vaishali Nagar",
                cityArea = "Vaishali Nagar, Jaipur",
                address = "B-18, Amrapali Circle, Vaishali Nagar, Jaipur, RJ 302021",
                phone = "+91 98765 43211",
                principalName = "Mrs. Kavita Rathore",
                principalEmail = "vaishali@littlebloom.in",
                principalPassword = "bloom123",
                franchisePlan = "Pro Multi-Batch",
                franchiseFee = 2999,
                franchiseExpiryDate = DateUtils.offsetDaysIso(5),
                royaltyStatus = "EXPIRING_SOON",
                upiId = "littlebloom.vaishali@ybl",
                isActive = true
            ),
            BranchEntity(
                id = 3,
                name = "Little Bloom - Mansarovar",
                cityArea = "Mansarovar, Jaipur",
                address = "42/109, Madhyam Marg, Mansarovar, Jaipur, RJ 302020",
                phone = "+91 98765 43212",
                principalName = "Mrs. Pooja Agarwal",
                principalEmail = "mansarovar@littlebloom.in",
                principalPassword = "bloom123",
                franchisePlan = "Standard Franchise",
                franchiseFee = 1999,
                franchiseExpiryDate = DateUtils.offsetDaysIso(-3),
                royaltyStatus = "DUE",
                upiId = "littlebloom.mansarovar@paytm",
                isActive = true
            )
        )
        dao.insertBranches(branches)

        val students = listOf(
            StudentEntity(
                id = 1, name = "Aarav Sharma", ageYears = "3.5 yrs", branchId = 1, batch = "Nursery",
                parentName = "Rajesh Sharma", parentPhone = "9829011223", parentPin = "1234",
                membershipPlan = "Quarterly", planFee = 4200, paidAmount = 4200,
                startDate = DateUtils.offsetDaysIso(-45), expiryDate = DateUtils.offsetDaysIso(45),
                status = "ACTIVE",
                dob = DateUtils.dobOffsetYearsIso(3, 0), bloodGroup = "B+", allergies = "Peanut Allergy",
                emergencyContact = "9829011999", authorizedGuardian = "Mrs. Sunita Sharma (Mom), Mr. Ramesh (Grandpa)"
            ),
            StudentEntity(
                id = 2, name = "Ananya Verma", ageYears = "2.5 yrs", branchId = 1, batch = "Playgroup",
                parentName = "Neha Verma", parentPhone = "9829022334", parentPin = "2345",
                membershipPlan = "Monthly", planFee = 1499, paidAmount = 500,
                startDate = DateUtils.offsetDaysIso(-24), expiryDate = DateUtils.offsetDaysIso(6),
                status = "DUE",
                dob = DateUtils.dobOffsetYearsIso(3, 2), bloodGroup = "O+", allergies = "None",
                emergencyContact = "9829022999", authorizedGuardian = "Mrs. Neha Verma (Mom)"
            ),
            StudentEntity(
                id = 3, name = "Vivaan Gupta", ageYears = "4.2 yrs", branchId = 1, batch = "LKG",
                parentName = "Sandeep Gupta", parentPhone = "9829033445", parentPin = "3456",
                membershipPlan = "Half-Yearly", planFee = 8000, paidAmount = 8000,
                startDate = DateUtils.offsetDaysIso(-175), expiryDate = DateUtils.offsetDaysIso(5),
                status = "EXPIRING_SOON",
                dob = DateUtils.dobOffsetYearsIso(4, 9), bloodGroup = "A+", allergies = "Mild Dust Allergy",
                emergencyContact = "9829033999", authorizedGuardian = "Mr. Sandeep Gupta (Dad)"
            ),
            StudentEntity(
                id = 4, name = "Myra Joshi", ageYears = "5.0 yrs", branchId = 1, batch = "UKG",
                parentName = "Ankit Joshi", parentPhone = "9829044556", parentPin = "4567",
                membershipPlan = "Annual", planFee = 15000, paidAmount = 12000,
                startDate = DateUtils.offsetDaysIso(-110), expiryDate = DateUtils.offsetDaysIso(255),
                status = "DUE",
                dob = DateUtils.dobOffsetYearsIso(5, 18), bloodGroup = "AB+", allergies = "None",
                emergencyContact = "9829044999", authorizedGuardian = "Mrs. Ritu Joshi (Mom)"
            ),
            StudentEntity(
                id = 5, name = "Reyansh Agarwal", ageYears = "3.0 yrs", branchId = 2, batch = "Playgroup",
                parentName = "Priya Agarwal", parentPhone = "9829055667", parentPin = "5678",
                membershipPlan = "Quarterly", planFee = 4200, paidAmount = 4200,
                startDate = DateUtils.offsetDaysIso(-20), expiryDate = DateUtils.offsetDaysIso(70),
                status = "ACTIVE",
                dob = DateUtils.dobOffsetYearsIso(3, 1), bloodGroup = "O+", allergies = "Lactose Sensitive",
                emergencyContact = "9829055999", authorizedGuardian = "Mrs. Priya Agarwal (Mom)"
            ),
            StudentEntity(
                id = 6, name = "Diya Rathore", ageYears = "3.8 yrs", branchId = 2, batch = "Nursery",
                parentName = "Vikram Rathore", parentPhone = "9829066778", parentPin = "6789",
                membershipPlan = "Monthly", planFee = 1499, paidAmount = 1499,
                startDate = DateUtils.offsetDaysIso(-26), expiryDate = DateUtils.offsetDaysIso(4),
                status = "EXPIRING_SOON",
                dob = DateUtils.dobOffsetYearsIso(4, 14), bloodGroup = "B+", allergies = "None",
                emergencyContact = "9829066999", authorizedGuardian = "Mr. Vikram Rathore (Dad)"
            ),
            StudentEntity(
                id = 7, name = "Kabir Choudhary", ageYears = "4.5 yrs", branchId = 2, batch = "LKG",
                parentName = "Sunita Choudhary", parentPhone = "9829077889", parentPin = "7890",
                membershipPlan = "Quarterly", planFee = 4200, paidAmount = 2200,
                startDate = DateUtils.offsetDaysIso(-35), expiryDate = DateUtils.offsetDaysIso(55),
                status = "DUE",
                dob = DateUtils.dobOffsetYearsIso(4, 24), bloodGroup = "A-", allergies = "None",
                emergencyContact = "9829077999", authorizedGuardian = "Mrs. Sunita Choudhary (Mom)"
            ),
            StudentEntity(
                id = 8, name = "Ira Meena", ageYears = "5.1 yrs", branchId = 2, batch = "UKG",
                parentName = "Deepak Meena", parentPhone = "9829088990", parentPin = "1122",
                membershipPlan = "Annual", planFee = 15000, paidAmount = 15000,
                startDate = DateUtils.offsetDaysIso(-90), expiryDate = DateUtils.offsetDaysIso(275),
                status = "ACTIVE",
                dob = DateUtils.dobOffsetYearsIso(5, 4), bloodGroup = "O+", allergies = "None",
                emergencyContact = "9829088999", authorizedGuardian = "Mr. Deepak Meena (Dad)"
            ),
            StudentEntity(
                id = 9, name = "Advait Singh", ageYears = "2.8 yrs", branchId = 3, batch = "Playgroup",
                parentName = "Ritu Singh", parentPhone = "9829099001", parentPin = "2233",
                membershipPlan = "Monthly", planFee = 1499, paidAmount = 0,
                startDate = DateUtils.offsetDaysIso(-12), expiryDate = DateUtils.offsetDaysIso(18),
                status = "DUE",
                dob = DateUtils.dobOffsetYearsIso(3, 7), bloodGroup = "B+", allergies = "None",
                emergencyContact = "9829099999", authorizedGuardian = "Mrs. Ritu Singh (Mom)"
            ),
            StudentEntity(
                id = 10, name = "Kavya Pareek", ageYears = "3.6 yrs", branchId = 3, batch = "Nursery",
                parentName = "Manish Pareek", parentPhone = "9829010101", parentPin = "3344",
                membershipPlan = "Half-Yearly", planFee = 8000, paidAmount = 8000,
                startDate = DateUtils.offsetDaysIso(-60), expiryDate = DateUtils.offsetDaysIso(120),
                status = "ACTIVE",
                dob = DateUtils.dobOffsetYearsIso(4, 21), bloodGroup = "A+", allergies = "Egg Allergy",
                emergencyContact = "9829010999", authorizedGuardian = "Mr. Manish Pareek (Dad)"
            ),
            StudentEntity(
                id = 11, name = "Ishaan Khandelwal", ageYears = "4.4 yrs", branchId = 3, batch = "LKG",
                parentName = "Swati Khandelwal", parentPhone = "9829020202", parentPin = "4455",
                membershipPlan = "Quarterly", planFee = 4200, paidAmount = 4200,
                startDate = DateUtils.offsetDaysIso(-84), expiryDate = DateUtils.offsetDaysIso(6),
                status = "EXPIRING_SOON",
                dob = DateUtils.dobOffsetYearsIso(4, 30), bloodGroup = "AB+", allergies = "None",
                emergencyContact = "9829020999", authorizedGuardian = "Mrs. Swati Khandelwal (Mom)"
            ),
            StudentEntity(
                id = 12, name = "Sara Bansal", ageYears = "5.2 yrs", branchId = 3, batch = "UKG",
                parentName = "Gaurav Bansal", parentPhone = "9829030303", parentPin = "5566",
                membershipPlan = "Annual", planFee = 15000, paidAmount = 10000,
                startDate = DateUtils.offsetDaysIso(-100), expiryDate = DateUtils.offsetDaysIso(265),
                status = "DUE",
                dob = DateUtils.dobOffsetYearsIso(5, 3), bloodGroup = "O-", allergies = "None",
                emergencyContact = "9829030999", authorizedGuardian = "Mr. Gaurav Bansal (Dad)"
            )
        )
        dao.insertStudents(students)

        val payments = listOf(
            FeePaymentEntity(1, "LB-2026-1001", 1, "Aarav Sharma", 1, 4200, "UPI", DateUtils.offsetDaysIso(-45), "Quarterly", "Q3 Tuition Paid via PhonePe"),
            FeePaymentEntity(2, "LB-2026-1002", 2, "Ananya Verma", 1, 500, "Cash", DateUtils.offsetDaysIso(-24), "Monthly", "Partial Admission Payment"),
            FeePaymentEntity(3, "LB-2026-1003", 3, "Vivaan Gupta", 1, 8000, "Bank Transfer", DateUtils.offsetDaysIso(-30), "Half-Yearly", "Term 1 Full Fee"),
            FeePaymentEntity(4, "LB-2026-1004", 4, "Myra Joshi", 1, 12000, "UPI", DateUtils.offsetDaysIso(-20), "Annual", "Installment 1 & 2"),
            FeePaymentEntity(5, "LB-2026-1005", 5, "Reyansh Agarwal", 2, 4200, "UPI", DateUtils.offsetDaysIso(-20), "Quarterly", "Quarterly Plan Paid"),
            FeePaymentEntity(6, "LB-2026-1006", 6, "Diya Rathore", 2, 1499, "Cash", DateUtils.offsetDaysIso(-26), "Monthly", "Monthly Tuition Fee"),
            FeePaymentEntity(7, "LB-2026-1007", 8, "Ira Meena", 2, 15000, "Bank Transfer", DateUtils.offsetDaysIso(-15), "Annual", "Annual Package Full"),
            FeePaymentEntity(8, "LB-2026-1008", 10, "Kavya Pareek", 3, 8000, "UPI", DateUtils.offsetDaysIso(-10), "Half-Yearly", "Half-Yearly Tuition Paid")
        )
        dao.insertPayments(payments)

        // Seed 6 days of attendance up to today
        val attendanceRecords = mutableListOf<AttendanceEntity>()
        for (dayOffset in -5..0) {
            val dateIso = DateUtils.offsetDaysIso(dayOffset)
            students.forEachIndexed { idx, student ->
                val status = when {
                    dayOffset == 0 && (idx == 6 || idx == 11) -> "ABSENT"
                    dayOffset == 0 && idx == 2 -> "LEAVE"
                    (idx + dayOffset * -1) % 7 == 0 -> "ABSENT"
                    (idx + dayOffset * -1) % 11 == 0 -> "LEAVE"
                    else -> "PRESENT"
                }
                attendanceRecords.add(
                    AttendanceEntity(
                        id = "${student.id}_$dateIso",
                        studentId = student.id,
                        branchId = student.branchId,
                        batch = student.batch,
                        date = dateIso,
                        status = status
                    )
                )
            }
        }
        dao.upsertAttendanceList(attendanceRecords)

        val activities = listOf(
            ActivityPostEntity(
                id = 1, branchId = 1, batch = "Nursery", category = "Rhymes",
                title = "Twinkle Twinkle & Hindi Balgeet Circle",
                description = "Children sang action rhymes with musical shakers and practiced counting stars up to 10.",
                postedBy = "Ms. Shalini Tiwari", date = DateUtils.todayIso(), timeLabel = "10:15 AM"
            ),
            ActivityPostEntity(
                id = 2, branchId = 1, batch = "Playgroup", category = "Motor Skills",
                title = "Rainbow Clay & Bead Sorting Fun",
                description = "Sensory play with non-toxic colorful playdough and jumbo wooden beads to strengthen finger grip.",
                postedBy = "Ms. Nisha Jain", date = DateUtils.todayIso(), timeLabel = "11:00 AM"
            ),
            ActivityPostEntity(
                id = 3, branchId = 1, batch = "Nursery", category = "Meal & Nap",
                title = "Fruit Break & Happy Tiffin Time",
                description = "All children finished their fruit bowl and paratha tiffin cheerfully. Handwash song practiced before meals.",
                postedBy = "Ms. Shalini Tiwari", date = DateUtils.todayIso(), timeLabel = "12:10 PM"
            ),
            ActivityPostEntity(
                id = 4, branchId = 2, batch = "Nursery", category = "Drawing",
                title = "Thumb-Print Peacock & Sunflower Art",
                description = "Kids dipped thumbs in washable watercolors to create bright peacocks and sunflowers.",
                postedBy = "Ms. Ritika Sen", date = DateUtils.todayIso(), timeLabel = "10:45 AM"
            ),
            ActivityPostEntity(
                id = 5, branchId = 2, batch = "LKG", category = "Homework",
                title = "Phonics Sound 'B' & 'C' Picture Hunt",
                description = "Please help your child circle 3 objects at home starting with 'B' and 'C' in their phonics workbook page 14.",
                postedBy = "Ms. Anjali Mathur", date = DateUtils.offsetDaysIso(-1), timeLabel = "01:00 PM"
            ),
            ActivityPostEntity(
                id = 6, branchId = 3, batch = "Playgroup", category = "Motor Skills",
                title = "Outdoor Balance Beam & Ball Toss",
                description = "Morning sunshine gross motor games on soft turf mat with foam balls and hoop jumps.",
                postedBy = "Ms. Garima Saxena", date = DateUtils.todayIso(), timeLabel = "09:40 AM"
            )
        )
        dao.insertActivities(activities)

        val teachers = listOf(
            TeacherEntity(1, "Ms. Shalini Tiwari", 1, "Nursery", "Lead Preschool Teacher", "9829110011", "shalini@littlebloom.in", "teach123", "PRESENT"),
            TeacherEntity(2, "Ms. Nisha Jain", 1, "Playgroup", "Montessori Educator", "9829110022", "nisha@littlebloom.in", "teach123", "PRESENT"),
            TeacherEntity(3, "Ms. Ritika Sen", 2, "Nursery", "Art & Activity Coordinator", "9829110033", "ritika@littlebloom.in", "teach123", "PRESENT"),
            TeacherEntity(4, "Ms. Anjali Mathur", 2, "LKG", "Senior Kindergarten Teacher", "9829110044", "anjali@littlebloom.in", "teach123", "HALF_DAY"),
            TeacherEntity(5, "Ms. Garima Saxena", 3, "Playgroup", "Branch Coordinator & Teacher", "9829110055", "garima@littlebloom.in", "teach123", "PRESENT")
        )
        dao.insertTeachers(teachers)

        val inquiries = listOf(
            InquiryEntity(1, "Vihaan Malhotra", "2.6 yrs", "Rohit Malhotra", "9829551122", 1, "Playgroup", DateUtils.offsetDaysIso(1), "NEW", "Interested in morning batch & transport."),
            InquiryEntity(2, "Pihu Soni", "3.4 yrs", "Komal Soni", "9829552233", 2, "Nursery", DateUtils.todayIso(), "VISITED", "Visited Vaishali campus, loved play area."),
            InquiryEntity(3, "Arjun Kothari", "4.1 yrs", "Nitin Kothari", "9829553344", 3, "LKG", DateUtils.offsetDaysIso(2), "NEW", "Requested Annual Plan fee brochure."),
            InquiryEntity(4, "Kiara Bhatia", "3.2 yrs", "Simran Bhatia", "9829554455", 1, "Nursery", DateUtils.offsetDaysIso(-1), "VISITED", "Will confirm admission this weekend."),
            InquiryEntity(5, "Devansh Yadav", "2.9 yrs", "Harish Yadav", "9829555566", 2, "Playgroup", DateUtils.offsetDaysIso(-4), "CONVERTED", "Enrolled into Quarterly plan.")
        )
        dao.insertInquiries(inquiries)

        val notices = listOf(
            NoticeEntity(
                id = 1, branchId = null,
                title = "Annual Sunshine Carnival & Fancy Dress Day",
                message = "Parents are warmly invited to join our joyful Sunshine Carnival with games, puppet show, and fancy dress parade.",
                eventDate = DateUtils.offsetDaysIso(7), category = "Event", postedDate = DateUtils.todayIso()
            ),
            NoticeEntity(
                id = 2, branchId = 1,
                title = "Parent-Teacher Meet (PTM) - Main Branch",
                message = "One-on-one developmental portfolio review with batch teachers between 9:30 AM and 12:30 PM.",
                eventDate = DateUtils.offsetDaysIso(4), category = "PTM", postedDate = DateUtils.offsetDaysIso(-1)
            ),
            NoticeEntity(
                id = 3, branchId = null,
                title = "Yellow Color Day Celebration",
                message = "Please dress your little one in bright yellow attire and send one yellow fruit or snack in tiffin!",
                eventDate = DateUtils.offsetDaysIso(2), category = "Circular", postedDate = DateUtils.todayIso()
            ),
            NoticeEntity(
                id = 4, branchId = 2,
                title = "Winter Timings Update - Vaishali Nagar",
                message = "From Monday onwards, Playgroup and Nursery classes will start at 9:30 AM instead of 9:00 AM.",
                eventDate = DateUtils.offsetDaysIso(3), category = "Circular", postedDate = DateUtils.offsetDaysIso(-2)
            )
        )
        dao.insertNotices(notices)

        val reminderLogs = listOf(
            ReminderLogEntity(
                id = 1, studentId = 2, studentName = "Ananya Verma", parentPhone = "9829022334",
                language = "EN",
                message = "Namaste Neha Verma ji, gentle reminder from Little Bloom Play Schools for Ananya Verma. Pending fee: ₹999.",
                sentAt = DateUtils.offsetDaysIso(-2) + " • 10:30 AM"
            ),
            ReminderLogEntity(
                id = 2, studentId = 6, studentName = "Diya Rathore", parentPhone = "9829066778",
                language = "HI",
                message = "नमस्ते Vikram Rathore जी, Little Bloom Play Schools (Vaishali Nagar Branch) से Diya Rathore की सदस्यता नवीनीकरण सूचना।",
                sentAt = DateUtils.offsetDaysIso(-1) + " • 04:15 PM"
            )
        )
        dao.insertReminderLogs(reminderLogs)

        val callbacks = listOf(
            CallbackRequestEntity(
                id = 1, studentId = 3, studentName = "Vivaan Gupta", branchId = 1,
                parentName = "Sandeep Gupta", parentPhone = "9829033445",
                requestType = "Renewal Request",
                note = "Would like to upgrade to Annual Plan on renewal.",
                createdAt = DateUtils.nowTimestampLabel(),
                isResolved = false
            )
        )
        dao.insertCallbackRequests(callbacks)

        // Seed Daily Care Logs & Safety Pickup OTPs for today
        val today = DateUtils.todayIso()
        val careLogs = listOf(
            DailyCareLogEntity(
                id = "1_$today", studentId = 1, branchId = 1, batch = "Nursery", date = today,
                mealStatus = "FULL", napStatus = "SLEPT_WELL", mood = "HAPPY",
                checkInTime = "09:12 AM", checkOutTime = "", pickedUpBy = "",
                pickupOtp = "4821", notes = "Finished apple & paratha tiffin cheerfully!"
            ),
            DailyCareLogEntity(
                id = "2_$today", studentId = 2, branchId = 1, batch = "Playgroup", date = today,
                mealStatus = "HALF", napStatus = "SHORT_NAP", mood = "PLAYFUL",
                checkInTime = "09:20 AM", checkOutTime = "", pickedUpBy = "",
                pickupOtp = "7394", notes = "Enjoyed rainbow clay & bead sorting."
            ),
            DailyCareLogEntity(
                id = "5_$today", studentId = 5, branchId = 2, batch = "Playgroup", date = today,
                mealStatus = "FULL", napStatus = "SLEPT_WELL", mood = "HAPPY",
                checkInTime = "09:05 AM", checkOutTime = "12:30 PM", pickedUpBy = "Mrs. Priya Agarwal (Mom)",
                pickupOtp = "6152", notes = "Very active during rhyme circle."
            )
        )
        dao.upsertDailyCareLogs(careLogs)

        // Seed School Expenses & Staff Salaries
        val expenses = listOf(
            ExpenseEntity(1, 1, "Staff Salary - Nursery & Playgroup", "Salary", 18000, DateUtils.offsetDaysIso(-5), "Ms. Shalini & Ms. Nisha", "Bank Transfer", "Monthly payroll"),
            ExpenseEntity(2, 1, "Monthly Campus Rent", "Rent", 12000, DateUtils.offsetDaysIso(-12), "Jaipur Properties", "Bank Transfer", "C-Scheme campus"),
            ExpenseEntity(3, 1, "Fruits, Milk & Craft Supplies", "Snacks", 2400, DateUtils.offsetDaysIso(-2), "Fresh Mart", "UPI", "Weekly pantry & colors"),
            ExpenseEntity(4, 2, "Staff Salary - Vaishali Campus", "Salary", 15000, DateUtils.offsetDaysIso(-4), "Ms. Ritika & Ms. Anjali", "Bank Transfer", "Monthly payroll"),
            ExpenseEntity(5, 2, "Art Stationery & Storybooks", "Stationery", 1850, DateUtils.offsetDaysIso(-3), "KidsWorld Depot", "Cash", "Activity kits"),
            ExpenseEntity(6, 3, "Electricity & Water Utility", "Utilities", 3100, DateUtils.offsetDaysIso(-6), "JVVNL", "UPI", "Monthly utility bill")
        )
        dao.insertExpenses(expenses)

        // Seed Sample Pending UPI Payment Verification Request
        val upiRequests = listOf(
            UpiPaymentRequestEntity(
                id = 1, studentId = 2, studentName = "Ananya Verma", branchId = 1,
                amount = 999, utrNumber = "435412890123",
                submittedAt = DateUtils.nowTimestampLabel(),
                status = "PENDING", note = "Paid balance fee via PhonePe"
            ),
            UpiPaymentRequestEntity(
                id = 2, studentId = 7, studentName = "Kabir Choudhary", branchId = 2,
                amount = 2000, utrNumber = "435498761234",
                submittedAt = DateUtils.nowTimestampLabel(),
                status = "PENDING", note = "Remaining Quarterly fee paid via GPay"
            )
        )
        dao.insertUpiRequests(upiRequests)
    }
}
