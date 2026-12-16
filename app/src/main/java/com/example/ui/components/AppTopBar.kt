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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing

@Composable
fun AppTopBar(
  userProfile: UserProfile,
  onProfileClick: () -> Unit,
  onStreakClick: () -> Unit = {},
  onGemShopClick: () -> Unit = {},
  onHeartsClick: () -> Unit = {},
  onTrustShieldClick: () -> Unit = {},
  onNotificationsClick: () -> Unit = {},
  onAiChatClick: () -> Unit = {},
  onToggleThemeClick: (() -> Unit)? = null,
  onToggleLanguageClick: (() -> Unit)? = null,
  unreadNotificationsCount: Int = 0
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current

  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = colors.navContainer,
    tonalElevation = 0.dp,
    shadowElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // App Branding / Justice Emblem
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .clickable { onProfileClick() }
            .padding(end = 6.dp)
            .testTag("app_brand_header")
        ) {
          UserAvatar(
            profile = userProfile,
            size = 32.dp,
            showRing = true,
            modifier = Modifier.testTag("top_bar_brand_avatar")
          )

          Spacer(modifier = Modifier.width(8.dp))

          Column {
            Text(
              text = stringResource(R.string.app_name),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = WarmIvory
              )
            )
            Text(
              text = if (FeatureFlags.enableLeaderboard) {
                userProfile.currentLeague
              } else {
                stringResource(R.string.top_bar_level_xp, userProfile.level, userProfile.totalPoints)
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (FeatureFlags.enableLeaderboard) WarmIvoryMuted else GoldOnDark
              )
            )
          }
        }

        // Non-button Status Chips (Streak, Gems, Hearts) + Nav Action Icons
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          // 1. Streak Chip (Gold on Navy Pill)
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.streakChipBg,
            border = BorderStroke(0.75.dp, colors.streakChipBorder.copy(alpha = 0.45f)),
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .clickable { onStreakClick() }
              .testTag("top_bar_streak_chip")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = stringResource(R.string.top_bar_streak_cd),
                tint = GoldOnDark,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "${userProfile.streakDays}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
              )
            }
          }

          // 2. Gems Chip
          if (FeatureFlags.enableGemShop) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = colors.streakChipBg,
              border = BorderStroke(0.75.dp, colors.borderSubtle),
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { onGemShopClick() }
                .testTag("top_bar_gems_chip")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("💎", fontSize = 11.sp)
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "${userProfile.gems}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
              }
            }
          }

          // 3. Hearts Chip
          if (FeatureFlags.enableHeartsLimit) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = colors.streakChipBg,
              border = BorderStroke(0.75.dp, colors.borderSubtle),
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { onHeartsClick() }
                .testTag("top_bar_hearts_chip")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Favorite,
                  contentDescription = stringResource(R.string.top_bar_hearts_cd),
                  tint = WarmIvory,
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "${userProfile.hearts}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
              }
            }
          }

          // Ms. Attorney AI Companion Button
          if (FeatureFlags.enableAiTopBarButton) {
            IconButton(
              onClick = onAiChatClick,
              modifier = Modifier
                .size(30.dp)
                .testTag("top_bar_ai_chat_button")
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = stringResource(R.string.top_bar_ai_cd),
                tint = WarmIvory,
                modifier = Modifier.size(20.dp)
              )
            }
          }

          // Notifications Button
          if (FeatureFlags.enableNotifications) {
            IconButton(
              onClick = onNotificationsClick,
              modifier = Modifier
                .size(30.dp)
                .testTag("top_bar_notifications_button")
            ) {
              if (unreadNotificationsCount > 0) {
                BadgedBox(
                  badge = {
                    Badge(containerColor = colors.navIndicator, contentColor = WarmIvory) {
                      Text(text = "$unreadNotificationsCount")
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = stringResource(R.string.top_bar_notifications_cd),
                    tint = WarmIvoryMuted,
                    modifier = Modifier.size(20.dp)
                  )
                }
              } else {
                Icon(
                  imageVector = Icons.Default.Notifications,
                  contentDescription = stringResource(R.string.top_bar_notifications_cd),
                  tint = WarmIvoryMuted,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }

          // Trust & Compliance Shield Button
          if (FeatureFlags.enableFriends || FeatureFlags.enableSocialHub) {
            IconButton(
              onClick = onTrustShieldClick,
              modifier = Modifier
                .size(30.dp)
                .testTag("top_bar_trust_button")
            ) {
              Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = stringResource(R.string.top_bar_trust_cd),
                tint = WarmIvory,
                modifier = Modifier.size(20.dp)
              )
            }
          }

          // Quick Language Toggle Icon (English <-> Hindi)
          val langToggleContentDesc = if (currentLanguage == AppLanguage.HINDI) {
            stringResource(R.string.top_bar_switch_to_english)
          } else {
            stringResource(R.string.top_bar_switch_to_hindi)
          }
          IconButton(
            onClick = {
              if (onToggleLanguageClick != null) {
                onToggleLanguageClick()
              } else {
                LanguagePreferences.toggleLanguage(context)
              }
            },
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .semantics { contentDescription = langToggleContentDesc }
              .testTag("top_bar_language_toggle_button")
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(colors.streakChipBg)
                .border(0.75.dp, colors.borderSubtle, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Translate,
                  contentDescription = null,
                  tint = GoldOnDark,
                  modifier = Modifier.size(13.dp)
                )
                Text(
                  text = if (currentLanguage == AppLanguage.HINDI) {
                    stringResource(R.string.top_bar_lang_code_hi)
                  } else {
                    stringResource(R.string.top_bar_lang_code_en)
                  },
                  fontSize = 8.sp,
                  fontWeight = FontWeight.ExtraBold,
                  lineHeight = 9.sp,
                  color = WarmIvory
                )
              }
            }
          }

          // Day / Night Theme Toggle Icon (Moon to enter Dark Mode, Sun to enter Light Mode)
          IconButton(
            onClick = {
              if (onToggleThemeClick != null) {
                onToggleThemeClick()
              } else {
                ThemePreferences.toggleDayNight(context, colors.isDark)
              }
            },
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .testTag("top_bar_theme_toggle_button")
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colors.streakChipBg)
                .border(0.75.dp, colors.borderSubtle, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (colors.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (colors.isDark) {
                  stringResource(R.string.top_bar_switch_to_light)
                } else {
                  stringResource(R.string.top_bar_switch_to_dark)
                },
                tint = WarmIvory,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          // Profile Avatar Button
          IconButton(
            onClick = onProfileClick,
            modifier = Modifier
              .size(48.dp)
              .testTag("top_bar_profile_button")
          ) {
            Icon(
              imageVector = Icons.Default.AccountCircle,
              contentDescription = stringResource(R.string.top_bar_profile_cd),
              tint = WarmIvory,
              modifier = Modifier.size(26.dp)
            )
          }
        }
      }
    }
  }
}
