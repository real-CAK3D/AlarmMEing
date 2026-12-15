package com.alarmmeing.app.data

import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.WeekMode
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.IsoFields
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Reads a Tasker export (project, profile or task XML) and turns its "Set Alarm" actions into
 * AlarmMEing alarms.
 *
 * It follows the If / Else / End If blocks around each Set Alarm:
 *  - a condition on %DAYW (e.g. "%DAYW ~ Saturday" or "Mon/Tue") picks the days;
 *  - a condition comparing something to 0 or 1 (e.g. "%BiWeekParity eq 0") picks the week,
 *    with the If branch = one week and the Else branch = the other;
 *  - the labels on those If / Else actions become the week names.
 */
object TaskerImport {

    data class Result(
        val alarms: List<Alarm>,
        val weekAName: String?,
        val weekBName: String?,
        val usesRotation: Boolean,
        /** A Monday in a Week A week, assuming Tasker used even/odd ISO week numbers. */
        val anchor: LocalDate,
        val setAlarmActions: Int,
    ) {
        val countA get() = alarms.count { it.weeks == WeekMode.WEEK_A }
        val countB get() = alarms.count { it.weeks == WeekMode.WEEK_B }
        val countEvery get() = alarms.count { it.weeks == WeekMode.EVERY }
    }

    private const val SET_ALARM = "566"
    private const val IF = "37"
    private const val ELSE = "43"
    private const val END_IF = "38"

    fun looksLikeTasker(text: String): Boolean =
        text.contains("<TaskerData") || (text.contains("<Task ") && text.contains("<Action "))

    private class Frame(val conds: List<Triple<String, String, String>>, val label: String) {
        var inElse = false
    }

    private data class Found(val week: WeekMode?, val hour: Int, val minute: Int, val label: String, val days: Set<DayOfWeek>)

    fun parse(xml: String, today: LocalDate = LocalDate.now()): Result {
        val dbf = DocumentBuilderFactory.newInstance()
        runCatching { dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        runCatching { dbf.isExpandEntityReferences = false }
        val doc = dbf.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        val root = doc.documentElement
        val tasks = if (root.tagName == "Task") listOf(root) else children(root, "Task")

        val found = mutableListOf<Found>()
        var nameA: String? = null
        var nameB: String? = null

        for (task in tasks) {
            val actions = children(task, "Action").sortedBy { it.getAttribute("sr").removePrefix("act").toIntOrNull() ?: 0 }
            val stack = ArrayDeque<Frame>()
            for (a in actions) {
                if (text(a, "on") == "false") continue // disabled action
                val label = text(a, "label").orEmpty().trim().lines().lastOrNull()?.trim().orEmpty()
                when (text(a, "code")) {
                    IF -> {
                        val conds = children(a, "ConditionList").flatMap { children(it, "Condition") }.map {
                            Triple(text(it, "lhs").orEmpty().trim(), text(it, "op").orEmpty().trim(), text(it, "rhs").orEmpty().trim())
                        }
                        stack.addLast(Frame(conds, label))
                    }
                    ELSE -> stack.lastOrNull()?.let { f ->
                        f.inElse = true
                        if (label.isNotEmpty()) f.conds.firstOrNull { isWeekCond(it) }?.let { c ->
                            if (c.third == "0") { if (nameB == null) nameB = label } else { if (nameA == null) nameA = label }
                        }
                    }
                    END_IF -> stack.removeLastOrNull()
                    SET_ALARM -> {
                        val h = intArg(a, 0) ?: continue
                        val m = intArg(a, 1) ?: continue
                        if (h !in 0..23 || m !in 0..59) continue
                        var days: Set<DayOfWeek> = DayOfWeek.values().toSet()
                        var week: WeekMode? = null
                        for (f in stack) for (c in f.conds) {
                            if (c.first.equals("%DAYW", ignoreCase = true)) {
                                val ds = dayNames(c.third)
                                if (ds.isNotEmpty()) days = days intersect (if (f.inElse) DayOfWeek.values().toSet() - ds else ds)
                            } else if (isWeekCond(c)) {
                                val v = c.third.toInt() xor (if (f.inElse) 1 else 0)
                                week = if (v == 0) WeekMode.WEEK_A else WeekMode.WEEK_B
                                if (f.label.isNotEmpty()) {
                                    if (c.third == "0") { if (nameA == null) nameA = f.label } else { if (nameB == null) nameB = f.label }
                                }
                            }
                        }
                        found += Found(week, h, m, strArg(a, 2).orEmpty().trim().ifBlank { "Alarm" }, days)
                    }
                }
            }
        }

        // One alarm per (week, time, label), with all its days.
        val grouped = linkedMapOf<Triple<WeekMode?, Int, String>, MutableSet<DayOfWeek>>()
        for (f in found) grouped.getOrPut(Triple(f.week, f.hour * 60 + f.minute, f.label)) { mutableSetOf() } += f.days
        data class Key(val minute: Int, val label: String, val days: Set<DayOfWeek>)
        val a = grouped.filter { it.key.first == WeekMode.WEEK_A }.map { Key(it.key.second, it.key.third, it.value) }.toSet()
        val b = grouped.filter { it.key.first == WeekMode.WEEK_B }.map { Key(it.key.second, it.key.third, it.value) }.toSet()
        val both = a intersect b

        val alarms = mutableListOf<Alarm>()
        both.forEach { alarms += Alarm(hour = it.minute / 60, minute = it.minute % 60, label = it.label, days = it.days, weeks = WeekMode.EVERY) }
        grouped.forEach { (k, days) ->
            val key = Key(k.second, k.third, days)
            if ((k.first == WeekMode.WEEK_A || k.first == WeekMode.WEEK_B) && key in both) return@forEach
            alarms += Alarm(hour = k.second / 60, minute = k.second % 60, label = k.third, days = days, weeks = k.first ?: WeekMode.EVERY)
        }

        val usesRotation = alarms.any { it.weeks != WeekMode.EVERY }
        // Tasker setups usually use even/odd ISO week numbers; even = the "0" (If) branch = Week A.
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val anchor = if (monday.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) % 2 == 0) monday else monday.minusWeeks(1)

        return Result(
            alarms = alarms.sortedWith(compareBy({ it.weeks.ordinal }, { it.minuteOfDay })),
            weekAName = nameA?.let(::tidyName),
            weekBName = nameB?.let(::tidyName),
            usesRotation = usesRotation,
            anchor = anchor,
            setAlarmActions = found.size,
        )
    }

    /** "Zaynes Week" -> "Zaynes Week"; trims Tasker's numbering like "1." */
    private fun tidyName(s: String) = s.trim().trimEnd('.').ifBlank { s }

    private fun isWeekCond(c: Triple<String, String, String>): Boolean =
        (c.third == "0" || c.third == "1") &&
            !c.first.equals("%DAYW", ignoreCase = true) &&
            !c.first.startsWith("%TIME", ignoreCase = true) &&
            c.first.startsWith("%")

    private fun dayNames(rhs: String): Set<DayOfWeek> {
        val out = mutableSetOf<DayOfWeek>()
        for (tok in rhs.lowercase().split('/', ',', '|', ' ')) {
            val t = tok.trim().trim('*')
            if (t.length < 2) continue
            DayOfWeek.values().firstOrNull { it.name.lowercase().startsWith(t.take(3)) }?.let { out += it }
        }
        return out
    }

    private fun children(e: Element, tag: String): List<Element> {
        val out = mutableListOf<Element>()
        val nodes = e.childNodes
        for (i in 0 until nodes.length) {
            val n = nodes.item(i)
            if (n is Element && n.tagName == tag) out += n
        }
        return out
    }

    private fun text(e: Element, tag: String): String? = children(e, tag).firstOrNull()?.textContent

    private fun argEl(a: Element, n: Int): Element? = (children(a, "Int") + children(a, "Str")).firstOrNull { it.getAttribute("sr") == "arg$n" }

    private fun intArg(a: Element, n: Int): Int? {
        val e = argEl(a, n) ?: return null
        if (e.hasAttribute("val")) return e.getAttribute("val").trim().toIntOrNull()
        return text(e, "var")?.trim()?.toIntOrNull() // Tasker sometimes stores plain numbers here
    }

    private fun strArg(a: Element, n: Int): String? = argEl(a, n)?.textContent
}
