package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.example.BuildConfig
import com.example.FeatureFlags
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.BorderStroke
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Google Mobile Ads (AdMob) Manager and Real Ad Components.
 * Uses official Google AdMob Test Ad Unit IDs (replace with production IDs in AdMob console before release).
 */
object AdManager {
  private const val TAG = "AdManager"

  const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
  const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

  fun bannerAdUnitId(): String {
    return if (BuildConfig.DEBUG) {
      TEST_BANNER_AD_UNIT_ID
    } else {
      BuildConfig.ADMOB_BANNER_UNIT_ID.ifBlank { "" }
    }
  }

  fun rewardedAdUnitId(): String {
    return if (BuildConfig.DEBUG) {
      TEST_REWARDED_AD_UNIT_ID
    } else {
      BuildConfig.ADMOB_REWARDED_UNIT_ID.ifBlank { "" }
    }
  }

  private var isInitialized = false

  fun initialize(context: Context) {
    if (!FeatureFlags.isAdsEnabled) return
    if (!isInitialized) {
      try {
        MobileAds.initialize(context) { status ->
          if (BuildConfig.DEBUG) {
            Log.d(TAG, "Google Mobile Ads initialized: $status")
          }
        }
        isInitialized = true
      } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
          Log.w(TAG, "AdMob initialization warning: ${e.localizedMessage}")
        }
      }
    }
  }

  fun loadRewardedAd(
    context: Context,
    adUnitId: String = rewardedAdUnitId(),
    onLoaded: (RewardedAd) -> Unit,
    onFailed: (String) -> Unit
  ) {
    if (!FeatureFlags.isAdsEnabled) {
      onFailed(AppStrings.get(context, R.string.ads_disabled_error))
      return
    }
    if (adUnitId.isBlank()) {
      onFailed(AppStrings.get(context, R.string.ads_missing_unit_error))
      return
    }
    try {
      val adRequest = AdRequest.Builder().build()
      RewardedAd.load(
        context,
        adUnitId,
        adRequest,
        object : RewardedAdLoadCallback() {
          override fun onAdLoaded(ad: RewardedAd) {
            onLoaded(ad)
          }

          override fun onAdFailedToLoad(error: LoadAdError) {
            onFailed(error.message)
          }
        }
      )
    } catch (e: Exception) {
      if (BuildConfig.DEBUG) {
        Log.e(TAG, "Exception loading rewarded ad: ${e.localizedMessage}")
      }
      onFailed(e.localizedMessage ?: AppStrings.get(context, R.string.ads_sdk_unavailable))
    }
  }
}

private fun Context.findActivity(): Activity? {
  var ctx = this
  while (ctx is ContextWrapper) {
    if (ctx is Activity) return ctx
    ctx = ctx.baseContext
  }
  return null
}

/**
 * Smart Banner Ad View powered by Google AdMob SDK with honest fallback notice when offline.
 * Zero paywalls or "Remove Ads" upgrade prompts (100% Free Open Access).
 */
@Composable
fun SmartBannerAd(
  isProUser: Boolean = false,
  onUpgradeClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  if (isProUser) return

  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var isAdMobFailed by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 6.dp)
      .clip(RoundedCornerShape(12.dp))
      .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
      .testTag("smart_banner_ad"),
    color = colors.surfaceRaised,
    tonalElevation = 2.dp
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.surface)
          .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(colors.border.copy(alpha = 0.25f))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          ) {
            Text(
              AppStrings.get(context, R.string.ads_badge_ad),
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textSecondary
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            AppStrings.get(context, R.string.ads_support_label),
            fontSize = 10.sp,
            color = colors.textSecondary
          )
        }

        Text(
          text = AppStrings.get(context, R.string.ads_free_app_badge),
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
          modifier = Modifier.clickable { onUpgradeClick() }
        )
      }

      val resolvedBannerId = remember { AdManager.bannerAdUnitId() }
      if (!isAdMobFailed && resolvedBannerId.isNotBlank()) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val adView = remember(resolvedBannerId) {
          AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = resolvedBannerId
            adListener = object : AdListener() {
              override fun onAdFailedToLoad(error: LoadAdError) {
                isAdMobFailed = true
              }
            }
            loadAd(AdRequest.Builder().build())
          }
        }
        DisposableEffect(lifecycleOwner, adView) {
          val observer = LifecycleEventObserver { _, event ->
            when (event) {
              Lifecycle.Event.ON_RESUME -> adView.resume()
              Lifecycle.Event.ON_PAUSE -> adView.pause()
              else -> Unit
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
          }
        }
        AndroidView(
          modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
          factory = { adView }
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.infoContainer),
              contentAlignment = Alignment.Center
            ) {
              Text("⚖️", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = AppStrings.get(context, R.string.ads_open_education_title),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = AppStrings.get(context, R.string.ads_connect_online_sub),
                fontSize = 10.sp,
                color = colors.textSecondary
              )
            }
          }

          Button(
            onClick = onUpgradeClick,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .accessibleFocusRing(shape = RoundedCornerShape(8.dp)),
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text(AppStrings.get(context, R.string.ads_gem_shop_btn), fontSize = 11.sp)
          }
        }
      }
    }
  }
}

/**
 * Genuine Google AdMob Rewarded Ad Dialog.
 * Loads a real RewardedAd via AdManager and shows it via Activity; never fakes ad completion or rewards if unavailable.
 */
@Composable
fun RewardedVideoAdDialog(
  isVisible: Boolean,
  onAdCompleted: () -> Unit,
  onDismiss: () -> Unit
) {
  if (!isVisible) return

  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }
  val currentOnAdCompleted by rememberUpdatedState(onAdCompleted)
  val currentOnDismiss by rememberUpdatedState(onDismiss)
  var isDialogActive by remember { mutableStateOf(true) }
  var retryTrigger by remember { mutableIntStateOf(0) }
  var isLoading by remember { mutableStateOf(true) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  DisposableEffect(Unit) {
    isDialogActive = true
    onDispose {
      isDialogActive = false
    }
  }

  LaunchedEffect(isVisible, retryTrigger) {
    isLoading = true
    errorMessage = null
    AdManager.loadRewardedAd(
      context = context,
      onLoaded = { ad ->
        if (!isDialogActive) return@loadRewardedAd
        isLoading = false
        if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
          ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
              if (isDialogActive) currentOnDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
              if (isDialogActive) errorMessage = adError.message
            }
          }
          ad.show(activity) {
            currentOnAdCompleted()
          }
        } else {
          errorMessage = AppStrings.get(context, R.string.ads_activity_unavailable)
        }
      },
      onFailed = { err ->
        if (!isDialogActive) return@loadRewardedAd
        isLoading = false
        errorMessage = err
      }
    )
  }

  val colors = MsAttorneyTheme.colors
  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("rewarded_ad_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = AppStrings.get(context, R.string.ads_rewarded_title),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = AppStrings.get(context, R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isLoading) {
          CircularProgressIndicator(color = colors.infoAccent)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = AppStrings.get(context, R.string.ads_rewarded_loading),
            fontSize = 13.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
          )
        } else if (errorMessage != null) {
          Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = colors.onWarningContainer,
            modifier = Modifier.size(40.dp)
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = AppStrings.get(context, R.string.ads_rewarded_unavailable_title),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = AppStrings.get(context, R.string.ads_rewarded_unavailable_desc, errorMessage ?: ""),
            fontSize = 12.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = onDismiss,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp)),
              shape = RoundedCornerShape(10.dp),
              colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
              border = MsAttorneyTheme.secondaryOutlinedBorder()
            ) {
              Text(AppStrings.get(context, R.string.common_close), fontSize = 12.sp)
            }
            Button(
              onClick = { retryTrigger++ },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp)),
              colors = MsAttorneyTheme.primaryButtonColors(),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(AppStrings.get(context, R.string.ai_retry), fontSize = 12.sp)
            }
          }
        }
      }
    }
  }
}
