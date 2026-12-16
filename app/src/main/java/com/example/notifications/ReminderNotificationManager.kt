package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.theme.AppStrings
import java.util.Calendar

object ReminderNotificationManager {

  const val CHANNEL_REMINDERS = "legal_reminders"
  const val CHANNEL_SOCIAL = "social_duels"
  private const val REMINDER_REQUEST_CODE = 4001

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val reminderChannel = NotificationChannel(
        CHANNEL_REMINDERS,
        AppStrings.get(context, R.string.notif_channel_name),
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = AppStrings.get(context, R.string.notif_channel_desc)
      }
      val socialChannel = NotificationChannel(
        CHANNEL_SOCIAL,
        AppStrings.get(context, R.string.social_channel_name),
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = AppStrings.get(context, R.string.social_channel_desc)
      }
      manager.createNotificationChannel(reminderChannel)
      manager.createNotificationChannel(socialChannel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun showLocalNotification(
    context: Context,
    channelId: String,
    notificationId: Int,
    title: String,
    message: String
  ) {
    ensureChannels(context)
    if (!hasNotificationPermission(context)) return

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      notificationId,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    try {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
      ) {
        NotificationManagerCompat.from(context).notify(notificationId, notification)
      }
    } catch (_: SecurityException) {
      // Ignored if notification permission was revoked concurrently
    }
  }

  fun scheduleDailyStudyReminder(context: Context, hourOfDay: Int = 20, minute: Int = 0) {
    ensureChannels(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      putExtra("is_scheduled", true)
    }
    val pending = PendingIntent.getBroadcast(
      context,
      REMINDER_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
      set(Calendar.MINUTE, minute.coerceIn(0, 59))
      set(Calendar.SECOND, 0)
      if (timeInMillis <= System.currentTimeMillis()) {
        add(Calendar.DAY_OF_YEAR, 1)
      }
    }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      cal.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pending
    )
  }

  fun cancelDailyStudyReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, ReminderReceiver::class.java)
    val pending = PendingIntent.getBroadcast(
      context,
      REMINDER_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    if (pending != null) {
      alarmManager.cancel(pending)
    }
  }
}

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val isScheduled = intent.getBooleanExtra("is_scheduled", false)
    val defaultTitleRes = if (isScheduled) R.string.notif_reminder_scheduled_title else R.string.notif_reminder_default_title
    val defaultBodyRes = if (isScheduled) R.string.notif_reminder_scheduled_body else R.string.notif_reminder_default_body
    val title = intent.getStringExtra("title") ?: AppStrings.get(context, defaultTitleRes)
    val message = intent.getStringExtra("message") ?: AppStrings.get(context, defaultBodyRes)
    ReminderNotificationManager.showLocalNotification(
      context = context,
      channelId = ReminderNotificationManager.CHANNEL_REMINDERS,
      notificationId = 9001,
      title = title,
      message = message
    )
  }
}
