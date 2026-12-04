package com.tamagoboro.habitapp.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamagoboro.habitapp.data.MAX_HABITS
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: UiState,
    onToggle: (Long) -> Unit,
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    onSettings: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("まいにち習慣", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onSettings) { Icon(Icons.Filled.Notifications, "リマインダー") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            if (state.loaded && state.habits.size < MAX_HABITS) {
                ExtendedFloatingActionButton(
                    onClick = onAdd,
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text("追加  ${state.habits.size}/$MAX_HABITS") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Header(state) }
            if (state.loaded && state.habits.isEmpty()) {
                item { Empty() }
            }
            items(state.habits, key = { it.habit.id }) { ui ->
                HabitRow(ui, state.today, onToggle = { onToggle(ui.habit.id) }, onOpen = { onOpen(ui.habit.id) })
            }
        }
    }
}

@Composable
private fun Header(state: UiState) {
    val total = state.habits.size
    val done = state.habits.count { it.stats.doneToday }
    val date = LocalDate.ofEpochDay(state.today).format(DateTimeFormatter.ofPattern("M月d日（E）", Locale.JAPAN))
    val progress by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "progress")
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(date, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f), fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                state.game?.let { g ->
                    Text(
                        "Lv.${g.level} ${g.title.emoji} ${g.title.name}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$done", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(" / $total", fontSize = 20.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 6.dp))
                Spacer(Modifier.weight(1f))
                Text(
                    when {
                        total == 0 -> ""
                        done == total -> "ぜんぶ達成！✨"
                        done == 0 -> "今日もいこう 🌱"
                        else -> "あと${total - done}個 💪"
                    },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.background,
                drawStopIndicator = {},
                gapSize = 0.dp,
            )
            state.game?.let { g ->
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "次のLvまで ${g.levelNeed - g.levelXp} XP",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    )
                    Spacer(Modifier.weight(1f))
                    if (g.todayXp > 0) {
                        Text("今日 +${g.todayXp} XP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun Empty() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🌟", fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text("右下の「追加」から習慣を作ろう", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("（最大${MAX_HABITS}個まで）", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
    }
}

@Composable
private fun HabitRow(ui: HabitUi, today: Long, onToggle: () -> Unit, onOpen: () -> Unit) {
    val color = HabitColors.getOrElse(ui.habit.color) { HabitColors[0] }
    val done = ui.stats.doneToday
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onOpen),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(color.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) { Text(ui.habit.emoji, fontSize = 22.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(ui.habit.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    if (ui.stats.current > 0) "🔥 ${ui.stats.current}日連続" else "今日から始めよう",
                    fontSize = 13.sp,
                    color = if (ui.stats.current > 0) color else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                WeekDots(ui.days, today, color)
            }
            Spacer(Modifier.width(8.dp))
            CheckButton(done, color, onToggle)
        }
    }
}

@Composable
private fun WeekDots(days: Set<Long>, today: Long, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (d in today - 6..today) {
            val on = d in days
            Box(
                Modifier.size(width = 14.dp, height = 6.dp).clip(CircleShape)
                    .background(if (on) color else MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Composable
fun CheckButton(done: Boolean, color: Color, onToggle: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(if (done) color else Color.Transparent, label = "bg")
    val scale by animateFloatAsState(
        if (done) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "scale",
    )
    var burst by remember { mutableIntStateOf(0) }
    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
        StarBurst(burst, color, Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().scale(scale).clip(CircleShape).background(bg)
                .border(3.dp, color, CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!done) burst++
                    onToggle()
                },
            contentAlignment = Alignment.Center,
        ) {
            if (done) Icon(Icons.Filled.Check, "やった", tint = Color.White, modifier = Modifier.size(30.dp))
        }
    }
}
