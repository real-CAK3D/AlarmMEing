package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.sin

/* ------------------------------------------------------------------ Cotton Candy Sky */

private val dreamStars = pts(61, 70)
private val clouds = pts(62, 9)
private val confetti = pts(63, 24)

fun DrawScope.cloud(c: Offset, s: Float, color: Color) {
    val p = Path().apply {
        addOval(Rect(Offset(c.x - s * 0.5f, c.y), s * 0.32f))
        addOval(Rect(Offset(c.x - s * 0.15f, c.y - s * 0.18f), s * 0.42f))
        addOval(Rect(Offset(c.x + s * 0.3f, c.y - s * 0.05f), s * 0.34f))
        addOval(Rect(Offset(c.x + s * 0.62f, c.y + s * 0.08f), s * 0.24f))
        addRect(Rect(c.x - s * 0.5f, c.y, c.x + s * 0.62f, c.y + s * 0.32f))
    }
    drawPath(p, color)
}

fun DrawScope.balloon(c: Offset, s: Float, stripes: List<Color>) {
    val env = Path().apply {
        moveTo(c.x, c.y + s * 0.55f)
        cubicTo(c.x - s * 0.2f, c.y + s * 0.4f, c.x - s * 0.55f, c.y + s * 0.1f, c.x - s * 0.5f, c.y - s * 0.2f)
        cubicTo(c.x - s * 0.45f, c.y - s * 0.62f, c.x + s * 0.45f, c.y - s * 0.62f, c.x + s * 0.5f, c.y - s * 0.2f)
        cubicTo(c.x + s * 0.55f, c.y + s * 0.1f, c.x + s * 0.2f, c.y + s * 0.4f, c.x, c.y + s * 0.55f)
        close()
    }
    clipPath(env) {
        val n = 7
        for (i in 0 until n) drawRect(stripes[i % stripes.size], Offset(c.x - s * 0.55f + i * s * 1.1f / n, c.y - s * 0.7f), Size(s * 1.1f / n + 1f, s * 1.3f))
        drawRect(Brush.horizontalGradient(listOf(Color.White.a(0.35f), Color.Transparent, Color.Black.a(0.2f)), c.x - s * 0.5f, c.x + s * 0.5f), Offset(c.x - s * 0.6f, c.y - s * 0.7f), Size(s * 1.2f, s * 1.3f))
    }
    for (sx in listOf(-1f, 1f)) drawLine(W.cream.a(0.6f), Offset(c.x + sx * s * 0.12f, c.y + s * 0.5f), Offset(c.x + sx * s * 0.1f, c.y + s * 0.72f), s * 0.015f)
    drawRect(Color(0xFFB9824E), Offset(c.x - s * 0.12f, c.y + s * 0.7f), Size(s * 0.24f, s * 0.16f))
    drawRect(Color(0xFF8A5A30), Offset(c.x - s * 0.12f, c.y + s * 0.7f), Size(s * 0.24f, s * 0.03f))
}

private fun DrawScope.sleepyMoon(c: Offset, r: Float, t: Float, m: TextMeasurer?) {
    glowAt(c, r * 3f, W.gold, 0.22f)
    val a = Path().apply { addOval(Rect(c, r)) }
    val b = Path().apply { addOval(Rect(c + Offset(r * 0.55f, -r * 0.25f), r * 0.95f)) }
    drawPath(Path.combine(PathOperation.Difference, a, b), Brush.radialGradient(listOf(Color(0xFFFFF3C4), W.gold), c - Offset(r * 0.4f, 0f), r * 1.2f))
    // Closed eye and a blush.
    drawArc(W.goldDark, 20f, 140f, false, c + Offset(-r * 0.62f, -r * 0.2f), Size(r * 0.3f, r * 0.2f), style = Stroke(r * 0.06f, cap = StrokeCap.Round))
    drawCircle(W.rose.a(0.6f), r * 0.09f, c + Offset(-r * 0.55f, r * 0.15f))
    if (m != null) for (i in 0 until 3) {
        val f = ((t * 0.25f + i / 3f) % 1f)
        label(m, "z", c + Offset(r * (0.3f + f * 0.8f), -r * (0.6f + f * 1.2f)), r * (0.25f + f * 0.25f), W.cream.a(1f - f), Cinzel)
    }
}

fun DrawScope.dreamBackground(t: Float, vortex: Float, m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF140C30), 0.35f to Color(0xFF2E1F5E), 0.7f to Color(0xFF6B4AA8), 1f to Color(0xFF9A6FC0))
    // A soft rainbow.
    val rc = Offset(w * 0.5f, h * 1.05f)
    listOf(W.rose, W.gold, Color(0xFFB9F5A9), W.teal, W.violet).forEachIndexed { i, col ->
        val r = d * (0.95f - i * 0.05f)
        drawArc(col.a(0.16f), 180f, 180f, false, rc - Offset(r, r), Size(r * 2, r * 2), style = Stroke(d * 0.05f))
    }
    twinkle(dreamStars, t, 0.7f, listOf(W.cream, W.gold, W.rose), 1.5f * dp1)
    sleepyMoon(Offset(w * 0.22f, h * 0.14f), d * 0.07f, t, m)
    // Clouds in three layers.
    clouds.forEachIndexed { i, p ->
        val layer = i % 3
        val x = wrapf(p.x + t * 0.006f * (layer + 1) * (1f + vortex * 3f), 1.6f, 0.3f) * w
        val y = h * (0.25f + p.y * 0.55f)
        cloud(Offset(x, y), d * (0.18f + layer * 0.06f), Color.White.a(0.12f + layer * 0.08f))
    }
    // Hot-air balloons drifting.
    val palettes = listOf(listOf(W.rose, W.cream), listOf(W.teal, W.gold), listOf(W.violet, W.rose))
    for (k in 0 until 3) {
        val x = w * (0.2f + 0.3f * k + 0.04f * sin(t * 0.2f + k))
        val y = h * (0.3f + 0.12f * k) + sin(t * 0.6f + k * 2f) * d * 0.03f
        balloon(Offset(x, y), d * (0.1f - k * 0.015f), palettes[k])
    }
}

fun DrawScope.dreamRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    glowAt(c, d * 0.6f, W.rose, 0.3f)
    for (i in 0 until 4) {
        val r = d * (0.48f - i * 0.04f)
        drawArc(listOf(W.rose, W.gold, W.teal, W.violet)[i].a(0.35f), 180f, 180f, false, c + Offset(0f, d * 0.3f) - Offset(r, r), Size(r * 2, r * 2), style = Stroke(d * 0.035f))
    }
    cloud(c + Offset(-d * 0.42f + sin(t * 0.3f) * d * 0.05f, d * 0.2f), d * 0.22f, Color.White.a(0.5f))
    val bob = sin(t * 1.3f) * d * 0.04f
    balloon(c + Offset(0f, -d * 0.05f + bob), d * 0.4f, listOf(W.rose, W.cream, W.gold, W.cream))
    cloud(c + Offset(d * 0.2f - sin(t * 0.25f) * d * 0.05f, d * 0.32f), d * 0.26f, Color.White.a(0.75f))
    // Heart confetti floating up.
    confetti.forEach { p ->
        val f = ((t * 0.15f * p.sp + p.y) % 1f)
        val pos = Offset(c.x + (p.x - 0.5f) * d * 1.1f + sin(t * p.sp + p.ph) * d * 0.03f, c.y + d * 0.5f - f * d)
        rotate(sin(t * 2f + p.ph) * 25f, pos) {
            drawPath(suitPath(pos, d * 0.018f, pointUp = false), listOf(W.rose, W.gold, W.teal, W.lavender)[p.k % 4].a(1f - f))
        }
    }
}
