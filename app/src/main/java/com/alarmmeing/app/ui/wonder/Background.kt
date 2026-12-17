package com.alarmmeing.app.ui.wonder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private class Floater(
    val x: Float, val y: Float, val size: Float, val speed: Float,
    val spin: Float, val phase: Float, val kind: Int, val alpha: Float,
)

private const val TAU = (2 * PI).toFloat()

/** Wraps v into [-0.15, 1.15) so things leave one edge and come back on the other. */
private fun wrap(v: Float): Float {
    val span = 1.3f
    return ((v % span) + span) % span - 0.15f
}

/**
 * The animated Wonderland behind every screen.
 * [vortex] 0 = calm (rabbit hole off in the corner), 1 = the ringing screen's full tumble.
 */
/**
 * The animated world behind every screen, for the chosen theme ([themeId] defaults to the
 * current one; previews pass another).
 */
@Composable
fun WonderBackground(modifier: Modifier = Modifier, vortex: Float = 0f, themeId: String? = null) {
    val theme = if (themeId == null) Themes.current else Themes.byId(themeId)
    val draw = theme.background
    if (draw == null) {
        WonderlandBackground(modifier, vortex)
        return
    }
    val time = LocalWonderTime.current
    val m = rememberTextMeasurer(cacheSize = 16)
    Canvas(modifier.fillMaxSize()) {
        Themes.drawWith(theme) { draw(time.value, vortex, m) }
    }
}

/** A theme's ringing-screen centrepiece. */
@Composable
fun ThemeRingScene(theme: WTheme, modifier: Modifier = Modifier) {
    val draw = theme.ring ?: return
    val time = LocalWonderTime.current
    val m = rememberTextMeasurer(cacheSize = 16)
    Canvas(modifier) { Themes.drawWith(theme) { draw(time.value, 1f, m) } }
}

@Composable
private fun WonderlandBackground(modifier: Modifier = Modifier, vortex: Float = 0f) {
    val time = LocalWonderTime.current
    val measurer = rememberTextMeasurer(cacheSize = 8)
    val suits: List<TextLayoutResult> = remember(measurer) {
        listOf("♠\uFE0E", "♥\uFE0E", "♦\uFE0E", "♣\uFE0E").map { measurer.measure(AnnotatedString(it), TextStyle(fontSize = 40.sp)) }
    }
    val clocks = remember {
        val r = Random(1865)
        List(7) {
            Floater(
                x = r.nextFloat(), y = r.nextFloat(), size = 34f + r.nextFloat() * 90f, speed = 0.4f + r.nextFloat() * 0.9f,
                spin = (if (r.nextBoolean()) 1f else -1f) * (0.3f + r.nextFloat()), phase = r.nextFloat() * TAU,
                kind = 0, alpha = 0.10f + r.nextFloat() * 0.16f,
            )
        }
    }
    val cards = remember {
        val r = Random(1871)
        List(18) {
            Floater(
                x = r.nextFloat(), y = r.nextFloat(), size = 14f + r.nextFloat() * 26f, speed = 0.5f + r.nextFloat() * 1.2f,
                spin = 0.3f + r.nextFloat() * 1.2f, phase = r.nextFloat() * TAU,
                kind = it % 4 + if (it % 3 == 0) 10 else 0, alpha = 0.10f + r.nextFloat() * 0.18f,
            )
        }
    }
    val stars = remember {
        val r = Random(42)
        List(70) { Floater(r.nextFloat(), r.nextFloat(), 0.6f + r.nextFloat() * 1.6f, 0.6f + r.nextFloat() * 2f, 0f, r.nextFloat() * TAU, r.nextInt(5), 0f) }
    }

    Canvas(modifier.fillMaxSize()) { Themes.drawWith(Themes.wonderland) {
        val t = time.value
        val w = size.width
        val h = size.height
        val d = min(w, h)
        val dp1 = 1.dp.toPx()

        // 1. Dusk sky.
        drawRect(Brush.verticalGradient(listOf(W.ink, W.night, W.plum, Color(0xFF1B0F3F), W.deepTeal)))

        // 2. Aurora orbs drifting on slow Lissajous paths.
        listOf(W.magenta, W.teal, W.violet, W.gold).forEachIndexed { k, col ->
            val c = Offset(
                w * (0.5f + 0.42f * sin(t * 0.05f + k * 1.9f)),
                h * (0.42f + 0.34f * cos(t * 0.037f + k * 1.3f)),
            )
            val rad = d * (0.55f + 0.12f * sin(t * 0.07f + k))
            drawCircle(Brush.radialGradient(listOf(col.a(if (k == 3) 0.16f else 0.28f), Color.Transparent), c, rad), rad, c)
        }

        // 3. The rabbit hole.
        val vc = Offset(
            w * (0.84f + (0.5f - 0.84f) * vortex),
            h * (0.16f + (0.42f - 0.16f) * vortex),
        )
        rabbitHole(vc, d * (0.75f + 0.35f * vortex), t, speed = 0.08f + 0.5f * vortex, alpha = 0.32f + 0.25f * vortex, dp1 = dp1)

        // 4. Checkerboard floor rolling toward you.
        checkerFloor(w, h, t, alpha = 0.075f * (1f - vortex * 0.6f))

        // 5. Keyholes.
        keyhole(Offset(w * 0.1f, h * 0.6f), 16 * dp1, W.gold.a(0.07f + 0.04f * sin(t * 0.8f)))
        keyhole(Offset(w * 0.92f, h * 0.83f), 11 * dp1, W.lavender.a(0.06f + 0.04f * sin(t * 0.6f + 2f)))

        // 6. Floating clocks, some running backwards.
        val fall = 1f + vortex * 6f
        clocks.forEach { f ->
            val y = wrap(f.y - t * f.speed * 0.008f * fall)
            val x = f.x + sin(t * 0.15f * f.speed + f.phase) * 0.04f
            val c = Offset(x * w, y * h)
            val r = f.size * dp1 / 2f
            withTransform({ rotate(sin(t * 0.25f + f.phase) * 18f + vortex * t * 40f * f.spin, c) }) {
                floatingClock(c, r, t, f)
            }
        }

        // 7. Tumbling cards and suits.
        cards.forEach { f ->
            val y = wrap(f.y + t * f.speed * 0.01f * fall)
            val x = f.x + sin(t * 0.2f * f.speed + f.phase) * 0.05f
            val c = Offset(x * w, y * h)
            val suit = f.kind % 10
            val red = suit == 1 || suit == 2
            val col = if (red) W.rose else W.lavender
            val flip = cos(t * f.spin + f.phase)
            withTransform({
                rotate(t * f.spin * 25f + f.phase * 57f, c)
                scale(flip, 1f, c)
            }) {
                if (f.kind >= 10) {
                    val cw = f.size * dp1 * 0.78f
                    val ch = f.size * dp1 * 1.08f
                    val tl = Offset(c.x - cw / 2, c.y - ch / 2)
                    drawRoundRect(Color.White.a(f.alpha * 0.35f), tl, Size(cw, ch), CornerRadius(cw * 0.14f))
                    drawRoundRect(W.cream.a(f.alpha * 1.6f), tl, Size(cw, ch), CornerRadius(cw * 0.14f), style = Stroke(dp1))
                }
                val glyph = suits[suit]
                val gs = f.size * dp1 / glyph.size.height.toFloat() * (if (f.kind >= 10) 0.55f else 1f)
                withTransform({ scale(gs, gs, c) }) {
                    drawText(glyph, color = col.a(f.alpha * (if (f.kind >= 10) 1.8f else 1.2f)), topLeft = Offset(c.x - glyph.size.width / 2f, c.y - glyph.size.height / 2f))
                }
            }
        }

        // 8. Sparkles.
        stars.forEach { f ->
            val tw = ((sin(t * f.speed + f.phase) + 1f) / 2f).pow(4)
            val p = Offset(f.x * w, wrap(f.y - t * 0.002f * fall) * h)
            val col = when (f.kind) { 0 -> W.gold; 1 -> W.teal; 2 -> W.rose; else -> W.cream }
            val r = f.size * dp1
            drawCircle(col.a(0.15f + 0.7f * tw), r * 0.6f, p)
            if (f.kind < 2 && tw > 0.5f) {
                drawLine(col.a(tw * 0.6f), p - Offset(r * 4, 0f), p + Offset(r * 4, 0f), dp1 * 0.6f, StrokeCap.Round)
                drawLine(col.a(tw * 0.6f), p - Offset(0f, r * 4), p + Offset(0f, r * 4), dp1 * 0.6f, StrokeCap.Round)
            }
        }

        // 9. The Hatter's hat and a teacup drifting by.
        if (vortex < 0.5f) {
            val hy = wrap(0.95f - t * 0.006f)
            drawTopHat(Offset(w * (0.14f + 0.04f * sin(t * 0.3f)), hy * h), 46f * dp1, alpha = 0.22f, m = measurer, rotation = t * 9f)
            val cy = wrap(0.45f - t * 0.005f)
            drawTeacup(Offset(w * (0.82f + 0.03f * sin(t * 0.25f + 1f)), cy * h), 38f * dp1, t, alpha = 0.2f, rotation = -t * 7f)
        }

        // 10. The White Rabbit dashes across the floor every 40 seconds.
        val run = (t % 40f) - 18f
        if (vortex < 0.5f && run in 0f..6f) {
            val u = run / 6f
            drawRabbit(Offset(-0.12f * w + u * 1.24f * w, h * 0.88f), 74f * dp1, t, alpha = 0.8f)
        }

        // 11. The Cheshire Cat: appears grin-first, then vanishes tail-first, ending with the grin.
        cheshireCameo(w, h, t)
    }
    }
}

private fun DrawScope.rabbitHole(c: Offset, maxR: Float, t: Float, speed: Float, alpha: Float, dp1: Float) {
    // Rings falling inward.
    for (i in 0 until 10) {
        val f = (((i / 10f) - t * speed * 0.25f) % 1f + 1f) % 1f
        val rr = maxR * f.pow(1.7f)
        drawCircle(W.cream.a(alpha * 0.35f * f), rr, c, style = Stroke(dp1 * (0.5f + f)))
    }
    // Spiral arms.
    val brush = Brush.sweepGradient(listOf(W.violet, W.magenta, W.teal, W.gold, W.rose, W.violet).map { it.a(alpha) }, c)
    for (k in 0 until 4) {
        val path = Path()
        val rot = t * speed + k * TAU / 4f
        val n = 160
        for (i in 0..n) {
            val u = i / n.toFloat()
            val th = u * 4.5f * PI.toFloat() + rot
            val r = maxR * u.pow(1.5f)
            val p = Offset(c.x + cos(th) * r, c.y + sin(th) * r)
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        drawPath(path, brush, style = Stroke(dp1 * (1.1f + k * 0.35f), cap = StrokeCap.Round))
    }
    // The dark middle.
    drawCircle(Brush.radialGradient(listOf(W.ink.a(0.85f), Color.Transparent), c, maxR * 0.22f), maxR * 0.22f, c)
}

private fun DrawScope.checkerFloor(w: Float, h: Float, t: Float, alpha: Float) {
    val horizon = h * 0.70f
    val vp = Offset(w / 2f, h * 0.52f)
    val cols = 14
    val tileW = w * 0.22f
    val rows = 9
    val off = (t * 0.06f) % 2f // two rows per cycle keeps the pattern seamless
    fun xAt(j: Float, y: Float): Float {
        val xb = vp.x + (j - cols / 2f) * tileW
        return vp.x + (xb - vp.x) * (y - vp.y) / (h - vp.y)
    }
    fun yAt(i: Float): Float = horizon + (h - horizon) * (i / rows).coerceIn(0f, 1f).pow(1.9f)
    for (i in -2 until rows) {
        val i0 = i + off
        val y0 = yAt(i0)
        val y1 = yAt(i0 + 1f)
        if (y1 <= horizon) continue
        val fade = ((y0 - horizon) / (h - horizon)).coerceIn(0f, 1f)
        for (j in 0 until cols) {
            val parity = Math.floorMod(j + i, 2) == 0
            if (!parity) continue
            val p = Path().apply {
                moveTo(xAt(j.toFloat(), y0), y0)
                lineTo(xAt(j + 1f, y0), y0)
                lineTo(xAt(j + 1f, y1), y1)
                lineTo(xAt(j.toFloat(), y1), y1)
                close()
            }
            drawPath(p, Color.White.a(alpha * (0.2f + fade)))
        }
    }
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, W.ink.a(0.6f)), startY = horizon, endY = h),
        topLeft = Offset(0f, horizon), size = Size(w, h - horizon),
    )
}

private fun DrawScope.floatingClock(c: Offset, r: Float, t: Float, f: Floater) {
    val col = W.cream.a(f.alpha)
    drawCircle(Brush.radialGradient(listOf(W.violet.a(f.alpha * 0.6f), Color.Transparent), c, r * 1.2f), r * 1.2f, c)
    drawCircle(col, r, c, style = Stroke(r * 0.07f))
    drawCircle(W.gold.a(f.alpha * 0.8f), r * 0.86f, c, style = Stroke(r * 0.02f))
    for (i in 0 until 12) {
        val a = i * TAU / 12f
        val major = i % 3 == 0
        drawLine(col, polar(c, a, r * (if (major) 0.64f else 0.74f)), polar(c, a, r * 0.82f), r * (if (major) 0.06f else 0.03f), StrokeCap.Round)
    }
    val ha = t * f.spin * 0.25f + f.phase
    val ma = t * f.spin * 2.8f + f.phase * 3f
    drawLine(col, c, polar(c, ha, r * 0.42f), r * 0.07f, StrokeCap.Round)
    drawLine(W.gold.a(f.alpha * 1.3f), c, polar(c, ma, r * 0.68f), r * 0.04f, StrokeCap.Round)
    drawCircle(W.gold.a(f.alpha * 1.5f), r * 0.07f, c)
    // Crown and bow.
    drawCircle(col, r * 0.11f, Offset(c.x, c.y - r * 1.22f), style = Stroke(r * 0.04f))
    drawRect(col, Offset(c.x - r * 0.07f, c.y - r * 1.12f), Size(r * 0.14f, r * 0.12f))
}

private fun DrawScope.keyhole(c: Offset, r: Float, col: Color) {
    drawCircle(col, r, c)
    drawPath(Path().apply {
        moveTo(c.x - r * 0.45f, c.y + r * 0.5f)
        lineTo(c.x + r * 0.45f, c.y + r * 0.5f)
        lineTo(c.x + r * 0.9f, c.y + r * 2.6f)
        lineTo(c.x - r * 0.9f, c.y + r * 2.6f)
        close()
    }, col)
    drawCircle(col, r * 1.9f, c + Offset(0f, r * 0.9f), style = Stroke(r * 0.12f))
}

private fun smooth(x: Float): Float { val v = x.coerceIn(0f, 1f); return v * v * (3f - 2f * v) }

private fun DrawScope.cheshireCameo(w: Float, h: Float, t: Float) {
    val period = 45f
    val q = ((t % period) - 25f) / 11f // visible for 11 s of every 45
    if (q < 0f || q > 1f) return
    fun part(appear: Float, vanish: Float) = (smooth((q - appear) / 0.1f) * (1f - smooth((q - vanish) / 0.08f))) * 0.4f
    val r = Random(floor(t / period).toInt() + 3)
    val c = Offset(w * (0.25f + r.nextFloat() * 0.5f), h * (0.28f + r.nextFloat() * 0.35f))
    drawCheshire(
        c, min(w, h) * 0.42f, t,
        tail = part(0.24f, 0.62f), head = part(0.16f, 0.72f), eyes = part(0.08f, 0.82f), grin = part(0f, 0.92f),
    )
}
