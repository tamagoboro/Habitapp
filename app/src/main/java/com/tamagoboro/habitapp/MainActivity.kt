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
import androidx.compose.runtime.getValue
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

                val opened = state.habits.firstOrNull { it.habit.id == openId }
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
                    HomeScreen(
                        state = state,
                        onToggle = { vm.toggle(it) },
                        onOpen = { openId = it },
                        onAdd = { adding = true },
                        onSettings = { settings = true },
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
