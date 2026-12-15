package com.alarmmeing.app.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Light = lightColorScheme(
    primary = Color(0xFF3346A8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFFB4561A),
    secondaryContainer = Color(0xFFFFDBC9),
    onSecondaryContainer = Color(0xFF341000),
    background = Color(0xFFFBF8FF),
    surface = Color(0xFFFBF8FF),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFB9C3FF),
    onPrimary = Color(0xFF0A1F8A),
    primaryContainer = Color(0xFF2A3A95),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFFFB68D),
    secondaryContainer = Color(0xFF6E3200),
    onSecondaryContainer = Color(0xFFFFDBC9),
    background = Color(0xFF121530),
    surface = Color(0xFF121530),
)

@Composable
fun AlarmTheme(dynamic: Boolean = true, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    val scheme = when {
        dynamic && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
