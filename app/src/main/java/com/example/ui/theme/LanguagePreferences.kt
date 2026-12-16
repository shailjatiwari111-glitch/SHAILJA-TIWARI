package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class AppLanguage(
  val code: String,
  val shortBadge: String,
  val nativeLabel: String,
  val englishLabel: String
) {
  ENGLISH(
    code = "en",
    shortBadge = "EN",
    nativeLabel = "English",
    englishLabel = "English"
  ),
  HINDI(
    code = "hi",
    shortBadge = "हि",
    nativeLabel = "हिन्दी",
    englishLabel = "Hindi"
  )
}

object LanguagePreferences {
  private const val PREFS_NAME = "ms_attorney_language_prefs"
  private const val KEY_APP_LANGUAGE = "app_language"

  private val _languageFlow = MutableStateFlow(AppLanguage.ENGLISH)

  @Volatile
  private var initialized = false

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun ensureInitialized(context: Context) {
    if (!initialized) {
      synchronized(this) {
        if (!initialized) {
          _languageFlow.value = readPersistedLanguage(context)
          initialized = true
        }
      }
    }
  }

  internal fun firstLaunchDefaultLanguage(deviceLanguage: String?): AppLanguage {
    val normalized = deviceLanguage?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return if (normalized == "hi" || normalized.startsWith("hi-") || normalized.startsWith("hi_")) {
      AppLanguage.HINDI
    } else {
      AppLanguage.ENGLISH
    }
  }

  private fun readPersistedLanguage(context: Context): AppLanguage {
    val raw = prefs(context).getString(KEY_APP_LANGUAGE, null)
    raw?.let { name -> runCatching { AppLanguage.valueOf(name) }.getOrNull() }?.let { return it }
    val locales = context.resources.configuration.locales
    val configLocale = if (!locales.isEmpty) locales[0] else Locale.getDefault()
    return firstLaunchDefaultLanguage(configLocale?.language)
  }

  fun readLanguage(context: Context): AppLanguage {
    ensureInitialized(context)
    return _languageFlow.value
  }

  fun languageFlow(context: Context): StateFlow<AppLanguage> {
    ensureInitialized(context)
    return _languageFlow.asStateFlow()
  }

  fun setLanguage(context: Context, language: AppLanguage): AppLanguage {
    prefs(context).edit().putString(KEY_APP_LANGUAGE, language.name).commit()
    initialized = true
    _languageFlow.value = language
    return language
  }

  fun toggleLanguage(context: Context): AppLanguage {
    val current = readLanguage(context)
    val next = if (current == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
    return setLanguage(context, next)
  }

  fun localeFor(language: AppLanguage): Locale =
    Locale.Builder().setLanguage(language.code).build()

  fun localizedContext(baseContext: Context, language: AppLanguage): Context {
    val locale = localeFor(language)
    val config = Configuration(baseContext.resources.configuration)
    config.setLocale(locale)
    return baseContext.createConfigurationContext(config)
  }

  fun reset(context: Context) {
    prefs(context).edit().clear().commit()
    initialized = false
    _languageFlow.value = AppLanguage.ENGLISH
  }
}
