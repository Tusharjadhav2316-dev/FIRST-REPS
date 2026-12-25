const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    uid,
    fullName: "Tushar Jadhav",
    email: "tushar@example.com",
    accountStatus: "ACTIVE",
    createdAt: past,
    updatedAt: past,
    onboardingCompleted: false,
    ...overrides,
  };
}

function validLegacyPhase2Payload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    uid,
    fullName: "Tushar Jadhav",
    email: "tushar@example.com",
    accountStatus: "ACTIVE",
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validProfilePayload(overrides = {}) {
  return {
    ageRange: "21–24",
    fitnessExperience: "Complete beginner",
    primaryGoal: "Build a consistent gym habit",
    workoutLocation: "College gym",
    weeklyAvailability: 3,
    preferredWorkoutDays: ["Tuesday", "Thursday", "Saturday"],
    workoutPreference: "Open to both",
    ...overrides,
  };
}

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

// --- Phase 2 regression tests ---

test("Unauthenticated user cannot read, list, create, or write users", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
});

test("Authenticated owner can create (Phase 2 or Phase 3 shape) and read own document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validLegacyPhase2Payload(BOB_UID))
  );
});

test("Authenticated user cannot list users collection (PII protection)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").get());
});

test("Authenticated user cannot read, create, or update another user's document or profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .set(validUserPayload(BOB_UID, { fullName: "Bob", email: "bob@example.com" }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      fullName: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: new Date(Date.now() - 1000),
      profile: validProfilePayload(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID))
  );
});

test("Authenticated owner can update fullName and updatedAt only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Tushar J.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Client cannot mutate uid, email, accountStatus, createdAt, or inject extra fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      uid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      email: "hijack@example.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      unexpectedField: "nope",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    testEnv
      .authenticatedContext("new_user_1")
      .firestore()
      .collection("users")
      .doc("new_user_1")
      .set(validUserPayload("new_user_1", { password: "secret", isAdmin: true }))
  );
});

test("Validation rejects empty fullName, future timestamps, mismatched uid, and deletes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(BOB_UID))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { fullName: "" }))
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserPayload(ALICE_UID, { accountStatus: "SUSPENDED" }))
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserPayload(ALICE_UID, { onboardingCompleted: true }))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Unspecified collections are denied by default", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("random_collection").doc("doc1").set({ x: 1 }));
});

// --- Phase 3 onboarding & profile security tests ---

test("Owner can complete onboarding on both Phase 3 and legacy Phase 2 documents", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const completedAt = new Date(Date.now() - 2000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validLegacyPhase2Payload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Tushar Jadhav",
      onboardingCompleted: true,
      onboardingCompletedAt: completedAt,
      profile: validProfilePayload(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  const snap = await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  if (!snap.data().onboardingCompleted) {
    throw new Error("Expected onboardingCompleted to be true");
  }
});

test("Owner can edit profile and fullName after onboarding while keeping immutable fields intact", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const completedAt = new Date(Date.now() - 4000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Tushar Jadhav",
      onboardingCompleted: true,
      onboardingCompletedAt: completedAt,
      profile: validProfilePayload(),
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Edit profile (leaves onboardingCompletedAt untouched)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Tushar Updated",
      profile: validProfilePayload({
        primaryGoal: "Build strength",
        weeklyAvailability: 4,
        preferredWorkoutDays: ["Monday", "Wednesday", "Friday", "Sunday"],
        workoutPreference: "Prefer working out alone",
      }),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot revert onboardingCompleted back to false
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot mutate onboardingCompletedAt once set
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompletedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Invalid ageRange, experience, goal, location, and workoutPreference are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  const nowPast = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ ageRange: "12–17" }),
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ fitnessExperience: "Pro athlete" }),
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ primaryGoal: "Lose 20kg fast" }),
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ workoutLocation: "Secret bunker" }),
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ workoutPreference: "Auto join pod" }),
      updatedAt: nowPast,
    })
  );
});

test("Invalid weeklyAvailability, preferredWorkoutDays, extra profile keys, and incomplete onboarding flags are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  const nowPast = new Date(Date.now() - 1000);

  // weeklyAvailability out of range
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ weeklyAvailability: 7 }),
      updatedAt: nowPast,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ weeklyAvailability: "3 days" }),
      updatedAt: nowPast,
    })
  );

  // Fewer than 2 preferred days
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ preferredWorkoutDays: ["Monday"] }),
      updatedAt: nowPast,
    })
  );

  // Duplicate days
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ preferredWorkoutDays: ["Monday", "Monday"] }),
      updatedAt: nowPast,
    })
  );

  // Invalid day name
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ preferredWorkoutDays: ["Mon", "Tue"] }),
      updatedAt: nowPast,
    })
  );

  // Extra unexpected field inside profile (e.g. bodyWeight, dateOfBirth, calories)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      profile: validProfilePayload({ dateOfBirth: "2003-01-01" }),
      updatedAt: nowPast,
    })
  );

  // onboardingCompleted true without profile
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: true,
      onboardingCompletedAt: nowPast,
      updatedAt: nowPast,
    })
  );

  // onboardingCompletedAt set while onboardingCompleted is false
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: false,
      onboardingCompletedAt: nowPast,
      updatedAt: nowPast,
    })
  );
});
