package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.ui.MsAttorneyApp
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ProvideAppLanguage
import com.example.ui.theme.ThemePreferences

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
    )
    setContent {
      val themeMode by ThemePreferences.themeModeFlow(this).collectAsStateWithLifecycle()
      val isDark = ThemePreferences.resolveDarkTheme(themeMode, isSystemInDarkTheme())
      val appLanguage by LanguagePreferences.languageFlow(this).collectAsStateWithLifecycle()
      ProvideAppLanguage(appLanguage) {
        MyApplicationTheme(darkTheme = isDark) {
          MsAttorneyApp()
        }
      }
    }
  }
}
