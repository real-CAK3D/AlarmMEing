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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

internal fun starPath(c: Offset, r: Float, points: Int = 5, inner: Float = 0.42f, rot: Float = 0f) = Path().apply {
    for (i in 0 until points * 2) {
        val rr = if (i % 2 == 0) r else r * inner
        val a = rot - Math.PI.toFloat() / 2f + i * Math.PI.toFloat() / points
        val p = Offset(c.x + cos(a) * rr, c.y + sin(a) * rr)
        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

/* ================================================================== Stars & Stripes */

private val usRed = Color(0xFFB22234)
private val usBlue = Color(0xFF3C3B6E)

/** A waving flag; each column is shifted and shaded by the wave. */
internal fun DrawScope.wavingFlag(tl: Offset, fw: Float, fh: Float, t: Float, amp: Float) {
    val cols = 48
    val cw = fw / cols
    for (i in 0 until cols) {
        val u = i / cols.toFloat()
        val ph = u * 9f - t * 3f
        val dy = sin(ph) * amp * u
        val shade = 0.62f + 0.16f * cos(ph)
        val x = tl.x + i * cw
        for (s in 0 until 13) {
            val col = if (s % 2 == 0) usRed else Color.White
            drawRect(col.copy(red = col.red * shade, green = col.green * shade, blue = col.blue * shade), Offset(x, tl.y + dy + s * fh / 13f), Size(cw + 1f, fh / 13f + 0.6f))
        }
        if (u < 0.4f) {
            val b = usBlue
            drawRect(b.copy(red = b.red * shade, green = b.green * shade, blue = b.blue * shade), Offset(x, tl.y + dy), Size(cw + 1f, fh * 7f / 13f))
        }
    }
    val cantonW = fw * 0.4f
    val cantonH = fh * 7f / 13f
    for (row in 0 until 9) {
        val n = if (row % 2 == 0) 6 else 5
        for (k in 0 until n) {
            val sx = cantonW * ((if (row % 2 == 0) 1f else 2f) + k * 2f) / 12f
            val u = sx / fw
            val dy = sin(u * 9f - t * 3f) * amp * u
            drawPath(starPath(Offset(tl.x + sx, tl.y + dy + cantonH * (row + 1) / 10f), fh * 0.022f), Color.White.a(0.8f))
        }
    }
}

fun DrawScope.usaBackground(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF070B24), 0.55f to Color(0xFF16204F), 1f to Color(0xFF2B1530))
    twinkle(pts(131, 90), t, 0.6f, listOf(Color.White, Color(0xFFBFD0FF)), 1.4f * dp1)
    // Fireworks over the flag in red, white and blue.
    for (k in 0 until 4) {
        val period = 3.6f + k * 0.7f
        val cyc = floor((t + k * 1.1f) / period).toInt()
        val f = ((t + k * 1.1f) % period) / period
        val r = Random(cyc * 7 + k)
        val c = Offset(w * (0.15f + r.nextFloat() * 0.7f), h * (0.08f + r.nextFloat() * 0.25f))
        val col = listOf(usRed, Color.White, Color(0xFF6E8CFF))[k % 3]
        if (f > 0.2f) {
            val g = (f - 0.2f) / 0.8f
            for (i in 0 until 26) {
                val a = i / 26f * TWO_PI
                val p = c + Offset(cos(a), sin(a) + g * 0.3f) * d * 0.16f * smooth01(g * 1.4f)
                drawCircle(col.a((1f - g) * 0.95f), d * 0.006f, p)
                drawLine(col.a((1f - g) * 0.35f), c + (p - c) * 0.7f, p, d * 0.003f)
            }
            glowAt(c, d * 0.2f, col, 0.15f * (1f - g))
        } else {
            drawCircle(Color(0xFFFFE6B0), d * 0.005f, Offset(c.x, h * 0.75f - (h * 0.75f - c.y) * f / 0.2f))
        }
    }
    // Pole and waving flag.
    val pole = w * 0.1f
    drawLine(Brush.horizontalGradient(listOf(Color(0xFFB8B8C8), Color(0xFF6A6A7A)), pole - 4f * dp1, pole + 4f * dp1), Offset(pole, h * 0.32f), Offset(pole, h), 6f * dp1)
    drawCircle(Color(0xFFE3C15C), 7f * dp1, Offset(pole, h * 0.32f))
    val fw = w * 0.82f
    val fh = fw * 0.53f
    wavingFlag(Offset(pole + 3f * dp1, h * 0.36f), fw, fh, t, fh * 0.07f)
    // Crowd silhouettes and sparkler glints.
    ridge(h * 0.9f, h * 0.02f, 3f, Color(0xFF05060F), 9f)
    drawRect(Color(0xFF05060F), Offset(0f, h * 0.92f), Size(w, h * 0.08f))
    pts(132, 14).forEach { p ->
        val c = Offset(p.x * w, h * (0.88f + p.y * 0.03f))
        val tw = (sin(t * 9f * p.sp + p.ph) + 1f) / 2f
        glowAt(c, 10f * dp1, Color(0xFFFFE6B0), 0.4f * tw)
    }
}

fun DrawScope.usaRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    glowAt(c, d * 0.5f, Color(0xFF6E8CFF), 0.25f)
    rotate(t * 20f, c) { for (i in 0 until 13) drawPath(starPath(polar(c, i / 13f * TWO_PI, d * 0.43f), d * 0.025f), Color.White.a(0.8f)) }
    val pulse = 1f + 0.06f * sin(t * 4f)
    drawPath(starPath(c, d * 0.36f * pulse), Brush.radialGradient(listOf(Color.White, Color(0xFFDDE4FF)), c, d * 0.36f))
    drawPath(starPath(c, d * 0.36f * pulse), usBlue, style = Stroke(d * 0.02f))
    drawPath(starPath(c, d * 0.18f * pulse), usRed)
}

/* ================================================================== Route 66 */

private fun DrawScope.saguaro(base: Offset, h: Float, col: Color) {
    val w = h * 0.16f
    drawRoundRect(col, Offset(base.x - w / 2, base.y - h), Size(w, h), CornerRadius(w / 2))
    drawRoundRect(col, Offset(base.x - w * 2.1f, base.y - h * 0.65f), Size(w * 0.8f, h * 0.35f), CornerRadius(w / 2))
    drawRect(col, Offset(base.x - w * 2.1f, base.y - h * 0.38f), Size(w * 1.7f, w * 0.7f))
    drawRoundRect(col, Offset(base.x + w * 1.3f, base.y - h * 0.8f), Size(w * 0.8f, h * 0.38f), CornerRadius(w / 2))
    drawRect(col, Offset(base.x, base.y - h * 0.5f), Size(w * 2.1f, w * 0.7f))
}

fun DrawScope.routeBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF2A1240), 0.35f to Color(0xFFB83A5C), 0.55f to Color(0xFFF08A3C), 0.62f to Color(0xFFFFC46B), 1f to Color(0xFF6E3A2A))
    twinkle(pts(141, 40), t, 0.25f, listOf(Color.White), 1.2f * dp1)
    // Setting sun with retro scan gaps.
    val sun = Offset(w * 0.5f, h * 0.6f)
    val sr = d * 0.24f
    clipRect(0f, 0f, w, h * 0.6f) {
        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFE27A), Color(0xFFFF6A3D)), sun.y - sr, sun.y), sr, sun)
        for (i in 0 until 6) {
            val y = sun.y - sr * 0.5f + i * sr * 0.1f + (t * 6f * dp1) % (sr * 0.1f)
            drawRect(Color(0xFFF08A3C), Offset(sun.x - sr, y), Size(sr * 2, sr * 0.025f * (1 + i)))
        }
    }
    // Mesas.
    val mesa = Color(0xFF7A2E3A)
    for ((x0, x1, top) in listOf(Triple(0.02f, 0.3f, 0.5f), Triple(0.66f, 0.98f, 0.47f))) {
        val p = Path().apply {
            moveTo(w * (x0 - 0.04f), h * 0.6f); lineTo(w * x0, h * top); lineTo(w * x1, h * top); lineTo(w * (x1 + 0.05f), h * 0.6f); close()
        }
        drawPath(p, mesa)
        drawRect(Color(0xFF9A3E44), Offset(w * x0, h * top), Size(w * (x1 - x0), h * 0.008f))
    }
    // Desert floor and the road vanishing to the horizon.
    drawRect(Brush.verticalGradient(listOf(Color(0xFFB65A3A), Color(0xFF5A2A22)), h * 0.6f, h), Offset(0f, h * 0.6f), Size(w, h * 0.4f))
    val road = Path().apply { moveTo(w * 0.47f, h * 0.6f); lineTo(w * 0.53f, h * 0.6f); lineTo(w * 0.95f, h); lineTo(w * 0.05f, h); close() }
    drawPath(road, Color(0xFF2B2228))
    val speed = t * (1.2f + vortex * 3f)
    for (i in 0 until 8) {
        val f = ((i / 8f + speed * 0.12f) % 1f).pow(2)
        val y0 = h * 0.6f + f * h * 0.4f
        val y1 = y0 + (h * 0.4f) * 0.05f * (0.2f + f)
        drawLine(Color(0xFFFFD35A), Offset(w * 0.5f, y0), Offset(w * 0.5f, y1), (1f + f * 6f) * dp1)
    }
    // Cacti and a tumbleweed.
    saguaro(Offset(w * 0.15f, h * 0.82f), h * 0.18f, Color(0xFF1E1220))
    saguaro(Offset(w * 0.86f, h * 0.74f), h * 0.12f, Color(0xFF2A1426))
    saguaro(Offset(w * 0.33f, h * 0.65f), h * 0.05f, Color(0xFF3A1A2A))
    val tx = wrapf(t * 0.06f, 1.5f, 0.25f) * w
    val tc = Offset(tx, h * 0.9f - abs(sin(t * 3f)) * h * 0.03f)
    rotate(t * 220f, tc) {
        for (k in 0 until 7) drawCircle(Color(0xFFC89A5A).a(0.8f), d * (0.02f + k * 0.004f), tc + Offset(cos(k * 1.7f), sin(k * 2.3f)) * d * 0.008f, style = Stroke(dp1))
    }
}

fun DrawScope.routeRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    // Highway shield with chasing bulbs.
    val sw = d * 0.62f
    val sh = d * 0.68f
    val top = c.y - sh / 2
    val shield = Path().apply {
        moveTo(c.x - sw / 2, top + sh * 0.12f)
        quadraticTo(c.x - sw * 0.25f, top + sh * 0.02f, c.x, top + sh * 0.1f)
        quadraticTo(c.x + sw * 0.25f, top + sh * 0.02f, c.x + sw / 2, top + sh * 0.12f)
        lineTo(c.x + sw / 2, top + sh * 0.55f)
        quadraticTo(c.x + sw / 2, top + sh * 0.85f, c.x, top + sh)
        quadraticTo(c.x - sw / 2, top + sh * 0.85f, c.x - sw / 2, top + sh * 0.55f)
        close()
    }
    glowAt(c, d * 0.5f, Color(0xFFFF6A3D), 0.3f)
    drawPath(shield, Color(0xFF1B1418))
    drawPath(shield, Color.White, style = Stroke(d * 0.03f))
    drawLine(Color.White, Offset(c.x - sw / 2, top + sh * 0.3f), Offset(c.x + sw / 2, top + sh * 0.3f), d * 0.02f)
    label(m, "US", Offset(c.x, top + sh * 0.2f), d * 0.08f, Color.White, Cinzel)
    label(m, "66", Offset(c.x, top + sh * 0.58f), d * 0.24f, Color.White, Cinzel)
    val n = 22
    for (i in 0 until n) {
        val a = i / n.toFloat() * TWO_PI
        val p = c + Offset(sin(a) * d * 0.46f, -cos(a) * d * 0.46f)
        val on = ((floor(t * 8f).toInt() - i) % 3 + 3) % 3 == 0
        drawCircle(if (on) Color(0xFFFFE27A) else Color(0xFF6A4A2A), d * 0.016f, p)
        if (on) glowAt(p, d * 0.04f, Color(0xFFFFE27A), 0.5f)
    }
}

/* ================================================================== Northern Lights */

private val snowfall = pts(151, 80)

fun DrawScope.auroraBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF020814), 0.5f to Color(0xFF061A2C), 1f to Color(0xFF0B2236))
    twinkle(pts(152, 140), t, 0.7f, listOf(Color.White, Color(0xFFCFE8FF)), 1.5f * dp1)
    // Curtains: vertical streaks whose tops ripple, in three hues.
    val curtains = listOf(Color(0xFF3CFFB0), Color(0xFF5AD1FF), Color(0xFFB06CFF))
    curtains.forEachIndexed { k, col ->
        val n = 70
        for (i in 0 until n) {
            val u = i / n.toFloat()
            val x = u * w
            val base = h * (0.3f + 0.12f * sin(u * 3f + t * 0.25f + k * 2f) + 0.05f * sin(u * 9f - t * 0.6f))
            val len = h * (0.18f + 0.1f * sin(u * 5f + t * 0.4f + k))
            val a = (0.1f + 0.08f * sin(u * 13f + t * (1.2f + vortex) + k * 4f)).coerceAtLeast(0f)
            drawLine(Brush.verticalGradient(listOf(Color.Transparent, col.a(a), col.a(a * 1.8f), Color.Transparent), base - len, base + h * 0.03f), Offset(x, base - len), Offset(x, base + h * 0.03f), w / n * 1.6f)
        }
    }
    // Snowy peaks with moonlit edges.
    val peaks = listOf(Color(0xFF1B3550) to 0.62f, Color(0xFF13283E) to 0.7f, Color(0xFF0C1A2A) to 0.8f)
    peaks.forEachIndexed { i, (col, y) ->
        val p = Path()
        p.moveTo(0f, h)
        val steps = 9 + i * 3
        for (j in 0..steps) {
            val x = j / steps.toFloat() * w
            val yy = h * y - (if (j % 2 == 0) h * (0.06f + 0.03f * sin(j * 1.7f + i)) else 0f)
            p.lineTo(x, yy)
        }
        p.lineTo(w, h); p.close()
        drawPath(p, col)
        drawPath(p, Color.White.a(0.12f), style = Stroke(1.2f * dp1))
    }
    // A lit cabin.
    val cab = Offset(w * 0.72f, h * 0.86f)
    drawRect(Color(0xFF07101A), Offset(cab.x - d * 0.06f, cab.y - d * 0.05f), Size(d * 0.12f, d * 0.05f))
    drawPath(Path().apply { moveTo(cab.x - d * 0.075f, cab.y - d * 0.05f); lineTo(cab.x, cab.y - d * 0.1f); lineTo(cab.x + d * 0.075f, cab.y - d * 0.05f); close() }, Color(0xFFDDE8F5))
    drawRect(Color(0xFFFFC46B), Offset(cab.x - d * 0.02f, cab.y - d * 0.035f), Size(d * 0.018f, d * 0.018f))
    glowAt(Offset(cab.x - d * 0.011f, cab.y - d * 0.026f), d * 0.06f, Color(0xFFFFC46B), 0.4f)
    drawRect(Brush.verticalGradient(listOf(Color(0xFF5A6E8E), Color(0xFF3A4A66)), h * 0.9f, h), Offset(0f, h * 0.9f), Size(w, h * 0.1f))
    snowfall.forEach { p ->
        val c = Offset((p.x + wiggle(t * 0.3f * p.sp + p.ph) * 0.02f) * w, wrapf(p.y + t * 0.03f * p.sp) * h)
        drawCircle(Color.White.a(0.6f), (0.8f + p.s * 1.6f) * dp1, c)
    }
}

internal fun DrawScope.snowflake(c: Offset, r: Float, rot: Float, col: Color, width: Float) {
    rotate(rot, c) {
        for (i in 0 until 6) rotate(i * 60f, c) {
            drawLine(col, c, Offset(c.x, c.y - r), width, StrokeCap.Round)
            for (j in 1..3) {
                val y = c.y - r * j / 4f
                val b = r * (0.3f - j * 0.05f)
                drawLine(col, Offset(c.x, y), Offset(c.x - b, y - b), width * 0.8f, StrokeCap.Round)
                drawLine(col, Offset(c.x, y), Offset(c.x + b, y - b), width * 0.8f, StrokeCap.Round)
            }
        }
    }
}

fun DrawScope.auroraRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val col = Color(0xFF3CFFB0)
    glowAt(c, d * 0.5f, col, 0.35f)
    for (k in 0 until 3) drawCircle(col.a(0.25f - k * 0.07f), d * (0.3f + k * 0.07f + 0.02f * sin(t * 2f + k)), c, style = Stroke(dp1 * 1.5f))
    snowflake(c, d * 0.38f, t * 15f, Color.White, d * 0.02f)
    snowflake(c, d * 0.2f, -t * 25f, Color(0xFF9FFFE0), d * 0.012f)
}

/* ================================================================== Glitch Grid */

private val dataCols = pts(161, 26)

fun DrawScope.glitchBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF02040A), 0.55f to Color(0xFF0A0420), 1f to Color(0xFF12002A))
    // Falling hex columns.
    dataCols.forEach { p ->
        val x = p.x * w
        val y = wrapf(p.y + t * 0.05f * p.sp * (1f + vortex), 1.4f, 0.2f) * h
        for (j in 0 until 8) {
            val r = Random((p.k * 31 + floor(t * 6f).toInt() + j) and 0xffff)
            val ch = "0123456789ABCDEF"[r.nextInt(16)].toString()
            label(m, ch, Offset(x, y - j * 14f * dp1), 11f * dp1, Color(0xFF00FFC8).a(if (j == 0) 0.9f else 0.35f * (1f - j / 8f)), Cinzel)
        }
    }
    // Wireframe terrain rolling towards the viewer.
    val horizon = h * 0.56f
    val rows = 18
    val colsN = 16
    fun proj(gx: Float, gz: Float): Offset {
        val z = gz.coerceAtLeast(0.05f)
        val hgt = (sin(gx * 0.8f + (gz + t * 1.5f) * 0.6f) + sin(gx * 0.3f - (gz + t * 1.5f) * 0.9f)) * 0.5f
        return Offset(w / 2 + gx / z * w * 0.25f, horizon + (1.2f - hgt * 0.7f) / z * h * 0.08f)
    }
    val off = (t * 1.5f) % 1f
    for (r in 0 until rows) {
        val gz = rows - r - off
        val p = Path()
        for (k in 0..colsN) { val q = proj(k - colsN / 2f, gz); if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y) }
        drawPath(p, Color(0xFFFF2BD6).a(0.15f + 0.5f * (1f - gz / rows)), style = Stroke(dp1))
    }
    for (k in 0..colsN) {
        val p = Path()
        for (r in 0 until rows) { val q = proj(k - colsN / 2f, rows - r - off); if (r == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y) }
        drawPath(p, Color(0xFF00E5FF).a(0.3f), style = Stroke(dp1))
    }
    // Glitch slices: copies of horizontal bands offset in RGB.
    val g = Random(floor(t * 3f).toInt())
    if (g.nextFloat() < 0.6f) repeat(3) {
        val y = g.nextFloat() * h
        val bh = (4f + g.nextFloat() * 22f) * dp1
        val dx = (g.nextFloat() - 0.5f) * 40f * dp1
        drawRect(Color(0xFFFF2BD6).a(0.18f), Offset(dx, y), Size(w, bh))
        drawRect(Color(0xFF00E5FF).a(0.18f), Offset(-dx, y + bh * 0.3f), Size(w, bh * 0.6f))
    }
    for (y in 0 until (h / (3f * dp1)).toInt()) drawLine(Color.Black.a(0.18f), Offset(0f, y * 3f * dp1), Offset(w, y * 3f * dp1), dp1 * 0.6f)
    glowAt(Offset(w / 2, horizon), d * 0.7f, Color(0xFFFF2BD6), 0.12f)
}

fun DrawScope.glitchRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val verts = listOf(-1f, 1f).flatMap { x -> listOf(-1f, 1f).flatMap { y -> listOf(-1f, 1f).map { z -> Triple(x, y, z) } } }
    val edges = listOf(0 to 1, 0 to 2, 0 to 4, 1 to 3, 1 to 5, 2 to 3, 2 to 6, 3 to 7, 4 to 5, 4 to 6, 5 to 7, 6 to 7)
    fun pr(v: Triple<Float, Float, Float>, a: Float, b: Float): Offset {
        val x1 = v.first * cos(a) - v.third * sin(a)
        val z1 = v.first * sin(a) + v.third * cos(a)
        val y1 = v.second * cos(b) - z1 * sin(b)
        val z2 = v.second * sin(b) + z1 * cos(b)
        val s = d * 0.2f / (1f + z2 * 0.25f)
        return c + Offset(x1 * s, y1 * s)
    }
    val jitter = if ((t * 5f).toInt() % 7 == 0) d * 0.02f else d * 0.006f
    for ((col, dx) in listOf(Color(0xFFFF2BD6) to -jitter, Color(0xFF00E5FF) to jitter, Color.White to 0f)) {
        translate(dx, 0f) {
            for ((i, j) in edges) drawLine(col.a(if (col == Color.White) 0.9f else 0.6f), pr(verts[i], t * 0.9f, t * 0.6f), pr(verts[j], t * 0.9f, t * 0.6f), d * 0.008f, StrokeCap.Round)
        }
    }
    drawCircle(Color(0xFF00E5FF).a(0.5f), d * 0.45f, c, style = Stroke(dp1, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * dp1, 8f * dp1), t * 40f)))
}

/* ================================================================== Lava Lamp */

private class Blob(val x: Float, val r: Float, val sp: Float, val ph: Float)
private val blobs = Random(171).let { r -> List(9) { Blob(0.15f + r.nextFloat() * 0.7f, 0.05f + r.nextFloat() * 0.08f, 0.04f + r.nextFloat() * 0.05f, r.nextFloat() * TWO_PI) } }

/** Circles plus tapered bridges between near neighbours read as gooey metaballs. */
private fun DrawScope.goo(centres: List<Pair<Offset, Float>>, col: Color) {
    centres.forEach { (c, r) -> drawCircle(col, r, c) }
    for (i in centres.indices) for (j in i + 1 until centres.size) {
        val (a, ra) = centres[i]
        val (b, rb) = centres[j]
        val dist = (b - a).getDistance()
        if (dist < (ra + rb) * 1.5f && dist > 1f) {
            val k = 1f - dist / ((ra + rb) * 1.5f)
            val n = (b - a) / dist
            val perp = Offset(-n.y, n.x)
            val mid = (a + b) / 2f
            val waist = minOf(ra, rb) * k
            val p = Path().apply {
                moveTo(a.x + perp.x * ra * 0.8f, a.y + perp.y * ra * 0.8f)
                quadraticTo(mid.x + perp.x * waist, mid.y + perp.y * waist, b.x + perp.x * rb * 0.8f, b.y + perp.y * rb * 0.8f)
                lineTo(b.x - perp.x * rb * 0.8f, b.y - perp.y * rb * 0.8f)
                quadraticTo(mid.x - perp.x * waist, mid.y - perp.y * waist, a.x - perp.x * ra * 0.8f, a.y - perp.y * ra * 0.8f)
                close()
            }
            drawPath(p, col)
        }
    }
}

private fun blobCentres(t: Float, w: Float, h: Float, d: Float, top: Float, bottom: Float) = blobs.map { b ->
    val cyc = (sin(t * b.sp * 3f + b.ph) + 1f) / 2f
    Offset(w * (b.x + 0.05f * sin(t * 0.3f + b.ph)), top + (bottom - top) * (1f - cyc)) to d * b.r * (0.85f + 0.15f * sin(t + b.ph))
}

fun DrawScope.lavaBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF2A0838), 0.5f to Color(0xFF5A0F4A), 1f to Color(0xFFB0283A))
    val tt = t * (1f + vortex * 2f)
    val cs = blobCentres(tt, w, h, d * 1.15f, h * 0.05f, h * 0.95f)
    translate(0f, 0f) {
        goo(cs.map { (c, r) -> c to r * 1.25f }, Color(0xFFFF5A3C).a(0.18f))
        goo(cs, Color(0xFFFF7A2E))
        cs.forEach { (c, r) -> drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD36B).a(0.85f), Color.Transparent), c - Offset(r * 0.3f, r * 0.3f), r * 0.8f), r * 0.8f, c - Offset(r * 0.3f, r * 0.3f)) }
    }
    drawRect(Brush.horizontalGradient(listOf(Color.Black.a(0.35f), Color.Transparent, Color.Transparent, Color.Black.a(0.35f))))
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFB84A).a(0.25f), Color.Transparent), h * 0.8f, h), Offset(0f, h * 0.8f), Size(w, h * 0.2f))
}

fun DrawScope.lavaRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val topY = c.y - d * 0.42f
    val botY = c.y + d * 0.3f
    val vessel = Path().apply {
        moveTo(c.x - d * 0.09f, topY); lineTo(c.x + d * 0.09f, topY)
        lineTo(c.x + d * 0.2f, botY); lineTo(c.x - d * 0.2f, botY); close()
    }
    glowAt(c, d * 0.5f, Color(0xFFFF5A3C), 0.35f)
    drawPath(vessel, Brush.verticalGradient(listOf(Color(0xFF6A1050), Color(0xFFD03A3A)), topY, botY))
    clipRect(c.x - d * 0.2f, topY, c.x + d * 0.2f, botY) {
        val cs = blobs.take(5).map { b ->
            val cyc = (sin(t * b.sp * 8f + b.ph) + 1f) / 2f
            Offset(c.x + d * (b.x - 0.5f) * 0.18f, topY + (botY - topY) * (0.1f + 0.8f * (1f - cyc))) to d * b.r * 0.5f
        }
        goo(cs, Color(0xFFFFA23A))
    }
    drawPath(vessel, Color.White.a(0.25f), style = Stroke(d * 0.008f))
    drawPath(Path().apply { moveTo(c.x - d * 0.09f, topY); lineTo(c.x + d * 0.09f, topY); lineTo(c.x + d * 0.05f, topY - d * 0.06f); lineTo(c.x - d * 0.05f, topY - d * 0.06f); close() }, Color(0xFFC0C0D0))
    drawPath(Path().apply { moveTo(c.x - d * 0.2f, botY); lineTo(c.x + d * 0.2f, botY); lineTo(c.x + d * 0.14f, botY + d * 0.14f); lineTo(c.x - d * 0.14f, botY + d * 0.14f); close() }, Brush.horizontalGradient(listOf(Color(0xFF8A8A9A), Color(0xFFE0E0EA), Color(0xFF8A8A9A)), c.x - d * 0.2f, c.x + d * 0.2f))
}

/* ================================================================== Event Horizon */

private val diskDust = pts(181, 260)

fun DrawScope.holeBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF000000), 1f to Color(0xFF050210))
    val c = Offset(w * 0.5f, h * 0.38f)
    val R = d * 0.16f
    // Stars bend around the hole (gravitational lensing, roughly).
    pts(182, 220).forEach { p ->
        var s = Offset(p.x * w, p.y * h)
        val v = s - c
        val dist = v.getDistance()
        if (dist > 1f) s = c + v * (1f + (R * R * 1.6f) / (dist * dist))
        val tw = 0.4f + 0.6f * ((sin(t * p.sp * 2f + p.ph) + 1f) / 2f)
        drawCircle(Color.White.a(0.7f * tw), (0.5f + p.s) * dp1, s)
    }
    glowAt(c, d * 0.9f, Color(0xFFFF8A3C), 0.12f)
    holeCore(c, R, t, t * (0.6f + vortex * 3f))
}

private fun DrawScope.holeCore(c: Offset, R: Float, t: Float, spinT: Float) {
    val spin = spinT
    val tilt = 0.28f
    // Far side of the accretion disk (behind the hole, lensed over the top).
    for (k in 0 until 3) drawArc(
        Brush.horizontalGradient(listOf(Color(0xFFFFB25A).a(0.15f), Color(0xFFFFE6B0).a(0.8f), Color(0xFFFFB25A).a(0.15f)), c.x - R * 2.6f, c.x + R * 2.6f),
        180f, 180f, false, Offset(c.x - R * (1.25f + k * 0.12f), c.y - R * (1.25f + k * 0.12f)), Size(R * (2.5f + k * 0.24f), R * (2.5f + k * 0.24f)), style = Stroke(R * 0.07f))
    diskDust.forEach { p ->
        val a = p.ph + spin * (1.6f - p.s)
        val rr = R * (1.5f + p.s * 1.9f)
        val pos = c + Offset(cos(a) * rr, sin(a) * rr * tilt)
        if (sin(a) < 0f) drawCircle(Color(0xFFFFC07A).a(0.5f), (0.8f + (1f - p.s)) * dp1, pos)
    }
    drawCircle(Color.Black, R, c)
    drawCircle(Color(0xFFFFE6B0).a(0.85f), R * 1.04f, c, style = Stroke(R * 0.05f))
    // Near side of the disk, in front.
    drawOval(Brush.horizontalGradient(listOf(Color(0xFFFF6A2A).a(0.2f), Color(0xFFFFE0A0), Color(0xFFFF6A2A).a(0.2f)), c.x - R * 3.2f, c.x + R * 3.2f), Offset(c.x - R * 3.2f, c.y - R * 3.2f * tilt), Size(R * 6.4f, R * 6.4f * tilt), style = Stroke(R * 0.18f))
    diskDust.forEach { p ->
        val a = p.ph + spin * (1.6f - p.s)
        val rr = R * (1.5f + p.s * 1.9f)
        val pos = c + Offset(cos(a) * rr, sin(a) * rr * tilt)
        if (sin(a) >= 0f) drawCircle(Color(0xFFFFE6B0).a(0.8f), (0.8f + (1f - p.s)) * dp1, pos)
    }
    // Relativistic jets.
    for (s in listOf(-1f, 1f)) {
        val len = R * 3.5f * (0.8f + 0.2f * sin(t * 2f))
        drawLine(Brush.verticalGradient(listOf(Color(0xFF9AC8FF).a(0.5f), Color.Transparent), c.y, c.y + s * len), c, Offset(c.x, c.y + s * len), R * 0.12f)
    }
}

fun DrawScope.holeRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    glowAt(center, dmin * 0.5f, Color(0xFFFF8A3C), 0.25f)
    holeCore(center, dmin * 0.13f, t, t * 1.6f)
}
