package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.datasource.AttorneyGreeting
import com.example.data.model.LegalQuestion
import com.example.data.model.ScratchCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldHover
import com.example.ui.theme.AntiqueGoldPressed
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldContainerLight
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.GoldOnLight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing

@Composable
fun ScratchCardsSection(
  greeting: AttorneyGreeting,
  advocateName: String,
  scratchCards: List<ScratchCard>,
  onCardClick: (ScratchCard) -> Unit,
  onResetCards: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val completedCount = scratchCards.count { it.isAnswered }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("scratch_cards_section")
  ) {
    // 1. Ms. Attorney's Day-Wise Dynamic Greeting & Moral Support Speech Bubble
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, colors.goldOnLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
      colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(colors.heroCardSurface)
              .border(1.dp, colors.borderSubtle, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Gavel,
              contentDescription = stringResource(R.string.app_name),
              tint = GoldOnDark,
              modifier = Modifier.size(24.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            if (greeting.formattedDateTime.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("live_date_time_badge")
              ) {
                Icon(
                  imageVector = Icons.Default.Schedule,
                  contentDescription = null,
                  tint = colors.infoAccent,
                  modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = greeting.formattedDateTime,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary
                )
              }
              Spacer(modifier = Modifier.height(2.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "${greeting.greetingTitle} ${greeting.moodEmoji}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }
            Text(
              text = greeting.dayWish,
              fontSize = 12.sp,
              lineHeight = 16.sp,
              color = colors.textSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.infoContainer)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = greeting.attorneyQuote,
              fontSize = 11.sp,
              fontStyle = FontStyle.Italic,
              color = colors.onInfoContainer
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Playful Scratch Cards Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          tint = colors.infoAccent,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.scratch_title_4_cards),
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      if (completedCount == scratchCards.size) {
        Row(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surfaceRaised)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
            .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
            .clickable { onResetCards() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("reshuffle_scratch_cards_button"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            Icons.Default.Replay,
            contentDescription = stringResource(R.string.scratch_deal_new_cd),
            tint = colors.textPrimary,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            stringResource(R.string.scratch_new_cards_btn),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
        }
      } else {
        Text(
          text = stringResource(R.string.scratch_scratched_ratio, completedCount),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.infoAccent
        )
      }
    }

    Text(
      text = stringResource(R.string.scratch_how_to_desc),
      fontSize = 12.sp,
      color = colors.textSecondary,
      modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
    )

    // 3. Grid of 4 Scratch Cards (2 rows of 2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        ScratchCardItem(
          card = scratchCards[0],
          modifier = Modifier.weight(1f),
          onClick = { onCardClick(scratchCards[0]) }
        )
        ScratchCardItem(
          card = scratchCards[1],
          modifier = Modifier.weight(1f),
          onClick = { onCardClick(scratchCards[1]) }
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        ScratchCardItem(
          card = scratchCards[2],
          modifier = Modifier.weight(1f),
          onClick = { onCardClick(scratchCards[2]) }
        )
        ScratchCardItem(
          card = scratchCards[3],
          modifier = Modifier.weight(1f),
          onClick = { onCardClick(scratchCards[3]) }
        )
      }
    }
  }
}

@Composable
private fun ScratchCardItem(
  card: ScratchCard,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val colors = MsAttorneyTheme.colors
  val isScratched = card.isScratched
  val isAnswered = card.isAnswered

  Surface(
    modifier = modifier
      .heightIn(min = 138.dp)
      .clip(RoundedCornerShape(14.dp))
      .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
      .border(
        width = if (isAnswered) 1.5.dp else 1.dp,
        color = if (isAnswered) (if (card.isCorrect) colors.success else colors.error) else colors.borderSubtle,
        shape = RoundedCornerShape(14.dp)
      )
      .clickable { onClick() }
      .testTag("scratch_card_${card.id}"),
    color = if (!isScratched) colors.heroCardSurface else colors.surfaceRaised,
    tonalElevation = 4.dp
  ) {
    if (!isScratched) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              colors = listOf(
                AntiqueGoldHover,
                GoldContainerLight,
                AntiqueGold,
                AntiqueGoldPressed
              )
            )
          )
          .padding(10.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = card.iconEmoji,
            fontSize = 28.sp
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = stringResource(R.string.scratch_card_num, card.id),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DeepNavy,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
          )

          Text(
            text = card.question.localizedLegalSource(currentLanguage)
              .substringBefore(";")
              .trim()
              .ifBlank { card.mysteryTitle },
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = DeepNavy,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(DeepNavy)
              .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.TouchApp, contentDescription = null, tint = GoldOnDark, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              stringResource(R.string.scratch_me_label),
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = WarmIvory
            )
          }
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = card.iconEmoji,
            fontSize = 18.sp
          )
          if (isAnswered) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (card.isCorrect) colors.successContainer else colors.errorContainer)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (card.isCorrect) {
                  stringResource(R.string.scratch_correct_bonus_pill)
                } else {
                  stringResource(R.string.scratch_missed_pill)
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (card.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
            }
          } else {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(colors.infoContainer)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                stringResource(R.string.scratch_ready_pill),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onInfoContainer
              )
            }
          }
        }

        Column(modifier = Modifier.padding(vertical = 4.dp)) {
          Text(
            text = card.localizedCardName(context),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          Text(
            text = card.question.category.localizedTitle(context),
            fontSize = 10.sp,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }

        Text(
          text = if (isAnswered) {
            stringResource(R.string.scratch_tap_review)
          } else {
            stringResource(R.string.scratch_tap_solve)
          },
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (isAnswered) colors.textPrimary else colors.infoAccent
        )
      }
    }
  }
}

/**
 * Interactive Scratch Card Dialog:
 * Allows user to direct Ms. Attorney to scratch the card or swipe with finger,
 * displays the surprise question, provides Ms. Attorney's moral support, and
 * offers a button to check the Leaderboard.
 */
@Composable
fun ScratchCardInteractiveDialog(
  card: ScratchCard?,
  onDismiss: () -> Unit,
  onScratch: (Int) -> Unit,
  onSubmitAnswer: (Int, Int) -> Unit,
  onCheckLeaderboard: () -> Unit,
  onNextScratchCard: () -> Unit,
  onAskAiBot: (LegalQuestion) -> Unit = {}
) {
  if (card == null) return

  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val colors = MsAttorneyTheme.colors
  var selectedOption by remember(card.id) {
    mutableIntStateOf(if (card.isAnswered) card.selectedAnswerIndex else -1)
  }

  val touchPoints = remember(card.id) { mutableStateListOf<Offset>() }
  var touchProgress by remember(card.id) {
    mutableFloatStateOf(if (card.isScratched) 100f else 0f)
  }

  val isScratched = card.isScratched || touchProgress >= 60f

  LocalizedDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .padding(12.dp)
        .clip(RoundedCornerShape(20.dp))
        .border(1.dp, colors.borderSubtle, RoundedCornerShape(20.dp)),
      color = colors.surfaceRaised,
      tonalElevation = 8.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Text(
              text = card.iconEmoji,
              fontSize = 22.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = card.localizedCardName(context),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(R.string.scratch_mystery_bonus_header, card.bonusPoints),
                fontSize = 11.sp,
                color = colors.goldTextOnLight,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (!isScratched) {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .height(220.dp)
              .clip(RoundedCornerShape(16.dp))
              .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface)
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .pointerInput(card.id) {
                  detectDragGestures { change, _ ->
                    change.consume()
                    touchPoints.add(change.position)
                    touchProgress = minOf(100f, touchProgress + 4f)
                    if (touchProgress >= 60f) {
                      onScratch(card.id)
                    }
                  }
                }
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                  brush = Brush.radialGradient(
                    colors = listOf(GoldContainerLight, AntiqueGoldHover, GoldOnLight),
                    center = center,
                    radius = size.maxDimension / 1.5f
                  )
                )

                for (point in touchPoints) {
                  drawCircle(
                    color = DeepNavy.copy(alpha = 0.55f),
                    radius = 45f,
                    center = point
                  )
                }
              }

              Column(
                modifier = Modifier
                  .align(Alignment.Center)
                  .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  imageVector = Icons.Default.TouchApp,
                  contentDescription = null,
                  tint = DeepNavy,
                  modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.scratch_rub_prompt),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = DeepNavy,
                  textAlign = TextAlign.Center
                )
                Text(
                  text = stringResource(R.string.scratch_progress_pct, touchProgress.toInt()),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = DeepNavy,
                  textAlign = TextAlign.Center
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Button(
            onClick = { onScratch(card.id) },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
              .testTag("attorney_scratch_button"),
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.scratch_reveal_btn),
              fontWeight = FontWeight.Bold
            )
          }
        } else {
          val q = card.question
          val displayOptions = q.localizedOptions(currentLanguage)

          if (currentLanguage == AppLanguage.HINDI && q.questionTextHi.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = colors.infoContainer,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .testTag("hindi_english_only_chip")
            ) {
              Text(
                text = stringResource(R.string.brief_english_only_notice),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onInfoContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp)),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = stringResource(R.string.scratch_question_unveiled),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.infoAccent
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = q.localizedQuestionText(currentLanguage),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp,
                color = colors.textPrimary
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          displayOptions.forEachIndexed { index, optionText ->
            val isSelected = selectedOption == index
            val isAnswered = card.isAnswered
            val isCorrect = index == q.correctAnswerIndex

            val borderColor = when {
              isAnswered && isCorrect -> colors.success
              isAnswered && isSelected && !isCorrect -> colors.error
              isSelected -> colors.infoAccent
              else -> colors.borderSubtle
            }

            val bgColor = when {
              isAnswered && isCorrect -> colors.successContainer
              isAnswered && isSelected && !isCorrect -> colors.errorContainer
              isSelected -> colors.infoContainer
              else -> colors.surfaceRaised
            }

            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(10.dp))
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                .border(
                  width = if (isSelected || (isAnswered && isCorrect)) 2.dp else 1.dp,
                  color = borderColor,
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = !isAnswered) { selectedOption = index },
              color = bgColor
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                val letter = ('A' + index).toString()
                val selectedBadgeBg = if (colors.isDark) colors.infoAccent else DeepNavy
                val selectedBadgeFg = if (colors.isDark) DeepNavy else WarmIvory
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                      if (isAnswered && isCorrect) colors.success
                      else if (isAnswered && isSelected && !isCorrect) colors.error
                      else if (isSelected) selectedBadgeBg
                      else colors.surface
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isAnswered && isCorrect) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = stringResource(R.string.quiz_correct_option_cd),
                      tint = WarmIvory,
                      modifier = Modifier.size(16.dp)
                    )
                  } else {
                    Text(
                      text = letter,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = when {
                        isAnswered && isSelected && !isCorrect -> WarmIvory
                        isSelected -> selectedBadgeFg
                        else -> colors.textPrimary
                      }
                    )
                  }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                  text = optionText,
                  fontSize = 13.sp,
                  color = colors.textPrimary,
                  fontWeight = if (isSelected || (isAnswered && isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          if (!card.isAnswered) {
            Button(
              onClick = {
                if (selectedOption != -1) {
                  onSubmitAnswer(card.id, selectedOption)
                }
              },
              enabled = selectedOption != -1,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
                .testTag("submit_scratch_answer_button"),
              colors = MsAttorneyTheme.primaryButtonColors(),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(stringResource(R.string.scratch_submit_answer), fontWeight = FontWeight.Bold)
            }
          }

          if (card.isAnswered) {
            Spacer(modifier = Modifier.height(10.dp))

            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(
                  width = 1.dp,
                  color = if (card.isCorrect) colors.success else colors.error,
                  shape = RoundedCornerShape(14.dp)
                ),
              colors = CardDefaults.cardColors(
                containerColor = if (card.isCorrect) colors.successContainer else colors.errorContainer
              )
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(32.dp)
                      .clip(CircleShape)
                      .background(colors.heroCardSurface)
                      .border(1.dp, colors.borderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Gavel,
                      contentDescription = null,
                      tint = GoldOnDark,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = stringResource(R.string.scratch_moral_support_title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text = card.localizedMoralSupport(context),
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  fontWeight = FontWeight.Medium,
                  color = colors.textPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text = stringResource(
                    R.string.scratch_authority_label,
                    q.localizedLegalSource(currentLanguage)
                  ),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (card.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = {
                onDismiss()
                onCheckLeaderboard()
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
                .testTag("check_leaderboard_button"),
              colors = MsAttorneyTheme.primaryButtonColors(),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Leaderboard, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.scratch_check_leaderboard),
                fontWeight = FontWeight.Bold
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
              onClick = {
                onDismiss()
                onAskAiBot(card.question)
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
                .testTag("scratch_ask_ai_button"),
              shape = RoundedCornerShape(12.dp),
              colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
              border = MsAttorneyTheme.secondaryOutlinedBorder()
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.infoAccent, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.scratch_ask_ai), fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
              onClick = onNextScratchCard,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp)),
              shape = RoundedCornerShape(12.dp),
              colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
              border = MsAttorneyTheme.secondaryOutlinedBorder()
            ) {
              Text(stringResource(R.string.scratch_another_card), fontWeight = FontWeight.SemiBold)
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}
