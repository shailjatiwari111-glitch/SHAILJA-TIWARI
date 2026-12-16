package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppDateTimeFormatter
import com.example.data.model.MistakeItem
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.appScreenBackground

@Composable
fun MistakesScreen(
  mistakes: List<MistakeItem>,
  todayEpochDay: Long = AppDateTimeFormatter.currentEpochDay(),
  onRetryMistake: (MistakeItem) -> Unit,
  onExploreQuestions: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current
  var filterTab by remember { mutableIntStateOf(0) }

  val filteredList = when (filterTab) {
    1 -> mistakes.filter { !it.isMastered }
    2 -> mistakes.filter { it.isMastered }
    else -> mistakes
  }

  val activeUnmasteredCount = mistakes.count { !it.isMastered }
  val masteredCount = mistakes.count { it.isMastered }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(colors.surface)
        .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceRaised)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.EditNote,
            contentDescription = null,
            tint = colors.infoAccent,
            modifier = Modifier.size(22.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.mistakes_header_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          Text(
            text = stringResource(R.string.mistakes_header_sub),
            fontSize = 11.sp,
            color = colors.textSecondary
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      TabRow(
        selectedTabIndex = filterTab,
        containerColor = Color.Transparent,
        contentColor = colors.textPrimary,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[filterTab]),
            color = colors.infoAccent,
            height = 3.dp
          )
        }
      ) {
        listOf(
          stringResource(R.string.mistakes_filter_all, mistakes.size),
          stringResource(R.string.mistakes_filter_review, activeUnmasteredCount),
          stringResource(R.string.mistakes_filter_mastered, masteredCount)
        ).forEachIndexed { index, title ->
          val selected = filterTab == index
          Tab(
            selected = selected,
            onClick = { filterTab = index },
            text = {
              Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) colors.textPrimary else colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2
              )
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("mistakes_filter_tab_$index")
          )
        }
      }
    }

    if (filteredList.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(colors.surfaceRaised)
              .border(1.dp, colors.borderSubtle, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(36.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = if (filterTab == 1) {
              stringResource(R.string.mistakes_none_pending)
            } else {
              stringResource(R.string.mistakes_book_clean)
            },
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = stringResource(R.string.mistakes_empty_desc),
            fontSize = 12.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
          )

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = onExploreQuestions,
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.School, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.mistakes_practice_quiz_btn), fontWeight = FontWeight.Bold)
          }
        }
      }
    } else {
      val hasEnglishOnlyEntries = currentLanguage == AppLanguage.HINDI &&
        filteredList.any { it.question.questionTextHi.isNullOrBlank() }

      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        if (hasEnglishOnlyEntries) {
          item {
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
        }

        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = MsAttorneyTheme.cardBorder()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.AutoFixHigh,
                contentDescription = null,
                tint = colors.goldTextOnLight,
                modifier = Modifier.size(24.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(R.string.mistakes_bonus_tip),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
              )
            }
          }
        }

        items(filteredList) { item ->
          MistakeCard(
            item = item,
            todayEpochDay = todayEpochDay,
            onRetry = { onRetryMistake(item) }
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MistakeCard(
  item: MistakeItem,
  todayEpochDay: Long,
  onRetry: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val question = item.question
  val localizedOptions = question.localizedOptions(currentLanguage)
  val wrongOptionText = localizedOptions.getOrElse(item.wrongAnswerIndex) {
    stringResource(R.string.mistakes_unknown_answer)
  }
  val correctOptionText = localizedOptions.getOrElse(question.correctAnswerIndex) {
    stringResource(R.string.quiz_unavailable)
  }

  val topicAccent = colors.topicAccent(question.category)
  val topicContainer = colors.topicContainer(question.category)
  val onTopicContainer = colors.onTopicContainer(question.category)

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp)),
    shape = RoundedCornerShape(16.dp),
    border = MsAttorneyTheme.cardBorder(),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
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
              .clip(RoundedCornerShape(6.dp))
              .background(topicContainer)
              .border(1.dp, topicAccent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = question.category.localizedTitle(context),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = onTopicContainer
            )
          }

          if (item.missedCount > 1) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(colors.surfaceRaised)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
              Text(
                text = stringResource(R.string.mistakes_missed_count, item.missedCount),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (item.isMastered) colors.infoContainer else colors.surfaceRaised)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = if (item.isMastered) {
              stringResource(R.string.mistakes_chip_mastered)
            } else {
              stringResource(R.string.mistakes_chip_needs_review)
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (item.isMastered) colors.onInfoContainer else colors.textPrimary
          )
        }
      }

      if (!item.isMastered) {
        Spacer(modifier = Modifier.height(8.dp))
        val daysUntilDue = (item.nextReviewEpochDay - todayEpochDay).coerceAtLeast(0L)
        val isDueNow = item.nextReviewEpochDay <= todayEpochDay
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(colors.infoContainer)
              .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = stringResource(R.string.mistakes_streak_to_master, item.consecutiveCorrect),
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.onInfoContainer
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(colors.surfaceRaised)
              .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = stringResource(R.string.mistakes_interval_days, item.intervalDays),
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = colors.textSecondary
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(colors.surfaceRaised)
              .border(1.dp, colors.borderSubtle, RoundedCornerShape(6.dp))
              .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = if (isDueNow) {
                stringResource(R.string.mistakes_due_today)
              } else {
                stringResource(R.string.mistakes_scheduled_days, daysUntilDue.toInt())
              },
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = question.localizedQuestionText(currentLanguage),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        color = colors.textPrimary
      )

      Spacer(modifier = Modifier.height(12.dp))

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(colors.surfaceRaised)
          .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(verticalAlignment = Alignment.Top) {
          Icon(Icons.Default.Close, contentDescription = null, tint = colors.onErrorContainer, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Column {
            Text(stringResource(R.string.mistakes_prev_answer_label), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colors.onErrorContainer)
            Text(wrongOptionText, fontSize = 12.sp, color = colors.textPrimary)
          }
        }

        Row(verticalAlignment = Alignment.Top) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = colors.onSuccessContainer, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Column {
            Text(stringResource(R.string.mistakes_correct_legal_label), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colors.onSuccessContainer)
            Text(correctOptionText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = question.localizedExplanation(currentLanguage),
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = colors.textSecondary
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Gavel, contentDescription = null, tint = topicAccent, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = question.localizedLegalSource(currentLanguage),
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Button(
        onClick = onRetry,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("retry_mistake_${question.id}"),
        colors = MsAttorneyTheme.secondaryButtonColors(),
        shape = RoundedCornerShape(10.dp)
      ) {
        Icon(
          Icons.Default.Replay,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (item.isMastered) {
            stringResource(R.string.quiz_practice_again)
          } else {
            stringResource(R.string.mistakes_retry_now)
          },
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp
        )
      }
    }
  }
}
