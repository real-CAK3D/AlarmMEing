package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* ------------------------------------------------------------------ Brass & Steam */

private val smokes = pts(81, 10)

/** A gear: toothed rim, spokes and a hub. [angle] in degrees. */
fun DrawScope.gear(c: Offset, r: Float, teeth: Int, angle: Float, color: Color, alpha: Float = 1f) {
    rotate(angle, c) {
        val tw = TWO_PI * r / teeth * 0.5f
        for (i in 0 until teeth) {
            rotate(i * 360f / teeth, c) {
                drawRoundRect(color.a(alpha), Offset(c.x - tw / 2, c.y - r * 1.16f), Size(tw, r * 0.24f), CornerRadius(tw * 0.15f))
            }
        }
        drawCircle(Brush.sweepGradient(listOf(color, W.cream, color, W.goldDark, color).map { it.a(alpha) }, c), r, c)
        drawCircle(W.ink.a(0.85f * alpha), r * 0.72f, c)
        for (k in 0 until 6) {
            rotate(k * 60f, c) { drawRect(color.a(alpha), Offset(c.x - r * 0.07f, c.y - r * 0.72f), Size(r * 0.14f, r * 0.72f)) }
        }
        drawCircle(color.a(alpha), r * 0.25f, c)
        drawCircle(W.ink.a(alpha), r * 0.1f, c)
        drawCircle(W.cream.a(0.25f * alpha), r * 0.99f, c, style = Stroke(r * 0.03f))
    }
}

private fun DrawScope.puff(c: Offset, f: Float, s: Float) {
    for (k in 0 until 4) drawCircle(W.cream.a(0.32f * (1f - f)), s * (0.4f + f * 1.2f) * (1f - k * 0.15f), c + Offset(k * s * 0.35f * f, -k * s * 0.3f - f * s * 2f))
}

private fun DrawScope.airship(c: Offset, s: Float, t: Float) {
    // Fins.
    drawPath(Path().apply { moveTo(c.x - s * 0.55f, c.y); lineTo(c.x - s * 0.8f, c.y - s * 0.25f); lineTo(c.x - s * 0.7f, c.y); lineTo(c.x - s * 0.8f, c.y + s * 0.25f); close() }, W.rose)
    ov(W.goldDark, c.x, c.y, s * 1.3f, s * 0.48f)
    drawOval(Brush.verticalGradient(listOf(W.cream.a(0.9f), W.gold, W.goldDeep, W.goldDark), c.y - s * 0.24f, c.y + s * 0.24f), Offset(c.x - s * 0.65f, c.y - s * 0.24f), Size(s * 1.3f, s * 0.48f))
    for (k in -2..2) drawLine(W.goldDark.a(0.5f), Offset(c.x + k * s * 0.2f, c.y - s * 0.22f + abs(k) * s * 0.02f), Offset(c.x + k * s * 0.2f, c.y + s * 0.22f - abs(k) * s * 0.02f), s * 0.012f)
    // Gondola and ropes.
    drawLine(W.goldDark, Offset(c.x - s * 0.2f, c.y + s * 0.2f), Offset(c.x - s * 0.15f, c.y + s * 0.38f), s * 0.01f)
    drawLine(W.goldDark, Offset(c.x + s * 0.2f, c.y + s * 0.2f), Offset(c.x + s * 0.15f, c.y + s * 0.38f), s * 0.01f)
    drawRoundRect(Color(0xFF5A3A1E), Offset(c.x - s * 0.2f, c.y + s * 0.36f), Size(s * 0.4f, s * 0.12f), CornerRadius(s * 0.03f))
    for (k in 0..2) drawCircle(W.gold.a(0.8f), s * 0.02f, Offset(c.x - s * 0.12f + k * s * 0.12f, c.y + s * 0.42f))
    // Propeller.
    val prop = Offset(c.x - s * 0.88f, c.y)
    scale(1f, cos(t * 18f), prop) { drawLine(W.lavender, prop - Offset(0f, s * 0.2f), prop + Offset(0f, s * 0.2f), s * 0.04f, StrokeCap.Round) }
    drawCircle(W.goldDark, s * 0.03f, prop)
}

private fun DrawScope.gauge(c: Offset, r: Float, value: Float) {
    drawCircle(Brush.radialGradient(listOf(W.cream, Color(0xFFE5D3AE)), c, r), r, c)
    drawCircle(W.gold, r, c, style = Stroke(r * 0.14f))
    drawArc(W.rose, 315f, 45f, false, c - Offset(r * 0.75f, r * 0.75f), Size(r * 1.5f, r * 1.5f), style = Stroke(r * 0.1f))
    for (i in 0..8) {
        val a = Math.toRadians((135.0 + i * 33.75)).toFloat()
        drawLine(W.ink, c + Offset(cos(a), sin(a)) * r * 0.62f, c + Offset(cos(a), sin(a)) * r * 0.8f, r * 0.04f)
    }
    val na = Math.toRadians(135.0 + 270.0 * value.coerceIn(0f, 1f)).toFloat()
    drawLine(W.rose, c, c + Offset(cos(na), sin(na)) * r * 0.72f, r * 0.06f, StrokeCap.Round)
    drawCircle(W.goldDark, r * 0.1f, c)
}

fun DrawScope.steamBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    val spin = 1f + vortex * 3f
    vSky(0f to Color(0xFF120C07), 0.4f to Color(0xFF2B1D12), 0.75f to Color(0xFF3D2A18), 1f to Color(0xFF1A120B))
    smokes.forEach { p ->
        val x = wrapf(p.x + t * 0.005f * p.sp, 1.6f, 0.3f) * w
        glowAt(Offset(x, h * (0.1f + p.y * 0.6f)), d * (0.3f + p.s * 0.3f), W.lavender, 0.06f)
    }
    // Airship crossing.
    val ax = wrapf(t * 0.012f, 1.8f, 0.4f) * w
    airship(Offset(ax, h * 0.2f + sin(t * 0.5f) * d * 0.015f), d * 0.22f, t)
    // Meshing gears (speeds follow their sizes so the teeth line up).
    val base = t * 12f * spin
    val big = Offset(w * 0.02f, h * 0.92f)
    val br = d * 0.3f
    gear(big, br, 18, base, W.gold, 0.85f)
    val mid = big + Offset(br * 1.05f + d * 0.16f, -br * 0.55f)
    gear(mid, d * 0.15f, 9, -base * (br / (d * 0.15f)) + 10f, W.goldDeep, 0.85f)
    val top = Offset(w * 1.0f, h * 0.48f)
    gear(top, d * 0.22f, 14, -base * 1.2f, W.goldDeep, 0.7f)
    gear(top + Offset(-d * 0.3f, d * 0.2f), d * 0.1f, 7, base * 2.6f, W.gold, 0.7f)
    // Piston pumping on the right.
    val px = w * 0.86f
    val py = h * 0.8f
    val stroke = sin(t * 3f * spin) * d * 0.05f
    drawRoundRect(Brush.horizontalGradient(listOf(W.goldDark, W.gold, W.goldDark), px - d * 0.05f, px + d * 0.05f), Offset(px - d * 0.05f, py - d * 0.18f), Size(d * 0.1f, d * 0.16f), CornerRadius(d * 0.01f))
    drawLine(W.lavender, Offset(px, py - d * 0.02f + stroke), Offset(px, py + d * 0.12f), d * 0.025f)
    drawRect(W.cream.a(0.8f), Offset(px - d * 0.045f, py - d * 0.05f + stroke), Size(d * 0.09f, d * 0.03f))
    // Pipes with steam vents.
    drawLine(W.goldDeep.a(0.8f), Offset(0f, h * 0.62f), Offset(w * 0.4f, h * 0.62f), d * 0.025f)
    drawLine(W.goldDeep.a(0.8f), Offset(w * 0.4f, h * 0.62f), Offset(w * 0.4f, h * 0.7f), d * 0.025f)
    for (j in listOf(0.1f, 0.25f, 0.4f)) drawCircle(W.gold, d * 0.02f, Offset(w * j, h * 0.62f))
    for (k in 0..1) {
        val f = ((t * 0.4f + k * 0.5f) % 1f)
        puff(Offset(w * (0.25f + k * 0.15f), h * 0.6f), f, d * 0.04f)
    }
    gauge(Offset(w * 0.88f, h * 0.12f), d * 0.07f, 0.45f + 0.1f * wiggle(t * 2f))
    // Vignette.
    drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.a(0.5f)), center, maxOf(w, h) * 0.8f))
}

fun DrawScope.steamRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val base = t * 60f
    glowAt(c, d * 0.6f, W.gold, 0.3f)
    val r1 = d * 0.2f
    gear(c + Offset(-d * 0.2f, d * 0.08f), r1, 14, base, W.gold)
    gear(c + Offset(d * 0.2f, d * 0.12f), d * 0.14f, 10, -base * 1.4f + 18f, W.goldDeep)
    gear(c + Offset(d * 0.04f, -d * 0.24f), d * 0.12f, 9, -base * 1.65f + 5f, W.goldDeep)
    // Whistle letting off steam.
    val wh = c + Offset(d * 0.32f, -d * 0.3f)
    drawRoundRect(Brush.horizontalGradient(listOf(W.goldDark, W.cream, W.goldDark), wh.x - d * 0.03f, wh.x + d * 0.03f), Offset(wh.x - d * 0.03f, wh.y), Size(d * 0.06f, d * 0.12f), CornerRadius(d * 0.01f))
    for (k in 0..2) puff(wh, ((t * 0.9f + k / 3f) % 1f), d * 0.05f)
    gauge(c + Offset(0f, d * 0.02f), d * 0.12f, ((sin(t * 0.8f) + 1f) / 2f) * 1.05f)
}
