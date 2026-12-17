package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.G
import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alarmmeing.app.alarm.AlarmActions
import com.alarmmeing.app.alarm.AlarmService
import com.alarmmeing.app.alarm.Perms
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import com.alarmmeing.app.ui.wonder.GlassCard
import com.alarmmeing.app.ui.wonder.Cinzel
import com.alarmmeing.app.ui.wonder.LocalSparkles
import com.alarmmeing.app.ui.wonder.SparkleLayer
import com.alarmmeing.app.ui.wonder.SparkleState
import com.alarmmeing.app.data.TaskerImport
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import com.alarmmeing.app.ui.wonder.GlassPill
import com.alarmmeing.app.ui.wonder.GoldButton
import com.alarmmeing.app.ui.wonder.ProvideWonderTime
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.WonderBackground
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alarmmeing.app.alarm.Scheduler
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.model.AppData
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_ROUTE = "route"
        /** Screen to open, set by notifications. */
        val startRoute = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    }

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) exportTo(uri)
    }
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importFrom(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.getStringExtra(EXTRA_ROUTE)?.let { startRoute.value = it }
        enableEdgeToEdge()
        Store.load(this)
        Scheduler.reschedule(this)
        if (Build.VERSION.SDK_INT >= 33 && !Perms.notifications(this)) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            ThemedSystemBars(this)
            AlarmTheme {
                ProvideWonderTime {
                App(
                    onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    onExport = { exportLauncher.launch("alarmmeing-backup.json") },
                )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(EXTRA_ROUTE)?.let { startRoute.value = it }
    }

    override fun onResume() {
        super.onResume()
        Scheduler.reschedule(this)
    }

    private fun exportTo(uri: Uri) {
        runCatching {
            val text = Store.load(this).toJson(includeSnoozes = false).toString(2)
            contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) }
        }.onSuccess { toast("Backup saved") }.onFailure { toast("Couldn't save: ${it.message}") }
    }

    private fun importFrom(uri: Uri) {
        val raw = runCatching {
            contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: error("empty file")
        }.getOrElse { toast("Couldn't open that file: ${it.message}"); return }
        if (TaskerImport.looksLikeTasker(raw)) {
            runCatching { TaskerImport.parse(raw) }
                .onSuccess { r ->
                    if (r.alarms.isEmpty()) toast("No “Set Alarm” actions found in that Tasker file")
                    else ImportBus.pending.value = r
                }
                .onFailure { toast("Couldn't read that Tasker file: ${it.message}") }
            return
        }
        runCatching {
            val text = raw
            val json = JSONObject(text)
            require(json.has("alarms") || json.has("settings")) { "not an AlarmMEing file" }
            val imported = AppData.fromJson(json)
            Store.update(this) { cur ->
                imported.copy(
                    snoozes = cur.snoozes,
                    settings = imported.settings.copy(
                        onboarded = true,
                        customSounds = (cur.settings.customSounds + imported.settings.customSounds).distinctBy { it.uri },
                    ),
                )
            }
            imported
        }.onSuccess { toast("Imported ${it.alarms.size} alarms") }
            .onFailure { toast("Couldn't import: ${it.message}") }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}

@Composable
fun App(onImport: () -> Unit, onExport: () -> Unit) {
    val data by Store.flow.collectAsState()
    var route by rememberSaveable { mutableStateOf("home") }
    // Where the alarm editor was opened from, so Back returns there.
    var editFrom by rememberSaveable { mutableStateOf("home") }
    val go: (String) -> Unit = { to ->
        if (to.startsWith("edit/")) editFrom = if (route.startsWith("edit/")) editFrom else route
        route = to
    }
    val back: () -> Unit = {
        route = when {
            route.startsWith("rule/") -> "calendar"
            route.startsWith("edit/") -> editFrom
            else -> "home"
        }
    }
    BackHandler(enabled = route != "home") { back() }
    val startAt by MainActivity.startRoute.collectAsState()
    androidx.compose.runtime.LaunchedEffect(startAt) {
        startAt?.let { route = it; MainActivity.startRoute.value = null }
    }

    val ringing by AlarmService.state.collectAsState()
    val sparkles = remember { SparkleState() }
    val pendingTasker by ImportBus.pending.collectAsState()
    CompositionLocalProvider(LocalSparkles provides sparkles) {
    Box(Modifier.fillMaxSize()) {
        // Changing theme cross-fades one world into the next.
        androidx.compose.animation.Crossfade(Themes.current.id, animationSpec = tween(800), label = "theme") { id ->
            WonderBackground(themeId = id)
        }
        // "Drink me" / "Eat me": screens shrink away and grow in.
        AnimatedContent(
            targetState = route,
            transitionSpec = {
                val deeper = targetState != "home" && !(initialState.startsWith("rule/") && targetState == "calendar")
                (fadeIn(tween(380)) + scaleIn(tween(460), initialScale = if (deeper) 0.86f else 1.12f)) togetherWith
                    (fadeOut(tween(260)) + scaleOut(tween(380), targetScale = if (deeper) 1.12f else 0.86f))
            },
            label = "route",
        ) { r ->
            when {
                r == "home" -> HomeScreen(data, nav = go, onImport = onImport, onExport = onExport)
                r == "alarms" -> AlarmsScreen(data, nav = go, onBack = back)
                r.startsWith("edit/") -> EditAlarmScreen(data, r.removePrefix("edit/").takeIf { it != "new" }, onDone = back)
                r == "settings" -> SettingsScreen(data, onBack = back)
                r == "calendar" -> CalendarScreen(data, nav = go, onBack = back)
                r.startsWith("rule/") -> EditRuleScreen(data, r.removePrefix("rule/").takeIf { it != "new" }, onDone = back)
                r == "upcoming" -> UpcomingScreen(data, onBack = back)
                else -> HomeScreen(data, nav = go, onImport = onImport, onExport = onExport)
            }
        }
        ringing?.let { r -> RingingBar(r, Modifier.align(Alignment.BottomCenter)) }
        SparkleLayer(sparkles)
    }
    }
    pendingTasker?.let { r -> TaskerImportDialog(r, onDone = { ImportBus.pending.value = null }) }
}

/** Hands a parsed Tasker file from the activity to the UI. */
object ImportBus {
    val pending = MutableStateFlow<TaskerImport.Result?>(null)
}

@Composable
private fun TaskerImportDialog(r: TaskerImport.Result, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val a = r.weekAName ?: "Week A"
    val b = r.weekBName ?: "Week B"
    fun apply(replace: Boolean) {
        Store.update(ctx) { d ->
            val st = if (r.usesRotation) d.settings.copy(
                rotationEnabled = true, weekAName = a, weekBName = b,
                anchorDate = r.anchor, swappedWeeks = emptySet(), onboarded = true,
            ) else d.settings.copy(onboarded = true)
            d.copy(alarms = if (replace) r.alarms else d.alarms + r.alarms, settings = st)
        }
        Toast.makeText(ctx, "Imported ${r.alarms.size} alarms from Tasker", Toast.LENGTH_LONG).show()
        onDone()
    }
    val thisWeek = if (r.usesRotation) {
        val idx = java.time.temporal.ChronoUnit.WEEKS.between(r.anchor, java.time.LocalDate.now().minusDays((java.time.LocalDate.now().dayOfWeek.value - 1).toLong()))
        if (idx % 2 == 0L) a else b
    } else null
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text("Through from Tasker", fontFamily = Cinzel, fontWeight = FontWeight.Bold, color = W.gold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Found ${r.alarms.size} alarms (from ${r.setAlarmActions} Set Alarm actions):")
                if (r.usesRotation) {
                    Text("${G.a}  ${r.countA} for “$a”", color = W.cream)
                    Text("${G.b}  ${r.countB} for “$b”", color = W.cream)
                }
                if (r.countEvery > 0) Text("${G.c}  ${r.countEvery} every week", color = W.cream)
                if (thisWeek != null) Text(
                    "Using your Tasker even/odd weeks, this week is “$thisWeek”. If that's wrong, tap “Swap this week” or fix it in Settings.",
                    color = W.textDim, fontSize = 13.sp,
                )
                Text("Your Tasker profile can be switched off once you've checked these ring.", color = W.textDim, fontSize = 13.sp)
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = { apply(replace = true) }) { Text("Replace my alarms") }
                TextButton(onClick = { apply(replace = false) }) { Text("Add to my alarms") }
            }
        },
        dismissButton = { TextButton(onClick = onDone) { Text("Cancel") } },
    )
}

/** Always-available way to stop a ringing alarm from inside the app. */
@Composable
private fun RingingBar(r: AlarmService.Ringing, modifier: Modifier) {
    val ctx = LocalContext.current
    GlassCard(
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
        tint = W.rose, glow = W.rose, padding = 12.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⏰ ${r.label}", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = W.cream, maxLines = 2)
            GlassPill("Snooze", { AlarmActions.snooze(ctx, r.label, r.soundUri, r.vibrate, r.snoozeMinutes, r.host) }, height = 42.dp)
            Spacer(Modifier.width(8.dp))
            GoldButton("Stop", { AlarmActions.dismiss(ctx) }, height = 42.dp, fontSize = 15)
        }
    }
}
