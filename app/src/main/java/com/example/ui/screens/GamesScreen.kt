package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyHabit
import com.example.data.model.LegalCategory
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LessonNode
import com.example.data.model.MistakeItem
import com.example.data.model.ProductivityChallenge
import com.example.data.model.QuizMode
import com.example.data.repository.LegalRepository
import com.example.ui.components.LegalLearningPath
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground

@Composable
fun GamesScreen(
  learningUnits: List<LegalLearningUnit>,
  habits: List<DailyHabit>,
  challenges: List<ProductivityChallenge>,
  mistakes: List<MistakeItem>,
  timerSeconds: Int,
  isTimerRunning: Boolean,
  selectedQuizMode: QuizMode = QuizMode.CATEGORY,
  courtroomHighScore: Int = 0,
  onStartLessonNode: (node: LessonNode) -> Unit,
  onStartCategoryQuiz: (category: LegalCategory) -> Unit,
  onStartModeQuiz: (QuizMode) -> Unit = {},
  onLaunchCourtroomGame: () -> Unit = {},
  onStartChallenge: (challenge: ProductivityChallenge) -> Unit,
  onToggleHabit: (habitId: String) -> Unit,
  onRetryMistake: (mistakeItem: MistakeItem) -> Unit,
  onStartTimer: () -> Unit,
  onPauseTimer: () -> Unit,
  onResetTimer: () -> Unit,
  onOpenAddHabit: () -> Unit = {},
  onEditHabit: (DailyHabit) -> Unit = {},
  onDeleteHabit: (String) -> Unit = {},
  playableLessonIds: Set<String> = LegalRepository.playableLessonIdsFor(learningUnits, LegalDataSeed.questions),
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  var selectedSubTab by remember { mutableIntStateOf(0) }
  val unmasteredMistakes = mistakes.filter { !it.isMastered }

  Column(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground()
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("games_screen")
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(
          text = stringResource(R.string.games_hub_title),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary
        )
        Text(
          text = stringResource(R.string.games_sub_desc),
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.infoContainer,
        border = MsAttorneyTheme.cardBorder()
      ) {
        Text(
          text = stringResource(R.string.ads_free_app_badge),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = colors.onInfoContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Featured Interactive Courtroom Arcade Card (Navy Gradient Overlay over illustration)
    Card(
      shape = RoundedCornerShape(16.dp),
      border = MsAttorneyTheme.cardBorder(),
      modifier = Modifier
        .fillMaxWidth()
        .accessibleFocusRing(RoundedCornerShape(16.dp))
        .clickable { onLaunchCourtroomGame() }
        .testTag("launch_courtroom_arcade_card")
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 92.dp)
          .height(IntrinsicSize.Min)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_courtroom_arcade),
          contentDescription = stringResource(R.string.games_courtroom_banner_cd),
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(colors.heroScrimBottom, colors.heroScrimMid, colors.heroScrimTop)
              )
            )
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = stringResource(R.string.games_courtroom_banner_title),
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = WarmIvory
            )
            Text(
              text = stringResource(R.string.games_beat_gavel, courtroomHighScore),
              fontSize = 11.sp,
              color = WarmIvoryMuted
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.heroCardSurface,
            border = MsAttorneyTheme.cardBorder()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = stringResource(R.string.games_play_courtroom_cd),
                tint = WarmIvory,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.games_play_now),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WarmIvory
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Sub-Tabs
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      listOf(
        stringResource(R.string.games_tab_path_emoji),
        stringResource(R.string.games_tab_arena_emoji),
        stringResource(R.string.games_tab_mistakes_count, unmasteredMistakes.size),
        stringResource(R.string.games_tab_habits_emoji)
      ).forEachIndexed { index, title ->
        val isSelected = selectedSubTab == index
        val activeBg = if (colors.isDark) colors.surfaceRaised else DeepNavy
        val activeFg = WarmIvory
        Surface(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
              width = 1.dp,
              color = if (isSelected) colors.border else colors.borderSubtle,
              shape = RoundedCornerShape(10.dp)
            )
            .clickable { selectedSubTab = index },
          color = if (isSelected) activeBg else colors.surface
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = title,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) activeFg else colors.textPrimary,
              textAlign = TextAlign.Center,
              maxLines = 2
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    when (selectedSubTab) {
      0 -> {
        LegalLearningPath(
          units = learningUnits,
          onStartLesson = onStartLessonNode,
          playableLessonIds = playableLessonIds,
          modifier = Modifier.fillMaxSize()
        )
      }

      1 -> {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            Text(
              text = stringResource(R.string.games_choose_mode),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.padding(vertical = 4.dp)
            )
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              items(QuizMode.entries.size) { modeIdx ->
                val mode = QuizMode.entries[modeIdx]
                val isSelected = selectedQuizMode == mode
                Card(
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) colors.heroCardSurface else colors.surface
                  ),
                  border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) colors.border else colors.borderSubtle
                  ),
                  modifier = Modifier
                    .width(170.dp)
                    .clickable { onStartModeQuiz(mode) }
                    .testTag("arena_quiz_mode_${mode.name}")
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = mode.localizedLabel(context),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isSelected) WarmIvory else colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = mode.localizedDescription(context),
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                      maxLines = 3,
                      color = if (isSelected) WarmIvoryMuted else colors.textSecondary
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
          }

          item {
            Text(
              text = stringResource(R.string.games_select_subject),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.padding(vertical = 4.dp)
            )
          }

          items(LegalCategory.entries.size) { index ->
            val cat = LegalCategory.entries[index]
            val topicAccent = colors.topicAccent(cat)
            val topicContainer = colors.topicContainer(cat)
            val onTopicContainer = colors.onTopicContainer(cat)

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = colors.surface),
              border = MsAttorneyTheme.cardBorder(),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onStartCategoryQuiz(cat) }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(topicAccent)
                )
                Row(
                  modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(42.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(topicContainer)
                      .border(1.dp, topicAccent, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = cat.code.take(2),
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = onTopicContainer
                    )
                  }

                  Spacer(modifier = Modifier.width(12.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = cat.localizedTitle(context),
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.textPrimary
                    )
                    Text(
                      text = cat.localizedSubtitle(context),
                      fontSize = 11.sp,
                      color = colors.textSecondary
                    )
                  }

                  Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.games_play_now),
                    tint = topicAccent
                  )
                }
              }
            }
          }
        }
      }

      2 -> {
        MistakesScreen(
          mistakes = mistakes,
          onRetryMistake = onRetryMistake,
          onExploreQuestions = { selectedSubTab = 1 }
        )
      }

      3 -> {
        TasksScreen(
          habits = habits,
          challenges = challenges,
          timerSeconds = timerSeconds,
          isTimerRunning = isTimerRunning,
          selectedQuizMode = selectedQuizMode,
          onToggleHabit = onToggleHabit,
          onStartCategoryQuiz = onStartCategoryQuiz,
          onStartModeQuiz = onStartModeQuiz,
          onStartChallenge = onStartChallenge,
          onOpenAddHabit = onOpenAddHabit,
          onEditHabit = onEditHabit,
          onDeleteHabit = onDeleteHabit,
          onStartTimer = onStartTimer,
          onPauseTimer = onPauseTimer,
          onResetTimer = onResetTimer
        )
      }
    }
  }
}
