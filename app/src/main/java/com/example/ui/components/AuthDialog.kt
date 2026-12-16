package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PasswordHasher
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.viewmodel.AuthUiState

@Composable
fun AuthDialog(
  authState: AuthUiState,
  userProfile: UserProfile,
  onDismiss: () -> Unit,
  onUpdateProfile: (String, String, String) -> Unit,
  onSignOut: () -> Unit,
  onSignInWithGoogle: (() -> Unit)? = null
) {
  if (!authState.isVisible) return

  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var nameInput by remember(userProfile.displayName) { mutableStateOf(userProfile.displayName) }
  var emailInput by remember(userProfile.email) { mutableStateOf(userProfile.email) }
  var goalInput by remember(userProfile.goal) { mutableStateOf(userProfile.goal) }

  val predefinedGoals = listOf(
    "Judicial Services Exam (PCS-J)" to R.string.auth_goal_pcsj,
    "Bar Council & High Court Litigation" to R.string.auth_goal_litigation,
    "Corporate & In-House Legal Counsel" to R.string.auth_goal_corporate,
    "LL.B / Law Student Semester Mastery" to R.string.auth_goal_llb,
    "General Legal Literacy & Advocacy" to R.string.auth_goal_literacy
  )

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("auth_dialog_surface")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(24.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.heroCardSurface)
                .border(1.dp, colors.borderSubtle, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = GoldOnDark,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.auth_dialog_title),
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
              ),
              color = colors.textPrimary
            )
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
              .testTag("auth_dialog_close_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!authState.errorMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.warningContainer,
            border = BorderStroke(1.dp, colors.onWarningContainer.copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 12.dp)
              .testTag("auth_error_banner")
          ) {
            Text(
              text = authState.errorMessage,
              color = colors.onWarningContainer,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (!authState.successMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.infoContainer,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 12.dp)
              .testTag("auth_success_banner")
          ) {
            Text(
              text = authState.successMessage,
              color = colors.onInfoContainer,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.VerifiedUser,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(
                  R.string.auth_level_banner,
                  userProfile.localizedLevelTitle(context),
                  userProfile.level
                ),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(
                  R.string.auth_xp_streak_banner,
                  userProfile.totalPoints,
                  userProfile.streakDays
                ),
                fontSize = 12.sp,
                color = colors.goldTextOnLight
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it.take(PasswordHasher.MAX_DISPLAY_NAME_LENGTH) },
          label = { Text(stringResource(R.string.auth_name_label)) },
          leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
          colors = MsAttorneyTheme.outlinedFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
            .testTag("profile_name_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = if (userProfile.isGuest && emailInput.isBlank()) {
            stringResource(R.string.auth_guest_email_placeholder)
          } else {
            emailInput
          },
          onValueChange = {},
          readOnly = true,
          label = {
            Text(
              if (userProfile.isGuest && emailInput.isBlank()) {
                stringResource(R.string.auth_cloud_sync_status)
              } else {
                stringResource(R.string.auth_google_email_label)
              }
            )
          },
          leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
          colors = MsAttorneyTheme.outlinedFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
            .testTag("profile_email_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.auth_primary_goal_label),
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        predefinedGoals.forEach { (goalKey, goalLabelRes) ->
          val isSelected = goalInput == goalKey
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .padding(vertical = 4.dp)
              .clip(RoundedCornerShape(8.dp))
              .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
              .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                shape = RoundedCornerShape(8.dp)
              )
              .background(if (isSelected) colors.infoContainer else Color.Transparent)
              .clickable { goalInput = goalKey }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Badge,
              contentDescription = null,
              tint = if (isSelected) colors.infoAccent else colors.textSecondary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(goalLabelRes),
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              color = if (isSelected) colors.textPrimary else colors.textSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
          onClick = { onUpdateProfile(nameInput, goalInput, emailInput) },
          enabled = !authState.isLoading,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("save_profile_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            if (userProfile.isGuest) {
              stringResource(R.string.auth_save_local)
            } else {
              stringResource(R.string.auth_save_sync)
            },
            fontWeight = FontWeight.Bold
          )
        }

        if (userProfile.isGuest && onSignInWithGoogle != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = {
              onDismiss()
              onSignInWithGoogle()
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
              .testTag("auth_dialog_google_sync_button"),
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(stringResource(R.string.auth_continue_google), fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = {
            onDismiss()
            onSignOut()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
            .testTag("profile_sign_out_button"),
          shape = RoundedCornerShape(10.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            if (userProfile.isGuest) {
              stringResource(R.string.me_open_signin_screen)
            } else {
              stringResource(R.string.auth_sign_out_google)
            }
          )
        }
      }
    }
  }
}
