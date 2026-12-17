package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.Themes
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.alarm.AlarmActions
import com.alarmmeing.app.alarm.AlarmService
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.ui.wonder.Cinzel
import com.alarmmeing.app.ui.wonder.Fraunces
import com.alarmmeing.app.ui.wonder.GlassPill
import com.alarmmeing.app.ui.wonder.Host
import com.alarmmeing.app.ui.wonder.HostScene
import com.alarmmeing.app.ui.wonder.ThemeRingScene
import com.alarmmeing.app.ui.wonder.GoldButton
import com.alarmmeing.app.ui.wonder.LocalWonderTime
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.PocketWatch
import com.alarmmeing.app.ui.wonder.ProvideWonderTime
import com.alarmmeing.app.ui.wonder.Quotes
import com.alarmmeing.app.ui.wonder.Tagline
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.WonderBackground
import com.alarmmeing.app.ui.wonder.a
import com.alarmmeing.app.ui.wonder.goldShimmer
import kotlinx.coroutines.delay
import kotlin.math.sin

/** Full-screen ringing screen, shown over the lock screen. */
class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val h24 = Store.load(this).settings.use24h

        setContent {
            ThemedSystemBars(this)
            AlarmTheme {
                ProvideWonderTime {
                    val ringing by AlarmService.state.collectAsState()
                    LaunchedEffect(ringing) {
                        if (ringing == null) {
                            delay(1500)
                            if (AlarmService.state.value == null) finish()
                        }
                    }
                    Box(Modifier.fillMaxSize()) {
                        WonderBackground(vortex = 1f)
                        ringing?.let { r ->
                            RingScreen(
                                label = r.label,
                                atMillis = r.atMillis,
                                snoozeMinutes = r.snoozeMinutes,
                                h24 = h24,
                                onSnooze = { AlarmActions.snooze(this@RingActivity, r.label, r.soundUri, r.vibrate, r.snoozeMinutes, r.host); finish() },
                                onDismiss = { AlarmActions.dismiss(this@RingActivity); finish() },
                                hostKey = r.host,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RingScreen(
    label: String,
    atMillis: Long,
    snoozeMinutes: Int,
    h24: Boolean,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
    hostKey: String = com.alarmmeing.app.model.DEFAULT_HOST,
) {
    val time = LocalWonderTime.current
    val host = Host.of(hostKey)
    val theme = Themes.current
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "AlarmMEing", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                color = W.gold, modifier = Modifier.goldShimmer(),
            )
            Spacer(Modifier.height(4.dp))
            Tagline(if (theme.id == "wonderland") host.quote else theme.ringQuote, align = TextAlign.Center)
        }

        if (theme.id != "wonderland") {
            ThemeRingScene(theme, Modifier.size(320.dp))
        } else if (host != Host.RABBIT) {
            HostScene(host, Modifier.size(320.dp))
        } else Box(Modifier.size(320.dp), contentAlignment = Alignment.TopCenter) {
        // The swinging pocket watch on its chain, with a pulsing halo.
        Box(
            Modifier
                .size(300.dp)
                .graphicsLayer {
                    rotationZ = sin(time.value * 2.1f) * 11f
                    transformOrigin = TransformOrigin(0.5f, 0f)
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val t = time.value
                val c = Offset(size.width / 2, size.height * 0.62f)
                val pulse = 0.5f + 0.5f * sin(t * 4f)
                drawCircle(
                    Brush.radialGradient(listOf(W.gold.a(0.35f + 0.25f * pulse), W.rose.a(0.12f), Color.Transparent), c, size.width * 0.55f),
                    size.width * 0.55f, c,
                )
                for (i in 0 until 3) {
                    val f = ((t * 0.6f + i / 3f) % 1f)
                    drawCircle(W.cream.a(0.35f * (1f - f)), size.width * (0.3f + 0.3f * f), c, style = Stroke(2.dp.toPx()))
                }
                // Chain links from the top to the watch's bow.
                val top = Offset(size.width / 2, 0f)
                val end = Offset(size.width / 2, size.height * 0.62f - size.width * 0.37f)
                val links = 9
                for (i in 0 until links) {
                    val p = top + (end - top) * (i / links.toFloat())
                    val w = 6.dp.toPx()
                    val hh = (end.y - top.y) / links * 0.9f
                    drawOval(
                        if (i % 2 == 0) W.gold else W.goldDeep,
                        topLeft = Offset(p.x - (if (i % 2 == 0) w / 2 else w / 4), p.y),
                        size = androidx.compose.ui.geometry.Size(if (i % 2 == 0) w else w / 2, hh),
                        style = Stroke(1.8.dp.toPx()),
                    )
                }
            }
            PocketWatch(Modifier.size(230.dp).padding(bottom = 4.dp), live = true)
        }
        // The White Rabbit dashes past in front of his watch.
        HostScene(Host.RABBIT, Modifier.fillMaxSize())
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                Fmt.time(atMillis, h24), fontFamily = Fraunces, fontWeight = FontWeight.Light,
                fontSize = 64.sp, color = W.text,
            )
            Text(
                label, fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 28.sp,
                color = W.cream, textAlign = TextAlign.Center, lineHeight = 34.sp,
            )
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassPill("Snooze $snoozeMinutes min", onSnooze, modifier = Modifier.fillMaxWidth(), height = 62.dp, fontSize = 18)
            GoldButton(theme.copy.dismiss, onDismiss, modifier = Modifier.fillMaxWidth(), height = 72.dp, fontSize = 21)
        }
    }
}
