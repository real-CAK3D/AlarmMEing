package com.alarmmeing.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.alarmmeing.app.ui.wonder.Fraunces
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.W

private val Wonderland = darkColorScheme(
    primary = W.gold,
    onPrimary = Color(0xFF2B1600),
    primaryContainer = Color(0xFF4A2E6E),
    onPrimaryContainer = W.cream,
    inversePrimary = W.goldDeep,
    secondary = W.rose,
    onSecondary = Color(0xFF3D0020),
    secondaryContainer = Color(0xFF5A1E4A),
    onSecondaryContainer = Color(0xFFFFD9EA),
    tertiary = W.teal,
    onTertiary = Color(0xFF00382F),
    tertiaryContainer = Color(0xFF0F4A44),
    onTertiaryContainer = W.mint,
    background = W.ink,
    onBackground = W.text,
    surface = Color(0xFF1A1236),
    onSurface = W.text,
    surfaceVariant = Color(0xFF2C2152),
    onSurfaceVariant = W.textDim,
    surfaceTint = W.gold,
    inverseSurface = W.cream,
    inverseOnSurface = W.ink,
    error = Color(0xFFFF6B8B),
    onError = Color(0xFF3D0013),
    errorContainer = Color(0xFF5C1630),
    onErrorContainer = Color(0xFFFFD9DF),
    outline = Color(0xFF7A6AB0),
    outlineVariant = Color(0xFF3E3266),
    scrim = Color(0xCC05030D),
    surfaceBright = Color(0xFF3A2C66),
    surfaceDim = Color(0xFF120B26),
    surfaceContainerLowest = Color(0xFF0E0920),
    surfaceContainerLow = Color(0xFF181030),
    surfaceContainer = Color(0xFF1E1540),
    surfaceContainerHigh = Color(0xFF261A4C),
    surfaceContainerHighest = Color(0xFF30225C),
)

private val base = Typography()
private val WonderType = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Fraunces, fontWeight = FontWeight.Light),
    displayMedium = base.displayMedium.copy(fontFamily = Fraunces, fontWeight = FontWeight.Light),
    displaySmall = base.displaySmall.copy(fontFamily = Fraunces, fontWeight = FontWeight.Light),
    headlineLarge = base.headlineLarge.copy(fontFamily = Fraunces, fontWeight = FontWeight.Normal),
    headlineMedium = base.headlineMedium.copy(fontFamily = Fraunces, fontWeight = FontWeight.Normal),
    headlineSmall = base.headlineSmall.copy(fontFamily = Fraunces, fontWeight = FontWeight.Normal),
    titleLarge = base.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    bodyLarge = base.bodyLarge.copy(fontFamily = Outfit),
    bodyMedium = base.bodyMedium.copy(fontFamily = Outfit),
    bodySmall = base.bodySmall.copy(fontFamily = Outfit),
    labelLarge = base.labelLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    labelMedium = base.labelMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    labelSmall = base.labelSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
)

@Composable
fun AlarmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Wonderland, typography = WonderType, content = content)
}
