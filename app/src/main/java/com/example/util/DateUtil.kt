package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Timezone-safe calendar day utilities compatible with API 24+.
 * Represents dates as UTC-normalized epoch days corresponding to the user's local calendar date
 * (year, month, dayOfMonth), preventing DST drift or timezone offset bugs.
 */
object DateUtil {

    data class Ymd(val year: Int, val month: Int, val day: Int) // month: 1..12, day: 1..31

    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return ymdToEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun ymdToEpochDay(year: Int, month: Int, day: Int): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
        return Math.floorDiv(utc.timeInMillis, MILLIS_PER_DAY)
    }

    fun epochDayToYmd(epochDay: Long): Ymd {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
        }
        return Ymd(
            year = utc.get(Calendar.YEAR),
            month = utc.get(Calendar.MONTH) + 1,
            day = utc.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Returns ISO day of week: 1 = Monday .. 7 = Sunday.
     */
    fun dayOfWeekIso(epochDay: Long): Int {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
        }
        return when (utc.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, 1, 12, 0, 0)
        }
        return utc.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val total = year * 12 + (month - 1) + deltaMonths
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        return newYear to newMonth
    }

    /**
     * Builds a 42-cell (6-week) calendar grid for the given month.
     * Null entries represent padding cells outside the target month.
     */
    fun buildMonthGrid(year: Int, month: Int, weekStartsOnMonday: Boolean): List<Long?> {
        val firstDayEpoch = ymdToEpochDay(year, month, 1)
        val firstDowIso = dayOfWeekIso(firstDayEpoch) // 1=Mon..7=Sun
        val leadingBlanks = if (weekStartsOnMonday) {
            firstDowIso - 1
        } else {
            firstDowIso % 7 // Sun(7)->0, Mon(1)->1 .. Sat(6)->6
        }
        val count = daysInMonth(year, month)
        val result = ArrayList<Long?>(42)
        repeat(leadingBlanks) { result.add(null) }
        for (d in 1..count) {
            result.add(ymdToEpochDay(year, month, d))
        }
        while (result.size % 7 != 0) {
            result.add(null)
        }
        return result
    }

    fun weekDayLabels(weekStartsOnMonday: Boolean): List<String> =
        if (weekStartsOnMonday) listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun weekDaySingleLabels(weekStartsOnMonday: Boolean): List<String> =
        if (weekStartsOnMonday) listOf("M", "T", "W", "T", "F", "S", "S")
        else listOf("S", "M", "T", "W", "T", "F", "S")

    fun shortDayName(epochDay: Long): String {
        return when (dayOfWeekIso(epochDay)) {
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            else -> "Sun"
        }
    }

    fun formatFullDate(epochDay: Long): String {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
        }
        val fmt = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(utc.time)
    }

    fun formatShortMonthDay(epochDay: Long): String {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
        }
        val fmt = SimpleDateFormat("MMM d", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(utc.time)
    }

    fun formatIsoDate(epochDay: Long): String {
        val ymd = epochDayToYmd(epochDay)
        return String.format(Locale.US, "%04d-%02d-%02d", ymd.year, ymd.month, ymd.day)
    }

    fun formatMonthYear(year: Int, month: Int): String {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, 1, 12, 0, 0)
        }
        val fmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(utc.time)
    }

    fun formatTime(hour: Int, minute: Int): String {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, period)
    }

    fun timeOfDayGreeting(hour: Int = currentHourOfDay()): String = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }

    private val motivationalQuotes = listOf(
        "Small rituals repeated daily build extraordinary lives.",
        "Consistency is quiet magic — show up for yourself today.",
        "Every check-in is a vote for the person you're becoming.",
        "Flow comes from rhythm, not perfection.",
        "Protect your momentum — one mindful step at a time.",
        "Discipline feels effortless when your habits feel beautiful.",
        "Win the morning, steady the day, rest with pride."
    )

    fun motivationalMessageForDay(epochDay: Long): String {
        val idx = (abs(epochDay) % motivationalQuotes.size).toInt()
        return motivationalQuotes[idx]
    }
}
