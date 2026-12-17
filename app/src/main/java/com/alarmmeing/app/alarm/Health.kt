package com.alarmmeing.app.alarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import kotlin.math.roundToInt

/** Things on the phone that could stop an alarm from being heard. */
object Health {
    enum class Kind { NOTIFICATIONS, EXACT, FULL_SCREEN, OVERLAY, VOLUME, DND, BATTERY }

    data class Problem(val kind: Kind, val title: String, val detail: String)

    fun volume(ctx: Context): Pair<Int, Int> = runCatching {
        val am = ctx.getSystemService(AudioManager::class.java)
        am.getStreamVolume(AudioManager.STREAM_ALARM) to am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
    }.getOrDefault(1 to 1)

    /** True when Do Not Disturb is set so that alarms are silenced too. */
    fun dndBlocksAlarms(ctx: Context): Boolean = runCatching {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        when (nm.currentInterruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_NONE -> true
            NotificationManager.INTERRUPTION_FILTER_PRIORITY ->
                Build.VERSION.SDK_INT >= 28 &&
                    (nm.notificationPolicy.priorityCategories and NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS) == 0
            else -> false
        }
    }.getOrDefault(false)

    fun problems(ctx: Context): List<Problem> = buildList {
        runCatching {
            if (!Perms.notifications(ctx)) add(Problem(Kind.NOTIFICATIONS, "Notifications are off", "The ringing alarm can't be shown"))
            if (!Perms.exactAlarms(ctx)) add(Problem(Kind.EXACT, "Exact alarms aren't allowed", "Alarms could ring late"))
            if (!Perms.fullScreen(ctx)) add(Problem(Kind.FULL_SCREEN, "Full-screen alarms are off", "The alarm won't show over the lock screen"))
            if (!Perms.overlay(ctx)) add(Problem(Kind.OVERLAY, "Alarm can't pop up over apps", "Allow \"Appear on top\" for a big Dismiss button"))
        }
        if (volume(ctx).first == 0) add(Problem(Kind.VOLUME, "Alarm volume is off", "Alarms would ring silently"))
        if (dndBlocksAlarms(ctx)) add(Problem(Kind.DND, "Do Not Disturb would silence alarms", "Allow alarms in Do Not Disturb"))
        if (!runCatching { Perms.battery(ctx) }.getOrDefault(true)) add(Problem(Kind.BATTERY, "Battery use is restricted", "Samsung may put AlarmMEing to sleep"))
    }

    /** Problems serious enough to warn about on the home page and the evening before. */
    fun serious(ctx: Context) = problems(ctx).filter { it.kind != Kind.BATTERY }

    fun raiseVolume(ctx: Context) {
        runCatching {
            val am = ctx.getSystemService(AudioManager::class.java)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            am.setStreamVolume(AudioManager.STREAM_ALARM, (max * 0.7f).roundToInt().coerceAtLeast(1), AudioManager.FLAG_SHOW_UI)
        }
    }

    fun dndSettings(): Intent = Intent("android.settings.ZEN_MODE_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun soundSettings(): Intent = Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
