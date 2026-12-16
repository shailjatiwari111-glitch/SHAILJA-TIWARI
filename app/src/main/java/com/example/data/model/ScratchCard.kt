package com.example.data.model

import android.content.Context
import com.example.R
import com.example.ui.theme.AppStrings

data class ScratchCard(
  val id: Int,
  val cardName: String,
  val mysteryTitle: String,
  val iconEmoji: String,
  val category: LegalCategory,
  val question: LegalQuestion,
  val isScratched: Boolean = false,
  val scratchProgress: Float = 0f,
  val isAnswered: Boolean = false,
  val selectedAnswerIndex: Int = -1,
  val isCorrect: Boolean = false,
  val bonusPoints: Int = 15
) {
  fun localizedCardName(context: Context): String =
    AppStrings.get(context, R.string.scratch_card_label, id, category.localizedTitle(context))

  fun localizedMoralSupport(context: Context): String = if (isCorrect) {
    when (id % 4) {
      1 -> AppStrings.get(context, R.string.scratch_moral_correct_1)
      2 -> AppStrings.get(context, R.string.scratch_moral_correct_2)
      3 -> AppStrings.get(context, R.string.scratch_moral_correct_3)
      else -> AppStrings.get(context, R.string.scratch_moral_correct_0)
    }
  } else {
    when (id % 4) {
      1 -> AppStrings.get(context, R.string.scratch_moral_incorrect_1)
      2 -> AppStrings.get(context, R.string.scratch_moral_incorrect_2)
      3 -> AppStrings.get(context, R.string.scratch_moral_incorrect_3)
      else -> AppStrings.get(context, R.string.scratch_moral_incorrect_0)
    }
  }

  val moralSupportMessage: String
    get() = if (isCorrect) {
      when (id % 4) {
        1 -> "Brilliant advocacy! You analyzed the statutory provision with the precision of a seasoned High Court Counsel."
        2 -> "Outstanding! You cracked this mystery card with pure legal acumen. Your confidence is inspiring!"
        3 -> "Justice served! You've mastered this critical doctrine. One step closer to senior advocate standing!"
        else -> "Magnificent reasoning! You dissected the core principle flawlessly. Keep this momentum!"
      }
    } else {
      when (id % 4) {
        1 -> "Take heart, Counselor! Even the most celebrated judges encounter complex caveats. Every mistake is a stepping stone to mastery."
        2 -> "Great effort! A great advocate is not someone who never errs, but someone who learns the rationale and emerges stronger."
        3 -> "Keep your head high! This was a tricky nuance in the statute. Now you know the precise authority to cite in court!"
        else -> "Don't fret! Legal mastery is built case by case. You're building formidable perseverance."
      }
    }

  companion object {
    fun emojiForCategory(category: LegalCategory): String = when (category) {
      LegalCategory.CONSTITUTION -> "⚖️"
      LegalCategory.CONTRACT_LAW -> "📜"
      LegalCategory.CRIMINAL_LAW -> "🔍"
      LegalCategory.CIVIL_LAW -> "🏛️"
      LegalCategory.LEGAL_RESEARCH -> "📚"
      LegalCategory.LEGAL_DRAFTING -> "✒️"
      LegalCategory.CYBER_LAW -> "🛡️"
      LegalCategory.DEVELOPMENTS -> "🗞️"
      LegalCategory.GENERAL_KNOWLEDGE -> "🎓"
    }

    fun fromQuestion(
      slotId: Int,
      question: LegalQuestion,
      isScratched: Boolean = false,
      scratchProgress: Float = 0f,
      isAnswered: Boolean = false,
      selectedAnswerIndex: Int = -1,
      isCorrect: Boolean = false,
      bonusPoints: Int = 15
    ): ScratchCard {
      val sourceTeaser = question.legalSource
        .substringBefore(";")
        .trim()
        .let { if (it.length > 34) it.take(31).trimEnd() + "..." else it }
        .ifBlank { question.category.subtitle }
      return ScratchCard(
        id = slotId,
        cardName = "Card #$slotId: ${question.category.title}",
        mysteryTitle = sourceTeaser,
        iconEmoji = emojiForCategory(question.category),
        category = question.category,
        question = question,
        isScratched = isScratched,
        scratchProgress = scratchProgress,
        isAnswered = isAnswered,
        selectedAnswerIndex = selectedAnswerIndex,
        isCorrect = isCorrect,
        bonusPoints = bonusPoints
      )
    }
  }
}
