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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * Original drawings of Lewis Carroll's characters (Alice's Adventures in Wonderland, 1865;
 * Through the Looking-Glass, 1871), drawn in "units": 1 unit = [s] pixels, centred on [c].
 */

/** Draw in unit space: 1 unit = s px, origin at c. */
inline fun DrawScope.unit(c: Offset, s: Float, rotation: Float = 0f, flipX: Boolean = false, block: DrawScope.() -> Unit) {
    withTransform({
        translate(c.x, c.y)
        rotate(rotation, Offset.Zero)
        scale(if (flipX) -s else s, s, Offset.Zero)
    }, block)
}

fun DrawScope.ov(color: Color, cx: Float, cy: Float, w: Float, h: Float, rot: Float = 0f, style: Stroke? = null) {
    rotate(rot, Offset(cx, cy)) {
        if (style == null) drawOval(color, Offset(cx - w / 2, cy - h / 2), Size(w, h))
        else drawOval(color, Offset(cx - w / 2, cy - h / 2), Size(w, h), style = style)
    }
}

fun DrawScope.ovB(brush: Brush, cx: Float, cy: Float, w: Float, h: Float, rot: Float = 0f) {
    rotate(rot, Offset(cx, cy)) { drawOval(brush, Offset(cx - w / 2, cy - h / 2), Size(w, h)) }
}

/** Text inside a unit() block, [height] in units, centred on [at]. */
fun DrawScope.unitText(m: TextMeasurer, text: String, at: Offset, height: Float, s: Float, color: Color, bold: Boolean = true) {
    withTransform({ scale(1f / s, 1f / s, Offset.Zero) }) {
        val px = height * s
        val layout = m.measure(
            AnnotatedString(text),
            TextStyle(fontFamily = Outfit, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium, fontSize = (px / (density * fontScale)).sp, color = color),
        )
        drawText(layout, topLeft = Offset(at.x * s - layout.size.width / 2f, at.y * s - layout.size.height / 2f))
    }
}

private val Fur = Color(0xFFFFF7EC)
private val FurShade = Color(0xFFE9DCCB)
private val Skin = Color(0xFFF6D9C4)

/* ---------------------------------------------------------------- White Rabbit */

/** Side view, running right. [phase] in seconds drives the hop. Unit = body length. */
fun DrawScope.drawRabbit(c: Offset, s: Float, phase: Float, alpha: Float = 1f, flipX: Boolean = false) {
    val p = phase * 7.5f
    val hop = abs(sin(p))
    unit(c + Offset(0f, -0.2f * hop * s), s, flipX = flipX) {
        val fur = Fur.a(alpha)
        val shade = FurShade.a(alpha)
        // Glow so he reads on dark backgrounds.
        drawCircle(Brush.radialGradient(listOf(W.cream.a(0.22f * alpha), Color.Transparent), Offset(0.05f, -0.1f), 0.9f), 0.9f, Offset(0.05f, -0.1f))
        // Back ear.
        rotate(-38f + 8f * sin(p), Offset(0.42f, -0.46f)) { ov(shade, 0.42f, -0.78f, 0.12f, 0.6f) }
        // Back foot and haunch.
        ov(shade, -0.3f + 0.14f * cos(p), 0.3f, 0.5f, 0.12f, rot = -8f + 22f * sin(p))
        ov(fur, -0.26f, 0.05f, 0.52f, 0.46f)
        // Body and waistcoat.
        ov(fur, 0.04f, -0.03f, 0.9f, 0.48f, rot = -12f)
        ov(W.rose.a(0.9f * alpha), 0.22f, -0.03f, 0.3f, 0.42f, rot = -12f)
        drawCircle(W.gold.a(alpha), 0.022f, Offset(0.26f, -0.12f))
        drawCircle(W.gold.a(alpha), 0.022f, Offset(0.27f, 0.0f))
        // Front leg.
        ov(shade, 0.38f - 0.14f * cos(p), 0.24f, 0.32f, 0.1f, rot = 18f - 30f * sin(p))
        // Head.
        ov(fur, 0.5f, -0.35f, 0.4f, 0.31f, rot = -10f)
        // Front ear with pink lining.
        rotate(-22f - 10f * sin(p), Offset(0.47f, -0.47f)) {
            ov(fur, 0.47f, -0.8f, 0.14f, 0.64f)
            ov(W.rose.a(0.55f * alpha), 0.47f, -0.78f, 0.06f, 0.48f)
        }
        // Face.
        drawCircle(W.ink.a(alpha), 0.04f, Offset(0.58f, -0.39f))
        drawCircle(Color.White.a(alpha), 0.013f, Offset(0.592f, -0.402f))
        drawCircle(W.rose.a(alpha), 0.028f, Offset(0.7f, -0.32f))
        for (k in -1..1) drawLine(W.textDim.a(0.7f * alpha), Offset(0.68f, -0.31f), Offset(0.86f, -0.33f + k * 0.05f), 0.008f)
        // Tail.
        drawCircle(fur, 0.1f, Offset(-0.54f, -0.08f))
        // Pocket watch on its chain.
        drawLine(W.gold.a(alpha), Offset(0.3f, -0.08f), Offset(0.62f, 0.06f), 0.015f)
        drawCircle(W.gold.a(alpha), 0.085f, Offset(0.66f, 0.1f))
        drawCircle(W.cream.a(alpha), 0.06f, Offset(0.66f, 0.1f))
        drawLine(W.ink.a(alpha), Offset(0.66f, 0.1f), Offset(0.66f, 0.06f), 0.012f)
        drawLine(W.ink.a(alpha), Offset(0.66f, 0.1f), Offset(0.69f, 0.1f), 0.012f)
    }
}

/* ---------------------------------------------------------------- Mad Hatter */

/** A tall top hat with the "10/6" price ticket in its band. Unit = hat height. */
fun DrawScope.drawTopHat(c: Offset, s: Float, alpha: Float = 1f, m: TextMeasurer? = null, rotation: Float = 0f) {
    unit(c, s, rotation) {
        val crown = Path().apply {
            moveTo(-0.3f, -0.5f)
            quadraticTo(0f, -0.56f, 0.3f, -0.5f)
            lineTo(0.25f, 0.27f)
            quadraticTo(0f, 0.31f, -0.25f, 0.27f)
            close()
        }
        drawPath(crown, Brush.horizontalGradient(listOf(Color(0xFF0E3B3A), Color(0xFF2C7A70), Color(0xFF123F3D)).map { it.a(alpha) }, -0.3f, 0.3f))
        drawPath(crown, W.gold.a(0.7f * alpha), style = Stroke(0.012f))
        ov(Color(0xFF0B2E2D).a(alpha), 0f, -0.5f, 0.6f, 0.1f)
        ov(W.gold.a(0.6f * alpha), 0f, -0.5f, 0.6f, 0.1f, style = Stroke(0.01f))
        // Band.
        drawRect(Brush.verticalGradient(listOf(W.magenta, W.rose).map { it.a(alpha) }, 0.08f, 0.23f), Offset(-0.262f, 0.08f), Size(0.524f, 0.15f))
        // Price ticket.
        rotate(-14f, Offset(0.14f, 0.04f)) {
            drawRect(W.cream.a(alpha), Offset(0.03f, -0.06f), Size(0.24f, 0.16f))
            drawRect(W.goldDeep.a(alpha), Offset(0.03f, -0.06f), Size(0.24f, 0.16f), style = Stroke(0.008f))
            if (m != null) unitText(m, "10/6", Offset(0.15f, 0.02f), 0.09f, s, W.ink.a(alpha))
        }
        // Curled brim.
        val brim = Path().apply {
            moveTo(-0.56f, 0.24f)
            quadraticTo(-0.52f, 0.42f, 0f, 0.42f)
            quadraticTo(0.52f, 0.42f, 0.56f, 0.24f)
            quadraticTo(0f, 0.34f, -0.56f, 0.24f)
            close()
        }
        drawPath(brim, Color(0xFF0B2E2D).a(alpha))
        drawPath(brim, W.gold.a(0.75f * alpha), style = Stroke(0.012f))
    }
}

/** A teacup on its saucer, steaming. Unit = cup width. */
fun DrawScope.drawTeacup(c: Offset, s: Float, t: Float, alpha: Float = 1f, rotation: Float = 0f) {
    unit(c, s, rotation) {
        for (k in 0..2) {
            val steam = Path()
            for (i in 0..20) {
                val u = i / 20f
                val y = -0.22f - u * 0.6f
                val x = (k - 1) * 0.18f + sin(u * 9f + t * 3f + k) * 0.05f
                if (i == 0) steam.moveTo(x, y) else steam.lineTo(x, y)
            }
            drawPath(steam, W.cream.a(0.35f * alpha), style = Stroke(0.025f, cap = StrokeCap.Round))
        }
        ov(Color(0xFFE9DCCB).a(alpha), 0f, 0.33f, 1.15f, 0.18f)
        ov(W.gold.a(alpha), 0f, 0.33f, 1.15f, 0.18f, style = Stroke(0.012f))
        drawArc(Fur.a(alpha), -60f, 300f, false, Offset(0.36f, -0.12f), Size(0.26f, 0.26f), style = Stroke(0.05f))
        val cup = Path().apply {
            moveTo(-0.45f, -0.15f); lineTo(0.45f, -0.15f)
            cubicTo(0.45f, 0.25f, 0.2f, 0.32f, 0f, 0.32f)
            cubicTo(-0.2f, 0.32f, -0.45f, 0.25f, -0.45f, -0.15f)
            close()
        }
        drawPath(cup, Brush.horizontalGradient(listOf(Fur, Color(0xFFF3E6D3), FurShade).map { it.a(alpha) }, -0.45f, 0.45f))
        ov(Color(0xFF9C5A2A).a(alpha), 0f, -0.15f, 0.86f, 0.1f)
        ov(W.gold.a(alpha), 0f, -0.15f, 0.9f, 0.12f, style = Stroke(0.015f))
        for (x in listOf(-0.22f, 0f, 0.22f)) drawPath(suitPath(Offset(x, 0.08f), 0.06f, pointUp = false), W.rose.a(alpha))
    }
}

/* ---------------------------------------------------------------- Queen of Hearts */

/** Crown with heart tips. Unit = crown width. */
fun DrawScope.drawCrown(c: Offset, s: Float, alpha: Float = 1f, rotation: Float = 0f) {
    unit(c, s, rotation) {
        val gold = Brush.linearGradient(listOf(W.cream, W.gold, W.goldDeep, W.gold).map { it.a(alpha) }, Offset(-0.5f, -0.5f), Offset(0.5f, 0.3f))
        val xs = listOf(-0.45f, -0.225f, 0f, 0.225f, 0.45f)
        val hs = listOf(-0.28f, -0.4f, -0.5f, -0.4f, -0.28f)
        val pts = Path().apply {
            moveTo(-0.45f, 0.08f)
            xs.forEachIndexed { i, x ->
                lineTo(x, hs[i])
                if (i < xs.size - 1) lineTo((x + xs[i + 1]) / 2f, -0.05f)
            }
            lineTo(0.45f, 0.08f)
            close()
        }
        drawPath(pts, gold)
        drawPath(pts, W.goldDark.a(alpha), style = Stroke(0.012f))
        drawRect(gold, Offset(-0.47f, 0.04f), Size(0.94f, 0.24f))
        drawRect(W.goldDark.a(alpha), Offset(-0.47f, 0.04f), Size(0.94f, 0.24f), style = Stroke(0.012f))
        xs.forEachIndexed { i, x -> drawPath(suitPath(Offset(x, hs[i] - 0.06f), 0.07f, pointUp = false), W.rose.a(alpha)) }
        listOf(-0.3f to W.teal, 0f to W.rose, 0.3f to W.teal).forEach { (x, col) ->
            drawPath(diamondPath(Offset(x, 0.16f), 0.05f, 0.07f), col.a(alpha))
        }
    }
}

/* ---------------------------------------------------------------- Cheshire Cat */

/**
 * The cat, which "vanished quite slowly, beginning with the end of the tail,
 * and ending with the grin". Each part has its own visibility. Unit = face width.
 */
fun DrawScope.drawCheshire(
    c: Offset, s: Float, t: Float,
    tail: Float = 1f, head: Float = 1f, eyes: Float = 1f, grin: Float = 1f,
) {
    unit(c, s) {
        // Striped tail curling off to the side.
        if (tail > 0f) {
            val n = 40
            var prev: Offset? = null
            for (i in 0..n) {
                val u = i / n.toFloat()
                val th = u * 3.2f * PI.toFloat() + t * 0.6f
                val r = 0.5f - u * 0.38f
                val p = Offset(0.62f + cos(th) * r * 0.55f, 0.25f + sin(th) * r * 0.55f - u * 0.1f)
                prev?.let { drawLine((if (i % 2 == 0) W.magenta else W.violet).a(0.85f * tail), it, p, 0.07f * (1f - u * 0.6f), StrokeCap.Round) }
                prev = p
            }
        }
        if (head > 0f) {
            drawCircle(Brush.radialGradient(listOf(W.magenta.a(0.28f * head), Color.Transparent), Offset.Zero, 0.7f), 0.7f, Offset.Zero)
            ov(W.magenta.a(0.75f * head), 0f, 0f, 1f, 0.82f, style = Stroke(0.025f))
            for (sx in listOf(-1f, 1f)) {
                drawPath(Path().apply {
                    moveTo(sx * 0.22f, -0.36f); lineTo(sx * 0.42f, -0.62f); lineTo(sx * 0.46f, -0.22f); close()
                }, W.magenta.a(0.75f * head), style = Stroke(0.025f))
            }
            for (k in 0..2) {
                drawArc(
                    W.violet.a(0.6f * head), 215f + k * 6f, 110f - k * 12f, false,
                    Offset(-0.3f + k * 0.06f, -0.38f + k * 0.07f), Size(0.6f - k * 0.12f, 0.5f - k * 0.1f), style = Stroke(0.035f, cap = StrokeCap.Round),
                )
            }
            for (sx in listOf(-1f, 1f)) for (k in -1..1) {
                drawLine(W.cream.a(0.5f * head), Offset(sx * 0.3f, 0.08f + k * 0.04f), Offset(sx * 0.62f, 0.02f + k * 0.08f), 0.008f)
            }
        }
        if (eyes > 0f) {
            val blink = if ((t % 5f) < 0.15f) 0.15f else 1f
            for (sx in listOf(-1f, 1f)) {
                ov(W.teal.a(0.9f * eyes), sx * 0.21f, -0.1f, 0.21f, 0.14f * blink)
                ov(W.mint.a(0.5f * eyes), sx * 0.21f, -0.1f, 0.15f, 0.09f * blink)
                ov(W.ink.a(eyes), sx * 0.21f, -0.1f, 0.035f, 0.13f * blink)
            }
        }
        if (grin > 0f) {
            val mouth = Path().apply {
                moveTo(-0.4f, 0.1f)
                quadraticTo(0f, 0.6f, 0.4f, 0.1f)
                quadraticTo(0f, 0.32f, -0.4f, 0.1f)
                close()
            }
            drawPath(mouth, Fur.a(0.95f * grin))
            for (i in 1..11) {
                val u = i / 12f
                val x = -0.4f + 0.8f * u
                val yIn = 0.1f + 2f * (1 - u) * u * 0.22f
                val yOut = 0.1f + 2f * (1 - u) * u * 0.5f
                drawLine(W.plum.a(0.55f * grin), Offset(x, yIn), Offset(x, yOut), 0.012f)
            }
            drawPath(mouth, W.rose.a(0.9f * grin), style = Stroke(0.02f))
        }
    }
}

/* ---------------------------------------------------------------- Caterpillar */

/** The Caterpillar on his mushroom, blowing smoke rings. Unit = mushroom width. */
fun DrawScope.drawCaterpillar(c: Offset, s: Float, t: Float, alpha: Float = 1f) {
    unit(c, s) {
        drawRoundRect(Brush.horizontalGradient(listOf(FurShade, Fur, FurShade).map { it.a(alpha) }, -0.13f, 0.13f), Offset(-0.13f, 0.0f), Size(0.26f, 0.5f), androidx.compose.ui.geometry.CornerRadius(0.08f))
        drawArc(Brush.verticalGradient(listOf(Color(0xFFFF6F91), Color(0xFFC2185B)).map { it.a(alpha) }, -0.25f, 0.05f), 180f, 180f, true, Offset(-0.5f, -0.25f), Size(1f, 0.6f))
        listOf(Offset(-0.28f, -0.1f) to 0.06f, Offset(0.05f, -0.18f) to 0.05f, Offset(0.3f, -0.08f) to 0.045f, Offset(-0.08f, -0.02f) to 0.035f)
            .forEach { (p, r) -> drawCircle(Fur.a(alpha), r, p) }
        // Smoke rings.
        for (i in 0 until 4) {
            val f = ((t * 0.3f + i / 4f) % 1f)
            ov(W.cream.a(0.5f * (1f - f) * alpha), 0.22f + f * 0.12f, -0.55f - f * 0.35f, 0.08f + f * 0.22f, 0.04f + f * 0.09f, style = Stroke(0.02f))
        }
        // Hookah.
        drawRoundRect(W.violet.a(0.8f * alpha), Offset(0.32f, -0.38f), Size(0.13f, 0.12f), androidx.compose.ui.geometry.CornerRadius(0.05f))
        drawLine(W.gold.a(alpha), Offset(0.38f, -0.38f), Offset(0.38f, -0.46f), 0.015f)
        // Body: segments arching along the cap.
        val bob = sin(t * 1.6f) * 0.02f
        for (i in 0 until 7) {
            val u = i / 6f
            val x = -0.32f + u * 0.5f
            val y = -0.3f - sin(u * PI.toFloat()) * 0.09f + (if (i == 6) bob else 0f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFF8FD3FF), Color(0xFF3A7BD5)).map { it.a(alpha) }, Offset(x - 0.02f, y - 0.03f), 0.09f), 0.075f - u * 0.012f, Offset(x, y))
            drawCircle(W.gold.a(0.7f * alpha), 0.012f, Offset(x, y + 0.055f))
        }
        val head = Offset(0.2f, -0.42f + bob)
        drawCircle(Color(0xFF5B9BE8).a(alpha), 0.085f, head)
        drawCircle(W.ink.a(alpha), 0.014f, head + Offset(0.03f, -0.015f))
        drawLine(W.cream.a(0.7f * alpha), head + Offset(-0.02f, -0.08f), head + Offset(-0.06f, -0.16f), 0.01f)
        drawLine(W.cream.a(0.7f * alpha), head + Offset(0.03f, -0.08f), head + Offset(0.06f, -0.17f), 0.01f)
        drawLine(W.gold.a(alpha), head + Offset(0.06f, 0.02f), Offset(0.36f, -0.34f), 0.012f)
    }
}

/* ---------------------------------------------------------------- Alice */

/** Alice, arms up as if falling. Unit = figure height. */
fun DrawScope.drawAlice(c: Offset, s: Float, t: Float, alpha: Float = 1f, rotation: Float = 0f) {
    unit(c, s, rotation) {
        val wave = sin(t * 2f) * 0.03f
        // Hair streaming upward.
        drawPath(Path().apply {
            moveTo(-0.11f, -0.36f)
            quadraticTo(-0.18f + wave, -0.55f, -0.05f, -0.6f)
            quadraticTo(0.05f, -0.66f, 0.13f + wave, -0.58f)
            quadraticTo(0.2f, -0.45f, 0.11f, -0.34f)
            close()
        }, Brush.verticalGradient(listOf(Color(0xFFFFE08A), W.gold).map { it.a(alpha) }, -0.66f, -0.34f))
        // Arms.
        for (sx in listOf(-1f, 1f)) {
            drawLine(Skin.a(alpha), Offset(sx * 0.1f, -0.21f), Offset(sx * (0.27f + wave), -0.44f), 0.035f, StrokeCap.Round)
            drawCircle(Skin.a(alpha), 0.03f, Offset(sx * (0.27f + wave), -0.45f))
        }
        // Legs and shoes.
        for (sx in listOf(-1f, 1f)) {
            drawLine(Fur.a(alpha), Offset(sx * 0.07f, 0.22f), Offset(sx * 0.11f, 0.42f), 0.045f, StrokeCap.Round)
            ov(W.ink.a(alpha), sx * 0.12f, 0.44f, 0.09f, 0.05f)
        }
        // Dress.
        val dress = Path().apply {
            moveTo(-0.08f, -0.25f); lineTo(0.08f, -0.25f)
            quadraticTo(0.15f, -0.05f, 0.3f + wave, 0.24f)
            quadraticTo(0f, 0.3f, -0.3f - wave, 0.24f)
            quadraticTo(-0.15f, -0.05f, -0.08f, -0.25f)
            close()
        }
        drawPath(dress, Brush.verticalGradient(listOf(Color(0xFFFFD866), Color(0xFFE8A93A)).map { it.a(alpha) }, -0.25f, 0.26f))
        // Apron.
        drawPath(Path().apply {
            moveTo(-0.06f, -0.17f); lineTo(0.06f, -0.17f)
            quadraticTo(0.1f, 0.02f, 0.17f + wave, 0.21f)
            quadraticTo(0f, 0.25f, -0.17f - wave, 0.21f)
            quadraticTo(-0.1f, 0.02f, -0.06f, -0.17f)
            close()
        }, Color.White.a(0.92f * alpha))
        // Sash and bow.
        drawRect(Color(0xFF5B8DEF).a(alpha), Offset(-0.1f, -0.14f), Size(0.2f, 0.035f))
        drawCircle(Color(0xFF5B8DEF).a(alpha), 0.025f, Offset(0f, -0.125f))
        // Puffed sleeves.
        drawCircle(Color(0xFFFFD866).a(alpha), 0.05f, Offset(-0.1f, -0.22f))
        drawCircle(Color(0xFFFFD866).a(alpha), 0.05f, Offset(0.1f, -0.22f))
        // Head, hairband, face.
        drawCircle(Skin.a(alpha), 0.1f, Offset(0f, -0.36f))
        drawArc(Color(0xFF2A2A6E).a(alpha), 200f, 140f, false, Offset(-0.1f, -0.47f), Size(0.2f, 0.2f), style = Stroke(0.025f))
        drawCircle(W.ink.a(alpha), 0.012f, Offset(-0.035f, -0.36f))
        drawCircle(W.ink.a(alpha), 0.012f, Offset(0.035f, -0.36f))
        drawArc(W.rose.a(alpha), 20f, 140f, false, Offset(-0.03f, -0.34f), Size(0.06f, 0.04f), style = Stroke(0.01f))
    }
}

/** The little bottle with its paper label. Unit = bottle height. */
fun DrawScope.drawDrinkMe(c: Offset, s: Float, alpha: Float = 1f, m: TextMeasurer? = null, rotation: Float = 0f) {
    unit(c, s, rotation) {
        val cr = androidx.compose.ui.geometry.CornerRadius(0.1f)
        drawRoundRect(Brush.verticalGradient(listOf(W.teal.a(0.25f * alpha), W.teal.a(0.85f * alpha), W.violet.a(0.85f * alpha)), -0.1f, 0.5f), Offset(-0.25f, -0.1f), Size(0.5f, 0.6f), cr)
        drawRect(W.teal.a(0.35f * alpha), Offset(-0.08f, -0.38f), Size(0.16f, 0.3f))
        drawRoundRect(W.cream.a(0.8f * alpha), Offset(-0.25f, -0.1f), Size(0.5f, 0.6f), cr, style = Stroke(0.02f))
        drawRect(W.cream.a(0.8f * alpha), Offset(-0.08f, -0.38f), Size(0.16f, 0.3f), style = Stroke(0.02f))
        drawRoundRect(Color(0xFFB07A4A).a(alpha), Offset(-0.1f, -0.52f), Size(0.2f, 0.16f), androidx.compose.ui.geometry.CornerRadius(0.03f))
        drawLine(Color.White.a(0.5f * alpha), Offset(-0.17f, -0.02f), Offset(-0.17f, 0.36f), 0.03f, StrokeCap.Round)
        // Label on a string.
        drawLine(W.cream.a(0.7f * alpha), Offset(0.05f, -0.3f), Offset(0.2f, 0.05f), 0.01f)
        rotate(-10f, Offset(0.22f, 0.15f)) {
            drawRect(W.cream.a(alpha), Offset(-0.02f, 0.05f), Size(0.5f, 0.2f))
            if (m != null) unitText(m, "DRINK ME", Offset(0.23f, 0.15f), 0.1f, s, W.ink.a(alpha))
        }
    }
}
