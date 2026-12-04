package com.tamagoboro.habitapp.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    var menu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") } },
                actions = {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "編集") }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "その他") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("上へ移動") },
                                leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, null) },
                                onClick = { onMove(-1) },
                            )
                            DropdownMenuItem(
                                text = { Text("下へ移動") },
                                leadingIcon = { Icon(Icons.Filled.KeyboardArrowDown, null) },
                                onClick = { onMove(1) },
                            )
                            DropdownMenuItem(
                                text = { Text("削除", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { menu = false; confirmDelete = true },
                            )
                        }
                    }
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
                Column(Modifier.weight(1f)) {
                    Text(ui.habit.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (ui.stats.doneToday) "今日はやった！" else "今日はまだ",
                        fontSize = 13.sp,
                        color = if (ui.stats.doneToday) color else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                    )
                }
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
            Spacer(Modifier.height(16.dp))
            Heatmap(ui.days, today, color)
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
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("${month.year}年${month.monthValue}月", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "${count}日",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.clip(CircleShape).background(color).padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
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
    val cs = MaterialTheme.colorScheme
    var m = Modifier.fillMaxSize().clip(CircleShape)
    m = when {
        on -> m.background(color)
        enabled -> m.background(cs.surfaceVariant.copy(alpha = 0.6f))
        else -> m
    }
    if (isToday) m = m.border(2.dp, if (on) cs.onSurface.copy(alpha = 0.5f) else color, CircleShape)
    if (enabled) m = m.clickable(onClick = onClick)
    Box(m, contentAlignment = Alignment.Center) {
        Text(
            "$num",
            fontSize = 13.sp,
            fontWeight = if (on || isToday) FontWeight.Bold else FontWeight.Normal,
            color = when {
                on -> Color.White
                !enabled -> cs.onSurfaceVariant.copy(alpha = 0.35f)
                else -> cs.onSurface.copy(alpha = 0.75f)
            },
        )
    }
}

/** 最近20週の「草」 */
@Composable
private fun Heatmap(days: Set<Long>, today: Long, color: Color) {
    val weeks = 20
    val todayDate = LocalDate.ofEpochDay(today)
    // 列 = 週（日曜はじまり）、行 = 曜日
    val lastSunday = todayDate.minusDays((todayDate.dayOfWeek.value % 7).toLong()).toEpochDay()
    val firstDay = lastSunday - (weeks - 1) * 7L
    val count = (firstDay..today).count { it in days }
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("最近20週", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("${count}日", fontSize = 13.sp, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            val empty = MaterialTheme.colorScheme.surfaceVariant
            Canvas(Modifier.fillMaxWidth().aspectRatio(weeks / 7f)) {
                val gap = 3.dp.toPx()
                val cell = (size.width - gap * (weeks - 1)) / weeks
                for (w in 0 until weeks) {
                    for (d in 0 until 7) {
                        val day = firstDay + w * 7 + d
                        if (day > today) continue
                        drawRoundRect(
                            color = if (day in days) color else empty,
                            topLeft = Offset(w * (cell + gap), d * (cell + gap)),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(cell * 0.3f),
                        )
                    }
                }
            }
        }
    }
}
