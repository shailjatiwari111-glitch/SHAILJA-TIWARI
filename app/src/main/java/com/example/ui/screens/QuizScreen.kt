package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.ads.SmartBannerAd
import com.example.data.model.Difficulty
import com.example.data.model.LegalQuestion
import com.example.data.model.localizedCategoryName
import com.example.data.model.localizedQuizModeLabel
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import com.example.ui.viewmodel.QuizUiState

@Composable
fun QuizScreen(
  quizState: QuizUiState,
  hearts: Int = 5,
  gems: Int = 450,
  isProUser: Boolean = false,
  onSelectOption: (Int) -> Unit,
  onSubmitAnswer: () -> Unit,
  onNextQuestion: () -> Unit,
  onToggleHint: () -> Unit,
  onRestartQuiz: () -> Unit,
  onNavigateToMistakes: () -> Unit,
  onOpenProStore: () -> Unit = {},
  onOpenHeartsDialog: () -> Unit = {},
  onAskAiBot: (LegalQuestion) -> Unit = {}
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val currentQuestion = quizState.currentQuestion
  val localizedActiveTitle = localizedQuizModeLabel(
    context,
    localizedCategoryName(context, quizState.activeCategoryTitle)
  )

  if (quizState.isQuizCompleted || currentQuestion == null) {
    QuizCompletionView(
      score = quizState.sessionScore,
      categoryTitle = localizedActiveTitle,
      onRestart = onRestartQuiz,
      onReviewMistakes = onNavigateToMistakes
    )
    return
  }

  if (FeatureFlags.enableHeartsLimit && hearts <= 0 && !quizState.isMistakeRetry) {
    OutOfHeartsQuizView(
      onRefillHearts = onOpenHeartsDialog,
      onPracticeMistakes = onNavigateToMistakes
    )
    return
  }

  val totalQuestions = quizState.questions.size
  val currentIndex = quizState.currentIndex
  val progress = (currentIndex + 1).toFloat() / totalQuestions
  val topicAccent = colors.topicAccent(currentQuestion.category)
  val topicContainer = colors.topicContainer(currentQuestion.category)
  val onTopicContainer = colors.onTopicContainer(currentQuestion.category)
  val localizedOptions = currentQuestion.localizedOptions(currentLanguage)
  val localizedHint = currentQuestion.localizedHint(currentLanguage)
  val hasHindiQuestion = !currentQuestion.questionTextHi.isNullOrBlank()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
  ) {
    // 1. Top Header with Category and Difficulty
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(topicContainer)
            .border(1.dp, topicAccent, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Gavel,
            contentDescription = null,
            tint = onTopicContainer,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = localizedActiveTitle,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
      }

      Spacer(modifier = Modifier.width(8.dp))
      DifficultyBadge(difficulty = currentQuestion.difficulty)
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Lesson Progress Bar with Hearts Display
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = stringResource(R.string.quiz_lesson_of, currentIndex + 1, totalQuestions),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textSecondary
      )

      if (FeatureFlags.enableHeartsLimit) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.surfaceRaised,
          border = MsAttorneyTheme.cardBorder()
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Favorite,
              contentDescription = stringResource(R.string.quiz_hearts_cd),
              tint = colors.textPrimary,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "$hearts",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.streakChipBg,
          border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.45f))
        ) {
          Text(
            text = stringResource(R.string.quiz_xp_value, quizState.sessionScore),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.streakChipFg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Topic-accented quiz progress bar
    LinearProgressIndicator(
      progress = { progress },
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(4.dp)),
      color = topicAccent,
      trackColor = colors.borderSubtle
    )

    if (currentLanguage == AppLanguage.HINDI && !hasHindiQuestion) {
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.goldContainer,
        border = BorderStroke(1.dp, colors.accentGold),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hindi_english_only_chip")
      ) {
        Text(
          text = stringResource(R.string.brief_english_only_notice),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.onGoldContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // 2. Question Prompt Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp)),
      colors = CardDefaults.cardColors(containerColor = colors.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Text(
          text = currentQuestion.localizedQuestionText(currentLanguage),
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
          lineHeight = 24.sp,
          color = colors.textPrimary
        )

        if (localizedHint.isNotBlank()) {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable { onToggleHint() }
              .padding(vertical = 4.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Lightbulb,
              contentDescription = stringResource(R.string.onboarding_hint_cd),
              tint = colors.infoAccent,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (quizState.showHint) stringResource(R.string.quiz_hide_hint) else stringResource(R.string.quiz_need_hint),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.infoAccent
            )
          }

          if (quizState.showHint) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceRaised)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                .padding(10.dp)
            ) {
              Text(
                text = stringResource(R.string.quiz_hint_prefix, localizedHint),
                fontSize = 12.sp,
                color = colors.textPrimary
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 3. Four Selectable Answer Options
    localizedOptions.forEachIndexed { index, optionText ->
      val isSelected = quizState.selectedOptionIndex == index
      val isSubmitted = quizState.isSubmitted
      val isCorrectOption = index == currentQuestion.correctAnswerIndex

      val borderColor = when {
        isSubmitted && isCorrectOption -> colors.success
        isSubmitted && isSelected && !isCorrectOption -> colors.error
        isSelected -> colors.border
        else -> colors.borderSubtle
      }

      val containerColor = when {
        isSubmitted && isCorrectOption -> colors.successContainer
        isSubmitted && isSelected && !isCorrectOption -> colors.errorContainer
        isSelected -> colors.surfaceRaised
        else -> colors.surface
      }

      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 5.dp)
          .clip(RoundedCornerShape(12.dp))
          .accessibleFocusRing(RoundedCornerShape(12.dp))
          .border(
            width = if (isSelected || (isSubmitted && isCorrectOption)) 2.dp else 1.dp,
            color = borderColor,
            shape = RoundedCornerShape(12.dp)
          )
          .clickable(enabled = !isSubmitted) { onSelectOption(index) }
          .testTag("quiz_option_$index"),
        color = containerColor
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val optionLetter = ('A' + index).toString()
          val selectedBadgeBg = if (colors.isDark) colors.infoAccent else DeepNavy
          val selectedBadgeFg = if (colors.isDark) DeepNavy else WarmIvory
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(
                when {
                  isSubmitted && isCorrectOption -> colors.success
                  isSubmitted && isSelected && !isCorrectOption -> colors.error
                  isSelected -> selectedBadgeBg
                  else -> colors.surfaceRaised
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            if (isSubmitted && isCorrectOption) {
              Icon(Icons.Default.Check, contentDescription = stringResource(R.string.quiz_correct_option_cd), tint = colors.onSuccess, modifier = Modifier.size(16.dp))
            } else if (isSubmitted && isSelected && !isCorrectOption) {
              Icon(Icons.Default.Close, contentDescription = stringResource(R.string.quiz_incorrect_option_cd), tint = colors.onError, modifier = Modifier.size(16.dp))
            } else {
              Text(
                text = optionLetter,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) selectedBadgeFg else colors.textPrimary
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          Text(
            text = optionText,
            fontSize = 14.sp,
            color = when {
              isSubmitted && isCorrectOption -> colors.onSuccessContainer
              isSubmitted && isSelected && !isCorrectOption -> colors.onErrorContainer
              else -> colors.textPrimary
            },
            fontWeight = if (isSelected || (isSubmitted && isCorrectOption)) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 4. Primary Action: Submit Answer (Antique Gold fill + Deep Navy text)
    if (!quizState.isSubmitted) {
      Button(
        onClick = onSubmitAnswer,
        enabled = quizState.selectedOptionIndex != -1,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .accessibleFocusRing(RoundedCornerShape(12.dp))
          .testTag("submit_answer_button"),
        colors = MsAttorneyTheme.primaryButtonColors(),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text(
          text = stringResource(R.string.quiz_submit_answer),
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }

    // 5. Post-Submission Feedback Card (Accessible semantic containers + icons + text)
    AnimatedVisibility(
      visible = quizState.isSubmitted,
      enter = fadeIn() + slideInVertically()
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp)
          .clip(RoundedCornerShape(16.dp))
          .border(
            width = 1.5.dp,
            color = if (quizState.isCorrect) colors.success.copy(alpha = 0.6f) else colors.error.copy(alpha = 0.6f),
            shape = RoundedCornerShape(16.dp)
          ),
        colors = CardDefaults.cardColors(
          containerColor = if (quizState.isCorrect) colors.successContainer else colors.errorContainer
        )
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (quizState.isCorrect) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = if (quizState.isCorrect) {
                stringResource(R.string.quiz_correct_answer_label)
              } else {
                stringResource(R.string.quiz_incorrect_answer_label)
              },
              tint = if (quizState.isCorrect) colors.onSuccessContainer else colors.onErrorContainer,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              val unavailableLabel = stringResource(R.string.quiz_unavailable)
              val correctAnswerText = localizedOptions.getOrElse(currentQuestion.correctAnswerIndex) { unavailableLabel }
              Text(
                text = if (quizState.isCorrect) {
                  if (FeatureFlags.enableGemShop || FeatureFlags.enableGemLedger) {
                    stringResource(R.string.quiz_nicely_done_gems)
                  } else {
                    stringResource(R.string.quiz_nicely_done)
                  }
                } else {
                  stringResource(R.string.quiz_correct_solution_header)
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (quizState.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
              Text(
                text = if (quizState.isCorrect) {
                  stringResource(R.string.quiz_building_mastery)
                } else if (FeatureFlags.enableHeartsLimit) {
                  stringResource(R.string.quiz_answer_lost_heart, correctAnswerText)
                } else {
                  stringResource(R.string.quiz_answer_label, correctAnswerText)
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (quizState.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = stringResource(R.string.quiz_concept_rationale),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = currentQuestion.localizedExplanation(currentLanguage),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = colors.textPrimary
          )

          Spacer(modifier = Modifier.height(8.dp))

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(colors.surfaceRaised)
              .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
              .padding(8.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = topicAccent,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.quiz_source_prefix, currentQuestion.localizedLegalSource(currentLanguage)),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Deepened Semantic Continue Button (#15803D / #B91C1C + WarmIvory text >= 4.65:1)
          Button(
            onClick = onNextQuestion,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp))
              .testTag("next_question_button"),
            colors = if (quizState.isCorrect) MsAttorneyTheme.successButtonColors() else MsAttorneyTheme.errorButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(
              imageVector = if (quizState.isCorrect) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (currentIndex + 1 < totalQuestions) {
                stringResource(R.string.quiz_continue_cta)
              } else {
                stringResource(R.string.quiz_complete_lesson_cta)
              },
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Secondary Outlined CTA
          OutlinedButton(
            onClick = { onAskAiBot(currentQuestion) },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp))
              .testTag("quiz_ask_ai_button"),
            shape = RoundedCornerShape(12.dp),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder()
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.infoAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.quiz_ask_ai_explain),
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(R.string.quiz_edu_disclaimer),
        fontSize = 10.sp,
        color = colors.textSecondary,
        modifier = Modifier.padding(horizontal = 4.dp)
      )

      if (FeatureFlags.enableGemShop || FeatureFlags.enableScratchCards) {
        Spacer(modifier = Modifier.height(10.dp))

        SmartBannerAd(
          isProUser = isProUser,
          onUpgradeClick = onOpenProStore
        )
      }
    }
  }
}

@Composable
private fun QuizCompletionView(
  score: Int,
  categoryTitle: String,
  onRestart: () -> Unit,
  onReviewMistakes: () -> Unit
) {
  val colors = MsAttorneyTheme.colors

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
        .size(80.dp)
        .clip(CircleShape)
        .background(colors.surfaceRaised)
        .border(1.dp, colors.borderSubtle, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.Default.EmojiEvents,
        contentDescription = stringResource(R.string.quiz_trophy_cd),
        tint = colors.infoAccent,
        modifier = Modifier.size(44.dp)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = stringResource(R.string.quiz_challenge_completed),
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      color = colors.textPrimary,
      textAlign = TextAlign.Center
    )

    Text(
      text = stringResource(R.string.quiz_solved_sprint, categoryTitle),
      fontSize = 13.sp,
      color = colors.textSecondary,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(18.dp))

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = colors.surface),
      border = MsAttorneyTheme.cardBorder()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = stringResource(R.string.quiz_xp_earned_label), fontSize = 12.sp, color = colors.textSecondary)
          Text(text = stringResource(R.string.tasks_plus_xp, score), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.goldTextOnLight)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = stringResource(R.string.quiz_bonus_awarded_label), fontSize = 12.sp, color = colors.textSecondary)
          Text(text = stringResource(R.string.quiz_bonus_completion_val), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.goldTextOnLight)
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = onRestart,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .accessibleFocusRing(RoundedCornerShape(12.dp))
        .testTag("restart_quiz_button"),
      colors = MsAttorneyTheme.primaryButtonColors(),
      shape = RoundedCornerShape(12.dp)
    ) {
      Icon(Icons.Default.Replay, contentDescription = null)
      Spacer(modifier = Modifier.width(6.dp))
      Text(stringResource(R.string.quiz_practice_again), fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
      onClick = onReviewMistakes,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .accessibleFocusRing(RoundedCornerShape(12.dp))
        .testTag("view_mistakes_from_quiz_button"),
      shape = RoundedCornerShape(12.dp),
      colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
      border = MsAttorneyTheme.secondaryOutlinedBorder()
    ) {
      Icon(Icons.Default.BookmarkAdded, contentDescription = null)
      Spacer(modifier = Modifier.width(6.dp))
      Text(stringResource(R.string.quiz_review_mistake_book), fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun DifficultyBadge(difficulty: Difficulty) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current

  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(colors.surfaceRaised)
      .border(1.dp, colors.borderSubtle, RoundedCornerShape(6.dp))
      .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Text(
      text = difficulty.localizedLabel(context),
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = colors.textPrimary
    )
  }
}

@Composable
private fun OutOfHeartsQuizView(
  onRefillHearts: () -> Unit,
  onPracticeMistakes: () -> Unit
) {
  val colors = MsAttorneyTheme.colors

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(rememberScrollState())
      .padding(24.dp)
      .testTag("out_of_hearts_quiz_view"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
        .size(84.dp)
        .clip(CircleShape)
        .background(colors.surfaceRaised)
        .border(1.dp, colors.borderSubtle, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.Default.Favorite,
        contentDescription = stringResource(R.string.quiz_out_of_hearts_cd),
        tint = colors.textPrimary,
        modifier = Modifier.size(44.dp)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = stringResource(R.string.quiz_out_of_hearts_title),
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      color = colors.textPrimary,
      textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.quiz_out_of_hearts_desc),
      fontSize = 13.sp,
      color = colors.textSecondary,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = onRefillHearts,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .accessibleFocusRing(RoundedCornerShape(12.dp))
        .testTag("quiz_refill_hearts_button"),
      colors = MsAttorneyTheme.primaryButtonColors(),
      shape = RoundedCornerShape(12.dp)
    ) {
      Text(stringResource(R.string.quiz_refill_hearts_options), fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
      onClick = onPracticeMistakes,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .accessibleFocusRing(RoundedCornerShape(12.dp))
        .testTag("quiz_practice_mistakes_button"),
      shape = RoundedCornerShape(12.dp),
      colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
      border = MsAttorneyTheme.secondaryOutlinedBorder()
    ) {
      Text(stringResource(R.string.quiz_practice_mistake_heart), fontWeight = FontWeight.Bold)
    }
  }
}
