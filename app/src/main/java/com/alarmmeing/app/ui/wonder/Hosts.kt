package com.alarmmeing.app.ui.wonder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Who hosts the ringing screen. Quotes are Lewis Carroll's (public domain). */
enum class Host(val key: String, val title: String, val quote: String, val accent: Color) {
    RABBIT("rabbit", "White Rabbit", "“Oh dear! Oh dear! I shall be too late!”", W.cream),
    CHESHIRE("cheshire", "Cheshire Cat", "“We’re all mad here.”", W.magenta),
    HATTER("hatter", "Mad Hatter", "“It’s always tea-time.”", W.teal),
    QUEEN("queen", "Queen of Hearts", "“Off with their heads!”", W.rose),
    CATERPILLAR("caterpillar", "Caterpillar", "“Who are you?”", Color(0xFF6FA8FF)),
    ALICE("alice", "Alice", "“Curiouser and curiouser!”", W.gold);

    companion object {
        fun of(key: String?): Host = values().firstOrNull { it.key == key } ?: RABBIT
    }
}

/** Small idle portrait for pickers. */
@Composable
fun HostPortrait(host: Host, modifier: Modifier = Modifier) {
    val time = LocalWonderTime.current
    val m = rememberTextMeasurer(cacheSize = 8)
    Canvas(modifier) {
        val t = time.value
        val d = min(size.width, size.height)
        val c = center
        drawCircle(Brush.radialGradient(listOf(host.accent.a(0.28f), Color.Transparent), c, d * 0.55f), d * 0.55f, c)
        when (host) {
            Host.RABBIT -> drawRabbit(c + Offset(-d * 0.05f, d * 0.12f), d * 0.62f, t * 0.35f)
            Host.CHESHIRE -> drawCheshire(c, d * 0.72f, t)
            Host.HATTER -> {
                drawTeacup(c + Offset(d * 0.2f, d * 0.24f), d * 0.34f, t)
                drawTopHat(c + Offset(-d * 0.08f, -d * 0.05f), d * 0.62f, m = m, rotation = -10f + 4f * sin(t))
            }
            Host.QUEEN -> {
                drawPath(suitPath(c + Offset(0f, d * 0.12f), d * 0.32f, pointUp = false), W.rose)
                drawCrown(c + Offset(0f, -d * 0.2f), d * 0.55f, rotation = 4f * sin(t * 1.3f))
            }
            Host.CATERPILLAR -> drawCaterpillar(c + Offset(0f, d * 0.08f), d * 0.78f, t)
            Host.ALICE -> {
                drawDrinkMe(c + Offset(d * 0.28f, d * 0.22f), d * 0.32f, m = m, rotation = 12f)
                drawAlice(c + Offset(-d * 0.06f, d * 0.02f), d * 0.82f, t, rotation = 6f * sin(t * 0.8f))
            }
        }
    }
}

/** The big animated centrepiece of the ringing screen. */
@Composable
fun HostScene(host: Host, modifier: Modifier = Modifier) {
    val time = LocalWonderTime.current
    val m = rememberTextMeasurer(cacheSize = 8)
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val t = time.value
            val d = min(size.width, size.height)
            val c = center
            val pulse = 0.5f + 0.5f * sin(t * 4f)
            drawCircle(Brush.radialGradient(listOf(host.accent.a(0.32f + 0.18f * pulse), Color.Transparent), c, d * 0.6f), d * 0.6f, c)
            for (i in 0 until 3) {
                val f = (t * 0.6f + i / 3f) % 1f
                drawCircle(host.accent.a(0.3f * (1f - f)), d * (0.25f + 0.32f * f), c, style = Stroke(d * 0.006f))
            }
            when (host) {
                Host.RABBIT -> {
                    // Runs in place under the watch (the watch itself is drawn by the ring screen).
                    drawRabbit(c + Offset(d * 0.22f, d * 0.4f), d * 0.27f, t * 0.5f)
                }
                Host.CHESHIRE -> {
                    // Fades from the tail inwards, leaving the grin, then comes back.
                    val p = (t % 10f) / 10f
                    fun part(start: Float): Float {
                        val out = ((p - 0.45f - start) / 0.12f).coerceIn(0f, 1f)
                        val back = ((p - 0.85f + start * 0.5f) / 0.1f).coerceIn(0f, 1f)
                        return (1f - out + back).coerceIn(0f, 1f)
                    }
                    drawCheshire(c + Offset(0f, sin(t * 0.9f) * d * 0.03f), d * 0.78f, t, tail = part(0f), head = part(0.1f), eyes = part(0.2f), grin = 1f)
                }
                Host.HATTER -> {
                    for (i in 0 until 3) {
                        val a = t * 0.8f + i * 2f * PI.toFloat() / 3f
                        val p = c + Offset(cos(a) * d * 0.36f, sin(a) * d * 0.16f + d * 0.12f)
                        drawTeacup(p, d * 0.2f, t + i, rotation = sin(t * 2f + i) * 15f)
                    }
                    drawTopHat(c + Offset(0f, -d * 0.06f + sin(t * 2.2f) * d * 0.03f), d * 0.52f, m = m, rotation = sin(t * 1.4f) * 12f)
                }
                Host.QUEEN -> {
                    for (i in 0 until 14) {
                        val f = ((t * 0.35f + i / 14f) % 1f)
                        val a = i * 2.39996f
                        val p = c + Offset(cos(a) * d * 0.5f * f, sin(a) * d * 0.5f * f)
                        drawPath(suitPath(p, d * 0.04f * (0.5f + f), pointUp = false), W.rose.a(0.8f * (1f - f)))
                    }
                    val beat = 1f + 0.08f * maxOf(0f, sin(t * 6f))
                    drawPath(suitPath(c + Offset(0f, d * 0.12f), d * 0.26f * beat, pointUp = false), Brush.radialGradient(listOf(Color(0xFFFF8CC0), W.rose, Color(0xFFB0003A)), c + Offset(-d * 0.05f, d * 0.05f), d * 0.3f))
                    drawCrown(c + Offset(0f, -d * 0.2f), d * 0.46f, rotation = sin(t * 1.5f) * 5f)
                }
                Host.CATERPILLAR -> drawCaterpillar(c + Offset(0f, d * 0.1f), d * 0.8f, t)
                Host.ALICE -> {
                    for (i in 0 until 3) {
                        val a = t * 0.5f + i * 2f * PI.toFloat() / 3f
                        val p = c + Offset(cos(a) * d * 0.47f, sin(a) * d * 0.47f)
                        when (i) {
                            0 -> drawDrinkMe(p, d * 0.18f, m = m, rotation = t * 30f)
                            1 -> drawTeacup(p, d * 0.16f, t, rotation = t * -40f)
                            else -> drawCrown(p, d * 0.16f, rotation = t * 25f)
                        }
                    }
                    drawAlice(c, d * 0.6f, t, rotation = sin(t * 0.7f) * 25f)
                }
            }
        }
    }
}
