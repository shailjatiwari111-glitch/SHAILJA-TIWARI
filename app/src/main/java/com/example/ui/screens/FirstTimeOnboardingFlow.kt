package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.CredentialManagerHelper
import com.example.auth.GoogleSignInResult
import com.example.auth.OnboardingFocus
import com.example.auth.OnboardingPreferences
import com.example.auth.OnboardingRole
import com.example.auth.SampleDrillAnswer
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.LegalQuestion
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import kotlinx.coroutines.launch

enum class OnboardingStep {
  WELCOME,
  ROLE_AND_FOCUS,
  SAMPLE_DRILL,
  SAVE_PROGRESS
}

@Composable
fun FirstTimeOnboardingFlow(
  initialRole: OnboardingRole? = null,
  initialFocus: OnboardingFocus? = null,
  onEnterGuestMode: () -> Unit,
  onAlreadyHaveAccount: () -> Unit,
  onOpenPrivacyTerms: () -> Unit = {}
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val scope = rememberCoroutineScope()

  var currentStep by rememberSaveable { mutableStateOf(OnboardingStep.WELCOME) }
  var selectedRole by rememberSaveable { mutableStateOf(initialRole) }
  var selectedFocus by rememberSaveable { mutableStateOf(initialFocus) }

  // Sample drill local state
  val drillQuestions = remember(selectedFocus) {
    OnboardingPreferences.buildSampleDrillQuestions(
      allQuestions = LegalDataSeed.questions,
      focus = selectedFocus,
      count = 3
    )
  }
  var questionIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedOptionIndex by rememberSaveable { mutableIntStateOf(-1) }
  var isSubmitted by rememberSaveable { mutableStateOf(false) }
  var isCurrentCorrect by rememberSaveable { mutableStateOf(false) }
  var showHint by rememberSaveable { mutableStateOf(false) }
  var drillAnswerXp by rememberSaveable { mutableIntStateOf(0) }
  var correctCount by rememberSaveable { mutableIntStateOf(0) }
  var didCompleteSampleDrill by rememberSaveable { mutableStateOf(false) }
  var stepBeforeSaveProgress by rememberSaveable { mutableStateOf(OnboardingStep.SAMPLE_DRILL) }
  val recordedAnswers = remember { mutableStateListOf<SampleDrillAnswer>() }

  var isSigningInWithGoogle by remember { mutableStateOf(false) }
  var isEnteringGuestMode by remember { mutableStateOf(false) }
  var authErrorMessage by remember { mutableStateOf<String?>(null) }

  BackHandler(enabled = currentStep != OnboardingStep.WELCOME && !isSigningInWithGoogle) {
    when (currentStep) {
      OnboardingStep.ROLE_AND_FOCUS -> currentStep = OnboardingStep.WELCOME
      OnboardingStep.SAMPLE_DRILL -> currentStep = OnboardingStep.ROLE_AND_FOCUS
      OnboardingStep.SAVE_PROGRESS -> currentStep = stepBeforeSaveProgress
      OnboardingStep.WELCOME -> Unit
    }
  }

  Scaffold(containerColor = colors.background) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .appScreenBackground()
        .padding(innerPadding),
      contentAlignment = Alignment.Center
    ) {
      AnimatedContent(
        targetState = currentStep,
        label = "onboarding_step_transition"
      ) { step ->
        when (step) {
          OnboardingStep.WELCOME -> {
            WelcomeStepScreen(
              onStartClick = {
                currentStep = OnboardingStep.ROLE_AND_FOCUS
              },
              onSkipToAppClick = {
                didCompleteSampleDrill = false
                stepBeforeSaveProgress = OnboardingStep.WELCOME
                authErrorMessage = null
                currentStep = OnboardingStep.SAVE_PROGRESS
              },
              onAlreadyHaveAccountClick = onAlreadyHaveAccount
            )
          }

          OnboardingStep.ROLE_AND_FOCUS -> {
            RoleAndFocusStepScreen(
              selectedRole = selectedRole,
              selectedFocus = selectedFocus,
              onSelectRole = { selectedRole = it },
              onSelectFocus = { selectedFocus = it },
              onBack = { currentStep = OnboardingStep.WELCOME },
              onStartSampleDrill = {
                val role = selectedRole ?: return@RoleAndFocusStepScreen
                val focus = selectedFocus ?: return@RoleAndFocusStepScreen
                OnboardingPreferences.saveRoleAndFocus(context, role, focus)
                OnboardingPreferences.markSampleDrillNotPersisted(context)
                questionIndex = 0
                selectedOptionIndex = -1
                isSubmitted = false
                isCurrentCorrect = false
                showHint = false
                drillAnswerXp = 0
                correctCount = 0
                didCompleteSampleDrill = false
                recordedAnswers.clear()
                currentStep = OnboardingStep.SAMPLE_DRILL
              },
              onSkipSampleDrill = {
                OnboardingPreferences.saveOptionalRoleAndFocus(context, selectedRole, selectedFocus)
                didCompleteSampleDrill = false
                stepBeforeSaveProgress = OnboardingStep.ROLE_AND_FOCUS
                authErrorMessage = null
                currentStep = OnboardingStep.SAVE_PROGRESS
              }
            )
          }

          OnboardingStep.SAMPLE_DRILL -> {
            val activeQuestion = drillQuestions.getOrNull(questionIndex)
            if (activeQuestion == null) {
              stepBeforeSaveProgress = OnboardingStep.SAMPLE_DRILL
              currentStep = OnboardingStep.SAVE_PROGRESS
            } else {
              SampleDrillStepScreen(
                focus = selectedFocus ?: OnboardingFocus.CONTRACTS,
                question = activeQuestion,
                questionIndex = questionIndex,
                totalQuestions = drillQuestions.size,
                selectedOptionIndex = selectedOptionIndex,
                isSubmitted = isSubmitted,
                isCorrect = isCurrentCorrect,
                showHint = showHint,
                earnedXp = drillAnswerXp,
                onBack = { currentStep = OnboardingStep.ROLE_AND_FOCUS },
                onSkipDrill = {
                  didCompleteSampleDrill = false
                  stepBeforeSaveProgress = OnboardingStep.SAMPLE_DRILL
                  if (recordedAnswers.isNotEmpty()) {
                    val snapshot = recordedAnswers.toList()
                    scope.launch {
                      OnboardingPreferences.persistSampleDrillProgressLocally(
                        context = context,
                        role = selectedRole,
                        focus = selectedFocus,
                        answers = snapshot,
                        completionBonusXp = 0
                      )
                    }
                  }
                  authErrorMessage = null
                  currentStep = OnboardingStep.SAVE_PROGRESS
                },
                onSelectOption = { idx ->
                  if (!isSubmitted) selectedOptionIndex = idx
                },
                onToggleHint = { showHint = !showHint },
                onSubmitAnswer = {
                  if (!isSubmitted && selectedOptionIndex != -1) {
                    val correct = selectedOptionIndex == activeQuestion.correctAnswerIndex
                    isCurrentCorrect = correct
                    isSubmitted = true
                    if (correct) {
                      drillAnswerXp += 10
                      correctCount += 1
                    }
                    recordedAnswers.add(
                      SampleDrillAnswer(
                        question = activeQuestion,
                        selectedOptionIndex = selectedOptionIndex
                      )
                    )
                  }
                },
                onNextQuestion = {
                  if (questionIndex + 1 < drillQuestions.size) {
                    questionIndex += 1
                    selectedOptionIndex = -1
                    isSubmitted = false
                    isCurrentCorrect = false
                    showHint = false
                  } else {
                    didCompleteSampleDrill = true
                    stepBeforeSaveProgress = OnboardingStep.SAMPLE_DRILL
                    OnboardingPreferences.markSampleDrillCompleted(context)
                    val snapshot = recordedAnswers.toList()
                    scope.launch {
                      OnboardingPreferences.persistSampleDrillProgressLocally(
                        context = context,
                        role = selectedRole,
                        focus = selectedFocus,
                        answers = snapshot,
                        completionBonusXp = 20
                      )
                    }
                    authErrorMessage = null
                    currentStep = OnboardingStep.SAVE_PROGRESS
                  }
                }
              )
            }
          }

          OnboardingStep.SAVE_PROGRESS -> {
            val completionBonus = if (didCompleteSampleDrill) 20 else 0
            val totalEarnedXp = drillAnswerXp + completionBonus
            SaveProgressStepScreen(
              role = selectedRole,
              focus = selectedFocus,
              earnedXp = totalEarnedXp,
              correctCount = correctCount,
              answeredCount = recordedAnswers.size,
              totalQuestions = drillQuestions.size.coerceAtLeast(1),
              didCompleteSampleDrill = didCompleteSampleDrill,
              isSigningIn = isSigningInWithGoogle,
              isContinuingAsGuest = isEnteringGuestMode,
              errorMessage = authErrorMessage,
              onContinueWithGoogle = {
                if (!isSigningInWithGoogle && !isEnteringGuestMode) {
                  authErrorMessage = null
                  isSigningInWithGoogle = true
                  val snapshot = recordedAnswers.toList()
                  scope.launch {
                    try {
                      OnboardingPreferences.persistSampleDrillProgressLocally(
                        context = context,
                        role = selectedRole,
                        focus = selectedFocus,
                        answers = snapshot,
                        completionBonusXp = completionBonus
                      )
                      when (val result = CredentialManagerHelper.signInWithGoogle(context)) {
                        is GoogleSignInResult.Success -> {
                          OnboardingPreferences.completeOnboardingForSignedInUser(context)
                        }
                        is GoogleSignInResult.Cancelled -> {
                          authErrorMessage = AppStrings.get(context, R.string.onboarding_google_cancelled)
                        }
                        is GoogleSignInResult.NoCredential -> {
                          authErrorMessage = result.message
                        }
                        is GoogleSignInResult.Error -> {
                          authErrorMessage = result.message
                        }
                      }
                    } finally {
                      isSigningInWithGoogle = false
                    }
                  }
                }
              },
              onMaybeLater = {
                if (!isSigningInWithGoogle && !isEnteringGuestMode) {
                  isEnteringGuestMode = true
                  val snapshot = recordedAnswers.toList()
                  scope.launch {
                    try {
                      OnboardingPreferences.persistSampleDrillProgressLocally(
                        context = context,
                        role = selectedRole,
                        focus = selectedFocus,
                        answers = snapshot,
                        completionBonusXp = completionBonus
                      )
                      OnboardingPreferences.enterGuestMode(context)
                      onEnterGuestMode()
                    } finally {
                      isEnteringGuestMode = false
                    }
                  }
                }
              },
              onOpenPrivacyTerms = onOpenPrivacyTerms
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WelcomeStepScreen(
  onStartClick: () -> Unit,
  onSkipToAppClick: () -> Unit,
  onAlreadyHaveAccountClick: () -> Unit
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle)
      ) {
        Row(
          modifier = Modifier.padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val englishSelected = currentLanguage == AppLanguage.ENGLISH
          val hindiSelected = currentLanguage == AppLanguage.HINDI
          val englishCd = stringResource(R.string.top_bar_switch_to_english)
          val hindiCd = stringResource(R.string.top_bar_switch_to_hindi)

          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(50))
              .accessibleFocusRing(RoundedCornerShape(50))
              .clickable { LanguagePreferences.setLanguage(context, AppLanguage.ENGLISH) }
              .semantics { contentDescription = englishCd }
              .testTag("welcome_lang_english"),
            shape = RoundedCornerShape(50),
            color = if (englishSelected) colors.primary else colors.surface
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
              Text(
                text = stringResource(R.string.onboarding_lang_english),
                fontSize = 12.sp,
                fontWeight = if (englishSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (englishSelected) colors.onPrimary else colors.textPrimary
              )
            }
          }

          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(50))
              .accessibleFocusRing(RoundedCornerShape(50))
              .clickable { LanguagePreferences.setLanguage(context, AppLanguage.HINDI) }
              .semantics { contentDescription = hindiCd }
              .testTag("welcome_lang_hindi"),
            shape = RoundedCornerShape(50),
            color = if (hindiSelected) colors.primary else colors.surface
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
              Text(
                text = stringResource(R.string.onboarding_lang_hindi),
                fontSize = 12.sp,
                fontWeight = if (hindiSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (hindiSelected) colors.onPrimary else colors.textPrimary
              )
            }
          }
        }
      }

      IconButton(
        onClick = { ThemePreferences.toggleDayNight(context, colors.isDark) },
        modifier = Modifier
          .size(48.dp)
          .accessibleFocusRing(CircleShape)
          .testTag("quick_theme_toggle_button")
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.borderSubtle, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (colors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = if (colors.isDark) {
              stringResource(R.string.top_bar_switch_to_light)
            } else {
              stringResource(R.string.top_bar_switch_to_dark)
            },
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 12.dp)
        .verticalScroll(rememberScrollState())
        .testTag("onboarding_welcome_screen"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Column(
        modifier = Modifier.widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = colors.heroCardSurface,
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.size(100.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Balance,
              contentDescription = stringResource(R.string.onboarding_scales_cd),
              tint = WarmIvory,
              modifier = Modifier.size(52.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
          shape = RoundedCornerShape(50),
          color = colors.infoContainer,
          border = MsAttorneyTheme.cardBorder()
        ) {
          Text(
            text = stringResource(R.string.onboarding_step_1_badge),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onInfoContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = stringResource(R.string.onboarding_welcome_headline),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary,
          textAlign = TextAlign.Center,
          lineHeight = 34.sp,
          modifier = Modifier.testTag("onboarding_welcome_headline")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.onboarding_welcome_sub),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary,
          textAlign = TextAlign.Center,
          lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            WelcomeHighlightRow(
              icon = Icons.Filled.Gavel,
              text = stringResource(R.string.onboarding_highlight_drill)
            )
            WelcomeHighlightRow(
              icon = Icons.Filled.MenuBook,
              text = stringResource(R.string.onboarding_highlight_rationale)
            )
          }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
          onClick = onStartClick,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .accessibleFocusRing(RoundedCornerShape(16.dp))
            .testTag("onboarding_start_button"),
          shape = RoundedCornerShape(16.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.onboarding_start),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = onSkipToAppClick,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(14.dp))
            .testTag("onboarding_welcome_skip_button"),
          shape = RoundedCornerShape(14.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Text(
            text = stringResource(R.string.onboarding_skip_for_now),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
          onClick = onAlreadyHaveAccountClick,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("onboarding_already_have_account_button")
        ) {
          Text(
            text = stringResource(R.string.onboarding_already_account),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
          )
        }
      }
    }
  }
}

@Composable
private fun WelcomeHighlightRow(
  icon: ImageVector,
  text: String
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = WarmIvory,
      modifier = Modifier.size(20.dp)
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = WarmIvory,
      lineHeight = 18.sp
    )
  }
}

@Composable
private fun RoleAndFocusStepScreen(
  selectedRole: OnboardingRole?,
  selectedFocus: OnboardingFocus?,
  onSelectRole: (OnboardingRole) -> Unit,
  onSelectFocus: (OnboardingFocus) -> Unit,
  onBack: () -> Unit,
  onStartSampleDrill: () -> Unit,
  onSkipSampleDrill: () -> Unit
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val canProceed = selectedRole != null && selectedFocus != null

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp, vertical = 12.dp)
      .verticalScroll(rememberScrollState())
      .testTag("onboarding_role_focus_screen"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(modifier = Modifier.widthIn(max = 560.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .size(48.dp)
            .accessibleFocusRing(CircleShape)
            .testTag("onboarding_step2_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.common_back),
            tint = colors.textPrimary
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text(
            text = stringResource(R.string.onboarding_step_2_badge),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.infoAccent
          )
          Text(
            text = stringResource(R.string.onboarding_step_2_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.onboarding_choose_role),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      Spacer(modifier = Modifier.height(8.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OnboardingRole.entries.forEach { role ->
          val icon = when (role) {
            OnboardingRole.LAW_STUDENT -> Icons.Filled.School
            OnboardingRole.JUNIOR_ADVOCATE -> Icons.Filled.Work
            OnboardingRole.OTHER -> Icons.Filled.Person
          }
          val tag = when (role) {
            OnboardingRole.LAW_STUDENT -> "onboarding_role_law_student"
            OnboardingRole.JUNIOR_ADVOCATE -> "onboarding_role_junior_advocate"
            OnboardingRole.OTHER -> "onboarding_role_other"
          }
          OnboardingChoiceCard(
            title = role.localizedLabel(context),
            subtitle = role.localizedSubtitle(context),
            icon = icon,
            isSelected = selectedRole == role,
            testTag = tag,
            onClick = { onSelectRole(role) }
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = stringResource(R.string.onboarding_choose_focus),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      Spacer(modifier = Modifier.height(8.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OnboardingFocus.entries.forEach { focus ->
          val icon = when (focus) {
            OnboardingFocus.CONTRACTS -> Icons.Filled.Description
            OnboardingFocus.LITIGATION -> Icons.Filled.Balance
            OnboardingFocus.CRIMINAL -> Icons.Filled.Gavel
          }
          val tag = when (focus) {
            OnboardingFocus.CONTRACTS -> "onboarding_focus_contracts"
            OnboardingFocus.LITIGATION -> "onboarding_focus_litigation"
            OnboardingFocus.CRIMINAL -> "onboarding_focus_criminal"
          }
          OnboardingChoiceCard(
            title = focus.localizedLabel(context),
            subtitle = focus.localizedSubtitle(context),
            icon = icon,
            isSelected = selectedFocus == focus,
            testTag = tag,
            onClick = { onSelectFocus(focus) }
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = onStartSampleDrill,
        enabled = canProceed,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 54.dp)
          .accessibleFocusRing(RoundedCornerShape(16.dp))
          .testTag("onboarding_start_drill_button"),
        shape = RoundedCornerShape(16.dp),
        colors = MsAttorneyTheme.primaryButtonColors()
      ) {
        Text(
          text = if (canProceed) {
            stringResource(R.string.onboarding_play_sample_drill)
          } else {
            stringResource(R.string.onboarding_select_role_focus_prompt)
          },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = onSkipSampleDrill,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .accessibleFocusRing(RoundedCornerShape(14.dp))
          .testTag("onboarding_skip_drill_button"),
        shape = RoundedCornerShape(14.dp),
        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
        border = MsAttorneyTheme.secondaryOutlinedBorder()
      ) {
        Text(
          text = stringResource(R.string.onboarding_skip_sample_drill),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun OnboardingChoiceCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  isSelected: Boolean,
  testTag: String,
  onClick: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val selectedBadgeBg = if (colors.isDark) colors.infoAccent else DeepNavy
  val selectedBadgeFg = if (colors.isDark) DeepNavy else WarmIvory

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(14.dp))
      .accessibleFocusRing(RoundedCornerShape(14.dp))
      .border(
        width = if (isSelected) 2.dp else 1.dp,
        color = if (isSelected) colors.border else colors.borderSubtle,
        shape = RoundedCornerShape(14.dp)
      )
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = if (isSelected) colors.surfaceRaised else colors.surface
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(if (isSelected) selectedBadgeBg else colors.surfaceRaised),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isSelected) selectedBadgeFg else colors.infoAccent,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        Text(
          text = subtitle,
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }
      if (isSelected) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = stringResource(R.string.onboarding_selected_cd),
          tint = colors.infoAccent,
          modifier = Modifier.size(22.dp)
        )
      }
    }
  }
}

@Composable
private fun SampleDrillStepScreen(
  focus: OnboardingFocus,
  question: LegalQuestion,
  questionIndex: Int,
  totalQuestions: Int,
  selectedOptionIndex: Int,
  isSubmitted: Boolean,
  isCorrect: Boolean,
  showHint: Boolean,
  earnedXp: Int,
  onBack: () -> Unit,
  onSkipDrill: () -> Unit,
  onSelectOption: (Int) -> Unit,
  onToggleHint: () -> Unit,
  onSubmitAnswer: () -> Unit,
  onNextQuestion: () -> Unit
) {
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val colors = MsAttorneyTheme.colors
  val progress = (questionIndex + 1).toFloat() / totalQuestions.coerceAtLeast(1)
  val topicAccent = colors.topicAccent(question.category)
  val localizedQuestionText = question.localizedQuestionText(currentLanguage)
  val localizedOptions = question.localizedOptions(currentLanguage)
  val localizedHint = question.localizedHint(currentLanguage)
  val localizedExplanation = question.localizedExplanation(currentLanguage)
  val localizedSource = question.localizedLegalSource(currentLanguage)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .verticalScroll(rememberScrollState())
      .testTag("onboarding_sample_drill_screen"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(modifier = Modifier.widthIn(max = 560.dp)) {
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
            onClick = onBack,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .testTag("sample_drill_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.common_back),
              tint = colors.textPrimary
            )
          }
          Column {
            Text(
              text = stringResource(R.string.onboarding_step_3_badge),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = colors.infoAccent
            )
            Text(
              text = stringResource(R.string.onboarding_focus_suffix, focus.localizedLabel(context)),
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold,
              color = colors.textPrimary
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.heroCardSurface,
            border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.6f))
          ) {
            Text(
              text = stringResource(R.string.onboarding_xp_chip, earnedXp),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = GoldOnDark,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
          TextButton(
            onClick = onSkipDrill,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("sample_drill_skip_button")
          ) {
            Text(
              text = stringResource(R.string.common_skip),
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = stringResource(R.string.onboarding_question_counter, questionIndex + 1, totalQuestions),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textSecondary
        )
        Text(
          text = stringResource(R.string.onboarding_no_account_needed),
          fontSize = 11.sp,
          color = colors.textSecondary
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = topicAccent,
        trackColor = colors.borderSubtle
      )

      Spacer(modifier = Modifier.height(16.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = question.category.localizedTitle(context),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = topicAccent
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = localizedQuestionText,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 23.sp,
            color = colors.textPrimary
          )
          if (localizedHint.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleHint)
                .padding(4.dp),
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
                text = if (showHint) {
                  stringResource(R.string.onboarding_hide_hint)
                } else {
                  stringResource(R.string.onboarding_need_hint)
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.infoAccent
              )
            }
            if (showHint) {
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 6.dp),
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceRaised,
                border = MsAttorneyTheme.cardBorder()
              ) {
                Text(
                  text = stringResource(R.string.onboarding_hint_prefix, localizedHint),
                  fontSize = 12.sp,
                  color = colors.textPrimary,
                  modifier = Modifier.padding(10.dp)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      localizedOptions.forEachIndexed { index, optionText ->
        val isSelected = selectedOptionIndex == index
        val isCorrectOption = index == question.correctAnswerIndex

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
            .padding(vertical = 4.dp)
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .border(
              width = if (isSelected || (isSubmitted && isCorrectOption)) 2.dp else 1.dp,
              color = borderColor,
              shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = !isSubmitted) { onSelectOption(index) }
            .testTag("sample_drill_option_$index"),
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
                    isSubmitted && isCorrectOption -> colors.success
                    isSubmitted && isSelected && !isCorrectOption -> colors.error
                    isSelected -> selectedBadgeBg
                    else -> colors.surfaceRaised
                  }
                ),
              contentAlignment = Alignment.Center
            ) {
              if (isSubmitted && isCorrectOption) {
                Icon(
                  Icons.Default.Check,
                  contentDescription = stringResource(R.string.onboarding_correct_cd),
                  tint = colors.onSuccess,
                  modifier = Modifier.size(16.dp)
                )
              } else if (isSubmitted && isSelected && !isCorrectOption) {
                Icon(
                  Icons.Default.Close,
                  contentDescription = stringResource(R.string.onboarding_incorrect_cd),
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

      if (!isSubmitted) {
        Button(
          onClick = onSubmitAnswer,
          enabled = selectedOptionIndex != -1,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("sample_drill_submit_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          Text(
            text = stringResource(R.string.onboarding_submit_answer),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      AnimatedVisibility(
        visible = isSubmitted,
        enter = fadeIn() + slideInVertically()
      ) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) colors.successContainer else colors.errorContainer
          ),
          border = BorderStroke(
            width = 1.5.dp,
            color = if (isCorrect) colors.success.copy(alpha = 0.6f) else colors.error.copy(alpha = 0.6f)
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = if (isCorrect) {
                  stringResource(R.string.onboarding_correct_answer_cd)
                } else {
                  stringResource(R.string.onboarding_incorrect_answer_cd)
                },
                tint = if (isCorrect) colors.onSuccessContainer else colors.onErrorContainer,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isCorrect) {
                  stringResource(R.string.onboarding_correct_xp)
                } else {
                  stringResource(R.string.onboarding_added_to_mistakes)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = localizedExplanation,
              fontSize = 13.sp,
              lineHeight = 18.sp,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = colors.surfaceRaised,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = stringResource(R.string.onboarding_source_prefix, localizedSource),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.padding(8.dp)
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = onNextQuestion,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .testTag("sample_drill_next_button"),
              shape = RoundedCornerShape(12.dp),
              colors = if (isCorrect) MsAttorneyTheme.successButtonColors() else MsAttorneyTheme.errorButtonColors()
            ) {
              Text(
                text = if (questionIndex + 1 < totalQuestions) {
                  stringResource(R.string.common_continue)
                } else {
                  stringResource(R.string.onboarding_finish_drill)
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

      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@Composable
private fun SaveProgressStepScreen(
  role: OnboardingRole?,
  focus: OnboardingFocus?,
  earnedXp: Int,
  correctCount: Int,
  answeredCount: Int,
  totalQuestions: Int,
  didCompleteSampleDrill: Boolean,
  isSigningIn: Boolean,
  isContinuingAsGuest: Boolean,
  errorMessage: String?,
  onContinueWithGoogle: () -> Unit,
  onMaybeLater: () -> Unit,
  onOpenPrivacyTerms: () -> Unit
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 20.dp)
      .verticalScroll(rememberScrollState())
      .testTag("onboarding_save_progress_screen"),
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
            imageVector = if (didCompleteSampleDrill) Icons.Filled.EmojiEvents else Icons.Filled.Balance,
            contentDescription = if (didCompleteSampleDrill) {
              stringResource(R.string.onboarding_completed_cd)
            } else {
              stringResource(R.string.onboarding_ready_cd)
            },
            tint = WarmIvory,
            modifier = Modifier.size(44.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = stringResource(R.string.onboarding_save_progress_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        color = colors.textPrimary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = if (didCompleteSampleDrill) {
          stringResource(R.string.onboarding_save_progress_completed_sub)
        } else {
          stringResource(R.string.onboarding_save_progress_skipped_sub)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        lineHeight = 20.sp
      )

      Spacer(modifier = Modifier.height(20.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
        border = MsAttorneyTheme.cardBorder()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          if (didCompleteSampleDrill || answeredCount > 0) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceAround
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = stringResource(R.string.onboarding_earned_xp_value, earnedXp),
                  fontSize = 20.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = GoldOnDark
                )
                Text(
                  text = stringResource(R.string.onboarding_earned_in_drill),
                  fontSize = 11.sp,
                  color = WarmIvoryMuted
                )
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val denom = if (didCompleteSampleDrill) totalQuestions else answeredCount
                Text(
                  text = "$correctCount / $denom",
                  fontSize = 20.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = WarmIvory
                )
                Text(
                  text = stringResource(R.string.onboarding_accuracy),
                  fontSize = 11.sp,
                  color = WarmIvoryMuted
                )
              }
              if (didCompleteSampleDrill) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = stringResource(R.string.onboarding_one_day),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldOnDark
                  )
                  Text(
                    text = stringResource(R.string.onboarding_streak_started),
                    fontSize = 11.sp,
                    color = WarmIvoryMuted
                  )
                }
              }
            }
          } else {
            Text(
              text = stringResource(R.string.onboarding_ready_first_drill),
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = WarmIvory,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth()
            )
          }

          if (role != null || focus != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              val focusText = focus?.localizedLabel(context)?.let {
                stringResource(R.string.onboarding_focus_suffix, it)
              }
              val summary = listOfNotNull(role?.localizedLabel(context), focusText).joinToString(" • ")
              Text(
                text = summary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmIvoryMuted
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      if (!errorMessage.isNullOrBlank()) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .testTag("save_progress_error_banner"),
          shape = RoundedCornerShape(12.dp),
          color = colors.warningContainer,
          border = BorderStroke(1.dp, colors.onWarningContainer.copy(alpha = 0.3f))
        ) {
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onWarningContainer,
            modifier = Modifier.padding(12.dp)
          )
        }
      }

      Button(
        onClick = onContinueWithGoogle,
        enabled = !isSigningIn && !isContinuingAsGuest,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 54.dp)
          .accessibleFocusRing(RoundedCornerShape(16.dp))
          .testTag("save_progress_google_button"),
        shape = RoundedCornerShape(16.dp),
        colors = MsAttorneyTheme.primaryButtonColors()
      ) {
        if (isSigningIn) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = colors.onAccent,
            strokeWidth = 2.dp
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(stringResource(R.string.onboarding_connecting_google), fontWeight = FontWeight.Bold)
        } else {
          Text(
            text = stringResource(R.string.onboarding_continue_google),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = onMaybeLater,
        enabled = !isSigningIn && !isContinuingAsGuest,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .accessibleFocusRing(RoundedCornerShape(14.dp))
          .testTag("save_progress_maybe_later_button"),
        shape = RoundedCornerShape(14.dp),
        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
        border = MsAttorneyTheme.secondaryOutlinedBorder()
      ) {
        Text(
          text = stringResource(R.string.onboarding_maybe_later),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      TextButton(
        onClick = onOpenPrivacyTerms,
        modifier = Modifier.heightIn(min = 48.dp)
      ) {
        Icon(
          imageVector = Icons.Filled.Shield,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = colors.textSecondary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.onboarding_privacy_terms_short),
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }
    }
  }
}
