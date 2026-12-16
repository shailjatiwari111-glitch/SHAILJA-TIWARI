package com.example.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class RemoteUserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val goal: String = "Judicial Services & High Court Practice",
  val totalPoints: Long = 0L,
  val weeklyXp: Long = 0L,
  val dailyXp: Long = 0L,
  val lastXpEpochDay: Long = 0L,
  val level: Long = 1L,
  val streakDays: Long = 0L,
  val highestScore: Long = 0L,
  val gamesPlayedCount: Long = 0L,
  val gems: Long = 100L,
  val hearts: Long = 5L,
  val streakFreezeCount: Long = 0L,
  val lastActiveEpochDay: Long = 0L,
  val lastScratchEpochDay: Long = 0L,
  val avatarEmoji: String = "👩‍⚖️",
  val privacyVisibility: String = "PUBLIC",
  val showOnlineStatus: Boolean = true,
  val allowFriendlyChallenges: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class RemotePlayerProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val gamerTag: String = "@advocate",
  val avatarEmoji: String = "👩‍⚖️",
  val bio: String = "",
  val playerLevel: Long = 1L,
  val playerTitle: String = "Junior Associate",
  val totalPoints: Long = 0L,
  val weeklyXp: Long = 0L,
  val dailyXp: Long = 0L,
  val lastXpEpochDay: Long = 0L,
  val streakDays: Long = 0L,
  val highestScore: Long = 0L,
  val gamesPlayedCount: Long = 0L,
  val interests: List<String> = emptyList(),
  val leagueRank: String = "Bronze League",
  val visibility: String = "PUBLIC",
  val isOnline: Boolean = true,
  val allowFriendlyChallenges: Boolean = true,
  val showInSuggestedPlayers: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class RemoteFriendshipEdge(
  @DocumentId val id: String = "",
  val userA: String = "",
  val userB: String = "",
  val participants: List<String> = emptyList(),
  val requesterId: String = "",
  val recipientId: String = "",
  val status: String = "pending",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class RemoteFriendlyChallenge(
  @DocumentId val id: String = "",
  val challengerId: String = "",
  val challengerName: String = "",
  val challengerAvatar: String = "👩‍⚖️",
  val challengeeId: String = "",
  val challengeeName: String = "",
  val challengeeAvatar: String = "👩‍⚖️",
  val participants: List<String> = emptyList(),
  val gameCategory: String = "",
  val targetQuestions: Long = 5L,
  val challengerScore: Long = 0L,
  val challengeeScore: Long? = null,
  val status: String = "pending",
  val expiresAtMs: Long = 0L,
  val winnerName: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toCreateMap(): Map<String, Any> {
    val raw: Map<String, Any?> = mapOf(
      "challengerId" to challengerId,
      "challengerName" to challengerName.take(60),
      "challengerAvatar" to challengerAvatar.take(16),
      "challengeeId" to challengeeId,
      "challengeeName" to challengeeName.take(60),
      "challengeeAvatar" to challengeeAvatar.take(16),
      "participants" to listOf(challengerId, challengeeId),
      "gameCategory" to gameCategory.take(80),
      "targetQuestions" to targetQuestions.coerceIn(1L, 20L),
      "challengerScore" to challengerScore.coerceIn(0L, 100L),
      "status" to "pending",
      "expiresAtMs" to expiresAtMs,
      "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp()
    )
    @Suppress("UNCHECKED_CAST")
    return raw.filterValues { it != null } as Map<String, Any>
  }
}

@IgnoreExtraProperties
data class RemoteSocialPost(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val authorGamerTag: String = "@advocate",
  val authorAvatar: String = "👩‍⚖️",
  val authorTitle: String = "Advocate",
  val postType: String = "ACHIEVEMENT",
  val content: String = "",
  val highlightStat: String? = null,
  val targetPlatform: String? = null,
  val visibility: String = "PUBLIC",
  val likesCount: Long = 0L,
  val commentsCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toCreateMap(): Map<String, Any> {
    val raw: Map<String, Any?> = mapOf(
      "authorId" to authorId,
      "authorName" to authorName.take(60),
      "authorGamerTag" to authorGamerTag.take(40),
      "authorAvatar" to authorAvatar.take(16),
      "authorTitle" to authorTitle.take(50),
      "postType" to postType,
      "content" to content.take(600),
      "highlightStat" to highlightStat?.take(120)?.takeIf { it.isNotBlank() },
      "targetPlatform" to targetPlatform?.take(30)?.takeIf { it.isNotBlank() },
      "visibility" to "PUBLIC",
      "likesCount" to 0L,
      "commentsCount" to 0L,
      "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp()
    )
    @Suppress("UNCHECKED_CAST")
    return raw.filterValues { it != null } as Map<String, Any>
  }
}

@IgnoreExtraProperties
data class RemotePostComment(
  @DocumentId val id: String = "",
  val postId: String = "",
  val postVisibility: String = "PUBLIC",
  val authorId: String = "",
  val authorName: String = "",
  val authorGamerTag: String = "",
  val authorAvatar: String = "👩‍⚖️",
  val text: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null
)
