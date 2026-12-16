package com.example.data.remote

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.Player
import com.example.data.model.PostType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class FirestoreSyncRepositoryRuleTest : FirestoreEmulatorTestBase() {

  @Test
  fun ensureUserSignedInProfile_and_observePublicPlayers_succeedsForAuthenticatedUser() = runBlocking {
    val uid = signInTestUser("alice_${UUID.randomUUID()}@msattorney.test")
    val repo = FirestoreSyncRepository(firestore, auth)

    val ensureRes = withTimeout(TIMEOUT_MS) {
      repo.ensureUserSignedInProfile(
        displayName = "Adv. Alice",
        email = "alice@msattorney.test",
        goal = "High Court Litigation",
        avatarEmoji = "👩‍⚖️",
        gamerTag = "@alice_counsel",
        bio = "Constitutional law enthusiast",
        interests = listOf("Constitution", "BNS 2023"),
        totalPoints = 50,
        weeklyXp = 50,
        dailyXp = 50,
        lastXpEpochDay = 20000L,
        level = 1,
        levelTitle = "Junior Associate",
        streakDays = 1,
        gems = 100,
        hearts = 5,
        privacy = GamerPrivacySettings()
      )
    }
    assertTrue("Profile provisioning must succeed: ${ensureRes.exceptionOrNull()}", ensureRes.isSuccess)

    val players = withTimeout(TIMEOUT_MS) {
      repo.observePublicPlayers().first { list -> list.any { it.userId == uid } }
    }
    assertTrue(players.any { it.gamerTag == "@alice_counsel" })
  }

  @Test
  fun unauthenticatedUser_observePublicPlayers_failsWithPermissionDenied() = runBlocking {
    auth.signOut()
    val repo = FirestoreSyncRepository(firestore, auth)

    var thrown: Exception? = null
    try {
      withTimeout(TIMEOUT_MS) {
        // Call underlying query directly to confirm Firestore rules reject unauthenticated caller
        firestore.collection("player_profiles")
          .whereEqualTo("visibility", "PUBLIC")
          .get()
          .await()
      }
    } catch (e: Exception) {
      thrown = e
    }
    val fsErr = thrown?.unwrapFirestoreException()
    assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsErr?.code)
  }

  @Test
  fun crossUserFriendshipsAndChallenges_enforceParticipantBoundaries() = runBlocking {
    val aliceEmail = "alice_${UUID.randomUUID()}@msattorney.test"
    val bobEmail = "bob_${UUID.randomUUID()}@msattorney.test"

    val aliceUid = signInTestUser(aliceEmail)
    val aliceRepo = FirestoreSyncRepository(firestore, auth)
    withTimeout(TIMEOUT_MS) {
      aliceRepo.ensureUserSignedInProfile(
        displayName = "Adv. Alice",
        email = aliceEmail,
        goal = "PCS-J",
        avatarEmoji = "👩‍⚖️",
        gamerTag = "@alice_${aliceUid.take(4)}",
        bio = "Scholar",
        interests = listOf("Constitution"),
        totalPoints = 10,
        weeklyXp = 10,
        dailyXp = 10,
        lastXpEpochDay = 20000L,
        level = 1,
        levelTitle = "Junior Associate",
        streakDays = 1,
        gems = 100,
        hearts = 5,
        privacy = GamerPrivacySettings()
      ).getOrThrow()
    }

    val bobUid = signInTestUser(bobEmail)
    val bobRepo = FirestoreSyncRepository(firestore, auth)
    withTimeout(TIMEOUT_MS) {
      bobRepo.ensureUserSignedInProfile(
        displayName = "Adv. Bob",
        email = bobEmail,
        goal = "Bar Council",
        avatarEmoji = "👨‍⚖️",
        gamerTag = "@bob_${bobUid.take(4)}",
        bio = "Trial Counsel",
        interests = listOf("Criminal Law"),
        totalPoints = 20,
        weeklyXp = 20,
        dailyXp = 20,
        lastXpEpochDay = 20000L,
        level = 1,
        levelTitle = "Junior Associate",
        streakDays = 1,
        gems = 100,
        hearts = 5,
        privacy = GamerPrivacySettings()
      ).getOrThrow()
    }

    // Cross-user private PII document read must fail
    var crossReadError: FirebaseFirestoreException? = null
    try {
      withTimeout(TIMEOUT_MS) {
        firestore.collection("users").document(aliceUid).get().await()
      }
    } catch (e: Exception) {
      crossReadError = e.unwrapFirestoreException()
    }
    assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, crossReadError?.code)

    // Switch back to Alice -> send friend request & challenge to Bob -> post milestone
    signInTestUser(aliceEmail)
    val reqRes = withTimeout(TIMEOUT_MS) { aliceRepo.sendFriendRequest(bobUid) }
    assertTrue("Friend request must succeed: ${reqRes.exceptionOrNull()}", reqRes.isSuccess)

    val bobPlayer = Player(
      id = bobUid,
      username = "Adv. Bob",
      gamerTag = "@bob",
      bio = "",
      playerLevel = 1,
      playerTitle = "Junior Associate",
      totalPoints = 20,
      streakDays = 1,
      highestScore = 0,
      gamesPlayedCount = 0,
      gamingInterests = emptyList()
    )
    val chalRes = withTimeout(TIMEOUT_MS) {
      aliceRepo.createChallenge(bobPlayer, "Indian Constitution", 80, "Adv. Alice", "👩‍⚖️")
    }
    assertTrue("Challenge create must succeed: ${chalRes.exceptionOrNull()}", chalRes.isSuccess)
    val challengeId = chalRes.getOrThrow()

    val postRes = withTimeout(TIMEOUT_MS) {
      aliceRepo.createSocialPost(
        postType = PostType.ACHIEVEMENT,
        content = "Completed Constitutional Law Sprint!",
        highlightStat = "80% Accuracy",
        targetPlatform = null,
        authorName = "Adv. Alice",
        authorGamerTag = "@alice",
        authorAvatar = "👩‍⚖️",
        authorTitle = "Junior Associate"
      )
    }
    assertTrue("Post create must succeed: ${postRes.exceptionOrNull()}", postRes.isSuccess)

    // Switch to Bob -> accept request & complete challenge & like post
    signInTestUser(bobEmail)
    val acceptRes = withTimeout(TIMEOUT_MS) { bobRepo.respondToFriendRequest(aliceUid, accept = true) }
    assertTrue("Accept friend request must succeed: ${acceptRes.exceptionOrNull()}", acceptRes.isSuccess)

    val completeRes = withTimeout(TIMEOUT_MS) { bobRepo.completeChallenge(challengeId, 100, "Adv. Bob") }
    assertTrue("Complete challenge must succeed: ${completeRes.exceptionOrNull()}", completeRes.isSuccess)

    val likeRes = withTimeout(TIMEOUT_MS) { bobRepo.togglePostLike(postRes.getOrThrow()) }
    assertTrue("Atomic like toggle must succeed: ${likeRes.exceptionOrNull()}", likeRes.isSuccess)
    assertEquals(true, likeRes.getOrThrow())
  }

  private companion object {
    const val TIMEOUT_MS = 8000L
  }
}
