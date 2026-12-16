package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.data.model.DailyHabit
import com.example.data.model.Difficulty
import com.example.data.model.LegalCategory
import com.example.data.model.ProductivityChallenge
import com.example.data.model.QuizMode
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.InfoAccentDark
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import java.util.Locale

@Composable
fun TasksScreen(
  habits: List<DailyHabit>,
  challenges: List<ProductivityChallenge>,
  timerSeconds: Int,
  isTimerRunning: Boolean,
  selectedQuizMode: QuizMode = QuizMode.CATEGORY,
  onToggleHabit: (String) -> Unit,
  onStartCategoryQuiz: (LegalCategory) -> Unit,
  onStartModeQuiz: (QuizMode) -> Unit = {},
  onStartChallenge: (ProductivityChallenge) -> Unit,
  onOpenAddHabit: () -> Unit,
  onEditHabit: (DailyHabit) -> Unit = {},
  onStartTimer: () -> Unit,
  onPauseTimer: () -> Unit,
  onResetTimer: () -> Unit,
  onDeleteHabit: (String) -> Unit = {}
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf(
    stringResource(R.string.tasks_tab_legal_learning),
    stringResource(R.string.tasks_tab_daily_habits),
    stringResource(R.string.tasks_tab_productivity)
  )

  Box(modifier = Modifier.fillMaxSize().appScreenBackground()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.surface)
          .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
      ) {
        Text(
          text = stringResource(R.string.tasks_selection_title),
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        Text(
          text = stringResource(R.string.tasks_selection_sub),
          fontSize = 12.sp,
          color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color.Transparent,
          contentColor = if (colors.isDark) colors.infoAccent else colors.textPrimary,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
              color = if (colors.isDark) colors.infoAccent else colors.primary,
              height = 3.dp
            )
          }
        ) {
          tabs.forEachIndexed { index, title ->
            val selected = selectedTab == index
            Tab(
              selected = selected,
              onClick = { selectedTab = index },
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
                .testTag("tasks_tab_$index")
            )
          }
        }
      }

      when (selectedTab) {
        0 -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = stringResource(R.string.tasks_quick_quiz_modes),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  items(QuizMode.entries) { mode ->
                    val isSelected = selectedQuizMode == mode
                    Surface(
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                          width = if (isSelected) 1.5.dp else 1.dp,
                          color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                          shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onStartModeQuiz(mode) }
                        .testTag("tasks_quiz_mode_${mode.name}"),
                      color = if (isSelected) {
                        if (colors.isDark) colors.surfaceRaised else DeepNavy
                      } else {
                        colors.surface
                      }
                    ) {
                      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                          text = mode.localizedLabel(context),
                          fontSize = 12.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (isSelected) WarmIvory else colors.textPrimary
                        )
                        Text(
                          text = stringResource(R.string.tasks_tap_to_launch),
                          fontSize = 10.sp,
                          color = if (isSelected) WarmIvoryMuted else colors.textSecondary
                        )
                      }
                    }
                  }
                }
              }
            }

            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = stringResource(R.string.tasks_statutory_modules),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.tasks_domains_count, LegalCategory.entries.size),
                  fontSize = 12.sp,
                  color = colors.textSecondary,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }

            items(LegalCategory.values().toList()) { category ->
              LegalTaskCard(
                category = category,
                onStart = { onStartCategoryQuiz(category) }
              )
            }
          }
        }

        1 -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = MsAttorneyTheme.cardBorder()
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = colors.infoAccent,
                    modifier = Modifier.size(28.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = stringResource(R.string.tasks_consistency_tracker),
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.textPrimary
                    )
                    Text(
                      text = stringResource(R.string.tasks_habits_self_reported),
                      fontSize = 11.sp,
                      color = colors.textSecondary
                    )
                  }
                }
              }
            }

            if (habits.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = colors.surface),
                  border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                  Text(
                    text = stringResource(R.string.tasks_no_habits_empty),
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(16.dp)
                  )
                }
              }
            }

            items(habits, key = { it.id }) { habit ->
              HabitTaskCard(
                habit = habit,
                onToggle = { onToggleHabit(habit.id) },
                onEdit = { onEditHabit(habit) },
                onDelete = { onDeleteHabit(habit.id) }
              )
            }

            item {
              Spacer(modifier = Modifier.height(60.dp))
            }
          }
        }

        2 -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            item {
              StudyTimerWidget(
                secondsRemaining = timerSeconds,
                isRunning = isTimerRunning,
                onStart = onStartTimer,
                onPause = onPauseTimer,
                onReset = onResetTimer
              )
            }

            item {
              Text(
                text = stringResource(R.string.tasks_available_challenges),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }

            items(challenges) { challenge ->
              ChallengeTaskCard(
                challenge = challenge,
                onStart = { onStartChallenge(challenge) }
              )
            }
          }
        }
      }
    }

    if (selectedTab == 1) {
      FloatingActionButton(
        onClick = onOpenAddHabit,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(24.dp)
          .accessibleFocusRing(RoundedCornerShape(16.dp))
          .testTag("add_habit_fab"),
        containerColor = colors.accentGold,
        contentColor = colors.onAccent
      ) {
        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.tasks_add_habit_cd))
      }
    }
  }
}

@Composable
private fun LegalTaskCard(
  category: LegalCategory,
  onStart: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val topicColor = colors.topicAccent(category)
  val categoryTitle = category.localizedTitle(context)
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable { onStart() },
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    border = MsAttorneyTheme.cardBorder()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
    ) {
      Box(
        modifier = Modifier
          .width(4.dp)
          .fillMaxHeight()
          .background(topicColor)
      )
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(topicColor),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = categoryTitle.take(1),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onTopicAccent(category)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = categoryTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = category.localizedSubtitle(context),
                fontSize = 12.sp,
                color = colors.textSecondary
              )
            }
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(colors.goldContainer)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = stringResource(R.string.tasks_plus_xp, 10),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = colors.onGoldContainer
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DifficultyTag(difficulty = Difficulty.MEDIUM)
            TimeTag(minutes = 5)
          }

          Button(
            onClick = onStart,
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("start_legal_task_${category.code}")
          ) {
            Text(stringResource(R.string.tasks_solve_questions_cd), fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun HabitTaskCard(
  habit: DailyHabit,
  onToggle: () -> Unit,
  onEdit: (() -> Unit)? = null,
  onDelete: (() -> Unit)? = null
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable { onToggle() },
    shape = RoundedCornerShape(14.dp),
    border = MsAttorneyTheme.cardBorder(
      color = if (habit.isCompleted) colors.infoAccent else colors.borderSubtle
    ),
    colors = CardDefaults.cardColors(
      containerColor = if (habit.isCompleted) colors.surfaceRaised else colors.surface
    )
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = if (habit.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
        contentDescription = if (habit.isCompleted) stringResource(R.string.tasks_done_cd) else stringResource(R.string.tasks_incomplete_cd),
        tint = if (habit.isCompleted) colors.infoAccent else colors.textSecondary,
        modifier = Modifier.size(26.dp)
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = habit.localizedTitle(context),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f, fill = false)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(colors.surfaceRaised)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = habit.timeSlot.localizedLabel(context),
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = habit.localizedDescription(context),
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        if (habit.streakDays > 0) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(colors.streakChipBg)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Icon(
              Icons.Default.LocalFireDepartment,
              contentDescription = null,
              tint = GoldOnDark,
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = stringResource(R.string.tasks_streak_days_short, habit.streakDays),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = WarmIvory
            )
          }
        }

        Text(
          text = if (habit.isCompleted) stringResource(R.string.tasks_completed_plus_xp) else stringResource(R.string.tasks_plus_xp, 10),
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.goldTextOnLight
        )
      }

      if (onEdit != null) {
        IconButton(
          onClick = onEdit,
          modifier = Modifier
            .size(48.dp)
            .testTag("edit_habit_${habit.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = stringResource(R.string.tasks_edit_habit_cd),
            tint = colors.textPrimary,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier
            .size(48.dp)
            .testTag("delete_habit_${habit.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = stringResource(R.string.tasks_delete_habit_cd),
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ChallengeTaskCard(
  challenge: ProductivityChallenge,
  onStart: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp)),
    colors = CardDefaults.cardColors(containerColor = colors.surface)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = challenge.localizedTitle(context),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = challenge.localizedDescription(context),
            fontSize = 12.sp,
            color = colors.textSecondary
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.goldContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = stringResource(R.string.tasks_plus_xp, challenge.points),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onGoldContainer
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DifficultyTag(difficulty = challenge.difficulty)
          TimeTag(minutes = challenge.durationMinutes)
        }

        if (challenge.isCompleted) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = colors.infoAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.tasks_completed_label), fontSize = 12.sp, color = colors.textPrimary, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onStart,
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("start_challenge_${challenge.id}")
          ) {
            Text(stringResource(R.string.tasks_begin_challenge), fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun StudyTimerWidget(
  secondsRemaining: Int,
  isRunning: Boolean,
  onStart: () -> Unit,
  onPause: () -> Unit,
  onReset: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val minutes = secondsRemaining / 60
  val seconds = secondsRemaining % 60
  val timeString = String.format(Locale.US, "%02d:%02d", minutes, seconds)

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
    border = MsAttorneyTheme.cardBorder(),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = InfoAccentDark, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.tasks_deep_focus_title),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = WarmIvory
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.streakChipBg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(stringResource(R.string.tasks_focus_xp_note), fontSize = 10.sp, color = GoldOnDark, fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = timeString,
        fontSize = 38.sp,
        fontWeight = FontWeight.Bold,
        color = WarmIvory,
        letterSpacing = 2.sp
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isRunning) {
          Button(
            onClick = onStart,
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.tasks_start_focus), fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onPause,
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Pause, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.tasks_pause), fontWeight = FontWeight.Bold)
          }
        }

        OutlinedButton(
          onClick = onReset,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.5.dp, WarmIvoryMuted),
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Icon(Icons.Default.Replay, contentDescription = null, tint = WarmIvory)
          Spacer(modifier = Modifier.width(4.dp))
          Text(stringResource(R.string.tasks_reset), color = WarmIvory, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun DifficultyTag(difficulty: Difficulty) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(colors.surfaceRaised)
      .border(1.dp, colors.borderSubtle, RoundedCornerShape(6.dp))
      .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Text(
      text = difficulty.localizedLabel(context),
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = colors.textPrimary
    )
  }
}

@Composable
private fun TimeTag(minutes: Int) {
  val colors = MsAttorneyTheme.colors
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(colors.surfaceRaised)
      .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Icon(
      imageVector = Icons.Default.Timer,
      contentDescription = null,
      tint = colors.textSecondary,
      modifier = Modifier.size(12.dp)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = stringResource(R.string.tasks_duration_mins, minutes),
      fontSize = 11.sp,
      color = colors.textSecondary
    )
  }
}
