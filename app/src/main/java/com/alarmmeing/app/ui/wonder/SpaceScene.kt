package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/* ------------------------------------------------------------------ Mission Control */

private val farStars = pts(31, 120)
private val nearStars = pts(32, 50)
private val blips = pts(33, 5)

private fun DrawScope.planet(c: Offset, r: Float, t: Float) {
    val tilt = -18f
    // Back half of the ring.
    rotate(tilt, c) { drawArc(W.lavender.a(0.35f), 180f, 180f, false, c - Offset(r * 1.75f, r * 0.42f), Size(r * 3.5f, r * 0.84f), style = Stroke(r * 0.09f)) }
    val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFB38A), W.rose, W.magenta, W.violet, W.night), c - Offset(r * 0.35f, r * 0.35f), r * 1.4f), r, c)
    clipPath(disc) {
        for (i in 0 until 7) {
            val y = c.y - r + (i + 0.5f) * r * 2f / 7f
            val off = sin(t * 0.08f + i) * r * 0.3f
            ov(W.cream.a(0.06f + 0.04f * (i % 2)), c.x + off, y, r * 2.6f, r * 0.12f)
        }
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, W.ink.a(0.85f)), c + Offset(r * 0.55f, r * 0.45f), r * 1.5f), r * 1.2f, c)
    }
    glowAt(c, r * 1.35f, W.magenta, 0.12f)
    // Front half of the ring.
    rotate(tilt, c) {
        drawArc(Brush.horizontalGradient(listOf(W.lavender.a(0.2f), W.cream.a(0.7f), W.lavender.a(0.2f)), c.x - r * 1.75f, c.x + r * 1.75f), 0f, 180f, false, c - Offset(r * 1.75f, r * 0.42f), Size(r * 3.5f, r * 0.84f), style = Stroke(r * 0.09f))
    }
}

fun DrawScope.spaceBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF01030A), 0.5f to Color(0xFF050B1A), 1f to Color(0xFF0B1530))
    glowAt(Offset(w * (0.3f + 0.05f * sin(t * 0.03f)), h * 0.35f), d * 0.8f, W.violet, 0.16f)
    glowAt(Offset(w * 0.75f, h * (0.25f + 0.04f * cos(t * 0.04f))), d * 0.6f, W.teal, 0.08f)
    glowAt(Offset(w * 0.2f, h * 0.8f), d * 0.7f, W.magenta, 0.1f)
    if (vortex > 0.5f) {
        // Warp speed: stars streak from the centre.
        val c = center
        farStars.forEach { p ->
            val f = ((p.y + t * 0.5f * p.sp) % 1f)
            val dir = Offset(cos(p.ph), sin(p.ph))
            val a = c + dir * f.pow(2f) * d
            val b = c + dir * (f.pow(2f) * d + d * 0.1f * f)
            drawLine(W.cream.a(f), a, b, (0.6f + f * 1.5f) * dp1, StrokeCap.Round)
        }
    } else {
        twinkle(farStars, t, 1f, listOf(W.cream, W.lavender, W.mint), 1.1f * dp1, drift = 0.004f)
        twinkle(nearStars, t, 1f, listOf(W.cream, W.gold), 1.8f * dp1, drift = 0.01f)
    }
    // Planet with a moon going round it.
    val pc = Offset(w * 0.82f, h * 0.8f)
    val pr = d * 0.3f
    val ma = t * 0.25f
    val moon = pc + Offset(cos(ma) * pr * 1.9f, sin(ma) * pr * 0.5f)
    if (sin(ma) < 0f) drawCircle(Color(0xFFB9C2D9), pr * 0.09f, moon)
    planet(pc, pr, t)
    if (sin(ma) >= 0f) drawCircle(Brush.radialGradient(listOf(Color(0xFFE5EBF7), Color(0xFF7D86A0)), moon - Offset(pr * 0.03f, pr * 0.03f), pr * 0.12f), pr * 0.09f, moon)
    // HUD rings around the planet.
    rotate(t * 6f, pc) {
        drawCircle(W.teal.a(0.25f), pr * 1.55f, pc, style = Stroke(dp1, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * dp1, 8f * dp1))))
    }
    rotate(-t * 4f, pc) {
        drawArc(W.teal.a(0.4f), 200f, 60f, false, pc - Offset(pr * 1.75f, pr * 1.75f), Size(pr * 3.5f, pr * 3.5f), style = Stroke(1.5f * dp1))
    }
    val mins = (t / 60f).toInt()
    label(m, "ORBIT 408 KM", pc + Offset(-pr * 1.3f, -pr * 1.25f), 9f * dp1, W.teal.a(0.6f), Fraunces)
    label(m, "T+ %02d:%02d".format(mins, (t % 60f).toInt()), pc + Offset(-pr * 1.3f, -pr * 1.1f), 9f * dp1, W.teal.a(0.6f), Fraunces)
    // Satellite crossing every 30 s.
    val sp = (t % 30f) / 14f
    if (sp < 1f) {
        val s = Offset(-w * 0.1f + sp * w * 1.2f, h * (0.3f + 0.1f * sp))
        rotate(20f + t * 10f, s) {
            drawRect(W.lavender.a(0.8f), s - Offset(4f * dp1, 3f * dp1), Size(8f * dp1, 6f * dp1))
            drawRect(W.violet.a(0.8f), s - Offset(20f * dp1, 2f * dp1), Size(13f * dp1, 4f * dp1))
            drawRect(W.violet.a(0.8f), s + Offset(7f * dp1, -2f * dp1), Size(13f * dp1, 4f * dp1))
        }
        if ((t * 2f).toInt() % 2 == 0) drawCircle(W.rose, 1.6f * dp1, s)
    }
    // Radar in the corner.
    val rc = Offset(w * 0.16f, h * 0.13f)
    val rr = d * 0.1f
    drawCircle(W.deepTeal.a(0.5f), rr, rc)
    for (k in 1..3) drawCircle(W.teal.a(0.25f), rr * k / 3f, rc, style = Stroke(dp1))
    rotate(t * 70f, rc) {
        drawArc(Brush.sweepGradient(listOf(Color.Transparent, Color.Transparent, W.teal.a(0.5f)), rc), 300f, 60f, true, rc - Offset(rr, rr), Size(rr * 2, rr * 2))
    }
    blips.forEach { b ->
        val bp = rc + Offset(cos(b.ph) * rr * b.s, sin(b.ph) * rr * b.s)
        val fade = ((t * 70f / 360f + b.ph / TWO_PI) % 1f)
        drawCircle(W.mint.a(1f - fade), 1.8f * dp1, bp)
    }
    // Corner brackets.
    val L = d * 0.06f
    val inset = 14f * dp1
    for ((x, y, sx, sy) in listOf(Quad(inset, inset, 1f, 1f), Quad(w - inset, inset, -1f, 1f), Quad(inset, h - inset, 1f, -1f), Quad(w - inset, h - inset, -1f, -1f))) {
        drawLine(W.teal.a(0.3f), Offset(x, y), Offset(x + sx * L, y), 1.5f * dp1)
        drawLine(W.teal.a(0.3f), Offset(x, y), Offset(x, y + sy * L), 1.5f * dp1)
    }
    if (floor(t).toInt() % 2 == 0) drawCircle(W.rose.a(0.8f), 2f * dp1, Offset(w - inset - L * 0.4f, inset + L * 0.4f))
}

private data class Quad(val a: Float, val b: Float, val c: Float, val d: Float)

private fun DrawScope.rocket(base: Offset, s: Float, t: Float, thrust: Float) {
    // Exhaust.
    if (thrust > 0f) {
        flame(base + Offset(0f, s * 0.02f), s * 0.3f, -s * 0.9f * thrust, t, 1f, listOf(W.rose.a(0f), W.gold, W.cream))
        flame(base + Offset(0f, s * 0.02f), s * 0.16f, -s * 0.6f * thrust, t, 3f, listOf(W.gold.a(0f), W.cream, Color.White))
    }
    val body = Path().apply {
        moveTo(base.x - s * 0.14f, base.y)
        lineTo(base.x - s * 0.14f, base.y - s * 0.7f)
        cubicTo(base.x - s * 0.14f, base.y - s * 0.95f, base.x, base.y - s * 1.1f, base.x, base.y - s * 1.1f)
        cubicTo(base.x, base.y - s * 1.1f, base.x + s * 0.14f, base.y - s * 0.95f, base.x + s * 0.14f, base.y - s * 0.7f)
        lineTo(base.x + s * 0.14f, base.y)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(Color(0xFFB9C2D9), W.cream, Color(0xFF8E97AF)), base.x - s * 0.14f, base.x + s * 0.14f))
    for (sx in listOf(-1f, 1f)) {
        drawPath(Path().apply {
            moveTo(base.x + sx * s * 0.14f, base.y - s * 0.3f); lineTo(base.x + sx * s * 0.3f, base.y + s * 0.02f); lineTo(base.x + sx * s * 0.14f, base.y); close()
        }, W.rose)
    }
    drawCircle(W.deepTeal, s * 0.07f, Offset(base.x, base.y - s * 0.68f))
    drawCircle(W.teal.a(0.8f), s * 0.07f, Offset(base.x, base.y - s * 0.68f), style = Stroke(s * 0.02f))
    drawRoundRect(W.rose, Offset(base.x - s * 0.14f, base.y - s * 0.42f), Size(s * 0.28f, s * 0.05f), CornerRadius(s * 0.01f))
}

fun DrawScope.spaceRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    val cycle = 6f
    val p = (t % cycle) / cycle
    val lift = smooth01((p - 0.25f) / 0.75f).pow(2f)
    val padY = c.y + d * 0.38f
    // Launch tower.
    drawRect(W.dusk, Offset(c.x - d * 0.24f, padY - d * 0.55f), Size(d * 0.04f, d * 0.55f))
    for (i in 0 until 8) drawLine(W.lavender.a(0.4f), Offset(c.x - d * 0.24f, padY - i * d * 0.07f), Offset(c.x - d * 0.2f, padY - (i + 1) * d * 0.07f), dp1)
    drawRect(W.plum, Offset(c.x - d * 0.35f, padY), Size(d * 0.7f, d * 0.04f))
    // Smoke billowing on the pad.
    for (i in 0 until 9) {
        val sp = ((p * 1.5f + i / 9f) % 1f)
        val side = if (i % 2 == 0) -1f else 1f
        val r = d * (0.04f + 0.1f * sp) * (if (p > 0.2f) 1f else p * 5f)
        drawCircle(Color(0xFFD9DEE9).a(0.5f * (1f - sp)), r, Offset(c.x + side * sp * d * 0.4f, padY - r * 0.4f))
    }
    rocket(Offset(c.x, padY - lift * d * 0.9f), d * 0.42f, t, if (p > 0.15f) 1f else p / 0.15f)
    val left = ((0.25f - p).coerceAtLeast(0f) * cycle).toInt()
    label(m, if (p < 0.25f) "T-0$left" else "LIFTOFF", Offset(c.x + d * 0.25f, c.y - d * 0.35f), d * 0.07f, W.teal, Fraunces)
}
