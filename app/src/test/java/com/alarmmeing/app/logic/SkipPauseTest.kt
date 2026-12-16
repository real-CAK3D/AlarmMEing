package com.alarmmeing.app.logic

import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.WeekMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class SkipPauseTest {
    private val s = AppSettings(rotationEnabled = true, anchorDate = LocalDate.of(2026, 9, 28))
    private val mon = LocalDate.of(2026, 12, 21) // a Week A Monday
    private val base = Alarm(hour = 6, minute = 30, days = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY), weeks = WeekMode.WEEK_A)

    @Test fun skipOneDayOnly() {
        val a = base.copy(skipDates = setOf(mon))
        assertFalse(Planner.alarmScheduledOn(a, mon, s))
        assertTrue(Planner.alarmScheduledOn(a, mon.plusDays(1), s))
    }

    @Test fun pauseUntilDate() {
        val a = base.copy(pausedUntil = mon.plusDays(1))
        assertFalse(Planner.alarmScheduledOn(a, mon, s))
        assertTrue(Planner.alarmScheduledOn(a, mon.plusDays(1), s))
    }

    @Test fun endDate() {
        val a = base.copy(endDate = mon)
        assertTrue(Planner.alarmScheduledOn(a, mon, s))
        assertFalse(Planner.alarmScheduledOn(a, mon.plusDays(1), s))
    }

    @Test fun nextIgnoresSkipsAndWeeks() {
        val a = base.copy(skipDates = setOf(mon))
        val sunday = Planner.millisOf(mon.minusDays(1), 12 * 60)
        assertEquals(mon, Planner.nextDateIgnoringSkips(a, s, sunday))
        // Week B follows, so after Tuesday the next ring is two weeks on.
        val tueEvening = Planner.millisOf(mon.plusDays(1), 20 * 60)
        assertEquals(mon.plusWeeks(2), Planner.nextDateIgnoringSkips(a, s, tueEvening))
    }
}
