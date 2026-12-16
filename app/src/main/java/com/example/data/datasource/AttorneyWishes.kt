package com.example.data.datasource

import android.content.Context
import com.example.R
import com.example.data.local.AppDateTimeFormatter
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LanguagePreferences
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class AttorneyGreeting(
  val greetingTitle: String,
  val dayWish: String,
  val attorneyQuote: String,
  val moodEmoji: String,
  val formattedDateTime: String = ""
)

object AttorneyWishes {

  fun getGreetingForNow(
    context: Context,
    advocateName: String,
    nowMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    is24Hour: Boolean = false
  ): AttorneyGreeting {
    val calendar = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMs
    }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

    val greetingRes = when (hour) {
      in 5..11 -> R.string.wishes_greeting_morning
      in 12..16 -> R.string.wishes_greeting_afternoon
      in 17..21 -> R.string.wishes_greeting_evening
      else -> R.string.wishes_greeting_night
    }
    val timeGreeting = AppStrings.get(context, greetingRes, advocateName)

    val dayRes = when (dayOfWeek) {
      Calendar.MONDAY -> R.string.wishes_day_mon
      Calendar.TUESDAY -> R.string.wishes_day_tue
      Calendar.WEDNESDAY -> R.string.wishes_day_wed
      Calendar.THURSDAY -> R.string.wishes_day_thu
      Calendar.FRIDAY -> R.string.wishes_day_fri
      Calendar.SATURDAY -> R.string.wishes_day_sat
      Calendar.SUNDAY -> R.string.wishes_day_sun
      else -> R.string.wishes_day_default
    }
    val dayWish = AppStrings.get(context, dayRes)

    val quoteRes = when ((dayOfWeek + hour) % 5) {
      0 -> R.string.wishes_quote_0
      1 -> R.string.wishes_quote_1
      2 -> R.string.wishes_quote_2
      3 -> R.string.wishes_quote_3
      else -> R.string.wishes_quote_4
    }
    val quote = AppStrings.get(context, quoteRes)

    val emoji = when (hour) {
      in 5..11 -> "☀️"
      in 12..16 -> "⚖️"
      in 17..21 -> "✨"
      else -> "🌙"
    }

    val locale = if (LanguagePreferences.readLanguage(context) == AppLanguage.HINDI) {
      Locale.forLanguageTag("hi")
    } else {
      Locale.ENGLISH
    }
    val dateTimeText = AppDateTimeFormatter.formatLiveDateTime(
      epochMs = nowMs,
      is24Hour = is24Hour,
      timeZone = timeZone,
      locale = locale
    )

    return AttorneyGreeting(
      greetingTitle = timeGreeting,
      dayWish = dayWish,
      attorneyQuote = quote,
      moodEmoji = emoji,
      formattedDateTime = dateTimeText
    )
  }

  fun getGreetingForNow(
    advocateName: String,
    nowMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    is24Hour: Boolean = false
  ): AttorneyGreeting {
    val calendar = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMs
    }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

    val timeGreeting = when (hour) {
      in 5..11 -> "Good Morning, $advocateName!"
      in 12..16 -> "Good Afternoon, $advocateName!"
      in 17..21 -> "Good Evening, $advocateName!"
      else -> "Good Night, $advocateName!"
    }

    val dayWish = when (dayOfWeek) {
      Calendar.MONDAY -> "Happy Monday! New week, fresh cause lists, and new legal frontiers to conquer."
      Calendar.TUESDAY -> "Terrific Tuesday! Your courtroom preparation and dedication are laying the foundation for victory."
      Calendar.WEDNESDAY -> "Wonderful Wednesday! Mid-week momentum is high — keep your statutory citations sharp!"
      Calendar.THURSDAY -> "Thoughtful Thursday! Every case study and statute mastered today sharpens your advocacy for life."
      Calendar.FRIDAY -> "Fabulous Friday! Closing arguments for the week — finish strong with unwavering confidence."
      Calendar.SATURDAY -> "Super Saturday! Perfect day for relaxed legal deep-dives and mindful habit building."
      Calendar.SUNDAY -> "Serene Sunday! Recharge, reflect, and strategically outline next week's legal goals."
      else -> "Welcome to Ms. Attorney! Ready to elevate your legal mind today?"
    }

    val quote = when ((dayOfWeek + hour) % 5) {
      0 -> "“Justice is the constant and perpetual will to allot to every person his due.” — Ulpian"
      1 -> "“In questions of power, let no more be heard of confidence in man, but bind him down from mischief by the chains of the Constitution.” — Thomas Jefferson"
      2 -> "“The life of the law has not been logic; it has been experience.” — Oliver Wendell Holmes Jr."
      3 -> "“An advocate's duty is not merely to win a case, but to assist the court in arriving at truth and justice.”"
      else -> "“Consistency in study turns a novice student into a formidable Senior Advocate.” — Ms. Attorney"
    }

    val emoji = when (hour) {
      in 5..11 -> "☀️"
      in 12..16 -> "⚖️"
      in 17..21 -> "✨"
      else -> "🌙"
    }

    val dateTimeText = AppDateTimeFormatter.formatLiveDateTime(
      epochMs = nowMs,
      is24Hour = is24Hour,
      timeZone = timeZone
    )

    return AttorneyGreeting(
      greetingTitle = timeGreeting,
      dayWish = dayWish,
      attorneyQuote = quote,
      moodEmoji = emoji,
      formattedDateTime = dateTimeText
    )
  }
}
