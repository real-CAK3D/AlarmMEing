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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/* ================================================================== Haunted Hollow */

private fun DrawScope.bat(c: Offset, s: Float, t: Float, col: Color) {
    val f = sin(t * 12f) * s * 0.4f
    val p = Path().apply {
        moveTo(c.x, c.y)
        quadraticTo(c.x - s * 0.5f, c.y - s * 0.4f - f, c.x - s, c.y - f)
        quadraticTo(c.x - s * 0.7f, c.y - f * 0.3f, c.x - s * 0.55f, c.y + s * 0.1f)
        quadraticTo(c.x - s * 0.3f, c.y, c.x, c.y + s * 0.15f)
        quadraticTo(c.x + s * 0.3f, c.y, c.x + s * 0.55f, c.y + s * 0.1f)
        quadraticTo(c.x + s * 0.7f, c.y - f * 0.3f, c.x + s, c.y - f)
        quadraticTo(c.x + s * 0.5f, c.y - s * 0.4f - f, c.x, c.y)
        close()
    }
    drawPath(p, col)
}

private fun DrawScope.ghost(c: Offset, s: Float, t: Float, alpha: Float) {
    val p = Path().apply {
        moveTo(c.x - s * 0.5f, c.y + s * 0.6f)
        lineTo(c.x - s * 0.5f, c.y)
        cubicTo(c.x - s * 0.5f, c.y - s * 0.75f, c.x + s * 0.5f, c.y - s * 0.75f, c.x + s * 0.5f, c.y)
        lineTo(c.x + s * 0.5f, c.y + s * 0.6f)
        for (i in 0 until 4) {
            val x0 = c.x + s * 0.5f - i * s * 0.25f
            quadraticTo(x0 - s * 0.125f, c.y + s * (0.45f + 0.12f * sin(t * 5f + i)), x0 - s * 0.25f, c.y + s * 0.6f)
        }
        close()
    }
    drawPath(p, Color(0xFFEFF4FF).a(alpha))
    drawCircle(Color(0xFF1A1424).a(alpha), s * 0.08f, c + Offset(-s * 0.16f, -s * 0.05f))
    drawCircle(Color(0xFF1A1424).a(alpha), s * 0.08f, c + Offset(s * 0.16f, -s * 0.05f))
    ov(Color(0xFF1A1424).a(alpha), c.x, c.y + s * 0.18f, s * 0.12f, s * 0.18f)
}

internal fun DrawScope.jackO(c: Offset, s: Float, t: Float) {
    glowAt(c, s * 1.6f, Color(0xFFFF8A1A), 0.35f + 0.1f * sin(t * 7f))
    for (k in -2..2) ov(if (k % 2 == 0) Color(0xFFE8731A) else Color(0xFFD8631A), c.x + k * s * 0.22f, c.y, s * 0.55f, s * 0.9f)
    drawRoundRect(Color(0xFF3A5A1A), Offset(c.x - s * 0.06f, c.y - s * 0.6f), Size(s * 0.12f, s * 0.2f), CornerRadius(s * 0.04f))
    val flick = Color(0xFFFFE07A).a(0.8f + 0.2f * sin(t * 13f))
    for (sx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + sx * s * 0.28f, c.y - s * 0.1f); lineTo(c.x + sx * s * 0.12f, c.y - s * 0.1f); lineTo(c.x + sx * s * 0.2f, c.y - s * 0.26f); close() }, flick)
    drawPath(Path().apply {
        moveTo(c.x - s * 0.36f, c.y + s * 0.08f)
        for (i in 1..6) lineTo(c.x - s * 0.36f + i * s * 0.12f, c.y + s * (if (i % 2 == 0) 0.08f else 0.18f))
        lineTo(c.x + s * 0.3f, c.y + s * 0.26f); lineTo(c.x - s * 0.3f, c.y + s * 0.26f); close()
    }, flick)
}

fun DrawScope.spookyBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0A0614), 0.5f to Color(0xFF2A1240), 1f to Color(0xFF1A2A1A))
    twinkle(pts(241, 60), t, 0.5f, listOf(Color(0xFFDDE0FF)), 1.2f * dp1)
    val moon = Offset(w * 0.68f, h * 0.18f)
    glowAt(moon, d * 0.45f, Color(0xFFFFF0C8), 0.35f)
    drawCircle(Color(0xFFFFF0C8), d * 0.14f, moon)
    for (k in 0 until 4) drawCircle(Color(0xFFE0D0A0).a(0.4f), d * (0.015f + k * 0.006f), moon + Offset(cos(k * 2f) * d * 0.06f, sin(k * 1.4f) * d * 0.06f))
    // Bats crossing the moon.
    for (k in 0 until 5) {
        val c = Offset(wrapf(k * 0.21f + t * 0.04f * (1f + k * 0.2f), 1.5f, 0.25f) * w, h * (0.12f + k * 0.04f) + sin(t * 2f + k) * d * 0.03f)
        bat(c, d * (0.025f + (k % 2) * 0.01f), t + k, Color(0xFF0A0610))
    }
    // Haunted house on the hill.
    ridge(h * 0.62f, h * 0.05f, 3f, Color(0xFF120A1A), 1.2f)
    val hx = w * 0.3f
    val hy = h * 0.6f
    val hs = d * 0.3f
    val house = Path().apply {
        moveTo(hx - hs * 0.5f, hy); lineTo(hx - hs * 0.5f, hy - hs * 0.5f); lineTo(hx - hs * 0.6f, hy - hs * 0.5f); lineTo(hx - hs * 0.2f, hy - hs * 0.85f)
        lineTo(hx - hs * 0.15f, hy - hs * 1.15f); lineTo(hx - hs * 0.05f, hy - hs * 1.15f); lineTo(hx, hy - hs * 0.95f)
        lineTo(hx + hs * 0.25f, hy - hs * 0.75f); lineTo(hx + hs * 0.3f, hy - hs * 1.25f); lineTo(hx + hs * 0.4f, hy - hs * 1.25f); lineTo(hx + hs * 0.45f, hy - hs * 0.7f)
        lineTo(hx + hs * 0.6f, hy - hs * 0.55f); lineTo(hx + hs * 0.5f, hy - hs * 0.55f); lineTo(hx + hs * 0.5f, hy); close()
    }
    drawPath(house, Color(0xFF0E0814))
    for ((wx, wy, ph) in listOf(Triple(-0.3f, -0.35f, 0f), Triple(0.15f, -0.3f, 1.3f), Triple(0.33f, -0.9f, 2.6f), Triple(-0.12f, -0.7f, 3.3f))) {
        val on = sin(t * 0.7f + ph) > -0.3f
        val col = if (on) Color(0xFFFFC04A) else Color(0xFF2A1A30)
        drawRect(col, Offset(hx + wx * hs, hy + wy * hs), Size(hs * 0.09f, hs * 0.12f))
        if (on) glowAt(Offset(hx + wx * hs + hs * 0.045f, hy + wy * hs + hs * 0.06f), hs * 0.15f, Color(0xFFFFC04A), 0.3f)
    }
    // Dead tree.
    val tree = Offset(w * 0.86f, h * 0.68f)
    fun branch(a: Offset, ang: Float, len: Float, depth: Int) {
        if (depth == 0) return
        val b = a + Offset(cos(ang), sin(ang)) * len
        drawLine(Color(0xFF0A0610), a, b, depth * 1.6f * dp1, StrokeCap.Round)
        branch(b, ang - 0.45f + sin(t * 0.6f + depth) * 0.03f, len * 0.7f, depth - 1)
        branch(b, ang + 0.4f, len * 0.68f, depth - 1)
    }
    branch(tree, -Math.PI.toFloat() / 2f, h * 0.12f, 6)
    drawRect(Color(0xFF0E1A10), Offset(0f, h * 0.7f), Size(w, h * 0.3f))
    ridge(h * 0.7f, h * 0.015f, 6f, Color(0xFF0E1A10), 4f)
    // Graves and pumpkins.
    for (k in 0 until 4) {
        val g = Offset(w * (0.08f + k * 0.18f), h * (0.78f + (k % 2) * 0.03f))
        drawRoundRect(Color(0xFF3A3A4A), Offset(g.x - d * 0.035f, g.y - d * 0.08f), Size(d * 0.07f, d * 0.09f), CornerRadius(d * 0.035f, d * 0.035f))
        drawLine(Color(0xFF22222E), Offset(g.x - d * 0.015f, g.y - d * 0.05f), Offset(g.x + d * 0.015f, g.y - d * 0.05f), d * 0.006f)
    }
    jackO(Offset(w * 0.25f, h * 0.92f), d * 0.07f, t)
    jackO(Offset(w * 0.75f, h * 0.9f), d * 0.055f, t + 1.7f)
    // Ghosts drift up and fade.
    for (k in 0 until 2) {
        val cyc = ((t * 0.08f + k * 0.5f) % 1f)
        val c = Offset(w * (0.55f + k * 0.25f) + sin(t * 1.2f + k) * d * 0.04f, h * (0.8f - cyc * 0.5f))
        ghost(c, d * 0.09f, t, 0.55f * sin(cyc * Math.PI.toFloat()))
    }
    // Ground fog.
    for (k in 0 until 6) {
        val x = wrapf(k / 6f + t * 0.01f * (1 + k % 2) * (1f + vortex * 3f), 1.4f, 0.2f) * w
        drawOval(Color(0xFFB0B8D0).a(0.08f), Offset(x - d * 0.4f, h * (0.82f + (k % 3) * 0.05f)), Size(d * 0.8f, h * 0.08f))
    }
}

fun DrawScope.spookyRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val pop = 1f + 0.06f * abs(sin(t * 4f))
    scale(pop, c) { jackO(c, d * 0.32f, t) }
    for (k in 0 until 3) {
        val a = t * 1.3f + k * 2.1f
        bat(c + Offset(cos(a) * d * 0.42f, sin(a) * d * 0.25f - d * 0.15f), d * 0.05f, t + k, Color(0xFF1A0A24))
    }
}

/* ================================================================== Vinyl Club */

private val discoSpots = pts(251, 40)

internal fun DrawScope.record(c: Offset, r: Float, rot: Float, labelCol: Color) {
    drawCircle(Color(0xFF0A0A0E), r, c)
    for (k in 1..14) drawCircle(Color.White.a(0.04f + (k % 3) * 0.015f), r * (0.4f + k * 0.04f), c, style = Stroke(0.8f))
    rotate(rot, c) {
        drawArc(Color.White.a(0.12f), -30f, 40f, false, c - Offset(r * 0.8f, r * 0.8f), Size(r * 1.6f, r * 1.6f), style = Stroke(r * 0.15f))
        drawArc(Color.White.a(0.12f), 150f, 40f, false, c - Offset(r * 0.8f, r * 0.8f), Size(r * 1.6f, r * 1.6f), style = Stroke(r * 0.15f))
        drawCircle(labelCol, r * 0.33f, c)
        drawArc(Color.White.a(0.4f), 0f, 90f, true, c - Offset(r * 0.33f, r * 0.33f), Size(r * 0.66f, r * 0.66f))
    }
    drawCircle(Color(0xFFEDE6DA), r * 0.04f, c)
}

fun DrawScope.vinylBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF07020F), 0.5f to Color(0xFF1A0830), 1f to Color(0xFF0A0418))
    val beat = (t * 2f) % 1f
    val kick = (1f - beat).pow(3)
    // Lasers fanning from the stage.
    for (k in 0 until 8) {
        val base = Offset(w * (if (k % 2 == 0) 0.1f else 0.9f), h * 0.98f)
        val a = -Math.PI.toFloat() / 2f + sin(t * 0.9f + k) * 0.7f
        val col = listOf(Color(0xFF00FFC8), Color(0xFFFF2BD6), Color(0xFF6E5AFF), Color(0xFFFFE15A))[k % 4]
        drawLine(col.a(0.35f + 0.3f * kick), base, base + Offset(cos(a), sin(a)) * h * 1.2f, 1.6f * dp1)
    }
    // Mirror ball.
    val ball = Offset(w * 0.5f, h * 0.17f)
    val br = d * 0.1f
    drawLine(Color(0xFF8A8A9A), Offset(ball.x, 0f), ball, dp1)
    drawCircle(Color(0xFF6A6A7A), br, ball)
    for (row in -4..4) {
        val y = ball.y + row * br / 4.5f
        val half = br * kotlin.math.sqrt((1f - (row / 4.6f).pow(2)).coerceAtLeast(0f))
        val n = (half / (br / 5f)).toInt().coerceAtLeast(1)
        for (i in 0 until n * 2) {
            val x = ball.x - half + (i + 0.5f) * half / n
            val lit = sin(i * 1.7f + row * 2.3f + t * 4f) > 0.6f
            drawRect(if (lit) Color.White else Color(0xFFB0B0C8).a(0.6f), Offset(x - br / 12f, y - br / 12f), Size(br / 6.5f, br / 6.5f))
        }
    }
    // Reflection spots sweep the walls.
    discoSpots.forEach { p ->
        val a = p.ph + t * 0.5f * (1f + vortex)
        val c = Offset(wrapf(p.x + a * 0.05f) * w, (p.y * 0.8f + 0.1f) * h)
        drawCircle(listOf(Color(0xFFFF2BD6), Color(0xFF00FFC8), Color.White, Color(0xFFFFE15A))[p.k % 4].a(0.35f * (0.5f + 0.5f * sin(t * 3f + p.ph))), (2f + p.s * 4f) * dp1, c)
    }
    // Floating notes.
    for (k in 0 until 6) {
        val f = ((t * 0.08f + k / 6f) % 1f)
        label(m, listOf("♪", "♫", "♬", "♩")[k % 4] + "\uFE0E", Offset(w * (0.15f + k * 0.14f) + sin(t + k) * d * 0.03f, h * (0.75f - f * 0.5f)), d * 0.06f, Color.White.a(0.6f * sin(f * Math.PI.toFloat())), null)
    }
    // Spinning record and EQ bars along the bottom.
    record(Offset(w * 0.82f, h * 0.68f), d * 0.17f, t * 200f, Color(0xFFFF2BD6))
    val bars = 22
    for (i in 0 until bars) {
        val lv = (0.25f + 0.45f * abs(sin(i * 0.9f + t * 5f)) * (0.6f + 0.4f * kick) + 0.2f * abs(sin(i * 0.37f - t * 3f))).coerceAtMost(1f)
        val bh = h * 0.2f * lv
        val x = w * i / bars
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFF2BD6).a(0.6f), Color(0xFF6E5AFF).a(0.6f), Color(0xFF00FFC8).a(0.6f)), h - bh, h), Offset(x + 2f * dp1, h - bh), Size(w / bars - 4f * dp1, bh))
    }
}

fun DrawScope.vinylRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val kick = (1f - (t * 2f) % 1f).pow(3)
    for (k in 0 until 3) drawCircle(listOf(Color(0xFFFF2BD6), Color(0xFF00FFC8), Color(0xFF6E5AFF))[k].a(0.4f * kick), d * (0.4f + k * 0.03f + kick * 0.04f), c, style = Stroke(d * 0.008f))
    record(c, d * 0.38f, t * 200f, Color(0xFF00FFC8))
    // Tone arm.
    val pivot = c + Offset(d * 0.42f, -d * 0.38f)
    drawCircle(Color(0xFFB0B0C0), d * 0.04f, pivot)
    drawLine(Color(0xFFD0D0DA), pivot, c + Offset(d * 0.16f, d * 0.04f), d * 0.018f, StrokeCap.Round)
    drawRect(Color(0xFFD0D0DA), c + Offset(d * 0.12f, d * 0.02f), Size(d * 0.06f, d * 0.04f))
}

/* ================================================================== Game Day */

private val crowd = pts(261, 220)

fun DrawScope.gameBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF02050C), 0.35f to Color(0xFF0A1424), 1f to Color(0xFF0A1A0E))
    // Stadium lights.
    for (side in listOf(0.12f, 0.88f)) {
        val c = Offset(w * side, h * 0.08f)
        for (i in 0 until 3) for (j in 0 until 4) drawCircle(Color.White, d * 0.012f, c + Offset((j - 1.5f) * d * 0.03f, i * d * 0.03f))
        glowAt(c + Offset(0f, d * 0.03f), d * 0.35f, Color(0xFFE6F0FF), 0.35f)
        drawPath(Path().apply { moveTo(c.x, c.y); lineTo(w * 0.5f - (0.5f - side) * w * 0.2f, h * 0.9f); lineTo(w * 0.5f + (side - 0.5f) * w * 1.2f, h * 0.9f); close() }, Brush.verticalGradient(listOf(Color.White.a(0.06f), Color.Transparent), c.y, h * 0.9f))
    }
    // Crowd with camera flashes.
    crowd.forEach { p ->
        val c = Offset(p.x * w, h * (0.26f + p.y * 0.16f))
        drawCircle(listOf(Color(0xFF2A3A5A), Color(0xFF3A2A3A), Color(0xFF2A4A3A))[p.k % 3].a(0.8f), (2f + p.s * 1.5f) * dp1, c + Offset(0f, sin(t * 6f + p.ph) * dp1 * (1f + vortex * 3f)))
        if (Random(p.k + floor(t * 5f).toInt() * 997).nextFloat() < 0.02f) glowAt(c, 10f * dp1, Color.White, 0.9f)
    }
    // Field with perspective yard lines.
    val top = h * 0.44f
    val field = Path().apply { moveTo(w * 0.2f, top); lineTo(w * 0.8f, top); lineTo(w * 1.2f, h); lineTo(-w * 0.2f, h); close() }
    drawPath(field, Brush.verticalGradient(listOf(Color(0xFF1E5A2A), Color(0xFF2E7A3A)), top, h))
    for (i in 0 until 10) {
        val f = (i / 10f + (t * 0.05f) % 0.1f).pow(1.7f)
        val y = top + f * (h - top)
        val xl = w * 0.2f - f * w * 0.4f
        val xr = w * 0.8f + f * w * 0.4f
        drawRect(Color.White.a(0.04f), Offset(xl, y), Size(xr - xl, (h - top) * 0.04f * (0.3f + f)))
        drawLine(Color.White.a(0.6f), Offset(xl, y), Offset(xr, y), (1f + f * 2f) * dp1)
    }
    // Scoreboard: dot-matrix clock.
    val sb = Offset(w * 0.5f, h * 0.14f)
    drawRoundRect(Color(0xFF0A0A0A).a(0.8f), Offset(sb.x - w * 0.24f, sb.y - h * 0.05f), Size(w * 0.48f, h * 0.1f), CornerRadius(6f * dp1))
    drawRoundRect(Color(0xFFFFB02A).a(0.5f), Offset(sb.x - w * 0.24f, sb.y - h * 0.05f), Size(w * 0.48f, h * 0.1f), CornerRadius(6f * dp1), style = Stroke(1.5f * dp1))
    label(m, "HOME  WAKE", Offset(sb.x, sb.y - h * 0.025f), d * 0.035f, Color(0xFFFFB02A).a(0.55f), Cinzel)
    val secs = (59 - floor(t).toInt() % 60).toString().padStart(2, '0')
    label(m, "00:$secs", Offset(sb.x, sb.y + h * 0.018f), d * 0.06f, Color(0xFFFF4A2A).a(0.6f), Cinzel)
    // Football spiralling across.
    val f = (t * 0.25f) % 1f
    val bx = -w * 0.1f + f * w * 1.2f
    val by = h * 0.6f - sin(f * Math.PI.toFloat()) * h * 0.35f
    rotate(-30f + f * 60f, Offset(bx, by)) {
        ov(Color(0xFF7A3A1A), bx, by, d * 0.1f, d * 0.06f)
        drawLine(Color.White, Offset(bx - d * 0.02f, by), Offset(bx + d * 0.02f, by), dp1 * 2f)
        for (k in -2..2) drawLine(Color.White, Offset(bx + k * d * 0.008f, by - d * 0.008f), Offset(bx + k * d * 0.008f, by + d * 0.008f), dp1 * 1.5f)
    }
}

fun DrawScope.gameRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    glowAt(c, d * 0.5f, Color(0xFFFFB02A), 0.3f)
    rotate(t * 300f, c) {
        ov(Color(0xFF7A3A1A), c.x, c.y, d * 0.6f, d * 0.36f)
        drawLine(Color.White, Offset(c.x - d * 0.25f, c.y - d * 0.09f), Offset(c.x - d * 0.25f, c.y + d * 0.09f), d * 0.015f)
        drawLine(Color.White, Offset(c.x + d * 0.25f, c.y - d * 0.09f), Offset(c.x + d * 0.25f, c.y + d * 0.09f), d * 0.015f)
        drawLine(Color.White, Offset(c.x - d * 0.1f, c.y), Offset(c.x + d * 0.1f, c.y), d * 0.012f)
        for (k in -3..3) drawLine(Color.White, Offset(c.x + k * d * 0.03f, c.y - d * 0.03f), Offset(c.x + k * d * 0.03f, c.y + d * 0.03f), d * 0.01f)
    }
    for (i in 0 until 8) {
        val a = i / 8f * TWO_PI
        val r = d * (0.42f + 0.03f * sin(t * 8f + i))
        drawLine(Color(0xFFFFB02A).a(0.7f), c + Offset(cos(a), sin(a)) * d * 0.36f, c + Offset(cos(a), sin(a)) * r, d * 0.012f, StrokeCap.Round)
    }
}

/* ================================================================== Kaleidoscope */

private val shards = pts(271, 9)
private val kaleidoCols = listOf(Color(0xFFFF3D7F), Color(0xFFFFB82E), Color(0xFF2EE6D6), Color(0xFF7A5CFF), Color(0xFF3DFF8A), Color(0xFFFF6A3D))

internal fun DrawScope.mandala(c: Offset, R: Float, t: Float, folds: Int = 12, sizeK: Float = 1f, alpha: Float = 1f) {
    val seg = 360f / folds
    for (f in 0 until folds) rotate(f * seg, c) {
        val mirror = f % 2 == 1
        scale(if (mirror) -1f else 1f, 1f, c) {
            shards.forEachIndexed { i, p ->
                val rr = R * (0.1f + 0.85f * ((p.y + t * 0.03f * p.sp) % 1f))
                val ang = Math.toRadians((-90.0 + (p.x * seg * 0.9).toDouble() + sin(t * 0.4f + p.ph) * seg * 0.2)).toFloat()
                val q = c + Offset(cos(ang), sin(ang)) * rr
                val sz = R * (0.04f + p.s * 0.07f) * (0.6f + 0.4f * rr / R) * sizeK
                val col = kaleidoCols[(i + (t * 0.3f).toInt()) % kaleidoCols.size]
                when (p.k % 3) {
                    0 -> drawPath(diamondPath(q, sz * 0.5f, sz), col.a(0.8f * alpha))
                    1 -> drawCircle(col.a(0.75f * alpha), sz * 0.6f, q)
                    else -> drawPath(starPath(q, sz, 4, 0.4f, t), col.a(0.8f * alpha))
                }
            }
        }
    }
}

fun DrawScope.kaleidoBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0A0418), 0.5f to Color(0xFF16062A), 1f to Color(0xFF060212))
    val c = Offset(w / 2, h * 0.42f)
    val R = maxOf(w, h) * 0.75f
    rotate(t * 6f * (1f + vortex * 4f), c) { mandala(c, R, t, sizeK = 0.5f, alpha = 0.6f) }
    rotate(-t * 10f, c) { mandala(c, R * 0.45f, t * 1.3f + 7f, 8, sizeK = 0.7f, alpha = 0.7f) }
    for (k in 1..6) drawCircle(Color.White.a(0.05f), d * 0.1f * k, c, style = Stroke(dp1))
    drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.a(0.55f)), c, maxOf(w, h) * 0.75f))
}

fun DrawScope.kaleidoRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val R = d * 0.46f
    val path = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, R)) }
    drawCircle(Color(0xFF0A0418), R, c)
    clipPath(path) { rotate(t * 30f, c) { mandala(c, R * 1.2f, t * 2f) } }
    drawCircle(Brush.sweepGradient(kaleidoCols + kaleidoCols.first(), c), R, c, style = Stroke(d * 0.025f))
}

/* ================================================================== Rainy Window */

private val bokeh = pts(281, 40)
private val drops = pts(282, 34)

fun DrawScope.rainBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0E1424), 0.6f to Color(0xFF1A2238), 1f to Color(0xFF241A2A))
    // City lights, out of focus.
    val bcols = listOf(Color(0xFFFFB86B), Color(0xFFFF6B8A), Color(0xFF6BC8FF), Color(0xFFFFE08A))
    bokeh.forEach { p ->
        val c = Offset((p.x + sin(t * 0.05f * p.sp + p.ph) * 0.01f) * w, h * (0.35f + p.y * 0.6f))
        val r = (10f + p.s * 26f) * dp1
        val col = bcols[p.k % 4]
        drawCircle(col.a(0.12f + 0.08f * sin(t * 0.5f * p.sp + p.ph)), r, c)
        drawCircle(col.a(0.18f), r, c, style = Stroke(1.2f * dp1))
    }
    // Fog on the glass.
    drawRect(Color(0xFFB0B8D0).a(0.06f))
    // Static beads.
    pts(283, 140).forEach { p -> drawCircle(Color.White.a(0.12f), (0.8f + p.s * 1.6f) * dp1, Offset(p.x * w, p.y * h)) }
    // Running drops leave trails.
    drops.forEach { p ->
        val speed = 0.04f + p.sp * 0.08f * (1f + vortex * 2f)
        val cyc = (t * speed + p.ph) % 1.3f
        val y = (cyc - 0.15f) * h
        val x = p.x * w + wiggle(cyc * 6f + p.ph) * 4f * dp1
        val r = (2.5f + p.s * 3.5f) * dp1
        drawLine(Color.White.a(0.08f), Offset(x, y - h * 0.15f), Offset(x, y), r * 0.5f, StrokeCap.Round)
        drawCircle(Color(0xFF1A2238).a(0.6f), r, Offset(x, y))
        drawCircle(Color.White.a(0.45f), r, Offset(x, y), style = Stroke(dp1))
        drawCircle(Color.White.a(0.7f), r * 0.3f, Offset(x - r * 0.3f, y - r * 0.35f))
    }
    // Window frame and a candle-warm sill.
    drawRect(Color(0xFF0A0C14), Offset(w * 0.5f - 4f * dp1, 0f), Size(8f * dp1, h))
    drawRect(Color(0xFF0A0C14), Offset(0f, h * 0.48f), Size(w, 8f * dp1))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF2A1A14), Color(0xFF140C0A)), h * 0.93f, h), Offset(0f, h * 0.93f), Size(w, h * 0.07f))
    val candle = Offset(w * 0.18f, h * 0.93f)
    drawRoundRect(Color(0xFFF2E8D8), Offset(candle.x - d * 0.025f, candle.y - d * 0.09f), Size(d * 0.05f, d * 0.09f), CornerRadius(d * 0.006f))
    flame(Offset(candle.x, candle.y - d * 0.09f), d * 0.025f, d * 0.06f, t, 1f, listOf(Color(0xFFFFE6A0), Color(0xFFFF9A3A)))
    glowAt(Offset(candle.x, candle.y - d * 0.12f), d * 0.3f, Color(0xFFFFB86B), 0.3f)
    // Lightning bloom far off.
    val lf = t % 17f
    if (lf < 0.3f) drawRect(Color(0xFFCFE0FF).a(0.12f * (1f - lf / 0.3f)))
}

fun DrawScope.rainRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val cyc = (t % 2f) / 2f
    // A drop falls, then rings spread.
    if (cyc < 0.35f) {
        val y = c.y - d * 0.45f + (cyc / 0.35f).pow(2) * d * 0.45f
        drawPath(Path().apply {
            moveTo(c.x, y - d * 0.07f)
            cubicTo(c.x + d * 0.04f, y - d * 0.01f, c.x + d * 0.04f, y + d * 0.04f, c.x, y + d * 0.04f)
            cubicTo(c.x - d * 0.04f, y + d * 0.04f, c.x - d * 0.04f, y - d * 0.01f, c.x, y - d * 0.07f)
            close()
        }, Color(0xFF9AD0FF))
    }
    for (k in 0 until 4) {
        val f = ((cyc - 0.35f) / 0.65f - k * 0.18f)
        if (f in 0f..1f) drawOval(Color(0xFF9AD0FF).a(1f - f), Offset(c.x - d * 0.48f * f, c.y - d * 0.2f * f), Size(d * 0.96f * f, d * 0.4f * f), style = Stroke(d * 0.016f))
    }
    glowAt(c, d * 0.3f, Color(0xFF6BC8FF), 0.2f)
}
