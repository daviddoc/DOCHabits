package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val PATTERN_KEY = "yyyy-MM-dd"

    fun todayKey(): String = formatDateKey(Calendar.getInstance())

    fun formatDateKey(calendar: Calendar): String {
        val sdf = SimpleDateFormat(PATTERN_KEY, Locale.US)
        return sdf.format(calendar.time)
    }

    fun formatDateKey(millis: Long): String {
        val sdf = SimpleDateFormat(PATTERN_KEY, Locale.US)
        return sdf.format(Date(millis))
    }

    fun parseDateKey(dateKey: String): Calendar {
        val cal = Calendar.getInstance()
        val parts = dateKey.split("-")
        if (parts.size == 3) {
            val year = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val month = (parts[1].toIntOrNull() ?: 1) - 1
            val day = parts[2].toIntOrNull() ?: 1
            cal.set(year, month, day, 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }

    fun offsetDaysFromToday(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return formatDateKey(cal)
    }

    /** Returns 0 = Monday .. 6 = Sunday for bitmask checks. */
    fun dayOfWeekIndex(dateKey: String): Int {
        val cal = parseDateKey(dateKey)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun isHabitScheduledOn(daysMask: Int, dateKey: String): Boolean {
        val bit = 1 shl dayOfWeekIndex(dateKey)
        return (daysMask and bit) != 0
    }

    fun formatDisplayShort(dateKey: String): String {
        val cal = parseDateKey(dateKey)
        val sdf = SimpleDateFormat("d MMM", Locale("es", "ES"))
        return sdf.format(cal.time)
    }

    fun formatDisplayFull(dateKey: String): String {
        val cal = parseDateKey(dateKey)
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
        return sdf.format(cal.time).replaceFirstChar { it.uppercase() }
    }

    fun dayNumber(dateKey: String): Int = parseDateKey(dateKey).get(Calendar.DAY_OF_MONTH)

    val dayLabelsShort: List<String> = listOf("L", "M", "X", "J", "V", "S", "D")
}
