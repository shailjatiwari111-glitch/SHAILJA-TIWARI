package com.example.data.model

import android.content.Context
import com.example.R
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings

enum class Difficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard");

  fun localizedLabel(context: Context): String = when (this) {
    EASY -> AppStrings.get(context, R.string.difficulty_easy)
    MEDIUM -> AppStrings.get(context, R.string.difficulty_medium)
    HARD -> AppStrings.get(context, R.string.difficulty_hard)
  }
}

enum class QuizMode(val label: String, val description: String) {
  CATEGORY("Topic Mastery", "Focused practice in a selected legal subject"),
  RANDOM_MIX("Randomized Mix", "Cross-subject legal sprint from verified cases"),
  TIMED_BLITZ("Courtroom Blitz", "Fast-paced mixed drill under time pressure"),
  MOCK_EXAM("Full Judiciary Mock", "Comprehensive multi-subject benchmark test");

  fun localizedLabel(context: Context): String = when (this) {
    CATEGORY -> AppStrings.get(context, R.string.quiz_mode_category_label)
    RANDOM_MIX -> AppStrings.get(context, R.string.quiz_mode_random_label)
    TIMED_BLITZ -> AppStrings.get(context, R.string.quiz_mode_blitz_label)
    MOCK_EXAM -> AppStrings.get(context, R.string.quiz_mode_mock_label)
  }

  fun localizedDescription(context: Context): String = when (this) {
    CATEGORY -> AppStrings.get(context, R.string.quiz_mode_category_desc)
    RANDOM_MIX -> AppStrings.get(context, R.string.quiz_mode_random_desc)
    TIMED_BLITZ -> AppStrings.get(context, R.string.quiz_mode_blitz_desc)
    MOCK_EXAM -> AppStrings.get(context, R.string.quiz_mode_mock_desc)
  }
}

enum class LegalCategory(
  val title: String,
  val subtitle: String,
  val code: String
) {
  CONSTITUTION(
    "Indian Constitution",
    "Fundamental Rights, Writs & Basic Structure",
    "CONST"
  ),
  CONTRACT_LAW(
    "Contract Law",
    "Agreements, Consent, Consideration & Frustration",
    "CONTRACT"
  ),
  CRIMINAL_LAW(
    "Criminal Law (BNS/BNSS)",
    "BNS 2023, BNSS, BSA Evidence & Defences",
    "CRIMINAL"
  ),
  CIVIL_LAW(
    "Civil Law",
    "CPC, Res Judicata, Pleadings & Injunctions",
    "CIVIL"
  ),
  LEGAL_RESEARCH(
    "Legal Research",
    "Case Precedents, Ratio Decidendi & Citations",
    "RESEARCH"
  ),
  LEGAL_DRAFTING(
    "Legal Drafting",
    "Pleadings, Petitions, Caveats & Affidavits",
    "DRAFTING"
  ),
  CYBER_LAW(
    "Cyber & Data Law",
    "IT Act & Digital Personal Data Protection",
    "CYBER"
  ),
  DEVELOPMENTS(
    "Current Legal Devs",
    "Recent Supreme Court Rulings & Reforms",
    "DEVS"
  ),
  GENERAL_KNOWLEDGE(
    "General Legal Knowledge",
    "Institutions, Legal History & Latin Maxims",
    "GENERAL"
  );

  fun localizedTitle(context: Context): String = when (this) {
    CONSTITUTION -> AppStrings.get(context, R.string.category_constitution_title)
    CONTRACT_LAW -> AppStrings.get(context, R.string.category_contract_title)
    CRIMINAL_LAW -> AppStrings.get(context, R.string.category_criminal_title)
    CIVIL_LAW -> AppStrings.get(context, R.string.category_civil_title)
    LEGAL_RESEARCH -> AppStrings.get(context, R.string.category_research_title)
    LEGAL_DRAFTING -> AppStrings.get(context, R.string.category_drafting_title)
    CYBER_LAW -> AppStrings.get(context, R.string.category_cyber_title)
    DEVELOPMENTS -> AppStrings.get(context, R.string.category_devs_title)
    GENERAL_KNOWLEDGE -> AppStrings.get(context, R.string.category_general_title)
  }

  fun localizedSubtitle(context: Context): String = when (this) {
    CONSTITUTION -> AppStrings.get(context, R.string.category_constitution_sub)
    CONTRACT_LAW -> AppStrings.get(context, R.string.category_contract_sub)
    CRIMINAL_LAW -> AppStrings.get(context, R.string.category_criminal_sub)
    CIVIL_LAW -> AppStrings.get(context, R.string.category_civil_sub)
    LEGAL_RESEARCH -> AppStrings.get(context, R.string.category_research_sub)
    LEGAL_DRAFTING -> AppStrings.get(context, R.string.category_drafting_sub)
    CYBER_LAW -> AppStrings.get(context, R.string.category_cyber_sub)
    DEVELOPMENTS -> AppStrings.get(context, R.string.category_devs_sub)
    GENERAL_KNOWLEDGE -> AppStrings.get(context, R.string.category_general_sub)
  }
}

data class LegalQuestion(
  val id: String,
  val category: LegalCategory,
  val questionText: String,
  val options: List<String>,
  val correctAnswerIndex: Int,
  val explanation: String,
  val legalSource: String,
  val difficulty: Difficulty = Difficulty.MEDIUM,
  val hint: String = "",
  val verifiedDate: String = "2026-10-15",
  val topicTag: String = "",
  val questionTextHi: String? = null,
  val optionsHi: List<String>? = null,
  val explanationHi: String? = null,
  val hintHi: String? = null,
  val legalSourceHi: String? = null
) {
  fun localizedQuestionText(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !questionTextHi.isNullOrBlank()) questionTextHi else questionText

  fun localizedOptions(language: AppLanguage): List<String> =
    if (language == AppLanguage.HINDI && !optionsHi.isNullOrEmpty() && optionsHi.size == options.size) {
      optionsHi
    } else {
      options
    }

  fun localizedExplanation(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !explanationHi.isNullOrBlank()) explanationHi else explanation

  fun localizedHint(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !hintHi.isNullOrBlank()) hintHi else hint

  fun localizedLegalSource(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !legalSourceHi.isNullOrBlank()) legalSourceHi else legalSource
}

enum class HabitTimeSlot(val label: String, val timeRange: String) {
  MORNING("Morning", "6:00 AM – 9:00 AM"),
  AFTERNOON("Afternoon", "12:00 PM – 3:00 PM"),
  EVENING("Evening", "5:00 PM – 8:00 PM"),
  NIGHT("Night", "9:00 PM – 11:30 PM");

  fun localizedLabel(context: Context): String = when (this) {
    MORNING -> AppStrings.get(context, R.string.habit_slot_morning)
    AFTERNOON -> AppStrings.get(context, R.string.habit_slot_afternoon)
    EVENING -> AppStrings.get(context, R.string.habit_slot_evening)
    NIGHT -> AppStrings.get(context, R.string.habit_slot_night)
  }
}

data class DailyHabit(
  val id: String,
  val title: String,
  val description: String,
  val timeSlot: HabitTimeSlot,
  val isCompleted: Boolean = false,
  val streakDays: Int = 0
) {
  fun localizedTitle(context: Context): String = when (id) {
    "habit_morning_stretch" -> AppStrings.get(context, R.string.habit_morning_stretch_title)
    "habit_morning_breathe" -> AppStrings.get(context, R.string.habit_morning_breathe_title)
    "habit_afternoon_hydration" -> AppStrings.get(context, R.string.habit_afternoon_hydration_title)
    "habit_evening_study" -> AppStrings.get(context, R.string.habit_evening_study_title)
    "habit_night_reflection" -> AppStrings.get(context, R.string.habit_night_reflection_title)
    else -> title
  }

  fun localizedDescription(context: Context): String = when (id) {
    "habit_morning_stretch" -> AppStrings.get(context, R.string.habit_morning_stretch_desc)
    "habit_morning_breathe" -> AppStrings.get(context, R.string.habit_morning_breathe_desc)
    "habit_afternoon_hydration" -> AppStrings.get(context, R.string.habit_afternoon_hydration_desc)
    "habit_evening_study" -> AppStrings.get(context, R.string.habit_evening_study_desc)
    "habit_night_reflection" -> AppStrings.get(context, R.string.habit_night_reflection_desc)
    else -> description
  }
}

data class ProductivityChallenge(
  val id: String,
  val title: String,
  val description: String,
  val durationMinutes: Int,
  val difficulty: Difficulty,
  val points: Int,
  val isCompleted: Boolean = false,
  val category: String = "Challenge"
) {
  fun localizedTitle(context: Context): String = when (id) {
    "chal_quick_quiz" -> AppStrings.get(context, R.string.challenge_quick_quiz_title)
    "chal_mistake_review" -> AppStrings.get(context, R.string.challenge_mistake_review_title)
    "chal_contract_deep_dive" -> AppStrings.get(context, R.string.challenge_contract_deep_dive_title)
    "chal_focused_session" -> AppStrings.get(context, R.string.challenge_focused_session_title)
    else -> title
  }

  fun localizedDescription(context: Context): String = when (id) {
    "chal_quick_quiz" -> AppStrings.get(context, R.string.challenge_quick_quiz_desc)
    "chal_mistake_review" -> AppStrings.get(context, R.string.challenge_mistake_review_desc)
    "chal_contract_deep_dive" -> AppStrings.get(context, R.string.challenge_contract_deep_dive_desc)
    "chal_focused_session" -> AppStrings.get(context, R.string.challenge_focused_session_desc)
    else -> description
  }
}

data class MistakeItem(
  val question: LegalQuestion,
  val wrongAnswerIndex: Int,
  val missedCount: Int = 1,
  val lastAttemptTimestamp: Long = System.currentTimeMillis(),
  val isMastered: Boolean = false,
  val easeFactor: Float = 2.5f,
  val intervalDays: Int = 1,
  val repetitions: Int = 0,
  val nextReviewEpochDay: Long = 0L,
  val consecutiveCorrect: Int = 0
)

data class DailyActivity(
  val epochDay: Long,
  val dayLabel: String,
  val xpEarned: Int = 0,
  val questionsAnswered: Int = 0,
  val habitsCompleted: Int = 0
)

data class CategoryPerformance(
  val category: LegalCategory,
  val attempted: Int = 0,
  val correct: Int = 0
) {
  val accuracyPercent: Int
    get() = if (attempted > 0) ((correct.toFloat() / attempted) * 100).toInt() else 0
}

data class GemTransaction(
  val id: String,
  val amountDelta: Int,
  val balanceAfter: Int,
  val reason: String,
  val createdAtMs: Long = System.currentTimeMillis()
)

data class QuestionHistoryItem(
  val id: String,
  val questionId: String,
  val categoryName: String,
  val isCorrect: Boolean,
  val modeLabel: String,
  val answeredAtMs: Long = System.currentTimeMillis()
)

data class UserProfile(
  val id: String = "current_user",
  val displayName: String = "Advocate",
  val email: String = "",
  val goal: String = "Judicial Services & High Court Practice",
  val totalPoints: Int = 0,
  val level: Int = 1,
  val streakDays: Int = 0,
  val hearts: Int = 5,
  val maxHearts: Int = 5,
  val gems: Int = 100,
  val currentLeague: String = "Bronze League",
  val streakFreezeCount: Int = 0,
  val hasDoubleXp: Boolean = false,
  val isGuest: Boolean = false,
  val isPro: Boolean = false,
  val proPlanTitle: String? = "100% Free Open Access",
  val unlockedPackIds: Set<String> = setOf("pack_bns_2024", "pack_pcs_j_mock", "pack_court_drafting"),
  val avatarEmoji: String = "👩‍⚖️",
  val avatarUri: String = "",
  val lastHeartUpdateMs: Long = System.currentTimeMillis(),
  val lastActiveEpochDay: Long = 0L,
  val lastScratchEpochDay: Long = 0L,
  val weeklyStudyGoalQuestions: Int = 25
) {
  val levelTitle: String
    get() = when (level) {
      1 -> "Junior Associate"
      2 -> "Associate Advocate"
      3 -> "Senior Associate"
      4 -> "Partner"
      5 -> "Senior Advocate"
      else -> "Chief Legal Counsel"
    }

  fun localizedLevelTitle(context: Context): String = when (level) {
    1 -> AppStrings.get(context, R.string.level_title_1)
    2 -> AppStrings.get(context, R.string.level_title_2)
    3 -> AppStrings.get(context, R.string.level_title_3)
    4 -> AppStrings.get(context, R.string.level_title_4)
    5 -> AppStrings.get(context, R.string.level_title_5)
    else -> AppStrings.get(context, R.string.level_title_6)
  }

  val pointsToNextLevel: Int
    get() = LevelCurve.xpToNext(totalPoints)
}

data class LeaderboardItem(
  val rank: Int,
  val name: String,
  val points: Int,
  val streak: Int,
  val challengesCompleted: Int,
  val isCurrentUser: Boolean = false,
  val badgeTitle: String = "Advocate"
)

data class Achievement(
  val id: String,
  val title: String,
  val description: String,
  val points: Int,
  val isUnlocked: Boolean,
  val iconSymbol: String
) {
  fun localizedTitle(context: Context): String = when (id) {
    "ach_first_verdict" -> AppStrings.get(context, R.string.ach_first_verdict_title)
    "ach_const_scholar" -> AppStrings.get(context, R.string.ach_const_scholar_title)
    "ach_consistency" -> AppStrings.get(context, R.string.ach_consistency_title)
    "ach_mistake_master" -> AppStrings.get(context, R.string.ach_mistake_master_title)
    "ach_wellness" -> AppStrings.get(context, R.string.ach_wellness_title)
    "ach_bar_ace" -> AppStrings.get(context, R.string.ach_bar_ace_title)
    else -> title
  }

  fun localizedDescription(context: Context): String = when (id) {
    "ach_first_verdict" -> AppStrings.get(context, R.string.ach_first_verdict_desc)
    "ach_const_scholar" -> AppStrings.get(context, R.string.ach_const_scholar_desc)
    "ach_consistency" -> AppStrings.get(context, R.string.ach_consistency_desc)
    "ach_mistake_master" -> AppStrings.get(context, R.string.ach_mistake_master_desc)
    "ach_wellness" -> AppStrings.get(context, R.string.ach_wellness_desc)
    "ach_bar_ace" -> AppStrings.get(context, R.string.ach_bar_ace_desc)
    else -> description
  }
}

fun localizedLeagueName(context: Context, leagueName: String): String = when (leagueName.trim()) {
  "Bronze League" -> AppStrings.get(context, R.string.league_bronze)
  "Silver League" -> AppStrings.get(context, R.string.league_silver)
  "Gold League" -> AppStrings.get(context, R.string.league_gold)
  "Sapphire League" -> AppStrings.get(context, R.string.league_sapphire)
  "Diamond League" -> AppStrings.get(context, R.string.league_diamond)
  "Bronze Bar" -> AppStrings.get(context, R.string.league_bronze_bar)
  else -> leagueName
}

fun localizedCategoryName(context: Context, rawName: String): String {
  val trimmed = rawName.trim()
  val matched = LegalCategory.entries.firstOrNull {
    it.name.equals(trimmed, ignoreCase = true) ||
      it.title.equals(trimmed, ignoreCase = true) ||
      it.code.equals(trimmed, ignoreCase = true)
  }
  if (matched != null) return matched.localizedTitle(context)
  if (trimmed.equals("Spot the Risk", ignoreCase = true)) {
    return AppStrings.get(context, R.string.gem_reason_spot_risk)
  }
  return rawName
}

fun localizedQuizModeLabel(context: Context, rawLabel: String): String {
  val trimmed = rawLabel.trim()
  val matched = QuizMode.entries.firstOrNull {
    it.name.equals(trimmed, ignoreCase = true) ||
      it.label.equals(trimmed, ignoreCase = true)
  }
  if (matched != null) return matched.localizedLabel(context)
  return when {
    trimmed.equals("5-Min Drill", ignoreCase = true) -> AppStrings.get(context, R.string.vm_daily_drill_mode)
    trimmed.equals("SM-2 Revision", ignoreCase = true) -> AppStrings.get(context, R.string.vm_mistake_revision_mode)
    trimmed.equals("Skill Tree", ignoreCase = true) -> AppStrings.get(context, R.string.vm_skill_tree_mode)
    trimmed.equals("Friendly Duel", ignoreCase = true) -> AppStrings.get(context, R.string.vm_friendly_duel_mode)
    trimmed.equals("Spot the Risk", ignoreCase = true) -> AppStrings.get(context, R.string.gem_reason_spot_risk)
    trimmed.equals("Daily Scratch Card", ignoreCase = true) -> AppStrings.get(context, R.string.gem_reason_scratch_card)
    trimmed.startsWith("Objection! Courtroom Blitz", ignoreCase = true) -> {
      val count = Regex("\\((\\d+)\\s*dockets?\\)", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()
      if (count != null) AppStrings.get(context, R.string.vm_courtroom_blitz_title, count)
      else AppStrings.get(context, R.string.gem_reason_courtroom_blitz)
    }
    else -> rawLabel
  }
}

fun localizedLevelTitle(context: Context, level: Int, rawTitle: String = ""): String {
  val trimmed = rawTitle.trim()
  if (trimmed.equals("Legal Eagle", ignoreCase = true)) {
    return AppStrings.get(context, R.string.level_title_default)
  }
  if (trimmed.equals("Advocate", ignoreCase = true)) {
    return AppStrings.get(context, R.string.common_advocate)
  }
  return when (level) {
    1 -> AppStrings.get(context, R.string.level_title_1)
    2 -> AppStrings.get(context, R.string.level_title_2)
    3 -> AppStrings.get(context, R.string.level_title_3)
    4 -> AppStrings.get(context, R.string.level_title_4)
    5 -> AppStrings.get(context, R.string.level_title_5)
    else -> if (level > 5) AppStrings.get(context, R.string.level_title_6) else rawTitle.ifBlank { AppStrings.get(context, R.string.common_advocate) }
  }
}

fun localizedGemReason(context: Context, rawReason: String): String {
  val trimmed = rawReason.trim()
  return when {
    trimmed == "Correct legal answer" -> AppStrings.get(context, R.string.gem_reason_correct_answer)
    trimmed.startsWith("Correct answer (") && trimmed.endsWith(")") -> {
      val inner = trimmed.removePrefix("Correct answer (").removeSuffix(")")
      AppStrings.get(context, R.string.gem_reason_correct_answer_arg, localizedCategoryName(context, inner))
    }
    trimmed.startsWith("Redeemed: ") -> {
      val itemTitle = trimmed.removePrefix("Redeemed: ")
      val localizedItem = when (itemTitle) {
        "Full Hearts Refill" -> AppStrings.get(context, R.string.shop_refill_hearts_title)
        "Streak Freeze" -> AppStrings.get(context, R.string.shop_streak_freeze_title)
        "Double XP Boost" -> AppStrings.get(context, R.string.shop_double_xp_title)
        "Bonus Mystery Cards Pack" -> AppStrings.get(context, R.string.shop_bonus_scratch_title)
        "Golden Senior Advocate Badge" -> AppStrings.get(context, R.string.shop_gold_robes_title)
        else -> itemTitle
      }
      AppStrings.get(context, R.string.gem_reason_redeemed, localizedItem)
    }
    trimmed.startsWith("Daily Quest: ") -> {
      val questTitle = trimmed.removePrefix("Daily Quest: ")
      val localizedQuest = when (questTitle) {
        "Scratch 1 Mystery Legal Card" -> AppStrings.get(context, R.string.quest_scratch_title)
        "Solve 5 Legal Questions" -> AppStrings.get(context, R.string.quest_solve_5_title)
        "Complete 3 Daily Study Routines" -> AppStrings.get(context, R.string.quest_habits_title)
        else -> questTitle
      }
      AppStrings.get(context, R.string.gem_reason_daily_quest, localizedQuest)
    }
    trimmed == "Unit Node Completed" -> AppStrings.get(context, R.string.gem_reason_node_completed)
    trimmed == "Challenge Duel Victory" -> AppStrings.get(context, R.string.gem_reason_duel_victory)
    trimmed == "Challenge Duel Participation" -> AppStrings.get(context, R.string.gem_reason_duel_participation)
    trimmed.startsWith("Objection! Courtroom Blitz", ignoreCase = true) -> {
      val count = Regex("\\((\\d+)\\s*dockets?\\)", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()
      if (count != null) AppStrings.get(context, R.string.vm_courtroom_blitz_title, count)
      else AppStrings.get(context, R.string.gem_reason_courtroom_blitz)
    }
    trimmed == "Spot the Risk" -> AppStrings.get(context, R.string.gem_reason_spot_risk)
    trimmed == "Daily Scratch Card" -> AppStrings.get(context, R.string.gem_reason_scratch_card)
    trimmed == "Study bonus gems" -> AppStrings.get(context, R.string.gem_reason_bonus_reward)
    trimmed == "Study Reward" -> AppStrings.get(context, R.string.gem_reason_bonus_default)
    else -> rawReason
  }
}
