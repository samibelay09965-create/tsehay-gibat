const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_alice";
const OTHER_UID = "student_bob";
const ADMIN_UID = "admin_sami";
const ADMIN_EMAIL = "samibelay09965@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

const pastDate = () => new Date(Date.now() - 2000);

function validStudentProfile(uid, email = "alice@example.com") {
  return {
    userId: uid,
    fullName: "Alice Abebe",
    email,
    phone: "+251911000000",
    educationLevel: "primary",
    grade: 7,
    gender: "female",
    age: 13,
    role: "student",
    twoFactorEnabled: false,
    preferredLanguage: "am",
    onboardingComplete: true,
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauthDb.collection("textbooks").where("published", "==", true).get());
  await assertFails(unauthDb.collection("announcements").where("published", "==", true).get());
  await assertFails(unauthDb.collection("reports").where("userId", "==", STUDENT_UID).get());
});

test("User profile isolation and anti-privilege escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Student creates own profile with student role
  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_UID).set(validStudentProfile(STUDENT_UID)));

  // Student cannot self-assign admin role
  await assertFails(
    bobDb.collection("users").doc(OTHER_UID).set({
      ...validStudentProfile(OTHER_UID, "bob@example.com"),
      role: "admin",
    })
  );

  // Spoofed unverified admin email cannot escalate or list users
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofDb.collection("users").get());

  // Cross-user PII read denied
  await assertFails(bobDb.collection("users").doc(STUDENT_UID).get());

  // Student updates allowed fields only
  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_UID).update({
      twoFactorEnabled: true,
      grade: 8,
      updatedAt: pastDate(),
    })
  );

  // Student cannot mutate role or createdAt
  await assertFails(
    aliceDb.collection("users").doc(STUDENT_UID).update({
      role: "admin",
      updatedAt: pastDate(),
    })
  );

  // Admin can list all users
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(adminDb.collection("users").get());
});

test("Study schedules and activities are strictly user-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_UID).collection("schedules").doc("sched_1").set({
      userId: STUDENT_UID,
      subject: "አማርኛ",
      startTime: "16:00",
      endTime: "17:00",
      hour: 16,
      minute: 0,
      enabled: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_UID).collection("schedules").get());
  await assertFails(bobDb.collection("users").doc(STUDENT_UID).collection("schedules").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_UID).collection("activities").doc("act_1").set({
      userId: STUDENT_UID,
      category: "study",
      title: "Amharic study session",
      detail: "Scheduled for 16:00",
      createdAt: pastDate(),
    })
  );
  await assertFails(bobDb.collection("users").doc(STUDENT_UID).collection("activities").get());
});

test("Textbooks and announcements: admin write, student filtered read", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  const bookPayload = {
    title: "አማርኛ 7ኛ ክፍል",
    subject: "አማርኛ",
    educationLevel: "primary",
    grade: 7,
    description: "Official Grade 7 Amharic textbook",
    contentSummary: "Chapter 1: ንባብ እና መረዳት",
    chapterCount: 8,
    fileSizeKb: 2400,
    accentColorHex: "#1B3E37",
    uploadedBy: ADMIN_UID,
    published: true,
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };

  await assertFails(aliceDb.collection("textbooks").doc("book_am_7").set(bookPayload));
  await assertSucceeds(adminDb.collection("textbooks").doc("book_am_7").set(bookPayload));
  await assertSucceeds(aliceDb.collection("textbooks").where("published", "==", true).get());
  await assertFails(aliceDb.collection("textbooks").get());

  const annPayload = {
    title: "Welcome to Tsehay Gibat",
    body: "Enable 2FA for extra security.",
    category: "security",
    authorName: "School Admin",
    authorId: ADMIN_UID,
    published: true,
    createdAt: pastDate(),
  };
  await assertFails(aliceDb.collection("announcements").doc("ann_1").set(annPayload));
  await assertSucceeds(adminDb.collection("announcements").doc("ann_1").set(annPayload));
  await assertSucceeds(aliceDb.collection("announcements").where("published", "==", true).get());
});

test("Reports: students create open reports and read own; admin resolves", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      userId: STUDENT_UID,
      reporterName: "Alice Abebe",
      category: "bug",
      subject: "Alarm timing",
      message: "Notification arrived late",
      status: "open",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(aliceDb.collection("reports").where("userId", "==", STUDENT_UID).get());
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertFails(aliceDb.collection("reports").doc("rep_1").update({ status: "resolved", updatedAt: pastDate() }));
  await assertSucceeds(adminDb.collection("reports").doc("rep_1").update({ status: "resolved", adminNote: "Fixed!", updatedAt: pastDate() }));
});

test("Chat rooms and messages: public groups joinable, private isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const carolDb = testEnv.authenticatedContext("student_carol").firestore();

  // Public group
  await assertSucceeds(
    aliceDb.collection("chatRooms").doc("grp_7").set({
      name: "Grade 7 Study Group",
      roomType: "group",
      visibility: "public",
      description: "Help each other study",
      creatorId: STUDENT_UID,
      creatorName: "Alice",
      memberUids: [STUDENT_UID],
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(bobDb.collection("chatRooms").where("visibility", "==", "public").get());
  await assertSucceeds(
    bobDb.collection("chatRooms").doc("grp_7").update({
      memberUids: [STUDENT_UID, OTHER_UID],
      updatedAt: pastDate(),
    })
  );

  // Private chat
  await assertSucceeds(
    aliceDb.collection("chatRooms").doc("dm_ab").set({
      name: "Alice & Bob",
      roomType: "private",
      visibility: "private",
      creatorId: STUDENT_UID,
      creatorName: "Alice",
      memberUids: [STUDENT_UID, OTHER_UID],
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(bobDb.collection("chatRooms").where("memberUids", "array-contains", OTHER_UID).get());
  await assertFails(carolDb.collection("chatRooms").doc("dm_ab").get());
});
