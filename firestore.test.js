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

test("Unauthenticated user cannot read, list, create, or write users", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
});

test("Authenticated owner can create and read own user account document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user cannot list users collection (PII protection)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").get());
});

test("Authenticated user cannot read, create, or update another user's document", async () => {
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

  // Tamper uid
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      uid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tamper email
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      email: "hijack@example.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tamper accountStatus
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tamper createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Inject ghost/password field on create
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

  // Mismatched uid inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(BOB_UID))
  );

  // Empty fullName
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { fullName: "" }))
  );

  // Future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Non-ACTIVE status on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserPayload(ALICE_UID, { accountStatus: "SUSPENDED" }))
  );

  // Delete denied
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
