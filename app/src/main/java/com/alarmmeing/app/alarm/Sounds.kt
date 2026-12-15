package com.alarmmeing.app.alarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import com.alarmmeing.app.R
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.SYSTEM_DEFAULT_SOUND

data class BuiltInSound(val key: String, val name: String, val res: Int)

object Sounds {
    val builtIns = listOf(
        BuiltInSound("builtin:sunrise", "Morning in Wonderland", R.raw.am_sunrise),
        BuiltInSound("builtin:chimes", "Tea Party Chimes", R.raw.am_chimes),
        BuiltInSound("builtin:marimba", "Croquet Marimba", R.raw.am_marimba),
        BuiltInSound("builtin:classic", "Classic Beep", R.raw.am_classic),
        BuiltInSound("builtin:pulse", "Off With Their Heads!", R.raw.am_pulse),
    )
    private const val FALLBACK = "builtin:classic"
    private val titleCache = HashMap<String, String>()

    private fun builtinUri(ctx: Context, key: String): Uri? =
        builtIns.firstOrNull { it.key == key }?.let { Uri.parse("android.resource://${ctx.packageName}/${it.res}") }

    /** Uris to try in order; the service falls through if one can't be played. */
    fun candidates(ctx: Context, value: String?, s: AppSettings): List<Uri> {
        val out = mutableListOf<Uri>()
        fun add(v: String?) {
            when {
                v == null -> {}
                v == SYSTEM_DEFAULT_SOUND -> {
                    runCatching { RingtoneManager.getActualDefaultRingtoneUri(ctx, RingtoneManager.TYPE_ALARM) }
                        .getOrNull()?.let { out += it }
                    out += Settings.System.DEFAULT_ALARM_ALERT_URI
                }
                v.startsWith("builtin:") -> builtinUri(ctx, v)?.let { out += it }
                else -> runCatching { Uri.parse(v) }.getOrNull()?.let { out += it }
            }
        }
        add(value ?: s.defaultSoundUri)
        add(s.defaultSoundUri)
        add(SYSTEM_DEFAULT_SOUND)
        add(FALLBACK)
        return out.distinct()
    }

    fun previewUri(ctx: Context, value: String?, s: AppSettings): Uri? = candidates(ctx, value, s).firstOrNull()

    fun name(ctx: Context, value: String?, s: AppSettings): String {
        if (value == null) return "App default (${name(ctx, s.defaultSoundUri, s)})"
        if (value == SYSTEM_DEFAULT_SOUND) return "Phone's default alarm"
        builtIns.firstOrNull { it.key == value }?.let { return it.name }
        s.customSounds.firstOrNull { it.uri == value }?.let { return it.name }
        titleCache[value]?.let { return it }
        val t = runCatching { RingtoneManager.getRingtone(ctx, Uri.parse(value))?.getTitle(ctx) }.getOrNull()
            ?: "Phone sound"
        titleCache[value] = t
        return t
    }
}
