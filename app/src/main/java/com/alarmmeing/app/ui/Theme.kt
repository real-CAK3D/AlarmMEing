package com.alarmmeing.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.WTheme

private fun schemeFor(t: WTheme) = t.p.let { p ->
    darkColorScheme(
        primary = p.gold,
        onPrimary = lerp(p.goldDark, Color.Black, 0.6f),
        primaryContainer = lerp(p.plum, p.violet, 0.35f),
        onPrimaryContainer = p.cream,
        inversePrimary = p.goldDeep,
        secondary = p.rose,
        onSecondary = lerp(p.rose, Color.Black, 0.75f),
        secondaryContainer = lerp(p.plum, p.rose, 0.3f),
        onSecondaryContainer = p.cream,
        tertiary = p.teal,
        onTertiary = lerp(p.teal, Color.Black, 0.75f),
        tertiaryContainer = lerp(p.night, p.teal, 0.3f),
        onTertiaryContainer = p.mint,
        background = p.ink,
        onBackground = p.text,
        surface = lerp(p.night, p.plum, 0.4f),
        onSurface = p.text,
        surfaceVariant = lerp(p.plum, p.dusk, 0.5f),
        onSurfaceVariant = p.textDim,
        surfaceTint = p.gold,
        inverseSurface = p.cream,
        inverseOnSurface = p.ink,
        error = Color(0xFFFF6B8B),
        onError = Color(0xFF3D0013),
        errorContainer = Color(0xFF5C1630),
        onErrorContainer = Color(0xFFFFD9DF),
        outline = lerp(p.textDim, p.plum, 0.35f),
        outlineVariant = lerp(p.plum, p.dusk, 0.6f),
        scrim = Color(0xCC05030D),
        surfaceBright = lerp(p.plum, p.dusk, 0.8f),
        surfaceDim = p.night,
        surfaceContainerLowest = p.ink,
        surfaceContainerLow = lerp(p.ink, p.night, 0.7f),
        surfaceContainer = lerp(p.night, p.plum, 0.35f),
        surfaceContainerHigh = lerp(p.night, p.plum, 0.6f),
        surfaceContainerHighest = lerp(p.plum, p.dusk, 0.5f),
    )
}

private fun typeFor(t: WTheme): Typography {
    val base = Typography()
    val n = t.numbers
    val b = t.body
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = n, fontWeight = FontWeight.Light),
        displayMedium = base.displayMedium.copy(fontFamily = n, fontWeight = FontWeight.Light),
        displaySmall = base.displaySmall.copy(fontFamily = n, fontWeight = FontWeight.Light),
        headlineLarge = base.headlineLarge.copy(fontFamily = n),
        headlineMedium = base.headlineMedium.copy(fontFamily = n),
        headlineSmall = base.headlineSmall.copy(fontFamily = n),
        titleLarge = base.titleLarge.copy(fontFamily = b, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = b, fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.copy(fontFamily = b, fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontFamily = b),
        bodyMedium = base.bodyMedium.copy(fontFamily = b),
        bodySmall = base.bodySmall.copy(fontFamily = b),
        labelLarge = base.labelLarge.copy(fontFamily = b, fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.copy(fontFamily = b, fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontFamily = b, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun AlarmTheme(content: @Composable () -> Unit) {
    val theme = Themes.current
    val scheme = remember(theme.id) { schemeFor(theme) }
    val type = remember(theme.id) { typeFor(theme) }
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
}
