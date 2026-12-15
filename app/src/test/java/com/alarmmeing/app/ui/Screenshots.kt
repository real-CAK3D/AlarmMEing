package com.alarmmeing.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import app.cash.paparazzi.detectEnvironment
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.ui.wonder.LocalWonderTime
import com.alarmmeing.app.ui.wonder.WonderBackground
import org.json.JSONObject
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Renders key screens to PNG on CI (no phone needed) so the design can be checked. */
class Screenshots {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6.copy(softButtons = false),
        theme = "android:Theme.Material.NoActionBar",
        environment = detectEnvironment().run {
            copy(compileSdkVersion = 34, platformDir = platformDir.replace("35", "34"))
        },
        maxPercentDifference = 100.0,
    )

    private val data: AppData by lazy {
        val f = listOf(File("../presets/my-schedule.json"), File("presets/my-schedule.json")).first { it.exists() }
        AppData.fromJson(JSONObject(f.readText()))
    }

    @Composable
    private fun Frame(t: Float = 17.3f, vortex: Float = 0f, content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalWonderTime provides mutableFloatStateOf(t)) {
            AlarmTheme {
                Box(Modifier.fillMaxSize()) {
                    WonderBackground(vortex = vortex)
                    content()
                }
            }
        }
    }

    @Test fun home() = paparazzi.snapshot { Frame { HomeScreen(data, {}, {}, {}) } }

    @Test fun homeEmpty() = paparazzi.snapshot { Frame(t = 5f) { HomeScreen(AppData(), {}, {}, {}) } }

    @Test fun editAlarm() = paparazzi.snapshot { Frame(t = 40f) { EditAlarmScreen(data, data.alarms[15].id) {} } }

    @Test fun upcoming() = paparazzi.snapshot { Frame(t = 9f) { UpcomingScreen(data) {} } }

    @Test fun settings() = paparazzi.snapshot { Frame(t = 31f) { SettingsScreen(data) {} } }

    @Test fun ringing() = paparazzi.snapshot {
        Frame(t = 3.2f, vortex = 1f) {
            RingScreen("Wake Up Zayne / Breakfast", System.currentTimeMillis(), 9, false, {}, {})
        }
    }
}
