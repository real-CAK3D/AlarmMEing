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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* ------------------------------------------------------------------ Sakura Bloom */

private val petals = pts(51, 36)
private val blossomSpots = listOf(
    0.08f to 0.14f, 0.15f to 0.1f, 0.22f to 0.16f, 0.3f to 0.12f, 0.36f to 0.19f, 0.44f to 0.14f,
    0.5f to 0.2f, 0.57f to 0.17f, 0.64f to 0.22f, 0.26f to 0.06f, 0.4f to 0.08f, 0.12f to 0.21f,
)

fun DrawScope.blossom(c: Offset, r: Float, open: Float = 1f, rot: Float = 0f) {
    rotate(rot, c) {
        for (i in 0 until 5) {
            rotate(i * 72f, c) {
                val p = Path().apply {
                    moveTo(c.x, c.y)
                    cubicTo(c.x - r * 0.55f * open, c.y - r * 0.4f, c.x - r * 0.45f * open, c.y - r * 1.05f, c.x - r * 0.08f, c.y - r)
                    lineTo(c.x, c.y - r * 0.88f)
                    lineTo(c.x + r * 0.08f, c.y - r)
                    cubicTo(c.x + r * 0.45f * open, c.y - r * 1.05f, c.x + r * 0.55f * open, c.y - r * 0.4f, c.x, c.y)
                    close()
                }
                drawPath(p, Brush.verticalGradient(listOf(W.cream, W.rose), c.y - r, c.y))
            }
        }
        drawCircle(W.magenta.a(0.7f), r * 0.22f, c)
        for (i in 0 until 6) drawCircle(W.gold, r * 0.06f, c + Offset(sin(i * 1.05f) * r * 0.3f, cos(i * 1.05f) * r * 0.3f))
    }
}

private fun DrawScope.petal(c: Offset, r: Float, rot: Float, flip: Float, color: Color) {
    rotate(rot, c) {
        scale(flip, 1f, c) {
            drawPath(Path().apply {
                moveTo(c.x, c.y - r)
                cubicTo(c.x + r * 0.8f, c.y - r * 0.5f, c.x + r * 0.5f, c.y + r * 0.8f, c.x, c.y + r)
                cubicTo(c.x - r * 0.5f, c.y + r * 0.8f, c.x - r * 0.8f, c.y - r * 0.5f, c.x, c.y - r)
                close()
            }, color)
        }
    }
}

fun DrawScope.butterfly(c: Offset, s: Float, t: Float, a: Color, b: Color) {
    val flap = 0.25f + 0.75f * abs(sin(t * 9f))
    scale(flap, 1f, c) {
        ov(a.a(0.85f), c.x - s * 0.45f, c.y - s * 0.25f, s * 0.8f, s * 0.7f, rot = -20f)
        ov(a.a(0.85f), c.x + s * 0.45f, c.y - s * 0.25f, s * 0.8f, s * 0.7f, rot = 20f)
        ov(b.a(0.85f), c.x - s * 0.32f, c.y + s * 0.3f, s * 0.5f, s * 0.45f, rot = 25f)
        ov(b.a(0.85f), c.x + s * 0.32f, c.y + s * 0.3f, s * 0.5f, s * 0.45f, rot = -25f)
    }
    ov(W.ink.a(0.8f), c.x, c.y, s * 0.12f, s * 0.8f)
}

fun DrawScope.bloomBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF2A1024), 0.45f to Color(0xFF6B2D57), 0.72f to Color(0xFFB8587E), 0.78f to Color(0xFF5A2A4E), 1f to Color(0xFF241020))
    val sun = Offset(w * 0.68f, h * 0.36f)
    glowAt(sun, d * 0.55f, W.gold, 0.3f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE6CF), W.gold.a(0.9f)), sun, d * 0.17f), d * 0.16f, sun)
    ridge(h * 0.7f, h * 0.12f, 2.2f, Color(0xFF7A3A64).a(0.8f), 0.6f)
    ridge(h * 0.76f, h * 0.06f, 5.1f, Color(0xFF4A2040), 1.2f)
    // Still water with ripples where petals land.
    drawRect(Brush.verticalGradient(listOf(Color(0xFF5A2A4E), Color(0xFF241020)), h * 0.78f, h), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
    for (i in 0 until 4) {
        val f = ((t * 0.2f + i / 4f) % 1f)
        val rc = Offset(w * (0.2f + 0.2f * i), h * (0.84f + 0.04f * (i % 2)))
        ov(W.cream.a(0.25f * (1f - f)), rc.x, rc.y, d * 0.25f * f, d * 0.05f * f, style = Stroke(dp1))
    }
    // The blossoming branch, swaying a little.
    rotate(sin(t * 0.5f) * 1.2f, Offset(0f, 0f)) {
        val br = Path().apply {
            moveTo(-w * 0.05f, h * 0.02f)
            cubicTo(w * 0.2f, h * 0.2f, w * 0.4f, h * 0.08f, w * 0.68f, h * 0.22f)
        }
        drawPath(br, Color(0xFF3B1F2B), style = Stroke(d * 0.022f, cap = StrokeCap.Round))
        drawPath(Path().apply { moveTo(w * 0.26f, h * 0.13f); quadraticTo(w * 0.3f, h * 0.04f, w * 0.42f, h * 0.06f) }, Color(0xFF3B1F2B), style = Stroke(d * 0.01f, cap = StrokeCap.Round))
        drawPath(Path().apply { moveTo(w * 0.45f, h * 0.15f); quadraticTo(w * 0.5f, h * 0.24f, w * 0.6f, h * 0.26f) }, Color(0xFF3B1F2B), style = Stroke(d * 0.01f, cap = StrokeCap.Round))
        blossomSpots.forEachIndexed { i, (x, y) ->
            blossom(Offset(x * w, y * h * 0.75f), d * (0.024f + (i % 3) * 0.007f), rot = i * 23f + sin(t + i) * 6f)
        }
    }
    // Falling petals.
    val fall = 1f + vortex * 2f
    petals.forEach { p ->
        val y = wrapf(p.y + t * 0.03f * p.sp * fall) * h
        val x = (p.x + sin(t * 0.8f * p.sp + p.ph) * 0.06f) * w
        petal(Offset(x, y), d * (0.008f + p.s * 0.008f), t * 90f * p.sp + p.ph * 57f, cos(t * 2f * p.sp + p.ph), W.rose.a(0.75f))
    }
    // Two butterflies.
    for (k in 0..1) {
        val c = Offset(w * (0.5f + 0.35f * sin(t * 0.21f + k * 2f)), h * (0.45f + 0.15f * sin(t * 0.37f + k)))
        butterfly(c, d * 0.035f, t + k, if (k == 0) W.lavender else W.teal, W.rose)
    }
}

fun DrawScope.bloomRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    val open = 0.55f + 0.45f * ((sin(t * 0.9f) + 1f) / 2f)
    glowAt(c, d * 0.6f, W.rose, 0.35f)
    // Petals spiralling out.
    for (i in 0 until 18) {
        val f = ((t * 0.18f + i / 18f) % 1f)
        val a = i * 2.39996f + t * 0.3f
        petal(c + Offset(cos(a), sin(a)) * d * 0.5f * f, d * 0.025f, t * 120f + i * 40f, cos(t * 3f + i), W.rose.a(0.9f * (1f - f)))
    }
    rotate(t * 6f, c) { for (i in 0 until 8) rotate(i * 45f + 22f, c) { ov(W.magenta.a(0.55f), c.x, c.y - d * 0.2f * open, d * 0.14f, d * 0.26f * open) } }
    blossom(c, d * 0.24f * (0.8f + 0.2f * open), open, rot = -t * 4f)
    butterfly(c + Offset(cos(t * 0.8f) * d * 0.36f, sin(t * 0.8f) * d * 0.22f - d * 0.1f), d * 0.06f, t, W.lavender, W.gold)
}
