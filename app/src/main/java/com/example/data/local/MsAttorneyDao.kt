package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MsAttorneyDao {

  // ---- User Profile ----
  @Query("SELECT * FROM user_profile WHERE id = 'current_user' LIMIT 1")
  suspend fun getProfile(): UserProfileEntity?

  @Query("SELECT * FROM user_profile WHERE id = 'current_user' LIMIT 1")
  fun observeProfile(): Flow<UserProfileEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: UserProfileEntity)

  // ---- Local Authentication Accounts (Legacy schema compatibility only) ----
  @Query("SELECT * FROM local_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun findAccountByEmail(email: String): LocalAccountEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAccount(account: LocalAccountEntity)

  @Query("UPDATE local_accounts SET passwordHash = :passwordHash, salt = :salt WHERE LOWER(email) = LOWER(:email)")
  suspend fun updateAccountPassword(email: String, passwordHash: String, salt: String)

  @Query("SELECT COUNT(*) FROM local_accounts")
  suspend fun countAccounts(): Int

  // ---- Habits & Calendar History ----
  @Query("SELECT * FROM habits")
  suspend fun getAllHabits(): List<HabitEntity>

  @Query("SELECT * FROM habits")
  fun observeHabits(): Flow<List<HabitEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHabits(habits: List<HabitEntity>)

  @Query("DELETE FROM habits WHERE id = :habitId")
  suspend fun deleteHabitById(habitId: String)

  @Query("DELETE FROM habits")
  suspend fun clearHabits()

  @Query("SELECT * FROM habit_history WHERE habitId = :habitId ORDER BY epochDay DESC")
  suspend fun getHabitHistoryForHabit(habitId: String): List<HabitHistoryEntity>

  @Query("SELECT * FROM habit_history ORDER BY epochDay DESC")
  suspend fun getAllHabitHistory(): List<HabitHistoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHabitHistory(items: List<HabitHistoryEntity>)

  @Query("DELETE FROM habit_history WHERE id = :id")
  suspend fun deleteHabitHistoryEntry(id: String)

  @Query("DELETE FROM habit_history")
  suspend fun clearHabitHistory()

  @Transaction
  suspend fun replaceHabits(habits: List<HabitEntity>) {
    clearHabits()
    if (habits.isNotEmpty()) upsertHabits(habits)
  }

  @Transaction
  suspend fun replaceHabitHistory(items: List<HabitHistoryEntity>) {
    clearHabitHistory()
    if (items.isNotEmpty()) upsertHabitHistory(items)
  }

  // ---- Mistakes (SM-2 Spaced Repetition) ----
  @Query("SELECT * FROM mistakes ORDER BY lastAttemptTimestamp DESC")
  suspend fun getAllMistakes(): List<MistakeEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMistakes(mistakes: List<MistakeEntity>)

  @Query("DELETE FROM mistakes")
  suspend fun clearMistakes()

  @Transaction
  suspend fun replaceMistakes(mistakes: List<MistakeEntity>) {
    clearMistakes()
    if (mistakes.isNotEmpty()) upsertMistakes(mistakes)
  }

  // ---- Daily Activity (7-Day Analytics) ----
  @Query("SELECT * FROM daily_activity ORDER BY epochDay ASC")
  suspend fun getAllDailyActivity(): List<DailyActivityEntity>

  @Query("SELECT * FROM daily_activity ORDER BY epochDay DESC LIMIT 7")
  fun observeRecentActivity(): Flow<List<DailyActivityEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDailyActivity(activity: DailyActivityEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAllDailyActivity(activities: List<DailyActivityEntity>)

  @Query("DELETE FROM daily_activity")
  suspend fun clearDailyActivity()

  // ---- Category Accuracy Stats ----
  @Query("SELECT * FROM category_stats")
  suspend fun getAllCategoryStats(): List<CategoryStatEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCategoryStats(stats: List<CategoryStatEntity>)

  @Query("DELETE FROM category_stats")
  suspend fun clearCategoryStats()

  // ---- Gem Transactions Ledger ----
  @Query("SELECT * FROM gem_transactions ORDER BY createdAtMs DESC LIMIT 100")
  suspend fun getAllGemTransactions(): List<GemTransactionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertGemTransactions(items: List<GemTransactionEntity>)

  @Query("DELETE FROM gem_transactions")
  suspend fun clearGemTransactions()

  // ---- Question History ----
  @Query("SELECT * FROM question_history ORDER BY answeredAtMs DESC LIMIT 200")
  suspend fun getAllQuestionHistory(): List<QuestionHistoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuestionHistory(items: List<QuestionHistoryEntity>)

  @Query("DELETE FROM question_history")
  suspend fun clearQuestionHistory()

  // ---- Cached Verified Remote Questions ----
  @Query("SELECT * FROM cached_questions")
  suspend fun getAllCachedQuestions(): List<CachedQuestionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCachedQuestions(items: List<CachedQuestionEntity>)

  @Query("DELETE FROM cached_questions")
  suspend fun clearCachedQuestions()

  // ---- Achievements ----
  @Query("SELECT * FROM achievements")
  suspend fun getAllAchievements(): List<AchievementEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAchievements(items: List<AchievementEntity>)

  @Query("DELETE FROM achievements")
  suspend fun clearAchievements()

  // ---- Daily Quests ----
  @Query("SELECT * FROM daily_quests")
  suspend fun getAllDailyQuests(): List<DailyQuestEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDailyQuests(items: List<DailyQuestEntity>)

  @Query("DELETE FROM daily_quests")
  suspend fun clearDailyQuests()

  // ---- Lesson Nodes ----
  @Query("SELECT * FROM lesson_nodes")
  suspend fun getAllLessonNodes(): List<LessonNodeEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLessonNodes(items: List<LessonNodeEntity>)

  @Query("DELETE FROM lesson_nodes")
  suspend fun clearLessonNodes()

  // ---- Productivity Challenges ----
  @Query("SELECT * FROM productivity_challenges")
  suspend fun getAllProductivityChallenges(): List<ProductivityChallengeEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProductivityChallenges(items: List<ProductivityChallengeEntity>)

  @Query("DELETE FROM productivity_challenges")
  suspend fun clearProductivityChallenges()

  // ---- Scratch Cards ----
  @Query("SELECT * FROM scratch_cards ORDER BY cardId ASC")
  suspend fun getAllScratchCards(): List<ScratchCardStateEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertScratchCards(items: List<ScratchCardStateEntity>)

  @Query("DELETE FROM scratch_cards")
  suspend fun clearScratchCards()

  // ---- Players ----
  @Query("SELECT * FROM players")
  suspend fun getAllPlayers(): List<PlayerEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlayers(items: List<PlayerEntity>)

  @Query("DELETE FROM players")
  suspend fun clearPlayers()

  // ---- Social Posts ----
  @Query("SELECT * FROM social_posts ORDER BY createdOrderMs DESC")
  suspend fun getAllSocialPosts(): List<SocialPostEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSocialPosts(items: List<SocialPostEntity>)

  @Query("DELETE FROM social_posts WHERE id = :postId")
  suspend fun deleteSocialPost(postId: String)

  @Query("DELETE FROM social_posts")
  suspend fun clearSocialPosts()

  @Transaction
  suspend fun replaceSocialPosts(items: List<SocialPostEntity>) {
    clearSocialPosts()
    if (items.isNotEmpty()) upsertSocialPosts(items)
  }

  // ---- Friendly Challenges ----
  @Query("SELECT * FROM friendly_challenges ORDER BY createdAtMs DESC")
  suspend fun getAllFriendlyChallenges(): List<FriendlyChallengeEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFriendlyChallenges(items: List<FriendlyChallengeEntity>)

  @Query("DELETE FROM friendly_challenges")
  suspend fun clearFriendlyChallenges()

  @Transaction
  suspend fun replaceFriendlyChallenges(items: List<FriendlyChallengeEntity>) {
    clearFriendlyChallenges()
    if (items.isNotEmpty()) upsertFriendlyChallenges(items)
  }

  // ---- Connected Accounts ----
  @Query("SELECT * FROM connected_accounts")
  suspend fun getAllConnectedAccounts(): List<ConnectedAccountEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertConnectedAccounts(items: List<ConnectedAccountEntity>)

  @Query("DELETE FROM connected_accounts")
  suspend fun clearConnectedAccounts()

  // ---- Notifications ----
  @Query("SELECT * FROM notifications ORDER BY createdAtMs DESC")
  suspend fun getAllNotifications(): List<NotificationEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNotifications(items: List<NotificationEntity>)

  @Query("DELETE FROM notifications")
  suspend fun clearNotifications()

  @Transaction
  suspend fun replaceNotifications(items: List<NotificationEntity>) {
    clearNotifications()
    if (items.isNotEmpty()) upsertNotifications(items)
  }

  // ---- App Settings ----
  @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
  suspend fun getAppSettings(): AppSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAppSettings(settings: AppSettingsEntity)

  @Query("DELETE FROM app_settings")
  suspend fun clearAppSettings()

  @Query("DELETE FROM user_profile")
  suspend fun clearUserProfile()

  @Query("DELETE FROM local_accounts")
  suspend fun clearAccounts()

  @Transaction
  suspend fun wipeAllUserData() {
    clearUserProfile()
    clearAccounts()
    clearHabits()
    clearHabitHistory()
    clearMistakes()
    clearDailyActivity()
    clearCategoryStats()
    clearGemTransactions()
    clearQuestionHistory()
    clearCachedQuestions()
    clearAchievements()
    clearDailyQuests()
    clearLessonNodes()
    clearProductivityChallenges()
    clearScratchCards()
    clearPlayers()
    clearSocialPosts()
    clearFriendlyChallenges()
    clearConnectedAccounts()
    clearNotifications()
    clearAppSettings()
  }
}
