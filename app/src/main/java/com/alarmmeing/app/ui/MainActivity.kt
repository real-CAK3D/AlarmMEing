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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
                App(
                    onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    onExport = { exportLauncher.launch("alarmmeing-backup.json") },
                )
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
        when {
            route == "home" -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
            route.startsWith("edit/") -> EditAlarmScreen(data, route.removePrefix("edit/").takeIf { it != "new" }, onDone = back)
            route == "settings" -> SettingsScreen(data, onBack = back)
            route == "calendar" -> CalendarScreen(data, nav = { route = it }, onBack = back)
            route.startsWith("rule/") -> EditRuleScreen(data, route.removePrefix("rule/").takeIf { it != "new" }, onDone = back)
            route == "upcoming" -> UpcomingScreen(data, onBack = back)
            else -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
        }
        ringing?.let { r -> RingingBar(r, Modifier.align(Alignment.BottomCenter)) }
    }
}

/** Always-available way to stop a ringing alarm from inside the app. */
@Composable
private fun RingingBar(r: AlarmService.Ringing, modifier: Modifier) {
    val ctx = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Ringing: ${r.label}", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            TextButton(onClick = { AlarmActions.snooze(ctx, r.label, r.soundUri, r.vibrate, r.snoozeMinutes) }) { Text("Snooze") }
            Button(onClick = { AlarmActions.dismiss(ctx) }) { Text("Stop") }
        }
    }
}
