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
            com.alarmmeing.app.ui.wonder.Themes.currentId = d.settings.theme
            return d
        }
    }

    /** Device-protected storage, so alarms work after a reboot before the phone is unlocked. */
    private fun dir(ctx: Context): File = ctx.createDeviceProtectedStorageContext().filesDir

    private fun read(ctx: Context): AppData {
        val f = File(dir(ctx), FILE)
        if (!f.exists()) {
            // One-time move from the old (credential-protected) location.
            val old = File(ctx.filesDir, FILE)
            if (runCatching { old.exists() }.getOrDefault(false)) {
                runCatching { old.copyTo(f, overwrite = true); old.delete() }
            }
        }
        if (!f.exists()) return AppData()
        return runCatching { AppData.fromJson(JSONObject(f.readText())) }.getOrElse {
            runCatching { f.copyTo(File(dir(ctx), "$FILE.corrupt"), overwrite = true) }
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
            com.alarmmeing.app.ui.wonder.Themes.currentId = next.settings.theme
            next
        }
        if (reschedule) Scheduler.reschedule(app)
        return n
    }

    private fun write(ctx: Context, d: AppData) {
        val text = d.toJson().toString(2)
        val target = File(dir(ctx), FILE)
        val tmp = File(dir(ctx), "$FILE.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(target)) {
            target.writeText(text)
            tmp.delete()
        }
    }
}
