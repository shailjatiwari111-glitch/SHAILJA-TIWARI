package com.example

/**
 * Single source of truth for hiding secondary/gamified features without deleting
 * existing code. All flags default to false for the focused Ms. Attorney experience.
 */
object FeatureFlags {
    const val enableFriends: Boolean = false
    const val enableSocialHub: Boolean = false
    const val enableLeaderboard: Boolean = false
    const val enableScratchCards: Boolean = false
    const val enableGemShop: Boolean = false
    const val enableStreakFreeze: Boolean = false
    const val enableDoubleXp: Boolean = false
    const val enableNotifications: Boolean = false
    const val enableWellnessHabits: Boolean = false
    const val enableGemLedger: Boolean = false
    const val enableHeartsLimit: Boolean = false
    const val enableGamesHub: Boolean = false
    const val enableAiTopBarButton: Boolean = false
    const val enableHelpSafety: Boolean = true

    val isAdsEnabled: Boolean
        get() = enableGemShop || enableScratchCards || enableHeartsLimit || enableDoubleXp
}
