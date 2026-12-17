package com.alarmmeing.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.alarmmeing.app.R
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Kind
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.ui.MainActivity
import java.time.LocalDate

/**
 * Evening heads-up (the night before the week changes, or every evening, and whenever something
 * would stop tomorrow's alarms being heard), plus a notice after a restart listing alarms that
 * were missed while the phone was off.
 */
object HeadsUp {
    const val ID_HEADS_UP = 44
    const val ID_MISSED = 45
    private const val PREFS = "alarmmeing_state"
    private const val KEY_LAST = "last_alive"

    private fun prefs(ctx: Context) =
        ctx.createDeviceProtectedStorageContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Called on every reschedule: "the app was alive and scheduling up to now". */
    fun markAlive(ctx: Context, at: Long = System.currentTimeMillis()) {
        runCatching { prefs(ctx).edit().putLong(KEY_LAST, at).apply() }
    }

    /** Next evening worth checking: one where tomorrow has at least one alarm. */
    fun nextCheckTime(data: AppData, now: Long): Long? {
        val today = Planner.dateOf(now)
        for (i in 0..14) {
            val evening = today.plusDays(i.toLong())
            val t = Planner.millisOf(evening, data.settings.headsUpMinute)
            if (t <= now) continue
            if (Planner.alarmsOn(evening.plusDays(1), data).isNotEmpty()) return t
        }
        return null
    }

    /** Runs at heads-up time. Decides whether to post, and what to say. */
    fun fire(ctx: Context) {
        val data = Store.load(ctx)
        val s = data.settings
        val tomorrow = LocalDate.now().plusDays(1)
        val list = Planner.alarmsOn(tomorrow, data)
        if (list.isEmpty()) return
        val change = s.rotationEnabled && tomorrow.dayOfWeek == s.weekStart &&
            Rotation.isWeekA(tomorrow, s) != Rotation.isWeekA(tomorrow.minusDays(1), s)
        val problems = Health.serious(ctx).filter { it.kind != Health.Kind.OVERLAY }
        val wanted = when (s.headsUp) {
            "daily" -> true
            "week" -> change
            else -> false
        }
        if (!wanted && problems.isEmpty()) return

        Notifs.ensureChannels(ctx)
        val first = list.first()
        val title = when {
            problems.isNotEmpty() -> "⚠ ${problems.first().title}"
            change -> "Tomorrow ${Rotation.weekName(tomorrow, s)} begins"
            else -> "Tomorrow's first alarm: ${Fmt.time(first.atMillis, s.use24h)}"
        }
        val lines = list.take(8).joinToString("\n") { "${Fmt.time(it.atMillis, s.use24h)}  ${it.label}" } +
            if (list.size > 8) "\n+ ${list.size - 8} more" else ""
        val summary = "First alarm ${Fmt.time(first.atMillis, s.use24h)} · ${first.label} (${list.size} tomorrow)"
        val body = (if (problems.isNotEmpty()) "${problems.first().detail}. Tap to fix.\n\n" else "") + lines

        val open = PendingIntent.getActivity(
            ctx, 20, Intent(ctx, MainActivity::class.java).putExtra(MainActivity.EXTRA_ROUTE, if (problems.isNotEmpty()) "settings" else "home"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val b = NotificationCompat.Builder(ctx, Notifs.CH_HEADS_UP)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(open)
            .setAutoCancel(true)
        if (first.kind == Kind.ALARM) {
            val skip = PendingIntent.getBroadcast(
                ctx, 21,
                Intent(ctx, ActionReceiver::class.java).setAction(ActionReceiver.ACTION_SKIP)
                    .putExtra(ActionReceiver.EXTRA_ALARM_ID, first.sourceId)
                    .putExtra(ActionReceiver.EXTRA_DATE, tomorrow.toString()),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            b.addAction(0, "Skip ${Fmt.time(first.atMillis, s.use24h)}", skip)
        }
        if (change) {
            val swap = PendingIntent.getBroadcast(
                ctx, 22,
                Intent(ctx, ActionReceiver::class.java).setAction(ActionReceiver.ACTION_SWAP)
                    .putExtra(ActionReceiver.EXTRA_DATE, tomorrow.toString()),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            b.addAction(0, "Swap the week", swap)
        }
        runCatching { ctx.getSystemService(NotificationManager::class.java).notify(ID_HEADS_UP, b.build()) }
    }

    /** After a restart: list alarms that should have rung while the phone was off (last 2 days at most). */
    fun reportMissed(ctx: Context) {
        val last = runCatching { prefs(ctx).getLong(KEY_LAST, 0L) }.getOrDefault(0L)
        val now = System.currentTimeMillis()
        if (last <= 0L) return
        val from = maxOf(last, now - 48 * 3_600_000L)
        val data = Store.load(ctx)
        val missed = runCatching { Planner.between(data, from, now) }.getOrDefault(emptyList())
        if (missed.isEmpty()) return
        val s = data.settings
        Notifs.ensureChannels(ctx)
        val lines = missed.take(10).joinToString("\n") { "${Fmt.dayTime(it.atMillis, s.use24h)}  ${it.label}" }
        val open = PendingIntent.getActivity(
            ctx, 23, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, Notifs.CH_MISSED)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(if (missed.size == 1) "Missed while your phone was off" else "${missed.size} alarms missed while your phone was off")
            .setContentText(missed.first().let { "${Fmt.dayTime(it.atMillis, s.use24h)} · ${it.label}" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { ctx.getSystemService(NotificationManager::class.java).notify(ID_MISSED, n) }
    }
}
