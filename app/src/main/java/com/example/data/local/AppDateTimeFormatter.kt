package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Thread-safe, timezone-aware date and time formatter for Ms. Attorney.
 * Resolves the device's current TimeZone, Locale, and 12h/24h preference on each call
 * so UI labels never remain stale after timezone or midnight transitions.
 */
object AppDateTimeFormatter {

  fun currentEpochDay(
    nowMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
  ): Long {
    val offsetMs = timeZone.getOffset(nowMs)
    return Math.floorDiv(nowMs + offsetMs, TimeUnit.DAYS.toMillis(1))
  }

  fun formatDayAbbrev(epochDay: Long, locale: Locale = Locale.getDefault()): String {
    val utcMs = TimeUnit.DAYS.toMillis(epochDay)
    val sdf = SimpleDateFormat("EEE", locale).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(utcMs))
  }

  fun formatLiveDateTime(
    epochMs: Long,
    is24Hour: Boolean = false,
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault()
  ): String {
    val pattern = if (is24Hour) "EEE, MMM d, yyyy • HH:mm" else "EEE, MMM d, yyyy • h:mm a"
    val sdf = SimpleDateFormat(pattern, locale).apply {
      this.timeZone = timeZone
    }
    return sdf.format(Date(epochMs))
  }

  fun formatShortDateTime(
    epochMs: Long,
    is24Hour: Boolean = false,
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault()
  ): String {
    val pattern = if (is24Hour) "MMM d, HH:mm" else "MMM d, h:mm a"
    val sdf = SimpleDateFormat(pattern, locale).apply {
      this.timeZone = timeZone
    }
    return sdf.format(Date(epochMs))
  }

  fun formatTimeOnly(
    epochMs: Long,
    is24Hour: Boolean = false,
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault()
  ): String {
    val pattern = if (is24Hour) "HH:mm" else "h:mm a"
    val sdf = SimpleDateFormat(pattern, locale).apply {
      this.timeZone = timeZone
    }
    return sdf.format(Date(epochMs))
  }
}
