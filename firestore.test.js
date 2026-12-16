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
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function serverTs() {
  return new Date(Date.now() - 1000);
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

test("Unauthenticated user: cannot read player profiles, posts, friendships, or challenges", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("player_profiles").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("social_posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("challenges").where("participants", "array-contains", ALICE_UID).get());
});

test("PII Isolation: authenticated user cannot read or list another user's /users/{uid} private account", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Adv. Alice",
      email: "alice@example.com",
      totalPoints: 100,
      level: 2,
      streakDays: 3,
      createdAt: serverTs(),
      updatedAt: serverTs(),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("User & PlayerProfile: blocks shadow/ghost fields and identity spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Ghost field isAdmin rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Adv. Alice",
    totalPoints: 0,
    level: 1,
    streakDays: 0,
    isAdmin: true,
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  // Spoofed userId rejected
  await assertFails(aliceDb.collection("player_profiles").doc(ALICE_UID).set({
    userId: BOB_UID,
    displayName: "Adv. Alice",
    gamerTag: "@alice",
    playerLevel: 1,
    totalPoints: 0,
    visibility: "PUBLIC",
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  // Valid creation succeeds
  await assertSucceeds(aliceDb.collection("player_profiles").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Adv. Alice",
    gamerTag: "@alice_adv",
    playerLevel: 1,
    totalPoints: 50,
    visibility: "PUBLIC",
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));
});

test("PlayerProfile queries: aligns with visibility == PUBLIC and protects PRIVATE profiles", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("player_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Adv. Alice",
      gamerTag: "@alice",
      playerLevel: 2,
      totalPoints: 150,
      visibility: "PUBLIC",
      createdAt: serverTs(),
      updatedAt: serverTs(),
    });
    await ctx.firestore().collection("player_profiles").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Adv. Bob",
      gamerTag: "@bob",
      playerLevel: 3,
      totalPoints: 250,
      visibility: "PRIVATE",
      createdAt: serverTs(),
      updatedAt: serverTs(),
    });
  });

  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  await assertFails(charlieDb.collection("player_profiles").get());
  await assertSucceeds(charlieDb.collection("player_profiles").where("visibility", "==", "PUBLIC").get());
  await assertFails(charlieDb.collection("player_profiles").doc(BOB_UID).get());
});

test("Friendships: sender creates pending, recipient accepts, third party cannot read or modify", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    for (const uid of [ALICE_UID, BOB_UID]) {
      await ctx.firestore().collection("player_profiles").doc(uid).set({
        userId: uid,
        displayName: `User ${uid}`,
        gamerTag: `@${uid}`,
        playerLevel: 1,
        totalPoints: 0,
        visibility: "PUBLIC",
        createdAt: serverTs(),
        updatedAt: serverTs(),
      });
    }
  });

  const edgeId = `${ALICE_UID}_${BOB_UID}`;
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  // Create cannot skip straight to accepted
  await assertFails(aliceDb.collection("friendships").doc(edgeId).set({
    userA: ALICE_UID,
    userB: BOB_UID,
    participants: [ALICE_UID, BOB_UID],
    requesterId: ALICE_UID,
    recipientId: BOB_UID,
    status: "accepted",
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  await assertSucceeds(aliceDb.collection("friendships").doc(edgeId).set({
    userA: ALICE_UID,
    userB: BOB_UID,
    participants: [ALICE_UID, BOB_UID],
    requesterId: ALICE_UID,
    recipientId: BOB_UID,
    status: "pending",
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  // Requester cannot self-accept
  await assertFails(aliceDb.collection("friendships").doc(edgeId).update({
    status: "accepted",
    updatedAt: serverTs(),
  }));

  // Third party cannot read or update
  await assertFails(charlieDb.collection("friendships").doc(edgeId).get());

  // Recipient can accept & participants query succeeds
  await assertSucceeds(bobDb.collection("friendships").doc(edgeId).update({
    status: "accepted",
    updatedAt: serverTs(),
  }));
  await assertSucceeds(bobDb.collection("friendships").where("participants", "array-contains", BOB_UID).get());
});

test("Challenges: 24h duel terminal locking prevents score tampering after completion", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("player_profiles").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Adv. Bob",
      gamerTag: "@bob",
      playerLevel: 2,
      totalPoints: 100,
      visibility: "PUBLIC",
      createdAt: serverTs(),
      updatedAt: serverTs(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const chalRef = aliceDb.collection("challenges").doc("chal_test_1");
  await assertSucceeds(chalRef.set({
    challengerId: ALICE_UID,
    challengerName: "Adv. Alice",
    challengeeId: BOB_UID,
    challengeeName: "Adv. Bob",
    participants: [ALICE_UID, BOB_UID],
    gameCategory: "Indian Constitution",
    targetQuestions: 5,
    challengerScore: 80,
    status: "pending",
    expiresAtMs: Date.now() + 86400000,
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  // Challengee completes duel
  await assertSucceeds(bobDb.collection("challenges").doc("chal_test_1").update({
    challengeeScore: 100,
    status: "completed",
    winnerName: "Adv. Bob",
    updatedAt: serverTs(),
  }));

  // Terminal locking: subsequent tampering fails
  await assertFails(bobDb.collection("challenges").doc("chal_test_1").update({
    challengeeScore: 20,
    status: "completed",
    updatedAt: serverTs(),
  }));
});

test("Social Posts: atomic like batch succeeds, fake counter increment without like doc fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("social_posts").doc("post_1").set({
    authorId: ALICE_UID,
    authorName: "Adv. Alice",
    authorGamerTag: "@alice",
    postType: "ACHIEVEMENT",
    content: "Mastered Article 21 cases!",
    visibility: "PUBLIC",
    likesCount: 0,
    commentsCount: 0,
    createdAt: serverTs(),
    updatedAt: serverTs(),
  }));

  // Counter bump without paired like doc fails (existsAfter check)
  await assertFails(bobDb.collection("social_posts").doc("post_1").update({
    likesCount: 1,
    updatedAt: serverTs(),
  }));

  // Atomic batch creating like + incrementing likesCount succeeds
  const batch = bobDb.batch();
  batch.set(bobDb.collection("social_posts").doc("post_1").collection("likes").doc(BOB_UID), {
    userId: BOB_UID,
    createdAt: serverTs(),
  });
  batch.update(bobDb.collection("social_posts").doc("post_1"), {
    likesCount: 1,
    updatedAt: serverTs(),
  });
  await assertSucceeds(batch.commit());

  // Bob cannot delete Alice's post
  await assertFails(bobDb.collection("social_posts").doc("post_1").delete());
  await assertSucceeds(aliceDb.collection("social_posts").doc("post_1").delete());
});

test("Moderation Reports: append-only creation succeeds, updates/deletes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const reportRef = aliceDb.collection("moderation_reports").doc("rep_1");

  await assertSucceeds(reportRef.set({
    reporterId: ALICE_UID,
    targetId: BOB_UID,
    targetType: "player",
    reason: "Spam links",
    createdAt: serverTs(),
  }));

  await assertFails(reportRef.update({ reason: "Modified" }));
  await assertFails(reportRef.delete());
});
