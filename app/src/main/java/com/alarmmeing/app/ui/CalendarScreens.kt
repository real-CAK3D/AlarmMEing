@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.alarmmeing.app.alarm.Scheduler
import com.alarmmeing.app.alarm.Sounds
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.CalendarSource
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.CalendarRule
import com.alarmmeing.app.model.WeekMode

@Composable
fun CalendarScreen(data: AppData, nav: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    var granted by remember { mutableStateOf(CalendarSource.hasPermission(ctx)) }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        Scheduler.reschedule(ctx)
    }
    val calendars = remember(granted) { CalendarSource.calendars(ctx) }
    val preview = remember(data, granted) {
        val now = System.currentTimeMillis()
        runCatching { Planner.calendarOccurrences(ctx, data, now, now + 7L * 24 * 60 * 60 * 1000) }
            .getOrDefault(emptyList()).sortedBy { it.atMillis }
    }

    Scaffold(topBar = { BackTopBar("Calendar alarms", onBack) }) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding(), bottom = pad.calculateBottomPadding() + 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    "Ring before events in your phone's calendars: Google, Samsung, Outlook, or any calendar " +
                        "synced to this phone. Rules can follow your every-other-week rotation, and you can " +
                        "match only events whose title contains a word.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!granted) {
                item {
                    Button(onClick = { perm.launch(Manifest.permission.READ_CALENDAR) }) { Text("Allow calendar access") }
                }
            } else {
                if (calendars.isEmpty()) item {
                    Text("No calendars found on this phone. Add your Google or Samsung account in phone Settings → Accounts.")
                }
                items(data.rules, key = { it.id }) { r ->
                    Card(onClick = { nav("rule/${r.id}") }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.name.ifBlank { "Calendar rule" }, style = MaterialTheme.typography.titleMedium)
                                Text(ruleSummary(r, calendars.associate { it.id to it.name }, s), style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = r.enabled, onCheckedChange = { v ->
                                Store.update(ctx) { d -> d.copy(rules = d.rules.map { if (it.id == r.id) it.copy(enabled = v) else it }) }
                            })
                        }
                    }
                }
                item { Button(onClick = { nav("rule/new") }) { Text("Add calendar rule") } }
                if (data.rules.isNotEmpty()) {
                    item { SectionTitle("Next 7 days from your calendars") }
                    if (preview.isEmpty()) item { Text("Nothing matches yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    items(preview, key = { it.sourceId }) { o ->
                        ListItem(
                            headlineContent = { Text(o.label) },
                            supportingContent = { Text(Fmt.dayTime(o.atMillis, s.use24h)) },
                        )
                    }
                }
            }
        }
    }
}

private fun ruleSummary(r: CalendarRule, names: Map<Long, String>, s: com.alarmmeing.app.model.AppSettings): String {
    val cals = if (r.calendarIds.isEmpty()) "All calendars" else r.calendarIds.mapNotNull { names[it] }.joinToString().ifBlank { "Selected calendars" }
    val what = if (r.keyword.isBlank()) "every event" else "events with \"${r.keyword}\""
    val whenText = if (r.minutesBefore == 0) "at start" else "${Fmt.duration(r.minutesBefore)} before"
    val weeks = if (s.rotationEnabled && r.weeks != WeekMode.EVERY) " · ${Rotation.label(r.weeks, s)} only" else ""
    return "$cals · $what · $whenText$weeks"
}

@Composable
fun EditRuleScreen(data: AppData, id: String?, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    val original = remember(id) { data.rules.firstOrNull { it.id == id } }
    var r by remember(id) { mutableStateOf(original ?: CalendarRule()) }
    val calendars = remember { CalendarSource.calendars(ctx) }
    var showSound by remember { mutableStateOf(false) }
    var showAllDayTime by remember { mutableStateOf(false) }

    fun save() {
        Store.update(ctx) { d ->
            val exists = d.rules.any { it.id == r.id }
            d.copy(rules = if (exists) d.rules.map { if (it.id == r.id) r else it } else d.rules + r)
        }
        onDone()
    }

    Scaffold(topBar = {
        BackTopBar(if (original == null) "New calendar rule" else "Calendar rule", onDone) {
            TextButton(onClick = { save() }) { Text("Save") }
        }
    }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = r.name, onValueChange = { r = r.copy(name = it) },
                label = { Text("Rule name") }, placeholder = { Text("Work shifts, Appointments…") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = r.keyword, onValueChange = { r = r.copy(keyword = it) },
                label = { Text("Only events whose title contains (optional)") },
                placeholder = { Text("e.g. Shift, Pickup, Dentist") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            ChoiceRow(
                "Ring", r.minutesBefore, listOf(0, 5, 10, 15, 30, 45, 60, 90, 120, 180, 240),
                { if (it == 0) "When the event starts" else "${Fmt.duration(it)} before" },
            ) { r = r.copy(minutesBefore = it) }

            SectionTitle("Calendars")
            CalendarCheck("All calendars", null, r.calendarIds.isEmpty()) { r = r.copy(calendarIds = emptySet()) }
            calendars.forEach { c ->
                val on = c.id in r.calendarIds
                CalendarCheck("${c.name}  ·  ${c.account}", Color(c.color), on) {
                    r = r.copy(calendarIds = if (on) r.calendarIds - c.id else r.calendarIds + c.id)
                }
            }

            if (s.rotationEnabled) {
                SectionTitle("Which weeks")
                WeekSelector(r.weeks, s) { r = r.copy(weeks = it) }
            }

            SectionTitle("All-day events")
            SwitchRow("Ring for all-day events", r.includeAllDay) { r = r.copy(includeAllDay = it) }
            if (r.includeAllDay) {
                OutlinedButton(onClick = { showAllDayTime = true }) { Text("Ring at ${Fmt.time(r.allDayMinute, s.use24h)}") }
            }

            SectionTitle("Sound")
            ListItem(
                headlineContent = { Text("Sound") },
                supportingContent = { Text(Sounds.name(ctx, r.soundUri, s)) },
                modifier = Modifier.tap { showSound = true },
            )
            SwitchRow("Vibrate", r.vibrate) { r = r.copy(vibrate = it) }

            if (original != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        Store.update(ctx) { d -> d.copy(rules = d.rules.filter { it.id != r.id }) }
                        onDone()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Delete rule") }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showSound) SoundPickerDialog(r.soundUri, s, true, onPick = { r = r.copy(soundUri = it) }, onDismiss = { showSound = false })
    if (showAllDayTime) TimePick(
        r.allDayMinute / 60, r.allDayMinute % 60, s.use24h,
        onPick = { h, m -> r = r.copy(allDayMinute = h * 60 + m) }, onDismiss = { showAllDayTime = false },
    )
}

@Composable
private fun CalendarCheck(name: String, color: Color?, checked: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().tap(onClick), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { onClick() })
        if (color != null) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(color.copy(alpha = 1f)))
            Spacer(Modifier.size(8.dp))
        }
        Text(name)
    }
}
