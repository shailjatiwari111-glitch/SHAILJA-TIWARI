package com.example.data.model

import android.content.Context
import com.example.R
import com.example.ui.theme.AppStrings

/**
 * Social Gaming Hub Data Models
 * Covers Player Connect, Social Media Connections, Gamer Profile,
 * Gaming Friends System, Social Feed, Achievement Sharing, and Notifications.
 */

enum class SocialPlatform(
  val displayName: String,
  val iconEmoji: String,
  val colorHex: Long,
  val description: String
) {
  LINKEDIN(
    displayName = "LinkedIn",
    iconEmoji = "💼",
    colorHex = 0xFF1D4E89,
    description = "Share professional legal milestones, certifications & credentials"
  ),
  INSTAGRAM(
    displayName = "Instagram",
    iconEmoji = "📸",
    colorHex = 0xFF9D174D,
    description = "Share story-friendly achievement cards & aesthetic screenshots"
  ),
  FACEBOOK(
    displayName = "Facebook",
    iconEmoji = "👥",
    colorHex = 0xFF1E40AF,
    description = "Share game invites, community milestones & high scores"
  ),
  X_TWITTER(
    displayName = "X (Twitter)",
    iconEmoji = "🐦",
    colorHex = 0xFF13294B,
    description = "Post punchy quiz speedrun updates & score milestones"
  );

  fun localizedDescription(context: Context): String = when (this) {
    LINKEDIN -> AppStrings.get(context, R.string.platform_desc_linkedin)
    INSTAGRAM -> AppStrings.get(context, R.string.platform_desc_instagram)
    FACEBOOK -> AppStrings.get(context, R.string.platform_desc_facebook)
    X_TWITTER -> AppStrings.get(context, R.string.platform_desc_x)
  }
}

data class ConnectedAccount(
  val platform: SocialPlatform,
  val isConnected: Boolean = false,
  val handle: String = "",
  val connectedAt: String = "",
  val autoShareMilestones: Boolean = false
)

enum class ProfileVisibility(val label: String, val description: String) {
  PUBLIC("Public", "Anyone can discover your profile and send challenges"),
  FRIENDS_ONLY("Friends Only", "Only accepted friends can see your activity and scores"),
  PRIVATE("Private", "Hidden from searches; invites require direct link");

  fun localizedLabel(context: Context): String = when (this) {
    PUBLIC -> AppStrings.get(context, R.string.visibility_public)
    FRIENDS_ONLY -> AppStrings.get(context, R.string.visibility_friends)
    PRIVATE -> AppStrings.get(context, R.string.visibility_private)
  }

  fun localizedDescription(context: Context): String = when (this) {
    PUBLIC -> AppStrings.get(context, R.string.visibility_public_desc)
    FRIENDS_ONLY -> AppStrings.get(context, R.string.visibility_friends_desc)
    PRIVATE -> AppStrings.get(context, R.string.visibility_private_desc)
  }
}

data class GamerPrivacySettings(
  val visibility: ProfileVisibility = ProfileVisibility.PUBLIC,
  val showOnlineStatus: Boolean = true,
  val allowFriendlyChallenges: Boolean = true,
  val showInSuggestedPlayers: Boolean = true,
  val allowTaggingInPosts: Boolean = true
)

enum class FriendshipStatus {
  NONE,
  FRIENDS,
  REQUEST_SENT,
  REQUEST_RECEIVED
}

data class Player(
  val id: String,
  val username: String,
  val gamerTag: String, // e.g. "@priya_counsel"
  val avatarUrl: String = "",
  val avatarEmoji: String = "👩‍⚖️",
  val bio: String,
  val playerLevel: Int,
  val playerTitle: String,
  val totalPoints: Int,
  val streakDays: Int,
  val highestScore: Int,
  val gamesPlayedCount: Int,
  val gamingInterests: List<String>,
  val mutualFriendsCount: Int = 0,
  val friendshipStatus: FriendshipStatus = FriendshipStatus.NONE,
  val isFollowing: Boolean = false,
  val isBlocked: Boolean = false,
  val isOnline: Boolean = false,
  val leagueRank: String = "Gold League"
)

enum class PostType(val label: String, val icon: String) {
  ACHIEVEMENT("Achievement Unlocked", "🏆"),
  HIGH_SCORE("New High Score", "⚡"),
  GAME_COMPLETION("Unit Completed", "🎯"),
  CHALLENGE_INVITE("Friendly Challenge", "⚔️"),
  MILESTONE("Streak Milestone", "🔥");

  fun localizedLabel(context: Context): String = when (this) {
    ACHIEVEMENT -> AppStrings.get(context, R.string.post_type_achievement)
    HIGH_SCORE -> AppStrings.get(context, R.string.post_type_high_score)
    GAME_COMPLETION -> AppStrings.get(context, R.string.post_type_game_completion)
    CHALLENGE_INVITE -> AppStrings.get(context, R.string.vm_friendly_duel_mode)
    MILESTONE -> AppStrings.get(context, R.string.post_type_milestone)
  }

  fun localizedShortLabel(context: Context): String = when (this) {
    ACHIEVEMENT -> AppStrings.get(context, R.string.post_type_achievement_short)
    HIGH_SCORE -> AppStrings.get(context, R.string.post_type_high_score_short)
    GAME_COMPLETION -> AppStrings.get(context, R.string.post_type_game_completion_short)
    CHALLENGE_INVITE -> AppStrings.get(context, R.string.friends_duel_btn)
    MILESTONE -> AppStrings.get(context, R.string.post_type_milestone_short)
  }
}

data class PostComment(
  val id: String,
  val authorName: String,
  val authorGamerTag: String,
  val authorAvatar: String,
  val text: String,
  val timestamp: String
)

data class SocialPost(
  val id: String,
  val authorId: String,
  val authorName: String,
  val authorGamerTag: String,
  val authorAvatar: String,
  val authorTitle: String = "Advocate",
  val postType: PostType,
  val content: String,
  val highlightStat: String = "", // e.g. "500 XP in BNS Blitz" or "10-Day Streak 🔥"
  val timestamp: String,
  val likesCount: Int = 0,
  val isLikedByMe: Boolean = false,
  val comments: List<PostComment> = emptyList(),
  val targetPlatform: SocialPlatform? = null,
  val isFlagged: Boolean = false
)

enum class ChallengeStatus(val label: String) {
  PENDING("Pending"),
  ACCEPTED("In Progress"),
  COMPLETED("Completed"),
  DECLINED("Declined");

  fun localizedLabel(context: Context): String = when (this) {
    PENDING -> AppStrings.get(context, R.string.challenge_status_pending)
    ACCEPTED -> AppStrings.get(context, R.string.challenge_status_in_progress)
    COMPLETED -> AppStrings.get(context, R.string.challenge_status_completed)
    DECLINED -> AppStrings.get(context, R.string.challenge_status_declined)
  }
}

data class FriendlyChallenge(
  val id: String,
  val challengerId: String,
  val challengerName: String,
  val challengerAvatar: String,
  val challengeeId: String,
  val challengeeName: String,
  val challengeeAvatar: String,
  val gameCategory: String, // e.g. "Constitutional Blitz", "BNS Speedrun"
  val targetQuestions: Int = 5,
  val challengerScore: Int,
  val challengeeScore: Int? = null,
  val status: ChallengeStatus = ChallengeStatus.PENDING,
  val expiresAt: String = "24h left",
  val winnerName: String? = null
)

fun localizedChallengeCategory(context: Context, rawCategory: String): String = when (rawCategory.trim()) {
  "Constitutional Blitz (5 Qs)" -> AppStrings.get(context, R.string.friend_challenge_cat_const)
  "BNS 2024 Criminal Speedrun" -> AppStrings.get(context, R.string.friend_challenge_cat_bns)
  "Commercial Arbitration Duel" -> AppStrings.get(context, R.string.friend_challenge_cat_arb)
  "Cyber & Privacy Law Showdown" -> AppStrings.get(context, R.string.friend_challenge_cat_cyber)
  else -> rawCategory
}

enum class NotificationType(val icon: String) {
  FRIEND_REQUEST("👋"),
  FRIEND_ACCEPTED("🤝"),
  CHALLENGE_INVITE("⚔️"),
  CHALLENGE_RESULT("🏆"),
  POST_LIKE("❤️"),
  POST_COMMENT("💬"),
  WEEKLY_LEAGUE("🏅")
}

data class AppNotification(
  val id: String,
  val type: NotificationType,
  val title: String,
  val message: String,
  val timestamp: String,
  val isRead: Boolean = false,
  val senderPlayerId: String? = null
)

data class NotificationPreferences(
  val friendRequests: Boolean = true,
  val challengeInvites: Boolean = true,
  val feedInteractions: Boolean = true,
  val weeklyLeagueResults: Boolean = true,
  val dailyReminderEnabled: Boolean = false,
  val reminderHour: Int = 20,
  val reminderMinute: Int = 0
)

data class AchievementShareCard(
  val achievementTitle: String,
  val achievementDesc: String,
  val badgeIcon: String,
  val scoreOrPoints: String,
  val playerDisplayName: String,
  val playerGamerTag: String,
  val playerAvatarUri: String = "",
  val playerAvatarEmoji: String = "👩‍⚖️",
  val gameBranding: String = "Ms. Attorney • Social Gaming Hub",
  val shareUrl: String = "https://msattorney.game",
  val caption: String = ""
)
