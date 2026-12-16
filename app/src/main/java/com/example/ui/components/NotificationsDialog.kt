package com.example.ui.components

import android.Manifest
import android.os.Build
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppDateTimeFormatter
import com.example.data.model.AppNotification
import com.example.data.model.NotificationPreferences
import com.example.notifications.ReminderNotificationManager
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing
import java.util.Calendar
import java.util.Locale

@Composable
fun NotificationsDialog(
  isVisible: Boolean,
  notifications: List<AppNotification>,
  preferences: NotificationPreferences,
  onDismiss: () -> Unit,
  onMarkAsRead: (id: String) -> Unit,
  onMarkAllRead: () -> Unit,
  onClearAll: () -> Unit,
  onUpdatePref: (key: String, enabled: Boolean) -> Unit
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val locale = if (currentLanguage == AppLanguage.HINDI) Locale.forLanguageTag("hi") else Locale.ENGLISH
  val is24Hour = DateFormat.is24HourFormat(context)
  val formattedReminderTime = remember(preferences.reminderHour, preferences.reminderMinute, is24Hour, locale) {
    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, preferences.reminderHour)
      set(Calendar.MINUTE, preferences.reminderMinute)
      set(Calendar.SECOND, 0)
    }
    AppDateTimeFormatter.formatTimeOnly(cal.timeInMillis, is24Hour = is24Hour, locale = locale)
  }
  var showSettingsTab by remember { mutableStateOf(false) }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      ReminderNotificationManager.scheduleDailyStudyReminder(
        context = context,
        hourOfDay = preferences.reminderHour,
        minute = preferences.reminderMinute
      )
      onUpdatePref("dailyReminderEnabled", true)
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.notif_scheduled_toast, formattedReminderTime),
        Toast.LENGTH_SHORT
      ).show()
    } else {
      onUpdatePref("dailyReminderEnabled", false)
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.notif_permission_declined_toast),
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("notifications_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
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
            Icon(Icons.Default.Notifications, contentDescription = null, tint = colors.infoAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (showSettingsTab) {
                stringResource(R.string.notif_dialog_prefs_title)
              } else {
                stringResource(R.string.notif_dialog_title, notifications.count { !it.isRead })
              },
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val activeBg = if (colors.isDark) colors.infoAccent else DeepNavy
          val activeFg = if (colors.isDark) DeepNavy else WarmIvory
          Surface(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
              .clickable { showSettingsTab = false },
            color = if (!showSettingsTab) activeBg else colors.surface,
            border = BorderStroke(
              width = 1.dp,
              color = if (!showSettingsTab) activeBg else colors.borderSubtle
            ),
            shape = RoundedCornerShape(8.dp)
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
              Text(
                text = stringResource(R.string.notif_tab_inbox),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (!showSettingsTab) activeFg else colors.textPrimary,
                textAlign = TextAlign.Center
              )
            }
          }

          Surface(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
              .clickable { showSettingsTab = true },
            color = if (showSettingsTab) activeBg else colors.surface,
            border = BorderStroke(
              width = 1.dp,
              color = if (showSettingsTab) activeBg else colors.borderSubtle
            ),
            shape = RoundedCornerShape(8.dp)
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
              Text(
                text = stringResource(R.string.notif_tab_prefs),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (showSettingsTab) activeFg else colors.textPrimary,
                textAlign = TextAlign.Center
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showSettingsTab) {
          Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            PrefToggleItem(
              title = stringResource(R.string.notif_daily_reminder_title, formattedReminderTime),
              subtitle = stringResource(R.string.notif_daily_reminder_sub),
              checked = preferences.dailyReminderEnabled,
              onCheckedChange = { enable ->
                if (enable) {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !ReminderNotificationManager.hasNotificationPermission(context)
                  ) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  } else {
                    ReminderNotificationManager.scheduleDailyStudyReminder(
                      context = context,
                      hourOfDay = preferences.reminderHour,
                      minute = preferences.reminderMinute
                    )
                    onUpdatePref("dailyReminderEnabled", true)
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.notif_scheduled_toast, formattedReminderTime),
                      Toast.LENGTH_SHORT
                    ).show()
                  }
                } else {
                  ReminderNotificationManager.cancelDailyStudyReminder(context)
                  onUpdatePref("dailyReminderEnabled", false)
                }
              }
            )
            PrefToggleItem(
              title = stringResource(R.string.notif_friend_requests_title),
              subtitle = stringResource(R.string.notif_friend_requests_sub),
              checked = preferences.friendRequests,
              onCheckedChange = { onUpdatePref("friendRequests", it) }
            )
            PrefToggleItem(
              title = stringResource(R.string.notif_challenges_title),
              subtitle = stringResource(R.string.notif_challenges_sub),
              checked = preferences.challengeInvites,
              onCheckedChange = { onUpdatePref("challengeInvites", it) }
            )
            PrefToggleItem(
              title = stringResource(R.string.notif_feed_title),
              subtitle = stringResource(R.string.notif_feed_sub),
              checked = preferences.feedInteractions,
              onCheckedChange = { onUpdatePref("feedInteractions", it) }
            )
            PrefToggleItem(
              title = stringResource(R.string.notif_league_title),
              subtitle = stringResource(R.string.notif_league_sub),
              checked = preferences.weeklyLeagueResults,
              onCheckedChange = { onUpdatePref("weeklyLeagueResults", it) }
            )
          }
        } else {
          if (notifications.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = stringResource(R.string.notif_empty_inbox),
                  fontSize = 12.sp,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center
                )
              }
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              TextButton(
                onClick = onMarkAllRead,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textPrimary)
              ) {
                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.notif_mark_all_read), fontSize = 11.sp)
              }
              TextButton(
                onClick = onClearAll,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary)
              ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.notif_clear_all), fontSize = 11.sp)
              }
            }

            LazyColumn(
              modifier = Modifier.height(280.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              items(notifications) { notif ->
                Card(
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = if (notif.isRead) colors.surface else colors.infoContainer
                  ),
                  border = BorderStroke(
                    width = 1.dp,
                    color = if (notif.isRead) colors.borderSubtle else colors.infoAccent
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
                    .clickable { onMarkAsRead(notif.id) }
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                  ) {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceRaised),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(text = notif.type.icon, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                      ) {
                        Text(
                          text = notif.title,
                          fontSize = 12.sp,
                          fontWeight = if (notif.isRead) FontWeight.SemiBold else FontWeight.Bold,
                          color = colors.textPrimary,
                          modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = notif.timestamp,
                          fontSize = 10.sp,
                          color = colors.textSecondary
                        )
                      }
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(
                        text = notif.message,
                        fontSize = 11.sp,
                        color = colors.textPrimary
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PrefToggleItem(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
      Text(text = subtitle, fontSize = 10.sp, color = colors.textSecondary)
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = if (colors.isDark) DeepNavy else WarmIvory,
        checkedTrackColor = if (colors.isDark) colors.infoAccent else DeepNavy,
        uncheckedThumbColor = colors.textSecondary,
        uncheckedTrackColor = colors.surface,
        uncheckedBorderColor = colors.border
      )
    )
  }
}
