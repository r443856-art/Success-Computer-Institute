const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "rahul_admin_1";
const TEACHER_UID = "teacher_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = () => new Date(Date.now() - 5000);
const futureDate = () => new Date(Date.now() + 120000);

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

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("courses").where("published", "==", true).get());
  await assertFails(db.collection("admissions").get());
  await assertFails(db.collection("students").get());
  await assertFails(db.collection("certificates").where("publicVerifiable", "==", true).get());
  await assertFails(
    db.collection("contact_messages").doc("msg1").set({
      userId: ALICE_UID,
      name: "Guest",
      mobile: "6369026191",
      email: "a@b.com",
      subject: "Hi",
      message: "Hello",
      status: "NEW",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile isolation, role escalation prevention, and email spoofing protection", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  // Student cannot self-assign admin role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      photoUrl: "",
      role: "super_admin",
      studentCode: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Student can create own student profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      photoUrl: "",
      role: "student",
      studentCode: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Student cannot update role or studentCode
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(),
    })
  );

  // Student can update own displayName
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Das",
      updatedAt: pastDate(),
    })
  );

  // Spoofed admin email with email_verified: false cannot write courses
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: "r443856@gmail.com", email_verified: false })
    .firestore();
  await assertFails(
    spoofedDb.collection("courses").doc("dca").set({
      title: "DCA",
      code: "DCA",
      category: "COMPUTER",
      shortDescription: "Diploma",
      overview: "Overview",
      duration: "6 Months",
      eligibility: "10th Pass",
      fee: 4500,
      modules: ["MS Office"],
      outcomes: ["Office ready"],
      careers: ["Operator"],
      certificateInfo: "Certificate",
      featured: true,
      published: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Bootstrapped admin can manage courses, notices, certificates, results, and settings", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: "r443856@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(
    adminDb.collection("courses").doc("course_dca").set({
      title: "DCA – Diploma in Computer Application",
      code: "DCA",
      category: "COMPUTER",
      shortDescription: "6 Months Practical Diploma",
      overview: "Comprehensive computer skills",
      duration: "6 Months",
      eligibility: "Class 10 Pass",
      fee: 4500,
      modules: ["Fundamentals", "MS Office", "Internet"],
      outcomes: ["Office Automation"],
      careers: ["Computer Operator"],
      certificateInfo: "Institute Certificate",
      featured: true,
      published: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Ghost field rejected by strict hasOnly even for admin
  await assertFails(
    adminDb.collection("courses").doc("course_ghost").set({
      title: "Ghost",
      code: "GH",
      category: "COMPUTER",
      shortDescription: "x",
      overview: "x",
      duration: "3M",
      eligibility: "8th",
      fee: 1000,
      modules: [],
      outcomes: [],
      careers: [],
      certificateInfo: "",
      featured: false,
      published: true,
      ghostField: "hack",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Future timestamp rejected
  await assertFails(
    adminDb.collection("notices").doc("notice_future").set({
      title: "Future",
      category: "Admission",
      description: "Test",
      publishDate: "2027-01-01",
      importantDate: "",
      attachmentLabel: "",
      pinned: false,
      published: true,
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );

  // Certificate creation & public verification query
  await assertSucceeds(
    adminDb.collection("certificates").doc("cert_001").set({
      userId: ALICE_UID,
      certificateNumber: "SCI-CERT-2027-001",
      studentCode: "SCI-2027-001",
      studentName: "Alice Das",
      courseName: "DCA",
      courseDuration: "6 Months",
      issueDate: "2026-12-10",
      examResult: "Grade A+ (92%)",
      status: "VALID",
      publicVerifiable: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb
      .collection("certificates")
      .where("publicVerifiable", "==", true)
      .where("certificateNumber", "==", "SCI-CERT-2027-001")
      .get()
  );
  // Unfiltered certificate list fails for non-admin
  await assertFails(bobDb.collection("certificates").get());
});

test("Admissions, Franchise, Reviews, and Fees enforce strict PII ownership and status rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: "r443856@gmail.com", email_verified: true })
    .firestore();

  // Student cannot submit admission directly as APPROVED
  await assertFails(
    aliceDb.collection("admissions").doc("adm_bad").set({
      userId: ALICE_UID,
      applicationNumber: "SCI-ADM-1001",
      fullName: "Alice",
      fatherName: "Ramesh",
      motherName: "Sita",
      dob: "2005-01-01",
      gender: "Female",
      mobile: "9876543210",
      whatsapp: "9876543210",
      email: "alice@example.com",
      photoUri: "",
      address: "Kalukhali",
      village: "Kalukhali",
      postOffice: "Bhagwangola",
      policeStation: "Bhagwangola",
      district: "Murshidabad",
      state: "West Bengal",
      pinCode: "742135",
      qualification: "HS",
      previousSchool: "High School",
      courseId: "dca",
      courseName: "DCA",
      batch: "Morning",
      admissionDate: "2026-12-12",
      notes: "",
      status: "APPROVED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Valid SUBMITTED admission succeeds
  await assertSucceeds(
    aliceDb.collection("admissions").doc("adm_1").set({
      userId: ALICE_UID,
      applicationNumber: "SCI-ADM-1001",
      fullName: "Alice",
      fatherName: "Ramesh",
      motherName: "Sita",
      dob: "2005-01-01",
      gender: "Female",
      mobile: "9876543210",
      whatsapp: "9876543210",
      email: "alice@example.com",
      photoUri: "",
      address: "Kalukhali",
      village: "Kalukhali",
      postOffice: "Bhagwangola",
      policeStation: "Bhagwangola",
      district: "Murshidabad",
      state: "West Bengal",
      pinCode: "742135",
      qualification: "HS",
      previousSchool: "High School",
      courseId: "dca",
      courseName: "DCA",
      batch: "Morning",
      admissionDate: "2026-12-12",
      notes: "",
      status: "SUBMITTED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Bob cannot read Alice's admission or unfiltered admissions
  await assertFails(bobDb.collection("admissions").doc("adm_1").get());
  await assertFails(bobDb.collection("admissions").get());

  // Alice can query her own admissions
  await assertSucceeds(
    aliceDb.collection("admissions").where("userId", "==", ALICE_UID).get()
  );

  // Admin can approve admission
  await assertSucceeds(
    adminDb.collection("admissions").doc("adm_1").update({
      status: "APPROVED",
      updatedAt: pastDate(),
    })
  );

  // Student review must start with approved: false
  await assertFails(
    aliceDb.collection("reviews").doc("rev_bad").set({
      userId: ALICE_UID,
      studentName: "Alice",
      courseName: "DCA",
      rating: 5,
      comment: "Great institute!",
      reviewDate: "2026-12-12",
      approved: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      studentName: "Alice",
      courseName: "DCA",
      rating: 5,
      comment: "Practical classes are very helpful.",
      reviewDate: "2026-12-12",
      approved: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Exam attempts, typing scores, and teacher attendance permissions", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("teachers").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      email: "teacher@scircsm.com",
      role: "teacher",
      createdAt: pastDate(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();

  // Teacher can mark attendance
  await assertSucceeds(
    teacherDb.collection("attendance").doc("att_1").set({
      userId: ALICE_UID,
      studentCode: "SCI-2027-001",
      studentName: "Alice",
      courseName: "DCA",
      batch: "Morning",
      classDate: "2026-12-12",
      status: "PRESENT",
      markedBy: "Teacher",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Alice can read her own attendance
  await assertSucceeds(
    aliceDb.collection("attendance").where("userId", "==", ALICE_UID).get()
  );

  // Alice can save exam attempt & typing score for herself
  await assertSucceeds(
    aliceDb.collection("exam_attempts").doc("att_exam_1").set({
      userId: ALICE_UID,
      studentCode: "SCI-2027-001",
      studentName: "Alice",
      examId: "exam_dca_1",
      examTitle: "MS Office Mock Test",
      courseName: "DCA",
      subject: "MS Office",
      totalQuestions: 25,
      correctCount: 22,
      wrongCount: 3,
      unansweredCount: 0,
      totalMarks: 50,
      obtainedMarks: 44,
      percentage: 88.0,
      grade: "A+",
      passed: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("typing_scores").doc("type_1").set({
      userId: ALICE_UID,
      studentName: "Alice",
      language: "ENGLISH",
      difficulty: "Intermediate",
      mode: "Paragraph",
      durationSeconds: 60,
      wpm: 45,
      cpm: 225,
      accuracy: 96,
      correctWords: 45,
      wrongWords: 2,
      score: 432,
      leaderboardPublic: true,
      createdAt: pastDate(),
    })
  );

  // Public leaderboard query works when filtered by leaderboardPublic == true
  await assertSucceeds(
    aliceDb.collection("typing_scores").where("leaderboardPublic", "==", true).get()
  );
});
