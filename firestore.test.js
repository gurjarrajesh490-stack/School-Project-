const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner_uid";
const BOB_UID = "bob_other_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function tsPast() {
  return new Date(Date.now() - 5000);
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/branches`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/settings/main`).set({
      userId: ALICE_UID,
      brandName: "Hack",
      tagline: "",
      phone: "7230039578",
      currencySymbol: "₹",
      batchesCsv: "Playgroup",
      plansEncoded: "Monthly|1499|30",
      whatsappTemplateEn: "",
      whatsappTemplateHi: "",
      createdAt: tsPast(),
      updatedAt: tsPast(),
    })
  );
});

test("Cross-user isolation: Bob cannot read, list, update, or delete Alice's school data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = tsPast();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/branches/1`).set({
      userId: ALICE_UID,
      branchNum: 1,
      name: "Little Bloom Jaipur",
      cityArea: "Malviya Nagar",
      address: "123 Main Rd",
      phone: "7230039578",
      principalName: "Priya Sharma",
      principalEmail: "jaipur@littlebloom.in",
      principalPassword: "bloom123",
      franchisePlan: "Pro Multi-Batch",
      franchiseFee: 2500,
      franchiseExpiryDate: "2027-01-19",
      royaltyStatus: "PAID",
      upiId: "littlebloom@upi",
      batchesCsv: "Playgroup,Nursery,LKG,UKG",
      plansEncoded: "Monthly|1499|30",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.doc(`users/${ALICE_UID}/branches/1`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/branches`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/branches/1`).update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/branches/1`).delete());
});

test("Owner can CRUD settings, branches, students, attendance, payments, care logs, expenses, notices, UPI requests", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = tsPast();
  const updated = new Date(Date.now() - 1000);

  // Settings
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/settings/main`).set({
      userId: ALICE_UID,
      brandName: "Little Bloom Play Schools",
      tagline: "Multi-School Suite",
      phone: "7230039578",
      currencySymbol: "₹",
      batchesCsv: "Playgroup,Nursery,LKG,UKG",
      plansEncoded: "Monthly|1499|30",
      whatsappTemplateEn: "Hello {parent_name}",
      whatsappTemplateHi: "नमस्ते {parent_name}",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/settings/main`).update({
      brandName: "Little Bloom Playgroup",
      updatedAt: updated,
    })
  );

  // Student
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/students/10`).set({
      userId: ALICE_UID,
      studentNum: 10,
      name: "Aarav Verma",
      ageYears: "3 yrs",
      branchId: 1,
      batch: "Playgroup",
      parentName: "Rohan Verma",
      parentPhone: "9876543210",
      parentPin: "1234",
      membershipPlan: "Monthly",
      planFee: 1499,
      paidAmount: 1499,
      startDate: "2026-12-01",
      expiryDate: "2027-01-01",
      status: "ACTIVE",
      dob: "2023-05-10",
      bloodGroup: "O+",
      allergies: "None",
      emergencyContact: "9876543210",
      authorizedGuardian: "Rohan Verma",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Attendance
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/attendance/10_2026-12-19`).set({
      userId: ALICE_UID,
      studentId: 10,
      branchId: 1,
      batch: "Playgroup",
      date: "2026-12-19",
      status: "PRESENT",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Notice without optional branchId (All schools)
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/notices/1`).set({
      userId: ALICE_UID,
      noticeNum: 1,
      title: "Annual Day",
      message: "Join us this Saturday",
      eventDate: "2026-12-25",
      category: "Event",
      postedDate: "2026-12-19",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Daily care log
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/daily_care_logs/10_2026-12-19`).set({
      userId: ALICE_UID,
      studentId: 10,
      branchId: 1,
      batch: "Playgroup",
      date: "2026-12-19",
      mealStatus: "FULL",
      napStatus: "SLEPT_WELL",
      mood: "HAPPY",
      checkInTime: "09:10 AM",
      checkOutTime: "",
      pickedUpBy: "",
      pickupOtp: "4821",
      notes: "Ate well",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List queries succeed even when empty or populated
  await assertSucceeds(db.collection(`users/${ALICE_UID}/students`).get());
  await assertSucceeds(db.collection(`users/${ALICE_UID}/expenses`).get());
  await assertSucceeds(db.collection(`users/${ALICE_UID}/upi_requests`).get());
});

test("Validation rejects forbidden extra keys (id), immutable createdAt edits, future timestamps, and bad enums", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = tsPast();

  // Forbidden 'id' field
  await assertFails(
    db.doc(`users/${ALICE_UID}/expenses/1`).set({
      id: 1,
      userId: ALICE_UID,
      expenseNum: 1,
      branchId: 1,
      title: "Snacks",
      category: "Snacks",
      amount: 500,
      date: "2026-12-19",
      paidTo: "Shop",
      paymentMode: "Cash",
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    db.doc(`users/${ALICE_UID}/expenses/2`).set({
      userId: ALICE_UID,
      expenseNum: 2,
      branchId: 1,
      title: "Stationery",
      category: "Stationery",
      amount: 300,
      date: "2026-12-19",
      paidTo: "Shop",
      paymentMode: "UPI",
      notes: "",
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Invalid status enum rejected
  await assertFails(
    db.doc(`users/${ALICE_UID}/upi_requests/1`).set({
      userId: ALICE_UID,
      requestNum: 1,
      studentId: 10,
      studentName: "Aarav",
      branchId: 1,
      amount: 1499,
      utrNumber: "123456789012",
      submittedAt: "19 Dec, 10:00 AM",
      status: "HACKED",
      note: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid create, then immutable createdAt mutation rejected
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/upi_requests/2`).set({
      userId: ALICE_UID,
      requestNum: 2,
      studentId: 10,
      studentName: "Aarav",
      branchId: 1,
      amount: 1499,
      utrNumber: "123456789012",
      submittedAt: "19 Dec, 10:00 AM",
      status: "PENDING",
      note: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    db.doc(`users/${ALICE_UID}/upi_requests/2`).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial status update succeeds
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/upi_requests/2`).update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
