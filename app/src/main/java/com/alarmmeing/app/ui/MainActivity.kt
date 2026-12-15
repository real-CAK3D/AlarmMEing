package com.alarmmeing.app.ui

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

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) exportTo(uri)
    }
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importFrom(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.load(this)
        Scheduler.reschedule(this)
        if (Build.VERSION.SDK_INT >= 33 && !Perms.notifications(this)) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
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
        runCatching {
            val text = contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                ?: error("empty file")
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
    val back: () -> Unit = {
        route = when {
            route.startsWith("rule/") -> "calendar"
            else -> "home"
        }
    }
    BackHandler(enabled = route != "home") { back() }

    val ringing by AlarmService.state.collectAsState()
    Box(Modifier.fillMaxSize()) {
        WonderBackground()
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
                r == "home" -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
                r.startsWith("edit/") -> EditAlarmScreen(data, r.removePrefix("edit/").takeIf { it != "new" }, onDone = back)
                r == "settings" -> SettingsScreen(data, onBack = back)
                r == "calendar" -> CalendarScreen(data, nav = { route = it }, onBack = back)
                r.startsWith("rule/") -> EditRuleScreen(data, r.removePrefix("rule/").takeIf { it != "new" }, onDone = back)
                r == "upcoming" -> UpcomingScreen(data, onBack = back)
                else -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
            }
        }
        ringing?.let { r -> RingingBar(r, Modifier.align(Alignment.BottomCenter)) }
    }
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
            GlassPill("Snooze", { AlarmActions.snooze(ctx, r.label, r.soundUri, r.vibrate, r.snoozeMinutes) }, height = 42.dp)
            Spacer(Modifier.width(8.dp))
            GoldButton("Stop", { AlarmActions.dismiss(ctx) }, height = 42.dp, fontSize = 15)
        }
    }
}
