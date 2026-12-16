package com.example.data.model

import android.content.Context
import com.example.R
import com.example.auth.OnboardingRole
import com.example.data.local.PasswordHasher
import com.example.ui.theme.AppStrings

data class GoalOption(
  val label: String,
  val isCurrentLegacy: Boolean = false
)

object ProfileFormValidator {

  const val DISPLAY_NAME_MIN = 2
  const val DISPLAY_NAME_MAX = 40
  const val BIO_MAX = 140
  const val TOPICS_MAX = 5

  val everydayGoals: List<String> = listOf(
    "Understand my everyday rights",
    "Read legal documents confidently",
    "Follow law in the news",
    "Protect myself as a consumer, tenant or employee",
    "Help my family or business with legal basics"
  )

  val lawRoleGoals: List<String> = listOf(
    "Judicial Services Exam (PCS-J)",
    "Bar Council & High Court Litigation",
    "Corporate & In-House Legal Counsel",
    "LL.B / Law Student Semester Mastery",
    "General Legal Literacy & Advocacy"
  )

  val suggestedTopics: List<String> = listOf(
    "Everyday Rights",
    "Consumer Protection",
    "Contracts & Agreements",
    "Constitutional Law",
    "Criminal Law (BNS)",
    "Cyber & Digital Safety",
    "Tenancy & Property",
    "Workplace & Family Law",
    "Law in the News"
  )

  val emojiChoices: List<String> = listOf("👩‍⚖️", "👨‍⚖️", "⚖️", "📚", "🏛️", "📜")

  fun goalOptionsForRole(
    role: OnboardingRole?,
    savedGoal: String
  ): List<GoalOption> {
    val base = if (role?.isLawRole == true) lawRoleGoals else everydayGoals
    val trimmedSaved = savedGoal.trim()
    return if (trimmedSaved.isNotBlank() && base.none { it == trimmedSaved }) {
      listOf(GoalOption(label = trimmedSaved, isCurrentLegacy = true)) +
        base.map { GoalOption(label = it) }
    } else {
      base.map { GoalOption(label = it) }
    }
  }

  fun sanitizeDisplayName(raw: String): String =
    PasswordHasher.sanitizeText(raw, DISPLAY_NAME_MAX)

  fun validateDisplayName(raw: String): String? {
    val trimmed = raw.trim().replace(Regex("[\\p{Cntrl}]"), "")
    return when {
      trimmed.length < DISPLAY_NAME_MIN -> "Display name must be at least $DISPLAY_NAME_MIN characters."
      trimmed.length > DISPLAY_NAME_MAX -> "Display name must be $DISPLAY_NAME_MAX characters or fewer."
      else -> null
    }
  }

  fun validateDisplayName(context: Context, raw: String): String? {
    val trimmed = raw.trim().replace(Regex("[\\p{Cntrl}]"), "")
    return when {
      trimmed.length < DISPLAY_NAME_MIN ->
        AppStrings.get(context, R.string.profile_error_name_min, DISPLAY_NAME_MIN)
      trimmed.length > DISPLAY_NAME_MAX ->
        AppStrings.get(context, R.string.profile_error_name_max, DISPLAY_NAME_MAX)
      else -> null
    }
  }

  fun validateBio(raw: String): String? {
    return if (raw.length > BIO_MAX) {
      "Short bio must be $BIO_MAX characters or fewer."
    } else {
      null
    }
  }

  fun validateBio(context: Context, raw: String): String? {
    return if (raw.length > BIO_MAX) {
      AppStrings.get(context, R.string.profile_error_bio_max, BIO_MAX)
    } else {
      null
    }
  }

  fun validateTopics(topics: List<String>): String? {
    return if (topics.size > TOPICS_MAX) {
      "Choose up to $TOPICS_MAX topics."
    } else {
      null
    }
  }

  fun validateTopics(context: Context, topics: List<String>): String? {
    return if (topics.size > TOPICS_MAX) {
      AppStrings.get(context, R.string.profile_error_topics_max, TOPICS_MAX)
    } else {
      null
    }
  }

  fun validateGamerTag(raw: String, isSocialEnabled: Boolean): String? {
    if (!isSocialEnabled) return null
    val cleaned = raw.trim()
    if (cleaned.isBlank()) return "Enter a gamer tag."
    val body = cleaned.removePrefix("@")
    if (body.length < 3) return "Gamer tag must be at least 3 characters."
    return null
  }

  fun validateGamerTag(context: Context, raw: String, isSocialEnabled: Boolean): String? {
    if (!isSocialEnabled) return null
    val cleaned = raw.trim()
    if (cleaned.isBlank()) return AppStrings.get(context, R.string.profile_error_gamertag_empty)
    val body = cleaned.removePrefix("@")
    if (body.length < 3) return AppStrings.get(context, R.string.profile_error_gamertag_min)
    return null
  }

  fun localizedGoalLabel(context: Context, canonicalGoal: String): String = when (canonicalGoal) {
    "Understand my everyday rights" -> AppStrings.get(context, R.string.goal_everyday_rights)
    "Read legal documents confidently" -> AppStrings.get(context, R.string.goal_everyday_documents)
    "Follow law in the news" -> AppStrings.get(context, R.string.goal_everyday_news)
    "Protect myself as a consumer, tenant or employee" -> AppStrings.get(context, R.string.goal_everyday_protect)
    "Help my family or business with legal basics" -> AppStrings.get(context, R.string.goal_everyday_family_business)
    "Judicial Services Exam (PCS-J)" -> AppStrings.get(context, R.string.goal_law_judiciary)
    "Bar Council & High Court Litigation" -> AppStrings.get(context, R.string.goal_law_litigation)
    "Corporate & In-House Legal Counsel" -> AppStrings.get(context, R.string.goal_law_corporate)
    "LL.B / Law Student Semester Mastery" -> AppStrings.get(context, R.string.goal_law_semester)
    "General Legal Literacy & Advocacy" -> AppStrings.get(context, R.string.goal_law_literacy)
    "Judicial Services & High Court Practice" -> AppStrings.get(context, R.string.goal_law_litigation)
    else -> canonicalGoal
  }

  fun localizedTopicLabel(context: Context, canonicalTopic: String): String = when (canonicalTopic) {
    "Everyday Rights" -> AppStrings.get(context, R.string.topic_everyday_rights)
    "Consumer Protection" -> AppStrings.get(context, R.string.topic_consumer_protection)
    "Contracts & Agreements" -> AppStrings.get(context, R.string.topic_contracts_agreements)
    "Constitutional Law" -> AppStrings.get(context, R.string.topic_constitutional_law)
    "Criminal Law (BNS)" -> AppStrings.get(context, R.string.topic_criminal_law_bns)
    "Cyber & Digital Safety" -> AppStrings.get(context, R.string.topic_cyber_safety)
    "Tenancy & Property" -> AppStrings.get(context, R.string.topic_tenancy_property)
    "Workplace & Family Law" -> AppStrings.get(context, R.string.topic_workplace_family)
    "Law in the News" -> AppStrings.get(context, R.string.topic_law_in_news)
    else -> canonicalTopic
  }

  fun isFormValid(
    displayName: String,
    bio: String,
    topics: List<String>,
    gamerTag: String,
    isSocialEnabled: Boolean
  ): Boolean {
    return validateDisplayName(displayName) == null &&
      validateBio(bio) == null &&
      validateTopics(topics) == null &&
      validateGamerTag(gamerTag, isSocialEnabled) == null
  }

  fun hasChanges(
    initialDisplayName: String,
    initialBio: String,
    initialGoal: String,
    initialTopics: List<String>,
    initialAvatarEmoji: String,
    initialAvatarUri: String,
    initialGamerTag: String,
    currentDisplayName: String,
    currentBio: String,
    currentGoal: String,
    currentTopics: List<String>,
    currentAvatarEmoji: String,
    currentAvatarUri: String,
    currentGamerTag: String,
    isSocialEnabled: Boolean
  ): Boolean {
    return sanitizeDisplayName(initialDisplayName) != sanitizeDisplayName(currentDisplayName) ||
      initialBio.trim() != currentBio.trim() ||
      initialGoal.trim() != currentGoal.trim() ||
      initialTopics != currentTopics ||
      initialAvatarEmoji != currentAvatarEmoji ||
      initialAvatarUri != currentAvatarUri ||
      (isSocialEnabled && initialGamerTag.trim() != currentGamerTag.trim())
  }
}
