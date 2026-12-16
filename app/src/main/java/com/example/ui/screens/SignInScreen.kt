package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.CredentialManagerHelper
import com.example.auth.GoogleSignInResult
import com.example.ui.theme.AppStrings
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
  onOpenPrivacyTerms: () -> Unit,
  onContinueAsGuest: (() -> Unit)? = null,
  onTakeSampleDrill: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val scope = rememberCoroutineScope()
  var isAutoChecking by remember { mutableStateOf(false) }
  var isManualSigningIn by remember { mutableStateOf(false) }
  var autoSignInJob by remember { mutableStateOf<Job?>(null) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var attemptedAutoSignIn by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    if (!attemptedAutoSignIn && !CredentialManagerHelper.isExplicitlySignedOut(context)) {
      attemptedAutoSignIn = true
      autoSignInJob = scope.launch {
        isAutoChecking = true
        try {
          when (val result = CredentialManagerHelper.attemptAutoSignIn(context)) {
            is GoogleSignInResult.Success -> Unit
            is GoogleSignInResult.Cancelled,
            is GoogleSignInResult.NoCredential -> Unit
            is GoogleSignInResult.Error -> {
              errorMessage = result.message
            }
          }
        } finally {
          isAutoChecking = false
        }
      }
    }
  }

  Scaffold(containerColor = colors.background) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .appScreenBackground()
        .padding(innerPadding)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp, vertical = 16.dp)
          .verticalScroll(rememberScrollState()),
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
          modifier = Modifier.size(92.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Filled.Balance,
              contentDescription = stringResource(R.string.onboarding_scales_cd),
              tint = WarmIvory,
              modifier = Modifier.size(48.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineLarge,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.signin_tagline),
          style = MaterialTheme.typography.titleSmall,
          color = colors.textSecondary,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
          shape = RoundedCornerShape(50),
          color = colors.infoContainer,
          border = MsAttorneyTheme.cardBorder()
        ) {
          Text(
            text = stringResource(R.string.signin_free_badge),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onInfoContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            SignInFeatureRow(
              icon = Icons.Filled.CloudDone,
              title = stringResource(R.string.signin_feat_cloud_title),
              subtitle = stringResource(R.string.signin_feat_cloud_sub)
            )
            SignInFeatureRow(
              icon = Icons.Filled.Groups,
              title = stringResource(R.string.signin_feat_social_title),
              subtitle = stringResource(R.string.signin_feat_social_sub)
            )
            SignInFeatureRow(
              icon = Icons.Filled.LockOpen,
              title = stringResource(R.string.signin_feat_free_title),
              subtitle = stringResource(R.string.signin_feat_free_sub)
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isAutoChecking && !isManualSigningIn) {
          Row(
            modifier = Modifier
              .padding(bottom = 12.dp)
              .testTag("auto_sign_in_status"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              color = colors.infoAccent,
              strokeWidth = 2.dp
            )
            Text(
              text = stringResource(R.string.signin_auto_checking),
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }

        if (errorMessage != null) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 14.dp)
              .testTag("sign_in_error_banner"),
            shape = RoundedCornerShape(12.dp),
            color = colors.warningContainer,
            border = BorderStroke(1.dp, colors.onWarningContainer.copy(alpha = 0.25f))
          ) {
            Text(
              text = errorMessage ?: "",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onWarningContainer,
              modifier = Modifier.padding(12.dp)
            )
          }
        }

        // Primary CTA: Antique Gold fill with Deep Navy text (5.67:1 contrast)
        Button(
          onClick = {
            if (!isManualSigningIn) {
              errorMessage = null
              isManualSigningIn = true
              scope.launch {
                try {
                  autoSignInJob?.cancelAndJoin()
                  autoSignInJob = null
                  when (val result = CredentialManagerHelper.signInWithGoogle(context)) {
                    is GoogleSignInResult.Success -> Unit
                    is GoogleSignInResult.Cancelled -> {
                      errorMessage = AppStrings.get(context, R.string.signin_cancelled)
                    }
                    is GoogleSignInResult.NoCredential -> {
                      errorMessage = result.message
                    }
                    is GoogleSignInResult.Error -> {
                      errorMessage = result.message
                    }
                  }
                } finally {
                  isManualSigningIn = false
                }
              }
            }
          },
          enabled = !isManualSigningIn,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .accessibleFocusRing(RoundedCornerShape(16.dp))
            .testTag("google_sign_in_button"),
          shape = RoundedCornerShape(16.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          if (isManualSigningIn) {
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

        if (onContinueAsGuest != null) {
          Spacer(modifier = Modifier.height(10.dp))

          OutlinedButton(
            onClick = onContinueAsGuest,
            enabled = !isManualSigningIn,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .accessibleFocusRing(RoundedCornerShape(14.dp))
              .testTag("continue_as_guest_button"),
            shape = RoundedCornerShape(14.dp),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder()
          ) {
            Text(
              text = stringResource(R.string.signin_continue_guest),
              fontWeight = FontWeight.Bold
            )
          }
        }

        if (onTakeSampleDrill != null) {
          Spacer(modifier = Modifier.height(4.dp))
          TextButton(
            onClick = onTakeSampleDrill,
            enabled = !isManualSigningIn,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("signin_sample_drill_button")
          ) {
            Text(
              text = stringResource(R.string.signin_try_sample_drill),
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Secondary CTA: Navy Outline
        OutlinedButton(
          onClick = onOpenPrivacyTerms,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .accessibleFocusRing(RoundedCornerShape(14.dp))
            .testTag("signin_privacy_button"),
          shape = RoundedCornerShape(14.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = stringResource(R.string.signin_privacy_cd),
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.signin_privacy_button))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = stringResource(R.string.signin_legal_footnote),
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
          textAlign = TextAlign.Center
        )
      }
      }

      IconButton(
        onClick = { ThemePreferences.toggleDayNight(context, colors.isDark) },
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 8.dp, end = 12.dp)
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
            contentDescription = stringResource(
              if (colors.isDark) R.string.top_bar_switch_to_light else R.string.top_bar_switch_to_dark
            ),
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun SignInFeatureRow(
  icon: ImageVector,
  title: String,
  subtitle: String
) {
  val colors = MsAttorneyTheme.colors
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = colors.infoAccent,
      modifier = Modifier
        .size(22.dp)
        .padding(top = 2.dp)
    )
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colors.textPrimary
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary
      )
    }
  }
}
