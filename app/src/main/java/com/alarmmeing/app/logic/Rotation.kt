package com.alarmmeing.app.logic

import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.WeekMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Two-week rotation counted from a fixed anchor date, so it never drifts at
 * year boundaries (unlike even/odd week numbers, which break in 53-week years).
 */
object Rotation {
    fun weekStartOf(date: LocalDate, start: DayOfWeek): LocalDate {
        val diff = (date.dayOfWeek.value - start.value + 7) % 7
        return date.minusDays(diff.toLong())
    }

    fun weekIndex(date: LocalDate, s: AppSettings): Long {
        val a = weekStartOf(s.anchorDate, s.weekStart)
        val b = weekStartOf(date, s.weekStart)
        return Math.floorDiv(ChronoUnit.DAYS.between(a, b), 7L)
    }

    fun isWeekA(date: LocalDate, s: AppSettings): Boolean {
        val idx = weekIndex(date, s)
        val base = Math.floorMod(idx, 2L) == 0L
        return if (idx in s.swappedWeeks) !base else base
    }

    fun isSwapped(date: LocalDate, s: AppSettings) = weekIndex(date, s) in s.swappedWeeks

    fun weekName(date: LocalDate, s: AppSettings): String =
        if (isWeekA(date, s)) s.weekAName else s.weekBName

    fun matches(mode: WeekMode, date: LocalDate, s: AppSettings): Boolean = when (mode) {
        WeekMode.EVERY -> true
        WeekMode.WEEK_A -> !s.rotationEnabled || isWeekA(date, s)
        WeekMode.WEEK_B -> !s.rotationEnabled || !isWeekA(date, s)
    }

    fun label(mode: WeekMode, s: AppSettings): String = when (mode) {
        WeekMode.EVERY -> "Every week"
        WeekMode.WEEK_A -> s.weekAName
        WeekMode.WEEK_B -> s.weekBName
    }
}
