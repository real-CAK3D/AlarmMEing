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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/* ================================================================== Paper Cut (light) */

private val fibers = pts(101, 260)
private val paperDoodles = pts(102, 10)

private fun DrawScope.paperPlane(c: Offset, s: Float, heading: Float) {
    rotate(Math.toDegrees(heading.toDouble()).toFloat(), c) {
        val nose = Offset(c.x + s, c.y)
        val lw = Offset(c.x - s * 0.6f, c.y - s * 0.55f)
        val fold = Offset(c.x - s * 0.3f, c.y + s * 0.05f)
        val rw = Offset(c.x - s * 0.6f, c.y + s * 0.4f)
        translate(s * 0.08f, s * 0.12f) {
            drawPath(Path().apply { moveTo(nose.x, nose.y); lineTo(lw.x, lw.y); lineTo(fold.x, fold.y); lineTo(rw.x, rw.y); close() }, Color.Black.a(0.12f))
        }
        drawPath(Path().apply { moveTo(nose.x, nose.y); lineTo(lw.x, lw.y); lineTo(fold.x, fold.y); close() }, Color(0xFFFFFDF8))
        drawPath(Path().apply { moveTo(nose.x, nose.y); lineTo(fold.x, fold.y); lineTo(rw.x, rw.y); close() }, Color(0xFFE6DDCB))
        drawLine(W.cream.a(0.5f), nose, fold, s * 0.03f)
    }
}

private fun planeAt(t: Float, k: Int, w: Float, h: Float): Offset =
    Offset(w * (0.5f + 0.42f * sin(t * 0.21f + k * 2.1f)), h * (0.32f + 0.18f * sin(t * 0.37f + k * 1.3f)))

fun DrawScope.paperBackground(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF8F2E6), Color(0xFFEFE5D2))))
    fibers.forEach { p ->
        val a = Offset(p.x * w, p.y * h)
        drawLine(Color(0xFF8A7A60).a(0.07f), a, a + Offset(cos(p.ph), sin(p.ph)) * (4f + p.s * 8f) * dp1, 0.7f * dp1)
    }
    // Paper sun with zig-zag rays.
    val sun = Offset(w * 0.78f, h * 0.15f)
    val sr = d * 0.08f
    rotate(t * 6f, sun) {
        val star = Path()
        for (i in 0 until 32) {
            val r = if (i % 2 == 0) sr * 1.5f else sr * 1.15f
            val a = i / 32f * TWO_PI
            val p = sun + Offset(cos(a), sin(a)) * r
            if (i == 0) star.moveTo(p.x, p.y) else star.lineTo(p.x, p.y)
        }
        star.close()
        translate(3f * dp1, 4f * dp1) { drawPath(star, Color.Black.a(0.12f)) }
        drawPath(star, Color(0xFFF2B35B))
    }
    drawCircle(Color(0xFFF7CE7A), sr, sun)
    // Paper clouds with drop shadows.
    for (k in 0 until 3) {
        val c = Offset(wrapf(0.1f + k * 0.38f + t * 0.008f, 1.6f, 0.3f) * w, h * (0.12f + k * 0.08f))
        cloud(c + Offset(3f * dp1, 4f * dp1), d * 0.16f, Color.Black.a(0.1f))
        cloud(c, d * 0.16f, Color(0xFFFFFDF8))
    }
    // Layered paper hills, back to front.
    val layers = listOf(Color(0xFFCFE0D3), Color(0xFFE8C2A8), Color(0xFFA9C8B5), Color(0xFF8DB3A0))
    layers.forEachIndexed { i, col ->
        val base = h * (0.58f + i * 0.1f)
        translate(0f, 5f * dp1) { ridge(base, h * 0.07f, i * 1.7f + t * 0.04f, Color.Black.a(0.12f), 0.8f + i * 0.2f) }
        ridge(base, h * 0.07f, i * 1.7f + t * 0.04f, col, 0.8f + i * 0.2f)
    }
    // Paper planes with dashed flight paths.
    for (k in 0 until 2) {
        val trail = Path()
        for (j in 0..24) {
            val p = planeAt(t - j * 0.08f, k, w, h)
            if (j == 0) trail.moveTo(p.x, p.y) else trail.lineTo(p.x, p.y)
        }
        drawPath(trail, W.cream.a(0.35f), style = Stroke(1.3f * dp1, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * dp1, 6f * dp1))))
        val p0 = planeAt(t, k, w, h)
        val p1 = planeAt(t + 0.05f, k, w, h)
        paperPlane(p0, d * 0.05f, atan2(p1.y - p0.y, p1.x - p0.x))
    }
    // Pencil doodles.
    paperDoodles.forEach { p ->
        val c = Offset(p.x * w, h * (0.05f + p.y * 0.45f))
        val tw = 0.15f + 0.15f * sin(t * p.sp + p.ph)
        val r = (4f + p.s * 5f) * dp1
        drawLine(W.cream.a(tw), c - Offset(r, 0f), c + Offset(r, 0f), dp1)
        drawLine(W.cream.a(tw), c - Offset(0f, r), c + Offset(0f, r), dp1)
    }
}

fun DrawScope.paperRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    drawCircle(Color.Black.a(0.08f), d * 0.42f, c + Offset(4f * dp1, 6f * dp1))
    drawCircle(Color(0xFFFFFDF8), d * 0.42f, c)
    drawCircle(Color(0xFFF2B35B).a(0.5f), d * 0.42f, c, style = Stroke(d * 0.012f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
    val loop = Path()
    fun at(u: Float) = c + Offset(sin(u) * d * 0.28f, sin(u * 2f) * d * 0.16f)
    for (j in 0..60) { val p = at(t * 1.2f - j * 0.05f); if (j == 0) loop.moveTo(p.x, p.y) else loop.lineTo(p.x, p.y) }
    drawPath(loop, W.rose.a(0.6f), style = Stroke(2f * dp1, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * dp1, 7f * dp1)), cap = StrokeCap.Round))
    val p0 = at(t * 1.2f)
    val p1 = at(t * 1.2f + 0.05f)
    paperPlane(p0, d * 0.17f, atan2(p1.y - p0.y, p1.x - p0.x))
}

/* ================================================================== Film Noir */

fun DrawScope.noirBackground(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF080808), 0.6f to Color(0xFF141414), 1f to Color(0xFF050505))
    // City through the window.
    val r = Random(7)
    var x = 0f
    while (x < w) {
        val bw = w * (0.05f + r.nextFloat() * 0.07f)
        val bh = h * (0.1f + r.nextFloat() * 0.25f)
        drawRect(Color(0xFF1C1C1C), Offset(x, h * 0.78f - bh), Size(bw - 2f, bh + h * 0.22f))
        for (k in 0 until 6) if (r.nextFloat() > 0.6f) {
            val on = ((t * 0.3f + k + x).toInt() % 5) != 0
            if (on) drawRect(Color.White.a(0.25f), Offset(x + bw * 0.2f + (k % 2) * bw * 0.35f, h * 0.78f - bh + (k / 2) * bh * 0.25f + bh * 0.1f), Size(bw * 0.2f, bh * 0.08f))
        }
        x += bw
    }
    // Venetian-blind light sweeping as cars pass outside.
    val sweep = sin(t * 0.25f) * w * 0.15f
    for (i in 0 until 10) {
        val y = h * (0.08f + i * 0.075f)
        val band = Path().apply {
            moveTo(w * 0.15f + sweep, y); lineTo(w * 1.1f + sweep, y + h * 0.1f)
            lineTo(w * 1.1f + sweep, y + h * 0.13f); lineTo(w * 0.15f + sweep, y + h * 0.03f); close()
        }
        drawPath(band, Brush.horizontalGradient(listOf(Color.Transparent, Color.White.a(0.09f), Color.White.a(0.02f)), w * 0.15f + sweep, w * 1.1f + sweep))
    }
    // Cigarette smoke curling up.
    for (k in 0 until 3) {
        val p = Path()
        for (j in 0..30) {
            val u = j / 30f
            val px = w * (0.15f + k * 0.04f) + wiggle(u * 5f + t * 0.6f + k) * d * 0.06f * u
            val py = h * (0.98f - u * 0.6f)
            if (j == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        drawPath(p, Color.White.a(0.07f), style = Stroke((3f + k * 2f) * dp1, cap = StrokeCap.Round))
    }
    // Film grain and scratches.
    val frame = floor(t * 24f).toInt()
    val g = Random(frame)
    repeat(320) { drawCircle(Color.White.a(0.05f + g.nextFloat() * 0.05f), dp1 * 0.7f, Offset(g.nextFloat() * w, g.nextFloat() * h)) }
    if (frame % 7 < 2) drawLine(Color.White.a(0.12f), Offset(g.nextFloat() * w, 0f), Offset(g.nextFloat() * w, h), dp1)
    // Lightning flash every 13 s.
    val lf = (t % 13f)
    if (lf < 0.35f) drawRect(Color.White.a(0.25f * (1f - lf / 0.35f)))
    drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.a(0.65f)), center, maxOf(w, h) * 0.7f))
}

fun DrawScope.noirRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, m: TextMeasurer) {
    val d = dmin
    val c = center
    val flick = 0.85f + 0.15f * sin(t * 40f)
    val fw = d * 0.86f
    val fh = d * 0.72f
    drawRect(Color(0xFF2A2A2A), Offset(c.x - fw / 2, c.y - fh / 2), Size(fw, fh))
    drawRect(Brush.radialGradient(listOf(Color(0xFFE6E6E6).a(flick), Color(0xFF8C8C8C)), c, fw * 0.7f), Offset(c.x - fw / 2 + d * 0.06f, c.y - fh / 2), Size(fw - d * 0.12f, fh))
    for (side in listOf(-1f, 1f)) for (i in 0 until 6) {
        drawRoundRect(Color(0xFF0A0A0A), Offset(c.x + side * (fw / 2 - d * 0.035f) - d * 0.015f, c.y - fh / 2 + d * 0.03f + i * fh / 6f), Size(d * 0.03f, d * 0.05f), CornerRadius(d * 0.006f))
    }
    val rr = d * 0.27f
    drawCircle(Color(0xFF1A1A1A), rr, c, style = Stroke(d * 0.012f))
    drawCircle(Color(0xFF1A1A1A), rr * 0.82f, c, style = Stroke(d * 0.006f))
    val frac = t % 1f
    drawArc(Color(0xFF3A3A3A).a(0.5f), -90f, 360f * frac, true, c - Offset(rr, rr), Size(rr * 2, rr * 2))
    drawLine(Color(0xFF1A1A1A), Offset(c.x - fw / 2 + d * 0.06f, c.y), Offset(c.x + fw / 2 - d * 0.06f, c.y), d * 0.006f)
    drawLine(Color(0xFF1A1A1A), Offset(c.x, c.y - fh / 2), Offset(c.x, c.y + fh / 2), d * 0.006f)
    val n = 5 - (floor(t) % 5).toInt()
    label(m, "$n", c, d * 0.3f, Color(0xFF111111), Cinzel)
}

/* ================================================================== Coffee Break (light) */

private val motes = pts(111, 36)

private fun DrawScope.leaf(c: Offset, s: Float, rot: Float, col: Color) {
    rotate(rot, c) { drawPath(suitPath(c, s, pointUp = false), col) }
    rotate(rot, c) { drawLine(Color.White.a(0.25f), c + Offset(0f, -s * 0.3f), c + Offset(0f, s * 0.5f), s * 0.06f) }
}

private fun DrawScope.mug(c: Offset, s: Float, fill: Float, t: Float, steam: Boolean) {
    if (steam) for (k in 0..2) {
        val p = Path()
        for (j in 0..18) {
            val u = j / 18f
            val px = c.x + (k - 1) * s * 0.18f + sin(u * 7f + t * 2.5f + k) * s * 0.06f
            val py = c.y - s * 0.55f - u * s * 0.7f
            if (j == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        drawPath(p, W.cream.a(0.25f), style = Stroke(s * 0.04f, cap = StrokeCap.Round))
    }
    drawArc(Color(0xFFD9775B), -70f, 140f, false, Offset(c.x + s * 0.32f, c.y - s * 0.25f), Size(s * 0.36f, s * 0.42f), style = Stroke(s * 0.08f))
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFE88A6B), Color(0xFFD9775B), Color(0xFFB85C44)), c.x - s * 0.42f, c.x + s * 0.42f), Offset(c.x - s * 0.42f, c.y - s * 0.5f), Size(s * 0.84f, s), CornerRadius(s * 0.12f))
    ov(Color(0xFF6B3A1C), c.x, c.y - s * 0.5f + s * 0.06f + (1f - fill) * s * 0.4f, s * 0.74f, s * 0.14f)
    drawPath(suitPath(c + Offset(0f, s * 0.05f), s * 0.14f, pointUp = false), Color(0xFFFFF2E6).a(0.85f))
}

fun DrawScope.coffeeBackground(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF8EEE2), Color(0xFFEFDCC6))))
    var y = 0f
    var row = 0
    while (y < h) {
        var x = if (row % 2 == 0) 0f else 12f * dp1
        while (x < w) { drawCircle(Color(0xFFB98A62).a(0.08f), 1.6f * dp1, Offset(x, y)); x += 24f * dp1 }
        y += 20f * dp1; row++
    }
    // Window with soft daylight.
    val win = Offset(w * 0.06f, h * 0.06f)
    val ws = Size(w * 0.4f, h * 0.24f)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFBFE3F2), Color(0xFFF5F1D8)), win.y, win.y + ws.height), win, ws, CornerRadius(12f * dp1))
    cloud(win + Offset(ws.width * (0.3f + 0.05f * sin(t * 0.2f)), ws.height * 0.4f), ws.width * 0.25f, Color.White.a(0.9f))
    drawRoundRect(Color(0xFFF3E2CC), win, ws, CornerRadius(12f * dp1), style = Stroke(8f * dp1))
    drawLine(Color(0xFFF3E2CC), Offset(win.x + ws.width / 2, win.y), Offset(win.x + ws.width / 2, win.y + ws.height), 6f * dp1)
    drawLine(Color(0xFFF3E2CC), Offset(win.x, win.y + ws.height / 2), Offset(win.x + ws.width, win.y + ws.height / 2), 6f * dp1)
    // Sunbeams.
    for (i in 0 until 4) {
        val x0 = win.x + ws.width * (0.1f + i * 0.25f)
        val beam = Path().apply { moveTo(x0, win.y + ws.height); lineTo(x0 + ws.width * 0.15f, win.y + ws.height); lineTo(x0 + w * 0.55f, h); lineTo(x0 + w * 0.35f, h); close() }
        drawPath(beam, Brush.verticalGradient(listOf(Color(0xFFFFF6D8).a(0.35f + 0.1f * sin(t * 0.5f + i)), Color.Transparent), win.y + ws.height, h))
    }
    motes.forEach { p ->
        val c = Offset((p.x + sin(t * 0.1f * p.sp + p.ph) * 0.03f) * w, wrapf(p.y - t * 0.004f * p.sp) * h)
        drawCircle(Color(0xFFFFE9B8).a(0.35f + 0.3f * sin(t * p.sp + p.ph)), (1f + p.s * 1.5f) * dp1, c)
    }
    // Trailing plant from the top right.
    val top = Offset(w * 0.86f, 0f)
    val vine = Path()
    val leaves = mutableListOf<Offset>()
    for (j in 0..30) {
        val u = j / 30f
        val p = top + Offset(sin(u * 5f + t * 0.5f) * d * 0.05f * u - u * w * 0.05f, u * h * 0.42f)
        if (j == 0) vine.moveTo(p.x, p.y) else vine.lineTo(p.x, p.y)
        if (j % 4 == 2) leaves += p
    }
    drawPath(vine, Color(0xFF4E7A58), style = Stroke(2f * dp1))
    leaves.forEachIndexed { i, p -> leaf(p + Offset(if (i % 2 == 0) -d * 0.03f else d * 0.03f, 0f), d * 0.035f, (if (i % 2 == 0) 40f else -40f) + sin(t + i) * 8f, if (i % 3 == 0) Color(0xFF7FB07A) else Color(0xFF5E8C6A)) }
    // Mug on a little shelf.
    drawRoundRect(Color(0xFFC89F7C), Offset(w * 0.55f, h * 0.93f), Size(w * 0.5f, h * 0.02f), CornerRadius(4f * dp1))
    mug(Offset(w * 0.78f, h * 0.88f), d * 0.11f, 0.9f, t, true)
}

fun DrawScope.coffeeRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center + Offset(0f, d * 0.1f)
    val cyc = (t % 6f) / 6f
    val fill = smooth01(cyc * 1.3f)
    if (cyc < 0.75f) {
        val p = Path()
        for (j in 0..20) {
            val u = j / 20f
            val px = c.x + sin(u * 9f + t * 8f) * d * 0.006f
            val py = c.y - d * 0.5f + u * d * 0.32f
            if (j == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        drawPath(p, Color(0xFF6B3A1C), style = Stroke(d * 0.025f, cap = StrokeCap.Round))
    }
    mug(c, d * 0.38f, fill, t, true)
    for (i in 0 until 5) {
        val f = ((t * 0.3f + i / 5f) % 1f)
        drawPath(suitPath(c + Offset(sin(i * 2.3f + t) * d * 0.15f, -d * 0.3f - f * d * 0.35f), d * 0.03f, pointUp = false), W.rose.a(0.8f * (1f - f)))
    }
}

/* ================================================================== Black Gold (luxury) */

private val veins: List<List<Offset>> by lazy {
    val r = Random(121)
    List(7) {
        var p = Offset(r.nextFloat(), r.nextFloat())
        var a = r.nextFloat() * TWO_PI
        List(40) {
            a += (r.nextFloat() - 0.5f) * 0.9f
            p += Offset(cos(a), sin(a)) * 0.025f
            p
        }
    }
}
private val goldDust = pts(122, 60)

private fun DrawScope.glint(c: Offset, r: Float, col: Color) {
    drawPath(diamondPath(c, r * 0.18f, r), col)
    drawPath(diamondPath(c, r, r * 0.18f), col)
}

fun DrawScope.luxBackground(t: Float, vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val w = size.width
    val h = size.height
    val d = dmin
    vSky(0f to Color(0xFF0B0907), 0.5f to Color(0xFF15110C), 1f to Color(0xFF080605))
    // Marble veins with glints travelling along them.
    veins.forEachIndexed { i, v ->
        val p = Path()
        v.forEachIndexed { j, o -> if (j == 0) p.moveTo(o.x * w, o.y * h) else p.lineTo(o.x * w, o.y * h) }
        drawPath(p, W.gold.a(0.16f), style = Stroke(1.2f * dp1))
        drawPath(p, W.cream.a(0.6f), style = Stroke(1.6f * dp1, pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f * dp1, 420f * dp1), -t * 60f * dp1 * (1f + vortex) - i * 90f)))
    }
    // Art-deco sunburst rising from the bottom.
    val base = Offset(w / 2, h * 1.04f)
    for (i in -18..18) {
        val a = Math.toRadians((-90 + i * 5).toDouble()).toFloat()
        drawLine(W.gold.a(0.07f), base, base + Offset(cos(a), sin(a)) * h * 0.55f, dp1)
    }
    for (k in 1..4) drawArc(W.gold.a(0.12f), 180f, 180f, false, base - Offset(d * 0.15f * k, d * 0.15f * k), Size(d * 0.3f * k, d * 0.3f * k), style = Stroke(1.2f * dp1))
    // Gilded frame with deco corners.
    val inset = 12f * dp1
    drawRect(W.gold.a(0.35f), Offset(inset, inset), Size(w - inset * 2, h - inset * 2), style = Stroke(dp1))
    for ((cx, cy, st) in listOf(Triple(inset, inset, 0f), Triple(w - inset, inset, 90f), Triple(w - inset, h - inset, 180f), Triple(inset, h - inset, 270f))) {
        for (k in 1..3) drawArc(W.gold.a(0.4f), st, 90f, false, Offset(cx - k * 10f * dp1, cy - k * 10f * dp1), Size(k * 20f * dp1, k * 20f * dp1), style = Stroke(dp1))
    }
    goldDust.forEach { p ->
        val c = Offset((p.x + sin(t * 0.1f * p.sp + p.ph) * 0.02f) * w, wrapf(p.y - t * 0.006f * p.sp) * h)
        val tw = ((sin(t * 2f * p.sp + p.ph) + 1f) / 2f).pow(4)
        drawCircle(W.gold.a(0.3f + 0.6f * tw), (0.8f + p.s) * dp1, c)
        if (p.k % 6 == 0 && tw > 0.4f) glint(c, 7f * dp1 * tw, W.cream.a(tw))
    }
}

fun DrawScope.luxRing(t: Float, @Suppress("UNUSED_PARAMETER") vortex: Float, @Suppress("UNUSED_PARAMETER") m: TextMeasurer) {
    val d = dmin
    val c = center
    rotate(t * 12f, c) {
        for (i in 0 until 12) rotate(i * 30f, c) {
            drawPath(Path().apply { moveTo(c.x, c.y); lineTo(c.x - d * 0.04f, c.y - d * 0.5f); lineTo(c.x + d * 0.04f, c.y - d * 0.5f); close() }, Brush.verticalGradient(listOf(W.gold.a(0f), W.gold.a(0.18f)), c.y - d * 0.5f, c.y))
        }
    }
    glowAt(c, d * 0.45f, W.cream, 0.25f)
    // A brilliant-cut diamond; facets catch the light in turn.
    val gw = d * 0.56f
    val top = c.y - d * 0.12f
    val girdle = c.y - d * 0.02f
    val culet = Offset(c.x, c.y + d * 0.3f)
    val n = 8
    for (i in 0 until n) {
        val x0 = c.x - gw / 2 + i * gw / n
        val x1 = x0 + gw / n
        val tx0 = c.x - gw * 0.28f + i * gw * 0.56f / n
        val tx1 = tx0 + gw * 0.56f / n
        val shine = 0.5f + 0.5f * sin(t * 2.2f + i * 0.9f)
        val crown = Path().apply { moveTo(tx0, top); lineTo(tx1, top); lineTo(x1, girdle); lineTo(x0, girdle); close() }
        drawPath(crown, Color(0xFFDDEBFF).a(0.45f + 0.5f * shine))
        drawPath(crown, Color.White.a(0.6f), style = Stroke(dp1))
        val pav = Path().apply { moveTo(x0, girdle); lineTo(x1, girdle); lineTo(culet.x, culet.y); close() }
        drawPath(pav, Color(0xFFB8CCF0).a(0.35f + 0.55f * (1f - shine)))
        drawPath(pav, Color.White.a(0.5f), style = Stroke(dp1))
    }
    for (i in 0 until 5) {
        val a = t * 0.7f + i * 1.3f
        val p = c + Offset(cos(a) * d * 0.2f, sin(a * 1.3f) * d * 0.12f - d * 0.04f)
        glint(p, d * 0.04f * (0.5f + 0.5f * sin(t * 3f + i)), Color.White.a(0.9f))
    }
}
