package com.alarmmeing.app.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.alarmmeing.app.ui.wonder.Themes

/** Dark status-bar icons on light themes, light icons on dark ones. */
@Composable
fun ThemedSystemBars(activity: ComponentActivity) {
    val light = Themes.current.light
    LaunchedEffect(light) {
        val style = if (light) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT) else SystemBarStyle.dark(Color.TRANSPARENT)
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
