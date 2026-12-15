package com.alarmmeing.app.data

import android.content.Context
import com.alarmmeing.app.alarm.Scheduler
import com.alarmmeing.app.model.AppData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File

/** All app data lives in one small JSON file. Every change goes through [update]. */
object Store {
    private const val FILE = "alarmmeing.json"
    private val lock = Any()

    @Volatile
    private var cache: AppData? = null
    private val _flow = MutableStateFlow(AppData())
    val flow: StateFlow<AppData> = _flow.asStateFlow()

    fun load(ctx: Context): AppData {
        cache?.let { return it }
        synchronized(lock) {
            cache?.let { return it }
            val d = read(ctx.applicationContext)
            cache = d
            _flow.value = d
            return d
        }
    }

    private fun read(ctx: Context): AppData {
        val f = File(ctx.filesDir, FILE)
        if (!f.exists()) return AppData()
        return runCatching { AppData.fromJson(JSONObject(f.readText())) }.getOrElse {
            runCatching { f.copyTo(File(ctx.filesDir, "$FILE.corrupt"), overwrite = true) }
            AppData()
        }
    }

    fun update(ctx: Context, reschedule: Boolean = true, fn: (AppData) -> AppData): AppData {
        val app = ctx.applicationContext
        val n = synchronized(lock) {
            val next = fn(load(app))
            write(app, next)
            cache = next
            _flow.value = next
            next
        }
        if (reschedule) Scheduler.reschedule(app)
        return n
    }

    private fun write(ctx: Context, d: AppData) {
        val text = d.toJson().toString(2)
        val target = File(ctx.filesDir, FILE)
        val tmp = File(ctx.filesDir, "$FILE.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(target)) {
            target.writeText(text)
            tmp.delete()
        }
    }
}
