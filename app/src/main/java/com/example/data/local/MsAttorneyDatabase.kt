package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    UserProfileEntity::class,
    LocalAccountEntity::class,
    HabitEntity::class,
    HabitHistoryEntity::class,
    MistakeEntity::class,
    DailyActivityEntity::class,
    CategoryStatEntity::class,
    GemTransactionEntity::class,
    QuestionHistoryEntity::class,
    CachedQuestionEntity::class,
    AchievementEntity::class,
    DailyQuestEntity::class,
    LessonNodeEntity::class,
    ProductivityChallengeEntity::class,
    ScratchCardStateEntity::class,
    PlayerEntity::class,
    SocialPostEntity::class,
    FriendlyChallengeEntity::class,
    ConnectedAccountEntity::class,
    NotificationEntity::class,
    AppSettingsEntity::class
  ],
  version = 2,
  exportSchema = false
)
abstract class MsAttorneyDatabase : RoomDatabase() {
  abstract fun dao(): MsAttorneyDao

  companion object {
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE user_profile ADD COLUMN avatarUri TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN lastScratchEpochDay INTEGER NOT NULL DEFAULT 0")

        db.execSQL("ALTER TABLE mistakes ADD COLUMN easeFactor REAL NOT NULL DEFAULT 2.5")
        db.execSQL("ALTER TABLE mistakes ADD COLUMN intervalDays INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE mistakes ADD COLUMN repetitions INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE mistakes ADD COLUMN nextReviewEpochDay INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE mistakes ADD COLUMN consecutiveCorrect INTEGER NOT NULL DEFAULT 0")

        db.execSQL("ALTER TABLE app_settings ADD COLUMN dailyReminderEnabled INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 20")
        db.execSQL("ALTER TABLE app_settings ADD COLUMN reminderMinute INTEGER NOT NULL DEFAULT 0")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS habit_history (
            id TEXT NOT NULL PRIMARY KEY,
            habitId TEXT NOT NULL,
            epochDay INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS gem_transactions (
            id TEXT NOT NULL PRIMARY KEY,
            amountDelta INTEGER NOT NULL,
            balanceAfter INTEGER NOT NULL,
            reason TEXT NOT NULL,
            createdAtMs INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS question_history (
            id TEXT NOT NULL PRIMARY KEY,
            questionId TEXT NOT NULL,
            categoryName TEXT NOT NULL,
            isCorrect INTEGER NOT NULL,
            modeLabel TEXT NOT NULL,
            answeredAtMs INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS cached_questions (
            id TEXT NOT NULL PRIMARY KEY,
            categoryName TEXT NOT NULL,
            questionText TEXT NOT NULL,
            optionsJson TEXT NOT NULL,
            correctAnswerIndex INTEGER NOT NULL,
            explanation TEXT NOT NULL,
            legalSource TEXT NOT NULL,
            difficultyName TEXT NOT NULL,
            hint TEXT NOT NULL,
            verifiedDate TEXT NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    @Volatile
    private var INSTANCE: MsAttorneyDatabase? = null

    fun getInstance(context: Context): MsAttorneyDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          MsAttorneyDatabase::class.java,
          "ms_attorney_db"
        )
          .addMigrations(MIGRATION_1_2)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
