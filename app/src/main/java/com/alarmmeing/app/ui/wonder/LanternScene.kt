package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/* ------------------------------------------------------------------ Lantern Night */

private val skyLanterns = pts(91, 26)
private val lanternStars = pts(92, 80)
private val waterLanterns = pts(93, 6)

fun DrawScope.lantern(c: Offset, s: Float, t: Float, ph: Float, alpha: Float = 1f) {
    val flick = 0.8f + 0.2f * wiggle(t * 6f + ph)
    glowAt(c, s * 2.4f, W.gold, 0.35f * flick * alpha)
    val body = Path().apply {
        moveTo(c.x - s * 0.42f, c.y - s * 0.5f)
        lineTo(c.x + s * 0.42f, c.y - s * 0.5f)
        lineTo(c.x + s * 0.32f, c.y + s * 0.5f)
        lineTo(c.x - s * 0.32f, c.y + s * 0.5f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(W.goldDeep, W.gold, W.cream).map { it.a(alpha * (0.75f + 0.25f * flick)) }, c.y - s * 0.5f, c.y + s * 0.5f))
    drawPath(body, W.rose.a(0.5f * alpha), style = Stroke(s * 0.04f))
    for (k in -1..1) drawLine(W.goldDeep.a(0.45f * alpha), Offset(c.x + k * s * 0.15f, c.y - s * 0.48f), Offset(c.x + k * s * 0.12f, c.y + s * 0.48f), s * 0.02f)
    drawCircle(Color.White.a(0.9f * flick * alpha), s * 0.08f, Offset(c.x, c.y + s * 0.38f))
}

internal fun DrawScope.firework(c: Offset, r: Float, f: Float, seed: Int) {
    val rnd = Random(seed)
    val col = listOf(W.gold, W.rose, W.teal, W.lavender, W.magenta)[seed % 5]
    val n = 36
    drawCircle(col.a(0.5f * (1f - f * 3f).coerceAtLeast(0f)), r * 0.15f * (1f + f * 4f), c)
    for (i in 0 until n) {
        val a = i / n.toFloat() * TWO_PI + rnd.nextFloat() * 0.1f
        val sp = 0.7f + rnd.nextFloat() * 0.3f
        val p = c + Offset(cos(a), sin(a)) * r * sp * smooth01(f * 1.4f) + Offset(0f, r * 0.3f * f * f)
        val trail = c + Offset(cos(a), sin(a)) * r * sp * smooth01(f * 1.4f - 0.12f) + Offset(0f, r * 0.3f * f * f)
        drawLine(col.a((1f - f) * 0.9f), trail, p, r * 0.015f)
        drawCircle(W.cream.a(1f - f), r * 0.012f, p)
    }
}

fun DrawScope.lanternBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    val hz = h * 0.62f
    vSky(0f to Color(0xFF050414), 0.35f to Color(0xFF0B0A26), 0.6f to Color(0xFF2A1A55), 0.62f to Color(0xFF1A1240), 1f to Color(0xFF050414))
    twinkle(lanternStars, t, 0.55f, listOf(W.cream, W.lavender), 1.3f * dp1)
    glowAt(Offset(w * 0.5f, hz), w * 0.6f, W.goldDeep, 0.12f)
    // Fireworks every 11 s.
    val cyc = floor(t / 11f).toInt()
    val ff = (t % 11f) / 2.2f
    if (ff < 1f) {
        val r = Random(cyc)
        firework(Offset(w * (0.2f + r.nextFloat() * 0.6f), h * (0.12f + r.nextFloat() * 0.2f)), d * 0.25f, ff, cyc + 3)
    }
    // Mountains and their reflection.
    ridge(hz, h * 0.08f, 3.3f, Color(0xFF0A0820), 0.7f)
    drawRect(Brush.verticalGradient(listOf(Color(0xFF120E30), Color(0xFF050414)), hz, h), Offset(0f, hz), Size(w, h - hz))
    // Sky lanterns rising.
    val rise = 1f + vortex * 2f
    skyLanterns.forEach { p ->
        val f = wrapf(p.y + t * 0.01f * p.sp * rise, 1.2f, 0.1f)
        val y = hz - f * hz * 1.1f
        val x = (p.x + sin(t * 0.3f * p.sp + p.ph) * 0.02f) * w
        val s = d * (0.02f + 0.05f * (1f - f.coerceIn(0f, 1f)) * (0.5f + p.s * 0.5f))
        lantern(Offset(x, y), s, t, p.ph)
        // Reflection on the lake.
        val ry = hz + (hz - y) * 0.5f
        if (ry < h) {
            val wob = sin(t * 3f + y * 0.05f) * s * 0.4f
            scale(1f, -0.6f, Offset(x + wob, ry)) { lantern(Offset(x + wob, ry), s, t, p.ph, 0.28f) }
        }
    }
    // Lanterns floating on the water.
    waterLanterns.forEach { p ->
        val x = wrapf(p.x + t * 0.004f * p.sp, 1.3f, 0.15f) * w
        val y = hz + (h - hz) * (0.25f + p.y * 0.6f) + sin(t * 1.2f + p.ph) * dp1 * 2f
        val s = d * (0.025f + 0.02f * p.y)
        glowAt(Offset(x, y), s * 3f, W.gold, 0.3f)
        drawRect(W.gold.a(0.85f), Offset(x - s * 0.4f, y - s * 0.5f), Size(s * 0.8f, s * 0.6f))
        drawRect(W.rose.a(0.8f), Offset(x - s * 0.5f, y + s * 0.1f), Size(s, s * 0.12f))
    }
    // Ripple lines.
    for (i in 0 until 10) {
        val y = hz + (h - hz) * (i + 0.5f) / 10f
        val off = sin(t * 0.8f + i) * w * 0.05f
        drawLine(W.lavender.a(0.06f), Offset(w * 0.2f + off, y), Offset(w * 0.8f + off, y), dp1)
    }
    // A paper crane gliding by.
    val cx = wrapf(t * 0.02f, 1.6f, 0.3f) * w
    val cy = h * 0.3f + sin(t * 0.7f) * d * 0.03f
    val flap = abs(sin(t * 2.5f))
    val cs = d * 0.05f
    drawPath(Path().apply { moveTo(cx - cs, cy); lineTo(cx, cy - cs * flap); lineTo(cx + cs * 0.2f, cy); close() }, W.cream.a(0.6f))
    drawPath(Path().apply { moveTo(cx - cs * 0.2f, cy); lineTo(cx + cs * 0.1f, cy - cs * 0.9f * flap); lineTo(cx + cs, cy - cs * 0.1f); close() }, W.cream.a(0.45f))
}

fun DrawScope.lanternRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    glowAt(c, d * 0.6f, W.gold, 0.3f)
    for (k in 0..1) {
        val f = ((t / 2.4f + k * 0.5f) % 1f)
        firework(c + Offset((if (k == 0) -1f else 1f) * d * 0.22f, -d * 0.28f), d * 0.22f, f, 7 + k)
    }
    drawRect(Brush.verticalGradient(listOf(W.night.a(0f), W.night.a(0.8f)), c.y + d * 0.3f, c.y + d * 0.5f), Offset(0f, c.y + d * 0.3f), Size(size.width, d * 0.2f))
    for (i in 0 until 7) {
        val f = ((t * 0.12f + i / 7f) % 1f)
        val x = c.x + (i - 3) * d * 0.1f + sin(t * 0.8f + i) * d * 0.02f
        lantern(Offset(x, c.y + d * 0.35f - f * d * 0.75f), d * (0.09f - f * 0.04f), t, i * 1.3f, (1f - f * 0.6f))
    }
}
