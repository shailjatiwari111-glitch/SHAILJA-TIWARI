package com.example.ui.screens

import android.text.format.DateFormat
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.FeatureFlags
import com.example.R
import com.example.data.local.AppDateTimeFormatter
import com.example.data.model.Achievement
import com.example.data.model.CategoryPerformance
import com.example.data.model.DailyActivity
import com.example.data.model.DailyHabit
import com.example.data.model.GemTransaction
import com.example.data.model.LeaderboardItem
import com.example.data.model.LegalCategory
import com.example.data.model.LevelCurve
import com.example.data.model.MistakeItem
import com.example.data.model.QuestionHistoryItem
import com.example.data.model.UserProfile
import com.example.data.model.localizedCategoryName
import com.example.data.model.localizedGemReason
import com.example.data.model.localizedLevelTitle
import com.example.data.model.localizedQuizModeLabel
import com.example.ui.components.UserAvatar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.appScreenBackground

private enum class ProgressTabKind {
  ANALYTICS,
  LEADERBOARD,
  BADGES
}

@Composable
fun ProgressScreen(
  userProfile: UserProfile,
  totalAttempted: Int,
  totalCorrect: Int,
  habits: List<DailyHabit>,
  mistakes: List<MistakeItem>,
  achievements: List<Achievement>,
  leaderboard: List<LeaderboardItem>,
  leaderboardPeriod: String,
  onPeriodSelected: (String) -> Unit,
  dailyActivities: List<DailyActivity> = emptyList(),
  categoryStats: Map<LegalCategory, CategoryPerformance> = emptyMap(),
  gemTransactions: List<GemTransaction> = emptyList(),
  questionHistory: List<QuestionHistoryItem> = emptyList()
) {
  val colors = MsAttorneyTheme.colors
  var topTab by remember { mutableIntStateOf(0) }
  val unlockedCount = achievements.count { it.isUnlocked }
  val tabs = listOfNotNull(
    ProgressTabKind.ANALYTICS to stringResource(R.string.progress_tab_analytics_full),
    if (FeatureFlags.enableLeaderboard) {
      ProgressTabKind.LEADERBOARD to stringResource(R.string.progress_tab_leaderboard)
    } else null,
    ProgressTabKind.BADGES to stringResource(R.string.progress_tab_badges_count, unlockedCount, achievements.size)
  )
  val safeSelectedTab = topTab.coerceIn(0, tabs.lastIndex)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(colors.surface)
        .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 4.dp)
    ) {
      Text(
        text = stringResource(R.string.progress_header_title),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      Text(
        text = stringResource(R.string.progress_header_sub),
        fontSize = 12.sp,
        color = colors.textSecondary
      )

      Spacer(modifier = Modifier.height(12.dp))

      TabRow(
        selectedTabIndex = safeSelectedTab,
        containerColor = Color.Transparent,
        contentColor = if (colors.isDark) colors.infoAccent else colors.textPrimary,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[safeSelectedTab]),
            color = if (colors.isDark) colors.infoAccent else colors.primary,
            height = 3.dp
          )
        }
      ) {
        tabs.forEachIndexed { index, (_, title) ->
          val selected = safeSelectedTab == index
          Tab(
            selected = selected,
            onClick = { topTab = index },
            text = {
              Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) colors.textPrimary else colors.textSecondary,
                maxLines = 2,
                textAlign = TextAlign.Center
              )
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("progress_tab_$index")
          )
        }
      }
    }

    when (tabs[safeSelectedTab].first) {
      ProgressTabKind.ANALYTICS -> AnalyticsView(
        userProfile = userProfile,
        totalAttempted = totalAttempted,
        totalCorrect = totalCorrect,
        habits = habits,
        mistakes = mistakes,
        dailyActivities = dailyActivities,
        categoryStats = categoryStats,
        gemTransactions = gemTransactions,
        questionHistory = questionHistory
      )

      ProgressTabKind.LEADERBOARD -> LeaderboardView(
        leaderboard = leaderboard,
        currentPeriod = leaderboardPeriod,
        onPeriodSelected = onPeriodSelected
      )

      ProgressTabKind.BADGES -> BadgesView(achievements = achievements)
    }
  }
}

@Composable
private fun AnalyticsView(
  userProfile: UserProfile,
  totalAttempted: Int,
  totalCorrect: Int,
  habits: List<DailyHabit>,
  mistakes: List<MistakeItem>,
  dailyActivities: List<DailyActivity>,
  categoryStats: Map<LegalCategory, CategoryPerformance>,
  gemTransactions: List<GemTransaction>,
  questionHistory: List<QuestionHistoryItem>
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val locale = remember(currentLanguage) { LanguagePreferences.localeFor(currentLanguage) }
  val is24Hour = DateFormat.is24HourFormat(context)
  val accuracy = if (totalAttempted > 0) ((totalCorrect.toFloat() / totalAttempted) * 100).toInt() else 0
  val completedHabits = habits.count { it.isCompleted }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Level & Standing Card (Deep Navy Hero Card)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
        border = MsAttorneyTheme.cardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
              UserAvatar(
                profile = userProfile,
                size = 44.dp,
                showRing = true,
                modifier = Modifier.testTag("progress_header_avatar")
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = userProfile.displayName,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
                Text(
                  text = userProfile.localizedLevelTitle(context),
                  fontSize = 13.sp,
                  color = WarmIvoryMuted,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colors.streakChipBg)
                .border(1.dp, colors.accentGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = stringResource(R.string.progress_level_label, userProfile.level),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GoldOnDark
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = stringResource(R.string.progress_total_xp_pill, userProfile.totalPoints),
              fontSize = 12.sp,
              color = WarmIvoryMuted
            )
            Text(
              text = if (LevelCurve.isMax(userProfile.totalPoints)) {
                stringResource(R.string.progress_max_rank)
              } else {
                stringResource(R.string.progress_xp_to_next, LevelCurve.xpToNext(userProfile.totalPoints))
              },
              fontSize = 11.sp,
              color = GoldOnDark
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          LinearProgressIndicator(
            progress = { LevelCurve.progress(userProfile.totalPoints) },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = colors.accentGold,
            trackColor = colors.streakChipBg
          )
        }
      }
    }

    // 2. Core Stats Grid
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StatMetricBox(
          title = stringResource(R.string.progress_questions_attempted),
          value = "$totalAttempted",
          subtitle = stringResource(R.string.progress_correct_answers_sub, totalCorrect),
          modifier = Modifier.weight(1f)
        )
        StatMetricBox(
          title = stringResource(R.string.progress_overall_accuracy),
          value = "$accuracy%",
          subtitle = stringResource(R.string.progress_accuracy_sub),
          modifier = Modifier.weight(1f)
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StatMetricBox(
          title = stringResource(R.string.progress_active_streak),
          value = stringResource(R.string.progress_streak_days_val, userProfile.streakDays),
          subtitle = stringResource(R.string.progress_streak_sub),
          modifier = Modifier.weight(1f)
        )
        if (FeatureFlags.enableWellnessHabits) {
          StatMetricBox(
            title = stringResource(R.string.progress_habits_completed),
            value = stringResource(R.string.progress_habits_ratio, completedHabits, habits.size),
            subtitle = stringResource(R.string.progress_habits_sub),
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // 3. Dynamic Actionable Insights
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.borderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Psychology,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.progress_insights_header),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          val unmasteredCategories = mistakes
            .filter { !it.isMastered }
            .map { it.question.category.localizedTitle(context) }
            .distinct()
          val attemptedCategories = categoryStats.values.filter { it.attempted > 0 }
          val strongestCategory = attemptedCategories.maxByOrNull { it.accuracyPercent }
          val weakestAttempted = attemptedCategories.filter { it.accuracyPercent < 80 }.minByOrNull { it.accuracyPercent }

          val insightText = when {
            attemptedCategories.isEmpty() && unmasteredCategories.isEmpty() ->
              stringResource(R.string.progress_insight_none)
            strongestCategory != null && unmasteredCategories.isNotEmpty() ->
              stringResource(
                R.string.progress_insight_strong_mistakes,
                strongestCategory.category.localizedTitle(context),
                strongestCategory.accuracyPercent,
                strongestCategory.attempted,
                unmasteredCategories.joinToString(", ")
              )
            strongestCategory != null && weakestAttempted != null && weakestAttempted.category != strongestCategory.category ->
              stringResource(
                R.string.progress_insight_strong_weak,
                strongestCategory.category.localizedTitle(context),
                strongestCategory.accuracyPercent,
                weakestAttempted.category.localizedTitle(context),
                weakestAttempted.accuracyPercent
              )
            unmasteredCategories.isNotEmpty() ->
              stringResource(
                R.string.progress_insight_weak_only,
                unmasteredCategories.joinToString(", ")
              )
            else ->
              stringResource(
                R.string.progress_insight_strong_streak,
                strongestCategory?.category?.localizedTitle(context)
                  ?: stringResource(R.string.tab_home),
                strongestCategory?.attempted ?: totalAttempted
              )
          }

          Text(
            text = "“$insightText”",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = colors.textSecondary
          )
        }
      }
    }

    // 4. Weekly 7-Day Consistency Visualizer
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.borderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          val totalWeekXp = dailyActivities.sumOf { it.xpEarned }
          val totalWeekQuestions = dailyActivities.sumOf { it.questionsAnswered }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.progress_7day_header),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.progress_7day_summary, totalWeekXp, totalWeekQuestions),
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.goldTextOnLight
            )
          }
          Spacer(modifier = Modifier.height(12.dp))

          val fallbackDayLabels = listOf(
            stringResource(R.string.progress_day_ago_6),
            stringResource(R.string.progress_day_ago_5),
            stringResource(R.string.progress_day_ago_4),
            stringResource(R.string.progress_day_ago_3),
            stringResource(R.string.progress_day_ago_2),
            stringResource(R.string.progress_day_yest),
            stringResource(R.string.progress_day_today)
          )
          val displayDays = if (dailyActivities.isNotEmpty()) {
            dailyActivities.takeLast(7)
          } else {
            fallbackDayLabels.mapIndexed { idx, lbl ->
              DailyActivity(epochDay = idx.toLong(), dayLabel = lbl, xpEarned = 0, questionsAnswered = 0, habitsCompleted = 0)
            }
          }
          val maxXp = displayDays.maxOfOrNull { it.xpEarned }?.coerceAtLeast(20) ?: 20

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
          ) {
            displayDays.forEachIndexed { i, day ->
              val isToday = i == displayDays.lastIndex
              val ratio = if (day.xpEarned > 0) (day.xpEarned.toFloat() / maxXp).coerceIn(0.15f, 1f) else 0.08f
              val label = if (dailyActivities.isNotEmpty() && day.epochDay > 1000L) {
                AppDateTimeFormatter.formatDayAbbrev(day.epochDay, locale)
              } else {
                day.dayLabel.ifBlank { fallbackDayLabels.getOrElse(i) { "${i + 1}" } }
              }
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
              ) {
                Text(
                  text = if (day.xpEarned > 0) "${day.xpEarned}" else "0",
                  fontSize = 11.sp,
                  color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                  modifier = Modifier
                    .width(18.dp)
                    .height((60 * ratio).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                      when {
                        day.xpEarned == 0 -> colors.borderSubtle
                        isToday -> colors.accentGold
                        else -> if (colors.isDark) colors.infoAccent else DeepNavy.copy(alpha = 0.85f)
                      }
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = label,
                  fontSize = 11.sp,
                  fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                  color = if (isToday) colors.textPrimary else colors.textSecondary
                )
              }
            }
          }
        }
      }
    }

    // 5. Recent Question History Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("recent_question_history_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.borderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.progress_recent_history_header),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.progress_logged_count, questionHistory.size),
              fontSize = 11.sp,
              color = colors.textSecondary
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          if (questionHistory.isEmpty()) {
            Text(
              text = stringResource(R.string.progress_history_none),
              fontSize = 12.sp,
              color = colors.textSecondary
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              questionHistory.take(5).forEach { entry ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surfaceRaised)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = localizedCategoryName(context, entry.categoryName),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = colors.textPrimary
                    )
                    Text(
                      text = "${localizedQuizModeLabel(context, entry.modeLabel)} • ${
                        AppDateTimeFormatter.formatShortDateTime(entry.answeredAtMs, is24Hour, locale = locale)
                      }",
                      fontSize = 11.sp,
                      color = colors.textSecondary
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = if (entry.isCorrect) stringResource(R.string.me_result_correct) else stringResource(R.string.me_result_missed),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
                  )
                }
              }
            }
          }
        }
      }
    }

    // 6. Gem Ledger Card
    if (FeatureFlags.enableGemLedger) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gem_ledger_card"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = BorderStroke(1.dp, colors.borderSubtle),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = stringResource(R.string.progress_gem_ledger_header),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.progress_gem_balance_chip, userProfile.gems),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.goldTextOnLight
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (gemTransactions.isEmpty()) {
              Text(
                text = stringResource(R.string.progress_gem_ledger_none),
                fontSize = 12.sp,
                color = colors.textSecondary
              )
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                gemTransactions.take(5).forEach { tx ->
                  val isPositive = tx.amountDelta >= 0
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(colors.surfaceRaised)
                      .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = localizedGemReason(context, tx.reason),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                      )
                      Text(
                        text = "${
                          AppDateTimeFormatter.formatShortDateTime(tx.createdAtMs, is24Hour, locale = locale)
                        } ${stringResource(R.string.progress_gem_bal_inline, tx.balanceAfter)}",
                        fontSize = 11.sp,
                        color = colors.textSecondary
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = if (isPositive) "+${tx.amountDelta} 💎" else "${tx.amountDelta} 💎",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isPositive) colors.goldTextOnLight else colors.textPrimary
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LeaderboardView(
  leaderboard: List<LeaderboardItem>,
  currentPeriod: String,
  onPeriodSelected: (String) -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val periods = listOf(
    "Daily" to stringResource(R.string.progress_period_daily),
    "Weekly" to stringResource(R.string.progress_period_weekly),
    "All-Time" to stringResource(R.string.progress_period_all_time)
  )
  val activePeriodLabel = periods.firstOrNull { it.first == currentPeriod }?.second ?: currentPeriod

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(colors.surfaceRaised)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      periods.forEach { (periodKey, periodLabel) ->
        val isSelected = currentPeriod == periodKey
        val activeBg = if (colors.isDark) colors.surface else DeepNavy
        val activeFg = WarmIvory
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) activeBg else Color.Transparent)
            .clickable { onPeriodSelected(periodKey) }
            .padding(horizontal = 6.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = periodLabel,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) activeFg else colors.textSecondary,
            textAlign = TextAlign.Center
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(colors.infoContainer)
        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
        .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
      Text(
        text = stringResource(
          R.string.progress_league_info,
          stringResource(R.string.app_name),
          activePeriodLabel
        ),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = colors.onInfoContainer
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(leaderboard) { item ->
        val (medalBg, medalFg) = when (item.rank) {
          1 -> colors.infoContainer to colors.onInfoContainer
          2 -> colors.silverContainer to colors.onSilverContainer
          3 -> colors.bronzeContainer to colors.onBronzeContainer
          else -> colors.surfaceRaised to colors.textPrimary
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
              width = if (item.isCurrentUser) 1.5.dp else 1.dp,
              color = if (item.isCurrentUser) colors.infoAccent else colors.borderSubtle,
              shape = RoundedCornerShape(12.dp)
            ),
          color = if (item.isCurrentUser) colors.surfaceRaised else colors.surface
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(medalBg)
                .border(1.dp, colors.borderSubtle, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "#${item.rank}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = medalFg
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = if (item.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(
                  R.string.progress_league_rank_meta,
                  localizedLevelTitle(context, 0, item.badgeTitle),
                  item.challengesCompleted
                ),
                fontSize = 11.sp,
                color = colors.textSecondary
              )
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = stringResource(R.string.home_xp_pill, item.points),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.goldTextOnLight
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = colors.goldOnLight, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = stringResource(R.string.progress_streak_d_short, item.streak),
                  fontSize = 11.sp,
                  color = colors.textSecondary
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BadgesView(achievements: List<Achievement>) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    items(achievements) { ach ->
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        border = MsAttorneyTheme.cardBorder(
          color = if (ach.isUnlocked) colors.infoAccent else colors.borderSubtle
        ),
        colors = CardDefaults.cardColors(
          containerColor = if (ach.isUnlocked) colors.surface else colors.surfaceRaised
        )
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(if (ach.isUnlocked) colors.infoContainer else colors.borderSubtle.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
          ) {
            Text(text = ach.iconSymbol, fontSize = 22.sp)
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = ach.localizedTitle(context),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = if (ach.isUnlocked) colors.textPrimary else colors.textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = ach.localizedDescription(context),
              fontSize = 12.sp,
              color = colors.textSecondary
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(if (ach.isUnlocked) colors.goldContainer else colors.surfaceRaised)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (ach.isUnlocked) {
                stringResource(R.string.progress_badge_unlocked_xp, ach.points)
              } else {
                stringResource(R.string.learning_path_xp_reward, ach.points)
              },
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (ach.isUnlocked) colors.onGoldContainer else colors.textSecondary
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatMetricBox(
  title: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    border = BorderStroke(1.dp, colors.borderSubtle),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.textSecondary
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        fontSize = 11.sp,
        color = colors.textSecondary
      )
    }
  }
}
