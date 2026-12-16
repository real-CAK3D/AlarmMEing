package com.alarmmeing.app.logic

import android.content.Context
import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.Snooze
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

enum class Kind { ALARM, CALENDAR, SNOOZE }

/** One concrete ring time. Sound and snooze are already resolved against the app defaults. */
data class Occurrence(
    val atMillis: Long,
    val label: String,
    val soundUri: String,
    val vibrate: Boolean,
    val snoozeMinutes: Int,
    val kind: Kind,
    val sourceId: String,
    val host: String = com.alarmmeing.app.model.DEFAULT_HOST,
)

/** Works out when things ring. Pure logic apart from the optional calendar read. */
object Planner {
    private const val DAY = 24L * 60 * 60 * 1000

    private fun zone(): ZoneId = ZoneId.systemDefault()

    fun dateOf(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone()).toLocalDate()

    fun millisOf(date: LocalDate, minuteOfDay: Int): Long =
        date.atTime(minuteOfDay / 60, minuteOfDay % 60).atZone(zone()).toInstant().toEpochMilli()

    fun alarmOccursOn(a: Alarm, date: LocalDate, s: AppSettings): Boolean {
        if (!a.enabled) return false
        return alarmScheduledOn(a, date, s)
    }

    /** Whether the alarm is set for this day, ignoring its on/off switch. */
    fun alarmScheduledOn(a: Alarm, date: LocalDate, s: AppSettings): Boolean {
        if (date in s.skipDates) return false
        if (date in a.skipDates) return false
        a.pausedUntil?.let { if (date.isBefore(it)) return false }
        a.endDate?.let { if (date.isAfter(it)) return false }
        a.date?.let { return it == date }
        if (date.dayOfWeek !in a.days) return false
        return Rotation.matches(a.weeks, date, s)
    }

    private fun alarmOcc(a: Alarm, date: LocalDate, s: AppSettings) = Occurrence(
        atMillis = millisOf(date, a.minuteOfDay),
        label = a.label.ifBlank { "Alarm" },
        soundUri = a.soundUri ?: s.defaultSoundUri,
        vibrate = a.vibrate,
        snoozeMinutes = a.snoozeMinutes ?: s.defaultSnooze,
        kind = Kind.ALARM,
        sourceId = a.id,
        host = a.host,
    )

    private fun snoozeOcc(z: Snooze) = Occurrence(
        z.atMillis, z.label, z.soundUri, z.vibrate, z.snoozeMinutes, Kind.SNOOZE, z.id, z.host
    )

    fun alarmsOn(date: LocalDate, data: AppData): List<Occurrence> =
        data.alarms.filter { alarmOccursOn(it, date, data.settings) }
            .map { alarmOcc(it, date, data.settings) }
            .sortedBy { it.atMillis }

    fun calendarOccurrences(ctx: Context, data: AppData, from: Long, to: Long): List<Occurrence> {
        val rules = data.rules.filter { it.enabled }
        if (rules.isEmpty() || !CalendarSource.hasPermission(ctx)) return emptyList()
        val s = data.settings
        val maxLead = rules.maxOf { it.minutesBefore } * 60_000L
        val events = CalendarSource.events(ctx, from - DAY, to + maxLead + DAY)
        val out = mutableListOf<Occurrence>()
        for (ev in events) for (r in rules) {
            if (r.calendarIds.isNotEmpty() && ev.calendarId !in r.calendarIds) continue
            if (r.keyword.isNotBlank() && !ev.title.contains(r.keyword.trim(), ignoreCase = true)) continue
            val date: LocalDate
            val at: Long
            val label: String
            if (ev.allDay) {
                if (!r.includeAllDay) continue
                date = Instant.ofEpochMilli(ev.begin).atZone(ZoneOffset.UTC).toLocalDate()
                at = millisOf(date, r.allDayMinute)
                label = ev.title
            } else {
                date = dateOf(ev.begin)
                at = ev.begin - r.minutesBefore * 60_000L
                label = if (r.minutesBefore > 0) "${ev.title} in ${Fmt.duration(r.minutesBefore)}" else ev.title
            }
            if (at <= from || at > to) continue
            if (date in s.skipDates) continue
            if (!Rotation.matches(r.weeks, date, s)) continue
            out += Occurrence(
                atMillis = at,
                label = label,
                soundUri = r.soundUri ?: s.defaultSoundUri,
                vibrate = r.vibrate,
                snoozeMinutes = s.defaultSnooze,
                kind = Kind.CALENDAR,
                sourceId = "${r.id}:${ev.eventId}:${ev.begin}",
                host = r.host,
            )
        }
        return out
    }

    /** Everything that rings after [from] through the end of day [days] (0 = rest of today). */
    fun upcoming(ctx: Context?, data: AppData, from: Long, days: Int): List<Occurrence> {
        val start = dateOf(from)
        val end = millisOf(start.plusDays(days.toLong() + 1), 0)
        val out = mutableListOf<Occurrence>()
        for (i in 0..days) out += alarmsOn(start.plusDays(i.toLong()), data).filter { it.atMillis > from }
        out += data.snoozes.filter { it.atMillis > from && it.atMillis <= end }.map { snoozeOcc(it) }
        if (ctx != null) out += calendarOccurrences(ctx, data, from, end)
        return out.sortedBy { it.atMillis }
    }

    /** The next thing(s) to ring strictly after [after]; items within the same minute are grouped. */
    fun nextGroup(ctx: Context?, data: AppData, after: Long): List<Occurrence> {
        val cands = mutableListOf<Occurrence>()
        cands += data.snoozes.filter { it.atMillis > after }.map { snoozeOcc(it) }
        if (ctx != null) cands += calendarOccurrences(ctx, data, after, after + 8 * DAY)
        if (data.alarms.any { it.enabled }) {
            val start = dateOf(after)
            for (i in 0..400) {
                val list = alarmsOn(start.plusDays(i.toLong()), data).filter { it.atMillis > after }
                if (list.isNotEmpty()) {
                    cands += list
                    break
                }
            }
        }
        if (cands.isEmpty()) return emptyList()
        val first = cands.minOf { it.atMillis }
        return cands.filter { it.atMillis - first < 60_000L }.sortedBy { it.atMillis }
    }

    /** The next date this alarm would ring after [after], ignoring its one-off skips. */
    fun nextDateIgnoringSkips(a: Alarm, s: AppSettings, after: Long): LocalDate? {
        val plain = a.copy(skipDates = emptySet(), enabled = true)
        val start = dateOf(after)
        for (i in 0..400) {
            val d = start.plusDays(i.toLong())
            if (alarmScheduledOn(plain, d, s) && millisOf(d, a.minuteOfDay) > after) return d
        }
        return null
    }

    /** Everything that should have rung in (from, to]: used to report alarms missed while the phone was off. */
    fun between(data: AppData, from: Long, to: Long): List<Occurrence> {
        val out = mutableListOf<Occurrence>()
        var d = dateOf(from)
        val last = dateOf(to)
        while (!d.isAfter(last)) {
            out += alarmsOn(d, data).filter { it.atMillis > from && it.atMillis <= to }
            d = d.plusDays(1)
        }
        out += data.snoozes.filter { it.atMillis > from && it.atMillis <= to }.map { snoozeOcc(it) }
        return out.sortedBy { it.atMillis }
    }

    fun combinedLabel(group: List<Occurrence>): String =
        group.map { it.label.ifBlank { "Alarm" } }.distinct().joinToString(" / ")
}
