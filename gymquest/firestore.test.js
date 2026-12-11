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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validHeroPayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Aldo de Solaria",
    level: 1,
    xp: 0,
    gold: 0,
    vit: 0,
    str: 0,
    defAttr: 0,
    unspentPoints: 0,
    actionCharges: 1,
    maxCharges: 1,
    actionsPerTurn: 1,
    basicPotions: 0,
    advancedPotions: 0,
    equippedWeaponId: "",
    equippedArmorId: "",
    ownedItemIds: [],
    defeatedEnemyIds: [],
    totalWorkouts: 0,
    totalDistanceKm: 0.0,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user: cannot read or write hero profile or workouts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );
});

test("Authenticated owner: valid HeroProfile create and action-based updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, created))
  );

  // Action: Log workout reward
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      actionCharges: 1,
      gold: 10,
      totalWorkouts: 1,
      totalDistanceKm: 4.0,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Action: Complete combat & level up
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      actionCharges: 0,
      xp: 0,
      level: 2,
      gold: 18,
      unspentPoints: 2,
      defeatedEnemyIds: ["goblin_raider"],
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Action: Allocate attribute points
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vit: 1,
      str: 1,
      defAttr: 0,
      unspentPoints: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Shop purchase
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: 8,
      basicPotions: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Security bounds: reject ghost fields, immutable createdAt changes, level > 30, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, created))
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: 999,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject modifying immutable createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacker",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject actionCharges > maxCharges
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      actionCharges: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject level > 30
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      level: 31,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's profile or workouts", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const ts = new Date(Date.now() - 10000);
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .set(validHeroPayload(BOB_UID, ts));
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("workouts")
      .doc("w_1")
      .set({
        userId: BOB_UID,
        activityType: "RUNNING",
        durationMinutes: 30,
        distanceKm: 4.5,
        chargesEarned: 1,
        goldEarned: 10,
        notes: "Morning run",
        createdAt: ts,
        updatedAt: ts,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("workouts").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("workouts").doc("w_1").delete()
  );
});

test("Authenticated owner: valid WorkoutSession create, list, and note update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("workout_1")
      .set({
        userId: ALICE_UID,
        activityType: "WEIGHT_TRAINING",
        durationMinutes: 45,
        distanceKm: 0.0,
        chargesEarned: 1,
        goldEarned: 0,
        notes: "Leg day at gym",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Subcollection list query (exact Kotlin repository pattern)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .orderBy("createdAt", "desc")
      .limit(30)
      .get()
  );

  // Reject @DocumentId `id` field written inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("workout_2")
      .set({
        id: "workout_2",
        userId: ALICE_UID,
        activityType: "RUNNING",
        durationMinutes: 25,
        distanceKm: 4.0,
        chargesEarned: 1,
        goldEarned: 10,
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );
});
