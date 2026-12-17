package com.alarmmeing.app.model

import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

/** Which weeks of the two-week rotation an alarm (or calendar rule) applies to. */
enum class WeekMode {
    EVERY, WEEK_A, WEEK_B;

    companion object {
        fun parse(s: String?): WeekMode = values().firstOrNull { it.name == s } ?: EVERY
    }
}

/** Sound values: null = "use app default", SYSTEM_DEFAULT = phone's default alarm,
 *  "builtin:<name>" = a sound bundled in the app, anything else = a content:// uri. */
const val SYSTEM_DEFAULT_SOUND = "system:default"
const val DEFAULT_HOST = "rabbit"

private fun newId() = UUID.randomUUID().toString()

internal fun JSONObject.strOrNull(k: String): String? = if (isNull(k)) null else optString(k)
internal fun JSONObject.intOrNull(k: String): Int? = if (isNull(k)) null else optInt(k)

private fun daysToJson(days: Set<DayOfWeek>) = JSONArray(days.map { it.value }.sorted())
private fun daysFromJson(a: JSONArray?): Set<DayOfWeek>? {
    if (a == null) return null
    val out = mutableSetOf<DayOfWeek>()
    for (i in 0 until a.length()) {
        val raw = a.opt(i)
        val d: DayOfWeek? = when (raw) {
            is Number -> raw.toInt().takeIf { it in 1..7 }?.let { DayOfWeek.of(it) }
            is String -> parseDayName(raw)
            else -> null
        }
        if (d != null) out += d
    }
    return out
}

fun parseDayName(s: String): DayOfWeek? {
    val t = s.trim().lowercase()
    if (t.length < 2) return null
    return DayOfWeek.values().firstOrNull { it.name.lowercase().startsWith(t.take(3)) }
}

data class Alarm(
    val id: String = newId(),
    val hour: Int = 7,
    val minute: Int = 0,
    val label: String = "",
    val days: Set<DayOfWeek> = setOf(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    ),
    val weeks: WeekMode = WeekMode.EVERY,
    /** If set, the alarm rings once on this date and [days] is ignored. */
    val date: LocalDate? = null,
    val enabled: Boolean = true,
    val soundUri: String? = null,
    val vibrate: Boolean = true,
    val snoozeMinutes: Int? = null,
    /** Which Wonderland character hosts the ringing screen (see ui.wonder.Host). */
    val host: String = DEFAULT_HOST,
    /** Single days this alarm is skipped ("skip next ring"). */
    val skipDates: Set<LocalDate> = emptySet(),
    /** Paused: rings again from this date on. */
    val pausedUntil: LocalDate? = null,
    /** Last day this alarm rings. */
    val endDate: LocalDate? = null,
) {
    val minuteOfDay: Int get() = hour * 60 + minute

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("hour", hour)
        .put("minute", minute)
        .put("label", label)
        .put("days", daysToJson(days))
        .put("weeks", weeks.name)
        .putOpt("date", date?.toString())
        .put("enabled", enabled)
        .putOpt("sound", soundUri)
        .put("vibrate", vibrate)
        .putOpt("snooze", snoozeMinutes)
        .put("host", host)
        .put("skipDates", JSONArray(skipDates.map { it.toString() }.sorted()))
        .putOpt("pausedUntil", pausedUntil?.toString())
        .putOpt("endDate", endDate?.toString())

    companion object {
        fun fromJson(o: JSONObject): Alarm {
            var hour = o.optInt("hour", 7)
            var minute = o.optInt("minute", 0)
            // Also accept "time": "5:30am" / "17:30" for hand-written files.
            o.strOrNull("time")?.let { t -> parseTime(t)?.let { hour = it / 60; minute = it % 60 } }
            return Alarm(
                id = o.optString("id").ifBlank { newId() },
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                label = o.optString("label"),
                days = daysFromJson(o.optJSONArray("days")) ?: DayOfWeek.values().toSet(),
                weeks = WeekMode.parse(o.strOrNull("weeks")),
                date = o.strOrNull("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                enabled = o.optBoolean("enabled", true),
                soundUri = o.strOrNull("sound"),
                vibrate = o.optBoolean("vibrate", true),
                snoozeMinutes = o.intOrNull("snooze"),
                host = o.optString("host", DEFAULT_HOST).ifBlank { DEFAULT_HOST },
                skipDates = dateSet(o.optJSONArray("skipDates")),
                pausedUntil = o.strOrNull("pausedUntil")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                endDate = o.strOrNull("endDate")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            )
        }
    }
}

private fun dateSet(a: JSONArray?): Set<LocalDate> {
    if (a == null) return emptySet()
    val out = mutableSetOf<LocalDate>()
    for (i in 0 until a.length()) runCatching { LocalDate.parse(a.optString(i)) }.getOrNull()?.let { out += it }
    return out
}

/** "5:30am", "5:30 PM", "17:30", "5pm" -> minute of day. */
fun parseTime(raw: String): Int? {
    val m = Regex("""^(\d{1,2})(?:[:.](\d{2}))?\s*([ap])?\.?m?\.?$""")
        .matchEntire(raw.trim().lowercase()) ?: return null
    var h = m.groupValues[1].toInt()
    val min = m.groupValues[2].ifEmpty { "0" }.toInt()
    val ap = m.groupValues[3]
    if (ap.isNotEmpty()) {
        if (h !in 1..12) return null
        h = h % 12 + if (ap == "p") 12 else 0
    } else if (m.groupValues[2].isEmpty()) return null
    if (h > 23 || min > 59) return null
    return h * 60 + min
}

/** Rings before events in the phone's calendars (Google, Samsung, Outlook... anything synced). */
data class CalendarRule(
    val id: String = newId(),
    val name: String = "",
    /** Empty = all calendars. */
    val calendarIds: Set<Long> = emptySet(),
    /** Empty = every event. Otherwise the event title must contain this text. */
    val keyword: String = "",
    val minutesBefore: Int = 60,
    val weeks: WeekMode = WeekMode.EVERY,
    val includeAllDay: Boolean = false,
    /** For all-day events: ring at this minute of the day. */
    val allDayMinute: Int = 7 * 60,
    val enabled: Boolean = true,
    val soundUri: String? = null,
    val vibrate: Boolean = true,
    val host: String = DEFAULT_HOST,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("host", host)
        .put("name", name)
        .put("calendars", JSONArray(calendarIds.toList()))
        .put("keyword", keyword)
        .put("minutesBefore", minutesBefore)
        .put("weeks", weeks.name)
        .put("includeAllDay", includeAllDay)
        .put("allDayMinute", allDayMinute)
        .put("enabled", enabled)
        .putOpt("sound", soundUri)
        .put("vibrate", vibrate)

    companion object {
        fun fromJson(o: JSONObject): CalendarRule {
            val cals = mutableSetOf<Long>()
            o.optJSONArray("calendars")?.let { a -> for (i in 0 until a.length()) cals += a.optLong(i) }
            return CalendarRule(
                id = o.optString("id").ifBlank { newId() },
                name = o.optString("name"),
                calendarIds = cals,
                keyword = o.optString("keyword"),
                minutesBefore = o.optInt("minutesBefore", 60).coerceIn(0, 24 * 60),
                weeks = WeekMode.parse(o.strOrNull("weeks")),
                includeAllDay = o.optBoolean("includeAllDay", false),
                allDayMinute = o.optInt("allDayMinute", 7 * 60).coerceIn(0, 24 * 60 - 1),
                enabled = o.optBoolean("enabled", true),
                soundUri = o.strOrNull("sound"),
                vibrate = o.optBoolean("vibrate", true),
                host = o.optString("host", DEFAULT_HOST).ifBlank { DEFAULT_HOST },
            )
        }
    }
}

data class CustomSound(val name: String, val uri: String) {
    fun toJson(): JSONObject = JSONObject().put("name", name).put("uri", uri)

    companion object {
        fun fromJson(o: JSONObject) = CustomSound(o.optString("name", "Custom sound"), o.optString("uri"))
    }
}

data class Snooze(
    val id: String = newId(),
    val atMillis: Long,
    val label: String,
    val soundUri: String,
    val vibrate: Boolean,
    val snoozeMinutes: Int,
    val host: String = DEFAULT_HOST,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("at", atMillis).put("label", label)
        .put("sound", soundUri).put("vibrate", vibrate).put("snooze", snoozeMinutes).put("host", host)

    companion object {
        fun fromJson(o: JSONObject) = Snooze(
            id = o.optString("id").ifBlank { newId() },
            atMillis = o.optLong("at"),
            label = o.optString("label"),
            soundUri = o.optString("sound", SYSTEM_DEFAULT_SOUND),
            vibrate = o.optBoolean("vibrate", true),
            snoozeMinutes = o.optInt("snooze", 9),
            host = o.optString("host", DEFAULT_HOST).ifBlank { DEFAULT_HOST },
        )
    }
}

data class AppSettings(
    val rotationEnabled: Boolean = false,
    val weekAName: String = "Week A",
    val weekBName: String = "Week B",
    /** Any date inside a "Week A" week. */
    val anchorDate: LocalDate = LocalDate.now(),
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    /** Week indexes (see Rotation) that are swapped one-off. */
    val swappedWeeks: Set<Long> = emptySet(),
    val skipDates: Set<LocalDate> = emptySet(),
    val defaultSoundUri: String = SYSTEM_DEFAULT_SOUND,
    val defaultSnooze: Int = 9,
    val autoStopMinutes: Int = 10,
    val rampVolume: Boolean = true,
    val use24h: Boolean = false,
    val customSounds: List<CustomSound> = emptyList(),
    val onboarded: Boolean = false,
    /** Evening heads-up: "off", "week" (only before the week changes) or "daily". */
    val headsUp: String = "week",
    val headsUpMinute: Int = 19 * 60,
    /** Look of the app: see ui.wonder.Themes. */
    val theme: String = "wonderland",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("theme", theme)
        .put("headsUp", headsUp)
        .put("headsUpMinute", headsUpMinute)
        .put("rotationEnabled", rotationEnabled)
        .put("weekAName", weekAName)
        .put("weekBName", weekBName)
        .put("anchorDate", anchorDate.toString())
        .put("weekStart", weekStart.value)
        .put("swappedWeeks", JSONArray(swappedWeeks.toList()))
        .put("skipDates", JSONArray(skipDates.map { it.toString() }.sorted()))
        .put("defaultSound", defaultSoundUri)
        .put("defaultSnooze", defaultSnooze)
        .put("autoStopMinutes", autoStopMinutes)
        .put("rampVolume", rampVolume)
        .put("use24h", use24h)
        .put("customSounds", JSONArray(customSounds.map { it.toJson() }))
        .put("onboarded", onboarded)

    companion object {
        fun fromJson(o: JSONObject): AppSettings {
            val swaps = mutableSetOf<Long>()
            o.optJSONArray("swappedWeeks")?.let { a -> for (i in 0 until a.length()) swaps += a.optLong(i) }
            val skips = mutableSetOf<LocalDate>()
            o.optJSONArray("skipDates")?.let { a ->
                for (i in 0 until a.length()) runCatching { LocalDate.parse(a.optString(i)) }.getOrNull()?.let { skips += it }
            }
            val sounds = mutableListOf<CustomSound>()
            o.optJSONArray("customSounds")?.let { a ->
                for (i in 0 until a.length()) a.optJSONObject(i)?.let { sounds += CustomSound.fromJson(it) }
            }
            return AppSettings(
                rotationEnabled = o.optBoolean("rotationEnabled", false),
                weekAName = o.optString("weekAName", "Week A").ifBlank { "Week A" },
                weekBName = o.optString("weekBName", "Week B").ifBlank { "Week B" },
                anchorDate = o.strOrNull("anchorDate")?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                    ?: LocalDate.now(),
                weekStart = o.optInt("weekStart", 1).takeIf { it in 1..7 }?.let { DayOfWeek.of(it) } ?: DayOfWeek.MONDAY,
                swappedWeeks = swaps,
                skipDates = skips,
                defaultSoundUri = o.strOrNull("defaultSound") ?: SYSTEM_DEFAULT_SOUND,
                defaultSnooze = o.optInt("defaultSnooze", 9).coerceIn(1, 60),
                autoStopMinutes = o.optInt("autoStopMinutes", 10).coerceIn(1, 60),
                rampVolume = o.optBoolean("rampVolume", true),
                use24h = o.optBoolean("use24h", false),
                customSounds = sounds,
                onboarded = o.optBoolean("onboarded", false),
                headsUp = o.optString("headsUp", "week").takeIf { it in setOf("off", "week", "daily") } ?: "week",
                headsUpMinute = o.optInt("headsUpMinute", 19 * 60).coerceIn(0, 24 * 60 - 1),
                theme = o.optString("theme", "wonderland").ifBlank { "wonderland" },
            )
        }
    }
}

data class AppData(
    val alarms: List<Alarm> = emptyList(),
    val rules: List<CalendarRule> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val snoozes: List<Snooze> = emptyList(),
) {
    fun toJson(includeSnoozes: Boolean = true): JSONObject = JSONObject()
        .put("format", "alarmmeing")
        .put("version", 1)
        .put("settings", settings.toJson())
        .put("alarms", JSONArray(alarms.map { it.toJson() }))
        .put("calendarRules", JSONArray(rules.map { it.toJson() }))
        .apply { if (includeSnoozes) put("snoozes", JSONArray(snoozes.map { it.toJson() })) }

    companion object {
        fun fromJson(o: JSONObject): AppData {
            val alarms = mutableListOf<Alarm>()
            o.optJSONArray("alarms")?.let { a -> for (i in 0 until a.length()) a.optJSONObject(i)?.let { alarms += Alarm.fromJson(it) } }
            val rules = mutableListOf<CalendarRule>()
            o.optJSONArray("calendarRules")?.let { a -> for (i in 0 until a.length()) a.optJSONObject(i)?.let { rules += CalendarRule.fromJson(it) } }
            val snoozes = mutableListOf<Snooze>()
            o.optJSONArray("snoozes")?.let { a -> for (i in 0 until a.length()) a.optJSONObject(i)?.let { snoozes += Snooze.fromJson(it) } }
            return AppData(
                alarms = alarms,
                rules = rules,
                settings = o.optJSONObject("settings")?.let { AppSettings.fromJson(it) } ?: AppSettings(),
                snoozes = snoozes,
            )
        }
    }
}
