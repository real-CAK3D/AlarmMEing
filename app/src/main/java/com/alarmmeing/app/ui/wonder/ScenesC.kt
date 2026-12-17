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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/* ================================================================== Lighthouse Storm */

private val rain = pts(191, 160)

private fun DrawScope.waves(t: Float, baseY: Float, amp: Float, col: Color, ph: Float, speed: Float) {
    val w = size.width
    val p = Path()
    p.moveTo(0f, size.height)
    for (i in 0..60) {
        val x = i / 60f * w
        val y = baseY + sin(i * 0.45f + t * speed + ph) * amp + sin(i * 0.17f - t * speed * 0.6f + ph) * amp * 0.8f
        p.lineTo(x, y)
    }
    p.lineTo(w, size.height); p.close()
    drawPath(p, col)
}

private fun DrawScope.gull(c: Offset, s: Float, t: Float, col: Color) {
    val flap = sin(t * 6f) * s * 0.3f
    val p = Path().apply {
        moveTo(c.x - s, c.y - flap); quadraticTo(c.x - s * 0.5f, c.y - s * 0.4f - flap * 0.5f, c.x, c.y)
        quadraticTo(c.x + s * 0.5f, c.y - s * 0.4f - flap * 0.5f, c.x + s, c.y - flap)
    }
    drawPath(p, col, style = Stroke(s * 0.12f, cap = StrokeCap.Round))
}

fun DrawScope.lighthouseBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0A1020), 0.5f to Color(0xFF1A2638), 1f to Color(0xFF0A1420))
    for (k in 0 until 4) cloud(Offset(wrapf(k * 0.33f - t * 0.01f, 1.6f, 0.3f) * w, h * (0.06f + k * 0.05f)), d * (0.5f + k * 0.1f), Color(0xFF2A3548).a(0.8f))
    // Lightning every 9 s.
    val lf = t % 9f
    if (lf < 0.5f) {
        drawRect(Color(0xFFCFE0FF).a(0.25f * (1f - lf / 0.5f)))
        val r = Random(floor(t / 9f).toInt())
        var p = Offset(w * (0.2f + r.nextFloat() * 0.3f), 0f)
        val bolt = Path().apply { moveTo(p.x, p.y) }
        while (p.y < h * 0.5f) { p += Offset((r.nextFloat() - 0.5f) * d * 0.08f, d * 0.05f); bolt.lineTo(p.x, p.y) }
        drawPath(bolt, Color.White.a(1f - lf / 0.5f), style = Stroke(2.5f * dp1))
    }
    // Rotating beam.
    val lamp = Offset(w * 0.72f, h * 0.42f)
    val ang = t * (0.8f + vortex * 2f)
    val dir = cos(ang)
    val reach = w * 1.4f
    val spread = 0.12f
    val beam = Path().apply {
        moveTo(lamp.x, lamp.y)
        lineTo(lamp.x + dir * reach, lamp.y - reach * spread * abs(dir) - h * 0.05f)
        lineTo(lamp.x + dir * reach, lamp.y + reach * spread * abs(dir) - h * 0.05f)
        close()
    }
    drawPath(beam, Brush.radialGradient(listOf(Color(0xFFFFF2B0).a(0.55f * abs(dir)), Color.Transparent), lamp, reach))
    glowAt(lamp, d * 0.12f, Color(0xFFFFF2B0), 0.7f)
    // Rocks and tower.
    val rock = Path().apply { moveTo(w * 0.5f, h); lineTo(w * 0.58f, h * 0.66f); lineTo(w * 0.7f, h * 0.62f); lineTo(w * 0.86f, h * 0.65f); lineTo(w * 1.0f, h * 0.7f); lineTo(w, h); close() }
    drawPath(rock, Color(0xFF0C1218))
    val tw = d * 0.09f
    val towerTop = lamp.y + d * 0.03f
    val tower = Path().apply { moveTo(lamp.x - tw * 0.5f, towerTop); lineTo(lamp.x + tw * 0.5f, towerTop); lineTo(lamp.x + tw * 0.75f, h * 0.64f); lineTo(lamp.x - tw * 0.75f, h * 0.64f); close() }
    drawPath(tower, Color(0xFFEDE6DA))
    clipPath(tower) { for (i in 0 until 4) drawRect(Color(0xFFC0392B), Offset(lamp.x - tw, towerTop + i * (h * 0.64f - towerTop) / 4f), Size(tw * 2, (h * 0.64f - towerTop) / 8f)) }
    drawRect(Color(0xFF1A1A1A), Offset(lamp.x - tw * 0.55f, lamp.y - d * 0.04f), Size(tw * 1.1f, d * 0.07f))
    drawRect(Color(0xFFFFF2B0), Offset(lamp.x - tw * 0.35f, lamp.y - d * 0.03f), Size(tw * 0.7f, d * 0.05f))
    drawPath(Path().apply { moveTo(lamp.x - tw * 0.6f, lamp.y - d * 0.04f); lineTo(lamp.x, lamp.y - d * 0.09f); lineTo(lamp.x + tw * 0.6f, lamp.y - d * 0.04f); close() }, Color(0xFF1A1A1A))
    // Sea.
    waves(t, h * 0.72f, h * 0.012f, Color(0xFF16304A), 0f, 1.2f)
    waves(t, h * 0.8f, h * 0.018f, Color(0xFF10253A), 2f, 1.6f)
    waves(t, h * 0.9f, h * 0.022f, Color(0xFF0A1A2A), 4f, 2f)
    for (i in 0 until 12) {
        val x = ((i * 0.09f + t * 0.03f) % 1.1f) * w
        drawCircle(Color.White.a(0.3f), 2f * dp1, Offset(x, h * 0.8f + sin(i * 0.45f * 60f / 12f + t * 1.6f + 2f) * h * 0.018f))
    }
    for (k in 0 until 3) {
        val c = Offset(wrapf(0.1f + k * 0.3f + t * 0.02f * (1 + k * 0.3f), 1.4f, 0.2f) * w, h * (0.25f + 0.05f * sin(t * 0.4f + k)))
        gull(c, d * 0.025f, t + k, Color(0xFFDDE4EE))
    }
    rain.forEach { p ->
        val c = Offset(wrapf(p.x - t * 0.05f) * w, wrapf(p.y + t * 0.6f * p.sp) * h)
        drawLine(Color(0xFFAFC4DD).a(0.25f), c, c + Offset(-4f * dp1, 14f * dp1), dp1)
    }
}

fun DrawScope.lighthouseRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    rotate(t * 90f, c) {
        for (s in listOf(-1f, 1f)) {
            val beam = Path().apply { moveTo(c.x, c.y); lineTo(c.x + s * d * 0.5f, c.y - d * 0.08f); lineTo(c.x + s * d * 0.5f, c.y + d * 0.08f); close() }
            drawPath(beam, Brush.radialGradient(listOf(Color(0xFFFFF2B0).a(0.7f), Color.Transparent), c, d * 0.5f))
        }
    }
    glowAt(c, d * 0.25f, Color(0xFFFFF2B0), 0.9f)
    drawCircle(Color(0xFFFFF8D8), d * 0.06f, c)
    drawCircle(Color(0xFF1A1A1A), d * 0.12f, c, style = Stroke(d * 0.015f))
    for (i in 0 until 6) rotate(i * 60f, c) { drawLine(Color(0xFF1A1A1A), Offset(c.x, c.y - d * 0.12f), Offset(c.x, c.y - d * 0.07f), d * 0.01f) }
}

/* ================================================================== Zen Garden */

private val maples = pts(201, 14)
private class Stone(val x: Float, val y: Float, val r: Float)
private val stones = listOf(Stone(0.3f, 0.48f, 0.075f), Stone(0.68f, 0.7f, 0.06f), Stone(0.42f, 0.86f, 0.04f))

fun DrawScope.zenBackground(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1C1A), Color(0xFF2E2A25), Color(0xFF26221E))))
    // Raked sand: straight lines that bend into rings around the stones.
    for (i in 0 until 40) {
        val y0 = h * (0.3f + i * 0.0175f)
        val p = Path()
        for (j in 0..60) {
            val x = j / 60f * w
            var y = y0
            stones.forEach { s ->
                val sc = Offset(s.x * w, s.y * h)
                val dx = x - sc.x
                val r = s.r * d * 2.6f
                if (abs(dx) < r) {
                    val k = cos(dx / r * Math.PI.toFloat() / 2f)
                    y += (if (y0 < sc.y) -1f else 1f) * k * k * d * 0.05f * (1f - (abs(y0 - sc.y) / (h * 0.25f)).coerceIn(0f, 1f))
                }
            }
            if (j == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, Color(0xFFD9CBB0).a(0.12f), style = Stroke(1.2f * dp1))
    }
    stones.forEach { s ->
        val sc = Offset(s.x * w, s.y * h)
        for (k in 1..4) drawOval(Color(0xFFD9CBB0).a(0.13f), Offset(sc.x - s.r * d * (1.2f + k * 0.35f), sc.y - s.r * d * (0.7f + k * 0.2f)), Size(s.r * d * (2.4f + k * 0.7f), s.r * d * (1.4f + k * 0.4f)), style = Stroke(1.2f * dp1))
        ov(Color.Black.a(0.35f), sc.x + s.r * d * 0.2f, sc.y + s.r * d * 0.4f, s.r * d * 2.2f, s.r * d * 0.8f)
        ov(Color(0xFF4A4540), sc.x, sc.y, s.r * d * 2f, s.r * d * 1.3f)
        ov(Color(0xFF6A645C), sc.x - s.r * d * 0.2f, sc.y - s.r * d * 0.2f, s.r * d * 1.2f, s.r * d * 0.6f)
    }
    // Bamboo on the left, swaying.
    for (k in 0 until 3) {
        val x0 = w * (0.04f + k * 0.06f)
        val sway = sin(t * 0.5f + k) * d * 0.02f
        for (seg in 0 until 8) {
            val y = h * (0.02f + seg * 0.05f)
            val x = x0 + sway * (1f - seg / 8f)
            drawRoundRect(Color(0xFF6E8A4A).a(0.85f), Offset(x - 5f * dp1, y), Size(10f * dp1, h * 0.048f), CornerRadius(3f * dp1))
            drawLine(Color(0xFF3E5228), Offset(x - 6f * dp1, y), Offset(x + 6f * dp1, y), 2f * dp1)
        }
        for (l in 0 until 3) rotate(30f + l * 25f + sin(t + l) * 5f, Offset(x0 + sway, h * (0.1f + l * 0.08f))) {
            ov(Color(0xFF7FA05A).a(0.8f), x0 + sway + d * 0.05f, h * (0.1f + l * 0.08f), d * 0.1f, d * 0.02f)
        }
    }
    // Moon and maple leaves drifting down.
    glowAt(Offset(w * 0.8f, h * 0.12f), d * 0.2f, Color(0xFFF4E8D0), 0.3f)
    drawCircle(Color(0xFFF4E8D0), d * 0.06f, Offset(w * 0.8f, h * 0.12f))
    maples.forEach { p ->
        val c = Offset((p.x + wiggle(t * 0.25f * p.sp + p.ph) * 0.05f) * w, wrapf(p.y + t * 0.02f * p.sp) * h)
        val s = (6f + p.s * 6f) * dp1
        rotate(t * 40f * p.sp + p.ph * 50f, c) { drawPath(starPath(c, s, 5, 0.45f), if (p.k % 3 == 0) Color(0xFFE0703A) else Color(0xFFC0392B)) }
    }
}

fun DrawScope.zenRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    // An ensō brushed on, rests, then fades.
    val cyc = (t % 5f) / 5f
    val sweep = smooth01(cyc / 0.5f) * 330f
    val fade = if (cyc > 0.8f) 1f - (cyc - 0.8f) / 0.2f else 1f
    val n = 160
    fun at(u: Float): Offset {
        val a = Math.toRadians((-80.0 + u * 330.0)).toFloat()
        val r = d * 0.36f + sin(u * 13f) * d * 0.006f
        return c + Offset(cos(a) * r, sin(a) * r)
    }
    for (i in 0 until n) {
        val u = i / n.toFloat()
        if (u * 330f > sweep) break
        val wdt = d * (0.06f - u * 0.042f)
        drawLine(Color(0xFFF4E8D0).a(0.92f * fade), at(u), at(u + 1f / n), wdt, StrokeCap.Round)
    }
    drawCircle(Color(0xFFC0392B).a(fade), d * 0.05f, c + Offset(d * 0.22f, d * 0.24f))
}

/* ================================================================== Lost World */

private fun DrawScope.fern(base: Offset, len: Float, ang: Float, col: Color, t: Float) {
    rotate(ang + sin(t) * 4f, base) {
        drawLine(col, base, Offset(base.x, base.y - len), len * 0.03f)
        for (i in 1 until 9) {
            val y = base.y - len * i / 9f
            val l = len * 0.3f * (1f - i / 10f)
            drawLine(col, Offset(base.x, y), Offset(base.x - l, y - l * 0.4f), len * 0.02f)
            drawLine(col, Offset(base.x, y), Offset(base.x + l, y - l * 0.4f), len * 0.02f)
        }
    }
}

private fun DrawScope.longNeck(c: Offset, s: Float, t: Float, col: Color) {
    val step = sin(t * 2f)
    ov(col, c.x, c.y, s * 1.6f, s * 0.7f)
    for ((lx, ph) in listOf(-0.45f to 0f, 0.4f to Math.PI.toFloat())) {
        val sw = sin(t * 2f + ph) * s * 0.06f
        drawRoundRect(col, Offset(c.x + s * lx + sw - s * 0.08f, c.y), Size(s * 0.16f, s * 0.5f), CornerRadius(s * 0.05f))
    }
    val neck = Path().apply {
        moveTo(c.x + s * 0.6f, c.y - s * 0.1f)
        quadraticTo(c.x + s * 1.1f, c.y - s * 0.4f, c.x + s * 1.15f, c.y - s * (1.1f + step * 0.03f))
    }
    drawPath(neck, col, style = Stroke(s * 0.2f, cap = StrokeCap.Round))
    ov(col, c.x + s * 1.25f, c.y - s * (1.12f + step * 0.03f), s * 0.3f, s * 0.16f)
    val tail = Path().apply { moveTo(c.x - s * 0.7f, c.y); quadraticTo(c.x - s * 1.3f, c.y + s * 0.1f, c.x - s * 1.7f, c.y + sin(t) * s * 0.1f) }
    drawPath(tail, col, style = Stroke(s * 0.14f, cap = StrokeCap.Round))
}

private fun DrawScope.ptero(c: Offset, s: Float, t: Float, col: Color) {
    val flap = sin(t * 4f) * s * 0.35f
    val p = Path().apply {
        moveTo(c.x - s, c.y - flap); lineTo(c.x - s * 0.2f, c.y - s * 0.1f); lineTo(c.x + s * 0.3f, c.y - s * 0.05f)
        lineTo(c.x + s * 0.55f, c.y - s * 0.12f); lineTo(c.x + s * 0.3f, c.y + s * 0.05f); lineTo(c.x + s, c.y - flap); lineTo(c.x, c.y + s * 0.08f); close()
    }
    drawPath(p, col)
}

fun DrawScope.dinoBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF2A1A3A), 0.35f to Color(0xFF8A3A3A), 0.55f to Color(0xFFE08A4A), 1f to Color(0xFF2A3A1A))
    // Volcano with an ash plume and lava glow.
    val vx = w * 0.62f
    val vtop = h * 0.36f
    for (k in 0 until 8) {
        val f = ((t * 0.05f + k / 8f) % 1f)
        drawCircle(Color(0xFF3A2A2A).a(0.5f * (1f - f)), d * (0.04f + f * 0.12f), Offset(vx + f * d * 0.25f + sin(k + t * 0.3f) * d * 0.02f, vtop - f * h * 0.3f))
    }
    glowAt(Offset(vx, vtop), d * 0.15f, Color(0xFFFF6A2A), 0.6f + 0.2f * sin(t * 3f))
    val volcano = Path().apply { moveTo(vx - w * 0.4f, h * 0.62f); lineTo(vx - w * 0.06f, vtop); lineTo(vx + w * 0.06f, vtop); lineTo(vx + w * 0.42f, h * 0.62f); close() }
    drawPath(volcano, Color(0xFF3A2430))
    for (k in 0 until 3) {
        val p = Path().apply {
            moveTo(vx + (k - 1) * w * 0.03f, vtop)
            for (j in 1..10) lineTo(vx + (k - 1) * w * (0.03f + j * 0.012f) + sin(j + t * 0.5f) * dp1 * 3f, vtop + j * (h * 0.62f - vtop) / 14f)
        }
        drawPath(p, Color(0xFFFF7A2A).a(0.7f), style = Stroke(2.5f * dp1, cap = StrokeCap.Round))
    }
    for (k in 0 until 2) {
        val c = Offset(wrapf(k * 0.5f + t * 0.03f, 1.6f, 0.3f) * w, h * (0.18f + k * 0.08f + 0.02f * sin(t + k)))
        ptero(c, d * (0.05f - k * 0.012f), t + k, Color(0xFF2A1A2A))
    }
    ridge(h * 0.66f, h * 0.03f, 2f, Color(0xFF2E4A26), 3f)
    drawRect(Color(0xFF2E4A26), Offset(0f, h * 0.68f), Size(w, h * 0.32f))
    // The long-neck walks slowly across.
    val dx = wrapf(t * 0.015f * (1f + vortex * 3f), 1.6f, 0.3f) * w
    longNeck(Offset(dx, h * 0.68f), d * 0.12f, t, Color(0xFF1C2A18))
    ridge(h * 0.8f, h * 0.02f, 5f, Color(0xFF1E3418), 5f)
    drawRect(Color(0xFF1E3418), Offset(0f, h * 0.82f), Size(w, h * 0.18f))
    for (i in 0 until 9) fern(Offset(w * (i / 8f), h * (0.98f + (i % 2) * 0.02f)), h * (0.18f + (i % 3) * 0.05f), (i - 4) * 9f, Color(0xFF0E1E0C), t * 0.8f + i)
    pts(211, 24).forEach { p ->
        val c = Offset(p.x * w, wrapf(p.y - t * 0.03f * p.sp) * h * 0.7f)
        drawCircle(Color(0xFFFF9A4A).a(0.5f * (sin(t * 3f * p.sp + p.ph) + 1f) / 2f), 1.4f * dp1, c)
    }
}

fun DrawScope.dinoRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center + Offset(0f, d * 0.04f)
    val cyc = (t % 4f) / 4f
    val shake = if (cyc < 0.7f) sin(t * 30f) * d * 0.01f * cyc else 0f
    glowAt(c, d * 0.45f, Color(0xFFFF9A4A), 0.3f)
    ov(Color.Black.a(0.25f), c.x, c.y + d * 0.28f, d * 0.4f, d * 0.06f)
    rotate(shake * 0.6f, Offset(c.x, c.y + d * 0.28f)) {
        ov(Color(0xFFE8DCC0), c.x, c.y, d * 0.42f, d * 0.56f)
        for (k in 0 until 7) drawCircle(Color(0xFF8AA05A).a(0.7f), d * (0.02f + (k % 3) * 0.008f), c + Offset(cos(k * 2.1f) * d * 0.12f, sin(k * 1.7f) * d * 0.18f))
        val crack = Path()
        val n = (smooth01(cyc / 0.7f) * 8f).toInt()
        crack.moveTo(c.x - d * 0.2f, c.y - d * 0.02f)
        for (i in 1..n) crack.lineTo(c.x - d * 0.2f + i * d * 0.05f, c.y + (if (i % 2 == 0) -d * 0.04f else d * 0.02f))
        drawPath(crack, Color(0xFF3A2A1A), style = Stroke(d * 0.012f))
    }
    if (cyc > 0.7f) {
        val f = (cyc - 0.7f) / 0.3f
        for (i in 0 until 8) {
            val a = i / 8f * TWO_PI
            drawCircle(Color(0xFFFFE6B0).a(1f - f), d * 0.012f, c + Offset(cos(a), sin(a)) * d * (0.25f + f * 0.2f))
        }
    }
}

/* ================================================================== Snow Globe */

private val globeSnow = pts(221, 110)

private fun DrawScope.house(base: Offset, s: Float, wall: Color, lit: Boolean, t: Float) {
    drawRect(wall, Offset(base.x - s / 2, base.y - s * 0.6f), Size(s, s * 0.6f))
    drawPath(Path().apply { moveTo(base.x - s * 0.62f, base.y - s * 0.58f); lineTo(base.x, base.y - s * 1.05f); lineTo(base.x + s * 0.62f, base.y - s * 0.58f); close() }, Color(0xFFF2F6FF))
    val win = if (lit) Color(0xFFFFD27A).a(0.85f + 0.15f * sin(t * 2f)) else Color(0xFF2A3044)
    drawRect(win, Offset(base.x - s * 0.3f, base.y - s * 0.45f), Size(s * 0.2f, s * 0.18f))
    drawRect(win, Offset(base.x + s * 0.1f, base.y - s * 0.45f), Size(s * 0.2f, s * 0.18f))
    if (lit) glowAt(Offset(base.x, base.y - s * 0.36f), s * 0.6f, Color(0xFFFFD27A), 0.25f)
}

private fun DrawScope.pine(base: Offset, h: Float, col: Color) {
    for (k in 0 until 3) {
        val y = base.y - h * (0.2f + k * 0.28f)
        val wdt = h * (0.42f - k * 0.1f)
        drawPath(Path().apply { moveTo(base.x - wdt, y + h * 0.15f); lineTo(base.x, y - h * 0.25f); lineTo(base.x + wdt, y + h * 0.15f); close() }, col)
        drawPath(Path().apply { moveTo(base.x - wdt * 0.6f, y - h * 0.02f); lineTo(base.x, y - h * 0.25f); lineTo(base.x + wdt * 0.6f, y - h * 0.02f); close() }, Color.White.a(0.6f))
    }
}

fun DrawScope.snowBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0E1A3A), 0.6f to Color(0xFF243A6A), 1f to Color(0xFF3A4A7A))
    twinkle(pts(222, 60), t, 0.5f, listOf(Color.White), 1.4f * dp1)
    glowAt(Offset(w * 0.2f, h * 0.12f), d * 0.25f, Color(0xFFEFF4FF), 0.3f)
    drawCircle(Color(0xFFF4F7FF), d * 0.05f, Offset(w * 0.2f, h * 0.12f))
    // String lights swagging across the top.
    for (row in 0 until 2) {
        val y0 = h * (0.24f + row * 0.1f)
        val p = Path()
        for (j in 0..40) { val x = j / 40f * w; val y = y0 + sin(j / 40f * Math.PI.toFloat() * 3f) * h * 0.03f; if (j == 0) p.moveTo(x, y) else p.lineTo(x, y) }
        drawPath(p, Color(0xFF101828), style = Stroke(1.5f * dp1))
        for (j in 0 until 14) {
            val x = (j + 0.5f) / 14f * w
            val y = y0 + sin(x / w * Math.PI.toFloat() * 3f) * h * 0.03f + 5f * dp1
            val col = listOf(Color(0xFFFF4A4A), Color(0xFF4AFF8A), Color(0xFFFFD24A), Color(0xFF4AA8FF))[(j + row) % 4]
            val on = ((floor(t * 2f).toInt() + j + row) % 4) != 0
            drawCircle(col.a(if (on) 1f else 0.35f), 3.5f * dp1, Offset(x, y))
            if (on) glowAt(Offset(x, y), 12f * dp1, col, 0.5f)
        }
    }
    ridge(h * 0.66f, h * 0.04f, 1f, Color(0xFF2A3A66), 2f)
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8A9CC8), Color(0xFF4A5A88)), h * 0.8f, h), Offset(0f, h * 0.8f), Size(w, h * 0.2f))
    ridge(h * 0.81f, h * 0.02f, 4f, Color(0xFF8A9CC8), 3f)
    pine(Offset(w * 0.08f, h * 0.86f), h * 0.14f, Color(0xFF1E4A3A))
    pine(Offset(w * 0.92f, h * 0.88f), h * 0.15f, Color(0xFF1E4A3A))
    house(Offset(w * 0.3f, h * 0.88f), d * 0.12f, Color(0xFFB8503A), true, t)
    house(Offset(w * 0.7f, h * 0.9f), d * 0.1f, Color(0xFF5A6A9A), true, t + 1f)
    globeSnow.forEach { p ->
        val c = Offset((p.x + wiggle(t * 0.4f * p.sp + p.ph) * 0.03f * (1f + vortex * 4f)) * w, wrapf(p.y + t * 0.025f * p.sp) * h)
        drawCircle(Color.White.a(0.75f), (1f + p.s * 2f) * dp1, c)
    }
}

fun DrawScope.snowRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center - Offset(0f, d * 0.05f)
    val R = d * 0.36f
    val shake = (t % 6f).let { if (it < 0.8f) sin(it * 30f) * (1f - it / 0.8f) else 0f }
    rotate(shake * 6f, Offset(c.x, c.y + R)) {
        drawPath(Path().apply { moveTo(c.x - R * 0.8f, c.y + R * 0.75f); lineTo(c.x + R * 0.8f, c.y + R * 0.75f); lineTo(c.x + R, c.y + R * 1.25f); lineTo(c.x - R, c.y + R * 1.25f); close() }, Brush.horizontalGradient(listOf(Color(0xFF5A2A1A), Color(0xFF9A5A3A), Color(0xFF5A2A1A)), c.x - R, c.x + R))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF3A5A9A), Color(0xFF1A2A5A)), c, R), R, c)
        clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, R)) }) {
            drawRect(Color(0xFFE6EEFF), Offset(c.x - R, c.y + R * 0.45f), Size(R * 2, R))
            pine(Offset(c.x - R * 0.4f, c.y + R * 0.55f), R * 0.6f, Color(0xFF1E4A3A))
            house(Offset(c.x + R * 0.2f, c.y + R * 0.55f), R * 0.5f, Color(0xFFB8503A), true, t)
            val swirl = 1f - ((t % 6f) / 6f)
            globeSnow.take(50).forEach { p ->
                val a = p.ph + t * (0.5f + swirl * 3f) * p.sp
                val rr = R * (0.2f + p.s * 0.75f)
                val settle = (1f - swirl) * R * 0.3f
                drawCircle(Color.White.a(0.85f), (1f + p.s * 1.6f) * dp1, c + Offset(cos(a) * rr, sin(a) * rr * 0.8f + settle))
            }
        }
        drawCircle(Color.White.a(0.35f), R, c, style = Stroke(d * 0.012f))
        drawArc(Color.White.a(0.5f), 200f, 50f, false, Offset(c.x - R * 0.85f, c.y - R * 0.85f), Size(R * 1.7f, R * 1.7f), style = Stroke(d * 0.02f, cap = StrokeCap.Round))
    }
}

/* ================================================================== Sugar Rush */

private val sprinkles = pts(231, 70)
private val candyCols = listOf(Color(0xFFFF6FAE), Color(0xFF6FD3FF), Color(0xFFFFE15A), Color(0xFF9B7BFF), Color(0xFF6FFFB0), Color(0xFFFF8A5A))

private fun DrawScope.lollipop(c: Offset, r: Float, rot: Float, a: Color, b: Color) {
    drawLine(Color.White, c, c + Offset(0f, r * 2.6f), r * 0.16f, StrokeCap.Round)
    drawCircle(a, r, c)
    rotate(rot, c) {
        val p = Path()
        for (i in 0..80) {
            val u = i / 80f
            val ang = u * TWO_PI * 3f
            val q = c + Offset(cos(ang), sin(ang)) * r * u
            if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
        }
        drawPath(p, b, style = Stroke(r * 0.22f, cap = StrokeCap.Round))
    }
    drawCircle(Color.White.a(0.35f), r * 0.25f, c - Offset(r * 0.4f, r * 0.4f))
}

private fun DrawScope.donut(c: Offset, r: Float, icing: Color, rot: Float) {
    drawCircle(Color(0xFFD9A066), r, c)
    drawCircle(icing, r * 0.9f, c - Offset(0f, r * 0.05f))
    drawCircle(Color(0xFFFFE6F2).a(0.0f), r, c)
    drawCircle(Color(0xFFFBE6F0), r * 0.32f, c)
    rotate(rot, c) {
        for (i in 0 until 12) {
            val a = i * 0.52f
            val p = c + Offset(cos(a), sin(a)) * r * (0.5f + (i % 3) * 0.12f)
            rotate(i * 37f, p) { drawLine(candyCols[i % candyCols.size], p - Offset(r * 0.06f, 0f), p + Offset(r * 0.06f, 0f), r * 0.05f, StrokeCap.Round) }
        }
    }
}

fun DrawScope.candyBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF5A2A7A), 0.5f to Color(0xFFB04A9A), 1f to Color(0xFFFF8AB8))
    // Candy-stripe rays turning slowly.
    val o = Offset(w / 2, h * 0.35f)
    rotate(t * 4f * (1f + vortex * 4f), o) {
        for (i in 0 until 16) {
            val a0 = i / 16f * TWO_PI
            val a1 = a0 + TWO_PI / 32f
            val p = Path().apply { moveTo(o.x, o.y); lineTo(o.x + cos(a0) * h, o.y + sin(a0) * h); lineTo(o.x + cos(a1) * h, o.y + sin(a1) * h); close() }
            drawPath(p, Color.White.a(0.06f))
        }
    }
    // Gumdrop hills.
    for (k in 0 until 7) {
        val x = w * (k / 6f)
        val r = d * (0.13f + (k % 3) * 0.03f)
        val col = candyCols[k % candyCols.size]
        drawArc(col, 180f, 180f, true, Offset(x - r, h * 0.86f - r), Size(r * 2, r * 2))
        drawArc(Color.White.a(0.25f), 200f, 40f, false, Offset(x - r * 0.8f, h * 0.86f - r * 0.8f), Size(r * 1.6f, r * 1.6f), style = Stroke(r * 0.08f, cap = StrokeCap.Round))
    }
    drawRect(Color(0xFF9A3A7A), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
    for (i in 0 until 10) drawCircle(candyCols[i % 6].a(0.6f), d * 0.012f, Offset(w * (i + 0.5f) / 10f, h * 0.93f))
    lollipop(Offset(w * 0.18f, h * 0.55f + sin(t) * d * 0.01f), d * 0.09f, t * 60f, Color(0xFFFF6FAE), Color.White)
    lollipop(Offset(w * 0.84f, h * 0.6f + sin(t + 2f) * d * 0.01f), d * 0.07f, -t * 70f, Color(0xFF6FD3FF), Color.White)
    for (k in 0 until 3) {
        val c = Offset(wrapf(0.15f + k * 0.35f + t * 0.015f, 1.5f, 0.25f) * w, h * (0.15f + k * 0.1f) + sin(t * 0.8f + k) * d * 0.02f)
        donut(c, d * 0.06f, candyCols[(k * 2) % 6], t * 30f)
    }
    sprinkles.forEach { p ->
        val c = Offset((p.x + wiggle(t * 0.2f * p.sp + p.ph) * 0.02f) * w, wrapf(p.y + t * 0.04f * p.sp) * h)
        rotate(t * 90f * p.sp + p.ph * 57f, c) { drawLine(candyCols[p.k % 6], c - Offset(4f * dp1, 0f), c + Offset(4f * dp1, 0f), 2.5f * dp1, StrokeCap.Round) }
    }
}

fun DrawScope.candyRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center - Offset(0f, d * 0.08f)
    val b = abs(sin(t * 3f))
    translate(0f, -b * d * 0.05f) {
        rotate(sin(t * 3f) * 8f, c) { lollipop(c, d * 0.28f, t * 120f, Color(0xFFFF6FAE), Color.White) }
    }
    for (i in 0 until 10) {
        val a = i / 10f * TWO_PI + t
        val p = center + Offset(cos(a), sin(a)) * d * 0.42f
        rotate(t * 200f + i * 36f, p) { drawLine(candyCols[i % 6], p - Offset(d * 0.02f, 0f), p + Offset(d * 0.02f, 0f), d * 0.014f, StrokeCap.Round) }
    }
}
