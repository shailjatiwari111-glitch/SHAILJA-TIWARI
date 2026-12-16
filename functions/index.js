const { onDocumentCreated, onDocumentWritten } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");
const { getFirestore } = require("firebase-admin/firestore");

admin.initializeApp();
const DATABASE_ID = "ai-studio-android-msattorn-72dcec4a-30c9-44e7-8fd3-9c0590dc15ae";
const db = getFirestore(DATABASE_ID);

/**
 * Push notification helper when FCM device tokens are stored under /users/{uid}/fcm_tokens/{token}.
 * Note: Requires enabling Firebase Cloud Messaging (FCM) and deploying this function in Firebase Console.
 */
exports.onFriendRequestCreated = onDocumentCreated(
  { document: "friendships/{edgeId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "pending") return;

    const tokensSnap = await db.collection("users").doc(data.recipientId).collection("fcm_tokens").get();
    const tokens = tokensSnap.docs.map((d) => d.id).filter(Boolean);
    if (tokens.length === 0) return;

    await admin.messaging().sendEachForMulticast({
      tokens,
      notification: {
        title: "New Player Connect Request",
        body: "An advocate sent you a friend connection request in Ms. Attorney.",
      },
      data: { type: "FRIEND_REQUEST", edgeId: event.params.edgeId },
    });
  }
);

exports.onChallengeCreated = onDocumentCreated(
  { document: "challenges/{challengeId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "pending") return;

    const tokensSnap = await db.collection("users").doc(data.challengeeId).collection("fcm_tokens").get();
    const tokens = tokensSnap.docs.map((d) => d.id).filter(Boolean);
    if (tokens.length === 0) return;

    await admin.messaging().sendEachForMulticast({
      tokens,
      notification: {
        title: `Friendly Challenge from ${data.challengerName}`,
        body: `${data.gameCategory} • Beat ${data.challengerScore}% within 24h!`,
      },
      data: { type: "CHALLENGE_INVITE", challengeId: event.params.challengeId },
    });
  }
);

exports.expireStaleChallenges = onSchedule("every 1 hours", async () => {
  const now = Date.now();
  const snap = await db.collection("challenges").where("status", "==", "pending").limit(200).get();
  const batch = db.batch();
  let count = 0;
  snap.forEach((doc) => {
    const d = doc.data();
    if (d.expiresAtMs && now > d.expiresAtMs) {
      batch.update(doc.ref, {
        status: "expired",
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });
      count++;
    }
  });
  if (count > 0) await batch.commit();
});
