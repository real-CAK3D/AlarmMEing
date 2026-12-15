@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.alarmmeing.app.alarm.Perms
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.WeekMode
import java.time.LocalDate

@Composable
fun HomeScreen(data: AppData, nav: (String) -> Unit, onImport: () -> Unit, onExport: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    var menu by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf<WeekMode?>(null) }
    var resumeTick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeTick++ }

    val permsOk = remember(resumeTick) { Perms.essentialsOk(ctx) }
    val next = remember(data, resumeTick) {
        runCatching { Planner.nextGroup(ctx, data, System.currentTimeMillis()) }.getOrDefault(emptyList())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AlarmMEing", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Menu") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Upcoming alarms") }, onClick = { menu = false; nav("upcoming") })
                        DropdownMenuItem(text = { Text("Calendar alarms") }, onClick = { menu = false; nav("calendar") })
                        DropdownMenuItem(text = { Text("Settings") }, onClick = { menu = false; nav("settings") })
                        DropdownMenuItem(text = { Text("Import schedule…") }, onClick = { menu = false; onImport() })
                        DropdownMenuItem(text = { Text("Back up schedule…") }, onClick = { menu = false; onExport() })
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav("edit/new") }) { Icon(Icons.Default.Add, contentDescription = "Add alarm") }
        },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 4.dp,
                bottom = pad.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!permsOk) item { PermissionBanner { nav("settings") } }
            if (!s.onboarded && data.alarms.isEmpty()) item { WelcomeCard(nav, onImport) }
            if (s.rotationEnabled) item { RotationCard(s) }
            item { NextCard(next, s) }

            if (s.rotationEnabled && data.alarms.isNotEmpty()) item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
                    FilterChip(selected = filter == WeekMode.WEEK_A, onClick = { filter = WeekMode.WEEK_A }, label = { Text(s.weekAName) })
                    FilterChip(selected = filter == WeekMode.WEEK_B, onClick = { filter = WeekMode.WEEK_B }, label = { Text(s.weekBName) })
                    FilterChip(selected = filter == WeekMode.EVERY, onClick = { filter = WeekMode.EVERY }, label = { Text("Every week") })
                }
            }

            val sections = alarmSections(data.alarms, s, filter)
            sections.forEachIndexed { i, (title, list) ->
                item(key = "h_$i") { SectionTitle(title) }
                items(list, key = { it.id }) { a -> AlarmRow(a, s, onOpen = { nav("edit/${a.id}") }) }
            }
            if (data.alarms.isEmpty() && s.onboarded) item {
                Text(
                    "No alarms yet. Tap + to add one.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }
}

/** Groups alarms by which weeks they ring, then orders them by first day and time. */
private fun alarmSections(alarms: List<Alarm>, s: AppSettings, filter: WeekMode?): List<Pair<String, List<Alarm>>> {
    val order = Fmt.weekOrder(s)
    fun firstDay(a: Alarm) = order.indexOfFirst { it in a.days }.let { if (it < 0) 9 else it }
    val sortKey = compareBy<Alarm>({ firstDay(it) }, { it.minuteOfDay })
    val dated = alarms.filter { it.date != null }.sortedWith(compareBy({ it.date }, { it.minuteOfDay }))
    val repeating = alarms.filter { it.date == null }
    val out = mutableListOf<Pair<String, List<Alarm>>>()
    if (!s.rotationEnabled) {
        if (repeating.isNotEmpty()) out += "Alarms" to repeating.sortedWith(sortKey)
    } else {
        val modes = listOf(WeekMode.WEEK_A, WeekMode.WEEK_B, WeekMode.EVERY).filter { filter == null || it == filter }
        for (m in modes) {
            val l = repeating.filter { it.weeks == m }.sortedWith(sortKey)
            if (l.isNotEmpty()) out += Rotation.label(m, s) to l
        }
    }
    if (dated.isNotEmpty() && filter == null) out += "One-time" to dated
    return out
}

@Composable
private fun AlarmRow(a: Alarm, s: AppSettings, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    Fmt.time(a.hour, a.minute, s.use24h),
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (a.enabled) MaterialTheme.colorScheme.onSurface else dim,
                )
                Text(a.label.ifBlank { "Alarm" }, style = MaterialTheme.typography.bodyLarge)
                Text(Fmt.daysSummary(a, s), style = MaterialTheme.typography.bodySmall, color = dim)
            }
            Switch(
                checked = a.enabled,
                onCheckedChange = { v ->
                    Store.update(ctx) { d -> d.copy(alarms = d.alarms.map { if (it.id == a.id) it.copy(enabled = v) else it }) }
                },
            )
        }
    }
}

@Composable
private fun RotationCard(s: AppSettings) {
    val ctx = LocalContext.current
    val today = LocalDate.now()
    val idx = Rotation.weekIndex(today, s)
    val swapped = idx in s.swappedWeeks
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("This week", style = MaterialTheme.typography.labelLarge)
            Text(Rotation.weekName(today, s), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (swapped) Text("Swapped for this week only", style = MaterialTheme.typography.bodySmall)
            if (today in s.skipDates) Text("Today is a skip day: no alarms", style = MaterialTheme.typography.bodySmall)
            Text("Next week: ${Rotation.weekName(today.plusWeeks(1), s)}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {
                Store.update(ctx) { d ->
                    val cur = d.settings.swappedWeeks.filter { it >= idx - 1 }.toSet()
                    d.copy(settings = d.settings.copy(swappedWeeks = if (swapped) cur - idx else cur + idx))
                }
            }) { Text(if (swapped) "Undo swap" else "Swap this week") }
        }
    }
}

@Composable
private fun NextCard(next: List<com.alarmmeing.app.logic.Occurrence>, s: AppSettings) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Next alarm", style = MaterialTheme.typography.labelLarge)
            if (next.isEmpty()) {
                Text("Nothing scheduled", style = MaterialTheme.typography.titleMedium)
            } else {
                Text(Fmt.dayTime(next.first().atMillis, s.use24h), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(Planner.combinedLabel(next), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PermissionBanner(onFix: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(12.dp))
            Text(
                "Alarms may not ring until a few phone settings are allowed.",
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            TextButton(onClick = onFix) { Text("Fix") }
        }
    }
}

@Composable
private fun WelcomeCard(nav: (String) -> Unit, onImport: () -> Unit) {
    val ctx = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Welcome to AlarmMEing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Alarms that understand every-other-week schedules: custody weeks, rotating shifts, " +
                    "A/B school weeks. Turn on the two-week rotation, name your weeks, then set each alarm " +
                    "to ring on one week, the other, or both."
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    Store.update(ctx) { d -> d.copy(settings = d.settings.copy(rotationEnabled = true, onboarded = true)) }
                    nav("settings")
                }) { Text("Set up weeks") }
                OutlinedButton(onClick = onImport) { Text("Import") }
            }
            TextButton(onClick = {
                Store.update(ctx) { d -> d.copy(settings = d.settings.copy(onboarded = true)) }
            }) { Text("Just regular alarms for now") }
        }
    }
}
