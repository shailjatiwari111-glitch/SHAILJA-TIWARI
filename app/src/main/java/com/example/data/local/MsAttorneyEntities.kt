package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: String = "current_user",
  val displayName: String,
  val email: String,
  val goal: String,
  val totalPoints: Int,
  val level: Int,
  val streakDays: Int,
  val hearts: Int,
  val maxHearts: Int,
  val gems: Int,
  val currentLeague: String,
  val streakFreezeCount: Int,
  val hasDoubleXp: Boolean,
  val isGuest: Boolean,
  val lastHeartUpdateMs: Long,
  val lastActiveEpochDay: Long,
  val totalAttempted: Int,
  val totalCorrect: Int,
  val completedQuestionIdsCsv: String,
  val avatarEmoji: String = "👩‍⚖️",
  val gamerTag: String = "@advocate",
  val bio: String = "",
  val interestsCsv: String = "",
  @ColumnInfo(defaultValue = "") val avatarUri: String = "",
  @ColumnInfo(defaultValue = "0") val lastScratchEpochDay: Long = 0L
)

@Entity(tableName = "local_accounts")
data class LocalAccountEntity(
  @PrimaryKey val email: String,
  val passwordHash: String,
  val salt: String,
  val displayName: String,
  val goal: String,
  val createdAtMs: Long
)

@Entity(tableName = "habits")
data class HabitEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val timeSlotName: String,
  val isCompleted: Boolean,
  val streakDays: Int
)

@Entity(tableName = "habit_history")
data class HabitHistoryEntity(
  @PrimaryKey val id: String,
  val habitId: String,
  val epochDay: Long
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
  @PrimaryKey val questionId: String,
  val wrongAnswerIndex: Int,
  val missedCount: Int,
  val lastAttemptTimestamp: Long,
  val isMastered: Boolean,
  @ColumnInfo(defaultValue = "2.5") val easeFactor: Float = 2.5f,
  @ColumnInfo(defaultValue = "1") val intervalDays: Int = 1,
  @ColumnInfo(defaultValue = "0") val repetitions: Int = 0,
  @ColumnInfo(defaultValue = "0") val nextReviewEpochDay: Long = 0L,
  @ColumnInfo(defaultValue = "0") val consecutiveCorrect: Int = 0
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
  @PrimaryKey val epochDay: Long,
  val xpEarned: Int,
  val questionsAnswered: Int,
  val habitsCompleted: Int
)

@Entity(tableName = "category_stats")
data class CategoryStatEntity(
  @PrimaryKey val categoryName: String,
  val attemptedCount: Int,
  val correctCount: Int
)

@Entity(tableName = "gem_transactions")
data class GemTransactionEntity(
  @PrimaryKey val id: String,
  val amountDelta: Int,
  val balanceAfter: Int,
  val reason: String,
  val createdAtMs: Long
)

@Entity(tableName = "question_history")
data class QuestionHistoryEntity(
  @PrimaryKey val id: String,
  val questionId: String,
  val categoryName: String,
  val isCorrect: Boolean,
  val modeLabel: String,
  val answeredAtMs: Long
)

@Entity(tableName = "cached_questions")
data class CachedQuestionEntity(
  @PrimaryKey val id: String,
  val categoryName: String,
  val questionText: String,
  val optionsJson: String,
  val correctAnswerIndex: Int,
  val explanation: String,
  val legalSource: String,
  val difficultyName: String,
  val hint: String,
  val verifiedDate: String
)

@Entity(tableName = "achievements")
data class AchievementEntity(
  @PrimaryKey val id: String,
  val isUnlocked: Boolean
)

@Entity(tableName = "daily_quests")
data class DailyQuestEntity(
  @PrimaryKey val id: String,
  val currentProgress: Int,
  val isClaimed: Boolean
)

@Entity(tableName = "lesson_nodes")
data class LessonNodeEntity(
  @PrimaryKey val id: String,
  val crowns: Int,
  val isCompleted: Boolean,
  val isCurrentActive: Boolean,
  val isLocked: Boolean
)

@Entity(tableName = "productivity_challenges")
data class ProductivityChallengeEntity(
  @PrimaryKey val id: String,
  val isCompleted: Boolean
)

@Entity(tableName = "scratch_cards")
data class ScratchCardStateEntity(
  @PrimaryKey val cardId: Int,
  val questionId: String,
  val isScratched: Boolean,
  val isAnswered: Boolean,
  val selectedAnswerIndex: Int,
  val isCorrect: Boolean
)

@Entity(tableName = "players")
data class PlayerEntity(
  @PrimaryKey val id: String,
  val username: String,
  val gamerTag: String,
  val avatarEmoji: String,
  val bio: String,
  val playerLevel: Int,
  val playerTitle: String,
  val totalPoints: Int,
  val streakDays: Int,
  val highestScore: Int,
  val gamesPlayedCount: Int,
  val interestsCsv: String,
  val mutualFriendsCount: Int,
  val friendshipStatusName: String,
  val isFollowing: Boolean,
  val isBlocked: Boolean,
  val isOnline: Boolean,
  val leagueRank: String
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
  @PrimaryKey val id: String,
  val authorId: String,
  val authorName: String,
  val authorGamerTag: String,
  val authorAvatar: String,
  val authorTitle: String,
  val postTypeName: String,
  val content: String,
  val highlightStat: String,
  val timestamp: String,
  val likesCount: Int,
  val isLikedByMe: Boolean,
  val commentsJson: String,
  val targetPlatformName: String?,
  val isFlagged: Boolean,
  val createdOrderMs: Long
)

@Entity(tableName = "friendly_challenges")
data class FriendlyChallengeEntity(
  @PrimaryKey val id: String,
  val challengerId: String,
  val challengerName: String,
  val challengerAvatar: String,
  val challengeeId: String,
  val challengeeName: String,
  val challengeeAvatar: String,
  val gameCategory: String,
  val targetQuestions: Int,
  val challengerScore: Int,
  val challengeeScore: Int?,
  val statusName: String,
  val expiresAt: String,
  val winnerName: String?,
  val createdAtMs: Long
)

@Entity(tableName = "connected_accounts")
data class ConnectedAccountEntity(
  @PrimaryKey val platformName: String,
  val isConnected: Boolean,
  val handle: String,
  val connectedAt: String,
  val autoShareMilestones: Boolean
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey val id: String,
  val typeName: String,
  val title: String,
  val message: String,
  val timestamp: String,
  val isRead: Boolean,
  val senderPlayerId: String?,
  val createdAtMs: Long
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val visibilityName: String,
  val showOnlineStatus: Boolean,
  val allowFriendlyChallenges: Boolean,
  val showInSuggestedPlayers: Boolean,
  val allowTaggingInPosts: Boolean,
  val prefFriendRequests: Boolean,
  val prefChallengeInvites: Boolean,
  val prefFeedInteractions: Boolean,
  val prefWeeklyLeagueResults: Boolean,
  @ColumnInfo(defaultValue = "0") val dailyReminderEnabled: Boolean = false,
  @ColumnInfo(defaultValue = "20") val reminderHour: Int = 20,
  @ColumnInfo(defaultValue = "0") val reminderMinute: Int = 0
)
