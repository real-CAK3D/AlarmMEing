package com.alarmmeing.app.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.alarmmeing.app.R
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.ui.RingActivity

object Notifs {
    const val CH_RINGING = "ringing_v1"
    const val ID_RINGING = 42

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val ch = NotificationChannel(CH_RINGING, "Ringing alarms", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Shown while an alarm is ringing"
            setSound(null, null) // the app plays the sound itself on the alarm stream
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }
        nm.createNotificationChannel(ch)
    }

    fun ringing(ctx: Context, r: AlarmService.Ringing, h24: Boolean): Notification {
        val full = PendingIntent.getActivity(
            ctx, 10,
            Intent(ctx, RingActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val dismiss = PendingIntent.getBroadcast(
            ctx, 11,
            Intent(ctx, ActionReceiver::class.java).setAction(ActionReceiver.ACTION_DISMISS),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            ctx, 12,
            Intent(ctx, ActionReceiver::class.java).setAction(ActionReceiver.ACTION_SNOOZE)
                .putExtra(AlarmService.EXTRA_LABEL, r.label)
                .putExtra(AlarmService.EXTRA_SOUND, r.soundUri)
                .putExtra(AlarmService.EXTRA_VIBRATE, r.vibrate)
                .putExtra(AlarmService.EXTRA_SNOOZE, r.snoozeMinutes),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(ctx, CH_RINGING)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(r.label)
            .setContentText("Alarm · ${Fmt.time(r.atMillis, h24)}")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(full, true)
            .setContentIntent(full)
            .addAction(0, "Snooze ${r.snoozeMinutes} min", snooze)
            .addAction(0, "Dismiss", dismiss)
            .build()
    }
}
