@file:OptIn(ExperimentalMaterial3Api::class)

package com.alarmmeing.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.logic.Fmt
import com.alarmmeing.app.logic.Rotation
import com.alarmmeing.app.model.AppSettings
import com.alarmmeing.app.model.WeekMode
import com.alarmmeing.app.ui.wonder.Cinzel
import com.alarmmeing.app.ui.wonder.OrnateHeader
import com.alarmmeing.app.ui.wonder.Outfit
import com.alarmmeing.app.ui.wonder.W
import com.alarmmeing.app.ui.wonder.a
import com.alarmmeing.app.ui.wonder.glass
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Scaffold that lets the Wonderland background show through. */
@Composable
fun WScaffold(
    topBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = topBar,
        floatingActionButton = floatingActionButton,
        containerColor = Color.Transparent,
        contentColor = W.text,
        content = content,
    )
}

/** ListItem without its own opaque background. */
@Composable
fun WItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    ListItem(
        headlineContent = headlineContent,
        modifier = modifier,
        supportingContent = supportingContent,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
fun BackTopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = W.gold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = 6.dp).size(42.dp).glass(corner = 21.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = W.cream)
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, scrolledContainerColor = Color.Transparent),
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, suit: String = "♦\uFE0E") {
    OrnateHeader(text, suit, modifier)
}

@Composable
fun SwitchRow(title: String, checked: Boolean, subtitle: String? = null, onChange: (Boolean) -> Unit) {
    WItem(
        headlineContent = { Text(title) },
        supportingContent = subtitle?.let { { Text(it) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
        modifier = Modifier.fillMaxWidth(),
    )
}

/** A list row that opens a small dropdown of choices. */
@Composable
fun <T> ChoiceRow(title: String, value: T, options: List<T>, label: (T) -> String, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        WItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(label(value), color = W.gold) },
            modifier = Modifier.fillMaxWidth().tap { open = true },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(text = { Text(label(o)) }, onClick = { open = false; onPick(o) })
            }
        }
    }
}

@Composable
fun WeekSelector(value: WeekMode, s: AppSettings, onPick: (WeekMode) -> Unit) {
    val opts = listOf(WeekMode.EVERY, WeekMode.WEEK_A, WeekMode.WEEK_B)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        opts.forEachIndexed { i, m ->
            SegmentedButton(
                selected = value == m,
                onClick = { onPick(m) },
                shape = SegmentedButtonDefaults.itemShape(index = i, count = opts.size),
                label = { Text(Rotation.label(m, s), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}

/** Days drawn as little playing cards: face-up (cream) when picked, glass when not. */
@Composable
fun DayPicker(days: Set<DayOfWeek>, s: AppSettings, onChange: (Set<DayOfWeek>) -> Unit) {
    val suits = listOf("♥\uFE0E", "♠\uFE0E", "♦\uFE0E", "♣\uFE0E")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Fmt.weekOrder(s).forEachIndexed { i, d ->
            val on = d in days
            val suit = suits[i % 4]
            val red = suit == "♥\uFE0E" || suit == "♦\uFE0E"
            val shape = RoundedCornerShape(8.dp)
            Box(
                Modifier
                    .width(40.dp).height(56.dp)
                    .then(
                        if (on) Modifier.background(Brush.verticalGradient(listOf(W.cream, Color(0xFFF1E2C8))), shape)
                            .border(1.5.dp, W.gold, shape)
                        else Modifier.glass(corner = 8.dp)
                    )
                    .clickable { onChange(if (on) days - d else days + d) },
            ) {
                Text(
                    suit, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 4.dp, top = 2.dp),
                    color = if (on) (if (red) Color(0xFFC2185B) else W.ink) else W.textDim.a(0.5f),
                )
                Text(
                    Fmt.dayLetter(d), fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.Center),
                    color = if (on) (if (red) Color(0xFFC2185B) else W.ink) else W.text.a(0.6f),
                )
                Text(
                    suit, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 2.dp),
                    color = if (on) (if (red) Color(0xFFC2185B) else W.ink) else W.textDim.a(0.5f),
                )
            }
        }
    }
}

@Composable
fun TimePick(hour: Int, minute: Int, h24: Boolean, onPick: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val st = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = h24)
    var typing by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(st.hour, st.minute); onDismiss() }) { Text("OK") } },
        dismissButton = {
            Row {
                TextButton(onClick = { typing = !typing }) { Text(if (typing) "Clock" else "Type") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (typing) TimeInput(state = st) else TimePicker(state = st)
            }
        },
    )
}

@Composable
fun DatePick(initial: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val st = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                st.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    ) {
        DatePicker(state = st)
    }
}

/** A frosted group of settings rows. */
@Composable
fun GlassGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().glass(corner = 24.dp).padding(vertical = 4.dp)) { content() }
}

fun Modifier.tap(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)
