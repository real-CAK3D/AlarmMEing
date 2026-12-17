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
    const val CH_BACKUP = "backup_v1"
    const val CH_HEADS_UP = "heads_up_v1"
    const val CH_MISSED = "missed_v1"
    const val ID_BACKUP = 43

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
        val backup = NotificationChannel(CH_BACKUP, "Backup alarm", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Used only if the normal alarm screen can't start"
            setSound(
                android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI,
                android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ALARM).build(),
            )
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }
        nm.createNotificationChannel(backup)
        nm.createNotificationChannel(
            NotificationChannel(CH_HEADS_UP, "Evening heads-up", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "The evening before your week changes, and warnings if tomorrow's alarms might not be heard"
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_MISSED, "Missed alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alarms that couldn't ring because the phone was off"
            }
        )
    }

    /** Last-resort alarm: a notification that plays the phone's alarm sound itself. */
    fun backupAlarm(ctx: Context, label: String) {
        ensureChannels(ctx)
        val open = PendingIntent.getActivity(
            ctx, 13, Intent(ctx, com.alarmmeing.app.ui.MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CH_BACKUP)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(label)
            .setContentText("Alarm")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT
        runCatching { ctx.getSystemService(NotificationManager::class.java).notify(ID_BACKUP, n) }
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
                .putExtra(AlarmService.EXTRA_SNOOZE, r.snoozeMinutes)
                .putExtra(AlarmService.EXTRA_HOST, r.host),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(ctx, CH_RINGING)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(r.label)
            .setContentText("Alarm · ${Fmt.time(r.atMillis, h24)} · tap to open")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(full, true)
            .setContentIntent(full)
            .addAction(0, "Dismiss", dismiss)
            .addAction(0, "Snooze ${r.snoozeMinutes} min", snooze)
            .build()
    }
}
