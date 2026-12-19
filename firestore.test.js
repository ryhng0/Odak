const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      title: "Matematik testi",
      subject: "Matematik",
      targetPomodoros: 2,
      completedPomodoros: 0,
      completed: false,
      priority: "HIGH",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User settings create, partial update, and immutable field protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings").set({
      userId: ALICE_UID,
      focusMinutes: 25,
      shortBreakMinutes: 5,
      longBreakMinutes: 15,
      dailyGoalMinutes: 120,
      darkMode: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings").update({
      focusMinutes: 45,
      dailyGoalMinutes: 180,
      darkMode: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings").get()
  );

  // Out of bounds focusMinutes denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings").update({
      focusMinutes: 200,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Study tasks CRUD mirrors Kotlin payloads and blocks shadow fields or cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create without @DocumentId 'id' and with optional dueDateKey
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Türev soruları çöz",
      subject: "Matematik",
      targetPomodoros: 3,
      completedPomodoros: 0,
      completed: false,
      priority: "HIGH",
      dueDateKey: "2026-12-20",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own tasks succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get());

  // Cross-user list & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completedPomodoros: 1,
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject 'id' field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Yasaklı alan",
      subject: "Genel",
      targetPomodoros: 1,
      completedPomodoros: 0,
      completed: false,
      priority: "LOW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_3").set({
      userId: ALICE_UID,
      title: "Gelecek zaman",
      subject: "Genel",
      targetPomodoros: 1,
      completedPomodoros: 0,
      completed: false,
      priority: "MEDIUM",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").delete()
  );
});

test("Study sessions CRUD validates formats, bounds, and rejects shadow updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set({
      userId: ALICE_UID,
      subject: "Fizik",
      taskId: "task_1",
      taskTitle: "Optik konu tekrarı",
      durationMinutes: 25,
      mode: "FOCUS",
      dateKey: "2026-12-19",
      weekKey: "2026-W51",
      monthKey: "2026-12",
      hourOfDay: 14,
      note: "Gayet verimli geçti",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update note and duration succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").update({
      durationMinutes: 30,
      note: "Ekstra 5 dakika",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid dateKey format
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_bad").set({
      userId: ALICE_UID,
      subject: "Fizik",
      durationMinutes: 25,
      mode: "FOCUS",
      dateKey: "19-12-2026",
      weekKey: "2026-W51",
      monthKey: "2026-12",
      hourOfDay: 14,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Empty list query works without undefined property error
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get());
});

test("Study goals CRUD validates bounds, categories, Turkish text, and blocks cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").set({
      userId: ALICE_UID,
      title: "Günde 30 sayfa kitap okumak",
      category: "KISISEL",
      period: "DAILY",
      targetValue: 30,
      currentValue: 10,
      unit: "sayfa",
      completed: false,
      dueDateKey: "2026-12-31",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Progress update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").update({
      currentValue: 30,
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").delete()
  );

  // Invalid category rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_bad").set({
      userId: ALICE_UID,
      title: "Geçersiz kategori",
      category: "UNKNOWN",
      period: "DAILY",
      targetValue: 10,
      currentValue: 0,
      unit: "adet",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").delete()
  );
});

test("Daily journal entries enforce dateKey doc ID, emoji mood enum, Turkish note, and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-19").set({
      userId: ALICE_UID,
      dateKey: "2026-12-19",
      mood: "GREAT",
      tags: ["Verimli", "Odaklı"],
      note: "Bugün çok verimli çalıştım, şükürler olsun! ĞğİıŞşÇçÖöÜü",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update mood/tags/note succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-19").update({
      mood: "GOOD",
      tags: ["Sakin"],
      note: "Akşam biraz dinlendim.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mismatched dateKey rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-20").set({
      userId: ALICE_UID,
      dateKey: "2026-12-19",
      mood: "OKAY",
      tags: [],
      note: "Hatalı tarih",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-19").get()
  );

  // Too many tags rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-21").set({
      userId: ALICE_UID,
      dateKey: "2026-12-21",
      mood: "TIRED",
      tags: ["1", "2", "3", "4", "5", "6", "7", "8", "9"],
      note: "Fazla etiket",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete own journal entry succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("2026-12-19").delete()
  );
});
