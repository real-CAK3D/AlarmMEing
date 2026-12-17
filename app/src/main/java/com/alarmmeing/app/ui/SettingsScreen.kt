@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.G
import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.alarmmeing.app.alarm.AlarmActions
import com.alarmmeing.app.alarm.Perms
import com.alarmmeing.app.alarm.Health
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.alarm.Sounds
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.AppSettings
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun SettingsScreen(data: AppData, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    fun set(fn: (AppSettings) -> AppSettings) = Store.update(ctx) { d -> d.copy(settings = fn(d.settings)) }

    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }

    var nameA by remember { mutableStateOf(s.weekAName) }
    var nameB by remember { mutableStateOf(s.weekBName) }
    var pickAnchor by remember { mutableStateOf(false) }
    var addSkip by remember { mutableStateOf(false) }
    var pickSound by remember { mutableStateOf(false) }
    var pickHeadsUp by remember { mutableStateOf(false) }

    WScaffold(topBar = { BackTopBar("Settings", onBack) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // ---------- Theme ----------
            SectionTitle("Theme", suit = "${G.c}")
            ThemePicker(s.theme) { id -> set { it.copy(theme = id) } }
            // ---------- Rotation ----------
            SectionTitle("Every-other-week rotation", suit = "${G.a}")
            GlassGroup { Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SwitchRow(
                "Two-week rotation", s.rotationEnabled,
                "Alarms can ring on one week, the other, or both",
            ) { v -> set { it.copy(rotationEnabled = v, onboarded = true) } }

            if (s.rotationEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameA, onValueChange = { nameA = it }, label = { Text("Week A name") },
                        singleLine = true, modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = nameB, onValueChange = { nameB = it }, label = { Text("Week B name") },
                        singleLine = true, modifier = Modifier.weight(1f),
                    )
                }
                if (nameA.trim() != s.weekAName || nameB.trim() != s.weekBName) {
                    Button(onClick = {
                        set { it.copy(weekAName = nameA.trim().ifBlank { "Week A" }, weekBName = nameB.trim().ifBlank { "Week B" }) }
                    }) { Text("Save names") }
                }
                val today = LocalDate.now()
                WItem(
                    headlineContent = { Text("This week is ${Rotation.weekName(today, s)}") },
                    supportingContent = {
                        Text("Counted from ${Fmt.date(s.anchorDate)} (a ${s.weekAName} week). Tap to change.")
                    },
                    modifier = Modifier.tap { pickAnchor = true },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { set { it.copy(anchorDate = today, swappedWeeks = emptySet()) } }) {
                        Text("This is ${s.weekAName}")
                    }
                    OutlinedButton(onClick = { set { it.copy(anchorDate = today.minusWeeks(1), swappedWeeks = emptySet()) } }) {
                        Text("This is ${s.weekBName}")
                    }
                }
                ChoiceRow(
                    title = "Weeks start on",
                    value = s.weekStart,
                    options = listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY, DayOfWeek.SATURDAY),
                    label = { it.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault()) },
                    onPick = { v -> set { it.copy(weekStart = v) } },
                )
            }

            // ---------- Skip days ----------
            } }
            SectionTitle("Skip days", suit = "${G.d}")
            GlassGroup { Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val skips = s.skipDates.filter { !it.isBefore(LocalDate.now()) }.sorted()
            if (skips.isEmpty()) Text("No skip days. Alarms ring as normal.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            skips.forEach { d ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Fmt.date(d), modifier = Modifier.weight(1f))
                    IconButton(onClick = { set { it.copy(skipDates = it.skipDates - d) } }) {
                        Icon(Icons.Default.Close, contentDescription = "Remove")
                    }
                }
            }
            OutlinedButton(onClick = { addSkip = true }) { Text("Add a skip day") }

            // ---------- Sound ----------
            } }
            SectionTitle("Ringing", suit = "${G.c}")
            GlassGroup { Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WItem(
                headlineContent = { Text("Default sound") },
                supportingContent = { Text(Sounds.name(ctx, s.defaultSoundUri, s)) },
                modifier = Modifier.tap { pickSound = true },
            )
            SwitchRow("Gentle start", s.rampVolume, "Volume rises over about 30 seconds") { v -> set { it.copy(rampVolume = v) } }
            ChoiceRow("Default snooze", s.defaultSnooze, listOf(5, 9, 10, 15, 20, 30), { "$it min" }) { v -> set { it.copy(defaultSnooze = v) } }
            ChoiceRow("Stop ringing after", s.autoStopMinutes, listOf(1, 3, 5, 10, 15, 20, 30), { "$it min" }) { v -> set { it.copy(autoStopMinutes = v) } }
            ChoiceRow(
                "Evening heads-up", s.headsUp, listOf("week", "daily", "off"),
                {
                    when (it) {
                        "week" -> "The night before your week changes"
                        "daily" -> "Every evening before an alarm day"
                        else -> "Off (still warns if alarms can't be heard)"
                    }
                },
            ) { v -> set { it.copy(headsUp = v) } }
            if (s.headsUp != "off") WItem(
                headlineContent = { Text("Heads-up time") },
                supportingContent = { Text(Fmt.time(s.headsUpMinute, s.use24h), color = W.gold) },
                modifier = Modifier.tap { pickHeadsUp = true },
            )
            SwitchRow("24-hour clock", s.use24h) { v -> set { it.copy(use24h = v) } }
            OutlinedButton(onClick = {
                AlarmActions.test(ctx, 10)
                Toast.makeText(ctx, "Test alarm in 10 seconds. Try locking the screen.", Toast.LENGTH_LONG).show()
            }) { Text("Test alarm in 10 seconds") }

            // ---------- Phone settings ----------
            } }
            SectionTitle("Alarm health", suit = "${G.b}")
            GlassGroup { Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val t = tick // re-read after returning from system screens
            val (vol, maxVol) = remember(t) { Health.volume(ctx) }
            PermRow(
                "Alarm volume" + if (maxVol > 0) " · ${vol * 100 / maxVol}%" else "",
                if (vol == 0) "It's off: alarms would ring silently" else "Alarms play at this volume",
                vol > 0, fixLabel = "Turn up",
            ) { Health.raiseVolume(ctx); tick++ }
            val dnd = remember(t) { Health.dndBlocksAlarms(ctx) }
            PermRow(
                "Do Not Disturb",
                if (dnd) "Set to block alarms right now" else "Alarms can get through",
                !dnd, fixLabel = "Open",
            ) { runCatching { ctx.startActivity(Health.dndSettings()) }.onFailure { ctx.startActivity(Health.soundSettings()) } }
            PermRow("Notifications", "Needed to show the ringing alarm", t >= 0 && Perms.notifications(ctx)) {
                if (Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                else ctx.startActivity(Perms.notificationSettings(ctx))
            }
            PermRow("Alarms & reminders", "Lets alarms ring at the exact minute", Perms.exactAlarms(ctx)) {
                runCatching { ctx.startActivity(Perms.exactAlarmIntent(ctx)) }
            }
            PermRow("Full-screen alarm", "Shows the alarm over the lock screen", Perms.fullScreen(ctx)) {
                runCatching { ctx.startActivity(Perms.fullScreenIntent(ctx)) }
            }
            PermRow("Appear on top", "Opens the alarm screen even while you're using your phone", Perms.overlay(ctx)) {
                runCatching { ctx.startActivity(Perms.overlayIntent(ctx)) }.onFailure { ctx.startActivity(Perms.appDetails(ctx)) }
            }
            PermRow(
                "Battery: unrestricted", "Stops Samsung from putting AlarmMEing to sleep (recommended)",
                Perms.battery(ctx),
            ) {
                runCatching { ctx.startActivity(Perms.batteryIntent(ctx)) }
                    .onFailure { ctx.startActivity(Perms.appDetails(ctx)) }
            }
            Text(
                "On Samsung phones also check Settings → Battery → Background usage limits, and make sure " +
                    "AlarmMEing is not in Sleeping or Deep sleeping apps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { ctx.startActivity(Perms.appDetails(ctx).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }) {
                Text("Open app info")
            }
            } }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (pickHeadsUp) TimePick(s.headsUpMinute / 60, s.headsUpMinute % 60, s.use24h, onPick = { h, m -> set { it.copy(headsUpMinute = h * 60 + m) } }, onDismiss = { pickHeadsUp = false })
    if (pickAnchor) DatePick(s.anchorDate, onPick = { d -> set { it.copy(anchorDate = d, swappedWeeks = emptySet()) } }, onDismiss = { pickAnchor = false })
    if (addSkip) DatePick(LocalDate.now(), onPick = { d -> set { it.copy(skipDates = it.skipDates.filter { x -> !x.isBefore(LocalDate.now()) }.toSet() + d) } }, onDismiss = { addSkip = false })
    if (pickSound) SoundPickerDialog(
        current = s.defaultSoundUri, settings = s, allowAppDefault = false,
        onPick = { v -> if (v != null) set { it.copy(defaultSoundUri = v) } },
        onDismiss = { pickSound = false },
    )
}

@Composable
private fun PermRow(title: String, why: String, ok: Boolean, fixLabel: String = "Allow", onFix: () -> Unit) {
    WItem(
        leadingContent = {
            Icon(
                if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        },
        headlineContent = { Text(title) },
        supportingContent = { Text(why) },
        trailingContent = { if (!ok) TextButton(onClick = onFix) { Text(fixLabel) } },
    )
}
