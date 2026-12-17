package com.alarmmeing.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.alarmmeing.app.R
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.ui.MainActivity
import java.time.LocalDate

/** Home-screen widget: this week's name, the next alarm, and what's left today. */
class NextAlarmWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) = render(ctx, mgr, ids)

    companion object {
        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, NextAlarmWidget::class.java))
            if (ids.isNotEmpty()) render(ctx, mgr, ids)
        }

        private fun render(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
            val data = Store.load(ctx)
            val s = data.settings
            val now = System.currentTimeMillis()
            val today = LocalDate.now()
            val title = when {
                today in s.skipDates -> "No alarms today (skipped)"
                s.rotationEnabled -> Rotation.weekName(today, s)
                else -> "AlarmMEing"
            }
            val next = runCatching { Planner.nextGroup(ctx, data, now) }.getOrDefault(emptyList())
            val todays = runCatching { Planner.upcoming(ctx, data, now, 0) }.getOrDefault(emptyList())
            val nextText = next.firstOrNull()?.let {
                "${Fmt.dayTime(it.atMillis, s.use24h)} · ${Planner.combinedLabel(next)}"
            } ?: "No alarms set"
            val list = if (todays.isEmpty()) "Nothing else today"
            else todays.joinToString("\n") { "${Fmt.time(it.atMillis, s.use24h)}  ${it.label}" }

            val rv = RemoteViews(ctx.packageName, R.layout.widget_next)
            rv.setTextViewText(R.id.w_title, title)
            val pal = com.alarmmeing.app.ui.wonder.Themes.byId(s.theme).p
            rv.setTextColor(R.id.w_title, pal.gold.toArgb())
            rv.setTextColor(R.id.w_next, pal.cream.toArgb())
            rv.setTextColor(R.id.w_list, pal.lavender.toArgb())
            rv.setTextViewText(R.id.w_next, nextText)
            rv.setTextViewText(R.id.w_list, list)
            rv.setOnClickPendingIntent(
                R.id.w_root,
                PendingIntent.getActivity(
                    ctx, 0, Intent(ctx, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            mgr.updateAppWidget(ids, rv)
        }
    }
}
