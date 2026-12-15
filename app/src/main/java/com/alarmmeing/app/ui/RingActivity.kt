package com.alarmmeing.app.ui

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.alarm.AlarmActions
import com.alarmmeing.app.alarm.AlarmService
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import kotlinx.coroutines.delay

/** Full-screen ringing screen, shown over the lock screen. */
class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            val ringing by AlarmService.state.collectAsState()
            LaunchedEffect(ringing) {
                if (ringing == null) {
                    delay(1500)
                    if (AlarmService.state.value == null) finish()
                }
            }
            ringing?.let { r ->
                RingScreen(
                    label = r.label,
                    snoozeMinutes = r.snoozeMinutes,
                    h24 = h24,
                    onSnooze = { AlarmActions.snooze(this, r.label, r.soundUri, r.vibrate, r.snoozeMinutes); finish() },
                    onDismiss = { AlarmActions.dismiss(this); finish() },
                )
            }
        }
    }
}

@Composable
private fun RingScreen(label: String, snoozeMinutes: Int, h24: Boolean, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF121530), Color(0xFF3346A8), Color(0xFFE07A35))))
            .safeDrawingPadding()
            .padding(24.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AlarmMEing", color = Color(0xFFFFC46B), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 32.dp))
                Text(Fmt.time(now, h24), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light)
                Text(label, color = Color.White, fontSize = 26.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedButton(
                    onClick = onSnooze,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                ) { Text("Snooze $snoozeMinutes min", fontSize = 20.sp) }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF121530)),
                    modifier = Modifier.fillMaxWidth().height(72.dp),
                ) { Text("Dismiss", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
