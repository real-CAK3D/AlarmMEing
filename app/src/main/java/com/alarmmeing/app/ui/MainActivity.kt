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
import com.alarmmeing.app.alarm.Perms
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

    when {
        route == "home" -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
        route.startsWith("edit/") -> EditAlarmScreen(data, route.removePrefix("edit/").takeIf { it != "new" }, onDone = back)
        route == "settings" -> SettingsScreen(data, onBack = back)
        route == "calendar" -> CalendarScreen(data, nav = { route = it }, onBack = back)
        route.startsWith("rule/") -> EditRuleScreen(data, route.removePrefix("rule/").takeIf { it != "new" }, onDone = back)
        route == "upcoming" -> UpcomingScreen(data, onBack = back)
        else -> HomeScreen(data, nav = { route = it }, onImport = onImport, onExport = onExport)
    }
}
