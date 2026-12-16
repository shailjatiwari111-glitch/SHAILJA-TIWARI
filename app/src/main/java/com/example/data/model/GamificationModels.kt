package com.example.data.model

import android.content.Context
import com.example.R
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings

enum class PathTrack(val label: String) {
  KNOW_YOUR_LAW("Know Your Law"),
  DOCKET("Docket"),
  CHAMBERS("Chambers");

  fun localizedLabel(context: Context): String = when (this) {
    KNOW_YOUR_LAW -> AppStrings.get(context, R.string.track_know_your_law)
    DOCKET -> AppStrings.get(context, R.string.track_docket)
    CHAMBERS -> AppStrings.get(context, R.string.track_chambers)
  }
}

enum class LessonType {
  WORD,
  DOCUMENT,
  CONCEPT,
  RIGHTS,
  NEWS,
  STATUTE,
  CASE
}

data class LessonNode(
  val id: String,
  val title: String,
  val subtitle: String,
  val iconEmoji: String,
  val category: LegalCategory,
  val crowns: Int = 1,
  val maxCrowns: Int = 3,
  val isCompleted: Boolean = false,
  val isCurrentActive: Boolean = false,
  val isLocked: Boolean = false,
  val xpReward: Int = 15,
  val gemsReward: Int = 10,
  val topicTag: String? = null,
  val lessonType: LessonType = LessonType.CONCEPT,
  val titleHi: String? = null,
  val subtitleHi: String? = null
) {
  fun localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !titleHi.isNullOrBlank()) titleHi else title

  fun localizedSubtitle(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !subtitleHi.isNullOrBlank()) subtitleHi else subtitle
}

data class LegalLearningUnit(
  val unitNumber: Int,
  val title: String,
  val description: String,
  val bannerEmoji: String,
  val themeColor: Long,
  val lessons: List<LessonNode>,
  val track: PathTrack = PathTrack.CHAMBERS,
  val titleHi: String? = null,
  val descriptionHi: String? = null
) {
  fun localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !titleHi.isNullOrBlank()) titleHi else title

  fun localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !descriptionHi.isNullOrBlank()) descriptionHi else description
}

data class DailyQuest(
  val id: String,
  val title: String,
  val iconEmoji: String,
  val currentProgress: Int,
  val targetProgress: Int,
  val gemReward: Int,
  val isClaimed: Boolean = false
) {
  val isCompleted: Boolean get() = currentProgress >= targetProgress

  fun localizedTitle(context: Context): String = when (id) {
    "quest_scratch" -> AppStrings.get(context, R.string.quest_scratch_title)
    "quest_solve_5" -> AppStrings.get(context, R.string.quest_solve_5_title)
    "quest_habits" -> AppStrings.get(context, R.string.quest_habits_title)
    else -> title
  }
}

data class GemShopItem(
  val id: String,
  val title: String,
  val description: String,
  val gemCost: Int,
  val iconEmoji: String,
  val badgeText: String? = null
) {
  fun localizedTitle(context: Context): String = when (id) {
    "item_refill_hearts" -> AppStrings.get(context, R.string.shop_refill_hearts_title)
    "item_streak_freeze" -> AppStrings.get(context, R.string.shop_streak_freeze_title)
    "item_double_xp" -> AppStrings.get(context, R.string.shop_double_xp_title)
    "item_bonus_scratch" -> AppStrings.get(context, R.string.shop_bonus_scratch_title)
    "item_gold_robes" -> AppStrings.get(context, R.string.shop_gold_robes_title)
    else -> title
  }

  fun localizedDescription(context: Context): String = when (id) {
    "item_refill_hearts" -> AppStrings.get(context, R.string.shop_refill_hearts_desc)
    "item_streak_freeze" -> AppStrings.get(context, R.string.shop_streak_freeze_desc)
    "item_double_xp" -> AppStrings.get(context, R.string.shop_double_xp_desc)
    "item_bonus_scratch" -> AppStrings.get(context, R.string.shop_bonus_scratch_desc)
    "item_gold_robes" -> AppStrings.get(context, R.string.shop_gold_robes_desc)
    else -> description
  }

  fun localizedBadge(context: Context): String? = when (id) {
    "item_refill_hearts" -> AppStrings.get(context, R.string.shop_refill_hearts_badge)
    "item_streak_freeze" -> AppStrings.get(context, R.string.shop_streak_freeze_badge)
    "item_double_xp" -> AppStrings.get(context, R.string.shop_double_xp_badge)
    "item_bonus_scratch" -> badgeText
    "item_gold_robes" -> AppStrings.get(context, R.string.shop_gold_robes_badge)
    else -> badgeText
  }
}
