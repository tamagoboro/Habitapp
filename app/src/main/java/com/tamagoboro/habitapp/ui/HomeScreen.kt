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
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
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
                title = {
                    Column {
                        Text(greeting(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("まいにち習慣", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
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
            if (state.habits.isNotEmpty()) {
                item {
                    Text(
                        "今日のチェック",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                    )
                }
            }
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
    val cs = MaterialTheme.colorScheme
    val allDone = total > 0 && done == total
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(cs.primaryContainer, cs.secondary.copy(alpha = 0.22f).compositeOver(cs.primaryContainer))))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress, done, total, Modifier.size(104.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(date, color = cs.onPrimaryContainer.copy(alpha = 0.65f), fontSize = 13.sp)
                Text(
                    when {
                        total == 0 -> "習慣を追加しよう"
                        allDone -> "ぜんぶ達成！✨"
                        done == 0 -> "今日もいこう 🌱"
                        else -> "あと${total - done}個 💪"
                    },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onPrimaryContainer,
                )
                state.game?.let { g ->
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Lv.${g.level}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimary,
                            modifier = Modifier.clip(CircleShape).background(cs.primary).padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${g.title.emoji} ${g.title.name}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { g.levelXp.toFloat() / g.levelNeed },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = Gold,
                        trackColor = cs.background.copy(alpha = 0.7f),
                        drawStopIndicator = {},
                        gapSize = 0.dp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row {
                        Text("あと ${g.levelNeed - g.levelXp} XP", fontSize = 11.sp, color = cs.onPrimaryContainer.copy(alpha = 0.6f))
                        Spacer(Modifier.weight(1f))
                        if (g.todayXp > 0) {
                            Text("今日 +${g.todayXp}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressRing(progress: Float, done: Int, total: Int, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val track = cs.background.copy(alpha = 0.75f)
    val ringStart = cs.primary
    val ringEnd = cs.secondary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            if (progress > 0f) {
                drawArc(
                    Brush.sweepGradient(listOf(ringStart, ringEnd, ringStart)),
                    -90f, 360f * progress, false, Offset(inset, inset), arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$done", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
            Text("/$total", fontSize = 15.sp, color = cs.onPrimaryContainer.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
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
    val rowBg by animateColorAsState(
        if (done) color.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surfaceContainer)
        else MaterialTheme.colorScheme.surfaceContainer,
        label = "rowBg",
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = rowBg,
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
                Modifier.size(width = if (d == today) 20.dp else 14.dp, height = 6.dp).clip(CircleShape)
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

private fun greeting(): String = when (java.time.LocalTime.now().hour) {
    in 4..10 -> "おはよう ☀️"
    in 11..16 -> "こんにちは 🌤️"
    in 17..21 -> "こんばんは 🌙"
    else -> "夜ふかし中 ✨"
}
