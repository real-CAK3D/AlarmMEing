package com.alarmmeing.app.logic

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat

data class DeviceCalendar(val id: Long, val name: String, val account: String, val color: Int)
data class CalEvent(val eventId: Long, val calendarId: Long, val title: String, val begin: Long, val allDay: Boolean)

/** Reads the calendars synced to the phone (Google, Samsung, Outlook, ...). Read-only. */
object CalendarSource {
    fun hasPermission(ctx: Context) =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun calendars(ctx: Context): List<DeviceCalendar> {
        if (!hasPermission(ctx)) return emptyList()
        val out = mutableListOf<DeviceCalendar>()
        val proj = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR,
        )
        runCatching {
            ctx.contentResolver.query(CalendarContract.Calendars.CONTENT_URI, proj, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    out += DeviceCalendar(
                        id = c.getLong(0),
                        name = c.getString(1) ?: "Calendar",
                        account = c.getString(2) ?: "",
                        color = c.getInt(3),
                    )
                }
            }
        }
        return out.sortedWith(compareBy({ it.account }, { it.name }))
    }

    fun events(ctx: Context, start: Long, end: Long): List<CalEvent> {
        if (!hasPermission(ctx)) return emptyList()
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, start)
        ContentUris.appendId(builder, end)
        val proj = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.STATUS,
        )
        val out = mutableListOf<CalEvent>()
        runCatching {
            ctx.contentResolver.query(builder.build(), proj, null, null, CalendarContract.Instances.BEGIN + " ASC")?.use { c ->
                while (c.moveToNext()) {
                    if (!c.isNull(5) && c.getInt(5) == CalendarContract.Events.STATUS_CANCELED) continue
                    out += CalEvent(
                        eventId = c.getLong(0),
                        calendarId = c.getLong(1),
                        title = c.getString(2) ?: "(No title)",
                        begin = c.getLong(3),
                        allDay = c.getInt(4) == 1,
                    )
                }
            }
        }
        return out
    }
}
