package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.ChallengeStatus
import com.example.data.model.FriendlyChallenge
import com.example.data.model.FriendshipStatus
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.Player
import com.example.data.model.PostType
import com.example.data.model.ProfileVisibility
import com.example.data.model.SocialPlatform
import com.example.data.model.SocialPost
import com.example.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreSyncRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    ),
    FirebaseAuth.getInstance()
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Google Sign-In required before accessing Cloud Firestore.")
  }

  private fun friendEdgeId(uid1: String, uid2: String): String {
    return if (uid1 <= uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"
  }

  suspend fun ensureUserSignedInProfile(
    displayName: String,
    email: String,
    goal: String,
    avatarEmoji: String,
    gamerTag: String,
    bio: String,
    interests: List<String>,
    totalPoints: Int,
    weeklyXp: Int,
    dailyXp: Int,
    lastXpEpochDay: Long,
    level: Int,
    levelTitle: String,
    streakDays: Int,
    gems: Int,
    hearts: Int,
    privacy: GamerPrivacySettings,
    highestScore: Int = 0,
    gamesPlayedCount: Int = 0,
    lastActiveEpochDay: Long = lastXpEpochDay,
    lastScratchEpochDay: Long = 0L
  ): Result<RemoteUserAccount> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val userRef = db.collection("users").document(uid)
    val playerRef = db.collection("player_profiles").document(uid)

    return try {
      val existingUserSnap = userRef.get().await()
      val existingPlayerSnap = playerRef.get().await()

      val safeName = displayName.trim().ifBlank { "Advocate" }.take(60)
      val safeTag = gamerTag.trim().ifBlank { "@advocate" }.take(40)
      val safeEmail = email.trim().take(160)
      val safeGoal = goal.trim().ifBlank { "Judicial Services & Legal Mastery" }.take(140)
      val safeBio = bio.trim().take(240)
      val safeInterests = interests.map { it.trim().take(40) }.filter { it.isNotBlank() }.take(10)

      if (!existingUserSnap.exists()) {
        val accountMap: Map<String, Any> = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "email" to safeEmail,
          "goal" to safeGoal,
          "totalPoints" to totalPoints.toLong().coerceAtLeast(0L),
          "weeklyXp" to weeklyXp.toLong().coerceAtLeast(0L),
          "dailyXp" to dailyXp.toLong().coerceAtLeast(0L),
          "lastXpEpochDay" to lastXpEpochDay,
          "level" to level.toLong().coerceAtLeast(1L),
          "streakDays" to streakDays.toLong().coerceAtLeast(0L),
          "highestScore" to highestScore.toLong().coerceIn(0L, 10000L),
          "gamesPlayedCount" to gamesPlayedCount.toLong().coerceAtLeast(0L),
          "gems" to gems.toLong().coerceAtLeast(0L),
          "hearts" to hearts.toLong().coerceIn(0L, 20L),
          "streakFreezeCount" to 0L,
          "lastActiveEpochDay" to lastActiveEpochDay,
          "lastScratchEpochDay" to lastScratchEpochDay,
          "avatarEmoji" to avatarEmoji.take(16),
          "privacyVisibility" to privacy.visibility.name,
          "showOnlineStatus" to privacy.showOnlineStatus,
          "allowFriendlyChallenges" to privacy.allowFriendlyChallenges,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
        userRef.set(accountMap).await()
      }

      if (!existingPlayerSnap.exists()) {
        val playerMap: Map<String, Any> = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "gamerTag" to safeTag,
          "avatarEmoji" to avatarEmoji.take(16),
          "bio" to safeBio,
          "playerLevel" to level.toLong().coerceAtLeast(1L),
          "playerTitle" to levelTitle.take(50),
          "totalPoints" to totalPoints.toLong().coerceAtLeast(0L),
          "weeklyXp" to weeklyXp.toLong().coerceAtLeast(0L),
          "dailyXp" to dailyXp.toLong().coerceAtLeast(0L),
          "lastXpEpochDay" to lastXpEpochDay,
          "streakDays" to streakDays.toLong().coerceAtLeast(0L),
          "highestScore" to highestScore.toLong().coerceIn(0L, 10000L),
          "gamesPlayedCount" to gamesPlayedCount.toLong().coerceAtLeast(0L),
          "interests" to safeInterests,
          "leagueRank" to leagueForPoints(totalPoints),
          "visibility" to privacy.visibility.name,
          "isOnline" to privacy.showOnlineStatus,
          "allowFriendlyChallenges" to privacy.allowFriendlyChallenges,
          "showInSuggestedPlayers" to privacy.showInSuggestedPlayers,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
        playerRef.set(playerMap).await()
      }

      val freshUser = userRef.get().await()
        .toObject(RemoteUserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?: RemoteUserAccount(id = uid, userId = uid, displayName = safeName, email = safeEmail)
      Result.success(freshUser)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun syncProfileAndStats(
    profile: UserProfile,
    gamerTag: String,
    bio: String,
    interests: List<String>,
    weeklyXp: Int,
    dailyXp: Int,
    lastXpEpochDay: Long,
    highestScore: Int,
    gamesPlayedCount: Int,
    lastScratchEpochDay: Long,
    privacy: GamerPrivacySettings
  ): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val userRef = db.collection("users").document(uid)
    val playerRef = db.collection("player_profiles").document(uid)

    return try {
      val safeName = profile.displayName.trim().ifBlank { "Advocate" }.take(60)
      val safeTag = gamerTag.trim().ifBlank { "@advocate" }.take(40)
      val safeBio = bio.trim().take(240)
      val safeInterests = interests.map { it.trim().take(40) }.filter { it.isNotBlank() }.take(10)

      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "displayName" to safeName,
          "email" to profile.email.trim().take(160),
          "goal" to profile.goal.trim().take(140),
          "totalPoints" to profile.totalPoints.toLong().coerceAtLeast(0L),
          "weeklyXp" to weeklyXp.toLong().coerceAtLeast(0L),
          "dailyXp" to dailyXp.toLong().coerceAtLeast(0L),
          "lastXpEpochDay" to lastXpEpochDay,
          "level" to profile.level.toLong().coerceAtLeast(1L),
          "streakDays" to profile.streakDays.toLong().coerceAtLeast(0L),
          "highestScore" to highestScore.toLong().coerceAtLeast(0L),
          "gamesPlayedCount" to gamesPlayedCount.toLong().coerceAtLeast(0L),
          "gems" to profile.gems.toLong().coerceAtLeast(0L),
          "hearts" to profile.hearts.toLong().coerceIn(0L, 20L),
          "streakFreezeCount" to profile.streakFreezeCount.toLong().coerceAtLeast(0L),
          "lastActiveEpochDay" to profile.lastActiveEpochDay,
          "lastScratchEpochDay" to lastScratchEpochDay,
          "avatarEmoji" to profile.avatarEmoji.take(16),
          "privacyVisibility" to privacy.visibility.name,
          "showOnlineStatus" to privacy.showOnlineStatus,
          "allowFriendlyChallenges" to privacy.allowFriendlyChallenges,
          "updatedAt" to FieldValue.serverTimestamp()
        )
      )
      batch.update(
        playerRef,
        mapOf(
          "displayName" to safeName,
          "gamerTag" to safeTag,
          "avatarEmoji" to profile.avatarEmoji.take(16),
          "bio" to safeBio,
          "playerLevel" to profile.level.toLong().coerceAtLeast(1L),
          "playerTitle" to profile.levelTitle.take(50),
          "totalPoints" to profile.totalPoints.toLong().coerceAtLeast(0L),
          "weeklyXp" to weeklyXp.toLong().coerceAtLeast(0L),
          "dailyXp" to dailyXp.toLong().coerceAtLeast(0L),
          "lastXpEpochDay" to lastXpEpochDay,
          "streakDays" to profile.streakDays.toLong().coerceAtLeast(0L),
          "highestScore" to highestScore.toLong().coerceAtLeast(0L),
          "gamesPlayedCount" to gamesPlayedCount.toLong().coerceAtLeast(0L),
          "interests" to safeInterests,
          "leagueRank" to leagueForPoints(profile.totalPoints),
          "visibility" to privacy.visibility.name,
          "isOnline" to privacy.showOnlineStatus,
          "allowFriendlyChallenges" to privacy.allowFriendlyChallenges,
          "showInSuggestedPlayers" to privacy.showInSuggestedPlayers,
          "updatedAt" to FieldValue.serverTimestamp()
        )
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, userRef.path, auth)
      Result.failure(e)
    }
  }

  fun observePublicPlayers(limitCount: Long = 50L): Flow<List<RemotePlayerProfile>> = flow {
    val uid = requireUserId()
    val path = "player_profiles"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", ProfileVisibility.PUBLIC.name)
        .limit(limitCount)
        .snapshots()
        .map { snap ->
          snap.toObjects(RemotePlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.totalPoints }
        }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  fun observeFriendships(): Flow<List<RemoteFriendshipEdge>> = flow {
    val uid = requireUserId()
    val path = "friendships"
    emitAll(
      db.collection(path)
        .whereArrayContains("participants", uid)
        .snapshots()
        .map { snap ->
          snap.toObjects(RemoteFriendshipEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  fun observeFollowingIds(): Flow<Set<String>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/following"
    emitAll(
      db.collection("users").document(uid).collection("following")
        .snapshots()
        .map { snap -> snap.documents.map { it.id }.toSet() }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  fun observeBlockedIds(): Flow<Set<String>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/blocks"
    emitAll(
      db.collection("users").document(uid).collection("blocks")
        .snapshots()
        .map { snap -> snap.documents.map { it.id }.toSet() }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  suspend fun getPlayerProfile(playerId: String): RemotePlayerProfile? {
    requireUserId()
    val docRef = db.collection("player_profiles").document(playerId)
    return try {
      docRef.get().await().toObject(RemotePlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docRef.path, auth)
      null
    }
  }

  suspend fun sendFriendRequest(recipientUid: String): Result<String> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    if (uid == recipientUid) return Result.failure(IllegalArgumentException("Cannot add yourself"))
    val edgeId = friendEdgeId(uid, recipientUid)
    val edgeRef = db.collection("friendships").document(edgeId)
    val userA = minOf(uid, recipientUid)
    val userB = maxOf(uid, recipientUid)

    return try {
      val participantEdges = db.collection("friendships")
        .whereArrayContains("participants", uid)
        .get()
        .await()
      val existing = participantEdges.documents.firstOrNull { it.id == edgeId }
      if (existing != null) {
        val status = existing.getString("status")
        if (status == "declined") {
          edgeRef.update(
            mapOf(
              "requesterId" to uid,
              "recipientId" to recipientUid,
              "status" to "pending",
              "updatedAt" to FieldValue.serverTimestamp()
            )
          ).await()
        }
      } else {
        edgeRef.set(
          mapOf(
            "userA" to userA,
            "userB" to userB,
            "participants" to listOf(userA, userB),
            "requesterId" to uid,
            "recipientId" to recipientUid,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      }
      Result.success(edgeId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, edgeRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun respondToFriendRequest(otherUserId: String, accept: Boolean): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val edgeId = friendEdgeId(uid, otherUserId)
    val edgeRef = db.collection("friendships").document(edgeId)
    return try {
      edgeRef.update(
        mapOf(
          "status" to if (accept) "accepted" else "declined",
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, edgeRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun removeOrCancelFriendship(otherUserId: String): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val edgeId = friendEdgeId(uid, otherUserId)
    val edgeRef = db.collection("friendships").document(edgeId)
    return try {
      edgeRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, edgeRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun setFollow(targetUserId: String, follow: Boolean): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val docRef = db.collection("users").document(uid).collection("following").document(targetUserId)
    return try {
      if (follow) {
        docRef.set(
          mapOf(
            "userId" to uid,
            "followeeId" to targetUserId,
            "createdAt" to FieldValue.serverTimestamp()
          )
        ).await()
      } else {
        docRef.delete().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, if (follow) OperationType.CREATE else OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun setBlocked(targetUserId: String, blocked: Boolean, reason: String = "Blocked by user"): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val blockRef = db.collection("users").document(uid).collection("blocks").document(targetUserId)
    return try {
      if (blocked) {
        blockRef.set(
          mapOf(
            "userId" to uid,
            "blockedUserId" to targetUserId,
            "reason" to reason.take(200),
            "createdAt" to FieldValue.serverTimestamp()
          )
        ).await()
        // Also delete friendship edge if one exists
        val edgeRef = db.collection("friendships").document(friendEdgeId(uid, targetUserId))
        runCatching { edgeRef.delete().await() }
      } else {
        blockRef.delete().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, if (blocked) OperationType.CREATE else OperationType.DELETE, blockRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun submitModerationReport(targetId: String, targetType: String, reason: String): Result<String> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(20)}"
    val ref = db.collection("moderation_reports").document(reportId)
    return try {
      ref.set(
        mapOf(
          "reporterId" to uid,
          "targetId" to targetId,
          "targetType" to targetType,
          "reason" to reason.trim().ifBlank { "Policy violation" }.take(240),
          "createdAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(reportId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, ref.path, auth)
      Result.failure(e)
    }
  }

  fun observeChallenges(): Flow<List<FriendlyChallenge>> = flow {
    val uid = requireUserId()
    val path = "challenges"
    emitAll(
      db.collection(path)
        .whereArrayContains("participants", uid)
        .snapshots()
        .map { snap ->
          val nowMs = System.currentTimeMillis()
          snap.toObjects(RemoteFriendlyChallenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            .map { ch ->
              val isExpired = ch.status == "pending" && ch.expiresAtMs > 0L && nowMs > ch.expiresAtMs
              val resolvedStatus = when {
                isExpired -> ChallengeStatus.DECLINED
                ch.status == "completed" -> ChallengeStatus.COMPLETED
                ch.status == "declined" || ch.status == "expired" -> ChallengeStatus.DECLINED
                else -> ChallengeStatus.PENDING
              }
              val remainingMs = (ch.expiresAtMs - nowMs).coerceAtLeast(0L)
              val hoursLeft = remainingMs / 3_600_000L
              val minsLeft = ((remainingMs % 3_600_000L) / 60_000L).coerceAtLeast(1L)
              val expiresLabel = when {
                ch.status == "completed" -> "Completed"
                ch.status == "declined" -> "Declined"
                isExpired -> "Expired"
                hoursLeft >= 1L -> "${hoursLeft}h left"
                else -> "${minsLeft}m left"
              }
              FriendlyChallenge(
                id = ch.id,
                challengerId = ch.challengerId,
                challengerName = ch.challengerName,
                challengerAvatar = ch.challengerAvatar,
                challengeeId = ch.challengeeId,
                challengeeName = ch.challengeeName,
                challengeeAvatar = ch.challengeeAvatar,
                gameCategory = ch.gameCategory,
                targetQuestions = ch.targetQuestions.toInt(),
                challengerScore = ch.challengerScore.toInt(),
                challengeeScore = ch.challengeeScore?.toInt(),
                status = resolvedStatus,
                expiresAt = expiresLabel,
                winnerName = ch.winnerName
              )
            }
        }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  suspend fun createChallenge(
    friend: Player,
    categoryTitle: String,
    myScore: Int,
    myDisplayName: String,
    myAvatar: String
  ): Result<String> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val id = "chal_${UUID.randomUUID().toString().replace("-", "").take(20)}"
    val ref = db.collection("challenges").document(id)
    val expiresAtMs = System.currentTimeMillis() + 24L * 60L * 60L * 1000L
    val model = RemoteFriendlyChallenge(
      challengerId = uid,
      challengerName = myDisplayName.ifBlank { "Advocate" },
      challengerAvatar = myAvatar,
      challengeeId = friend.id,
      challengeeName = friend.username,
      challengeeAvatar = friend.avatarEmoji,
      participants = listOf(uid, friend.id),
      gameCategory = categoryTitle,
      targetQuestions = 5L,
      challengerScore = myScore.toLong().coerceIn(0L, 100L),
      status = "pending",
      expiresAtMs = expiresAtMs
    )
    return try {
      ref.set(model.toCreateMap()).await()
      Result.success(id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, ref.path, auth)
      Result.failure(e)
    }
  }

  suspend fun completeChallenge(challengeId: String, score: Int, winnerName: String): Result<Unit> {
    runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val ref = db.collection("challenges").document(challengeId)
    return try {
      ref.update(
        mapOf(
          "challengeeScore" to score.toLong().coerceIn(0L, 100L),
          "status" to "completed",
          "winnerName" to winnerName.take(100),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, ref.path, auth)
      Result.failure(e)
    }
  }

  suspend fun declineChallenge(challengeId: String): Result<Unit> {
    runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val ref = db.collection("challenges").document(challengeId)
    return try {
      ref.update(
        mapOf(
          "status" to "declined",
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, ref.path, auth)
      Result.failure(e)
    }
  }

  fun observeSocialPosts(limitCount: Long = 40L): Flow<List<RemoteSocialPost>> = flow {
    val uid = requireUserId()
    val path = "social_posts"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", "PUBLIC")
        .limit(limitCount)
        .snapshots()
        .map { snap ->
          snap.toObjects(RemoteSocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { err ->
          val firestoreErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreErr == null && err is CancellationException) throw err
          val toLog = firestoreErr ?: (err as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path, auth)
          }
          throw err
        }
    )
  }

  suspend fun createSocialPost(
    postType: PostType,
    content: String,
    highlightStat: String,
    targetPlatform: SocialPlatform?,
    authorName: String,
    authorGamerTag: String,
    authorAvatar: String,
    authorTitle: String
  ): Result<String> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(20)}"
    val ref = db.collection("social_posts").document(postId)
    val remote = RemoteSocialPost(
      authorId = uid,
      authorName = authorName.ifBlank { "Advocate" },
      authorGamerTag = authorGamerTag.ifBlank { "@advocate" },
      authorAvatar = authorAvatar,
      authorTitle = authorTitle.ifBlank { "Advocate" },
      postType = postType.name,
      content = content.trim(),
      highlightStat = highlightStat.trim().takeIf { it.isNotBlank() },
      targetPlatform = targetPlatform?.name,
      visibility = "PUBLIC",
      likesCount = 0L,
      commentsCount = 0L
    )
    return try {
      ref.set(remote.toCreateMap()).await()
      Result.success(postId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, ref.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteSocialPost(postId: String): Result<Unit> {
    runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val ref = db.collection("social_posts").document(postId)
    return try {
      ref.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, ref.path, auth)
      Result.failure(e)
    }
  }

  suspend fun togglePostLike(postId: String): Result<Boolean> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val postRef = db.collection("social_posts").document(postId)
    val likeRef = postRef.collection("likes").document(uid)
    return try {
      val nowLiked = db.runTransaction { tx ->
        val postSnap = tx.get(postRef)
        val likeSnap = tx.get(likeRef)
        val currentLikes = postSnap.getLong("likesCount") ?: 0L
        if (likeSnap.exists()) {
          tx.delete(likeRef)
          tx.update(
            postRef,
            mapOf(
              "likesCount" to (currentLikes - 1L).coerceAtLeast(0L),
              "updatedAt" to FieldValue.serverTimestamp()
            )
          )
          false
        } else {
          tx.set(likeRef, mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp()))
          tx.update(
            postRef,
            mapOf(
              "likesCount" to currentLikes + 1L,
              "updatedAt" to FieldValue.serverTimestamp()
            )
          )
          true
        }
      }.await()
      Result.success(nowLiked)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, postRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun addPostComment(
    postId: String,
    text: String,
    authorName: String,
    authorGamerTag: String,
    authorAvatar: String
  ): Result<String> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    val postRef = db.collection("social_posts").document(postId)
    val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(18)}"
    val commentRef = postRef.collection("comments").document(commentId)
    return try {
      val batch = db.batch()
      batch.set(
        commentRef,
        mapOf(
          "postId" to postId,
          "postVisibility" to "PUBLIC",
          "authorId" to uid,
          "authorName" to authorName.trim().take(60),
          "authorGamerTag" to authorGamerTag.trim().take(40),
          "authorAvatar" to authorAvatar.take(16),
          "text" to text.trim().take(400),
          "createdAt" to FieldValue.serverTimestamp()
        )
      )
      batch.update(
        postRef,
        mapOf(
          "commentsCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      )
      batch.commit().await()
      Result.success(commentId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, commentRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun fetchCommentsForPost(postId: String): List<RemotePostComment> {
    runCatching { requireUserId() }.getOrElse { return emptyList() }
    val ref = db.collection("social_posts").document(postId).collection("comments")
    return try {
      ref.whereEqualTo("postVisibility", "PUBLIC")
        .limit(25L)
        .get()
        .await()
        .toObjects(RemotePostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, ref.path, auth)
      emptyList()
    }
  }

  suspend fun isPostLikedByUser(postId: String, uid: String): Boolean {
    val likeRef = db.collection("social_posts").document(postId).collection("likes").document(uid)
    return try {
      likeRef.get().await().exists()
    } catch (e: Exception) {
      false
    }
  }

  suspend fun deleteOwnCloudAccountData(): Result<Unit> {
    val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
    return try {
      // Remove following & blocks subcollections
      val followingDocs = db.collection("users").document(uid).collection("following").get().await()
      followingDocs.documents.forEach { it.reference.delete().await() }

      val blockDocs = db.collection("users").document(uid).collection("blocks").get().await()
      blockDocs.documents.forEach { it.reference.delete().await() }

      // Remove own public player profile and user account doc
      runCatching { db.collection("player_profiles").document(uid).delete().await() }
      runCatching { db.collection("users").document(uid).delete().await() }

      // Remove user's friendships and authored posts
      val edges = db.collection("friendships").whereArrayContains("participants", uid).get().await()
      edges.documents.forEach { runCatching { it.reference.delete().await() } }

      val authoredPosts = db.collection("social_posts")
        .whereEqualTo("visibility", "PUBLIC")
        .get()
        .await()
      authoredPosts.documents
        .filter { it.getString("authorId") == uid }
        .forEach { runCatching { it.reference.delete().await() } }

      // Remove pending outgoing challenges created by the user
      val participantChallenges = db.collection("challenges")
        .whereArrayContains("participants", uid)
        .get()
        .await()
      participantChallenges.documents
        .filter { it.getString("challengerId") == uid && it.getString("status") == "pending" }
        .forEach { runCatching { it.reference.delete().await() } }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "users/$uid", auth)
      Result.failure(e)
    }
  }

  private fun leagueForPoints(points: Int): String = when {
    points >= 1000 -> "Diamond League"
    points >= 600 -> "Sapphire League"
    points >= 300 -> "Gold League"
    points >= 100 -> "Silver League"
    else -> "Bronze League"
  }
}
