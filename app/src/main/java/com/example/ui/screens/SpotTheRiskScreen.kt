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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.R
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import com.example.ui.viewmodel.SpotTheRiskUiState

@Composable
fun SpotTheRiskScreen(
  state: SpotTheRiskUiState,
  onTapClauseSegment: (Int) -> Unit,
  onSelectRewrite: (Int) -> Unit,
  onSubmitRewrite: () -> Unit,
  onNextDrill: () -> Unit,
  onPlayAgain: () -> Unit,
  onBackToPlay: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val drill = state.currentDrill

  if (state.isCompleted || drill == null) {
    SpotTheRiskCompletionView(
      totalDrills = state.drills.size,
      firstTrySpottedCount = state.firstTrySpottedCount,
      correctRewritesCount = state.correctRewritesCount,
      sessionXpEarned = state.sessionXpEarned,
      onPlayAgain = onPlayAgain,
      onBackToPlay = onBackToPlay
    )
    return
  }

  val totalDrills = state.drills.size.coerceAtLeast(1)
  val progress = (state.currentIndex + 1).toFloat() / totalDrills
  val topicAccent = colors.topicAccent(drill.topic)
  val onTopicAccent = colors.onTopicAccent(drill.topic)
  val topicContainer = colors.topicContainer(drill.topic)
  val onTopicContainer = colors.onTopicContainer(drill.topic)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("spot_the_risk_screen"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(modifier = Modifier.widthIn(max = 600.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onBackToPlay,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .testTag("spot_risk_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.spot_risk_back_home),
              tint = colors.textPrimary
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = stringResource(R.string.spot_risk_title),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = topicAccent,
                modifier = Modifier.testTag("spot_risk_topic_chip")
              ) {
                Text(
                  text = drill.topic.localizedTitle(context),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = onTopicAccent,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.spot_risk_drill_of, state.currentIndex + 1, state.drills.size, drill.title),
              fontSize = 11.sp,
              color = colors.textSecondary
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.heroCardSurface,
          border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.6f))
        ) {
          Text(
            text = stringResource(R.string.spot_risk_xp_earned, state.sessionXpEarned),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoldOnDark,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = topicAccent,
        trackColor = colors.borderSubtle
      )

      if (currentLanguage == AppLanguage.HINDI) {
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

      Spacer(modifier = Modifier.height(14.dp))

      // 1. Real-World Scenario Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("spot_risk_scenario_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Description,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.spot_risk_real_scenario),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = colors.infoAccent,
              letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(0.6.sp)
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = drill.scenario,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 2. Contract Clause Card — Tap the risky part
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("spot_risk_clause_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = onTopicContainer,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.spot_risk_contract_clause),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(0.6.sp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(50),
              color = if (state.hasSpottedRisk) colors.errorContainer else topicContainer,
              border = if (state.hasSpottedRisk) null else BorderStroke(1.dp, topicAccent.copy(alpha = 0.55f))
            ) {
              Text(
                text = if (state.hasSpottedRisk) {
                  stringResource(R.string.spot_risk_spotted_badge)
                } else {
                  stringResource(R.string.spot_risk_step_1)
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.hasSpottedRisk) colors.onErrorContainer else onTopicContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            drill.clauseSegments.forEachIndexed { index, segmentText ->
              val isRiskSegment = index == drill.riskySegmentIndex
              val isSpottedRisk = state.hasSpottedRisk && isRiskSegment
              val isTappedSafe = index in state.tappedWrongSegmentIndices

              val bgColor = when {
                isSpottedRisk -> colors.errorContainer
                isTappedSafe -> colors.surfaceRaised
                else -> colors.background
              }
              val borderColor = when {
                isSpottedRisk -> colors.error
                isTappedSafe -> colors.borderSubtle
                else -> colors.border
              }

              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .accessibleFocusRing(RoundedCornerShape(12.dp))
                  .border(
                    width = if (isSpottedRisk) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                  )
                  .clickable(enabled = !state.hasSpottedRisk && !isTappedSafe) {
                    onTapClauseSegment(index)
                  }
                  .testTag("spot_risk_segment_$index"),
                color = bgColor
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = segmentText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = if (isSpottedRisk) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSpottedRisk) colors.onErrorContainer else colors.textPrimary,
                    modifier = Modifier.weight(1f)
                  )
                  if (isSpottedRisk) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                      imageVector = Icons.Default.WarningAmber,
                      contentDescription = stringResource(R.string.spot_risk_risky_part_cd),
                      tint = colors.onErrorContainer,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }
            }
          }

          if (state.tappedWrongSegmentIndices.isNotEmpty() && !state.hasSpottedRisk) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("spot_risk_nudge_banner"),
              shape = RoundedCornerShape(10.dp),
              color = colors.warningContainer,
              border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.5f))
            ) {
              Text(
                text = stringResource(R.string.spot_risk_wrong_segment),
                fontSize = 12.sp,
                color = colors.onWarningContainer,
                modifier = Modifier.padding(10.dp)
              )
            }
          }
        }
      }

      // 3. Choose the Safer Rewrite (revealed once risky part is tapped)
      AnimatedVisibility(
        visible = state.hasSpottedRisk,
        enter = fadeIn() + slideInVertically()
      ) {
        Column(modifier = Modifier.padding(top = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.spot_risk_step_2),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (state.spottedOnFirstTry) {
                stringResource(R.string.spot_risk_spotted_xp)
              } else {
                stringResource(R.string.spot_risk_risk_found)
              },
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (state.spottedOnFirstTry) colors.goldTextOnLight else colors.textSecondary
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          drill.rewriteOptions.forEachIndexed { index, optionText ->
            val isSelected = state.selectedRewriteIndex == index
            val isSaferOption = index == drill.saferRewriteIndex

            val containerColor = when {
              state.isRewriteSubmitted && isSaferOption -> colors.successContainer
              state.isRewriteSubmitted && isSelected && !isSaferOption -> colors.errorContainer
              isSelected -> colors.surfaceRaised
              else -> colors.surface
            }
            val borderColor = when {
              state.isRewriteSubmitted && isSaferOption -> colors.success
              state.isRewriteSubmitted && isSelected && !isSaferOption -> colors.error
              isSelected -> colors.border
              else -> colors.borderSubtle
            }

            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .border(
                  width = if (isSelected || (state.isRewriteSubmitted && isSaferOption)) 2.dp else 1.dp,
                  color = borderColor,
                  shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = !state.isRewriteSubmitted) { onSelectRewrite(index) }
                .testTag("spot_risk_rewrite_$index"),
              color = containerColor
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                val letter = ('A' + index).toString()
                val selectedBadgeBg = if (colors.isDark) colors.infoAccent else DeepNavy
                val selectedBadgeFg = if (colors.isDark) DeepNavy else WarmIvory
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                      when {
                        state.isRewriteSubmitted && isSaferOption -> colors.success
                        state.isRewriteSubmitted && isSelected && !isSaferOption -> colors.error
                        isSelected -> selectedBadgeBg
                        else -> colors.surfaceRaised
                      }
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (state.isRewriteSubmitted && isSaferOption) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = stringResource(R.string.spot_risk_safer_rewrite_cd),
                      tint = colors.onSuccess,
                      modifier = Modifier.size(16.dp)
                    )
                  } else if (state.isRewriteSubmitted && isSelected && !isSaferOption) {
                    Icon(
                      Icons.Default.Close,
                      contentDescription = stringResource(R.string.spot_risk_risky_option_cd),
                      tint = colors.onError,
                      modifier = Modifier.size(16.dp)
                    )
                  } else {
                    Text(
                      text = letter,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isSelected) selectedBadgeFg else colors.textPrimary
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = optionText,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = when {
                    state.isRewriteSubmitted && isSaferOption -> colors.onSuccessContainer
                    state.isRewriteSubmitted && isSelected && !isSaferOption -> colors.onErrorContainer
                    else -> colors.textPrimary
                  },
                  fontWeight = if (isSelected || (state.isRewriteSubmitted && isSaferOption)) {
                    FontWeight.SemiBold
                  } else {
                    FontWeight.Normal
                  },
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }

          if (!state.isRewriteSubmitted) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = onSubmitRewrite,
              enabled = state.selectedRewriteIndex in drill.rewriteOptions.indices,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .accessibleFocusRing(RoundedCornerShape(14.dp))
                .testTag("spot_risk_submit_button"),
              shape = RoundedCornerShape(14.dp),
              colors = MsAttorneyTheme.primaryButtonColors()
            ) {
              Text(
                text = stringResource(R.string.spot_risk_confirm_rewrite),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }

      // 4. 2-Line Explanation Feedback Card
      AnimatedVisibility(
        visible = state.isRewriteSubmitted,
        enter = fadeIn() + slideInVertically()
      ) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .testTag("spot_risk_explanation_card"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (state.isRewriteCorrect) colors.successContainer else colors.errorContainer
          ),
          border = BorderStroke(
            width = 1.5.dp,
            color = if (state.isRewriteCorrect) colors.success.copy(alpha = 0.6f) else colors.error.copy(alpha = 0.6f)
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (state.isRewriteCorrect) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                contentDescription = null,
                tint = if (state.isRewriteCorrect) colors.onSuccessContainer else colors.onErrorContainer,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (state.isRewriteCorrect) {
                  stringResource(R.string.spot_risk_safer_chosen)
                } else {
                  stringResource(R.string.spot_risk_safer_highlighted)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isRewriteCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = drill.explanation,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = colors.textPrimary,
              modifier = Modifier.testTag("spot_risk_explanation_text")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = onNextDrill,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .testTag("spot_risk_next_button"),
              shape = RoundedCornerShape(12.dp),
              colors = if (state.isRewriteCorrect) MsAttorneyTheme.successButtonColors() else MsAttorneyTheme.errorButtonColors()
            ) {
              Text(
                text = if (state.currentIndex + 1 < state.drills.size) {
                  stringResource(R.string.spot_risk_next_drill)
                } else {
                  stringResource(R.string.spot_risk_finish_session)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun SpotTheRiskCompletionView(
  totalDrills: Int,
  firstTrySpottedCount: Int,
  correctRewritesCount: Int,
  sessionXpEarned: Int,
  onPlayAgain: () -> Unit,
  onBackToPlay: () -> Unit
) {
  val colors = MsAttorneyTheme.colors

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(rememberScrollState())
      .padding(24.dp)
      .testTag("spot_risk_completion_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Column(
      modifier = Modifier.widthIn(max = 520.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Surface(
        shape = CircleShape,
        color = colors.heroCardSurface,
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier.size(88.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = stringResource(R.string.spot_risk_session_complete_cd),
            tint = WarmIvory,
            modifier = Modifier.size(44.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = stringResource(R.string.spot_risk_complete_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = colors.textPrimary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.spot_risk_summary_clauses, totalDrills),
        fontSize = 14.sp,
        color = colors.textSecondary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(20.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.spot_risk_xp_earned, sessionXpEarned),
              fontSize = 20.sp,
              fontWeight = FontWeight.ExtraBold,
              color = GoldOnDark
            )
            Text(
              text = stringResource(R.string.spot_risk_session_xp),
              fontSize = 11.sp,
              color = WarmIvoryMuted
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.spot_risk_score_fraction, firstTrySpottedCount, totalDrills),
              fontSize = 20.sp,
              fontWeight = FontWeight.ExtraBold,
              color = WarmIvory
            )
            Text(
              text = stringResource(R.string.spot_risk_spotted_first_try),
              fontSize = 11.sp,
              color = WarmIvoryMuted
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.spot_risk_score_fraction, correctRewritesCount, totalDrills),
              fontSize = 20.sp,
              fontWeight = FontWeight.ExtraBold,
              color = WarmIvory
            )
            Text(
              text = stringResource(R.string.spot_risk_safer_rewrites),
              fontSize = 11.sp,
              color = WarmIvoryMuted
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = onPlayAgain,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .accessibleFocusRing(RoundedCornerShape(14.dp))
          .testTag("spot_risk_play_again_button"),
        shape = RoundedCornerShape(14.dp),
        colors = MsAttorneyTheme.primaryButtonColors()
      ) {
        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.spot_risk_play_more), fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = onBackToPlay,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .accessibleFocusRing(RoundedCornerShape(14.dp))
          .testTag("spot_risk_done_button"),
        shape = RoundedCornerShape(14.dp),
        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
        border = MsAttorneyTheme.secondaryOutlinedBorder()
      ) {
        Text(stringResource(R.string.spot_risk_back_home), fontWeight = FontWeight.Bold)
      }
    }
  }
}
