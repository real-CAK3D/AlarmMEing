package com.alarmmeing.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.ui.wonder.LocalWonderTime
import com.alarmmeing.app.ui.wonder.Host
import com.alarmmeing.app.ui.wonder.HostPortrait
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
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
        maxPercentDifference = 100.0,
    )

    private val data: AppData by lazy {
        val f = listOf(File("../presets/example-schedule.json"), File("presets/example-schedule.json")).first { it.exists() }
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

    @Test fun alarms() = paparazzi.snapshot { Frame(t = 12f) { AlarmsScreen(data, {}, {}) } }

    @Test fun homeEmpty() = paparazzi.snapshot { Frame(t = 5f) { HomeScreen(AppData(), {}, {}, {}) } }

    @Test fun editAlarm() = paparazzi.snapshot { Frame(t = 40f) { EditAlarmScreen(data, data.alarms[3].id) {} } }

    @Test fun upcoming() = paparazzi.snapshot { Frame(t = 9f) { UpcomingScreen(data) {} } }

    @Test fun ringing() = paparazzi.snapshot {
        Frame(t = 3.2f, vortex = 1f) {
            RingScreen("Wake Up / Breakfast", System.currentTimeMillis(), 9, false, {}, {})
        }
    }

    private fun ring(host: Host, t: Float) = paparazzi.snapshot {
        Frame(t = t, vortex = 1f) { RingScreen("School run", System.currentTimeMillis(), 9, false, {}, {}, hostKey = host.key) }
    }

    @Test fun ringCheshire() = ring(Host.CHESHIRE, 2f)
    @Test fun ringHatter() = ring(Host.HATTER, 2f)
    @Test fun ringQueen() = ring(Host.QUEEN, 2f)
    @Test fun ringCaterpillar() = ring(Host.CATERPILLAR, 2f)
    @Test fun ringAlice() = ring(Host.ALICE, 2f)

    /** All six characters large, for checking the drawings. */
    @Test fun cast() = paparazzi.snapshot {
        Frame(t = 1.3f) {
            Column(Modifier.fillMaxSize().padding(top = 24.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                Host.values().toList().chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { h -> HostPortrait(h, Modifier.size(170.dp)) }
                    }
                }
            }
        }
    }
}
