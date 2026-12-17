package com.alarmmeing.app.ui.wonder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Frosted "looking-glass" surface: translucent fill, top sheen, fine frost grain,
 * a slow iridescent border that turns with time, and an optional glow.
 */
fun Modifier.glass(
    corner: Dp = 26.dp,
    tint: Color = Color.White,
    strength: Float = 1f,
    glow: Color? = null,
): Modifier = composed {
    val time = LocalWonderTime.current
    this
        .drawWithCache {
            val r = CornerRadius(corner.toPx())
            val w = size.width
            val h = size.height
            val fill = Brush.linearGradient(
                listOf(tint.a(0.15f * strength), tint.a(0.05f * strength), tint.a(0.10f * strength)),
                start = Offset.Zero, end = Offset(w, h),
            )
            val sheen = Brush.verticalGradient(
                0f to Color.White.a(0.13f * strength), 0.4f to Color.Transparent, startY = 0f, endY = h,
            )
            val rnd = Random((w * 31 + h).toInt())
            val grain = List(((w * h) / 2600f).toInt().coerceIn(20, 500)) {
                Offset(rnd.nextFloat() * w, rnd.nextFloat() * h)
            }
            val stroke = 1.2.dp.toPx()
            val dot = 0.7.dp.toPx()
            val glowBrush = glow?.let {
                Brush.radialGradient(listOf(it.a(0.30f), Color.Transparent), center = Offset(w * 0.2f, h * 0.1f), radius = max(w, h) * 0.9f)
            }
            onDrawBehind {
                val t = time.value
                glowBrush?.let { drawRoundRect(brush = it, cornerRadius = r) }
                // A smoky base under the frost keeps text readable over busy scenes.
                drawRoundRect(W.night.a(0.42f * strength), cornerRadius = r)
                drawRoundRect(brush = fill, cornerRadius = r)
                drawRoundRect(brush = sheen, cornerRadius = r)
                drawPoints(grain, PointMode.Points, Color.White.a(0.06f), strokeWidth = dot * 2, cap = StrokeCap.Round)
                // Iridescent rim, slowly rotating.
                val ang = t * 0.35f
                val L = max(w, h) / 2f
                val c = Offset(w / 2f, h / 2f)
                val d = Offset(cos(ang) * L, sin(ang) * L)
                val rim = Brush.linearGradient(
                    listOf(Color.White.a(0.55f), W.teal.a(0.35f), Color.White.a(0.05f), W.rose.a(0.35f), W.gold.a(0.55f)),
                    start = c - d, end = c + d,
                )
                drawRoundRect(
                    brush = rim, cornerRadius = r, style = Stroke(stroke),
                    topLeft = Offset(stroke / 2, stroke / 2), size = Size(w - stroke, h - stroke),
                )
                // A little travelling glint along the top edge.
                val gx = ((t * 0.08f) % 1.4f - 0.2f) * w
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.a(0.35f), Color.Transparent),
                        startX = gx - w * 0.15f, endX = gx + w * 0.15f,
                    ),
                    cornerRadius = r, style = Stroke(stroke),
                    topLeft = Offset(stroke / 2, stroke / 2), size = Size(w - stroke, h - stroke),
                )
            }
        }
        .clip(RoundedCornerShape(corner))
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    corner: Dp = 26.dp,
    tint: Color = Color.White,
    glow: Color? = null,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .then(if (onClick != null) Modifier.wonderClick(squish = 0.97f, onClick = onClick) else Modifier)
            .glass(corner, tint, glow = glow)
            .padding(padding),
        content = content,
    )
}

@Composable
fun GlassBox(modifier: Modifier = Modifier, corner: Dp = 26.dp, tint: Color = Color.White, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.glass(corner, tint), content = content)
}

/** Paints a moving gold shimmer across whatever text/content is inside. */
fun Modifier.goldShimmer(colors: List<Color> = listOf(W.goldDeep, W.gold, W.cream, W.gold, W.goldDeep)): Modifier = composed {
    val time = LocalWonderTime.current
    this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithCache {
            onDrawWithContent {
                drawContent()
                val w = size.width
                val shift = ((time.value * 0.12f) % 1f) * w * 2f
                drawRect(
                    brush = Brush.linearGradient(colors, start = Offset(shift - w * 2f, 0f), end = Offset(shift, size.height * 0.4f), tileMode = androidx.compose.ui.graphics.TileMode.Mirror),
                    blendMode = BlendMode.SrcIn,
                )
            }
        }
}
