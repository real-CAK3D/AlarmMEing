@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.G
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.rememberTextMeasurer
import com.alarmmeing.app.ui.wonder.drawCrown
import com.alarmmeing.app.ui.wonder.drawDrinkMe
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.alarmmeing.app.alarm.Perms
import com.alarmmeing.app.data.Store
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Kind
import com.alarmmeing.app.logic.CalendarSource
import com.alarmmeing.app.logic.Occurrence
import com.alarmmeing.app.logic.Planner
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.Alarm
import com.alarmmeing.app.model.AppData
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.WeekMode
import com.alarmmeing.app.ui.wonder.Cinzel
import com.alarmmeing.app.ui.wonder.Fraunces
import com.alarmmeing.app.ui.wonder.GlassCard
import com.alarmmeing.app.ui.wonder.GlassPill
import com.alarmmeing.app.ui.wonder.GoldButton
import com.alarmmeing.app.ui.wonder.LocalWonderTime
import com.alarmmeing.app.ui.wonder.OrnateHeader
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.PocketWatch
import com.alarmmeing.app.ui.wonder.Quotes
import com.alarmmeing.app.ui.wonder.Tagline
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.WonderFab
import com.alarmmeing.app.ui.wonder.a
import com.alarmmeing.app.ui.wonder.diamondPath
import com.alarmmeing.app.ui.wonder.goldShimmer
import com.alarmmeing.app.ui.wonder.glass
import com.alarmmeing.app.ui.wonder.wonderClick
import com.alarmmeing.app.ui.wonder.suitFor
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.sin

@Composable
fun HomeScreen(data: AppData, nav: (String) -> Unit, onImport: () -> Unit, onExport: () -> Unit) {
    val ctx = LocalContext.current
    val s = data.settings
    var resumeTick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeTick++ }
    val now by produceState(System.currentTimeMillis()) {
        while (true) { delay(20_000); value = System.currentTimeMillis() }
    }

    val problems = remember(resumeTick, now / 60_000) { runCatching { com.alarmmeing.app.alarm.Health.serious(ctx) }.getOrDefault(emptyList()) }
    val next = remember(data, resumeTick, now / 60_000) {
        runCatching { Planner.nextGroup(ctx, data, System.currentTimeMillis()) }.getOrDefault(emptyList())
    }

    WScaffold(
        floatingActionButton = { WonderFab(onClick = { nav("edit/new") }) },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = pad.calculateBottomPadding() + 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { HomeHeader(nav, onImport, onExport) }
            if (problems.isNotEmpty()) item {
                val onlyPopUp = problems.all { it.kind == com.alarmmeing.app.alarm.Health.Kind.OVERLAY }
                PermissionBanner(
                    problems.joinToString(" · ") { it.title },
                    if (onlyPopUp) "Allow \"Appear on top\" so you get a big Dismiss button." else "Your alarms may not be heard.",
                ) {
                    if (onlyPopUp) runCatching { ctx.startActivity(com.alarmmeing.app.alarm.Perms.overlayIntent(ctx)) }.onFailure { nav("settings") }
                    else nav("settings")
                }
            }
            if (!s.onboarded && data.alarms.isEmpty()) item { WelcomeCard(nav, onImport) }
            item { NextAlarmHero(next, s, now) }
            if (s.rotationEnabled) item { LookingGlassCard(s, data) }

            if (data.alarms.isNotEmpty()) item { ComingUpCard(data, s, now, nav) }
            item { CalendarPeekCard(s, now, resumeTick, nav) }
            if (data.alarms.isNotEmpty()) item { AllAlarmsCard(data, s, nav) }
            if (data.alarms.isEmpty() && s.onboarded) item { EmptyState() }
            item { Tagline(Quotes.today(), Modifier.fillMaxWidth().padding(top = 18.dp, start = 8.dp, end = 8.dp)) }
        }
    }
}

@Composable
private fun HomeHeader(nav: (String) -> Unit, onImport: () -> Unit, onExport: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                "AlarmMEing", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 32.sp,
                color = W.gold, modifier = Modifier.goldShimmer(),
            )
            Text(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                fontFamily = Outfit, fontSize = 13.sp, letterSpacing = 1.5.sp, color = W.textDim,
            )
        }
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(44.dp).glass(corner = 22.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = W.cream)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("${G.d}  All alarms") }, onClick = { menu = false; nav("alarms") })
                DropdownMenuItem(text = { Text("${G.c}  Next two weeks") }, onClick = { menu = false; nav("upcoming") })
                DropdownMenuItem(text = { Text("${G.a}  Calendar alarms") }, onClick = { menu = false; nav("calendar") })
                DropdownMenuItem(text = { Text("${G.b}  Settings") }, onClick = { menu = false; nav("settings") })
                DropdownMenuItem(text = { Text("${G.d}  Import (AlarmMEing or Tasker)…") }, onClick = { menu = false; onImport() })
                DropdownMenuItem(text = { Text("${G.d}  Back up schedule…") }, onClick = { menu = false; onExport() })
            }
        }
    }
}

internal data class Section(val title: String, val suit: String, val alarms: List<Alarm>)

/** Groups alarms by which weeks they ring, then orders them by first day and time. */
internal fun alarmSections(alarms: List<Alarm>, s: AppSettings, filter: WeekMode?): List<Section> {
    val order = Fmt.weekOrder(s)
    fun firstDay(a: Alarm) = order.indexOfFirst { it in a.days }.let { if (it < 0) 9 else it }
    val sortKey = compareBy<Alarm>({ firstDay(it) }, { it.minuteOfDay })
    val dated = alarms.filter { it.date != null }.sortedWith(compareBy({ it.date }, { it.minuteOfDay }))
    val repeating = alarms.filter { it.date == null }
    val out = mutableListOf<Section>()
    if (!s.rotationEnabled) {
        if (repeating.isNotEmpty()) out += Section("Your alarms", "${G.c}", repeating.sortedWith(sortKey))
    } else {
        val modes = listOf(WeekMode.WEEK_A, WeekMode.WEEK_B, WeekMode.EVERY).filter { filter == null || it == filter }
        for (m in modes) {
            val l = repeating.filter { it.weeks == m }.sortedWith(sortKey)
            if (l.isNotEmpty()) out += Section(Rotation.label(m, s), suitFor(m), l)
        }
    }
    if (dated.isNotEmpty() && filter == null) out += Section("One-time", suitFor(null), dated)
    return out
}

@Composable
internal fun AlarmRow(a: Alarm, s: AppSettings, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    val on = a.enabled
    // Hands whirl when the alarm is switched on or off.
    val spin by animateFloatAsState(if (on) 0f else -720f, tween(1200, easing = FastOutSlowInEasing), label = "spin")
    GlassCard(onClick = onOpen, modifier = Modifier.fillMaxWidth(), padding = 14.dp, corner = 24.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PocketWatch(Modifier.size(58.dp), hour = a.hour, minute = a.minute, ornate = false, numerals = false, dim = !on, spin = spin)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f).alpha(if (on) 1f else 0.45f)) {
                val t = Fmt.time(a.hour, a.minute, s.use24h)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(t.substringBefore(" "), fontFamily = Fraunces, fontWeight = FontWeight.Light, fontSize = 34.sp, color = W.text)
                    if (!s.use24h) Text(
                        " " + t.substringAfter(" "), fontFamily = Outfit, fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp, color = W.gold, modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Text(
                    a.label.ifBlank { "Alarm" }, fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 15.sp,
                    color = W.cream, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                if (a.date != null) {
                    Text(Fmt.daysSummary(a, s), fontFamily = Outfit, fontSize = 12.sp, color = W.gold)
                } else {
                    com.alarmmeing.app.ui.wonder.DayPips(Fmt.weekOrder(s).map { Fmt.dayLetter(it) to (it in a.days) })
                    alarmStatus(a, s)?.let { Text(it, fontFamily = Outfit, fontSize = 12.sp, color = W.rose, modifier = Modifier.padding(top = 2.dp)) }
                }
            }
            Switch(
                checked = on,
                onCheckedChange = { v ->
                    Store.update(ctx) { d -> d.copy(alarms = d.alarms.map { if (it.id == a.id) it.copy(enabled = v) else it }) }
                },
            )
        }
    }
}

/** Big pocket watch with the next ring time and a countdown ring. */
@Composable
private fun NextAlarmHero(next: List<Occurrence>, s: AppSettings, now: Long) {
    GlassCard(modifier = Modifier.fillMaxWidth(), glow = W.gold, corner = 30.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (next.isEmpty()) {
                PocketWatch(Modifier.size(132.dp), live = true)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("NEXT ALARM", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 2.sp, color = W.gold)
                    Text("Nothing scheduled", fontFamily = Fraunces, fontSize = 24.sp, color = W.text)
                    Spacer(Modifier.height(6.dp))
                    Tagline(Quotes.today())
                }
            } else {
                val first = next.first()
                val z = java.time.Instant.ofEpochMilli(first.atMillis).atZone(java.time.ZoneId.systemDefault())
                val remaining = (first.atMillis - now).coerceAtLeast(0)
                val progress = 1f - (remaining / (12f * 3_600_000f)).coerceIn(0f, 1f)
                PocketWatch(Modifier.size(136.dp), hour = z.hour, minute = z.minute, progress = progress)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("NEXT ALARM", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 2.sp, color = W.gold)
                    Text(Fmt.dayLabel(first.atMillis), fontFamily = Outfit, fontSize = 13.sp, color = W.textDim)
                    Text(Fmt.time(first.atMillis, s.use24h), fontFamily = Fraunces, fontWeight = FontWeight.Light, fontSize = 40.sp, color = W.text, maxLines = 1)
                    Text(
                        Planner.combinedLabel(next), fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 15.sp,
                        color = W.cream, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .background(Brush.horizontalGradient(listOf(W.teal.a(0.25f), W.violet.a(0.25f))), androidx.compose.foundation.shape.RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text("in ${countdown(remaining)}", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = W.mint)
                    }
                }
            }
        }
    }
}

private fun countdown(ms: Long): String {
    val mins = (ms / 60_000L).toInt() + 1
    val d = mins / (60 * 24)
    val h = (mins % (60 * 24)) / 60
    val m = mins % 60
    return when {
        d > 0 -> "${d} d ${h} h"
        h > 0 -> "${h} h ${m} m"
        else -> "${m} min"
    }
}

/**
 * Through the looking-glass: tap the card and it flips over. The reflected (backwards)
 * name on the front becomes readable on the back, with a peek at next week.
 */
@Composable
private fun LookingGlassCard(s: AppSettings, data: AppData) {
    val ctx = LocalContext.current
    val today = LocalDate.now()
    val idx = Rotation.weekIndex(today, s)
    val swapped = idx in s.swappedWeeks
    val scope = rememberCoroutineScope()
    val rot = remember { Animatable(0f) }
    var showBack by remember { mutableStateOf(false) }
    val flip: () -> Unit = {
        showBack = !showBack
        scope.launch { rot.animateTo(if (showBack) 180f else 0f, spring(dampingRatio = 0.62f, stiffness = 90f)) }
    }
    val face = ((rot.value % 360f) + 360f) % 360f
    val back = face > 90f && face < 270f

    Box(Modifier.fillMaxWidth().graphicsLayer { rotationY = rot.value; cameraDistance = 16f * density }) {
        if (!back) {
            GlassFace(s, today, isBack = false, onClick = flip) {
                GlassPill(
                    if (swapped) "Undo swap" else "⇄  Swap this week",
                    onClick = {
                        Store.update(ctx) { d ->
                            val cur = d.settings.swappedWeeks.filter { it >= idx - 1 }.toSet()
                            d.copy(settings = d.settings.copy(swappedWeeks = if (swapped) cur - idx else cur + idx))
                        }
                        // A full spin of the glass as the weeks trade places.
                        scope.launch {
                            rot.animateTo(rot.value + 360f, tween(900, easing = FastOutSlowInEasing))
                            rot.snapTo(rot.value % 360f)
                        }
                    },
                    height = 40.dp, fontSize = 14,
                )
                if (swapped || today in s.skipDates) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        listOfNotNull(if (swapped) "swapped" else null, if (today in s.skipDates) "skip day" else null).joinToString(" · "),
                        fontFamily = Outfit, fontSize = 12.sp, color = W.rose,
                    )
                }
            }
        } else {
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                GlassFace(s, today, isBack = true, onClick = flip) {
                    val nextStart = Rotation.weekStartOf(today, s.weekStart).plusWeeks(1)
                    val occ = (0..6).flatMap { Planner.alarmsOn(nextStart.plusDays(it.toLong()), data) }
                    val first = occ.minByOrNull { it.atMillis }
                    Text(
                        if (occ.isEmpty()) "No alarms next week" else "${occ.size} alarms next week" +
                            (first?.let { " · first ${Fmt.dayLabel(it.atMillis).substringBefore(",")} ${Fmt.time(it.atMillis, s.use24h)}" } ?: ""),
                        fontFamily = Outfit, fontSize = 13.sp, color = W.mint,
                    )
                }
            }
        }
    }
}

/** One side of the looking-glass card. */
@Composable
private fun GlassFace(s: AppSettings, today: LocalDate, isBack: Boolean, onClick: () -> Unit, footer: @Composable () -> Unit) {
    val time = LocalWonderTime.current
    val fmt = DateTimeFormatter.ofPattern("MMM d")
    val shown = if (isBack) today.plusWeeks(1) else today
    val other = if (isBack) today else today.plusWeeks(1)
    val start = Rotation.weekStartOf(shown, s.weekStart)
    GlassCard(
        modifier = Modifier.fillMaxWidth().height(196.dp), corner = 30.dp,
        tint = if (isBack) W.teal else W.lavender, glow = if (isBack) W.teal else null, onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (isBack) "NEXT WEEK" else "THIS WEEK", fontFamily = Cinzel, fontWeight = FontWeight.Bold,
                fontSize = 11.sp, letterSpacing = 2.sp, color = W.gold, modifier = Modifier.weight(1f),
            )
            Text(if (isBack) "tap to flip back ↺" else Themes.current.copy.flipHint, fontFamily = Outfit, fontSize = 11.sp, color = W.textDim.a(0.7f))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().height(74.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    Rotation.weekName(shown, s), fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 26.sp,
                    color = W.cream, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text("${start.format(fmt)} – ${start.plusDays(6).format(fmt)}", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim)
            }
            Canvas(Modifier.width(26.dp).fillMaxHeight()) {
                val t = time.value
                val x = size.width / 2
                drawLine(
                    Brush.verticalGradient(listOf(Color.Transparent, W.cream.a(0.9f), W.teal.a(0.8f), Color.Transparent)),
                    Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx(),
                )
                val y = size.height * (0.5f + 0.35f * sin(t * 0.9f))
                drawPath(diamondPath(Offset(x, y), 5.dp.toPx(), 8.dp.toPx()), W.gold)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                // The reflection: backwards, as seen through the glass.
                Text(
                    Rotation.weekName(other, s), fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 22.sp,
                    color = W.lavender.a(0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer(scaleX = -1f),
                )
                Text(if (isBack) "this week" else "next week", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim.a(0.7f))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { footer() }
    }
}

/** Swipe left: delete (with undo). Swipe right: switch on/off. */
@Composable
internal fun SwipeAlarm(a: Alarm, s: AppSettings, onOpen: () -> Unit, onDelete: (Alarm) -> Unit) {
    val ctx = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val state = rememberSwipeToDismissBoxState(positionalThreshold = { it * 0.33f })
    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onDelete(a)
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                Store.update(ctx) { d -> d.copy(alarms = d.alarms.map { if (it.id == a.id) it.copy(enabled = !it.enabled) else it }) }
                state.reset()
            }
            SwipeToDismissBoxValue.Settled -> {}
        }
    }
    SwipeToDismissBox(
        state = state,
        backgroundContent = {
            val dir = state.dismissDirection
            val grow = 0.7f + 0.6f * state.progress.coerceIn(0f, 1f)
            val shape = RoundedCornerShape(24.dp)
            when (dir) {
                SwipeToDismissBoxValue.EndToStart -> Row(
                    Modifier.fillMaxSize().clip(shape).background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF8E0038), W.rose))).padding(end = 22.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End,
                ) {
                    Text(Themes.current.copy.delete, fontFamily = Fraunces, fontStyle = FontStyle.Italic, fontSize = 17.sp, color = W.cream)
                    Spacer(Modifier.width(12.dp))
                    Canvas(Modifier.size(44.dp).graphicsLayer { scaleX = grow; scaleY = grow }) { drawCrown(center, size.width) }
                }
                SwipeToDismissBoxValue.StartToEnd -> Row(
                    Modifier.fillMaxSize().clip(shape).background(Brush.horizontalGradient(listOf(W.teal.a(0.85f), Color(0xFF0F4A44), Color.Transparent))).padding(start = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).graphicsLayer { scaleX = grow; scaleY = grow }) {
                        PocketWatch(Modifier.fillMaxSize(), live = true, ornate = false, numerals = false)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(if (a.enabled) "Put it to sleep" else "Wake it up", fontFamily = Fraunces, fontStyle = FontStyle.Italic, fontSize = 17.sp, color = W.cream)
                }
                SwipeToDismissBoxValue.Settled -> {}
            }
        },
    ) {
        AlarmRow(a, s, onOpen)
    }
}

@Composable
private fun PermissionBanner(what: String, why: String, onFix: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth(), tint = W.rose, glow = W.rose) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${G.b}", fontSize = 26.sp, color = W.rose)
            Spacer(Modifier.width(12.dp))
            Text(
                            "${Themes.current.copy.banner} $what. $why",
                modifier = Modifier.weight(1f), fontFamily = Outfit, fontSize = 14.sp, color = W.cream,
            )
            Spacer(Modifier.width(8.dp))
            GlassPill("Fix", onFix, selected = true, height = 38.dp, accent = W.rose)
        }
    }
}

@Composable
private fun WelcomeCard(nav: (String) -> Unit, onImport: () -> Unit) {
    val ctx = LocalContext.current
    GlassCard(modifier = Modifier.fillMaxWidth(), glow = W.magenta, corner = 30.dp) {
        val m = rememberTextMeasurer(cacheSize = 4)
        val time = LocalWonderTime.current
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Themes.current.copy.welcome, fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = W.gold, modifier = Modifier.weight(1f))
            if (Themes.current.id == "wonderland") {
                Canvas(Modifier.size(54.dp)) { drawDrinkMe(center, size.height * 0.95f, m = m, rotation = 10f * sin(time.value * 1.2f)) }
            } else {
                com.alarmmeing.app.ui.wonder.ThemeRingScene(Themes.current, Modifier.size(64.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Alarms that understand every-other-week schedules: custody weeks, rotating shifts, A/B school weeks. " +
                "Turn on the two-week rotation, name your weeks, then set each alarm to ring on one week, the other, or both.",
            fontFamily = Outfit, fontSize = 15.sp, color = W.text, lineHeight = 21.sp,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldButton("Set up my weeks", onClick = {
                Store.update(ctx) { d -> d.copy(settings = d.settings.copy(rotationEnabled = true, onboarded = true)) }
                nav("settings")
            })
            GlassPill("Import", onImport, height = 52.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Coming from Tasker? In Tasker, long-press your project → Export → As XML, then tap Import and pick that file.",
            fontFamily = Outfit, fontSize = 13.sp, color = W.textDim, lineHeight = 18.sp,
        )
        Spacer(Modifier.height(6.dp))
        GlassPill(
            "Just regular alarms for now",
            onClick = { Store.update(ctx) { d -> d.copy(settings = d.settings.copy(onboarded = true)) } },
            height = 40.dp, fontSize = 13,
        )
    }
}

@Composable
private fun EmptyState() {
    Column(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        PocketWatch(Modifier.size(150.dp), live = true)
        Spacer(Modifier.height(12.dp))
        Text("No alarms yet", fontFamily = Fraunces, fontSize = 26.sp, color = W.text)
        Tagline(Themes.current.copy.empty, align = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text("Tap the golden + to add one.", fontFamily = Outfit, fontSize = 14.sp, color = W.textDim)
    }
}


/** A little timeline of what rings for the rest of today (or tomorrow, once today is done). */
@Composable
private fun ComingUpCard(data: AppData, s: AppSettings, now: Long, nav: (String) -> Unit) {
    val ctx = LocalContext.current
    val today = LocalDate.now()
    val (title, list) = remember(data, now / 60_000) {
        val rest = runCatching { Planner.upcoming(ctx, data, now, 0) }.getOrDefault(emptyList())
        if (rest.isNotEmpty()) "Rest of today" to rest
        else "Tomorrow" to runCatching { Planner.upcoming(ctx, data, now, 1) }.getOrDefault(emptyList())
            .filter { Planner.dateOf(it.atMillis) == today.plusDays(1) }
    }
    val time = LocalWonderTime.current
    var skipAsk by remember { mutableStateOf<Occurrence?>(null) }
    skipAsk?.let { o ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { skipAsk = null },
            title = { Text("Skip this one?", fontFamily = Cinzel, fontWeight = FontWeight.Bold, color = W.gold) },
            text = { Text("${Fmt.dayTime(o.atMillis, s.use24h)} · ${o.label}\nIt only skips this ring. The alarm stays on after that.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val day = Planner.dateOf(o.atMillis)
                    Store.update(ctx) { d -> d.copy(alarms = d.alarms.map { if (it.id == o.sourceId) it.copy(skipDates = it.skipDates.filter { x -> !x.isBefore(LocalDate.now()) }.toSet() + day) else it }) }
                    skipAsk = null
                }) { Text("Skip it") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { skipAsk = null }) { Text("Keep") } },
        )
    }
    GlassCard(modifier = Modifier.fillMaxWidth(), corner = 30.dp, onClick = { nav("upcoming") }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("COMING UP · ${title.uppercase()}", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 2.sp, color = W.gold, modifier = Modifier.weight(1f))
            Text("2 weeks ›", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim)
        }
        Spacer(Modifier.height(10.dp))
        if (list.isEmpty()) {
            Text("Nothing rings ${title.lowercase()}.", fontFamily = Outfit, fontSize = 14.sp, color = W.textDim)
            Tagline(Quotes.today())
        } else {
            val shown = list.take(6)
            shown.forEachIndexed { i, o ->
                Row(
                    Modifier.fillMaxWidth().height(34.dp)
                        .then(if (o.kind == Kind.ALARM) Modifier.wonderClick(squish = 0.97f) { skipAsk = o } else Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Timeline rail with a glowing dot for the next one.
                    Canvas(Modifier.width(18.dp).fillMaxHeight()) {
                        val x = size.width / 2
                        if (i > 0) drawLine(W.gold.a(0.35f), Offset(x, 0f), Offset(x, size.height / 2), 1.5.dp.toPx())
                        if (i < shown.size - 1) drawLine(W.gold.a(0.35f), Offset(x, size.height / 2), Offset(x, size.height), 1.5.dp.toPx())
                        val c = Offset(x, size.height / 2)
                        if (i == 0) {
                            val pulse = 0.5f + 0.5f * sin(time.value * 3f)
                            drawCircle(W.gold.a(0.25f + 0.25f * pulse), 8.dp.toPx(), c)
                            drawCircle(W.gold, 4.dp.toPx(), c)
                        } else drawCircle(W.lavender.a(0.7f), 3.dp.toPx(), c)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        Fmt.time(o.atMillis, s.use24h), fontFamily = Fraunces, fontSize = 17.sp,
                        color = if (i == 0) W.gold else W.cream, modifier = Modifier.width(92.dp),
                    )
                    Text(
                        o.label + when (o.kind) { Kind.CALENDAR -> "  ${G.a}"; Kind.SNOOZE -> "  (snoozed)"; Kind.ALARM -> "" },
                        fontFamily = Outfit, fontSize = 15.sp, color = W.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (list.size > shown.size) Text("+ ${list.size - shown.size} more", fontFamily = Outfit, fontSize = 13.sp, color = W.textDim, modifier = Modifier.padding(start = 26.dp, top = 2.dp))
        }
    }
}

/** What's on the phone's calendar today and tomorrow. */
@Composable
private fun CalendarPeekCard(s: AppSettings, now: Long, resumeTick: Int, nav: (String) -> Unit) {
    val ctx = LocalContext.current
    val granted = remember(resumeTick) { CalendarSource.hasPermission(ctx) }
    val today = LocalDate.now()
    val events = remember(granted, now / 300_000, resumeTick) {
        if (!granted) emptyList() else {
            val end = Planner.millisOf(today.plusDays(2), 0)
            runCatching { CalendarSource.events(ctx, Planner.millisOf(today, 0), end) }.getOrDefault(emptyList())
                .filter { ev ->
                    if (ev.allDay) {
                        val d = java.time.Instant.ofEpochMilli(ev.begin).atZone(java.time.ZoneOffset.UTC).toLocalDate()
                        d == today || d == today.plusDays(1)
                    } else ev.begin >= now - 30 * 60_000L
                }
                .take(5)
        }
    }
    val colors = remember(granted) { CalendarSource.calendars(ctx).associate { it.id to Color(it.color) } }
    GlassCard(modifier = Modifier.fillMaxWidth(), corner = 30.dp, tint = W.teal, onClick = { nav("calendar") }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ON YOUR CALENDAR", fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 2.sp, color = W.gold, modifier = Modifier.weight(1f))
            Text("today & tomorrow", fontFamily = Outfit, fontSize = 12.sp, color = W.textDim)
        }
        Spacer(Modifier.height(10.dp))
        when {
            !granted -> {
                Text("See your day here: link your Google or Samsung calendar.", fontFamily = Outfit, fontSize = 14.sp, color = W.text)
                Spacer(Modifier.height(10.dp))
                GlassPill("Link my calendar", onClick = { nav("calendar") }, height = 40.dp, fontSize = 14)
            }
            events.isEmpty() -> Text("Nothing on your calendar today or tomorrow.", fontFamily = Outfit, fontSize = 14.sp, color = W.textDim)
            else -> events.forEach { ev ->
                val d = if (ev.allDay) java.time.Instant.ofEpochMilli(ev.begin).atZone(java.time.ZoneOffset.UTC).toLocalDate() else Planner.dateOf(ev.begin)
                val day = if (d == today) "Today" else "Tomorrow"
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(colors[ev.calendarId] ?: W.teal))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (ev.allDay) "$day · all day" else "$day ${Fmt.time(ev.begin, s.use24h)}",
                        fontFamily = Outfit, fontSize = 13.sp, color = W.mint, modifier = Modifier.width(128.dp),
                    )
                    Text(ev.title, fontFamily = Outfit, fontSize = 15.sp, color = W.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Doorway to the full list of alarms. */
@Composable
private fun AllAlarmsCard(data: AppData, s: AppSettings, nav: (String) -> Unit) {
    val today = LocalDate.now()
    val weekEnd = Rotation.weekStartOf(today, s.weekStart).plusDays(6)
    val now = System.currentTimeMillis()
    var left = 0
    var d = today
    while (!d.isAfter(weekEnd)) {
        left += Planner.alarmsOn(d, data).count { it.atMillis > now }
        d = d.plusDays(1)
    }
    GlassCard(modifier = Modifier.fillMaxWidth(), corner = 30.dp, onClick = { nav("alarms") }, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${G.d}", fontSize = 26.sp, color = W.lavender)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("All alarms", fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = W.cream)
                Text("${data.alarms.size} alarms · $left still to ring this week", fontFamily = Outfit, fontSize = 13.sp, color = W.textDim)
            }
            Text("›", fontFamily = Fraunces, fontSize = 34.sp, color = W.gold)
        }
    }
}


/** "Next ring skipped", "Paused until Dec 28", "Last day Jan 5"… or null. */
internal fun alarmStatus(a: Alarm, s: AppSettings): String? {
    val today = LocalDate.now()
    a.pausedUntil?.let { if (it.isAfter(today)) return "Paused until ${Fmt.shortDate(it)}" }
    a.endDate?.let { if (it.isBefore(today)) return "Ended ${Fmt.shortDate(it)}" }
    val next = Planner.nextDateIgnoringSkips(a, s, System.currentTimeMillis())
    if (next != null && next in a.skipDates) return "Next ring skipped (${Fmt.shortDate(next)})"
    a.endDate?.let { return "Last day ${Fmt.shortDate(it)}" }
    return null
}
