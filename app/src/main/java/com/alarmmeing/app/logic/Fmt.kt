package com.alarmmeing.app.logic

import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppSettings
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object Fmt {
    fun time(hour: Int, minute: Int, h24: Boolean): String =
        if (h24) "%02d:%02d".format(hour, minute)
        else "${(hour % 12).let { if (it == 0) 12 else it }}:${"%02d".format(minute)} ${if (hour < 12) "AM" else "PM"}"

    fun time(minuteOfDay: Int, h24: Boolean) = time(minuteOfDay / 60, minuteOfDay % 60, h24)

    fun time(millis: Long, h24: Boolean): String {
        val t = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        return time(t.hour, t.minute, h24)
    }

    fun dayLabel(millis: Long): String {
        val d = Planner.dateOf(millis)
        val today = LocalDate.now()
        return when (d) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> d.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        }
    }

    fun dayTime(millis: Long, h24: Boolean): String = "${dayLabel(millis)} ${time(millis, h24)}"

    fun date(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
    fun shortDate(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("EEE, MMM d"))

    fun duration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "$m min"
            m == 0 -> "$h hr"
            else -> "$h hr $m min"
        }
    }

    fun dayShort(d: DayOfWeek): String = d.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    fun dayLetter(d: DayOfWeek): String = d.getDisplayName(TextStyle.NARROW, Locale.getDefault())

    fun weekOrder(s: AppSettings): List<DayOfWeek> = (0..6).map { s.weekStart.plus(it.toLong()) }

    private val weekdays = setOf(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    )
    private val weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

    fun daysSummary(a: Alarm, s: AppSettings): String {
        a.date?.let { return date(it) }
        val days = a.days
        if (days.isEmpty()) return "No days picked"
        if (days.size == 7) return "Every day"
        if (days == weekdays) return "Weekdays"
        if (days == weekend) return "Weekends"
        val order = weekOrder(s)
        val idx = order.indices.filter { order[it] in days }
        val parts = mutableListOf<String>()
        var i = 0
        while (i < idx.size) {
            var j = i
            while (j + 1 < idx.size && idx[j + 1] == idx[j] + 1) j++
            val len = j - i + 1
            if (len >= 3) parts += "${dayShort(order[idx[i]])}–${dayShort(order[idx[j]])}"
            else for (k in i..j) parts += dayShort(order[idx[k]])
            i = j + 1
        }
        return parts.joinToString(", ")
    }
}
