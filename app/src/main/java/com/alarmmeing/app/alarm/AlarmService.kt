package com.alarmmeing.app.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Occurrence
import com.alarmmeing.app.logic.Planner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Foreground service that plays the alarm on the alarm volume stream until dismissed. */
class AlarmService : Service() {

    data class Ringing(
        val label: String,
        val soundUri: String,
        val vibrate: Boolean,
        val snoozeMinutes: Int,
        val atMillis: Long,
        val host: String = com.alarmmeing.app.model.DEFAULT_HOST,
    )

    companion object {
        const val ACTION_START = "com.alarmmeing.app.action.RING"
        const val EXTRA_LABEL = "label"
        const val EXTRA_SOUND = "sound"
        const val EXTRA_VIBRATE = "vibrate"
        const val EXTRA_SNOOZE = "snooze"
        const val EXTRA_AT = "at"
        const val EXTRA_HOST = "host"

        private val _state = MutableStateFlow<Ringing?>(null)
        val state: StateFlow<Ringing?> = _state.asStateFlow()

        fun start(ctx: Context, group: List<Occurrence>) {
            val first = group.first()
            val i = Intent(ctx, AlarmService::class.java).setAction(ACTION_START)
                .putExtra(EXTRA_LABEL, Planner.combinedLabel(group))
                .putExtra(EXTRA_SOUND, first.soundUri)
                .putExtra(EXTRA_VIBRATE, group.any { it.vibrate })
                .putExtra(EXTRA_SNOOZE, first.snoozeMinutes)
                .putExtra(EXTRA_AT, first.atMillis)
                .putExtra(EXTRA_HOST, first.host)
            ContextCompat.startForegroundService(ctx, i)
        }
    }

    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())
    private var volume = 1f
    private val autoStop = Runnable { stopSelf() }
    private val ramp = object : Runnable {
        override fun run() {
            volume = (volume + 0.06f).coerceAtMost(1f)
            runCatching { player?.setVolume(volume, volume) }
            if (volume < 1f) handler.postDelayed(this, 2000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val data = Store.load(this)
        val s = data.settings
        val r = Ringing(
            label = intent?.getStringExtra(EXTRA_LABEL) ?: "Alarm",
            soundUri = intent?.getStringExtra(EXTRA_SOUND) ?: s.defaultSoundUri,
            vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true,
            snoozeMinutes = intent?.getIntExtra(EXTRA_SNOOZE, s.defaultSnooze) ?: s.defaultSnooze,
            atMillis = intent?.getLongExtra(EXTRA_AT, System.currentTimeMillis()) ?: System.currentTimeMillis(),
            host = intent?.getStringExtra(EXTRA_HOST) ?: com.alarmmeing.app.model.DEFAULT_HOST,
        )
        stopOutput()
        _state.value = r // set before the notification so the ring screen sees it

        Notifs.ensureChannels(this)
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
        ServiceCompat.startForeground(this, Notifs.ID_RINGING, Notifs.ringing(this, r, s.use24h), type)

        showRingScreen()
        acquireWakeLock(s.autoStopMinutes)
        play(r, s.rampVolume)
        if (r.vibrate) vibrate()
        handler.removeCallbacks(autoStop)
        handler.postDelayed(autoStop, s.autoStopMinutes * 60_000L)
        return START_NOT_STICKY
    }

    /**
     * Android only opens the full-screen alarm by itself when the phone is locked or asleep.
     * While the phone is in use it shows a small pop-up instead, so with "Appear on top"
     * allowed we open the ring screen ourselves, like the built-in clock does.
     */
    private fun showRingScreen() {
        if (!runCatching { Perms.overlay(this) }.getOrDefault(false)) return
        runCatching {
            startActivity(
                Intent(this, com.alarmmeing.app.ui.RingActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            )
        }
    }

    private fun acquireWakeLock(minutes: Int) {
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        val pm = getSystemService(PowerManager::class.java)
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AlarmMEing:ring").apply {
            setReferenceCounted(false)
            acquire(minutes * 60_000L + 30_000L)
        }
    }

    private fun play(r: Ringing, ramp: Boolean) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val s = Store.load(this).settings
        for (uri in Sounds.candidates(this, r.soundUri, s)) {
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(attrs)
                mp.setDataSource(this, uri)
                mp.isLooping = true
                mp.prepare()
                volume = if (ramp) 0.12f else 1f
                mp.setVolume(volume, volume)
                mp.start()
                player = mp
                if (ramp) handler.postDelayed(this.ramp, 2000)
                return
            } catch (e: Exception) {
                runCatching { mp.release() }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) {
            getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator = v
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        runCatching { v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 900, 700), 0), attrs) }
    }

    private fun stopOutput() {
        handler.removeCallbacks(ramp)
        player?.let { p -> runCatching { p.stop() }; runCatching { p.release() } }
        player = null
        runCatching { vibrator?.cancel() }
        vibrator = null
    }

    override fun onDestroy() {
        stopOutput()
        handler.removeCallbacksAndMessages(null)
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        _state.value = null
        super.onDestroy()
    }
}
