package com.alarmmeing.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.ui.MainActivity
import com.alarmmeing.app.widget.NextAlarmWidget

/**
 * Only the single next ring time is handed to Android, using setAlarmClock(): the same
 * API real clock apps use. It survives Doze and battery saver and shows in the status bar.
 * After every ring, boot, time change or edit the next one is worked out again.
 */
object Scheduler {
    const val ACTION_FIRE = "com.alarmmeing.app.action.FIRE"
    const val ACTION_REFRESH = "com.alarmmeing.app.action.REFRESH"
    const val ACTION_HEADS_UP = "com.alarmmeing.app.action.HEADS_UP"
    const val EXTRA_AT = "at"

    fun canExact(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        return ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    private fun firePending(ctx: Context, at: Long): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 100,
            Intent(ctx, AlarmReceiver::class.java).setAction(ACTION_FIRE).putExtra(EXTRA_AT, at),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun refreshPending(ctx: Context): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 101,
            Intent(ctx, AlarmReceiver::class.java).setAction(ACTION_REFRESH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    @Synchronized
    fun reschedule(context: Context, after: Long = System.currentTimeMillis()) {
        val ctx = context.applicationContext
        val am = ctx.getSystemService(AlarmManager::class.java)
        val data = Store.load(ctx)
        val next = runCatching { Planner.nextGroup(ctx, data, after) }.getOrDefault(emptyList())

        if (next.isEmpty()) {
            am.cancel(firePending(ctx, 0))
        } else {
            val at = next.first().atMillis
            val pi = firePending(ctx, at)
            try {
                if (canExact(ctx)) {
                    val show = PendingIntent.getActivity(
                        ctx, 102, Intent(ctx, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
                }
            } catch (e: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        }

        // Calendar events can change at any time, so look again roughly every hour.
        val refresh = refreshPending(ctx)
        if (data.rules.any { it.enabled }) {
            am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + AlarmManager.INTERVAL_HOUR,
                AlarmManager.INTERVAL_HOUR, refresh,
            )
        } else {
            am.cancel(refresh)
        }

        // Evening heads-up (inexact is fine for this).
        val headsUp = PendingIntent.getBroadcast(
            ctx, 104, Intent(ctx, AlarmReceiver::class.java).setAction(ACTION_HEADS_UP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val hu = runCatching { HeadsUp.nextCheckTime(data, System.currentTimeMillis()) }.getOrNull()
        if (hu == null) am.cancel(headsUp) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, hu, headsUp)

        HeadsUp.markAlive(ctx)
        runCatching { NextAlarmWidget.updateAll(ctx) }
    }
}
