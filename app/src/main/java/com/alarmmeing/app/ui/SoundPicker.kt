package com.alarmmeing.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import com.alarmmeing.app.alarm.Sounds
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.CustomSound
import com.alarmmeing.app.model.SYSTEM_DEFAULT_SOUND

private class Previewer {
    var player: MediaPlayer? = null
    var playing: String? = null

    fun toggle(ctx: android.content.Context, key: String?, s: AppSettings): String? {
        val k = key ?: "__default"
        stop()
        if (playing == k) { playing = null; return null }
        val uri = Sounds.previewUri(ctx, key, s) ?: return null
        val mp = MediaPlayer()
        return try {
            mp.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            )
            mp.setDataSource(ctx, uri)
            mp.isLooping = true
            mp.prepare()
            mp.start()
            player = mp
            playing = k
            k
        } catch (e: Exception) {
            runCatching { mp.release() }
            playing = null
            null
        }
    }

    fun stop() {
        player?.let { runCatching { it.stop() }; runCatching { it.release() } }
        player = null
    }
}

/** Pick from the phone's own alarm sounds, the app's built-in sounds, or your own audio files. */
@Composable
fun SoundPickerDialog(
    current: String?,
    settings: AppSettings,
    allowAppDefault: Boolean,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf(current) }
    var playing by remember { mutableStateOf<String?>(null) }
    val preview = remember { Previewer() }
    DisposableEffect(Unit) { onDispose { preview.stop() } }

    val audioPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val systemPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val uri = res.data?.let { IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java) }
            if (uri != null) {
                selected = if (uri == Settings.System.DEFAULT_ALARM_ALERT_URI) SYSTEM_DEFAULT_SOUND else uri.toString()
                if (uri.toString().contains("/external/")) {
                    audioPerm.launch(
                        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
                        else Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val name = runCatching {
                ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull()?.substringBeforeLast('.') ?: "My sound"
            Store.update(ctx, reschedule = false) { d ->
                d.copy(settings = d.settings.copy(customSounds = d.settings.customSounds + CustomSound(name, uri.toString())))
            }
            selected = uri.toString()
        }
    }

    val live by Store.flow.collectAsState()
    val custom = live.settings.customSounds

    @Composable
    fun Option(key: String?, name: String, removable: Boolean = false) {
        Row(Modifier.fillMaxWidth().tap { selected = key }, verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected == key, onClick = { selected = key })
            Text(name, modifier = Modifier.weight(1f))
            IconButton(onClick = { playing = preview.toggle(ctx, key, settings) }) {
                Icon(
                    if (playing == (key ?: "__default")) Icons.Default.Close else Icons.Default.PlayArrow,
                    contentDescription = "Preview",
                )
            }
            if (removable && key != null) {
                TextButton(onClick = {
                    Store.update(ctx, reschedule = false) { d ->
                        d.copy(settings = d.settings.copy(customSounds = d.settings.customSounds.filter { it.uri != key }))
                    }
                    if (selected == key) selected = SYSTEM_DEFAULT_SOUND
                }) { Text("Remove") }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alarm sound") },
        confirmButton = { TextButton(onClick = { onPick(selected); onDismiss() }) { Text("Use this sound") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (allowAppDefault) Option(null, Sounds.name(ctx, null, settings))
                Option(SYSTEM_DEFAULT_SOUND, "Phone's default alarm")
                val cur = selected
                if (cur != null && cur != SYSTEM_DEFAULT_SOUND && !cur.startsWith("builtin:") && custom.none { it.uri == cur }) {
                    Option(cur, Sounds.name(ctx, cur, settings))
                }
                Text("Built into AlarmMEing", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Sounds.builtIns.forEach { Option(it.key, it.name) }
                if (custom.isNotEmpty()) {
                    Text("Your sounds", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    custom.forEach { Option(it.uri, it.name, removable = true) }
                }
                OutlinedButton(
                    onClick = {
                        preview.stop(); playing = null
                        val i = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Phone alarm sounds")
                        selected?.takeIf { it.startsWith("content:") }?.let {
                            i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(it))
                        }
                        systemPicker.launch(i)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Choose from phone's alarm sounds…") }
                OutlinedButton(
                    onClick = { preview.stop(); playing = null; filePicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Add your own audio file…") }
            }
        },
    )
}
