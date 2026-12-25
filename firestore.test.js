const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv.authenticatedContext(ADMIN_UID).firestore();
}

function spoofedAdminDb() {
  return testEnv.authenticatedContext("spoof_uid").firestore();
}

function userDb(uid, email = `${uid}@example.com`) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  }).firestore();
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection("admins").doc(ADMIN_UID).set({ enabled: true });
      await context.firestore().collection("usernames").doc("alice_01").set({
        userId: ALICE_UID,
        username: "Alice_01",
        authEmail: "alice_01@accounts.larpchess.invalid",
        createdAt: new Date(Date.now() - 2000),
      });
    });
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("premiumCodes").get());
  await assertFails(db.collection("onlineMatches").where("status", "==", "WAITING").get());
  await assertFails(db.collection("publicProfiles").where("publicVisible", "==", true).get());
  await assertSucceeds(db.collection("usernames").doc("alice_01").get());
  await assertFails(db.collection("usernames").get());
});

test("User profile isolation and premiumUntilMillis tamper guard", async () => {
  const alice = userDb(ALICE_UID);
  const bob = userDb(BOB_UID);
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice_01",
      usernameLower: "alice_01",
      displayName: "Alice",
      email: "alice@example.com",
      rapidRating: 1200,
      blitzRating: 1000,
      bulletRating: 900,
      puzzleRating: 850,
      puzzleStreak: 0,
      gamesPlayed: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      premiumUntilMillis: 0,
      boardTheme: "classic",
      pieceStyle: "classic",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's private PII profile
  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  // Alice cannot self-grant Premium without an atomic code redemption receipt
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      premiumUntilMillis: Date.now() + 30 * 86400000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Only a UID allowlisted in admins can create and revoke codes", async () => {
  const now = new Date(Date.now() - 2000);
  const codePayload = {
    code: "LARP-TEST-2026",
    durationDays: 30,
    maxUses: 2,
    usedCount: 0,
    note: "VIP Giveaway",
    revoked: false,
    createdByUid: "spoof_uid",
    createdAt: now,
    updatedAt: now,
  };

  // An unallowlisted UID cannot gain admin access using auth token claims.
  await assertFails(spoofedAdminDb().collection("premiumCodes").doc("LARP-TEST-2026").set(codePayload));

  // Regular user cannot create or list codes
  await assertFails(userDb(ALICE_UID).collection("premiumCodes").doc("LARP-TEST-2026").set({ ...codePayload, createdByUid: ALICE_UID }));
  await assertFails(userDb(ALICE_UID).collection("premiumCodes").get());

  // UID registered in the protected admins collection succeeds.
  await assertSucceeds(adminDb().collection("premiumCodes").doc("LARP-TEST-2026").set({ ...codePayload, createdByUid: ADMIN_UID }));
  await assertSucceeds(adminDb().collection("premiumCodes").get());
  await assertSucceeds(
    adminDb().collection("premiumCodes").doc("LARP-TEST-2026").update({
      revoked: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Atomic Premium Code redemption grants days once and blocks double-redemption", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("premiumCodes").doc("LARP-GIFT-0030").set({
      code: "LARP-GIFT-0030",
      durationDays: 30,
      maxUses: 2,
      usedCount: 0,
      note: "Promo",
      revoked: false,
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice_01",
      usernameLower: "alice_01",
      displayName: "Alice",
      email: "alice@example.com",
      rapidRating: 1200,
      blitzRating: 1000,
      bulletRating: 900,
      puzzleRating: 850,
      puzzleStreak: 0,
      gamesPlayed: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      premiumUntilMillis: 0,
      boardTheme: "classic",
      pieceStyle: "classic",
      createdAt: now,
      updatedAt: now,
    });
  });

  const alice = userDb(ALICE_UID);
  const newUntil = Date.now() + 30 * 86400000;
  const batch = alice.batch();
  batch.set(alice.collection("codeRedemptions").doc(`LARP-GIFT-0030_${ALICE_UID}`), {
    codeId: "LARP-GIFT-0030",
    userId: ALICE_UID,
    durationDays: 30,
    createdAt: new Date(Date.now() - 1000),
  });
  batch.update(alice.collection("premiumCodes").doc("LARP-GIFT-0030"), {
    usedCount: 1,
    updatedAt: new Date(Date.now() - 1000),
  });
  batch.update(alice.collection("users").doc(ALICE_UID), {
    premiumUntilMillis: newUntil,
    lastRedeemedCodeId: "LARP-GIFT-0030",
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertSucceeds(batch.commit());

  // Second redemption attempt by same user MUST fail
  const dup = alice.batch();
  dup.set(alice.collection("codeRedemptions").doc(`LARP-GIFT-0030_${ALICE_UID}`), {
    codeId: "LARP-GIFT-0030",
    userId: ALICE_UID,
    durationDays: 30,
    createdAt: new Date(Date.now() - 500),
  });
  dup.update(alice.collection("premiumCodes").doc("LARP-GIFT-0030"), {
    usedCount: 2,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertFails(dup.commit());
});

test("Online match creation, lobby query, joining, move, and terminal lock", async () => {
  const alice = userDb(ALICE_UID);
  const bob = userDb(BOB_UID);
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    alice.collection("onlineMatches").doc("match_1").set({
      joinCode: "ABC123",
      status: "WAITING",
      hostUid: ALICE_UID,
      memberUids: [ALICE_UID],
      whiteUid: ALICE_UID,
      whiteName: "Alice_01",
      turn: "WHITE",
      fen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
      movesUci: "",
      lastMoveUci: "",
      timeControlSec: 600,
      whiteRemainingMs: 600000,
      blackRemainingMs: 600000,
      openLobby: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered lobby query succeeds; unfiltered query fails
  await assertSucceeds(bob.collection("onlineMatches").where("status", "==", "WAITING").get());
  await assertFails(bob.collection("onlineMatches").get());

  // Bob joins
  await assertSucceeds(
    bob.collection("onlineMatches").doc("match_1").update({
      guestUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      blackName: "Bob_02",
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice finishes match -> locked afterward
  await assertSucceeds(
    alice.collection("onlineMatches").doc("match_1").update({
      status: "FINISHED",
      winnerUid: ALICE_UID,
      resultReason: "RESIGNATION",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bob.collection("onlineMatches").doc("match_1").update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
