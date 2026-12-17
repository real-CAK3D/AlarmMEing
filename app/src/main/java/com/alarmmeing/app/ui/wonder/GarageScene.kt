package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/* ------------------------------------------------------------------ Midnight Garage */

private val skyline = pts(21, 28)
private val windows = pts(22, 260)
private val cars = pts(23, 8)
private val rain = pts(24, 90)

private fun DrawScope.tach(c: Offset, r: Float, rpm: Float, m: TextMeasurer?, alpha: Float) {
    val start = 135f
    val sweep = 270f
    // Bezel and face.
    drawCircle(Brush.radialGradient(listOf(W.plum.a(0.9f * alpha), W.ink.a(0.95f * alpha)), c, r * 1.1f), r * 1.08f, c)
    drawCircle(W.teal.a(0.5f * alpha), r * 1.08f, c, style = Stroke(r * 0.02f))
    // Redline zone.
    drawArc(W.rose.a(0.9f * alpha), start + sweep * (6.5f / 8f), sweep * (1.5f / 8f), false, c - Offset(r * 0.9f, r * 0.9f), Size(r * 1.8f, r * 1.8f), style = Stroke(r * 0.08f))
    // Lit arc up to the needle.
    drawArc(
        Brush.sweepGradient(listOf(W.teal, W.violet, W.rose, W.teal), c), start, sweep * (rpm / 8f), false,
        c - Offset(r * 0.78f, r * 0.78f), Size(r * 1.56f, r * 1.56f), style = Stroke(r * 0.04f, cap = StrokeCap.Round), alpha = alpha,
    )
    for (i in 0..40) {
        val a = Math.toRadians((start + sweep * i / 40f).toDouble()).toFloat()
        val major = i % 5 == 0
        val o = Offset(cos(a), sin(a))
        drawLine((if (i >= 33) W.rose else W.cream).a((if (major) 0.95f else 0.45f) * alpha), c + o * r * (if (major) 0.8f else 0.86f), c + o * r * 0.94f, r * (if (major) 0.03f else 0.012f))
        if (major && m != null) label(m, "${i / 5}", c + o * r * 0.66f, r * 0.16f, W.cream.a(alpha), Fraunces)
    }
    // Needle.
    val na = Math.toRadians((start + sweep * (rpm / 8f)).toDouble()).toFloat()
    val tip = c + Offset(cos(na), sin(na)) * r * 0.9f
    drawLine(W.rose.a(0.35f * alpha), c, tip, r * 0.07f, StrokeCap.Round)
    drawLine(W.rose.a(alpha), c, tip, r * 0.025f, StrokeCap.Round)
    drawCircle(W.ink.a(alpha), r * 0.1f, c)
    drawCircle(W.teal.a(alpha), r * 0.1f, c, style = Stroke(r * 0.02f))
}

fun DrawScope.garageBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    val speed = 1f + vortex * 3f
    val hz = h * 0.5f
    vSky(0f to Color(0xFF03040A), 0.3f to Color(0xFF0A0F1E), 0.48f to Color(0xFF2A1040), 0.5f to Color(0xFF14081F), 1f to Color(0xFF040508))
    glowAt(Offset(w * 0.5f, hz), w * 0.7f, W.magenta, 0.22f)
    // Skyline with twinkling windows.
    val step = floor(t / 2.5f).toInt()
    skyline.forEachIndexed { i, b ->
        val bw = w / 22f * (0.7f + b.s * 0.8f)
        val x = b.x * w - bw / 2
        val bh = h * (0.05f + b.y * 0.17f)
        drawRect(Color(0xFF0B1020), Offset(x, hz - bh), Size(bw, bh))
        if (b.k % 5 == 0) drawLine((if (i % 2 == 0) W.teal else W.magenta).a(0.7f), Offset(x, hz - bh), Offset(x + bw, hz - bh), 1.5f * dp1)
        val cols = 3
        val rows = (bh / (6f * dp1)).toInt().coerceAtMost(14)
        for (r in 0 until rows) for (cc in 0 until cols) {
            val wp = windows[(i * 31 + r * 7 + cc * 3) % windows.size]
            if ((wp.k + step * (if (wp.s > 0.9f) 1 else 0)) % 3 != 0) continue
            drawRect(W.gold.a(0.55f), Offset(x + bw * (0.2f + cc * 0.25f), hz - bh + r * 6f * dp1 + 3f * dp1), Size(bw * 0.12f, 2.5f * dp1))
        }
    }
    // Road.
    val vp = Offset(w / 2f, hz)
    val road = Path().apply { moveTo(vp.x - w * 0.02f, hz); lineTo(vp.x + w * 0.02f, hz); lineTo(w * 1.3f, h); lineTo(-w * 0.3f, h); close() }
    drawPath(road, Brush.verticalGradient(listOf(Color(0xFF0A0B12), Color(0xFF111320)), hz, h))
    drawLine(W.teal.a(0.7f), Offset(vp.x - w * 0.02f, hz), Offset(-w * 0.3f, h), 2f * dp1)
    drawLine(W.teal.a(0.7f), Offset(vp.x + w * 0.02f, hz), Offset(w * 1.3f, h), 2f * dp1)
    fun lx(lane: Float, y: Float) = vp.x + lane * (y - hz) / (h - hz) * w * 0.8f
    for (k in 0 until 14) {
        val z = ((k / 14f) + t * 0.35f * speed) % 1f
        val y0 = hz + (h - hz) * z.pow(2.2f)
        val y1 = hz + (h - hz) * (z + 0.03f).coerceAtMost(1f).pow(2.2f)
        for (lane in listOf(-0.33f, 0.33f)) drawLine(W.cream.a(0.25f + 0.6f * z), Offset(lx(lane, y0), y0), Offset(lx(lane, y1), y1), (1f + 4f * z) * dp1)
    }
    // Light trails: headlights coming, tail-lights going.
    cars.forEach { car ->
        val coming = car.k % 2 == 0
        val z0 = ((car.x + t * 0.18f * car.sp * speed) % 1f)
        val z = if (coming) z0 else 1f - z0
        val y = hz + (h - hz) * z.pow(2.2f)
        val lane = if (coming) -0.66f + car.y * 0.2f else 0.66f - car.y * 0.2f
        val x = lx(lane, y)
        val gap = (3f + 22f * z) * dp1
        val col = if (coming) W.cream else W.rose
        val r = (1f + 5f * z) * dp1
        for (sx in listOf(-1f, 1f)) {
            val p = Offset(x + sx * gap / 2, y)
            glowAt(p, r * 5f, col, 0.35f)
            drawCircle(col, r, p)
            drawLine(Brush.verticalGradient(listOf(col.a(0.25f), Color.Transparent), y, y + (h - y) * 0.4f), p, p + Offset(0f, (h - y) * 0.4f), r * 0.8f)
        }
    }
    // Rain.
    rain.forEach { p ->
        val y = ((p.y + t * 0.9f * p.sp) % 1.1f) * h
        val x = p.x * w + y * 0.15f
        drawLine(W.lavender.a(0.12f), Offset(x, y), Offset(x - 4f * dp1, y - 18f * dp1), dp1)
    }
    // A ghostly tach in the corner, idling.
    tach(Offset(w * 0.86f, h * 0.1f), d * 0.16f, 0.9f + 0.25f * (sin(t * 3f) + 1f), m, 0.35f)
}

fun DrawScope.garageRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    val rev = ((sin(t * 1.7f) + 1f) / 2f).pow(2)
    val rpm = 1f + 6.8f * rev
    glowAt(c, d * 0.6f, if (rpm > 6.5f) W.rose else W.teal, 0.35f)
    tach(c, d * 0.4f, rpm, m, 1f)
    // Shift light.
    val shift = rpm > 6.5f && (t * 8f).toInt() % 2 == 0
    drawCircle((if (shift) W.rose else W.plum), d * 0.035f, c + Offset(0f, -d * 0.2f))
    if (shift) glowAt(c + Offset(0f, -d * 0.2f), d * 0.12f, W.rose, 0.6f)
    label(m, "x1000 RPM", c + Offset(0f, d * 0.2f), d * 0.045f, W.textDim, Outfit)
    label(m, "${(rpm * 1000).toInt()}", c + Offset(0f, d * 0.29f), d * 0.08f, W.cream, Fraunces)
    // Underglow.
    drawRect(Brush.horizontalGradient(listOf(Color.Transparent, W.teal.a(0.5f), W.magenta.a(0.5f), Color.Transparent)), Offset(0f, c.y + d * 0.46f), Size(size.width, d * 0.02f))
}
