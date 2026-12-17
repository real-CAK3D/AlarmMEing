package com.alarmmeing.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alarmmeing.app.ui.wonder.ThemeRingScene
import com.alarmmeing.app.ui.wonder.Themes
import com.alarmmeing.app.ui.wonder.WTheme
import com.alarmmeing.app.ui.wonder.WonderBackground
import com.alarmmeing.app.ui.wonder.a
import com.alarmmeing.app.ui.wonder.wonderClick

/** A row of live, animated previews: tap one and the whole app changes. */
@Composable
fun ThemePicker(selected: String, onPick: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(Themes.all, key = { it.id }) { th -> ThemeCard(th, th.id == selected) { onPick(th.id) } }
    }
}

@Composable
private fun ThemeCard(th: WTheme, selected: Boolean, onPick: () -> Unit) {
    val grow by animateFloatAsState(if (selected) 1.05f else 1f, spring(dampingRatio = 0.5f, stiffness = 380f), label = "theme")
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .width(128.dp)
            .graphicsLayer { scaleX = grow; scaleY = grow }
            .wonderClick(accent = th.p.gold, onClick = onPick)
            .clip(shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) th.p.gold else th.p.cream.a(0.2f), shape),
    ) {
        Box(Modifier.fillMaxWidth().height(176.dp)) {
            WonderBackground(Modifier.fillMaxSize(), themeId = th.id)
            if (th.ring != null) ThemeRingScene(th, Modifier.size(92.dp).align(Alignment.Center))
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.a(0.75f))))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(th.name, fontFamily = th.display, color = th.p.gold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(th.blurb, fontFamily = th.body, color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp).clip(CircleShape).background(th.p.gold),
                    contentAlignment = Alignment.Center,
                ) { Text("✓", color = Color.Black, fontSize = 14.sp) }
            }
        }
    }
}
