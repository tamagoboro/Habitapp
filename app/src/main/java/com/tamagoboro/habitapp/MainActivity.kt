package com.tamagoboro.habitapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamagoboro.habitapp.data.Badge
import com.tamagoboro.habitapp.data.PERFECT_BONUS
import com.tamagoboro.habitapp.data.Titles
import com.tamagoboro.habitapp.ui.AchievementsScreen
import com.tamagoboro.habitapp.ui.CelebrationOverlay
import com.tamagoboro.habitapp.ui.LevelUpOverlay
import com.tamagoboro.habitapp.ui.SkyScreen
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamagoboro.habitapp.ui.DetailScreen
import com.tamagoboro.habitapp.ui.EditHabitDialog
import com.tamagoboro.habitapp.ui.HabitTheme
import com.tamagoboro.habitapp.ui.HomeScreen
import com.tamagoboro.habitapp.ui.MainViewModel
import com.tamagoboro.habitapp.ui.ReminderDialog
import com.tamagoboro.habitapp.work.Scheduler

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)

        setContent {
            HabitTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                var openId by rememberSaveable { mutableStateOf<Long?>(null) }
                var adding by rememberSaveable { mutableStateOf(false) }
                var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
                var settings by rememberSaveable { mutableStateOf(false) }

                val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

                var tab by rememberSaveable { mutableIntStateOf(0) }

                // 演出のきっかけ（アプリを開いている間の変化だけを見る）
                var celebrate by remember { mutableStateOf(false) }
                var levelUp by remember { mutableStateOf<Int?>(null) }
                var newBadges by remember { mutableStateOf<List<Badge>>(emptyList()) }
                var prev by remember { mutableStateOf<Snapshot?>(null) }
                val total = state.habits.size
                val done = state.habits.count { it.stats.doneToday }
                val level = state.game?.level ?: 1
                LaunchedEffect(state.loaded, state.today, done, total, level) {
                    if (!state.loaded) return@LaunchedEffect
                    val p = prev
                    if (p != null) {
                        if (p.day == state.today && p.total == total && total > 0 && p.done < total && done == total) {
                            celebrate = true
                        }
                        if (level > p.level) levelUp = level
                    }
                    prev = Snapshot(state.today, done, total, level)
                }
                LaunchedEffect(state.badges) {
                    if (!state.loaded) return@LaunchedEffect
                    val seen = prefs.seenBadges
                    val fresh = state.badges.filter { it.unlocked && it.id !in seen }
                    if (fresh.isNotEmpty()) {
                        prefs.seenBadges = seen + fresh.map { it.id }
                        newBadges = newBadges + fresh
                    }
                }

                val opened = state.habits.firstOrNull { it.habit.id == openId }
                Box(Modifier.fillMaxSize()) {
                    if (opened != null) {
                        BackHandler { openId = null }
                        DetailScreen(
                            ui = opened,
                            today = state.today,
                            onBack = { openId = null },
                            onToggleDay = { day -> vm.toggle(opened.habit.id, day) },
                            onEdit = { editingId = opened.habit.id },
                            onDelete = { vm.delete(opened.habit); openId = null },
                            onMove = { vm.move(opened.habit.id, it) },
                        )
                    } else {
                        if (tab != 0) BackHandler { tab = 0 }
                        Scaffold(
                            bottomBar = {
                                NavigationBar {
                                    listOf("☀️" to "今日", "🌌" to "星空", "🏆" to "実績").forEachIndexed { i, (icon, label) ->
                                        NavigationBarItem(
                                            selected = tab == i,
                                            onClick = { tab = i },
                                            icon = { Text(icon, fontSize = 20.sp) },
                                            label = { Text(label) },
                                        )
                                    }
                                }
                            },
                        ) { padding ->
                            Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                                when (tab) {
                                    1 -> SkyScreen(state)
                                    2 -> AchievementsScreen(state)
                                    else -> HomeScreen(
                                        state = state,
                                        onToggle = { vm.toggle(it) },
                                        onOpen = { openId = it },
                                        onAdd = { adding = true },
                                        onSettings = { settings = true },
                                    )
                                }
                            }
                        }
                    }

                    if (celebrate) {
                        CelebrationOverlay(bonusXp = PERFECT_BONUS, onDone = { celebrate = false })
                    } else {
                        levelUp?.let { lv ->
                            val title = Titles.last { it.minLevel <= lv }
                            LevelUpOverlay(lv, title, newTitle = title.minLevel == lv, onDone = { levelUp = null })
                        }
                    }
                }

                if (!celebrate && levelUp == null && newBadges.isNotEmpty()) {
                    AlertDialog(
                        onDismissRequest = { newBadges = emptyList() },
                        title = { Text("実績解除！ 🎉") },
                        text = {
                            Column {
                                newBadges.forEach { b ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                        Text(b.emoji, fontSize = 28.sp)
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(b.name, fontWeight = FontWeight.Bold)
                                            Text(b.desc, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { newBadges = emptyList() }) { Text("やった！") } },
                    )
                }

                if (adding) {
                    EditHabitDialog(
                        initial = null,
                        onDismiss = { adding = false },
                        onSave = { name, emoji, color -> vm.add(name, emoji, color); adding = false },
                    )
                }
                val editing = state.habits.firstOrNull { it.habit.id == editingId }?.habit
                if (editing != null) {
                    EditHabitDialog(
                        initial = editing,
                        onDismiss = { editingId = null },
                        onSave = { name, emoji, color ->
                            vm.update(editing.copy(name = name, emoji = emoji, color = color))
                            editingId = null
                        },
                    )
                }
                if (settings) {
                    ReminderDialog(
                        enabled = prefs.reminderEnabled,
                        hour = prefs.reminderHour,
                        minute = prefs.reminderMinute,
                        onDismiss = { settings = false },
                        onSave = { on, h, m ->
                            prefs.reminderEnabled = on
                            prefs.reminderHour = h
                            prefs.reminderMinute = m
                            Scheduler.scheduleReminder(this@MainActivity)
                            if (on && Build.VERSION.SDK_INT >= 33) {
                                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            settings = false
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshDay()
    }
}

private data class Snapshot(val day: Long, val done: Int, val total: Int, val level: Int)
