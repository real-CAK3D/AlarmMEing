@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.G
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.WeekMode
import com.alarmmeing.app.ui.wonder.GlassPill
import com.alarmmeing.app.ui.wonder.OrnateHeader
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.Tagline
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.WonderFab
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Every alarm, in two views:
 *  - This week: only the days still to come (today's past alarms and earlier days are hidden).
 *  - All: the full list, grouped by week, for editing.
 */
@Composable
fun AlarmsScreen(data: AppData, nav: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    var tab by rememberSaveable { mutableStateOf("week") }
    var filter by remember { mutableStateOf<WeekMode?>(null) }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deleteWithUndo: (Alarm) -> Unit = { a ->
        Store.update(ctx) { d -> d.copy(alarms = d.alarms.filter { it.id != a.id }) }
        scope.launch {
            val r = snack.showSnackbar("${Themes.current.copy.delete} “${a.label.ifBlank { "Alarm" }}” deleted", actionLabel = "Undo", duration = SnackbarDuration.Short)
            if (r == SnackbarResult.ActionPerformed) Store.update(ctx) { d -> d.copy(alarms = d.alarms + a) }
        }
    }

    WScaffold(
        topBar = { BackTopBar("Alarms", onBack) },
        floatingActionButton = { WonderFab(onClick = { nav("edit/new") }) },
        snackbarHost = {
            SnackbarHost(snack) { sd ->
                Snackbar(sd, containerColor = Color(0xFF2A1252), contentColor = W.cream, actionColor = W.gold, shape = RoundedCornerShape(18.dp))
            }
        },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding(), bottom = pad.calculateBottomPadding() + 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPill("This week", { tab = "week" }, selected = tab == "week", height = 40.dp, fontSize = 14)
                    GlassPill("All alarms", { tab = "all" }, selected = tab == "all", height = 40.dp, fontSize = 14)
                }
            }
            if (tab == "week") {
                val today = LocalDate.now()
                val weekEnd = Rotation.weekStartOf(today, s.weekStart).plusDays(6)
                val now = System.currentTimeMillis()
                var any = false
                var d = today
                while (!d.isAfter(weekEnd)) {
                    val day = d
                    val list = data.alarms
                        .filter { Planner.alarmScheduledOn(it, day, s) }
                        .filter { day != today || Planner.millisOf(day, it.minuteOfDay) > now }
                        .sortedBy { it.minuteOfDay }
                    if (list.isNotEmpty()) {
                        any = true
                        val label = if (day == today) "Today" else if (day == today.plusDays(1)) "Tomorrow" else Fmt.shortDate(day)
                        val week = if (s.rotationEnabled) Rotation.weekName(day, s) else null
                        item(key = "d_$day") { OrnateHeader(label, if (day == today) "${G.a}" else "${G.c}", trailing = week) }
                        items(list, key = { "${day}_${it.id}" }) { a ->
                            Box(Modifier.animateItem()) { SwipeAlarm(a, s, onOpen = { nav("edit/${a.id}") }, onDelete = deleteWithUndo) }
                        }
                    } else if (day in s.skipDates) {
                        item(key = "d_$day") { OrnateHeader(Fmt.shortDate(day), "${G.d}", trailing = "skip day") }
                    }
                    d = d.plusDays(1)
                }
                if (!any) item {
                    Text("Nothing left to ring this week.", fontFamily = Outfit, fontSize = 15.sp, color = W.textDim, modifier = Modifier.padding(top = 12.dp))
                    Tagline(com.alarmmeing.app.ui.wonder.Quotes.today())
                }
                item {
                    Text(
                        "Days already past are hidden here. They're still set for next time: see All alarms.",
                        fontFamily = Outfit, fontSize = 12.sp, color = W.textDim, modifier = Modifier.padding(top = 8.dp),
                    )
                }
            } else {
                if (s.rotationEnabled) item {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPill("All", { filter = null }, selected = filter == null, height = 38.dp, fontSize = 14)
                        GlassPill("${G.a} ${s.weekAName}", { filter = WeekMode.WEEK_A }, selected = filter == WeekMode.WEEK_A, height = 38.dp, fontSize = 14)
                        GlassPill("${G.b} ${s.weekBName}", { filter = WeekMode.WEEK_B }, selected = filter == WeekMode.WEEK_B, height = 38.dp, fontSize = 14)
                        GlassPill("${G.c} Every week", { filter = WeekMode.EVERY }, selected = filter == WeekMode.EVERY, height = 38.dp, fontSize = 14)
                    }
                }
                alarmSections(data.alarms, s, filter).forEachIndexed { i, sec ->
                    item(key = "h_$i") { OrnateHeader(sec.title, sec.suit, trailing = "${sec.alarms.size}") }
                    items(sec.alarms, key = { it.id }) { a ->
                        Box(Modifier.animateItem()) { SwipeAlarm(a, s, onOpen = { nav("edit/${a.id}") }, onDelete = deleteWithUndo) }
                    }
                }
            }
            item {
                Text(
                    "Swipe left to delete · swipe right to switch on/off",
                    fontFamily = Outfit, fontSize = 12.sp, color = W.textDim.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                )
            }
        }
    }
}
