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
object W {
    val ink = Color(0xFF0A0718)
    val night = Color(0xFF140C2E)
    val plum = Color(0xFF2A1252)
    val dusk = Color(0xFF3B1863)
    val deepTeal = Color(0xFF0C2433)
    val teal = Color(0xFF2EE6C9)
    val mint = Color(0xFF8CFFE0)
    val rose = Color(0xFFFF5FA8)
    val magenta = Color(0xFFD94BFF)
    val violet = Color(0xFF7B5CFF)
    val lavender = Color(0xFFCBB8FF)
    val gold = Color(0xFFFFC76B)
    val goldDeep = Color(0xFFC8892E)
    val goldDark = Color(0xFF8A5A12)
    val cream = Color(0xFFFFF4DE)
    val text = Color(0xFFF5EFFF)
    val textDim = Color(0xFFBDB2DE)
}

val Cinzel = FontFamily(
    Font(R.font.cinzel_decorative_regular, FontWeight.Normal),
    Font(R.font.cinzel_decorative_bold, FontWeight.Bold),
)

val Fraunces = FontFamily(
    Font(R.font.fraunces_light, FontWeight.Light),
    Font(R.font.fraunces_regular, FontWeight.Normal),
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
    Font(R.font.fraunces_italic, FontWeight.Normal, FontStyle.Italic),
)

val Outfit = FontFamily(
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
    fun today(): String = all[LocalDate.now().dayOfYear % all.size]
}
