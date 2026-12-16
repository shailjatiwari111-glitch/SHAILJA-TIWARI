package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// Ms. Attorney Master Design Palette
// Single source of truth for all brand, neutral, surface, topic, and semantic colors.
// Zero pure #000000 black is used anywhere in the palette.
// ============================================================================

// Core Brand Trio
val DeepNavy = Color(0xFF0B1F3A)
val WarmIvory = Color(0xFFFAF6EC)
val AntiqueGold = Color(0xFFB8923A)

// Interactive Gold States & Light-Surface Gold Tokens (WCAG AA checked)
val AntiqueGoldHover = Color(0xFFC5A049)   // #0B1F3A on it = 6.68:1
val AntiqueGoldPressed = Color(0xFFA6822E) // #0B1F3A on it = 4.60:1
val GoldOnLight = Color(0xFF8A6A1D)        // Borders directly on #FAF6EC = 4.68:1
val GoldTextOnLight = Color(0xFF735612)    // Gold text/icons on #FAF6EC / #EAEDF2 / #F7EED7 >= 5.83:1
val GoldContainerLight = Color(0xFFF7EED7)
val GoldOnDark = Color(0xFFD6B25E)         // Gold icons/text on #0A1B33 / #16335C / #1F4478 >= 4.82:1

// Light Mode Surfaces & Neutrals
val IvoryRaised = Color(0xFFF3EEE2)
val SoftNavyTint = Color(0xFFEAEDF2)       // Soft navy tint for cards & containers
val SubtleBorderLight = Color(0xFFC9D0DC)  // Subtle card hairline divider
val StrongBorderLight = Color(0xFF778294)  // Input & interactive outlines
val WarmCharcoal = Color(0xFF52504B)       // Secondary text on light (7.46:1 on WarmIvory)
val DisabledBgLight = Color(0xFFE2E0D8)
val DisabledFgLight = Color(0xFF595751)    // 5.47:1 on DisabledBgLight

// Dark Mode Surfaces & Neutrals
val DarkBgTop = Color(0xFF0A1B33)          // Main dark screen gradient top
val DarkBgBottom = Color(0xFF0F2A4F)       // Main dark screen gradient bottom
val NavySurfaceDark = Color(0xFF16335C)    // Dark card surface (11.71:1 w/ WarmIvory)
val NavySurfaceRaised = Color(0xFF1F4478)  // Dark raised surface (9.02:1 w/ WarmIvory)
val NavyBorderSubtleDark = Color(0xFF2B4A78) // 1dp border on every dark card
val NavyBorderStrongDark = Color(0xFF6A88B4) // Input & interactive outlines
val WarmIvoryMuted = Color(0xFFD4CFC3)       // Secondary text on dark (8.13:1 on #16335C, 6.27:1 on #1F4478)
val DisabledBgDark = Color(0xFF193052)
val DisabledFgDark = Color(0xFFA6B5CB)       // 6.36:1 on DisabledBgDark, 4.68:1 on #1F4478
val FocusRingDark = Color(0xFFE6C66E)        // Visible focus ring on dark
val GoldContainerDark = Color(0xFF2B2415)
val InfoAccentDark = Color(0xFFA8C5F0)       // Non-gold dark accent (7.17:1 on #16335C, 5.52:1 on #1F4478)

// Supporting Brand Neutrals & Harmonized Accents
val SlateIndigo = Color(0xFF1A3A66)          // Secondary navy accent
val SlateCharcoal = Color(0xFF1A2433)        // Near-navy charcoal (replaces pure black)

// Topic Accent Colors — Dark Mode
val TopicContractsDark = Color(0xFF3FD0BD)
val TopicConstitutionDark = Color(0xFFF7A546)
val TopicCriminalDark = Color(0xFFF47FA8)
val TopicCivilDark = Color(0xFFB39DFA)
val TopicCyberDark = Color(0xFF63B8F7)
val TopicOtherDark = GoldOnDark              // #D6B25E

// Topic Accent Colors — Light Mode (Darker versions for >= 4.5:1 on WarmIvory & containers)
val TopicContractsLight = Color(0xFF0F766E)
val TopicConstitutionLight = Color(0xFFB45309)
val TopicCriminalLight = Color(0xFFBE185D)
val TopicCivilLight = Color(0xFF6D28D9)
val TopicCyberLight = Color(0xFF0369A1)
val TopicOtherLight = GoldTextOnLight        // #735612

// Light Mode Topic Container Tints (guarantees >= 4.84:1 contrast for light topic accent text)
val TopicContractsContainerLight = Color(0xFFF0FDFA)
val TopicConstitutionContainerLight = Color(0xFFFFFBEB)
val TopicCriminalContainerLight = Color(0xFFFDF2F8)
val TopicCivilContainerLight = Color(0xFFF5F3FF)
val TopicCyberContainerLight = Color(0xFFF0F9FF)
val TopicOtherContainerLight = GoldContainerLight

// Semantic Colors (Strictly for answer correctness feedback)
val SuccessGreen = Color(0xFF15803D)         // Fill behind #FAF6EC text (4.65:1)
val SuccessContainerLight = Color(0xFFDCFCE7)
val SuccessTextLight = Color(0xFF14532D)     // 8.30:1 on SuccessContainerLight
val SuccessContainerDark = Color(0xFF113524)
val SuccessTextDark = Color(0xFF6EE7B7)      // 8.75:1 on SuccessContainerDark

val ErrorRed = Color(0xFFB91C1C)             // Fill behind #FAF6EC text (6.00:1)
val ErrorContainerLight = Color(0xFFFEF2F2)
val ErrorTextLight = Color(0xFF991B1B)       // 7.60:1 on ErrorContainerLight
val ErrorContainerDark = Color(0xFF3E161A)
val ErrorTextDark = Color(0xFFFCA5A5)        // 7.05:1 on ErrorContainerDark

val WarningAmber = Color(0xFFB45309)         // Fill behind #FAF6EC text (4.65:1)
val WarningContainerLight = Color(0xFFFEF3C7)
val WarningTextLight = Color(0xFF92400E)     // 6.37:1 on WarningContainerLight
val WarningContainerDark = Color(0xFF3A2810)
val WarningTextDark = Color(0xFFFCD34D)      // 9.20:1 on WarningContainerDark

// Bright Semantic Decor Tokens:
// ONLY for answer-feedback celebratory effects / dark non-text accents — NEVER behind text.
val SuccessBrightDecor = Color(0xFF58CC02)
val ErrorBrightDecor = Color(0xFFFF4B4B)

// Hero & Scrim Overlays (Deep Navy Gradient Overlay for baked raster illustrations)
val HeroNavyScrimTop = Color(0x660A1B33)     // ~40% #0A1B33
val HeroNavyScrimMid = Color(0xB80A1B33)     // ~72% #0A1B33
val HeroNavyScrimBottom = Color(0xF20A1B33)  // ~95% #0A1B33
val ModalBackdropScrim = Color(0xBD0A1B33)   // ~74% #0A1B33

// Rank Medal / Podium Accents (readable dark text on container)
val SilverMedalBg = Color(0xFFE5E9F0)
val SilverMedalFg = Color(0xFF334155)
val BronzeMedalBg = Color(0xFFF1E2D3)
val BronzeMedalFg = Color(0xFF7C2D12)

// Platform / Chart Accents harmonized to Navy-Gold-Ivory
val LinkedInNavyBlue = Color(0xFF1D4E89)
val InstagramBurgundy = Color(0xFF9D174D)
val FacebookCobalt = Color(0xFF1E40AF)
val XSlateNavy = Color(0xFF13294B)
