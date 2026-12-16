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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.ads.SmartBannerAd
import com.example.data.datasource.AttorneyGreeting
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.DailyHabit
import com.example.data.model.DailyQuest
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LessonNode
import com.example.data.model.PathTrack
import com.example.data.model.ProductivityChallenge
import com.example.data.model.ScratchCard
import com.example.data.model.UserProfile
import com.example.data.repository.LegalRepository
import com.example.ui.components.ComingSoonLessonSheet
import com.example.ui.components.DailyQuestsCard
import com.example.ui.components.LegalLearningPath
import com.example.ui.components.ScratchCardsSection
import com.example.ui.components.UserAvatar
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.InfoAccentDark
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import com.example.ui.viewmodel.AppTab

@Composable
fun HomeScreen(
  userProfile: UserProfile,
  greeting: AttorneyGreeting,
  scratchCards: List<ScratchCard>,
  learningUnits: List<LegalLearningUnit>,
  dailyQuests: List<DailyQuest>,
  habits: List<DailyHabit>,
  challenges: List<ProductivityChallenge>,
  unmasteredMistakesCount: Int,
  totalAttempted: Int,
  totalCorrect: Int,
  userLeaderboardRank: Int = 3,
  onNavigateTab: (AppTab) -> Unit,
  onStartTodayChallenge: () -> Unit,
  onStartQuizCategory: (LegalCategory) -> Unit,
  onStartLessonNode: (LessonNode) -> Unit,
  onClaimQuest: (String) -> Unit,
  onToggleHabit: (String) -> Unit,
  onScratchCardClick: (ScratchCard) -> Unit,
  onResetScratchCards: () -> Unit,
  onOpenGemShop: () -> Unit = {},
  onOpenHeartsDialog: () -> Unit = {},
  onStartSpotTheRisk: () -> Unit = {},
  selectedTrack: PathTrack = PathTrack.KNOW_YOUR_LAW,
  canSeeChambers: Boolean = false,
  onSelectTrack: (PathTrack) -> Unit = {},
  onOpenHelpSafety: () -> Unit = {},
  playableLessonIds: Set<String> = LegalRepository.playableLessonIdsFor(learningUnits, LegalDataSeed.questions),
  onComingSoonLessonClick: ((LessonNode) -> Unit)? = null
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val scrollState = rememberScrollState()
  var localComingSoonLesson by remember { mutableStateOf<LessonNode?>(null) }
  val completedHabitsCount = habits.count { it.isCompleted }
  val habitProgress = if (habits.isNotEmpty()) completedHabitsCount.toFloat() / habits.size else 0f
  val simplifiedHome =
    !FeatureFlags.enableScratchCards &&
      !FeatureFlags.enableLeaderboard &&
      !FeatureFlags.enableWellnessHabits &&
      !FeatureFlags.enableGamesHub

  Column(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .verticalScroll(scrollState)
      .padding(bottom = 24.dp)
  ) {
    if (simplifiedHome) {
      // Focused Play Tab: 1) Greeting + Streak, 2) One large gold button "Start today's 5-minute drill", 3) Learning Path
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .testTag("home_greeting_streak_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
        border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.55f))
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            UserAvatar(
              profile = userProfile,
              size = 48.dp,
              showRing = true,
              modifier = Modifier.testTag("home_greeting_avatar")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = greeting.greetingTitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvoryMuted
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.home_hello_name, userProfile.displayName),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = greeting.dayWish,
            fontSize = 13.sp,
            color = WarmIvoryMuted,
            lineHeight = 18.sp
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = colors.streakChipBg,
              border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.5f)),
              modifier = Modifier.testTag("home_streak_pill")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.LocalFireDepartment,
                  contentDescription = stringResource(R.string.home_daily_streak_cd),
                  tint = GoldOnDark,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = pluralStringResource(
                    R.plurals.home_streak_days,
                    userProfile.streakDays,
                    userProfile.streakDays
                  ),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(20.dp),
              color = colors.streakChipBg,
              border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.35f)),
              modifier = Modifier.testTag("home_xp_pill")
            ) {
              Text(
                text = stringResource(R.string.home_xp_pill, userProfile.totalPoints),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GoldOnDark,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
              )
            }
          }
        }
      }

      if (FeatureFlags.enableHelpSafety) {
        HomeHelpSafetyRow(onOpenHelpSafety = onOpenHelpSafety)
        Spacer(modifier = Modifier.height(8.dp))
      }

      Button(
        onClick = onStartTodayChallenge,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .heightIn(min = 56.dp)
          .accessibleFocusRing(RoundedCornerShape(14.dp))
          .testTag("start_today_challenge_button"),
        colors = MsAttorneyTheme.primaryButtonColors(),
        shape = RoundedCornerShape(14.dp)
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = colors.onAccent)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.home_start_today_drill),
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      val contractsAccent = colors.topicAccent(LegalCategory.CONTRACT_LAW)
      val onContractsAccent = colors.onTopicAccent(LegalCategory.CONTRACT_LAW)
      val contractsContainer = colors.topicContainer(LegalCategory.CONTRACT_LAW)
      val onContractsContainer = colors.onTopicContainer(LegalCategory.CONTRACT_LAW)

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable { onStartSpotTheRisk() }
          .testTag("start_spot_the_risk_button"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .width(5.dp)
              .fillMaxHeight()
              .background(contractsAccent)
          )
          Row(
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(contractsContainer)
                  .border(1.dp, contractsAccent, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Gavel,
                  contentDescription = stringResource(R.string.home_spot_the_risk),
                  tint = onContractsContainer,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(R.string.home_spot_the_risk),
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                Text(
                  text = stringResource(R.string.home_spot_the_risk_sub),
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = contractsAccent
            ) {
              Text(
                text = stringResource(R.string.home_play_arrow),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = onContractsAccent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
    } else {
      // 1. Hero Banner with Deep Navy Gradient Scrim over existing illustration
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .testTag("home_hero_banner")
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_attorney),
          contentDescription = stringResource(R.string.app_name),
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )

        // Deep Navy (#0B1F3A) interim gradient overlay for Warm Ivory legibility
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  colors.heroScrimTop,
                  colors.heroScrimMid,
                  colors.heroScrimBottom
                )
              )
            )
        )

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceRaised,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = InfoAccentDark,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.home_daily_legal_mastery),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(profile = userProfile, size = 40.dp, showRing = true)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.home_welcome_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
              )
              Text(
                text = stringResource(R.string.home_welcome_subtitle, userProfile.displayName),
                fontSize = 13.sp,
                color = WarmIvoryMuted
              )
            }
          }
        }
      }

      if (FeatureFlags.enableHelpSafety) {
        Spacer(modifier = Modifier.height(8.dp))
        HomeHelpSafetyRow(onOpenHelpSafety = onOpenHelpSafety)
      }

      // 2. Daily Feature: Attorney Wishes & 4 Mystery Scratch Cards
      if (FeatureFlags.enableScratchCards) {
        ScratchCardsSection(
          greeting = greeting,
          advocateName = userProfile.displayName,
          scratchCards = scratchCards,
          onCardClick = onScratchCardClick,
          onResetCards = onResetScratchCards
        )
      }

      if (FeatureFlags.enableHeartsLimit && userProfile.hearts <= 0) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onOpenHeartsDialog() }
            .testTag("home_zero_hearts_banner"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = colors.warningContainer),
          border = BorderStroke(1.dp, colors.onWarningContainer.copy(alpha = 0.45f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.home_out_of_hearts, userProfile.maxHearts),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onWarningContainer
              )
              Text(
                text = stringResource(R.string.home_refill_hearts_desc),
                fontSize = 11.sp,
                color = colors.onWarningContainer
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onOpenHeartsDialog,
              colors = MsAttorneyTheme.secondaryButtonColors(),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(stringResource(R.string.home_refill), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // 3. Primary Call To Action: "Start Today's Challenge" (Gold Fill + Navy Text)
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .testTag("start_today_challenge_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.borderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.home_featured_sprint),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = colors.infoAccent
            )
            Text(
              text = stringResource(R.string.home_featured_topic),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(R.string.home_featured_duration),
              fontSize = 12.sp,
              color = colors.textSecondary
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Button(
            onClick = onStartTodayChallenge,
            modifier = Modifier
              .accessibleFocusRing(RoundedCornerShape(12.dp))
              .testTag("start_today_challenge_button"),
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = colors.onAccent)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.home_start_today_drill), fontWeight = FontWeight.Bold)
          }
        }
      }

      // 3b. Featured Ms. Attorney AI Companion Card
      if (FeatureFlags.enableAiTopBarButton) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onNavigateTab(AppTab.AI_CHAT) }
            .testTag("home_ai_study_bot_card"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(colors.surfaceRaised)
                  .border(1.dp, colors.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = stringResource(R.string.top_bar_ai_cd),
                  tint = colors.infoAccent,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(R.string.home_ai_companion_title),
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
                Text(
                  text = stringResource(R.string.home_ai_companion_sub),
                  fontSize = 11.sp,
                  color = WarmIvoryMuted
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = { onNavigateTab(AppTab.AI_CHAT) },
              modifier = Modifier
                .height(48.dp)
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .testTag("home_open_ai_bot_button"),
              border = BorderStroke(1.5.dp, colors.border),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(stringResource(R.string.home_open), fontWeight = FontWeight.Bold, color = WarmIvory, fontSize = 12.sp)
            }
          }
        }
      }

      // 4. League Standing Banner
      if (FeatureFlags.enableLeaderboard) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onNavigateTab(AppTab.PROGRESS) }
            .testTag("home_league_banner"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "🥇", fontSize = 26.sp)
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = stringResource(R.string.home_league_rank, userProfile.currentLeague, userLeaderboardRank),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                Text(
                  text = stringResource(R.string.home_league_sub, userProfile.totalPoints),
                  fontSize = 11.sp,
                  color = colors.textSecondary
                )
              }
            }
            Text(
              text = stringResource(R.string.home_leaderboard_arrow),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = colors.infoAccent
            )
          }
        }
      }

      // 5. Daily Quests Section
      if (FeatureFlags.enableScratchCards) {
        DailyQuestsCard(
          quests = dailyQuests,
          onClaimQuest = onClaimQuest,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
      }
    }

    // 6. Stepping Interactive Learning Path (Three Tracks: Know Your Law, Docket, role-gated Chambers)
    val availableTracks = if (canSeeChambers) {
      listOf(PathTrack.KNOW_YOUR_LAW, PathTrack.DOCKET, PathTrack.CHAMBERS)
    } else {
      listOf(PathTrack.KNOW_YOUR_LAW, PathTrack.DOCKET)
    }
    val effectiveTrack = if (selectedTrack == PathTrack.CHAMBERS && !canSeeChambers) {
      PathTrack.KNOW_YOUR_LAW
    } else {
      selectedTrack
    }
    val trackUnits = learningUnits.filter { unit ->
      unit.track == effectiveTrack && unit.lessons.any { it.id in playableLessonIds }
    }
    val trackLessons = trackUnits.flatMap { it.lessons }.filter { it.id in playableLessonIds }
    val completedTrackLessons = trackLessons.count { it.isCompleted }
    val trackProgressText = when (effectiveTrack) {
      PathTrack.DOCKET -> if (trackUnits.isEmpty()) {
        stringResource(R.string.common_coming_soon)
      } else {
        pluralStringResource(R.plurals.home_docket_editions, trackUnits.size, trackUnits.size)
      }
      PathTrack.KNOW_YOUR_LAW,
      PathTrack.CHAMBERS -> stringResource(
        R.string.home_track_lessons_progress,
        completedTrackLessons,
        trackLessons.size
      )
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = stringResource(R.string.home_your_learning_path),
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        Text(
          text = trackProgressText,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textSecondary,
          modifier = Modifier.testTag("track_progress_label")
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("track_switcher_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        availableTracks.forEach { track ->
          val isSelected = effectiveTrack == track
          val label = track.localizedLabel(context)
          val semanticsDescription = if (isSelected) {
            stringResource(R.string.home_track_selected_cd, label)
          } else {
            stringResource(R.string.home_track_unselected_cd, label)
          }
          val containerColor = when {
            isSelected && track == PathTrack.CHAMBERS -> colors.chambersBannerBg
            isSelected && colors.isDark -> colors.surfaceRaised
            isSelected -> colors.primary
            else -> colors.surface
          }
          val contentColor = if (isSelected) colors.onNavSelected else colors.textPrimary
          val borderColor = when {
            isSelected -> colors.accentGold
            else -> colors.borderSubtle
          }

          Surface(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .accessibleFocusRing(RoundedCornerShape(12.dp))
              .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
              )
              .clickable { onSelectTrack(track) }
              .semantics {
                contentDescription = semanticsDescription
              }
              .testTag("track_tab_${track.name.lowercase()}"),
            color = containerColor
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
              Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                textAlign = TextAlign.Center
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (effectiveTrack == PathTrack.DOCKET && trackUnits.isEmpty()) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("docket_coming_soon_card"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = stringResource(R.string.home_docket_banner),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.sp),
              color = colors.infoAccent
            )
            Text(
              text = stringResource(R.string.home_docket_coming_soon_title),
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(R.string.home_docket_coming_soon_desc),
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = colors.textSecondary
            )
            Text(
              text = stringResource(R.string.common_disclaimer_info_only),
              fontSize = 11.sp,
              color = colors.textSecondary
            )
          }
        }
      } else {
        LegalLearningPath(
          units = trackUnits,
          onStartLesson = onStartLessonNode,
          playableLessonIds = playableLessonIds,
          onComingSoonLessonClick = onComingSoonLessonClick ?: { localComingSoonLesson = it }
        )
      }
    }

    if (onComingSoonLessonClick == null) {
      localComingSoonLesson?.let { lesson ->
        ComingSoonLessonSheet(
          node = lesson,
          onDismiss = { localComingSoonLesson = null }
        )
      }
    }

    if (!simplifiedHome) {
      // 7. Daily Progress Summary Grid
      if (FeatureFlags.enableWellnessHabits || FeatureFlags.enableLeaderboard) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Habits Progress Card
          if (FeatureFlags.enableWellnessHabits) {
            Card(
              modifier = Modifier
                .weight(1f)
                .clickable { onNavigateTab(AppTab.TASKS) },
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = colors.surface),
              border = BorderStroke(1.dp, colors.borderSubtle),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = stringResource(R.string.home_daily_routine),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                  )
                  Text(
                    text = "$completedHabitsCount/${habits.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                  progress = { habitProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = colors.infoAccent,
                  trackColor = colors.borderSubtle
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text = if (habitProgress >= 1f) {
                    stringResource(R.string.home_habits_all_done)
                  } else {
                    stringResource(R.string.home_habits_percent, (habitProgress * 100).toInt())
                  },
                  fontSize = 11.sp,
                  fontWeight = if (habitProgress >= 1f) FontWeight.SemiBold else FontWeight.Normal,
                  color = if (habitProgress >= 1f) colors.infoAccent else colors.textSecondary
                )
              }
            }
          }

          // Quiz & Accuracy Card
          Card(
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateTab(AppTab.PROGRESS) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.borderSubtle),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              val accuracy = if (totalAttempted > 0) ((totalCorrect.toFloat() / totalAttempted) * 100).toInt() else 0
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = stringResource(R.string.home_quiz_accuracy),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textSecondary
                )
                Text(
                  text = "$accuracy%",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.infoAccent
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              LinearProgressIndicator(
                progress = { accuracy / 100f },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
                color = colors.infoAccent,
                trackColor = colors.borderSubtle
              )

              Spacer(modifier = Modifier.height(8.dp))

              Text(
                text = stringResource(R.string.home_accuracy_of, totalCorrect, totalAttempted),
                fontSize = 11.sp,
                color = colors.textSecondary
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(18.dp))
      }

      // 8. Quick Access Hub
      if (FeatureFlags.enableGamesHub || FeatureFlags.enableWellnessHabits || FeatureFlags.enableLeaderboard) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Text(
            text = stringResource(R.string.home_quick_access_hub),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            QuickAccessTile(
              title = stringResource(R.string.home_quick_legal_quiz),
              subtitle = stringResource(R.string.home_quick_topics_count),
              icon = Icons.AutoMirrored.Filled.MenuBook,
              iconTint = colors.textPrimary,
              bgContainer = colors.surfaceRaised,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AppTab.LEARN) }
            )

            if (FeatureFlags.enableWellnessHabits) {
              QuickAccessTile(
                title = stringResource(R.string.home_quick_daily_habits),
                subtitle = stringResource(R.string.home_quick_routines_count, habits.size),
                icon = Icons.AutoMirrored.Filled.Assignment,
                iconTint = colors.onInfoContainer,
                bgContainer = colors.infoContainer,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.TASKS) }
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            QuickAccessTile(
              title = stringResource(R.string.home_quick_mistake_book),
              subtitle = stringResource(R.string.home_quick_review_count, unmasteredMistakesCount),
              icon = Icons.Default.EditNote,
              iconTint = colors.textPrimary,
              bgContainer = colors.surfaceRaised,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AppTab.MISTAKES) }
            )

            if (FeatureFlags.enableLeaderboard) {
              QuickAccessTile(
                title = stringResource(R.string.home_quick_leaderboard),
                subtitle = stringResource(R.string.home_quick_rank, userLeaderboardRank),
                icon = Icons.Default.EmojiEvents,
                iconTint = colors.onInfoContainer,
                bgContainer = colors.infoContainer,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.PROGRESS) }
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }

      // 9. Today's Routine Habits
      if (FeatureFlags.enableWellnessHabits) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.home_todays_routine_title),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )

            Text(
              text = stringResource(R.string.home_view_all),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.infoAccent,
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onNavigateTab(AppTab.TASKS) }
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          habits.take(3).forEach { habit ->
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                  width = 1.dp,
                  color = if (habit.isCompleted) colors.infoAccent.copy(alpha = 0.55f) else colors.borderSubtle,
                  shape = RoundedCornerShape(12.dp)
                )
                .clickable { onToggleHabit(habit.id) },
              color = if (habit.isCompleted) colors.surfaceRaised else colors.surface
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (habit.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                  contentDescription = if (habit.isCompleted) {
                    stringResource(R.string.home_completed_cd)
                  } else {
                    stringResource(R.string.home_not_completed_cd)
                  },
                  tint = if (habit.isCompleted) colors.infoAccent else colors.textSecondary,
                  modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = habit.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "${habit.timeSlot.localizedLabel(context)} • ${habit.description}",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                  )
                }

                if (habit.streakDays > 0) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.streakChipBg
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                      Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = GoldOnDark,
                        modifier = Modifier.size(12.dp)
                      )
                      Spacer(modifier = Modifier.width(2.dp))
                      Text(
                        text = stringResource(R.string.home_streak_days_short, habit.streakDays),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmIvory
                      )
                    }
                  }
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }

      // Google AdMob Partner Banner Ad
      if (FeatureFlags.enableGemShop || FeatureFlags.enableScratchCards) {
        SmartBannerAd(
          isProUser = userProfile.isPro,
          onUpgradeClick = onOpenGemShop
        )
        Spacer(modifier = Modifier.height(14.dp))
      }

      // 10. Recommended Legal Topics
      if (FeatureFlags.enableGamesHub) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Text(
            text = stringResource(R.string.home_explore_domains),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )

          Spacer(modifier = Modifier.height(10.dp))

          LegalCategory.values().take(4).forEach { cat ->
            val topicAccent = colors.topicAccent(cat)
            val topicContainer = colors.topicContainer(cat)
            val onTopicContainer = colors.onTopicContainer(cat)

            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                .clickable { onStartQuizCategory(cat) },
              color = colors.surface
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
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(36.dp)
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

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                      Text(
                        text = cat.localizedTitle(context),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                      )
                      Text(
                        text = cat.localizedSubtitle(context),
                        fontSize = 11.sp,
                        color = colors.textSecondary
                      )
                    }
                  }

                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.home_start_topic_cd),
                    tint = topicAccent,
                    modifier = Modifier.size(18.dp)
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

@Composable
private fun QuickAccessTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  bgContainer: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
      .clickable { onClick() },
    color = colors.surface
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(bgContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = iconTint,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column {
        Text(
          text = title,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        Text(
          text = subtitle,
          fontSize = 11.sp,
          color = colors.textSecondary
        )
      }
    }
  }
}

@Composable
private fun HomeHelpSafetyRow(onOpenHelpSafety: () -> Unit) {
  val colors = MsAttorneyTheme.colors
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = colors.surface,
    border = MsAttorneyTheme.cardBorder(),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .accessibleFocusRing(RoundedCornerShape(12.dp))
      .clickable { onOpenHelpSafety() }
      .testTag("home_help_safety_row")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Shield,
        contentDescription = null,
        tint = colors.error,
        modifier = Modifier.size(18.dp)
      )
      Text(
        text = stringResource(R.string.home_help_safety_row),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.textPrimary,
        modifier = Modifier.weight(1f)
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = colors.infoAccent,
        modifier = Modifier.size(16.dp)
      )
    }
  }
}
