package com.alarmmeing.app.ui.wonder

import android.animation.ValueAnimator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class Burst(val at: Offset, val t0: Float, val seed: Int, val accent: Color)

/** Bursts of suits and sparkles drawn over the whole app wherever you tap. */
class SparkleState {
    val bursts = mutableStateListOf<Burst>()
    val enabled: Boolean = runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)

    fun burst(at: Offset, now: Float, accent: Color = W.gold) {
        if (!enabled) return
        bursts.removeAll { now - it.t0 > 1.5f || now < it.t0 }
        if (bursts.size > 12) bursts.removeAt(0)
        bursts += Burst(at, now, Random.nextInt(), accent)
    }
}

val LocalSparkles = staticCompositionLocalOf { SparkleState() }

private const val LIFE = 1.1f

@Composable
fun SparkleLayer(state: SparkleState, modifier: Modifier = Modifier) {
    val time = LocalWonderTime.current
    val m = rememberTextMeasurer(cacheSize = 8)
    val themeGlyphs = Themes.current.glyphs
    val glyphs = remember(m, themeGlyphs) {
        themeGlyphs.map { m.measure(AnnotatedString(it), TextStyle(fontSize = 18.sp)) }
    }
    Canvas(modifier.fillMaxSize()) {
        val t = time.value
        val dp1 = 1.dp.toPx()
        for (b in state.bursts) {
            val age = t - b.t0
            if (age < 0f || age > LIFE) continue
            val life = 1f - age / LIFE
            // Expanding gold ring.
            drawCircle(b.accent.a(0.6f * (1f - age * 2.5f)), dp1 * (8f + 70f * age), b.at, style = Stroke(dp1 * 2f * life))
            val r = Random(b.seed)
            for (i in 0 until 16) {
                val ang = i / 16f * 2f * PI.toFloat() + r.nextFloat() * 0.4f
                val speed = dp1 * (110f + r.nextFloat() * 220f)
                val p = b.at + Offset(cos(ang), sin(ang)) * speed * age + Offset(0f, dp1 * 260f * age * age)
                val kind = i % 4
                if (kind == 0) {
                    val g = glyphs[r.nextInt(4)]
                    val red = g === glyphs[0] || g === glyphs[2]
                    rotate(age * 400f * (if (i % 8 == 0) 1f else -1f), p) {
                        scale(0.6f + life * 0.6f, p) {
                            drawText(g, color = (if (red) W.rose else W.lavender).a(life), topLeft = p - Offset(g.size.width / 2f, g.size.height / 2f))
                        }
                    }
                } else if (kind == 1) {
                    val l = dp1 * 5f * life
                    drawLine(W.cream.a(life), p - Offset(l, 0f), p + Offset(l, 0f), dp1 * 1.4f, StrokeCap.Round)
                    drawLine(W.cream.a(life), p - Offset(0f, l), p + Offset(0f, l), dp1 * 1.4f, StrokeCap.Round)
                } else {
                    drawCircle((if (kind == 2) b.accent else W.teal).a(life), dp1 * 2.4f * life, p)
                }
            }
        }
    }
}

/**
 * Tap with personality: squishes on press, springs back, gives a little haptic tick and
 * throws a burst of sparkles from where you touched.
 */
fun Modifier.wonderClick(
    enabled: Boolean = true,
    squish: Float = 0.95f,
    sparkle: Boolean = true,
    accent: Color = W.gold,
    onClick: () -> Unit,
): Modifier = composed {
    val sparkles = LocalSparkles.current
    val time = LocalWonderTime.current
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val latest by rememberUpdatedState(onClick)
    val scale by animateFloatAsState(if (pressed) squish else 1f, spring(dampingRatio = 0.4f, stiffness = 650f), label = "squish")
    this
        .onGloballyPositioned { origin = it.positionInRoot() }
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .semantics {
            role = Role.Button
            onClick { if (enabled) latest(); enabled }
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = { off ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (sparkle) sparkles.burst(origin + off, time.value, accent)
                    latest()
                },
            )
        }
}
