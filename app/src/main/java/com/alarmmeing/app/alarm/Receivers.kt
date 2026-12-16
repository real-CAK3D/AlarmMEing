package com.alarmmeing.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Kind
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.model.SYSTEM_DEFAULT_SOUND
import com.alarmmeing.app.model.Snooze

/** Fired by AlarmManager at ring time (and hourly for calendar refresh). */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Scheduler.ACTION_HEADS_UP) {
            runCatching { HeadsUp.fire(ctx) }
            Scheduler.reschedule(ctx)
            return
        }
        if (intent.action != Scheduler.ACTION_FIRE) {
            Scheduler.reschedule(ctx)
            return
        }
        val now = System.currentTimeMillis()
        val at = intent.getLongExtra(Scheduler.EXTRA_AT, now)
        var after = maxOf(now, at)
        try {
            val data = Store.load(ctx)
            val group = runCatching { Planner.nextGroup(ctx, data, at - 1000) }.getOrDefault(emptyList())
            if (group.isEmpty() || group.first().atMillis > at + 30_000L) return
            // Everything in the group rings now, so plan from the last item in it.
            after = maxOf(now, group.maxOf { it.atMillis })
            try {
                AlarmService.start(ctx, group)
            } catch (e: Exception) {
                Notifs.backupAlarm(ctx, Planner.combinedLabel(group))
            }
            val firedSnoozes = group.filter { it.kind == Kind.SNOOZE }.map { it.sourceId }.toSet()
            val firedAlarms = group.filter { it.kind == Kind.ALARM }.map { it.sourceId }.toSet()
            Store.update(ctx, reschedule = false) { d ->
                d.copy(
                    snoozes = d.snoozes.filter { it.id !in firedSnoozes && it.atMillis > now - 60_000L },
                    // One-time (specific date) alarms switch themselves off after ringing.
                    alarms = d.alarms.map { if (it.id in firedAlarms && it.date != null) it.copy(enabled = false) else it },
                )
            }
        } catch (e: Exception) {
            // Never let one failure stop future alarms from being scheduled.
        } finally {
            runCatching { Scheduler.reschedule(ctx, after = after) }
        }
    }
}

/** Reboot, app update, clock or time-zone change, exact-alarm permission granted. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED) {
            runCatching { HeadsUp.reportMissed(ctx) }
        }
        Scheduler.reschedule(ctx)
    }
}

/** Snooze / Dismiss buttons on the ringing notification. */
class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            ACTION_DISMISS -> AlarmActions.dismiss(ctx)
            ACTION_SKIP -> {
                val id = intent.getStringExtra(EXTRA_ALARM_ID) ?: return
                val date = intent.getStringExtra(EXTRA_DATE)?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() } ?: return
                Store.update(ctx) { d -> d.copy(alarms = d.alarms.map { if (it.id == id) it.copy(skipDates = it.skipDates + date) else it }) }
                cancelHeadsUp(ctx)
                android.widget.Toast.makeText(ctx, "Skipped. It rings as normal after that.", android.widget.Toast.LENGTH_LONG).show()
            }
            ACTION_SWAP -> {
                val date = intent.getStringExtra(EXTRA_DATE)?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() } ?: return
                Store.update(ctx) { d ->
                    val idx = com.alarmmeing.app.logic.Rotation.weekIndex(date, d.settings)
                    val cur = d.settings.swappedWeeks
                    d.copy(settings = d.settings.copy(swappedWeeks = if (idx in cur) cur - idx else cur + idx))
                }
                cancelHeadsUp(ctx)
                android.widget.Toast.makeText(ctx, "Next week swapped", android.widget.Toast.LENGTH_LONG).show()
            }
            ACTION_SNOOZE -> AlarmActions.snooze(
                ctx,
                label = intent.getStringExtra(AlarmService.EXTRA_LABEL) ?: "Alarm",
                sound = intent.getStringExtra(AlarmService.EXTRA_SOUND) ?: SYSTEM_DEFAULT_SOUND,
                vibrate = intent.getBooleanExtra(AlarmService.EXTRA_VIBRATE, true),
                minutes = intent.getIntExtra(AlarmService.EXTRA_SNOOZE, 9),
                host = intent.getStringExtra(AlarmService.EXTRA_HOST) ?: com.alarmmeing.app.model.DEFAULT_HOST,
            )
        }
    }

    companion object {
        const val ACTION_DISMISS = "com.alarmmeing.app.action.DISMISS"
        const val ACTION_SNOOZE = "com.alarmmeing.app.action.SNOOZE"
        const val ACTION_SKIP = "com.alarmmeing.app.action.SKIP"
        const val ACTION_SWAP = "com.alarmmeing.app.action.SWAP"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_DATE = "date"

        private fun cancelHeadsUp(ctx: Context) = runCatching {
            ctx.getSystemService(android.app.NotificationManager::class.java).cancel(HeadsUp.ID_HEADS_UP)
        }
    }
}

object AlarmActions {
    fun dismiss(ctx: Context) {
        ctx.stopService(Intent(ctx, AlarmService::class.java))
    }

    fun snooze(ctx: Context, label: String, sound: String, vibrate: Boolean, minutes: Int, host: String = com.alarmmeing.app.model.DEFAULT_HOST) {
        Store.update(ctx) { d ->
            d.copy(
                snoozes = d.snoozes + Snooze(
                    atMillis = System.currentTimeMillis() + minutes * 60_000L,
                    label = label, soundUri = sound, vibrate = vibrate, snoozeMinutes = minutes, host = host,
                )
            )
        }
        dismiss(ctx)
    }

    /** Rings once in [seconds] seconds so the user can check sound, volume and lock screen. */
    fun test(ctx: Context, seconds: Int = 10) {
        val s = Store.load(ctx).settings
        Store.update(ctx) { d ->
            d.copy(
                snoozes = d.snoozes + Snooze(
                    atMillis = System.currentTimeMillis() + seconds * 1000L,
                    label = "Test alarm", soundUri = s.defaultSoundUri, vibrate = true, snoozeMinutes = s.defaultSnooze,
                )
            )
        }
    }
}
