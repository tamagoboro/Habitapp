package com.tamagoboro.habitapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tamagoboro.habitapp.data.Badge
import com.tamagoboro.habitapp.data.Game
import com.tamagoboro.habitapp.data.Habit
import com.tamagoboro.habitapp.data.computeBadges
import com.tamagoboro.habitapp.data.computeGame
import com.tamagoboro.habitapp.data.Repository
import com.tamagoboro.habitapp.data.Stats
import com.tamagoboro.habitapp.data.computeStats
import com.tamagoboro.habitapp.data.groupChecks
import com.tamagoboro.habitapp.data.todayEpoch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitUi(
    val habit: Habit,
    val stats: Stats,
    val days: Set<Long>,
)

data class UiState(
    val loaded: Boolean = false,
    val today: Long = todayEpoch(),
    val habits: List<HabitUi> = emptyList(),
    val game: Game? = null,
    val badges: List<Badge> = emptyList(),
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val day = MutableStateFlow(todayEpoch())

    val state: StateFlow<UiState> = combine(repo.dao.habits(), repo.dao.checks(), day) { habits, checks, today ->
        val byHabit = groupChecks(checks)
        val game = computeGame(habits, checks, today)
        UiState(
            loaded = true,
            today = today,
            game = game,
            badges = computeBadges(game),
            habits = habits.map { h ->
                val days = byHabit[h.id] ?: emptySet()
                HabitUi(h, computeStats(days, today), days)
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    /** 画面に戻ってきたとき、日付が変わっていたら更新 */
    fun refreshDay() {
        day.value = todayEpoch()
    }

    fun toggle(habitId: Long, day: Long = this.day.value) = viewModelScope.launch { repo.toggle(habitId, day) }
    fun add(name: String, emoji: String, color: Int) = viewModelScope.launch { repo.add(name, emoji, color) }
    fun update(habit: Habit) = viewModelScope.launch { repo.update(habit) }
    fun delete(habit: Habit) = viewModelScope.launch { repo.delete(habit) }
    fun move(habitId: Long, delta: Int) = viewModelScope.launch { repo.move(habitId, delta) }
}
