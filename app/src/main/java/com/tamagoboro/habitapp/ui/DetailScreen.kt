package com.tamagoboro.habitapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    ui: HabitUi,
    today: Long,
    onBack: () -> Unit,
    onToggleDay: (Long) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMove: (Int) -> Unit,
) {
    val color = HabitColors.getOrElse(ui.habit.color) { HabitColors[0] }
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") } },
                actions = {
                    IconButton(onClick = { onMove(-1) }) { Icon(Icons.Filled.KeyboardArrowUp, "上へ") }
                    IconButton(onClick = { onMove(1) }) { Icon(Icons.Filled.KeyboardArrowDown, "下へ") }
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "編集") }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, "削除") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(60.dp).clip(CircleShape).background(color.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) { Text(ui.habit.emoji, fontSize = 30.sp) }
                Spacer(Modifier.size(14.dp))
                Text(ui.habit.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CheckButton(ui.stats.doneToday, color) { onToggleDay(today) }
            }
            Spacer(Modifier.height(18.dp))

            val last30 = (today - 29..today).count { it in ui.days }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("🔥 連続", "${ui.stats.current}日", color, Modifier.weight(1f))
                StatCard("👑 最長", "${ui.stats.best}日", color, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("✅ 合計", "${ui.stats.total}回", color, Modifier.weight(1f))
                StatCard("📅 30日", "${last30 * 100 / 30}%", color, Modifier.weight(1f))
            }
            Spacer(Modifier.height(18.dp))
            MonthCalendar(ui.days, today, color, onToggleDay)
            Spacer(Modifier.height(8.dp))
            Text(
                "日付をタップすると、やった／やってないを直せます",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("「${ui.habit.name}」を削除？") },
            text = { Text("これまでの記録も消えます。") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("やめる") } },
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun MonthCalendar(days: Set<Long>, today: Long, color: Color, onToggleDay: (Long) -> Unit) {
    val todayDate = LocalDate.ofEpochDay(today)
    var month by remember { mutableStateOf(YearMonth.from(todayDate)) }

    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "前の月")
                }
                val count = (1..month.lengthOfMonth()).count { month.atDay(it).toEpochDay() in days }
                Text(
                    "${month.year}年${month.monthValue}月　${count}日",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                IconButton(
                    onClick = { month = month.plusMonths(1) },
                    enabled = month < YearMonth.from(todayDate),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "次の月")
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("日", "月", "火", "水", "木", "金", "土").forEachIndexed { i, w ->
                    Text(
                        w,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = when (i) {
                            0 -> Color(0xFFE57373)
                            6 -> Color(0xFF64B5F6)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            // 日曜はじまり：1日の曜日ぶん空ける（DayOfWeek は 月=1 … 日=7）
            val offset = month.atDay(1).dayOfWeek.value % 7
            val cells = offset + month.lengthOfMonth()
            val rows = (cells + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - offset + 1
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                            if (dayNum in 1..month.lengthOfMonth()) {
                                val epoch = month.atDay(dayNum).toEpochDay()
                                DayCell(dayNum, epoch in days, epoch == today, epoch <= today, color) { onToggleDay(epoch) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(num: Int, on: Boolean, isToday: Boolean, enabled: Boolean, color: Color, onClick: () -> Unit) {
    var m = Modifier.fillMaxSize().clip(CircleShape)
    m = if (on) m.background(color) else m
    if (isToday && !on) m = m.border(2.dp, color, CircleShape)
    if (enabled) m = m.clickable(onClick = onClick)
    Box(m, contentAlignment = Alignment.Center) {
        Text(
            "$num",
            fontSize = 13.sp,
            fontWeight = if (on || isToday) FontWeight.Bold else FontWeight.Normal,
            color = when {
                on -> Color.White
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
