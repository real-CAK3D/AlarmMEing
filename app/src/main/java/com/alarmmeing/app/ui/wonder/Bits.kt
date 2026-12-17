package com.alarmmeing.app.ui.wonder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.model.WeekMode
import androidx.compose.material3.Text
import kotlin.math.PI
import kotlin.math.sin

fun suitFor(mode: WeekMode?): String = when (mode) {
    WeekMode.WEEK_A -> "${G.a}"
    WeekMode.WEEK_B -> "${G.b}"
    WeekMode.EVERY -> "${G.c}"
    null -> "${G.d}"
}

/** Symbol + SECTION NAME ───────── with a gold hairline. */
@Composable
fun OrnateHeader(text: String, suit: String = "${G.c}", modifier: Modifier = Modifier, trailing: String? = null) {
    Row(modifier.padding(top = 18.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(suit, color = if (G.warm(suit)) W.rose else W.lavender, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(
            text.uppercase(), fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 13.sp,
            letterSpacing = 2.sp, color = W.gold, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier.weight(1f).height(1.dp)
                .background(Brush.horizontalGradient(listOf(W.gold.a(0.7f), W.rose.a(0.3f), Color.Transparent)))
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Text(trailing, color = W.textDim, fontSize = 12.sp, fontFamily = Outfit)
        }
    }
}

@Composable
fun Tagline(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text, modifier = modifier, fontFamily = Fraunces, fontStyle = FontStyle.Italic,
        fontSize = 14.sp, lineHeight = 19.sp, color = W.lavender.a(0.85f), textAlign = align,
    )
}

/** Translucent pill button. */
@Composable
fun GlassPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    height: Dp = 44.dp,
    fontSize: Int = 15,
    accent: Color = W.gold,
) {
    Box(
        modifier
            .wonderClick(accent = accent, onClick = onClick)
            .height(height)
            .then(if (selected) Modifier.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(accent.a(0.9f), W.cream.a(0.85f), accent.a(0.9f)))) else Modifier.glass(corner = 50.dp))
            .clip(RoundedCornerShape(50))
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = fontSize.sp,
            color = if (selected) W.ink else W.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The main gold call-to-action, with a slow light sweep. */
@Composable
fun GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, height: Dp = 52.dp, fontSize: Int = 17) {
    val time = LocalWonderTime.current
    Box(
        modifier
            .wonderClick(squish = 0.93f, onClick = onClick)
            .height(height)
            .clip(RoundedCornerShape(50))
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(W.goldDeep, W.gold, W.cream, W.gold, W.goldDeep), start = Offset.Zero, end = Offset(size.width, size.height)))
                val x = ((time.value * 0.25f) % 1.6f - 0.3f) * size.width
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.a(0.55f), Color.Transparent), x - 60f, x + 60f))
            }
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = fontSize.sp, color = if (W.gold.luminance() > 0.4f) Color(0xFF1E1408) else Color.White, maxLines = 1)
    }
}

/** Clockwork "+" button: gold dial with a ring of ticking dots. */
@Composable
fun WonderFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val time = LocalWonderTime.current
    Box(modifier.size(76.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val t = time.value
            val c = center
            val r = size.minDimension / 2f
            drawCircle(Brush.radialGradient(listOf(W.gold.a(0.45f + 0.15f * sin(t * 2f)), Color.Transparent), c, r), r, c)
            val tick = (t % 60f).toInt() // one dot lights per second
            for (i in 0 until 12) {
                val a = i * (2 * PI.toFloat() / 12f) + t * 0.2f
                val on = i == tick % 12
                drawCircle((if (on) W.cream else W.gold).a(if (on) 1f else 0.55f), r * (if (on) 0.06f else 0.035f), polar(c, a, r * 0.9f))
            }
        }
        Box(
            Modifier.size(56.dp)
                .wonderClick(squish = 0.85f, onClick = onClick)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(W.cream, W.gold, W.goldDeep))),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(22.dp)) {
                val s = 2.6.dp.toPx()
                drawLine(Color(0xFF2B1600), Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), s, StrokeCap.Round)
                drawLine(Color(0xFF2B1600), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), s, StrokeCap.Round)
            }
        }
    }
}

/** M T W T F S S as pips: lit gold when the alarm rings that day. */
@Composable
fun DayPips(letters: List<Pair<String, Boolean>>, modifier: Modifier = Modifier, dim: Boolean = false) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        letters.forEach { (l, on) ->
            Text(
                l, fontFamily = Outfit, fontSize = 12.sp,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                color = if (on) W.gold.a(if (dim) 0.5f else 1f) else W.textDim.a(0.3f),
            )
        }
    }
}
