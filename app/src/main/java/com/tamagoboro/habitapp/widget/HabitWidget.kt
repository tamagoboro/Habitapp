package com.tamagoboro.habitapp.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.GridCells
import androidx.glance.appwidget.lazy.LazyVerticalGrid
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.tamagoboro.habitapp.MainActivity
import com.tamagoboro.habitapp.data.AppDatabase
import com.tamagoboro.habitapp.data.Habit
import com.tamagoboro.habitapp.data.Repository
import com.tamagoboro.habitapp.data.computeStats
import com.tamagoboro.habitapp.data.groupChecks
import com.tamagoboro.habitapp.data.todayEpoch
import com.tamagoboro.habitapp.ui.HabitColors

private val KeyHabitId = ActionParameters.Key<Long>("habitId")

private val Bg = Color(0xFFFBF7FF)
private val Ink = Color(0xFF3B3355)
private val Sub = Color(0xFF8A82A3)
private val Off = Color(0xFFEEE8F7)

class HabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = AppDatabase.get(context).dao()
        val day = todayEpoch()
        provideContent {
            val habits by dao.habits().collectAsState(initial = emptyList())
            val checks by dao.checks().collectAsState(initial = emptyList())
            val byHabit = groupChecks(checks)
            val items = habits.map { h -> h to computeStats(byHabit[h.id] ?: emptySet(), day) }
            Content(items.map { (h, s) -> Tile(h, s.doneToday, s.current) })
        }
    }
}

private data class Tile(val habit: Habit, val done: Boolean, val streak: Int)

@Composable
private fun Content(tiles: List<Tile>) {
    val done = tiles.count { it.done }
    Column(
        modifier = GlanceModifier.fillMaxSize().background(Bg).cornerRadius(20.dp).padding(8.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 6.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (tiles.isNotEmpty() && done == tiles.size) "今日ぜんぶ達成 ✨" else "今日の習慣",
                style = TextStyle(color = ColorProvider(Ink), fontSize = 14.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = "$done / ${tiles.size}",
                style = TextStyle(color = ColorProvider(Sub), fontSize = 13.sp, fontWeight = FontWeight.Bold),
            )
        }
        if (tiles.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                Text("アプリで習慣を追加してね", style = TextStyle(color = ColorProvider(Sub), fontSize = 13.sp))
            }
        } else {
            LazyVerticalGrid(gridCells = GridCells.Fixed(2)) {
                items(tiles, itemId = { it.habit.id }) { tile -> TileView(tile) }
            }
        }
    }
}

@Composable
private fun TileView(tile: Tile) {
    val color = HabitColors.getOrElse(tile.habit.color) { HabitColors[0] }
    Box(modifier = GlanceModifier.fillMaxWidth().padding(3.dp)) {
        Row(
            modifier = GlanceModifier.fillMaxWidth()
                .background(if (tile.done) color else Off)
                .cornerRadius(14.dp)
                .padding(horizontal = 8.dp, vertical = 9.dp)
                .clickable(actionRunCallback<ToggleAction>(actionParametersOf(KeyHabitId to tile.habit.id))),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tile.habit.emoji, style = TextStyle(fontSize = 15.sp))
            Spacer(GlanceModifier.width(5.dp))
            Text(
                text = tile.habit.name,
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = ColorProvider(if (tile.done) Color.White else Ink),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            if (tile.streak > 0) {
                Text(
                    text = "🔥${tile.streak}",
                    style = TextStyle(
                        color = ColorProvider(if (tile.done) Color.White else Sub),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

class ToggleAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[KeyHabitId] ?: return
        Repository(context).toggle(id)
    }
}

class HabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitWidget()
}
