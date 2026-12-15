package com.alarmmeing.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import com.alarmmeing.app.ui.wonder.GlassCard
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.Fraunces
import com.alarmmeing.app.ui.wonder.Cinzel
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Kind
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.AppData
import java.time.LocalDate

/** Two-week look-ahead, so you can check the rotation is doing what you expect. */
@Composable
fun UpcomingScreen(data: AppData, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    val days = 13
    val occ = remember(data) {
        runCatching { Planner.upcoming(ctx, data, System.currentTimeMillis(), days) }.getOrDefault(emptyList())
    }
    val byDate = occ.groupBy { Planner.dateOf(it.atMillis) }
    val today = LocalDate.now()

    WScaffold(topBar = { BackTopBar("Next two weeks", onBack) }) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding(), bottom = pad.calculateBottomPadding() + 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (i in 0..days) {
                val d = today.plusDays(i.toLong())
                val list = byDate[d].orEmpty()
                item(key = d.toString()) {
                    GlassCard(Modifier.fillMaxWidth(), padding = 16.dp, glow = if (i == 0) W.gold else null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val week = if (s.rotationEnabled) " · ${Rotation.weekName(d, s)}" else ""
                            Text(
                                (if (i == 0) "Today" else Fmt.shortDate(d)) + week,
                                fontFamily = Cinzel,
                                color = W.gold,
                                fontWeight = FontWeight.Bold,
                            )
                            when {
                                d in s.skipDates -> Text("Skip day: no alarms", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                list.isEmpty() -> Text(if (i == 0) "Nothing left today" else "No alarms", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> list.forEach { o ->
                                    Row {
                                        Text(Fmt.time(o.atMillis, s.use24h), modifier = Modifier.width(92.dp), fontFamily = Fraunces, color = W.cream)
                                        Text(
                                            o.label + when (o.kind) {
                                                Kind.CALENDAR -> "  (calendar)"
                                                Kind.SNOOZE -> "  (snoozed)"
                                                Kind.ALARM -> ""
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
