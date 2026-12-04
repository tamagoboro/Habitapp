package com.tamagoboro.habitapp.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamagoboro.habitapp.data.Badge
import com.tamagoboro.habitapp.data.Game

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(state: UiState) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("記録と実績", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        val game = state.game
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (game != null) {
                item(span = { GridItemSpan(maxLineSpan) }) { LevelCard(game) }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat("✅", "${game.totalChecks}", "チェック", Modifier.weight(1f))
                        MiniStat("🌟", "${game.perfectDays}", "全達成の日", Modifier.weight(1f))
                        MiniStat("🔥", "${game.bestStreak}", "最長連続", Modifier.weight(1f))
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                val got = state.badges.count { it.unlocked }
                Text(
                    "実績バッジ　$got / ${state.badges.size}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                )
            }
            items(state.badges, key = { it.id }) { BadgeCell(it) }
        }
    }
}

@Composable
private fun LevelCard(game: Game) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.Transparent) {
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF2A2160), Color(0xFF6B47C9), Color(0xFFFF8FB1))))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Lv.", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp, modifier = Modifier.padding(bottom = 6.dp))
                Text("${game.level}", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(game.title.emoji, fontSize = 24.sp)
                    Text(game.title.name, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { game.levelXp.toFloat() / game.levelNeed },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Gold,
                trackColor = Color.White.copy(alpha = 0.25f),
                drawStopIndicator = {},
                gapSize = 0.dp,
            )
            Spacer(Modifier.height(6.dp))
            Row {
                Text("${game.levelXp} / ${game.levelNeed} XP", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("今日 +${game.todayXp} XP", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            game.nextTitle?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Lv.${it.minLevel} で「${it.emoji} ${it.name}」",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun MiniStat(emoji: String, value: String, label: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$emoji $value", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BadgeCell(badge: Badge) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (badge.unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.alpha(if (badge.unlocked) 1f else 0.25f)) {
                Text(if (badge.unlocked) badge.emoji else "🔒", fontSize = 30.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                badge.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                color = if (badge.unlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                badge.desc,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                minLines = 2,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
