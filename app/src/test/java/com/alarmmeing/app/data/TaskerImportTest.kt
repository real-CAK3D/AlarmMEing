package com.alarmmeing.app.data

import com.alarmmeing.app.model.WeekMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class TaskerImportTest {
    private val xml = javaClass.classLoader!!.getResource("tasker_sample.xml")!!.readText()

    @Test
    fun readsWeeksDaysAndNames() {
        val r = TaskerImport.parse(xml, LocalDate.of(2026, 12, 15))
        assertTrue(TaskerImport.looksLikeTasker(xml))
        assertEquals(5, r.setAlarmActions) // the disabled one is skipped
        assertEquals("Kid Week", r.weekAName)
        assertEquals("Solo Week", r.weekBName)
        assertTrue(r.usesRotation)
        assertEquals(4, r.alarms.size)

        val every = r.alarms.single { it.weeks == WeekMode.EVERY }
        assertEquals(8, every.hour); assertEquals(setOf(DayOfWeek.SATURDAY), every.days)

        val school = r.alarms.single { it.label == "School" }
        assertEquals(WeekMode.WEEK_A, school.weeks); assertEquals(7, school.hour) // value stored as <var>

        val gym = r.alarms.single { it.label == "Gym" }
        assertEquals(WeekMode.WEEK_B, gym.weeks)
        assertEquals(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), gym.days)

        // Dec 14 2026 is ISO week 51 (odd), so the even-week anchor is Dec 7.
        assertEquals(LocalDate.of(2026, 12, 7), r.anchor)
    }
}
