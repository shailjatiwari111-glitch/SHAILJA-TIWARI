package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.auth.OnboardingRole
import com.example.data.local.AppDateTimeFormatter
import com.example.data.local.AvatarImageProcessor
import com.example.data.model.Achievement
import com.example.data.model.CategoryPerformance
import com.example.data.model.ConnectedAccount
import com.example.data.model.DailyActivity
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.LegalCategory
import com.example.data.model.LevelCurve
import com.example.data.model.MistakeItem
import com.example.data.model.Player
import com.example.data.model.ProfileFormValidator
import com.example.data.model.ProfileVisibility
import com.example.data.model.QuestionHistoryItem
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarPhotoFlowHost
import com.example.ui.components.UserAvatar
import com.example.ui.components.rememberAvatarPhotoFlow
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedAlertDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamerProfileScreen(
  userProfile: UserProfile,
  gamerTag: String,
  bio: String,
  interests: List<String>,
  achievements: List<Achievement>,
  connectedAccounts: List<ConnectedAccount>,
  privacySettings: GamerPrivacySettings,
  blockedPlayers: List<Player> = emptyList(),
  totalAttempted: Int = 0,
  totalCorrect: Int = 0,
  dailyActivities: List<DailyActivity> = emptyList(),
  categoryStats: Map<LegalCategory, CategoryPerformance> = emptyMap(),
  mistakes: List<MistakeItem> = emptyList(),
  questionHistory: List<QuestionHistoryItem> = emptyList(),
  onOpenEditProfile: () -> Unit,
  onOpenSocialConnect: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenTrustCompliance: () -> Unit,
  onShareAchievement: (title: String, desc: String, badgeIcon: String, points: String) -> Unit,
  onUpdateVisibility: (ProfileVisibility) -> Unit,
  onToggleOnline: () -> Unit,
  onToggleAllowChallenges: () -> Unit,
  onUpdateGamerIdentity: (gamerTag: String, bio: String, interests: List<String>, avatarEmoji: String) -> Unit = { _, _, _, _ -> },
  onUpdateAvatarUri: (String) -> Boolean = { true },
  onUnblockPlayer: (String) -> Unit = {},
  onSignOut: () -> Unit = {},
  onDeleteMyData: () -> Unit = {},
  isGuestSession: Boolean = false,
  onSignInWithGoogle: () -> Unit = {},
  isSigningInWithGoogle: Boolean = false,
  currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
  onSelectThemeMode: (AppThemeMode) -> Unit = {},
  selectedRole: OnboardingRole? = null,
  onSelectRole: (OnboardingRole) -> Unit = {},
  showChambersTrack: Boolean = false,
  onToggleShowChambersTrack: (Boolean) -> Unit = {},
  onOpenHelpSafety: () -> Unit = {},
  ownerUid: String = userProfile.id.ifBlank { "guest_local" },
  lastSyncedEpochMs: Long? = null,
  onSwitchProfile: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current
  val clipboardManager = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var copiedProfileLink by remember { mutableStateOf(false) }
  var showSignOutConfirm by remember { mutableStateOf(false) }
  var showSwitchProfileConfirm by remember { mutableStateOf(false) }
  var showDeleteDataConfirm by remember { mutableStateOf(false) }

  val isSocialEnabled = FeatureFlags.enableSocialHub || FeatureFlags.enableFriends
  val isGuest = isGuestSession || userProfile.isGuest
  val publicProfileUrl = "https://msattorney.game/player/${gamerTag.removePrefix("@")}"

  val photoFlow = rememberAvatarPhotoFlow(
    ownerUid = ownerUid,
    currentAvatarPath = userProfile.avatarUri,
    onSaved = { savedPath ->
      val updated = onUpdateAvatarUri(savedPath)
      scope.launch {
        snackbarHostState.showSnackbar(
          AppStrings.get(
            context,
            if (updated) R.string.avatar_photo_updated else R.string.avatar_update_failed
          )
        )
      }
    },
    onRemovePhoto = {
      val updated = onUpdateAvatarUri("")
      scope.launch {
        snackbarHostState.showSnackbar(
          AppStrings.get(
            context,
            if (updated) R.string.avatar_photo_removed else R.string.avatar_update_failed
          )
        )
      }
    },
    onUseEmojiAvatar = {
      val updated = onUpdateAvatarUri("")
      scope.launch {
        snackbarHostState.showSnackbar(
          AppStrings.get(
            context,
            if (updated) R.string.avatar_switched_emoji else R.string.avatar_update_failed
          )
        )
      }
    },
    onError = { message ->
      scope.launch { snackbarHostState.showSnackbar(message) }
    }
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 600.dp)
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .verticalScroll(rememberScrollState())
        .testTag("gamer_profile_screen"),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Top Screen Title
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.me_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
          )
          Text(
            text = stringResource(R.string.me_subtitle),
            fontSize = 14.sp,
            color = colors.textSecondary
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (FeatureFlags.enableNotifications) {
            IconButton(onClick = onOpenNotifications, modifier = Modifier.size(48.dp)) {
              Icon(
                Icons.Default.Notifications,
                contentDescription = stringResource(R.string.top_bar_notifications_cd),
                tint = colors.textPrimary
              )
            }
          }
          IconButton(onClick = onOpenTrustCompliance, modifier = Modifier.size(48.dp)) {
            Icon(
              Icons.Default.Shield,
              contentDescription = stringResource(R.string.top_bar_trust_cd),
              tint = colors.infoAccent
            )
          }
        }
      }

      // 1. HEADER CARD
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(86.dp)
              .clip(CircleShape)
              .clickable(enabled = !photoFlow.isProcessingPhoto) { photoFlow.openSheet() }
              .testTag("avatar_photo_picker_button"),
            contentAlignment = Alignment.Center
          ) {
            UserAvatar(
              profile = userProfile,
              size = 80.dp,
              showRing = true
            )
            if (photoFlow.isProcessingPhoto) {
              CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = colors.accentGold,
                strokeWidth = 2.5.dp
              )
            }
            Box(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(DeepNavy)
                .border(1.5.dp, WarmIvory, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AddAPhoto,
                contentDescription = stringResource(R.string.me_change_photo_cd),
                tint = WarmIvory,
                modifier = Modifier.size(14.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = userProfile.displayName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
          )

          if (isSocialEnabled) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = gamerTag,
              fontSize = 13.sp,
              color = colors.textSecondary
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            // Level title chip
            Surface(
              shape = RoundedCornerShape(50),
              color = colors.goldContainer,
              border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.55f))
            ) {
              Text(
                text = stringResource(
                  R.string.me_level_and_title,
                  userProfile.level,
                  userProfile.localizedLevelTitle(context)
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onGoldContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }

            // Learner-type chip
            val learnerChipLabel = (selectedRole ?: OnboardingRole.OTHER).localizedModeChipLabel(context)
            Surface(
              shape = RoundedCornerShape(50),
              color = colors.infoContainer,
              border = MsAttorneyTheme.cardBorder(),
              modifier = Modifier.testTag("me_learner_type_chip")
            ) {
              Text(
                text = learnerChipLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onInfoContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }

            // Guest or Synced badge
            if (isGuest) {
              Surface(
                shape = RoundedCornerShape(50),
                color = colors.surfaceRaised,
                border = MsAttorneyTheme.cardBorder(),
                modifier = Modifier.testTag("guest_mode_badge")
              ) {
                Text(
                  text = stringResource(R.string.me_guest_device_only),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
              }
            } else {
              Surface(
                shape = RoundedCornerShape(50),
                color = colors.successContainer,
                border = BorderStroke(1.dp, colors.success.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("synced_mode_badge")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = colors.onSuccessContainer,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (lastSyncedEpochMs != null) {
                      stringResource(R.string.me_synced)
                    } else {
                      stringResource(R.string.me_signed_in)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSuccessContainer
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = bio.ifBlank { stringResource(R.string.me_bio_placeholder) },
            fontSize = 14.sp,
            color = if (bio.isBlank()) colors.textSecondary else colors.textPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
          )

          if (interests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              interests.forEach { topic ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = colors.surfaceRaised,
                  border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                  Text(
                    text = ProfileFormValidator.localizedTopicLabel(context, topic),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                  )
                }
              }
            }
          }

          if (FeatureFlags.enableSocialHub) {
            val activeConnected = connectedAccounts.filter { it.isConnected }
            Spacer(modifier = Modifier.height(10.dp))
            if (activeConnected.isNotEmpty()) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                activeConnected.forEach { acc ->
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.surfaceRaised,
                    border = BorderStroke(1.dp, Color(acc.platform.colorHex).copy(alpha = 0.5f)),
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onOpenSocialConnect() }
                  ) {
                    Text(
                      text = "${acc.platform.iconEmoji} ${acc.platform.displayName}",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = colors.textPrimary,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                  }
                }
              }
            } else {
              OutlinedButton(
                onClick = onOpenSocialConnect,
                shape = RoundedCornerShape(10.dp),
                colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                border = MsAttorneyTheme.secondaryOutlinedBorder(),
                modifier = Modifier.heightIn(min = 48.dp)
              ) {
                Text(
                  text = stringResource(R.string.me_connect_socials),
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            maxItemsInEachRow = 2
          ) {
            Button(
              onClick = onOpenEditProfile,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .testTag("me_edit_profile_button"),
              colors = MsAttorneyTheme.primaryButtonColors(),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.edit_profile_title), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = {
                if (onSwitchProfile != null) {
                  onSwitchProfile()
                } else {
                  showSwitchProfileConfirm = true
                }
              },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .accessibleFocusRing(RoundedCornerShape(12.dp))
                .testTag("me_switch_profile_button"),
              colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
              border = MsAttorneyTheme.secondaryOutlinedBorder(),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.me_switch_profile), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          if (isGuest) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onSignInWithGoogle,
              enabled = !isSigningInWithGoogle,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("guest_sync_google_button"),
              colors = MsAttorneyTheme.secondaryButtonColors(),
              shape = RoundedCornerShape(12.dp)
            ) {
              if (isSigningInWithGoogle) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = WarmIvory,
                  strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.onboarding_connecting_google),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold
                )
              } else {
                Icon(
                  imageVector = Icons.Default.CloudUpload,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.me_continue_google_sync),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      // 2. STATS ROW (XP, Streak, and Gems ONLY if enabled)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth()
      ) {
        FlowRow(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceAround,
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.home_xp_pill, userProfile.totalPoints),
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              color = colors.goldTextOnLight
            )
            Text(text = stringResource(R.string.me_total_xp), fontSize = 12.sp, color = colors.textSecondary)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = pluralStringResource(R.plurals.me_streak_days, userProfile.streakDays, userProfile.streakDays),
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              color = colors.goldTextOnLight
            )
            Text(text = stringResource(R.string.me_active_streak), fontSize = 12.sp, color = colors.textSecondary)
          }
          if (FeatureFlags.enableGemShop || FeatureFlags.enableGemLedger) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "${userProfile.gems} 💎",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary
              )
              Text(text = stringResource(R.string.me_study_gems), fontSize = 12.sp, color = colors.textSecondary)
            }
          }
        }
      }

      // 3. LEVEL PROGRESS CARD (Single Source of Truth: LevelCurve)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("me_level_progress_card")
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val isMaxLevel = LevelCurve.isMax(userProfile.totalPoints)
          val currentLevel = LevelCurve.levelFor(userProfile.totalPoints)
          val xpInto = LevelCurve.xpIntoLevel(userProfile.totalPoints)
          val xpSpan = LevelCurve.xpForLevel(userProfile.totalPoints)
          val xpRemaining = LevelCurve.xpToNext(userProfile.totalPoints)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(
                R.string.me_level_and_title,
                currentLevel,
                userProfile.localizedLevelTitle(context)
              ),
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isMaxLevel) {
                stringResource(R.string.me_max_rank_reached)
              } else {
                stringResource(R.string.me_xp_to_next_rank, xpRemaining)
              },
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.goldTextOnLight,
              modifier = Modifier.testTag("me_level_xp_remaining")
            )
          }

          LinearProgressIndicator(
            progress = { LevelCurve.progress(userProfile.totalPoints) },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .testTag("me_level_progress_bar"),
            color = colors.accentGold,
            trackColor = colors.borderSubtle
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = if (isMaxLevel) {
                stringResource(R.string.me_top_rank_xp, userProfile.totalPoints)
              } else {
                stringResource(R.string.me_level_xp_span, xpInto, xpSpan)
              },
              fontSize = 12.sp,
              color = colors.textSecondary
            )
            Text(
              text = stringResource(R.string.me_total_xp_footer, userProfile.totalPoints),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = colors.textSecondary
            )
          }
        }
      }

      // 4. PROGRESS SUMMARY & BADGES
      MeProgressSummaryCard(
        totalAttempted = totalAttempted,
        totalCorrect = totalCorrect,
        dailyActivities = dailyActivities,
        categoryStats = categoryStats,
        mistakes = mistakes,
        questionHistory = questionHistory
      )

      if (FeatureFlags.enableSocialHub) {
        PublicProfileLinkCard(
          publicProfileUrl = publicProfileUrl,
          copiedProfileLink = copiedProfileLink,
          onCopyLink = {
            clipboardManager.setText(AnnotatedString(publicProfileUrl))
            copiedProfileLink = true
          },
          onOpenSocialConnect = onOpenSocialConnect
        )
      }

      // Badges & Achievements
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(
            R.string.me_badges_title,
            achievements.count { it.isUnlocked },
            achievements.size
          ),
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )

        achievements.forEach { badge ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (badge.isUnlocked) colors.surface else colors.surfaceRaised
            ),
            border = MsAttorneyTheme.cardBorder(),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = badge.iconSymbol, fontSize = 26.sp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = badge.title,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (badge.isUnlocked) colors.textPrimary else colors.textSecondary
                )
                Text(
                  text = badge.description,
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
              if (badge.isUnlocked) {
                if (FeatureFlags.enableSocialHub) {
                  IconButton(
                    onClick = {
                      onShareAchievement(
                        badge.title,
                        badge.description,
                        badge.iconSymbol,
                        AppStrings.get(context, R.string.learning_path_xp_reward, badge.points)
                      )
                    },
                    modifier = Modifier.size(48.dp)
                  ) {
                    Icon(
                      Icons.Default.Share,
                      contentDescription = stringResource(R.string.me_share_badge_cd),
                      tint = colors.infoAccent,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                } else {
                  Text(
                    text = stringResource(R.string.learning_path_xp_reward, badge.points),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldTextOnLight
                  )
                }
              } else {
                Icon(
                  Icons.Default.Lock,
                  contentDescription = stringResource(R.string.learning_path_locked_cd),
                  tint = colors.textSecondary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }

      if (FeatureFlags.enableHelpSafety) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .accessibleFocusRing(RoundedCornerShape(16.dp))
            .clickable { onOpenHelpSafety() }
            .testTag("profile_help_safety_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = stringResource(R.string.help_title),
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                Text(
                  text = stringResource(R.string.me_help_safety_sub),
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = stringResource(R.string.me_open_help_safety_cd),
              tint = colors.infoAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // 5. PREFERENCES (Appearance, Language, Learning Mode + Chambers toggle, Notifications if flagged)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("theme_mode_card")
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = colors.infoAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.me_preferences_title),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }

          // Appearance
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (colors.isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = null,
                tint = colors.infoAccent,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column {
                Text(
                  text = stringResource(R.string.me_appearance_title),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                Text(
                  text = currentThemeMode.localizedSummary(context),
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              maxItemsInEachRow = 3
            ) {
              AppThemeMode.entries.forEach { mode ->
                val isSelected = currentThemeMode == mode
                val activeBg = if (colors.isDark) colors.surfaceRaised else DeepNavy
                val activeFg = WarmIvory
                val modeIcon = when (mode) {
                  AppThemeMode.LIGHT -> Icons.Default.LightMode
                  AppThemeMode.DARK -> Icons.Default.DarkMode
                  AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                }
                val modeTag = when (mode) {
                  AppThemeMode.LIGHT -> "theme_mode_light"
                  AppThemeMode.DARK -> "theme_mode_dark"
                  AppThemeMode.SYSTEM -> "theme_mode_system"
                }
                val modeLabel = mode.localizedLabel(context)
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .accessibleFocusRing(RoundedCornerShape(10.dp))
                    .border(
                      width = if (isSelected) 2.dp else 1.dp,
                      color = if (isSelected) colors.border else colors.borderSubtle,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectThemeMode(mode) }
                    .testTag(modeTag),
                  color = if (isSelected) activeBg else colors.surfaceRaised
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                  ) {
                    Icon(
                      imageVector = modeIcon,
                      contentDescription = modeLabel,
                      tint = if (isSelected) activeFg else colors.infoAccent,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text = modeLabel,
                      fontSize = 13.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                      color = if (isSelected) activeFg else colors.textPrimary
                    )
                  }
                }
              }
            }
          }

          HorizontalDivider(color = colors.borderSubtle)

          // Language
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = null,
                tint = colors.infoAccent,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.me_language_title),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              maxItemsInEachRow = 2
            ) {
              AppLanguage.entries.forEach { lang ->
                val isSelected = currentLanguage == lang
                val activeBg = if (colors.isDark) colors.surfaceRaised else DeepNavy
                val activeFg = WarmIvory
                val langTag = if (lang == AppLanguage.HINDI) {
                  "profile_language_hindi"
                } else {
                  "profile_language_english"
                }
                val langLabel = if (lang == AppLanguage.HINDI) {
                  stringResource(R.string.me_lang_hindi)
                } else {
                  stringResource(R.string.me_lang_english)
                }
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .accessibleFocusRing(RoundedCornerShape(10.dp))
                    .border(
                      width = if (isSelected) 2.dp else 1.dp,
                      color = if (isSelected) colors.border else colors.borderSubtle,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { LanguagePreferences.setLanguage(context, lang) }
                    .testTag(langTag),
                  color = if (isSelected) activeBg else colors.surfaceRaised
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = langLabel,
                      fontSize = 13.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                      color = if (isSelected) activeFg else colors.textPrimary
                    )
                  }
                }
              }
            }
          }

          HorizontalDivider(color = colors.borderSubtle)

          // Learning mode (P2) + Show professional track (Chambers)
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = colors.infoAccent,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column {
                Text(
                  text = stringResource(R.string.me_learning_mode_title),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
                Text(
                  text = stringResource(R.string.me_learning_mode_sub),
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
            }

            val roleChoices = listOf(
              OnboardingRole.OTHER to "learning_mode_everyday",
              OnboardingRole.LAW_STUDENT to "learning_mode_law_student",
              OnboardingRole.JUNIOR_ADVOCATE to "learning_mode_junior_advocate"
            )
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              roleChoices.forEach { (roleOption, tag) ->
                val activeRole = selectedRole ?: OnboardingRole.OTHER
                val isSelected = activeRole == roleOption
                Surface(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .accessibleFocusRing(RoundedCornerShape(24.dp))
                    .border(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                      shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { onSelectRole(roleOption) }
                    .testTag(tag),
                  color = if (isSelected) colors.infoContainer else colors.surfaceRaised
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = roleOption.localizedModeChipLabel(context),
                      fontSize = 13.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) colors.onInfoContainer else colors.textPrimary
                    )
                  }
                }
              }
            }

            val chambersSwitchCd = stringResource(R.string.me_chambers_toggle_cd)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(end = 10.dp)
              ) {
                Text(
                  text = stringResource(R.string.me_chambers_toggle_title),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary
                )
                Text(
                  text = if (selectedRole?.isLawRole == true) {
                    stringResource(R.string.me_chambers_auto_enabled, selectedRole.localizedModeChipLabel(context))
                  } else {
                    stringResource(R.string.me_chambers_toggle_sub)
                  },
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
              Switch(
                checked = showChambersTrack,
                onCheckedChange = onToggleShowChambersTrack,
                modifier = Modifier
                  .semantics { contentDescription = chambersSwitchCd }
                  .testTag("toggle_chambers_track"),
                colors = SwitchDefaults.colors(
                  checkedThumbColor = WarmIvory,
                  checkedTrackColor = if (colors.isDark) colors.infoAccent else DeepNavy,
                  uncheckedThumbColor = colors.textSecondary,
                  uncheckedTrackColor = colors.surfaceRaised
                )
              )
            }
          }

          if (FeatureFlags.enableNotifications) {
            HorizontalDivider(color = colors.borderSubtle)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenNotifications() }
                .padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = stringResource(R.string.me_notifications_reminders),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
              )
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.me_open_notifications_cd),
                tint = colors.infoAccent
              )
            }
          }
        }
      }

      // 6. PRIVACY & DATA
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("me_privacy_data_card")
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = colors.infoAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.me_privacy_data_title),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }

          if (isSocialEnabled) {
            Text(
              text = stringResource(R.string.me_profile_visibility, privacySettings.visibility.label),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              ProfileVisibility.entries.forEach { vis ->
                val isSelected = privacySettings.visibility == vis
                val activeBg = if (colors.isDark) colors.surfaceRaised else DeepNavy
                val activeFg = WarmIvory
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, if (isSelected) colors.border else colors.borderSubtle, RoundedCornerShape(8.dp))
                    .clickable { onUpdateVisibility(vis) },
                  color = if (isSelected) activeBg else colors.surfaceRaised
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = vis.label,
                      fontSize = 12.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                      color = if (isSelected) activeFg else colors.textPrimary,
                      modifier = Modifier.padding(vertical = 8.dp),
                      textAlign = TextAlign.Center
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = stringResource(R.string.me_show_online_status), fontSize = 13.sp, color = colors.textPrimary)
              Switch(
                checked = privacySettings.showOnlineStatus,
                onCheckedChange = { onToggleOnline() },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = WarmIvory,
                  checkedTrackColor = if (colors.isDark) colors.infoAccent else DeepNavy,
                  uncheckedThumbColor = colors.textSecondary,
                  uncheckedTrackColor = colors.surfaceRaised
                )
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = stringResource(R.string.me_allow_challenges), fontSize = 13.sp, color = colors.textPrimary)
              Switch(
                checked = privacySettings.allowFriendlyChallenges,
                onCheckedChange = { onToggleAllowChallenges() },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = WarmIvory,
                  checkedTrackColor = if (colors.isDark) colors.infoAccent else DeepNavy,
                  uncheckedThumbColor = colors.textSecondary,
                  uncheckedTrackColor = colors.surfaceRaised
                )
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.avatar_photo_device_only),
              fontSize = 13.sp,
              color = colors.textSecondary
            )
          }

          Button(
            onClick = onOpenTrustCompliance,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("open_trust_compliance_button"),
            colors = MsAttorneyTheme.secondaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.trust_title),
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
          }
        }
      }

      if (isSocialEnabled && blockedPlayers.isNotEmpty()) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.PersonOff, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.me_blocked_players, blockedPlayers.size),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }
            blockedPlayers.forEach { blocked ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "${blocked.avatarEmoji} ${blocked.username} (${blocked.gamerTag})", fontSize = 13.sp, color = colors.textPrimary)
                TextButton(
                  onClick = { onUnblockPlayer(blocked.id) },
                  modifier = Modifier.heightIn(min = 48.dp)
                ) {
                  Text(
                    stringResource(R.string.me_unblock),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                }
              }
            }
          }
        }
      }

      // 7. ACCOUNT (Switch profile, Sign out with confirm dialog, Delete my data)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("me_account_card")
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = stringResource(R.string.edit_profile_account),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )

          OutlinedButton(
            onClick = {
              if (onSwitchProfile != null) {
                onSwitchProfile()
              } else {
                showSwitchProfileConfirm = true
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("account_switch_profile_button"),
            shape = RoundedCornerShape(12.dp),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder()
          ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.me_switch_profile), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
          }

          OutlinedButton(
            onClick = {
              if (isGuest) {
                onSignOut()
              } else {
                showSignOutConfirm = true
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("gamer_profile_signout_button"),
            shape = RoundedCornerShape(12.dp),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder()
          ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isGuest) {
                stringResource(R.string.me_open_signin_screen)
              } else {
                stringResource(R.string.me_sign_out)
              },
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp
            )
          }

          OutlinedButton(
            onClick = { showDeleteDataConfirm = true },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("me_delete_data_button"),
            shape = RoundedCornerShape(12.dp),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f))
          ) {
            Icon(
              imageVector = Icons.Default.DeleteForever,
              contentDescription = null,
              tint = colors.error,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.me_delete_my_data),
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              color = colors.error
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier.align(Alignment.BottomCenter)
    )
  }

  AvatarPhotoFlowHost(
    state = photoFlow,
    ownerUid = ownerUid
  )

  if (showSignOutConfirm) {
    LocalizedAlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      containerColor = colors.surfaceRaised,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(stringResource(R.string.me_signout_dialog_title), fontWeight = FontWeight.Bold) },
      text = {
        Text(
          stringResource(R.string.me_signout_dialog_body),
          fontSize = 14.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSignOutConfirm = false
            onSignOut()
          },
          colors = MsAttorneyTheme.primaryButtonColors(),
          modifier = Modifier.testTag("confirm_signout_button")
        ) {
          Text(stringResource(R.string.me_sign_out), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutConfirm = false }) {
          Text(stringResource(R.string.common_cancel), color = colors.textPrimary)
        }
      }
    )
  }

  if (showSwitchProfileConfirm) {
    LocalizedAlertDialog(
      onDismissRequest = { showSwitchProfileConfirm = false },
      containerColor = colors.surfaceRaised,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(stringResource(R.string.me_switch_dialog_title), fontWeight = FontWeight.Bold) },
      text = {
        Text(
          stringResource(R.string.me_switch_dialog_body),
          fontSize = 14.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSwitchProfileConfirm = false
            onSignOut()
          },
          colors = MsAttorneyTheme.primaryButtonColors(),
          modifier = Modifier.testTag("confirm_switch_profile_button")
        ) {
          Text(stringResource(R.string.common_continue), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSwitchProfileConfirm = false }) {
          Text(stringResource(R.string.common_cancel), color = colors.textPrimary)
        }
      }
    )
  }

  if (showDeleteDataConfirm) {
    LocalizedAlertDialog(
      onDismissRequest = { showDeleteDataConfirm = false },
      containerColor = colors.surfaceRaised,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = colors.error) },
      title = { Text(stringResource(R.string.me_delete_dialog_title), fontWeight = FontWeight.Bold) },
      text = {
        Text(
          stringResource(R.string.me_delete_dialog_body),
          fontSize = 14.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDataConfirm = false
            onDeleteMyData()
          },
          colors = MsAttorneyTheme.secondaryButtonColors(),
          modifier = Modifier.testTag("confirm_delete_data_button")
        ) {
          Text(stringResource(R.string.trust_delete_confirm), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDataConfirm = false }) {
          Text(stringResource(R.string.common_cancel), color = colors.textPrimary)
        }
      }
    )
  }
}

@Composable
private fun MeProgressSummaryCard(
  totalAttempted: Int,
  totalCorrect: Int,
  dailyActivities: List<DailyActivity>,
  categoryStats: Map<LegalCategory, CategoryPerformance>,
  mistakes: List<MistakeItem>,
  questionHistory: List<QuestionHistoryItem>
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val dateLocale = if (LocalAppLanguage.current == AppLanguage.HINDI) {
    Locale.forLanguageTag("hi")
  } else {
    Locale.ENGLISH
  }
  val accuracy = if (totalAttempted > 0) ((totalCorrect.toFloat() / totalAttempted) * 100).toInt() else 0
  val unmasteredCategories = mistakes
    .filter { !it.isMastered }
    .map { it.question.category.localizedTitle(context) }
    .distinct()
  val attemptedCategories = categoryStats.values.filter { it.attempted > 0 }
  val strongestCategory = attemptedCategories.maxByOrNull { it.accuracyPercent }
  val weakestAttempted = attemptedCategories.filter { it.accuracyPercent < 80 }.minByOrNull { it.accuracyPercent }
  val insightText = when {
    attemptedCategories.isEmpty() && unmasteredCategories.isEmpty() ->
      stringResource(R.string.me_insight_empty)
    strongestCategory != null && unmasteredCategories.isNotEmpty() ->
      stringResource(
        R.string.me_insight_strongest_and_mistakes,
        strongestCategory.category.localizedTitle(context),
        strongestCategory.accuracyPercent,
        strongestCategory.attempted,
        unmasteredCategories.joinToString(", ")
      )
    strongestCategory != null && weakestAttempted != null && weakestAttempted.category != strongestCategory.category ->
      stringResource(
        R.string.me_insight_strongest_and_weakest,
        strongestCategory.category.localizedTitle(context),
        strongestCategory.accuracyPercent,
        weakestAttempted.category.localizedTitle(context),
        weakestAttempted.accuracyPercent
      )
    unmasteredCategories.isNotEmpty() ->
      stringResource(R.string.me_insight_mistakes_only, unmasteredCategories.joinToString(", "))
    else ->
      stringResource(
        R.string.me_insight_strong_record,
        strongestCategory?.attempted ?: totalAttempted
      )
  }
  val displayDays = if (dailyActivities.isNotEmpty()) {
    dailyActivities.takeLast(7)
  } else {
    listOf("D-6", "D-5", "D-4", "D-3", "D-2", "Yest", "Today").mapIndexed { idx, lbl ->
      DailyActivity(epochDay = idx.toLong(), dayLabel = lbl, xpEarned = 0, questionsAnswered = 0, habitsCompleted = 0)
    }
  }
  val maxDayXp = displayDays.maxOfOrNull { it.xpEarned }?.coerceAtLeast(20) ?: 20
  val is24Hour = DateFormat.is24HourFormat(context)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    border = MsAttorneyTheme.cardBorder(),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("me_progress_summary_card")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = stringResource(R.string.me_progress_summary_title),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp),
          color = colors.surfaceRaised,
          border = BorderStroke(1.dp, colors.borderSubtle)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(text = stringResource(R.string.me_questions_solved), fontSize = 12.sp, color = colors.textSecondary)
            Text(text = "$totalAttempted", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(text = stringResource(R.string.me_correct_count, totalCorrect), fontSize = 11.sp, color = colors.textSecondary)
          }
        }
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp),
          color = colors.surfaceRaised,
          border = BorderStroke(1.dp, colors.borderSubtle)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(text = stringResource(R.string.me_overall_accuracy), fontSize = 12.sp, color = colors.textSecondary)
            Text(text = "$accuracy%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.infoAccent)
            Text(
              text = stringResource(R.string.me_to_review_count, mistakes.count { !it.isMastered }),
              fontSize = 11.sp,
              color = colors.textSecondary
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.Top) {
        Icon(
          imageVector = Icons.Default.Psychology,
          contentDescription = null,
          tint = colors.infoAccent,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = insightText,
          fontSize = 14.sp,
          lineHeight = 19.sp,
          color = colors.textSecondary
        )
      }

      Column {
        val weekXp = displayDays.sumOf { it.xpEarned }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = stringResource(R.string.me_7day_xp),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
          )
          Text(
            text = stringResource(R.string.home_xp_pill, weekXp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.goldTextOnLight
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom
        ) {
          displayDays.forEachIndexed { idx, day ->
            val isToday = idx == displayDays.lastIndex
            val ratio = if (day.xpEarned > 0) (day.xpEarned.toFloat() / maxDayXp).coerceIn(0.15f, 1f) else 0.08f
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.weight(1f)
            ) {
              Text(text = "${day.xpEarned}", fontSize = 11.sp, color = colors.textSecondary)
              Spacer(modifier = Modifier.height(3.dp))
              Box(
                modifier = Modifier
                  .width(16.dp)
                  .height((48 * ratio).dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(
                    when {
                      day.xpEarned == 0 -> colors.borderSubtle
                      isToday -> colors.accentGold
                      else -> if (colors.isDark) colors.infoAccent else DeepNavy.copy(alpha = 0.85f)
                    }
                  )
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = day.dayLabel.ifBlank { "D${idx + 1}" },
                fontSize = 11.sp,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color = if (isToday) colors.textPrimary else colors.textSecondary
              )
            }
          }
        }
      }

      if (questionHistory.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.me_recent_questions),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
          )
          questionHistory.take(3).forEach { entry ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceRaised)
                .padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.categoryName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                Text(
                  text = "${entry.modeLabel} • ${AppDateTimeFormatter.formatShortDateTime(entry.answeredAtMs, is24Hour, locale = dateLocale)}",
                  fontSize = 11.sp,
                  color = colors.textSecondary
                )
              }
              Text(
                text = if (entry.isCorrect) {
                  stringResource(R.string.me_result_correct)
                } else {
                  stringResource(R.string.me_result_missed)
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.isCorrect) colors.onSuccessContainer else colors.onErrorContainer
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PublicProfileLinkCard(
  publicProfileUrl: String,
  copiedProfileLink: Boolean,
  onCopyLink: () -> Unit,
  onOpenSocialConnect: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
    border = MsAttorneyTheme.cardBorder(),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = stringResource(R.string.me_public_profile_link),
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = WarmIvory
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.QrCode, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = stringResource(R.string.me_qr_ready), fontSize = 11.sp, color = colors.textSecondary)
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = publicProfileUrl, fontSize = 12.sp, color = colors.textSecondary)
      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = onCopyLink,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp),
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, WarmIvory)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (copiedProfileLink) {
              stringResource(R.string.me_copied_check)
            } else {
              stringResource(R.string.me_copy_link)
            },
            color = WarmIvory,
            fontSize = 12.sp
          )
        }

        Button(
          onClick = onOpenSocialConnect,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp),
          colors = MsAttorneyTheme.secondaryButtonColors(),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(text = stringResource(R.string.me_manage_socials), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
