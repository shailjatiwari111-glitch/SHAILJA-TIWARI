package com.example.ui.theme

import android.content.Context
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(
  val label: String,
  val summary: String
) {
  LIGHT(
    label = "Day",
    summary = "Day Mode (Warm Ivory)"
  ),
  DARK(
    label = "Night",
    summary = "Night Mode (Deep Navy)"
  ),
  SYSTEM(
    label = "Auto",
    summary = "Auto (Follows Device)"
  );

  fun localizedLabel(context: Context): String = when (this) {
    LIGHT -> AppStrings.get(context, R.string.theme_mode_light_label)
    DARK -> AppStrings.get(context, R.string.theme_mode_dark_label)
    SYSTEM -> AppStrings.get(context, R.string.theme_mode_system_label)
  }

  fun localizedSummary(context: Context): String = when (this) {
    LIGHT -> AppStrings.get(context, R.string.theme_mode_light_summary)
    DARK -> AppStrings.get(context, R.string.theme_mode_dark_summary)
    SYSTEM -> AppStrings.get(context, R.string.theme_mode_system_summary)
  }
}

object ThemePreferences {
  private const val PREFS_NAME = "ms_attorney_theme_prefs"
  private const val KEY_THEME_MODE = "app_theme_mode"

  private val _themeModeFlow = MutableStateFlow(AppThemeMode.SYSTEM)
  @Volatile
  private var initialized = false

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun ensureInitialized(context: Context) {
    if (!initialized) {
      synchronized(this) {
        if (!initialized) {
          _themeModeFlow.value = readPersistedMode(context)
          initialized = true
        }
      }
    }
  }

  private fun readPersistedMode(context: Context): AppThemeMode {
    val raw = prefs(context).getString(KEY_THEME_MODE, null)
    return raw?.let { name -> runCatching { AppThemeMode.valueOf(name) }.getOrNull() }
      ?: AppThemeMode.SYSTEM
  }

  fun readThemeMode(context: Context): AppThemeMode {
    ensureInitialized(context)
    return _themeModeFlow.value
  }

  fun themeModeFlow(context: Context): StateFlow<AppThemeMode> {
    ensureInitialized(context)
    return _themeModeFlow.asStateFlow()
  }

  fun setThemeMode(context: Context, mode: AppThemeMode): AppThemeMode {
    prefs(context).edit().putString(KEY_THEME_MODE, mode.name).commit()
    initialized = true
    _themeModeFlow.value = mode
    return mode
  }

  fun toggleDayNight(context: Context, currentlyDark: Boolean): AppThemeMode {
    val target = if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK
    return setThemeMode(context, target)
  }

  fun resolveDarkTheme(mode: AppThemeMode, systemInDarkTheme: Boolean): Boolean = when (mode) {
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
    AppThemeMode.SYSTEM -> systemInDarkTheme
  }

  fun reset(context: Context) {
    prefs(context).edit().clear().commit()
    initialized = false
    _themeModeFlow.value = AppThemeMode.SYSTEM
  }
}
