package com.example.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.DarkBgBottom
import com.example.ui.theme.DarkBgTop
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.InfoAccentDark
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.NavyBorderSubtleDark
import com.example.ui.theme.NavySurfaceDark
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import kotlin.math.ceil

@Composable
fun CourtroomObjectionGame(
  initialHighScore: Int,
  onCompleteRewards: (xpEarned: Int, gemsEarned: Int, finalScore: Int, roundsCleared: Int) -> Unit,
  onExitGame: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val engine = remember { CourtroomGameEngine() }
  val soundEffects = remember { CourtroomSoundEffects() }
  var state by remember {
    mutableStateOf(engine.createInitialState(highScore = initialHighScore))
  }
  var rewardsClaimedForRun by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    onDispose {
      soundEffects.isMuted = true
    }
  }

  LaunchedEffect(state.soundMuted) {
    soundEffects.isMuted = state.soundMuted
  }

  // Real frame-delta loop using withFrameNanos (clamped <= 0.05s inside engine.tick)
  LaunchedEffect(state.phase, state.lastVerdict) {
    if (state.phase == CourtroomPhase.PLAYING && state.lastVerdict == null) {
      var lastNanos = 0L
      while (state.phase == CourtroomPhase.PLAYING && state.lastVerdict == null) {
        withFrameNanos { frameNanos ->
          if (lastNanos != 0L) {
            val dt = (frameNanos - lastNanos) / 1_000_000_000f
            val previousPhase = state.phase
            val previousVerdict = state.lastVerdict
            state = engine.tick(state, dt)
            if (previousVerdict == null && state.lastVerdict != null) {
              soundEffects.playGavelStrike()
            }
            if (previousPhase != CourtroomPhase.MISTRIAL && state.phase == CourtroomPhase.MISTRIAL) {
              soundEffects.playOverruledBuzz()
            }
          }
          lastNanos = frameNanos
        }
      }
    }
  }

  // Award XP & Gems once per completed run (Victory or Mistrial with progress)
  LaunchedEffect(state.phase) {
    if ((state.phase == CourtroomPhase.VICTORY || state.phase == CourtroomPhase.MISTRIAL) && !rewardsClaimedForRun) {
      rewardsClaimedForRun = true
      if (state.phase == CourtroomPhase.VICTORY) {
        soundEffects.playVictoryFanfare()
      }
      if (state.xpEarned > 0 || state.gemsEarned > 0) {
        onCompleteRewards(state.xpEarned, state.gemsEarned, state.score, state.roundsCleared)
      }
    }
  }

  BackHandler {
    when (state.phase) {
      CourtroomPhase.PLAYING -> state = engine.togglePause(state)
      CourtroomPhase.PAUSED -> state = engine.togglePause(state)
      else -> onExitGame()
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(DarkBgTop, DarkBgBottom)
        )
      )
      .statusBarsPadding()
      .onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown && state.phase == CourtroomPhase.PLAYING) {
          val submit: (ObjectionRuling) -> Unit = { ruling ->
            val next = engine.submitRuling(state, ruling)
            state = next
            if (next.lastVerdict?.isSustained == true) {
              soundEffects.playSustainedChime()
            } else if (next.lastVerdict != null) {
              soundEffects.playOverruledBuzz()
            }
          }
          when (event.key) {
            Key.One -> { submit(ObjectionRuling.ADMIT); true }
            Key.Two -> { submit(ObjectionRuling.HEARSAY); true }
            Key.Three -> { submit(ObjectionRuling.LEADING); true }
            Key.Four -> { submit(ObjectionRuling.STATUTORY_BAR); true }
            Key.Spacebar, Key.Enter -> {
              if (state.lastVerdict != null) {
                state = engine.advanceAfterVerdict(state)
                true
              } else false
            }
            Key.P, Key.Escape -> {
              state = engine.togglePause(state)
              true
            }
            else -> false
          }
        } else false
      }
      .testTag("courtroom_arcade_game")
  ) {
    val isCompact = maxWidth < 600.dp

    when (state.phase) {
      CourtroomPhase.TITLE -> {
        CourtroomTitleOverlay(
          selectedDifficulty = state.difficulty,
          highScore = state.highScore,
          soundMuted = state.soundMuted,
          onSelectDifficulty = { diff -> state = state.copy(difficulty = diff) },
          onToggleMute = { state = engine.toggleMute(state) },
          onStart = {
            rewardsClaimedForRun = false
            soundEffects.playGavelStrike()
            state = engine.startNewGame(
              difficulty = state.difficulty,
              highScore = state.highScore,
              soundMuted = state.soundMuted
            )
          },
          onExit = onExitGame
        )
      }

      CourtroomPhase.PLAYING, CourtroomPhase.PAUSED -> {
        CourtroomPlayingStage(
          state = state,
          isCompact = isCompact,
          onTogglePause = { state = engine.togglePause(state) },
          onToggleMute = { state = engine.toggleMute(state) },
          onHint = { state = engine.revealNextHint(state) },
          onChooseRuling = { ruling ->
            val next = engine.submitRuling(state, ruling)
            state = next
            if (next.lastVerdict?.isSustained == true) {
              soundEffects.playSustainedChime()
            } else if (next.lastVerdict != null) {
              soundEffects.playOverruledBuzz()
            }
          },
          onContinueNextRound = { state = engine.advanceAfterVerdict(state) }
        )

        if (state.phase == CourtroomPhase.PAUSED) {
          CourtroomPauseModal(
            score = state.score,
            roundNumber = state.currentRoundIndex + 1,
            totalRounds = state.deck.size,
            onResume = { state = engine.togglePause(state) },
            onRestart = {
              rewardsClaimedForRun = false
              state = engine.startNewGame(
                difficulty = state.difficulty,
                highScore = state.highScore,
                soundMuted = state.soundMuted
              )
            },
            onQuitToTitle = {
              state = engine.createInitialState(
                difficulty = state.difficulty,
                highScore = state.highScore,
                soundMuted = state.soundMuted
              )
            }
          )
        }
      }

      CourtroomPhase.VICTORY, CourtroomPhase.MISTRIAL -> {
        CourtroomEndModal(
          state = state,
          onPlayAgain = {
            rewardsClaimedForRun = false
            soundEffects.playGavelStrike()
            state = engine.startNewGame(
              difficulty = state.difficulty,
              highScore = state.highScore,
              soundMuted = state.soundMuted
            )
          },
          onExitToArena = onExitGame
        )
      }
    }
  }
}

@Composable
private fun CourtroomTitleOverlay(
  selectedDifficulty: CourtroomDifficulty,
  highScore: Int,
  soundMuted: Boolean,
  onSelectDifficulty: (CourtroomDifficulty) -> Unit,
  onToggleMute: () -> Unit,
  onStart: () -> Unit,
  onExit: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onExit,
        modifier = Modifier
          .size(48.dp)
          .accessibleFocusRing(shape = CircleShape)
          .testTag("courtroom_exit_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(R.string.courtroom_back_arena_cd),
          tint = WarmIvory
        )
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.streakChipBg,
        border = BorderStroke(1.dp, colors.streakChipBorder)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = colors.streakChipFg,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.courtroom_best_score_chip, highScore),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.streakChipFg
          )
        }
      }

      IconButton(
        onClick = onToggleMute,
        modifier = Modifier
          .size(48.dp)
          .accessibleFocusRing(shape = CircleShape)
          .testTag("courtroom_mute_button")
      ) {
        Icon(
          imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
          contentDescription = stringResource(
            if (soundMuted) R.string.courtroom_unmute_cd else R.string.courtroom_mute_cd
          ),
          tint = WarmIvory
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Card(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = NavySurfaceDark),
      border = MsAttorneyTheme.cardBorder(color = NavyBorderSubtleDark)
    ) {
      Column {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_courtroom_arcade),
            contentDescription = stringResource(R.string.courtroom_illustration_cd),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
          )
          // Deep Navy gradient overlay over baked raster artwork for brand cohesion & contrast
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    colors.heroScrimTop,
                    colors.heroScrimMid,
                    NavySurfaceDark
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
              shape = RoundedCornerShape(10.dp),
              color = NavySurfaceRaised,
              border = BorderStroke(1.dp, NavyBorderSubtleDark)
            ) {
              Text(
                text = stringResource(R.string.courtroom_bench_trial_badge),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WarmIvory,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.courtroom_header_title),
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = WarmIvory
            )
          }
        }

        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = stringResource(R.string.courtroom_lobby_desc),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = WarmIvoryMuted
          )

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = stringResource(R.string.courtroom_select_difficulty_caps),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = InfoAccentDark
          )

          Spacer(modifier = Modifier.height(8.dp))

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CourtroomDifficulty.entries.forEach { diff ->
              val isSelected = diff == selectedDifficulty
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
                  .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) InfoAccentDark else NavyBorderSubtleDark,
                    shape = RoundedCornerShape(14.dp)
                  )
                  .clickable { onSelectDifficulty(diff) }
                  .testTag("courtroom_diff_${diff.name}"),
                color = if (isSelected) NavySurfaceRaised else DarkBgTop
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                      text = diff.localizedLabel(context),
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = WarmIvory
                    )
                    Text(
                      text = stringResource(
                        R.string.courtroom_diff_spec,
                        diff.totalRounds,
                        diff.roundDurationSeconds.toInt(),
                        diff.startingPatience
                      ),
                      fontSize = 11.sp,
                      color = WarmIvoryMuted
                    )
                  }
                  Text(
                    text = stringResource(R.string.quiz_xp_value, diff.basePoints),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldOnDark
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = onStart,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
              .testTag("courtroom_start_button"),
            shape = RoundedCornerShape(14.dp),
            colors = MsAttorneyTheme.primaryButtonColors()
          ) {
            Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.courtroom_take_bench_play),
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CourtroomPlayingStage(
  state: CourtroomGameState,
  isCompact: Boolean,
  onTogglePause: () -> Unit,
  onToggleMute: () -> Unit,
  onHint: () -> Unit,
  onChooseRuling: (ObjectionRuling) -> Unit,
  onContinueNextRound: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val scenario = state.currentScenario ?: return
  val animatedProgress by animateFloatAsState(
    targetValue = state.timeProgress,
    label = "gavel_progress"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Minimal HUD Header
    Row(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onTogglePause,
        modifier = Modifier
          .size(48.dp)
          .accessibleFocusRing(shape = CircleShape)
          .testTag("courtroom_pause_button")
      ) {
        Icon(
          Icons.Default.Pause,
          contentDescription = stringResource(R.string.courtroom_pause_trial_cd),
          tint = WarmIvory
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Score & Multiplier Non-Interactive Status Chip
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = NavySurfaceDark,
          border = BorderStroke(1.dp, colors.streakChipBorder)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.quiz_xp_value, state.score),
              fontSize = 13.sp,
              fontWeight = FontWeight.ExtraBold,
              color = GoldOnDark
            )
            if (state.multiplier > 1) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavySurfaceRaised,
                border = BorderStroke(1.dp, GoldOnDark)
              ) {
                Text(
                  text = stringResource(R.string.courtroom_combo_x, state.multiplier),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Black,
                  color = GoldOnDark,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
              }
            }
          }
        }

        // Judicial Patience Gavels
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = NavySurfaceDark,
          border = BorderStroke(1.dp, NavyBorderSubtleDark)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            repeat(state.difficulty.startingPatience) { idx ->
              val active = idx < state.patienceRemaining
              Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = stringResource(
                  if (active) R.string.courtroom_patience_intact_cd else R.string.courtroom_patience_lost_cd
                ),
                tint = if (active) InfoAccentDark else WarmIvoryMuted.copy(alpha = 0.25f),
                modifier = Modifier.size(14.dp)
              )
            }
          }
        }
      }

      IconButton(
        onClick = onToggleMute,
        modifier = Modifier
          .size(48.dp)
          .accessibleFocusRing(shape = CircleShape)
      ) {
        Icon(
          imageVector = if (state.soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
          contentDescription = stringResource(R.string.courtroom_toggle_sfx_cd),
          tint = WarmIvory
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Animated Canvas Gavel Timer Gauge + Round Counter
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = stringResource(
            R.string.courtroom_docket_streak,
            state.currentRoundIndex + 1,
            state.deck.size,
            state.streak
          ),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = WarmIvoryMuted
        )
        Text(
          text = stringResource(
            R.string.courtroom_seconds_left,
            ceil(state.timeRemainingSec.toDouble()).toInt().coerceAtLeast(0)
          ),
          fontSize = 12.sp,
          fontWeight = FontWeight.ExtraBold,
          color = if (animatedProgress < 0.3f) WarmIvory else InfoAccentDark
        )
      }
      Spacer(modifier = Modifier.height(6.dp))

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(14.dp)
      ) {
        drawRoundRect(
          color = WarmIvory.copy(alpha = 0.16f),
          cornerRadius = CornerRadius(14f, 14f),
          size = Size(size.width, size.height)
        )
        val barColor = when {
          animatedProgress > 0.5f -> InfoAccentDark
          animatedProgress > 0.25f -> WarmIvoryMuted
          else -> WarmIvory
        }
        drawRoundRect(
          color = barColor,
          cornerRadius = CornerRadius(14f, 14f),
          size = Size(size.width * animatedProgress, size.height)
        )
        // Courtroom tick marks at 25%, 50%, 75%
        listOf(0.25f, 0.5f, 0.75f).forEach { mark ->
          val x = size.width * mark
          drawLine(
            color = DeepNavy.copy(alpha = 0.4f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 2f
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Main Testimony & Ruling Playfield
    Column(
      modifier = Modifier
        .weight(1f)
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurfaceDark),
        border = MsAttorneyTheme.cardBorder(color = NavyBorderSubtleDark)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = NavySurfaceRaised,
              border = BorderStroke(1.dp, NavyBorderSubtleDark),
              modifier = Modifier.weight(1f, fill = false)
            ) {
              Text(
                text = scenario.docketContext,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }

            if (state.lastVerdict == null) {
              Spacer(modifier = Modifier.width(8.dp))
              OutlinedButton(
                onClick = onHint,
                enabled = state.hintTierUnlocked < 2,
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                  .testTag("courtroom_hint_button"),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = WarmIvory,
                  disabledContentColor = colors.disabledContent
                ),
                border = BorderStroke(1.dp, if (state.hintTierUnlocked < 2) InfoAccentDark else NavyBorderSubtleDark)
              ) {
                Icon(
                  imageVector = Icons.Default.Lightbulb,
                  contentDescription = null,
                  tint = if (state.hintTierUnlocked < 2) InfoAccentDark else colors.disabledContent,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = when (state.hintTierUnlocked) {
                    0 -> stringResource(R.string.courtroom_hint_1)
                    1 -> stringResource(R.string.courtroom_hint_2)
                    else -> stringResource(R.string.courtroom_max_hints)
                  },
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          if (currentLanguage == AppLanguage.HINDI) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = colors.infoContainer,
              border = MsAttorneyTheme.cardBorder(),
              modifier = Modifier.testTag("hindi_english_only_chip")
            ) {
              Text(
                text = stringResource(R.string.brief_english_only_notice),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onInfoContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = scenario.witnessOrCounsel,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InfoAccentDark
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = scenario.statement,
            fontSize = if (isCompact) 16.sp else 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = WarmIvory
          )

          AnimatedVisibility(visible = state.hintTierUnlocked >= 1) {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
              shape = RoundedCornerShape(12.dp),
              color = NavySurfaceRaised,
              border = BorderStroke(1.dp, NavyBorderSubtleDark)
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = stringResource(R.string.courtroom_tier1_cue, scenario.clueTier1),
                  fontSize = 12.sp,
                  color = WarmIvory,
                  fontWeight = FontWeight.Medium
                )
                if (state.hintTierUnlocked >= 2) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = stringResource(R.string.courtroom_tier2_clue, scenario.clueTier2),
                    fontSize = 12.sp,
                    color = InfoAccentDark,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        }
      }

      // Ruling Feedback Card OR Objection Action Grid
      val verdict = state.lastVerdict
      if (verdict != null) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("courtroom_verdict_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (verdict.isSustained) colors.successContainer else colors.errorContainer
          ),
          border = BorderStroke(
            1.5.dp,
            if (verdict.isSustained) colors.success else colors.error
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (verdict.isSustained) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = stringResource(
                  if (verdict.isSustained) R.string.courtroom_verdict_sustained_badge
                  else R.string.courtroom_verdict_overruled_badge
                ),
                tint = if (verdict.isSustained) colors.onSuccessContainer else colors.onErrorContainer,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = verdict.localizedHeadline(context),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (verdict.isSustained) colors.onSuccessContainer else colors.onErrorContainer
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = verdict.localizedExplanation(context),
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = onContinueNextRound,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
                .testTag("courtroom_next_round_button"),
              shape = RoundedCornerShape(12.dp),
              colors = MsAttorneyTheme.primaryButtonColors()
            ) {
              Text(
                text = stringResource(
                  if (state.currentRoundIndex + 1 >= state.deck.size) R.string.courtroom_deliver_final
                  else R.string.courtroom_next_docket
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      } else {
        Text(
          text = stringResource(R.string.courtroom_your_ruling),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = WarmIvoryMuted
        )
        val choices = listOf(
          ObjectionRuling.ADMIT,
          ObjectionRuling.HEARSAY,
          ObjectionRuling.LEADING,
          ObjectionRuling.STATUTORY_BAR
        )
        choices.chunked(2).forEach { rowChoices ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            rowChoices.forEach { ruling ->
              Button(
                onClick = { onChooseRuling(ruling) },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 58.dp)
                  .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
                  .testTag("courtroom_choice_${ruling.name}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = NavySurfaceRaised,
                  contentColor = WarmIvory
                ),
                border = BorderStroke(1.dp, NavyBorderSubtleDark)
              ) {
                Text(
                  text = ruling.localizedActionLabel(context),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                  lineHeight = 15.sp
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
private fun CourtroomPauseModal(
  score: Int,
  roundNumber: Int,
  totalRounds: Int,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onQuitToTitle: () -> Unit
) {
  val colors = MsAttorneyTheme.colors

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.modalScrim),
    contentAlignment = Alignment.Center
  ) {
    Card(
      modifier = Modifier
        .padding(24.dp)
        .widthIn(max = 420.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
      border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Balance,
          contentDescription = null,
          tint = colors.infoAccent,
          modifier = Modifier.size(36.dp)
        )
        Text(
          text = stringResource(R.string.courtroom_in_recess),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary
        )
        Text(
          text = stringResource(R.string.courtroom_recess_stats, roundNumber, totalRounds, score),
          fontSize = 13.sp,
          color = colors.textSecondary
        )
        Button(
          onClick = onResume,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("courtroom_resume_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.courtroom_resume_hearing), fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp)),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.courtroom_restart_trial), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
          onClick = onQuitToTitle,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp)),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Text(stringResource(R.string.courtroom_back_bench_setup), fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun CourtroomEndModal(
  state: CourtroomGameState,
  onPlayAgain: () -> Unit,
  onExitToArena: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val isVictory = state.phase == CourtroomPhase.VICTORY
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Card(
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .testTag("courtroom_end_modal"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = NavySurfaceDark),
      border = MsAttorneyTheme.cardBorder(color = NavyBorderSubtleDark)
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(NavySurfaceRaised)
            .border(1.dp, NavyBorderSubtleDark, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isVictory) Icons.Default.EmojiEvents else Icons.Default.Gavel,
            contentDescription = null,
            tint = InfoAccentDark,
            modifier = Modifier.size(34.dp)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(
            if (isVictory) R.string.courtroom_bench_commendation else R.string.courtroom_mistrial_declared
          ),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = WarmIvory
        )
        Text(
          text = stringResource(
            if (isVictory) R.string.courtroom_commendation_sub else R.string.courtroom_mistrial_sub,
            state.roundsCleared
          ),
          fontSize = 13.sp,
          color = WarmIvoryMuted,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = NavySurfaceRaised,
          border = BorderStroke(1.dp, NavyBorderSubtleDark)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            StatBlock(stringResource(R.string.courtroom_score_label), "${state.score}")
            StatBlock(stringResource(R.string.courtroom_best_streak_label), "${state.maxStreak}x")
            StatBlock(stringResource(R.string.courtroom_accuracy_label), "${state.accuracyPercent}%")
          }
        }

        val showGemsReward = com.example.FeatureFlags.enableGemShop || com.example.FeatureFlags.enableGemLedger
        if (state.xpEarned > 0 || (showGemsReward && state.gemsEarned > 0)) {
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NavySurfaceRaised,
            border = BorderStroke(1.dp, NavyBorderSubtleDark)
          ) {
            Text(
              text = if (showGemsReward) {
                stringResource(R.string.courtroom_rewards_synced_gems, state.xpEarned, state.gemsEarned)
              } else {
                stringResource(R.string.courtroom_rewards_synced_xp, state.xpEarned)
              },
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = GoldOnDark,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
          onClick = onPlayAgain,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("courtroom_play_again_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.courtroom_play_another_docket), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = onExitToArena,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("courtroom_return_arena_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Text(stringResource(R.string.courtroom_return_arena), fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun StatBlock(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      fontSize = 18.sp,
      fontWeight = FontWeight.ExtraBold,
      color = WarmIvory
    )
    Text(
      text = label,
      fontSize = 11.sp,
      color = WarmIvoryMuted
    )
  }
}
