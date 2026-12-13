const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_geliyor_123";
const BOB_UID = "bob_geliyor_456";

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

test("Unauthenticated user: cannot read or write user profiles or fortunes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "ناشناس",
      dailyReminderEnabled: true,
      reminderHour: 9,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("fortunes").get()
  );
});

test("Authenticated owner: Kotlin UserProfile create and partial update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مریم گلیور",
      email: "maryam@example.com",
      dailyReminderEnabled: true,
      reminderHour: 9,
      reminderMinute: 0,
      fcmToken: "sample_fcm_token_xyz",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "مریم عزیز",
      dailyReminderEnabled: false,
      reminderHour: 20,
      reminderMinute: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & immutable createdAt update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: Kotlin FortuneRecord create, list, favorite toggle, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Mirror UserFortuneRepository.saveFortune payload (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("fortune_001")
      .set({
        userId: ALICE_UID,
        categoryId: "tarot",
        categoryTitle: "فال تاروت",
        mode: "interactive",
        question: "آینده مسیر شغلی من چگونه است؟",
        selectedCards: ["🌟 ستاره (امید و الهام)", "☀️ خورشید (شادی و درخشش)"],
        summary: "مسیر پیش رو سرشار از روشنایی و پیشرفت است.",
        individualReadings: "• کارت اول: امید و آرامش",
        favorite: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // List user-scoped subcollection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Partial update toggling favorite
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("fortune_001")
      .update({
        favorite: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Delete owned reading
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("fortune_001")
      .delete()
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice profile or fortunes", async () => {
  const now = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "آلیس",
      dailyReminderEnabled: true,
      reminderHour: 9,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("alice_fortune")
      .set({
        userId: ALICE_UID,
        categoryId: "hafez",
        categoryTitle: "فال حافظ",
        mode: "daily",
        question: "",
        selectedCards: ["📜 غزل بشارت"],
        summary: "یوسف گمگشته بازآید به کنعان غم مخور",
        individualReadings: "تفسیر غزل حافظ",
        favorite: true,
        createdAt: now,
        updatedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fortunes").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("alice_fortune")
      .update({ favorite: false, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("alice_fortune")
      .delete()
  );
});

test("Validation bounds: reject @DocumentId id field, invalid mode, future timestamps, and invalid reminder hour", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const future = new Date(Date.now() + 60000);

  // Reject `@DocumentId` `id` written inside document data
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("bad_id_doc")
      .set({
        id: "bad_id_doc",
        userId: ALICE_UID,
        categoryId: "tarot",
        categoryTitle: "فال تاروت",
        mode: "daily",
        question: "",
        selectedCards: ["🌟 ستاره"],
        summary: "پیام",
        individualReadings: "",
        favorite: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject invalid mode enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fortunes")
      .doc("bad_mode_doc")
      .set({
        userId: ALICE_UID,
        categoryId: "tarot",
        categoryTitle: "فال تاروت",
        mode: "hacked_mode",
        question: "",
        selectedCards: ["🌟 ستاره"],
        summary: "پیام",
        individualReadings: "",
        favorite: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "آلیس",
      dailyReminderEnabled: true,
      reminderHour: 9,
      reminderMinute: 0,
      createdAt: future,
      updatedAt: future,
    })
  );

  // Reject out-of-range hour (25)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "آلیس",
      dailyReminderEnabled: true,
      reminderHour: 25,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});
