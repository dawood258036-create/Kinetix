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
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "dawood258036@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastTime = () => new Date(Date.now() - 5000);
const futureTime = () => new Date(Date.now() + 60000);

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

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("customExercises").where("published", "==", true).get());
  await assertFails(unauth.collection("errorLogs").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      age: 25,
      experienceLevel: "BEGINNER",
      workoutPreference: "HOME",
      availableEquipment: [],
      fitnessGoals: [],
      darkThemeOverride: "SYSTEM",
      restDaysPerWeek: 2,
      dailyWaterTargetMl: 2500,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("User profile: owner create, partial update, cross-user denial, and shadow field rejection", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      age: 24,
      experienceLevel: "BEGINNER",
      workoutPreference: "HOME",
      availableEquipment: ["Mat"],
      fitnessGoals: ["Build Consistency"],
      darkThemeOverride: "SYSTEM",
      restDaysPerWeek: 2,
      dailyWaterTargetMl: 2500,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Alice K",
      age: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and write
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Pwned", updatedAt: pastTime() }));

  // Reject ghost/role field injection
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      age: 22,
      experienceLevel: "BEGINNER",
      workoutPreference: "GYM",
      availableEquipment: [],
      fitnessGoals: [],
      darkThemeOverride: "DARK",
      restDaysPerWeek: 2,
      dailyWaterTargetMl: 2500,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: futureTime(),
    })
  );
});

test("User subcollections: workoutLogs, dailyMetrics, journalEntries, savedMeals ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTime();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("workoutLogs").doc("log_1").set({
      userId: ALICE_UID,
      workoutTitle: "Full Body Foundation",
      category: "HOME",
      dateKey: "2026-12-26",
      durationMinutes: 35,
      completedExercises: ["Bodyweight Squat", "Push-Up"],
      caloriesEstimate: 210,
      perceivedEffort: 6,
      notes: "Felt steady and controlled.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("dailyMetrics").doc("2026-12-26").set({
      dateKey: "2026-12-26",
      steps: 7800,
      waterMl: 2000,
      sleepHours: 7.5,
      activeMinutes: 40,
      restDay: false,
      moodScore: 4,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("dailyMetrics").doc("2026-12-26").get()
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("journalEntries").doc("j_1").set({
      userId: ALICE_UID,
      title: "First consistent week",
      body: "Completed 4 sessions with steady sleep.",
      dateKey: "2026-12-26",
      milestoneTag: "Consistency",
      bodyWeightKg: 68.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("savedMeals").doc("m_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-26",
      mealSlot: "LUNCH",
      mealName: "Dal Tadka & Roti",
      calories: 480,
      proteinG: 20.5,
      carbsG: 66.0,
      fatG: 12.0,
      fiberG: 11.0,
      dietType: "VEG",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject invalid ID field in raw map
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("savedMeals").doc("m_bad").set({
      id: "m_bad",
      userId: ALICE_UID,
      dateKey: "2026-12-26",
      mealSlot: "LUNCH",
      mealName: "Bad ID",
      calories: 200,
      proteinG: 10,
      carbsG: 20,
      fatG: 5,
      fiberG: 3,
      dietType: "VEG",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin catalog & email spoofing prevention", async () => {
  const spoofedAdmin = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const regularUser = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastTime();

  const exercisePayload = {
    name: "Incline Push-Up",
    environment: "HOME",
    muscleGroup: "Chest",
    difficulty: "BEGINNER",
    equipment: "Sturdy Bench",
    formSummary: "Elevated hands reduce resistance for clean pushing form.",
    steps: ["Place hands on bench", "Brace core", "Lower chest", "Press back up"],
    postureCues: ["Straight line head to heels"],
    breathing: "Inhale down, exhale up",
    commonMistakes: ["Sagging hips"],
    safetyNotes: ["Use a stable non-slip surface"],
    targetedMuscles: ["Pectorals", "Triceps", "Core"],
    beginnerModification: "Use a higher wall angle",
    animationType: "PUSH",
    minorSafe: true,
    published: true,
    createdBy: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unverified spoofed admin rejected
  await assertFails(
    spoofedAdmin.collection("customExercises").doc("ex_1").set({
      ...exercisePayload,
      createdBy: "spoof_1",
    })
  );

  // Regular user rejected on create
  await assertFails(
    regularUser.collection("customExercises").doc("ex_1").set({
      ...exercisePayload,
      createdBy: ALICE_UID,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(
    realAdmin.collection("customExercises").doc("ex_1").set(exercisePayload)
  );

  // Regular user filtered published query succeeds; unfiltered query fails
  await assertSucceeds(
    regularUser.collection("customExercises").where("published", "==", true).get()
  );
  await assertFails(
    regularUser.collection("customExercises").get()
  );

  // Admin can list errorLogs; regular user can only create own unresolved log
  await assertSucceeds(
    regularUser.collection("errorLogs").doc("err_1").set({
      userId: ALICE_UID,
      screen: "Nutrition",
      message: "Sample transient error",
      severity: "WARNING",
      resolved: false,
      createdAt: ts,
    })
  );
  await assertFails(regularUser.collection("errorLogs").get());
  await assertSucceeds(realAdmin.collection("errorLogs").get());
  await assertSucceeds(
    realAdmin.collection("errorLogs").doc("err_1").update({ resolved: true })
  );
});
