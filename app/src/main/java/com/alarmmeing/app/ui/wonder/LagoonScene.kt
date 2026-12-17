package com.alarmmeing.app.ui.wonder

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
import kotlin.math.sin

/* ------------------------------------------------------------------ Mermaid Lagoon */

private val bubbles = pts(71, 46)
private val jellies = pts(72, 3)
private val fish = pts(73, 9)
private val weeds = pts(74, 8)
private val glints = pts(75, 40)

fun DrawScope.bubble(c: Offset, r: Float, alpha: Float) {
    drawCircle(W.mint.a(0.12f * alpha), r, c)
    drawCircle(W.cream.a(0.55f * alpha), r, c, style = Stroke(r * 0.12f))
    drawCircle(Color.White.a(0.8f * alpha), r * 0.25f, c - Offset(r * 0.35f, r * 0.35f))
}

fun DrawScope.jellyfish(c: Offset, s: Float, t: Float, ph: Float) {
    val pulse = (sin(t * 2f + ph) + 1f) / 2f
    val bw = s * (1f - 0.15f * pulse)
    val bh = s * 0.62f * (1f + 0.12f * pulse)
    for (i in 0 until 5) {
        val x0 = c.x - bw * 0.35f + i * bw * 0.175f
        val p = Path()
        for (k in 0..14) {
            val u = k / 14f
            val x = x0 + sin(u * 6f + t * 2.2f + i + ph) * s * 0.06f * u
            val y = c.y + u * s * 1.2f
            if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, W.lavender.a(0.35f), style = Stroke(s * 0.025f, cap = StrokeCap.Round))
    }
    glowAt(c, s * 1.2f, W.magenta, 0.25f)
    val bell = Path().apply {
        moveTo(c.x - bw / 2, c.y)
        cubicTo(c.x - bw / 2, c.y - bh * 1.3f, c.x + bw / 2, c.y - bh * 1.3f, c.x + bw / 2, c.y)
        quadraticTo(c.x + bw * 0.25f, c.y + s * 0.08f, c.x, c.y)
        quadraticTo(c.x - bw * 0.25f, c.y + s * 0.08f, c.x - bw / 2, c.y)
        close()
    }
    drawPath(bell, Brush.verticalGradient(listOf(W.rose.a(0.75f), W.magenta.a(0.45f), W.violet.a(0.25f)), c.y - bh, c.y))
    drawPath(bell, W.cream.a(0.4f), style = Stroke(s * 0.02f))
}

private fun DrawScope.fishy(c: Offset, s: Float, color: Color, flip: Boolean) {
    scale(if (flip) -1f else 1f, 1f, c) {
        ov(color, c.x, c.y, s, s * 0.45f)
        drawPath(Path().apply { moveTo(c.x - s * 0.4f, c.y); lineTo(c.x - s * 0.75f, c.y - s * 0.28f); lineTo(c.x - s * 0.75f, c.y + s * 0.28f); close() }, color)
        drawCircle(W.ink, s * 0.06f, c + Offset(s * 0.28f, -s * 0.04f))
    }
}

fun DrawScope.lagoonBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0E6A80), 0.25f to Color(0xFF0A4058), 0.6f to Color(0xFF062A3A), 1f to Color(0xFF021018))
    // Light rays from the surface.
    for (i in 0 until 6) {
        val x = w * (0.1f + i * 0.17f) + sin(t * 0.3f + i) * w * 0.04f
        val ray = Path().apply { moveTo(x - w * 0.03f, 0f); lineTo(x + w * 0.03f, 0f); lineTo(x + w * 0.2f, h * 0.85f); lineTo(x - w * 0.02f, h * 0.85f); close() }
        drawPath(ray, Brush.verticalGradient(listOf(W.mint.a(0.11f + 0.04f * sin(t * 0.7f + i)), Color.Transparent), 0f, h * 0.85f))
    }
    // Shimmering surface.
    val surf = Path()
    var x = 0f
    while (x <= w + 6f) { val y = h * 0.03f + sin(x / w * 18f + t * 1.6f) * d * 0.008f; if (x == 0f) surf.moveTo(x, y) else surf.lineTo(x, y); x += w / 40f }
    drawPath(surf, W.mint.a(0.4f), style = Stroke(1.5f * dp1))
    glints.forEach { p ->
        val tw = ((sin(t * 2f * p.sp + p.ph) + 1f) / 2f)
        ov(W.cream.a(0.15f * tw), p.x * w, h * (0.05f + p.y * 0.18f), d * 0.04f * p.s, d * 0.01f)
    }
    // Fish school.
    fish.forEach { p ->
        val dir = p.k % 2 == 0
        val fx = wrapf((if (dir) p.x + t * 0.025f * p.sp else p.x - t * 0.025f * p.sp), 1.4f, 0.2f) * w
        val fy = h * (0.35f + p.y * 0.25f) + sin(t * 1.5f + p.ph) * d * 0.01f
        fishy(Offset(fx, fy), d * (0.03f + p.s * 0.02f), (if (p.k % 3 == 0) W.gold else W.teal).a(0.55f), !dir)
    }
    // Jellyfish drifting up.
    jellies.forEachIndexed { i, p ->
        val y = wrapf(p.y - t * 0.012f * p.sp * (1f + vortex * 2f), 1.4f, 0.2f) * h
        jellyfish(Offset(w * (0.2f + 0.3f * i) + sin(t * 0.4f + p.ph) * d * 0.04f, y), d * (0.09f + 0.03f * p.s), t, p.ph)
    }
    // Seaweed and coral at the bottom.
    weeds.forEach { p ->
        val bx = p.x * w
        val hgt = h * (0.15f + p.s * 0.15f)
        val path = Path()
        for (k in 0..16) {
            val u = k / 16f
            val px = bx + sin(u * 4f + t * 1.1f + p.ph) * d * 0.035f * u
            val py = h - u * hgt
            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, Color(0xFF1F8F6E).a(0.75f), style = Stroke(d * 0.018f, cap = StrokeCap.Round))
    }
    for (i in 0 until 3) {
        val base = Offset(w * (0.15f + i * 0.35f), h)
        for (b in -2..2) {
            val tip = base + Offset(b * d * 0.04f, -d * (0.1f + 0.04f * (2 - kotlin.math.abs(b))))
            drawLine(W.rose.a(0.45f), base, tip, d * 0.014f, StrokeCap.Round)
            drawCircle(W.rose.a(0.45f), d * 0.012f, tip)
        }
    }
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF2A3B3E).a(0.6f)), h * 0.9f, h), Offset(0f, h * 0.9f), Size(w, h * 0.1f))
    // Bubbles rising.
    bubbles.forEach { p ->
        val y = wrapf(p.y - t * 0.05f * p.sp * (1f + vortex), 1.2f, 0.1f) * h
        val bx = (p.x + sin(t * 1.3f * p.sp + p.ph) * 0.01f) * w
        bubble(Offset(bx, y), (2f + p.s * 5f) * dp1, 0.8f)
    }
}

fun DrawScope.lagoonRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center + Offset(0f, d * 0.12f)
    val open = 0.25f + 0.75f * ((sin(t * 1.1f) + 1f) / 2f)
    glowAt(c, d * 0.65f * (0.6f + 0.4f * open), W.cream, 0.35f)
    // Bottom shell.
    fun shellHalf(up: Boolean) {
        val k = if (up) -1f else 1f
        for (i in 0 until 9) {
            val a = -60f + i * 15f
            rotate(a * k, c) {
                ov((if (i % 2 == 0) W.rose else W.magenta).a(0.9f), c.x, c.y + k * d * 0.12f, d * 0.12f, d * 0.26f)
            }
        }
        drawArc(Brush.verticalGradient(listOf(W.rose, W.magenta)), if (up) 180f else 0f, 180f, true, c - Offset(d * 0.3f, d * 0.3f), Size(d * 0.6f, d * 0.6f), alpha = 0.35f)
    }
    shellHalf(false)
    // Pearl.
    val pr = d * 0.07f
    glowAt(c, pr * 4f, W.lavender, 0.5f * open)
    drawCircle(Brush.radialGradient(listOf(Color.White, W.gold, W.lavender), c - Offset(pr * 0.3f, pr * 0.3f), pr * 1.4f), pr, c)
    // Top shell opening.
    scale(1f, open, Offset(c.x, c.y)) { shellHalf(true) }
    // Bubbles streaming up.
    for (i in 0 until 14) {
        val f = ((t * 0.35f + i / 14f) % 1f)
        bubble(Offset(c.x + sin(i * 2.1f + t * 2f) * d * 0.18f, c.y - d * 0.15f - f * d * 0.6f), d * (0.012f + 0.02f * ((i * 7) % 5) / 5f), 1f - f)
    }
}
