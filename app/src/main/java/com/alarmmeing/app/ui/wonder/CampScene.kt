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
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/* ------------------------------------------------------------------ Campfire */

private val campStars = pts(11, 140)
private val campEmbers = pts(12, 70)
private val campFlies = pts(13, 24)
private val campPines = pts(14, 18)

private fun DrawScope.pine(base: Offset, h: Float, color: Color, sway: Float) {
    rotate(sway, base) {
        val w = h * 0.42f
        for (k in 0 until 4) {
            val top = base.y - h + k * h * 0.2f
            val bw = w * (0.45f + k * 0.2f)
            drawPath(Path().apply {
                moveTo(base.x, top); lineTo(base.x + bw / 2, top + h * 0.34f); lineTo(base.x - bw / 2, top + h * 0.34f); close()
            }, color)
        }
        drawRect(color, Offset(base.x - h * 0.025f, base.y - h * 0.12f), Size(h * 0.05f, h * 0.12f))
    }
}

/** A campfire: stones, logs, three layers of flame, glow and embers. */
private fun DrawScope.campfire(base: Offset, s: Float, t: Float, embers: Int) {
    val flick = 0.85f + 0.15f * wiggle(t * 7f)
    glowAt(base - Offset(0f, s * 0.3f), s * 2.6f * flick, W.gold, 0.32f)
    for (i in 0 until 7) {
        val a = i / 7f * TWO_PI
        ov(Color(0xFF3B3A3A), base.x + sin(a) * s * 0.55f, base.y + kotlin.math.cos(a) * s * 0.12f, s * 0.22f, s * 0.13f)
    }
    rotate(18f, base) { drawRoundRect(Color(0xFF4A2C17), Offset(base.x - s * 0.6f, base.y - s * 0.08f), Size(s * 1.2f, s * 0.16f), CornerRadius(s * 0.08f)) }
    rotate(-18f, base) { drawRoundRect(Color(0xFF5A3620), Offset(base.x - s * 0.6f, base.y - s * 0.08f), Size(s * 1.2f, s * 0.16f), CornerRadius(s * 0.08f)) }
    flame(base, s * 0.95f, s * 1.5f, t, 0f, listOf(W.magenta.a(0f), W.magenta.a(0.85f), W.rose))
    flame(base + Offset(-s * 0.18f, 0f), s * 0.55f, s * 1.05f, t, 2.1f, listOf(W.gold.a(0f), W.goldDeep, W.rose))
    flame(base + Offset(s * 0.2f, 0f), s * 0.5f, s * 0.95f, t, 4.2f, listOf(W.gold.a(0f), W.goldDeep, W.rose))
    flame(base, s * 0.42f, s * 0.8f, t, 6.3f, listOf(W.cream.a(0f), W.cream, W.gold))
    for (i in 0 until embers) {
        val p = campEmbers[i % campEmbers.size]
        val life = ((t * p.sp * 0.35f + p.ph) % 1f)
        val pos = base + Offset(sin(life * 6f + p.ph) * s * 0.6f * life + (p.x - 0.5f) * s * 0.4f, -life * s * 5f)
        drawCircle((if (p.k % 2 == 0) W.gold else W.rose).a((1f - life) * 0.9f), s * 0.035f * (1f - life * 0.5f), pos)
    }
}

fun DrawScope.campBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF03060E), 0.35f to Color(0xFF0A1526), 0.6f to Color(0xFF13263A), 0.72f to Color(0xFF1C2C30), 1f to Color(0xFF050806))
    // Milky Way.
    rotate(-28f, Offset(w * 0.5f, h * 0.3f)) {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, W.lavender.a(0.07f), W.cream.a(0.05f), Color.Transparent), h * 0.15f, h * 0.45f), Offset(-w, h * 0.15f), Size(w * 3f, h * 0.3f))
    }
    twinkle(campStars, t, 0.68f, listOf(W.cream, W.lavender, W.gold), 1.6f * dp1)
    // Shooting star every 17 s.
    val sp = (t % 17f) / 1.1f
    if (sp < 1f) {
        val start = Offset(w * 0.15f + floor(t / 17f) % 3 * w * 0.2f, h * 0.08f)
        val head = start + Offset(w * 0.5f, h * 0.18f) * sp
        drawLine(Brush.linearGradient(listOf(Color.Transparent, W.cream.a(0.9f * (1f - sp))), head - Offset(w * 0.15f, h * 0.055f), head), head - Offset(w * 0.15f, h * 0.055f), head, 1.6f * dp1, StrokeCap.Round)
    }
    // Moon.
    val moon = Offset(w * 0.8f, h * 0.13f)
    glowAt(moon, d * 0.22f, W.cream, 0.18f)
    drawCircle(Brush.radialGradient(listOf(W.cream, Color(0xFFE6DCC6)), moon - Offset(d * 0.02f, d * 0.02f), d * 0.07f), d * 0.055f, moon)
    drawCircle(Color(0xFFD5CBB5).a(0.6f), d * 0.012f, moon + Offset(d * 0.015f, d * 0.01f))
    drawCircle(Color(0xFFD5CBB5).a(0.5f), d * 0.008f, moon + Offset(-d * 0.02f, -d * 0.015f))
    // Mountains and the far tree line.
    ridge(h * 0.6f, h * 0.1f, 1.3f, Color(0xFF0E1A26), 0.8f)
    ridge(h * 0.66f, h * 0.06f, 4.1f, Color(0xFF0A141C), 1.4f)
    campPines.forEach { p ->
        pine(Offset(p.x * w, h * 0.72f + p.y * h * 0.02f), h * (0.08f + p.s * 0.08f), Color(0xFF07100E), sin(t * 0.6f + p.ph) * 1.5f)
    }
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0A120E), Color(0xFF040705)), h * 0.72f, h), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    // Tent with a lantern glowing inside.
    val tent = Offset(w * 0.3f, h * 0.88f)
    val tw = w * 0.26f
    val th = h * 0.11f
    val lamp = 0.75f + 0.25f * wiggle(t * 5f + 2f)
    glowAt(tent - Offset(0f, th * 0.3f), tw * 0.9f, W.gold, 0.18f * lamp)
    drawPath(Path().apply { moveTo(tent.x - tw / 2, tent.y); lineTo(tent.x, tent.y - th); lineTo(tent.x + tw / 2, tent.y); close() }, Color(0xFF24443A))
    drawPath(Path().apply { moveTo(tent.x - tw * 0.16f, tent.y); lineTo(tent.x, tent.y - th * 0.72f); lineTo(tent.x + tw * 0.16f, tent.y); close() }, W.gold.a(0.75f * lamp))
    drawLine(Color(0xFF1A2E28), Offset(tent.x, tent.y - th), Offset(tent.x, tent.y), 1.2f * dp1)
    drawLine(W.textDim.a(0.3f), Offset(tent.x - tw / 2, tent.y), Offset(tent.x - tw * 0.72f, tent.y + th * 0.08f), dp1)
    drawLine(W.textDim.a(0.3f), Offset(tent.x + tw / 2, tent.y), Offset(tent.x + tw * 0.72f, tent.y + th * 0.08f), dp1)
    // Big trees framing the sides.
    pine(Offset(w * 0.02f, h * 1.02f), h * 0.42f, Color(0xFF030605), sin(t * 0.4f) * 1f)
    pine(Offset(w * 0.98f, h * 1.02f), h * 0.36f, Color(0xFF030605), sin(t * 0.45f + 1f) * 1f)
    // The fire.
    campfire(Offset(w * 0.66f, h * 0.9f), d * 0.06f * (1f + vortex), t, (30 * (1f + vortex)).toInt())
    // Fireflies.
    campFlies.forEach { p ->
        val c = Offset(
            (p.x + sin(t * 0.13f * p.sp + p.ph) * 0.06f) * w,
            (0.55f + p.y * 0.35f + kotlin.math.cos(t * 0.17f * p.sp + p.ph) * 0.03f) * h,
        )
        val blink = maxOf(0f, sin(t * p.sp * 1.3f + p.ph)).pow(6)
        glowAt(c, 10f * dp1, Color(0xFFD8FF7A), 0.5f * blink)
        drawCircle(Color(0xFFF4FFB0).a(blink), 1.6f * dp1, c)
    }
}

fun DrawScope.campRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    ov(Color(0xFF0A120E).a(0.85f), c.x, c.y + d * 0.3f, d * 0.95f, d * 0.22f)
    campfire(Offset(c.x, c.y + d * 0.28f), d * 0.2f, t, 70)
    // Marshmallow toasting on a stick.
    val bob = sin(t * 1.4f) * d * 0.015f
    val tip = Offset(c.x - d * 0.1f, c.y - d * 0.02f + bob)
    drawLine(Color(0xFF7A4A24), Offset(c.x - d * 0.52f, c.y + d * 0.2f), tip, d * 0.018f, StrokeCap.Round)
    rotate(-28f, tip) {
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFF6E8), Color(0xFFE7B57A), Color(0xFF9A5A2A)), tip.y - d * 0.05f, tip.y + d * 0.05f), Offset(tip.x - d * 0.02f, tip.y - d * 0.045f), Size(d * 0.12f, d * 0.09f), CornerRadius(d * 0.03f))
    }
    // Enamel mug, steaming.
    val mug = Offset(c.x + d * 0.36f, c.y + d * 0.24f)
    for (k in 0..1) {
        val p = Path()
        for (i in 0..16) {
            val u = i / 16f
            val x = mug.x + (k - 0.5f) * d * 0.04f + sin(u * 8f + t * 3f + k) * d * 0.012f
            val y = mug.y - d * 0.07f - u * d * 0.14f
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, W.cream.a(0.4f), style = Stroke(d * 0.008f, cap = StrokeCap.Round))
    }
    drawArc(W.teal, -90f, 180f, false, Offset(mug.x + d * 0.03f, mug.y - d * 0.04f), Size(d * 0.07f, d * 0.07f), style = Stroke(d * 0.012f))
    drawRoundRect(W.teal, Offset(mug.x - d * 0.06f, mug.y - d * 0.07f), Size(d * 0.12f, d * 0.12f), CornerRadius(d * 0.015f))
    drawRect(W.cream.a(0.9f), Offset(mug.x - d * 0.06f, mug.y - d * 0.07f), Size(d * 0.12f, d * 0.012f))
    // Stars overhead.
    for (i in 0 until 9) {
        val a = i * 1.7f
        val tw = abs(sin(t * 1.5f + a))
        drawCircle(W.cream.a(0.3f + 0.6f * tw), d * 0.006f, Offset(c.x + sin(a) * d * 0.42f, c.y - d * 0.38f + kotlin.math.cos(a * 1.3f) * d * 0.06f))
    }
}
