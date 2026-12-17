package com.alarmmeing.app.ui.wonder

import android.animation.ValueAnimator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.alarmmeing.app.R
import java.time.LocalDate

/** The Wonderland-at-dusk palette. */
/** The current theme's palette. Names come from the first (Wonderland) theme. */
object W {
    private val p get() = Themes.current.p
    val ink get() = p.ink
    val night get() = p.night
    val plum get() = p.plum
    val dusk get() = p.dusk
    val deepTeal get() = p.deepTeal
    val teal get() = p.teal
    val mint get() = p.mint
    val rose get() = p.rose
    val magenta get() = p.magenta
    val violet get() = p.violet
    val lavender get() = p.lavender
    val gold get() = p.gold
    val goldDeep get() = p.goldDeep
    val goldDark get() = p.goldDark
    val cream get() = p.cream
    val text get() = p.text
    val textDim get() = p.textDim
}

/** The current theme's four symbols (Wonderland: ♥ ♠ ♦ ♣). */
object G {
    val a get() = Themes.current.glyphs[0]
    val b get() = Themes.current.glyphs[1]
    val c get() = Themes.current.glyphs[2]
    val d get() = Themes.current.glyphs[3]
    /** First and third symbols use the warm accent, the others the cool one. */
    fun warm(glyph: String) = glyph == a || glyph == c
}

/** Fonts of the current theme: display (titles), numbers (times), body. */
val Cinzel: FontFamily get() = Themes.current.display
val Fraunces: FontFamily get() = Themes.current.numbers
val Outfit: FontFamily get() = Themes.current.body

val WonderDisplay = FontFamily(
    Font(R.font.cinzel_decorative_regular, FontWeight.Normal),
    Font(R.font.cinzel_decorative_bold, FontWeight.Bold),
)

val WonderNumbers = FontFamily(
    Font(R.font.fraunces_light, FontWeight.Light),
    Font(R.font.fraunces_regular, FontWeight.Normal),
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
    Font(R.font.fraunces_italic, FontWeight.Normal, FontStyle.Italic),
)

val WonderBody = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
)

/** Seconds since the screen appeared; drives every animation in the draw phase only. */
val LocalWonderTime = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

@Composable
fun ProvideWonderTime(content: @Composable () -> Unit) {
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        // Respect "Remove animations" in the phone's accessibility settings.
        if (!ValueAnimator.areAnimatorsEnabled()) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) withFrameNanos { t.floatValue = (it - start) / 1_000_000_000f }
    }
    CompositionLocalProvider(LocalWonderTime provides t, content = content)
}

fun Float.a(): Float = this.coerceIn(0f, 1f)
fun Color.a(alpha: Float): Color = copy(alpha = alpha.coerceIn(0f, 1f))

/** Lines from Lewis Carroll's books (1865 / 1871, public domain). */
object Quotes {
    val all = listOf(
        "“If you knew Time as well as I do, you wouldn’t talk about wasting it.”",
        "“Why, sometimes I’ve believed as many as six impossible things before breakfast.”",
        "“It’s always six o’clock now.”",
        "“Begin at the beginning, and go on till you come to the end: then stop.”",
        "“It takes all the running you can do, to keep in the same place.”",
        "“Oh dear! Oh dear! I shall be too late!”",
        "“I can’t go back to yesterday, because I was a different person then.”",
        "“Curiouser and curiouser!”",
    )
    val late = "“Oh dear! Oh dear! I shall be too late!”"
    fun today(): String {
        val q = if (Themes.current.id == "wonderland") all else Themes.current.quotes
        return q[LocalDate.now().dayOfYear % q.size]
    }
}
