@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.G
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import com.alarmmeing.app.ui.wonder.Fraunces
import com.alarmmeing.app.ui.wonder.Host
import com.alarmmeing.app.ui.wonder.HostPortrait
import com.alarmmeing.app.ui.wonder.Tagline
import com.alarmmeing.app.ui.wonder.glass
import com.alarmmeing.app.ui.wonder.wonderClick
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import com.alarmmeing.app.ui.wonder.GlassPill
import com.alarmmeing.app.ui.wonder.GoldButton
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.PocketWatch
import com.alarmmeing.app.ui.wonder.W
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.alarm.Sounds
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.WeekMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

@Composable
fun EditAlarmScreen(data: AppData, id: String?, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    val original = remember(id) { data.alarms.firstOrNull { it.id == id } }
    var a by remember(id) { mutableStateOf(original ?: Alarm()) }
    var showTime by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var showSound by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showPause by remember { mutableStateOf(false) }
    var showEnd by remember { mutableStateOf(false) }

    val valid = a.date != null || a.days.isNotEmpty()

    fun save(alarm: Alarm) {
        Store.update(ctx) { d ->
            val exists = d.alarms.any { it.id == alarm.id }
            d.copy(
                alarms = if (exists) d.alarms.map { if (it.id == alarm.id) alarm else it } else d.alarms + alarm,
                settings = d.settings.copy(onboarded = true),
            )
        }
    }

    WScaffold(
        topBar = {
            BackTopBar(if (original == null) "New alarm" else "Edit alarm", onBack = onDone) {
                TextButton(enabled = valid, onClick = { save(a); onDone() }) { Text("Save") }
            }
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().tap { showTime = true }.padding(top = 4.dp, bottom = 8.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                PocketWatch(Modifier.size(210.dp), hour = a.hour, minute = a.minute)
                Text(
                    Fmt.time(a.hour, a.minute, s.use24h), fontFamily = Fraunces, fontSize = 52.sp,
                    fontWeight = FontWeight.Light, color = W.text,
                )
                Text("tap the watch to change the time", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim)
            }
            OutlinedTextField(
                value = a.label,
                onValueChange = { a = a.copy(label = it) },
                label = { Text("Label") },
                placeholder = { Text("Wake up, School run, Work…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            SectionTitle("Repeat")
            val oneTime = a.date != null
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !oneTime,
                    onClick = { a = a.copy(date = null) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    label = { Text("Days of the week") },
                )
                SegmentedButton(
                    selected = oneTime,
                    onClick = { if (!oneTime) a = a.copy(date = LocalDate.now().plusDays(1)) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    label = { Text("One date") },
                )
            }
            if (!oneTime) {
                DayPicker(a.days, s) { a = a.copy(days = it) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { a = a.copy(days = DayOfWeek.values().filter { it.value <= 5 }.toSet()) }) { Text("Weekdays") }
                    TextButton(onClick = { a = a.copy(days = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) }) { Text("Weekends") }
                    TextButton(onClick = { a = a.copy(days = DayOfWeek.values().toSet()) }) { Text("Every day") }
                }
                if (a.days.isEmpty()) Text("Pick at least one day", color = MaterialTheme.colorScheme.error)

                if (s.rotationEnabled) {
                    SectionTitle("Which weeks")
                    WeekSelector(a.weeks, s) { a = a.copy(weeks = it) }
                    Text(
                        when (a.weeks) {
                            WeekMode.EVERY -> "Rings every week."
                            else -> "Rings only during ${Rotation.label(a.weeks, s)}. This week is ${Rotation.weekName(LocalDate.now(), s)}."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                OutlinedButton(onClick = { showDate = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(Fmt.date(a.date ?: LocalDate.now()))
                }
                Text(
                    "Rings once, then switches itself off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionTitle("Sound & snooze")
            WItem(
                headlineContent = { Text("Sound") },
                supportingContent = { Text(Sounds.name(ctx, a.soundUri, s)) },
                modifier = Modifier.tap { showSound = true },
            )
            SwitchRow("Vibrate", a.vibrate) { a = a.copy(vibrate = it) }
            ChoiceRow(
                title = "Snooze length",
                value = a.snoozeMinutes,
                options = listOf(null, 5, 9, 10, 15, 20, 30),
                label = { m -> if (m == null) "App default (${s.defaultSnooze} min)" else "$m min" },
                onPick = { a = a.copy(snoozeMinutes = it) },
            )

            if (a.date == null) {
                SectionTitle("Skip & pause", suit = "${G.b}")
                val today = LocalDate.now()
                val nextDate = remember(a.days, a.weeks, a.pausedUntil, a.endDate, a.hour, a.minute, s) {
                    Planner.nextDateIgnoringSkips(a, s, System.currentTimeMillis())
                }
                val upcomingSkips = a.skipDates.filter { !it.isBefore(today) }.sorted()
                if (nextDate != null) {
                    val skipped = nextDate in a.skipDates
                    GlassPill(
                        if (skipped) "↺  Un-skip ${Fmt.shortDate(nextDate)}" else "Skip next ring: ${Fmt.shortDate(nextDate)}",
                        onClick = { a = a.copy(skipDates = if (skipped) a.skipDates - nextDate else a.skipDates.filter { !it.isBefore(today) }.toSet() + nextDate) },
                        modifier = Modifier.fillMaxWidth(), selected = skipped, accent = W.rose,
                    )
                }
                if (upcomingSkips.isNotEmpty()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        upcomingSkips.forEach { d ->
                            GlassPill("✕  ${Fmt.shortDate(d)}", { a = a.copy(skipDates = a.skipDates - d) }, height = 36.dp, fontSize = 13)
                        }
                    }
                    Text("Skipped days. Tap one to ring again that day.", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim)
                }
                WItem(
                    headlineContent = { Text("Pause until") },
                    supportingContent = {
                        Text(a.pausedUntil?.takeIf { it.isAfter(today) }?.let { "Silent until ${Fmt.shortDate(it)}, rings again from then" } ?: "Not paused", color = W.gold)
                    },
                    trailingContent = { if (a.pausedUntil != null) TextButton(onClick = { a = a.copy(pausedUntil = null) }) { Text("Clear") } },
                    modifier = Modifier.tap { showPause = true },
                )
                WItem(
                    headlineContent = { Text("Last day") },
                    supportingContent = { Text(a.endDate?.let { "Stops after ${Fmt.shortDate(it)}" } ?: "No end date", color = W.gold) },
                    trailingContent = { if (a.endDate != null) TextButton(onClick = { a = a.copy(endDate = null) }) { Text("Clear") } },
                    modifier = Modifier.tap { showEnd = true },
                )
            }

            if (Themes.current.id == "wonderland") {
            SectionTitle("Who wakes you", suit = "${G.d}")
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Host.values().forEach { h ->
                    val sel = Host.of(a.host) == h
                    val grow by animateFloatAsState(if (sel) 1.06f else 1f, spring(dampingRatio = 0.45f, stiffness = 400f), label = "host")
                    Column(
                        Modifier
                            .width(98.dp)
                            .graphicsLayer { scaleX = grow; scaleY = grow }
                            .wonderClick(accent = h.accent) { a = a.copy(host = h.key) }
                            .glass(corner = 20.dp, tint = if (sel) h.accent else Color.White, glow = if (sel) h.accent else null)
                            .then(if (sel) Modifier.border(1.5.dp, W.gold, RoundedCornerShape(20.dp)) else Modifier)
                            .padding(8.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    ) {
                        HostPortrait(h, Modifier.size(72.dp))
                        Text(
                            h.title, fontFamily = Outfit, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            color = if (sel) W.gold else W.text, textAlign = TextAlign.Center, maxLines = 2,
                        )
                    }
                }
            }
            Tagline(Host.of(a.host).quote)
            }

            if (original != null) {
                SectionTitle("More")
                if (s.rotationEnabled && a.date == null && a.weeks != WeekMode.EVERY) {
                    val other = if (a.weeks == WeekMode.WEEK_A) WeekMode.WEEK_B else WeekMode.WEEK_A
                    GlassPill(
                        "Save + copy to ${Rotation.label(other, s)}",
                        onClick = { save(a); save(a.copy(id = UUID.randomUUID().toString(), weeks = other)); onDone() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                GlassPill(
                    "Save + duplicate",
                    onClick = { save(a); save(a.copy(id = UUID.randomUUID().toString())); onDone() },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Delete alarm") }
            }
            if (valid) {
                Spacer(Modifier.height(12.dp))
                GoldButton("Save alarm", onClick = { save(a); onDone() }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (showTime) TimePick(a.hour, a.minute, s.use24h, onPick = { h, m -> a = a.copy(hour = h, minute = m) }, onDismiss = { showTime = false })
    if (showPause) DatePick(a.pausedUntil ?: LocalDate.now().plusWeeks(1), onPick = { a = a.copy(pausedUntil = it) }, onDismiss = { showPause = false })
    if (showEnd) DatePick(a.endDate ?: LocalDate.now().plusMonths(1), onPick = { a = a.copy(endDate = it) }, onDismiss = { showEnd = false })
    if (showDate) DatePick(a.date ?: LocalDate.now(), onPick = { a = a.copy(date = it) }, onDismiss = { showDate = false })
    if (showSound) SoundPickerDialog(
        current = a.soundUri,
        settings = s,
        allowAppDefault = true,
        onPick = { a = a.copy(soundUri = it) },
        onDismiss = { showSound = false },
    )
    if (confirmDelete) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Delete this alarm?") },
        text = { Text("${Fmt.time(a.hour, a.minute, s.use24h)} ${a.label}") },
        confirmButton = {
            TextButton(onClick = {
                Store.update(ctx) { d -> d.copy(alarms = d.alarms.filter { it.id != a.id }) }
                confirmDelete = false
                onDone()
            }) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
    )
}
