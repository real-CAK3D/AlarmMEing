package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/* ------------------------------------------------------------------ Pixel Arcade (original sprites) */

private val blobA = listOf(
    "...XX...", "..XXXX..", ".XXXXXX.", "XX.XX.XX", "XXXXXXXX", "..X..X..", ".X.XX.X.", "X.X..X.X",
)
private val blobB = listOf(
    "...XX...", "..XXXX..", ".XXXXXX.", "XX.XX.XX", "XXXXXXXX", "..X..X..", ".X....X.", "..X..X..",
)
private val bugA = listOf(
    "X......X", ".X....X.", "..XXXX..", ".X.XX.X.", "XXXXXXXX", "X.XXXX.X", "X.X..X.X", "...XX...",
)
private val bugB = listOf(
    "X......X", "X.X..X.X", "X.XXXX.X", ".X.XX.X.", "XXXXXXXX", "..XXXX..", ".X....X.", "X......X",
)
private val hero = listOf(
    "..XXXX..", ".X....X.", ".X.XX.X.", ".X....X.", "..XXXX..", ".XXXXXX.", "X.XXXX.X", "..X..X..", "..X..X..", ".XX..XX.",
)
private val coin = listOf("..XXX..", ".XX.XX.", "XX.X.XX", "XX.X.XX", "XX.X.XX", ".XX.XX.", "..XXX..")
private val arcadeStars = pts(41, 60)
private val arcadeCoins = pts(42, 8)

private fun DrawScope.retroSun(c: Offset, r: Float, t: Float) {
    glowAt(c, r * 2f, W.magenta, 0.35f)
    val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
    clipPath(disc) {
        drawRect(Brush.verticalGradient(listOf(W.gold, W.goldDeep, W.rose, W.magenta), c.y - r, c.y + r), c - Offset(r, r), Size(r * 2, r * 2))
        // Scrolling cut-outs in the lower half.
        for (i in 0 until 7) {
            val f = ((i / 7f) + t * 0.08f) % 1f
            val y = c.y + r * f
            drawRect(Color(0xFF1A0538), Offset(c.x - r, y), Size(r * 2, r * 0.03f + r * 0.09f * f))
        }
    }
}

private fun DrawScope.synthGrid(hz: Float, t: Float, speed: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A0538), Color(0xFF07000F)), hz, h), Offset(0f, hz), Size(w, h - hz))
    val vp = Offset(w / 2, hz)
    for (j in -12..12) {
        val xb = vp.x + j * w * 0.12f
        drawLine(W.magenta.a(0.55f), vp, Offset(xb + (xb - vp.x) * 2f, h), 1.2f * dp1)
    }
    for (i in 0 until 14) {
        val z = ((i / 14f) + t * 0.12f * speed) % 1f
        val y = hz + (h - hz) * z.pow(2.4f)
        drawLine(W.magenta.a(0.2f + 0.7f * z), Offset(0f, y), Offset(w, y), (0.8f + 1.6f * z) * dp1)
    }
    drawRect(Brush.verticalGradient(listOf(W.magenta.a(0.4f), Color.Transparent), hz, hz + (h - hz) * 0.15f), Offset(0f, hz), Size(w, (h - hz) * 0.15f))
}

fun DrawScope.arcadeBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    val hz = h * 0.58f
    vSky(0f to Color(0xFF07000F), 0.4f to Color(0xFF1A0538), 0.58f to Color(0xFF4A0E5C), 1f to Color(0xFF07000F))
    // Blinky square stars.
    arcadeStars.forEach { p ->
        if (((t * 2f + p.ph).toInt() + p.k) % 4 == 0) return@forEach
        val s = (1.5f + p.s * 2f) * dp1
        drawRect((if (p.k % 3 == 0) W.teal else W.cream).a(0.8f), Offset(p.x * w, p.y * hz * 0.9f), Size(s, s))
    }
    retroSun(Offset(w / 2, hz - d * 0.12f), d * 0.26f, t)
    // Purple mountains.
    val mtn = Path().apply {
        moveTo(0f, hz)
        listOf(0f to 0.0f, 0.12f to 0.09f, 0.24f to 0.03f, 0.36f to 0.12f, 0.5f to 0.02f, 0.64f to 0.1f, 0.78f to 0.04f, 0.9f to 0.13f, 1f to 0.02f)
            .forEach { (x, y) -> lineTo(x * w, hz - y * h * 0.6f) }
        lineTo(w, hz)
        close()
    }
    drawPath(mtn, Color(0xFF2A0A45))
    synthGrid(hz, t, 1f + vortex * 3f)
    // Marching pixel aliens.
    val px = d * 0.009f
    val frame = (t * 2f).toInt() % 2 == 0
    val march = ((floor(t * 2f) % 24f) - 12f).let { if (abs(it) > 6) (12 - abs(it)) * kotlin.math.sign(it) else it } * px * 2f
    for (row in 0 until 2) for (col in 0 until 6) {
        val rows = if (row == 0) (if (frame) bugA else bugB) else (if (frame) blobA else blobB)
        val tl = Offset(w * 0.12f + col * px * 13f + march, h * 0.1f + row * px * 12f)
        sprite(rows, tl, px, (if (row == 0) W.teal else W.rose).a(0.75f))
    }
    // Spinning coins drifting down.
    arcadeCoins.forEach { p ->
        val y = wrapf(p.y + t * 0.03f * p.sp) * h
        val spin = abs(cos(t * 3f * p.sp + p.ph))
        val cpx = d * 0.006f
        val cx = p.x * w
        val cw = 7 * cpx * spin
        drawRect(W.goldDeep, Offset(cx - cw / 2 - cpx * 0.5f, y), Size(cw + cpx, 7 * cpx))
        drawRect(W.gold, Offset(cx - cw / 2, y + cpx), Size(cw, 5 * cpx))
    }
    // CRT scanlines and vignette.
    var y = 0f
    while (y < h) { drawRect(Color.Black.a(0.12f), Offset(0f, y), Size(w, dp1)); y += 3f * dp1 }
    drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.a(0.45f)), center, maxOf(w, h) * 0.75f))
}

fun DrawScope.arcadeRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    // A little stage: blocks scrolling under the hero, who keeps jumping.
    val px = d * 0.022f
    val groundY = c.y + d * 0.34f
    val bp = d * 0.045f
    val scroll = (t * d * 0.25f) % (bp * 2f)
    var x = -scroll
    while (x < size.width) {
        drawRect(W.violet, Offset(x, groundY), Size(bp * 0.95f, bp * 0.95f))
        drawRect(W.lavender.a(0.7f), Offset(x, groundY), Size(bp * 0.95f, bp * 0.12f))
        drawRect(W.dusk, Offset(x + bp, groundY), Size(bp * 0.95f, bp * 0.95f))
        x += bp * 2f
    }
    val jump = abs(sin(t * 3f))
    val heroY = groundY - px * 10f - jump * d * 0.28f
    glowAt(Offset(c.x, heroY + px * 5f), d * 0.2f, W.teal, 0.3f)
    sprite(hero, Offset(c.x - px * 4f, heroY), px, W.teal)
    // Coin pops out at the top of each jump.
    val cp = ((t * 3f / kotlin.math.PI.toFloat()) % 1f)
    if (jump > 0.9f || cp < 0.3f) sprite(coin, Offset(c.x - px * 3.5f, heroY - px * 12f - cp * px * 10f), px * 0.9f, W.gold)
    val score = (t * 37f).toInt() * 10
    label(m, "SCORE %06d".format(score), Offset(c.x, c.y - d * 0.42f), d * 0.06f, W.cream, Fraunces)
    if ((t * 2.5f).toInt() % 2 == 0) label(m, "PRESS START", Offset(c.x, c.y - d * 0.26f), d * 0.065f, W.gold, Cinzel)
}
