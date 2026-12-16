package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.data.model.LegalCategory

@Immutable
data class MsAttorneyColors(
  val isDark: Boolean,
  val background: Color,
  val backgroundGradientTop: Color,
  val backgroundGradientBottom: Color,
  val surface: Color,
  val surfaceRaised: Color,
  val heroCardSurface: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val border: Color,
  val borderSubtle: Color,
  val primary: Color,
  val onPrimary: Color,
  val accentGold: Color,
  val accentGoldHover: Color,
  val accentGoldPressed: Color,
  val onAccent: Color,
  val goldOnLight: Color,
  val goldTextOnLight: Color,
  val goldContainer: Color,
  val onGoldContainer: Color,
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val successBrightDecor: Color,
  val error: Color,
  val onError: Color,
  val errorContainer: Color,
  val onErrorContainer: Color,
  val errorBrightDecor: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val focusRing: Color,
  val disabledContainer: Color,
  val disabledContent: Color,
  val navContainer: Color,
  val onNavSelected: Color,
  val onNavUnselected: Color,
  val navIndicator: Color,
  val heroScrimTop: Color,
  val heroScrimMid: Color,
  val heroScrimBottom: Color,
  val modalScrim: Color,
  val streakChipBg: Color,
  val streakChipFg: Color,
  val streakChipBorder: Color,
  val infoContainer: Color,
  val onInfoContainer: Color,
  val infoAccent: Color,
  val silverContainer: Color,
  val onSilverContainer: Color,
  val bronzeContainer: Color,
  val onBronzeContainer: Color,
  val topicContracts: Color,
  val topicConstitution: Color,
  val topicCriminal: Color,
  val topicCivil: Color,
  val topicCyber: Color,
  val topicOther: Color,
  val chambersBannerBg: Color,
  val chambersPaperSurface: Color,
  val chambersSealBg: Color,
  val chambersSealFg: Color
) {
  fun topicAccent(category: LegalCategory): Color = when (category) {
    LegalCategory.CONTRACT_LAW -> topicContracts
    LegalCategory.CONSTITUTION -> topicConstitution
    LegalCategory.CRIMINAL_LAW -> topicCriminal
    LegalCategory.CIVIL_LAW -> topicCivil
    LegalCategory.CYBER_LAW -> topicCyber
    LegalCategory.LEGAL_RESEARCH,
    LegalCategory.LEGAL_DRAFTING,
    LegalCategory.DEVELOPMENTS,
    LegalCategory.GENERAL_KNOWLEDGE -> topicOther
  }

  /**
   * High-contrast text/icon color rendered directly on top of [topicAccent].
   */
  fun onTopicAccent(@Suppress("UNUSED_PARAMETER") category: LegalCategory): Color =
    if (isDark) DeepNavy else WarmIvory

  /**
   * Topic container background that always guarantees >= 4.5:1 contrast for [onTopicContainer].
   */
  fun topicContainer(category: LegalCategory): Color =
    if (isDark) {
      surface
    } else {
      when (category) {
        LegalCategory.CONTRACT_LAW -> TopicContractsContainerLight
        LegalCategory.CONSTITUTION -> TopicConstitutionContainerLight
        LegalCategory.CRIMINAL_LAW -> TopicCriminalContainerLight
        LegalCategory.CIVIL_LAW -> TopicCivilContainerLight
        LegalCategory.CYBER_LAW -> TopicCyberContainerLight
        LegalCategory.LEGAL_RESEARCH,
        LegalCategory.LEGAL_DRAFTING,
        LegalCategory.DEVELOPMENTS,
        LegalCategory.GENERAL_KNOWLEDGE -> TopicOtherContainerLight
      }
    }

  /**
   * Text/icon color rendered on top of [topicContainer].
   */
  fun onTopicContainer(category: LegalCategory): Color = topicAccent(category)
}

val LightMsAttorneyColors = MsAttorneyColors(
  isDark = false,
  background = WarmIvory,
  backgroundGradientTop = WarmIvory,
  backgroundGradientBottom = WarmIvory,
  surface = SoftNavyTint,
  surfaceRaised = IvoryRaised,
  heroCardSurface = NavySurfaceDark,
  textPrimary = DeepNavy,
  textSecondary = WarmCharcoal,
  border = StrongBorderLight,
  borderSubtle = SubtleBorderLight,
  primary = DeepNavy,
  onPrimary = WarmIvory,
  accentGold = AntiqueGold,
  accentGoldHover = AntiqueGoldHover,
  accentGoldPressed = AntiqueGoldPressed,
  onAccent = DeepNavy,
  goldOnLight = GoldOnLight,
  goldTextOnLight = GoldTextOnLight,
  goldContainer = GoldContainerLight,
  onGoldContainer = GoldTextOnLight,
  success = SuccessGreen,
  onSuccess = WarmIvory,
  successContainer = SuccessContainerLight,
  onSuccessContainer = SuccessTextLight,
  successBrightDecor = SuccessBrightDecor,
  error = ErrorRed,
  onError = WarmIvory,
  errorContainer = ErrorContainerLight,
  onErrorContainer = ErrorTextLight,
  errorBrightDecor = ErrorBrightDecor,
  warning = WarningAmber,
  onWarning = WarmIvory,
  warningContainer = WarningContainerLight,
  onWarningContainer = WarningTextLight,
  focusRing = DeepNavy,
  disabledContainer = DisabledBgLight,
  disabledContent = DisabledFgLight,
  navContainer = DeepNavy,
  onNavSelected = WarmIvory,
  onNavUnselected = WarmIvoryMuted,
  navIndicator = NavySurfaceRaised,
  heroScrimTop = HeroNavyScrimTop,
  heroScrimMid = HeroNavyScrimMid,
  heroScrimBottom = HeroNavyScrimBottom,
  modalScrim = ModalBackdropScrim,
  streakChipBg = NavySurfaceRaised,
  streakChipFg = GoldOnDark,
  streakChipBorder = AntiqueGold,
  infoContainer = SoftNavyTint,
  onInfoContainer = DeepNavy,
  infoAccent = SlateIndigo,
  silverContainer = SilverMedalBg,
  onSilverContainer = SilverMedalFg,
  bronzeContainer = BronzeMedalBg,
  onBronzeContainer = BronzeMedalFg,
  topicContracts = TopicContractsLight,
  topicConstitution = TopicConstitutionLight,
  topicCriminal = TopicCriminalLight,
  topicCivil = TopicCivilLight,
  topicCyber = TopicCyberLight,
  topicOther = TopicOtherLight,
  chambersBannerBg = DeepNavy,
  chambersPaperSurface = IvoryRaised,
  chambersSealBg = GoldContainerLight,
  chambersSealFg = GoldTextOnLight
)

val DarkMsAttorneyColors = MsAttorneyColors(
  isDark = true,
  background = DarkBgTop,
  backgroundGradientTop = DarkBgTop,
  backgroundGradientBottom = DarkBgBottom,
  surface = NavySurfaceDark,
  surfaceRaised = NavySurfaceRaised,
  heroCardSurface = NavySurfaceDark,
  textPrimary = WarmIvory,
  textSecondary = WarmIvoryMuted,
  border = NavyBorderStrongDark,
  borderSubtle = NavyBorderSubtleDark,
  primary = AntiqueGold,
  onPrimary = DeepNavy,
  accentGold = AntiqueGold,
  accentGoldHover = AntiqueGoldHover,
  accentGoldPressed = AntiqueGoldPressed,
  onAccent = DeepNavy,
  goldOnLight = GoldOnDark,
  goldTextOnLight = GoldOnDark,
  goldContainer = GoldContainerDark,
  onGoldContainer = GoldOnDark,
  success = SuccessGreen,
  onSuccess = WarmIvory,
  successContainer = SuccessContainerDark,
  onSuccessContainer = SuccessTextDark,
  successBrightDecor = SuccessBrightDecor,
  error = ErrorRed,
  onError = WarmIvory,
  errorContainer = ErrorContainerDark,
  onErrorContainer = ErrorTextDark,
  errorBrightDecor = ErrorBrightDecor,
  warning = WarningAmber,
  onWarning = WarmIvory,
  warningContainer = WarningContainerDark,
  onWarningContainer = WarningTextDark,
  focusRing = FocusRingDark,
  disabledContainer = DisabledBgDark,
  disabledContent = DisabledFgDark,
  navContainer = DarkBgTop,
  onNavSelected = WarmIvory,
  onNavUnselected = WarmIvoryMuted,
  navIndicator = NavySurfaceRaised,
  heroScrimTop = HeroNavyScrimTop,
  heroScrimMid = HeroNavyScrimMid,
  heroScrimBottom = HeroNavyScrimBottom,
  modalScrim = ModalBackdropScrim,
  streakChipBg = NavySurfaceRaised,
  streakChipFg = GoldOnDark,
  streakChipBorder = GoldOnDark,
  infoContainer = NavySurfaceRaised,
  onInfoContainer = WarmIvory,
  infoAccent = InfoAccentDark,
  silverContainer = NavySurfaceRaised,
  onSilverContainer = WarmIvoryMuted,
  bronzeContainer = NavySurfaceRaised,
  onBronzeContainer = WarmIvory,
  topicContracts = TopicContractsDark,
  topicConstitution = TopicConstitutionDark,
  topicCriminal = TopicCriminalDark,
  topicCivil = TopicCivilDark,
  topicCyber = TopicCyberDark,
  topicOther = TopicOtherDark,
  chambersBannerBg = DarkBgTop,
  chambersPaperSurface = NavySurfaceRaised,
  chambersSealBg = GoldContainerDark,
  chambersSealFg = GoldOnDark
)

val LocalMsAttorneyColors = staticCompositionLocalOf { LightMsAttorneyColors }

object MsAttorneyTheme {
  val colors: MsAttorneyColors
    @Composable
    @ReadOnlyComposable
    get() = LocalMsAttorneyColors.current

  val displayFontFamily: FontFamily
    @Composable
    @ReadOnlyComposable
    get() = if (LocalAppLanguage.current == AppLanguage.HINDI) {
      FontFamily.SansSerif
    } else {
      PlayfairDisplayFontFamily
    }

  @Composable
  @ReadOnlyComposable
  fun hindiAwareLetterSpacing(defaultSpacing: TextUnit): TextUnit =
    if (LocalAppLanguage.current == AppLanguage.HINDI) 0.sp else defaultSpacing

  /**
   * Standard 1dp card border using theme borderSubtle (#2B4A78 on dark, #C9D0DC on light).
   */
  @Composable
  fun cardBorder(
    color: Color = colors.borderSubtle,
    width: Dp = 1.dp
  ): BorderStroke = BorderStroke(width = width, color = color)

  /**
   * Primary CTA Button Colors:
   * Antique Gold (#B8923A) fill with Deep Navy (#0B1F3A) text (5.67:1 contrast).
   */
  @Composable
  fun primaryButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = colors.accentGold,
    contentColor = colors.onAccent,
    disabledContainerColor = colors.disabledContainer,
    disabledContentColor = colors.disabledContent
  )

  /**
   * Secondary Solid CTA Button Colors:
   * Deep Navy fill with Warm Ivory text on light, or Raised Navy (#1F4478) with Ivory text on dark.
   */
  @Composable
  fun secondaryButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = if (colors.isDark) colors.surfaceRaised else DeepNavy,
    contentColor = WarmIvory,
    disabledContainerColor = colors.disabledContainer,
    disabledContentColor = colors.disabledContent
  )

  /**
   * Secondary Outlined CTA Button Colors & Border.
   */
  @Composable
  fun secondaryOutlinedButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
    contentColor = if (colors.isDark) WarmIvory else DeepNavy,
    disabledContentColor = colors.disabledContent
  )

  @Composable
  fun secondaryOutlinedBorder(enabled: Boolean = true): BorderStroke = BorderStroke(
    width = 1.5.dp,
    color = if (!enabled) {
      colors.disabledContent.copy(alpha = 0.5f)
    } else if (colors.isDark) {
      colors.border
    } else {
      DeepNavy
    }
  )

  /**
   * Semantic Success & Error CTA Button Colors (15803D / B91C1C + WarmIvory text >= 4.65:1).
   */
  @Composable
  fun successButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = colors.success,
    contentColor = colors.onSuccess,
    disabledContainerColor = colors.disabledContainer,
    disabledContentColor = colors.disabledContent
  )

  @Composable
  fun errorButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = colors.error,
    contentColor = colors.onError,
    disabledContainerColor = colors.disabledContainer,
    disabledContentColor = colors.disabledContent
  )

  /**
   * Accessible OutlinedTextField colors with clear border & focus ring contrast.
   */
  @Composable
  fun outlinedFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colors.textPrimary,
    unfocusedTextColor = colors.textPrimary,
    disabledTextColor = colors.disabledContent,
    focusedBorderColor = colors.focusRing,
    unfocusedBorderColor = colors.border,
    disabledBorderColor = colors.disabledContent.copy(alpha = 0.5f),
    focusedLabelColor = colors.textPrimary,
    unfocusedLabelColor = colors.textSecondary,
    cursorColor = colors.focusRing,
    focusedContainerColor = colors.surfaceRaised,
    unfocusedContainerColor = colors.surfaceRaised
  )
}

/**
 * Main screen background modifier:
 * Vertical gradient from #0A1B33 (top) to #0F2A4F (bottom) in dark mode, Warm Ivory (#FAF6EC) in light mode.
 */
fun Modifier.appScreenBackground(): Modifier = composed {
  val colors = MsAttorneyTheme.colors
  if (colors.isDark) {
    background(
      Brush.verticalGradient(
        colors = listOf(colors.backgroundGradientTop, colors.backgroundGradientBottom)
      )
    )
  } else {
    background(colors.background)
  }
}

/**
 * Visible keyboard/hardware-navigation focus ring using theme focusRing token.
 */
fun Modifier.accessibleFocusRing(
  shape: Shape = RoundedCornerShape(12.dp),
  width: Dp = 2.dp
): Modifier = composed {
  var isFocused by remember { mutableStateOf(false) }
  val ringColor = MsAttorneyTheme.colors.focusRing
  this
    .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
    .then(
      if (isFocused) Modifier.border(width = width, color = ringColor, shape = shape)
      else Modifier
    )
}

@Composable
fun SystemBarAppearanceEffect(
  lightStatusBars: Boolean,
  lightNavigationBars: Boolean = false
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = lightStatusBars
      controller.isAppearanceLightNavigationBars = lightNavigationBars
    }
  }
}

private val LightColorScheme = lightColorScheme(
  primary = DeepNavy,
  onPrimary = WarmIvory,
  primaryContainer = SlateIndigo,
  onPrimaryContainer = WarmIvory,
  secondary = AntiqueGold,
  onSecondary = DeepNavy,
  secondaryContainer = GoldContainerLight,
  onSecondaryContainer = GoldTextOnLight,
  tertiary = SlateIndigo,
  onTertiary = WarmIvory,
  tertiaryContainer = SoftNavyTint,
  onTertiaryContainer = DeepNavy,
  background = WarmIvory,
  onBackground = DeepNavy,
  surface = SoftNavyTint,
  onSurface = DeepNavy,
  surfaceVariant = IvoryRaised,
  onSurfaceVariant = WarmCharcoal,
  outline = StrongBorderLight,
  outlineVariant = SubtleBorderLight,
  error = ErrorRed,
  errorContainer = ErrorContainerLight,
  onError = WarmIvory,
  onErrorContainer = ErrorTextLight
)

private val DarkColorScheme = darkColorScheme(
  primary = AntiqueGold,
  onPrimary = DeepNavy,
  primaryContainer = NavySurfaceRaised,
  onPrimaryContainer = WarmIvory,
  secondary = InfoAccentDark,
  onSecondary = DeepNavy,
  secondaryContainer = NavySurfaceRaised,
  onSecondaryContainer = WarmIvory,
  tertiary = InfoAccentDark,
  onTertiary = DeepNavy,
  tertiaryContainer = NavySurfaceRaised,
  onTertiaryContainer = WarmIvory,
  background = DarkBgTop,
  onBackground = WarmIvory,
  surface = NavySurfaceDark,
  onSurface = WarmIvory,
  surfaceVariant = NavySurfaceRaised,
  onSurfaceVariant = WarmIvoryMuted,
  outline = NavyBorderStrongDark,
  outlineVariant = NavyBorderSubtleDark,
  error = ErrorRed,
  errorContainer = ErrorContainerDark,
  onError = WarmIvory,
  onErrorContainer = ErrorTextDark
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  val msColors = if (darkTheme) DarkMsAttorneyColors else LightMsAttorneyColors
  val language = LocalAppLanguage.current
  val typography = remember(language) { typographyForLanguage(language) }

  CompositionLocalProvider(LocalMsAttorneyColors provides msColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      content = content
    )
  }
}
