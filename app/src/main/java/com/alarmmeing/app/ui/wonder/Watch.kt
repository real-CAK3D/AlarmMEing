package com.alarmmeing.app.ui.wonder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ROMAN = listOf("XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI")

/** Point on a clock face: angle in radians, 0 = 12 o'clock, clockwise. */
fun polar(c: Offset, angle: Float, dist: Float) = Offset(c.x + sin(angle) * dist, c.y - cos(angle) * dist)

/** Heart (point down) or spade body (point up) centred on [c]. */
fun suitPath(c: Offset, s: Float, pointUp: Boolean): Path {
    val k = if (pointUp) -1f else 1f
    return Path().apply {
        moveTo(c.x, c.y + k * s * 0.55f)
        cubicTo(c.x - s * 1.05f, c.y - k * s * 0.15f, c.x - s * 0.55f, c.y - k * s * 0.95f, c.x, c.y - k * s * 0.4f)
        cubicTo(c.x + s * 0.55f, c.y - k * s * 0.95f, c.x + s * 1.05f, c.y - k * s * 0.15f, c.x, c.y + k * s * 0.55f)
        close()
    }
}

fun diamondPath(c: Offset, w: Float, h: Float) = Path().apply {
    moveTo(c.x, c.y - h); lineTo(c.x + w, c.y); lineTo(c.x, c.y + h); lineTo(c.x - w, c.y); close()
}

/**
 * An ornate pocket watch. Shows [hour]:[minute], or the live time when [live] is true.
 * [progress] draws a countdown ring (0..1).
 */
@Composable
fun PocketWatch(
    modifier: Modifier = Modifier,
    hour: Int = 0,
    minute: Int = 0,
    live: Boolean = false,
    ornate: Boolean = true,
    numerals: Boolean = true,
    progress: Float? = null,
    dim: Boolean = false,
    /** Extra turns (degrees of the minute hand) for a whirl animation. */
    spin: Float = 0f,
) {
    val time = LocalWonderTime.current
    val measurer = rememberTextMeasurer(cacheSize = 16)
    Canvas(modifier.aspectRatio(1f)) {
        if (live) time.value // subscribe to frames so the live hands move
        var h = hour.toFloat()
        var m = minute.toFloat()
        var sec: Float? = null
        if (live) {
            val now = LocalTime.now()
            sec = now.second + now.nano / 1e9f
            m = now.minute + sec / 60f
            h = now.hour + m / 60f
        } else {
            h += m / 60f
        }
        val face = Themes.current.face
        if (face != Face.CLASSIC && face != Face.GEAR) {
            themedFace(face, h, m, sec, ornate, numerals, progress, dim, spin, measurer)
            return@Canvas
        }
        val alpha = if (dim) 0.45f else 1f
        val R = size.minDimension / 2f * (if (ornate) 0.80f else 0.94f)
        val c = Offset(size.width / 2f, size.height / 2f + if (ornate) R * 0.12f else 0f)

        val goldRing = Brush.sweepGradient(
            listOf(W.gold, W.goldDeep, W.cream, W.goldDark, W.gold, W.cream, W.goldDeep, W.gold).map { it.a(alpha) }, c,
        )

        if (ornate) {
            // Bow (the ring the chain hangs from) and crown.
            val crownTop = c.y - R * 1.22f
            drawCircle(brush = goldRing, radius = R * 0.15f, center = Offset(c.x, crownTop - R * 0.12f), style = Stroke(R * 0.05f))
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(W.goldDark, W.cream, W.goldDeep).map { it.a(alpha) }),
                topLeft = Offset(c.x - R * 0.11f, crownTop), size = Size(R * 0.22f, R * 0.2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(R * 0.04f),
            )
            for (i in -2..2) drawLine(W.goldDark.a(0.6f * alpha), Offset(c.x + i * R * 0.04f, crownTop + R * 0.03f), Offset(c.x + i * R * 0.04f, crownTop + R * 0.17f), R * 0.012f)
        }

        // Soft halo.
        drawCircle(brush = Brush.radialGradient(listOf(W.gold.a(0.18f * alpha), Color.Transparent), c, R * 1.35f), radius = R * 1.35f, center = c)
        // Glass face.
        drawCircle(
            brush = Brush.radialGradient(
                listOf(W.violet.a(0.30f * alpha), W.night.a(0.70f * alpha), W.ink.a(0.85f * alpha)),
                center = c + Offset(-R * 0.3f, -R * 0.35f), radius = R * 1.3f,
            ),
            radius = R, center = c,
        )
        // Guilloché-style rings.
        for (i in 1..4) drawCircle(W.cream.a(0.05f * alpha), R * (0.2f + i * 0.12f), c, style = Stroke(R * 0.006f))

        // Countdown ring.
        if (progress != null) {
            val rr = R * 0.84f
            drawCircle(W.cream.a(0.08f * alpha), rr, c, style = Stroke(R * 0.05f))
            drawArc(
                brush = Brush.sweepGradient(listOf(W.teal, W.mint, W.rose, W.gold, W.teal).map { it.a(alpha) }, c),
                startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                topLeft = Offset(c.x - rr, c.y - rr), size = Size(rr * 2, rr * 2),
                style = Stroke(R * 0.05f, cap = StrokeCap.Round),
            )
        }

        // Ticks.
        for (i in 0 until 60) {
            val a = i * (2 * PI.toFloat() / 60f)
            val major = i % 5 == 0
            if (major && i % 15 == 0) {
                val p = polar(c, a, R * 0.9f)
                drawPath(diamondPath(p, R * 0.035f, R * 0.06f), W.gold.a(alpha))
            } else {
                drawLine(
                    W.cream.a((if (major) 0.85f else 0.35f) * alpha),
                    polar(c, a, R * (if (major) 0.82f else 0.88f)), polar(c, a, R * 0.94f),
                    strokeWidth = R * (if (major) 0.025f else 0.01f), cap = StrokeCap.Round,
                )
            }
        }

        // Roman numerals.
        if (numerals && R > 70f) {
            val style = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = (R * 0.14f / (density * fontScale)).sp, color = W.cream.a(0.9f * alpha))
            ROMAN.forEachIndexed { i, s ->
                val layout = measurer.measure(AnnotatedString(s), style)
                val p = polar(c, i * (PI.toFloat() / 6f), R * 0.66f)
                drawText(layout, topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f))
            }
        }

        // Bezel (a toothed rim on the steam theme).
        if (face == Face.GEAR) {
            for (i in 0 until 24) {
                rotate(i * 15f, c) {
                    drawRect(W.goldDeep.a(alpha), Offset(c.x - R * 0.06f, c.y - R * 1.14f), Size(R * 0.12f, R * 0.12f))
                }
            }
        }
        drawCircle(brush = goldRing, radius = R, center = c, style = Stroke(R * 0.09f))
        drawCircle(W.cream.a(0.5f * alpha), R * 1.045f, c, style = Stroke(R * 0.01f))

        // Hands.
        val hourA = (h % 12f) * 30f + spin / 12f
        val minA = m * 6f + spin
        rotate(hourA, c) { hourHand(c, R, alpha) }
        rotate(minA, c) { minuteHand(c, R, alpha) }
        if (sec != null) rotate(sec * 6f, c) { secondHand(c, R, alpha) }

        // Jewel.
        drawCircle(brush = Brush.radialGradient(listOf(W.cream, W.gold, W.goldDark).map { it.a(alpha) }, c, R * 0.07f), radius = R * 0.07f, center = c)
        drawCircle(W.rose.a(alpha), R * 0.025f, c)

        // Glare across the glass.
        drawArc(
            Color.White.a(0.22f * alpha), startAngle = 200f, sweepAngle = 55f, useCenter = false,
            topLeft = Offset(c.x - R * 0.74f, c.y - R * 0.74f), size = Size(R * 1.48f, R * 1.48f),
            style = Stroke(R * 0.035f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.hourHand(c: Offset, R: Float, alpha: Float) {
    val tip = Offset(c.x, c.y - R * 0.48f)
    drawLine(W.cream.a(alpha), c + Offset(0f, R * 0.08f), Offset(c.x, c.y - R * 0.40f), strokeWidth = R * 0.045f, cap = StrokeCap.Round)
    // Spade tip.
    drawPath(suitPath(tip, R * 0.11f, pointUp = true), W.cream.a(alpha))
    drawPath(Path().apply {
        moveTo(c.x, tip.y + R * 0.02f); lineTo(c.x - R * 0.04f, tip.y + R * 0.12f); lineTo(c.x + R * 0.04f, tip.y + R * 0.12f); close()
    }, W.cream.a(alpha))
}

private fun DrawScope.minuteHand(c: Offset, R: Float, alpha: Float) {
    val path = Path().apply {
        moveTo(c.x - R * 0.03f, c.y + R * 0.1f)
        lineTo(c.x - R * 0.012f, c.y - R * 0.70f)
        lineTo(c.x, c.y - R * 0.80f)
        lineTo(c.x + R * 0.012f, c.y - R * 0.70f)
        lineTo(c.x + R * 0.03f, c.y + R * 0.1f)
        close()
    }
    drawPath(path, W.gold.a(alpha))
    drawPath(diamondPath(Offset(c.x, c.y - R * 0.6f), R * 0.03f, R * 0.055f), W.cream.a(alpha))
}

private fun DrawScope.secondHand(c: Offset, R: Float, alpha: Float) {
    drawLine(W.rose.a(alpha), c + Offset(0f, R * 0.2f), Offset(c.x, c.y - R * 0.86f), strokeWidth = R * 0.014f, cap = StrokeCap.Round)
    drawPath(suitPath(Offset(c.x, c.y + R * 0.24f), R * 0.06f, pointUp = false), W.rose.a(alpha))
}


/** The other themes' clock faces. Same job as the pocket watch, each in its own style. */
private fun DrawScope.themedFace(
    face: Face, h: Float, m: Float, sec: Float?, large: Boolean, numerals: Boolean,
    progress: Float?, dim: Boolean, spin: Float, measurer: androidx.compose.ui.text.TextMeasurer,
) {
    val alpha = if (dim) 0.45f else 1f
    val R = size.minDimension / 2f * 0.9f
    val c = center
    val hourA = (h % 12f) * 30f + spin / 12f
    val minA = m * 6f + spin
    glowAt(c, R * 1.35f, W.gold, 0.16f * alpha)

    // Face and rim.
    when (face) {
        Face.PIXEL -> {
            val px = R * 0.1f
            drawRect(W.night.a(0.9f * alpha), Offset(c.x - R, c.y - R), Size(R * 2, R * 2))
            for (i in 0 until 20) {
                val o = -R + i * px
                for ((x, y) in listOf(o to -R, o to R - px, -R to o, R - px to o)) drawRect(W.teal.a(alpha), Offset(c.x + x, c.y + y), Size(px * 0.9f, px * 0.9f))
            }
        }
        Face.HUD -> {
            drawCircle(W.ink.a(0.7f * alpha), R, c)
            drawCircle(W.teal.a(0.7f * alpha), R, c, style = Stroke(R * 0.025f))
            drawCircle(W.teal.a(0.3f * alpha), R * 0.86f, c, style = Stroke(R * 0.01f))
            drawArc(W.teal.a(0.8f * alpha), -100f, 40f, false, Offset(c.x - R * 1.08f, c.y - R * 1.08f), Size(R * 2.16f, R * 2.16f), style = Stroke(R * 0.035f))
            drawArc(W.teal.a(0.8f * alpha), 80f, 40f, false, Offset(c.x - R * 1.08f, c.y - R * 1.08f), Size(R * 2.16f, R * 2.16f), style = Stroke(R * 0.035f))
        }
        Face.GAUGE -> {
            drawCircle(Brush.radialGradient(listOf(W.plum, W.ink).map { it.a(alpha) }, c, R), R, c)
            drawCircle(W.teal.a(0.6f * alpha), R, c, style = Stroke(R * 0.04f))
            drawArc(W.rose.a(alpha), -60f, 50f, false, Offset(c.x - R * 0.88f, c.y - R * 0.88f), Size(R * 1.76f, R * 1.76f), style = Stroke(R * 0.07f))
        }
        Face.COMPASS -> {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF233A33), W.ink).map { it.a(alpha) }, c, R), R, c)
            drawCircle(W.gold.a(alpha), R, c, style = Stroke(R * 0.08f))
            for (k in 0 until 8) rotate(k * 45f, c) {
                drawPath(diamondPath(Offset(c.x, c.y - R * 0.38f), R * (if (k % 2 == 0) 0.08f else 0.05f), R * (if (k % 2 == 0) 0.38f else 0.25f)), W.cream.a(0.18f * alpha))
            }
        }
        Face.FLORAL -> {
            for (i in 0 until 12) rotate(i * 30f, c) { ov(W.rose.a(0.85f * alpha), c.x, c.y - R * 0.86f, R * 0.26f, R * 0.34f) }
            drawCircle(Brush.radialGradient(listOf(W.cream, Color(0xFFFFE3EE)).map { it.a(alpha) }, c, R), R * 0.8f, c)
            drawCircle(W.magenta.a(0.5f * alpha), R * 0.8f, c, style = Stroke(R * 0.02f))
        }
        Face.PEARL -> {
            for (i in 0 until 16) rotate(i * 22.5f, c) { drawCircle(Brush.radialGradient(listOf(Color.White, W.gold, W.lavender).map { it.a(alpha) }, Offset(c.x, c.y - R * 0.95f), R * 0.12f), R * 0.1f, Offset(c.x, c.y - R * 0.95f)) }
            drawCircle(Brush.radialGradient(listOf(W.dusk, W.night).map { it.a(alpha) }, c, R), R * 0.86f, c)
            drawCircle(W.mint.a(0.5f * alpha), R * 0.86f, c, style = Stroke(R * 0.02f))
        }
        Face.MINIMAL -> {
            drawCircle(W.night.a(0.85f * alpha), R, c)
            drawCircle(W.cream.a(0.85f * alpha), R, c, style = Stroke(R * 0.025f))
        }
        Face.DECO -> {
            drawCircle(W.ink.a(0.95f * alpha), R, c)
            for (i in 0 until 36) rotate(i * 10f, c) { drawLine(W.gold.a(0.22f * alpha), c, Offset(c.x, c.y - R * 0.95f), R * 0.012f) }
            drawCircle(W.gold.a(alpha), R, c, style = Stroke(R * 0.06f))
            drawCircle(W.gold.a(0.6f * alpha), R * 0.9f, c, style = Stroke(R * 0.012f))
        }
        else -> { // SOFT
            drawCircle(Brush.radialGradient(listOf(W.dusk, W.plum, W.night).map { it.a(alpha) }, c - Offset(R * 0.3f, R * 0.3f), R * 1.3f), R, c)
            drawCircle(W.lavender.a(0.7f * alpha), R, c, style = Stroke(R * 0.1f))
        }
    }

    // Countdown ring.
    if (progress != null) {
        val rr = R * 0.7f
        drawArc(
            Brush.sweepGradient(listOf(W.teal, W.mint, W.rose, W.gold, W.teal).map { it.a(alpha) }, c), -90f, 360f * progress.coerceIn(0f, 1f), false,
            Offset(c.x - rr, c.y - rr), Size(rr * 2, rr * 2), style = Stroke(R * 0.05f, cap = StrokeCap.Round),
        )
    }

    // Hour marks.
    for (i in 0 until 12) {
        val a = i * (PI.toFloat() / 6f)
        val p = polar(c, a, R * 0.78f)
        when (face) {
            Face.PIXEL -> drawRect(W.gold.a(alpha), p - Offset(R * 0.04f, R * 0.04f), Size(R * 0.08f, R * 0.08f))
            Face.HUD -> drawLine(W.teal.a(alpha), polar(c, a, R * 0.72f), polar(c, a, R * (if (i % 3 == 0) 0.62f else 0.68f)), R * 0.02f)
            Face.GAUGE -> drawLine(W.cream.a(alpha), polar(c, a, R * 0.86f), polar(c, a, R * (if (i % 3 == 0) 0.68f else 0.76f)), R * (if (i % 3 == 0) 0.04f else 0.02f))
            Face.COMPASS -> if (i % 3 != 0) drawCircle(W.cream.a(0.7f * alpha), R * 0.025f, p)
            Face.FLORAL -> drawCircle(W.magenta.a(0.8f * alpha), R * (if (i % 3 == 0) 0.05f else 0.03f), polar(c, a, R * 0.68f))
            Face.MINIMAL -> drawLine(W.cream.a(alpha), polar(c, a, R * 0.84f), polar(c, a, R * (if (i % 3 == 0) 0.7f else 0.78f)), R * (if (i % 3 == 0) 0.03f else 0.015f))
            Face.DECO -> drawPath(diamondPath(p, R * 0.035f, R * (if (i % 3 == 0) 0.08f else 0.05f)), W.gold.a(alpha))
            else -> drawCircle(W.cream.a(0.8f * alpha), R * (if (i % 3 == 0) 0.05f else 0.03f), p)
        }
    }
    if (large && numerals && R > 70f) {
        val labels = when (face) {
            Face.COMPASS -> listOf("N", "E", "S", "W")
            Face.GAUGE, Face.HUD, Face.PIXEL -> listOf("12", "3", "6", "9")
            else -> emptyList()
        }
        labels.forEachIndexed { i, s ->
            val col = if (face == Face.COMPASS && i == 0) W.rose else W.cream
            label(measurer, s, polar(c, i * (PI.toFloat() / 2f), R * 0.56f), R * 0.17f, col.a(alpha), Cinzel)
        }
    }

    // Hands.
    val ink = when (face) { Face.FLORAL -> W.plum; else -> W.cream }
    when (face) {
        Face.COMPASS -> {
            rotate(minA, c) {
                drawPath(diamondPath(Offset(c.x, c.y - R * 0.33f), R * 0.07f, R * 0.36f), W.rose.a(alpha))
                drawPath(diamondPath(Offset(c.x, c.y + R * 0.25f), R * 0.06f, R * 0.25f), W.cream.a(alpha))
            }
            rotate(hourA, c) { drawLine(W.gold.a(alpha), c, Offset(c.x, c.y - R * 0.42f), R * 0.06f, StrokeCap.Round) }
        }
        Face.PIXEL -> {
            rotate(hourA, c) { drawRect(W.gold.a(alpha), Offset(c.x - R * 0.05f, c.y - R * 0.45f), Size(R * 0.1f, R * 0.45f)) }
            rotate(minA, c) { drawRect(W.cream.a(alpha), Offset(c.x - R * 0.035f, c.y - R * 0.68f), Size(R * 0.07f, R * 0.68f)) }
        }
        Face.HUD -> {
            rotate(hourA, c) { drawLine(W.teal.a(alpha), c, Offset(c.x, c.y - R * 0.42f), R * 0.03f) }
            rotate(minA, c) { drawLine(W.mint.a(alpha), c, Offset(c.x, c.y - R * 0.66f), R * 0.015f); drawCircle(W.mint.a(alpha), R * 0.03f, Offset(c.x, c.y - R * 0.66f)) }
        }
        Face.GAUGE -> {
            rotate(hourA, c) { drawLine(W.cream.a(alpha), c, Offset(c.x, c.y - R * 0.45f), R * 0.06f, StrokeCap.Round) }
            rotate(minA, c) {
                drawLine(W.rose.a(0.35f * alpha), c, Offset(c.x, c.y - R * 0.78f), R * 0.08f, StrokeCap.Round)
                drawLine(W.rose.a(alpha), c, Offset(c.x, c.y - R * 0.78f), R * 0.028f, StrokeCap.Round)
            }
        }
        Face.FLORAL -> {
            rotate(hourA, c) { drawLine(ink.a(alpha), c, Offset(c.x, c.y - R * 0.38f), R * 0.05f, StrokeCap.Round); ov(W.teal.a(alpha), c.x, c.y - R * 0.44f, R * 0.1f, R * 0.16f) }
            rotate(minA, c) { drawLine(ink.a(alpha), c, Offset(c.x, c.y - R * 0.6f), R * 0.03f, StrokeCap.Round); drawPath(suitPath(Offset(c.x, c.y - R * 0.62f), R * 0.07f, pointUp = false), W.rose.a(alpha)) }
        }
        Face.MINIMAL -> {
            rotate(hourA, c) { drawLine(W.cream.a(alpha), c, Offset(c.x, c.y - R * 0.45f), R * 0.035f, StrokeCap.Round) }
            rotate(minA, c) { drawLine(W.cream.a(alpha), c, Offset(c.x, c.y - R * 0.7f), R * 0.018f, StrokeCap.Round) }
        }
        Face.DECO -> {
            rotate(hourA, c) { drawPath(diamondPath(Offset(c.x, c.y - R * 0.25f), R * 0.06f, R * 0.25f), W.gold.a(alpha)) }
            rotate(minA, c) { drawPath(diamondPath(Offset(c.x, c.y - R * 0.38f), R * 0.04f, R * 0.38f), W.cream.a(alpha)) }
        }
        else -> {
            rotate(hourA, c) { drawLine(ink.a(alpha), c, Offset(c.x, c.y - R * 0.42f), R * 0.09f, StrokeCap.Round) }
            rotate(minA, c) { drawLine(W.gold.a(alpha), c, Offset(c.x, c.y - R * 0.64f), R * 0.06f, StrokeCap.Round) }
        }
    }
    if (sec != null) rotate(sec * 6f, c) { drawLine(W.rose.a(alpha), c + Offset(0f, R * 0.15f), Offset(c.x, c.y - R * 0.75f), R * 0.015f, StrokeCap.Round) }
    drawCircle(W.gold.a(alpha), R * 0.07f, c)
}
