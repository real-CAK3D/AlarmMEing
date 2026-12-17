package com.alarmmeing.app.ui.wonder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/* Small toolkit shared by the theme scenes. Everything is sized from the canvas, so the
 * same scene works full-screen, on the ringing screen and as a little preview card. */

internal const val TWO_PI = 6.2831855f

/** A random-but-fixed point with a few spare numbers for size, speed and phase. */
internal class Pt(val x: Float, val y: Float, val s: Float, val sp: Float, val ph: Float, val k: Int)

internal fun pts(seed: Int, n: Int): List<Pt> {
    val r = Random(seed)
    return List(n) { Pt(r.nextFloat(), r.nextFloat(), r.nextFloat(), 0.4f + r.nextFloat(), r.nextFloat() * TWO_PI, r.nextInt(1000)) }
}

/** Wraps into [-off, span-off) so things leave one edge and come back at the other. */
internal fun wrapf(v: Float, span: Float = 1.3f, off: Float = 0.15f) = ((v % span) + span) % span - off

/** Cheap smooth wiggle in about [-1, 1]. */
internal fun wiggle(x: Float) = sin(x) * 0.55f + sin(x * 2.31f + 1.7f) * 0.3f + sin(x * 5.07f + 0.3f) * 0.15f

internal fun smooth01(x: Float): Float { val v = x.coerceIn(0f, 1f); return v * v * (3f - 2f * v) }

internal val DrawScope.dmin get() = min(size.width, size.height)
internal val DrawScope.dp1 get() = density

internal fun DrawScope.glowAt(c: Offset, r: Float, color: Color, alpha: Float) {
    if (r <= 0f) return
    drawCircle(Brush.radialGradient(listOf(color.a(alpha), Color.Transparent), c, r), r, c)
}

internal fun DrawScope.vSky(vararg stops: Pair<Float, Color>) {
    drawRect(Brush.verticalGradient(*stops))
}

/** Twinkling stars across the top [band] of the canvas. */
internal fun DrawScope.twinkle(list: List<Pt>, t: Float, band: Float, colors: List<Color>, maxR: Float, drift: Float = 0f) {
    list.forEach { p ->
        val tw = ((sin(t * p.sp * 1.6f + p.ph) + 1f) / 2f).pow(3)
        val c = Offset(wrapf(p.x - t * drift * p.sp, 1f, 0f) * size.width, p.y * band * size.height)
        val r = maxR * (0.3f + p.s * 0.7f)
        val col = colors[p.k % colors.size]
        drawCircle(col.a(0.2f + 0.8f * tw), r * 0.55f, c)
        if (p.s > 0.8f && tw > 0.5f) {
            drawLine(col.a(tw * 0.5f), c - Offset(r * 3f, 0f), c + Offset(r * 3f, 0f), r * 0.3f, StrokeCap.Round)
            drawLine(col.a(tw * 0.5f), c - Offset(0f, r * 3f), c + Offset(0f, r * 3f), r * 0.3f, StrokeCap.Round)
        }
    }
}

/** A ridge line of hills/mountains filled down to the bottom. */
internal fun DrawScope.ridge(baseY: Float, amp: Float, seed: Float, color: Color, freq: Float = 1f) {
    val w = size.width
    val p = Path().apply {
        moveTo(0f, size.height)
        var x = 0f
        while (x <= w + 8f) {
            val u = x / w
            lineTo(x, baseY - amp * (0.5f + 0.5f * wiggle(u * 7f * freq + seed)))
            x += w / 60f
        }
        lineTo(w, size.height)
        close()
    }
    drawPath(p, color)
}

/** A flame tongue rooted at [base]. */
internal fun DrawScope.flame(base: Offset, w: Float, h: Float, t: Float, seed: Float, colors: List<Color>) {
    val sway = wiggle(t * 3f + seed) * w * 0.35f
    val hh = h * (0.85f + 0.2f * wiggle(t * 4.3f + seed * 2f))
    val p = Path().apply {
        moveTo(base.x - w / 2, base.y)
        cubicTo(base.x - w * 0.6f, base.y - hh * 0.35f, base.x - w * 0.12f + sway * 0.5f, base.y - hh * 0.62f, base.x + sway, base.y - hh)
        cubicTo(base.x + w * 0.12f + sway * 0.5f, base.y - hh * 0.62f, base.x + w * 0.6f, base.y - hh * 0.35f, base.x + w / 2, base.y)
        close()
    }
    drawPath(p, Brush.verticalGradient(colors, startY = base.y - hh, endY = base.y))
}

/** Text centred on [at], [px] tall, in [font]. */
internal fun DrawScope.label(m: TextMeasurer, text: String, at: Offset, px: Float, color: Color, font: FontFamily? = null) {
    val layout = m.measure(AnnotatedString(text), TextStyle(fontFamily = font, fontSize = (px / (density * fontScale)).sp, color = color))
    drawText(layout, topLeft = Offset(at.x - layout.size.width / 2f, at.y - layout.size.height / 2f))
}

/** A bitmap sprite from rows of 'X' and '.', each pixel [px] square, top-left at [tl]. */
internal fun DrawScope.sprite(rows: List<String>, tl: Offset, px: Float, color: Color) {
    rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch -> if (ch == 'X') drawRect(color, Offset(tl.x + x * px, tl.y + y * px), Size(px + 0.5f, px + 0.5f)) }
    }
}
