package com.example.ui.components.help

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import com.example.R
import com.example.data.model.HelpSituation
import com.example.data.model.Helpline
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import java.util.Locale

private val DIALABLE_DIGITS_REGEX = Regex("^[0-9]{3,15}$")
private val ISO_DATE_REGEX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$")
private val MONTH_NAMES = arrayOf(
  "Jan", "Feb", "Mar", "Apr", "May", "Jun",
  "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)
private val MONTH_NAMES_HI = arrayOf(
  "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
  "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
)

fun spokenNumber(number: String): String {
  val digits = number.filter { it.isDigit() }
  if (digits.isEmpty()) return number
  return digits.toCharArray().joinToString(" ")
}

/**
 * Converts a YYYY-MM-DD date string into UTC epoch days using pure arithmetic (API 24+ safe).
 */
fun parseIsoEpochDays(isoDate: String): Long? {
  val match = ISO_DATE_REGEX.matchEntire(isoDate.trim()) ?: return null
  val year = match.groupValues[1].toIntOrNull() ?: return null
  val month = match.groupValues[2].toIntOrNull() ?: return null
  val day = match.groupValues[3].toIntOrNull() ?: return null
  if (month !in 1..12 || day !in 1..31) return null

  val y = if (month <= 2) year - 1 else year
  val era = if (y >= 0) y / 400 else (y - 399) / 400
  val yoe = y - era * 400
  val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
  val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
  return (era * 146097 + doe - 719468).toLong()
}

fun currentUtcEpochDays(nowMs: Long = System.currentTimeMillis()): Long =
  Math.floorDiv(nowMs, 86_400_000L)

fun isVerifiedStale(
  verifiedDateIso: String,
  nowEpochDays: Long = currentUtcEpochDays(),
  thresholdDays: Long = 120L
): Boolean {
  val verifiedDays = parseIsoEpochDays(verifiedDateIso) ?: return false
  val ageDays = nowEpochDays - verifiedDays
  return ageDays > thresholdDays
}

fun formatVerifiedDate(
  isoDate: String,
  language: AppLanguage = AppLanguage.ENGLISH
): String {
  val match = ISO_DATE_REGEX.matchEntire(isoDate.trim()) ?: return isoDate
  val year = match.groupValues[1]
  val month = match.groupValues[2].toIntOrNull() ?: return isoDate
  val day = match.groupValues[3].toIntOrNull() ?: return isoDate
  val names = if (language == AppLanguage.HINDI) MONTH_NAMES_HI else MONTH_NAMES
  val monthLabel = names.getOrNull(month - 1) ?: return isoDate
  return "$day $monthLabel $year"
}

fun filterHelplines(
  helplines: List<Helpline>,
  query: String,
  situationId: String?,
  situations: List<HelpSituation>
): List<Helpline> {
  val baseList = if (situationId != null) {
    val situation = situations.firstOrNull { it.id == situationId }
    if (situation != null) {
      situation.helplineIds.mapNotNull { id -> helplines.firstOrNull { it.id == id } }
    } else {
      helplines.sortedBy { it.sortOrder }
    }
  } else {
    helplines.sortedBy { it.sortOrder }
  }

  val normalizedQuery = query.trim().lowercase(Locale.ROOT)
  if (normalizedQuery.isEmpty()) return baseList

  return baseList.filter { helpline ->
    helpline.name.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.nameHi.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.number.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      (helpline.altNumber?.lowercase(Locale.ROOT)?.contains(normalizedQuery) == true) ||
      helpline.category.title.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.category.titleHi.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.category.group.title.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.category.group.titleHi.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.whenToCall.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.whenToCallHi.lowercase(Locale.ROOT).contains(normalizedQuery) ||
      helpline.keywords.any { kw -> kw.lowercase(Locale.ROOT).contains(normalizedQuery) }
  }
}

class ActionDebouncer(private val windowMs: Long = 500L) {
  private var lastAllowedAtMs: Long? = null

  fun allow(nowMs: Long = SystemClock.uptimeMillis()): Boolean {
    val prev = lastAllowedAtMs
    if (prev == null || (nowMs - prev) >= windowMs) {
      lastAllowedAtMs = nowMs
      return true
    }
    return false
  }
}

object DialHelper {

  const val DIAL_FALLBACK_MESSAGE = "Number copied. Open your phone app and paste it."

  fun sanitizeDialNumber(raw: String): String? {
    val cleaned = raw.trim().replace("-", "").replace(" ", "")
    return cleaned.takeIf { DIALABLE_DIGITS_REGEX.matches(it) }
  }

  fun buildDialIntent(rawNumber: String): Intent? {
    val digits = sanitizeDialNumber(rawNumber) ?: return null
    return Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
  }

  fun openDialerOrCopy(
    context: Context,
    rawNumber: String,
    clipboardCopy: (String) -> Unit,
    onFallbackMessage: (String) -> Unit,
    hasTelephonyOverride: Boolean? = null
  ): Boolean {
    val fallbackMsg = runCatching { AppStrings.get(context, R.string.help_dial_fallback_copied) }
      .getOrDefault(DIAL_FALLBACK_MESSAGE)
    val intent = buildDialIntent(rawNumber) ?: run {
      clipboardCopy(rawNumber)
      onFallbackMessage(fallbackMsg)
      return false
    }
    val hasTelephony = hasTelephonyOverride
      ?: runCatching { context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) }.getOrDefault(false)
    val canResolve = runCatching { intent.resolveActivity(context.packageManager) != null }.getOrDefault(false)

    if (hasTelephony && canResolve) {
      val launched = runCatching { context.startActivity(intent) }.isSuccess
      if (launched) return true
    }

    clipboardCopy(rawNumber)
    onFallbackMessage(fallbackMsg)
    return false
  }
}
