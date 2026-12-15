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

function validGamePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    catalogId: "wii_mario_kart_wii",
    title: "Mario Kart Wii",
    consoleId: "wii",
    consoleName: "Nintendo Wii",
    mediaType: "DISC",
    releaseDate: "2008-04-27",
    description: "Race across 32 tracks with up to 12 players and Wii Wheel support.",
    coverArtUrl: "",
    spineColorHex: "#FFFFFF",
    steamRatingPercent: -1,
    metacriticScore: 82,
    openCriticScore: -1,
    ownershipStatus: "OWNED",
    condition: "CIB",
    personalNotes: "Includes Wii Wheel",
    unlockedAchievementIds: ["mkw_gold_cups"],
    totalAchievementsCount: 12,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAchievementPayload(uid, gameId, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    gameId,
    title: "Star Rank Racer",
    description: "Earn a 1-Star Rank across all 150cc Grand Prix cups.",
    points: 50,
    tier: "GOLD",
    unlocked: false,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write user games or achievements", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("games").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("games")
      .doc("game_1")
      .set(validGamePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("games")
      .doc("game_1")
      .collection("achievements")
      .doc("ach_1")
      .set(validAchievementPayload(ALICE_UID, "game_1"))
  );
});

test("Owner can create, list, partially update, and delete games matching Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const gamesRef = aliceDb.collection("users").doc(ALICE_UID).collection("games");

  await assertSucceeds(gamesRef.doc("game_1").set(validGamePayload(ALICE_UID)));
  await assertSucceeds(gamesRef.get());

  // Action 1: Toggle achievements
  await assertSucceeds(
    gamesRef.doc("game_1").update({
      unlockedAchievementIds: ["mkw_gold_cups", "mkw_mirror_mode"],
      totalAchievementsCount: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Update ownership/condition/notes
  await assertSucceeds(
    gamesRef.doc("game_1").update({
      ownershipStatus: "OWNED",
      condition: "MINT",
      personalNotes: "Complete with manual",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow field injection
  await assertFails(
    gamesRef.doc("game_2").set(validGamePayload(ALICE_UID, { id: "game_2" }))
  );

  // Reject immutable createdAt mutation
  await assertFails(
    gamesRef.doc("game_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(gamesRef.doc("game_1").delete());
});

test("Cross-user access to games and achievements is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("games")
      .doc("bob_game")
      .set(validGamePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("games")
      .doc("bob_game")
      .collection("achievements")
      .doc("bob_ach")
      .set(validAchievementPayload(BOB_UID, "bob_game"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("games").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("games").doc("bob_game").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("games")
      .doc("bob_game")
      .update({
        personalNotes: "Tampered",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("games")
      .doc("bob_game")
      .collection("achievements")
      .doc("bob_ach")
      .get()
  );
});

test("Owner can manage custom achievements with strict bounds and future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const achRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("games")
    .doc("game_1")
    .collection("achievements");

  await assertSucceeds(
    achRef.doc("ach_1").set(validAchievementPayload(ALICE_UID, "game_1"))
  );

  await assertSucceeds(
    achRef.doc("ach_1").update({
      unlocked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    achRef
      .doc("ach_2")
      .set(
        validAchievementPayload(ALICE_UID, "game_1", {
          createdAt: new Date(Date.now() + 60000),
        })
      )
  );
});
