package com.example.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

private class LocalizedLanguageContextWrapper(
  base: Context,
  private val localizedResourcesContext: Context
) : ContextWrapper(base) {
  override fun getResources(): Resources = localizedResourcesContext.resources
  override fun getAssets(): AssetManager = localizedResourcesContext.assets
}

@Composable
fun ProvideAppLanguage(
  language: AppLanguage,
  content: @Composable () -> Unit
) {
  val currentContext = LocalContext.current
  val baseContext = (currentContext as? LocalizedLanguageContextWrapper)?.baseContext ?: currentContext
  val localizedCfgCtx = remember(baseContext, language) {
    LanguagePreferences.localizedContext(baseContext, language)
  }
  val wrappedContext = remember(baseContext, localizedCfgCtx) {
    LocalizedLanguageContextWrapper(baseContext, localizedCfgCtx)
  }
  val localizedConfig = remember(localizedCfgCtx) {
    Configuration(localizedCfgCtx.resources.configuration)
  }
  CompositionLocalProvider(
    LocalAppLanguage provides language,
    LocalContext provides wrappedContext,
    LocalConfiguration provides localizedConfig,
    content = content
  )
}

@Composable
fun PreserveAppLanguage(content: @Composable () -> Unit) {
  ProvideAppLanguage(language = LocalAppLanguage.current, content = content)
}

@Composable
fun LocalizedDialog(
  onDismissRequest: () -> Unit,
  properties: DialogProperties = DialogProperties(),
  content: @Composable () -> Unit
) {
  val activeLanguage = LocalAppLanguage.current
  Dialog(onDismissRequest = onDismissRequest, properties = properties) {
    ProvideAppLanguage(language = activeLanguage, content = content)
  }
}

@Composable
fun LocalizedAlertDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  dismissButton: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  title: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
  shape: Shape = AlertDialogDefaults.shape,
  containerColor: Color = AlertDialogDefaults.containerColor,
  iconContentColor: Color = AlertDialogDefaults.iconContentColor,
  titleContentColor: Color = AlertDialogDefaults.titleContentColor,
  textContentColor: Color = AlertDialogDefaults.textContentColor,
  tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
  properties: DialogProperties = DialogProperties()
) {
  val activeLanguage = LocalAppLanguage.current
  AlertDialog(
    onDismissRequest = onDismissRequest,
    confirmButton = { ProvideAppLanguage(activeLanguage, confirmButton) },
    dismissButton = dismissButton?.let { btn -> { ProvideAppLanguage(activeLanguage, btn) } },
    icon = icon?.let { ic -> { ProvideAppLanguage(activeLanguage, ic) } },
    title = title?.let { ttl -> { ProvideAppLanguage(activeLanguage, ttl) } },
    text = text?.let { txt -> { ProvideAppLanguage(activeLanguage, txt) } },
    shape = shape,
    containerColor = containerColor,
    iconContentColor = iconContentColor,
    titleContentColor = titleContentColor,
    textContentColor = textContentColor,
    tonalElevation = tonalElevation,
    properties = properties
  )
}

object AppStrings {
  private fun resolveContext(context: Context): Context =
    if (context is LocalizedLanguageContextWrapper) {
      context
    } else {
      LanguagePreferences.localizedContext(context, LanguagePreferences.readLanguage(context))
    }

  fun get(context: Context, @StringRes resId: Int, vararg formatArgs: Any): String {
    val localized = resolveContext(context)
    return if (formatArgs.isEmpty()) {
      localized.getString(resId)
    } else {
      localized.getString(resId, *formatArgs)
    }
  }

  fun plural(
    context: Context,
    @PluralsRes resId: Int,
    quantity: Int,
    vararg formatArgs: Any
  ): String {
    val localized = resolveContext(context)
    return if (formatArgs.isEmpty()) {
      localized.resources.getQuantityString(resId, quantity, quantity)
    } else {
      localized.resources.getQuantityString(resId, quantity, *formatArgs)
    }
  }
}

@Deprecated("Temporary bridge until all screens use Android string resources")
object MsAttorneyStrings {
  val currentLanguage: AppLanguage
    @Composable
    @ReadOnlyComposable
    get() = LocalAppLanguage.current

  @Composable
  @ReadOnlyComposable
  fun text(en: String, hi: String): String =
    if (LocalAppLanguage.current == AppLanguage.HINDI) hi else en
}

fun AppLanguage.pick(en: String, hi: String): String =
  if (this == AppLanguage.HINDI) hi else en
