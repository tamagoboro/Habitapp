package com.tamagoboro.habitapp

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.tamagoboro.habitapp.data.Check
import com.tamagoboro.habitapp.data.Habit
import com.tamagoboro.habitapp.data.computeBadges
import com.tamagoboro.habitapp.data.computeGame
import com.tamagoboro.habitapp.data.computeStats
import com.tamagoboro.habitapp.ui.AchievementsScreen
import com.tamagoboro.habitapp.ui.DetailScreen
import com.tamagoboro.habitapp.ui.HabitTheme
import com.tamagoboro.habitapp.ui.HabitUi
import com.tamagoboro.habitapp.ui.HomeScreen
import com.tamagoboro.habitapp.ui.SkyScreen
import com.tamagoboro.habitapp.ui.UiState
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/** 見た目確認用のスクリーンショット（CI で撮って screenshots ブランチに置く） */
class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6, maxPercentDifference = 100.0)

    private val today = LocalDate.of(2026, 12, 4).toEpochDay()

    private fun sample(): UiState {
        val habits = listOf(
            Habit(1, "英単語 10個", "📚", 6, 0, today - 60),
            Habit(2, "筋トレ", "💪", 0, 1, today - 60),
            Habit(3, "水を2L飲む", "💧", 4, 2, today - 60),
            Habit(4, "イラスト練習", "🎨", 2, 3, today - 30),
            Habit(5, "早く寝る", "🌙", 5, 4, today - 20),
            Habit(6, "日記", "✍️", 3, 5, today - 10),
        )
        val pattern = mapOf(
            1L to (0L..40L).filter { it % 9 != 4L },
            2L to (0L..12L).toList() + (20L..30L),
            3L to (1L..25L).filter { it % 3 != 0L },
            4L to (0L..6L).toList(),
            5L to listOf(2L, 3L, 5L, 8L),
            6L to listOf(1L, 2L),
        )
        val checks = pattern.flatMap { (id, ago) -> ago.map { Check(id, today - it) } }
        val byHabit = checks.groupBy({ it.habitId }, { it.day }).mapValues { it.value.toSet() }
        val game = computeGame(habits, checks, today)
        return UiState(
            loaded = true,
            today = today,
            habits = habits.map { HabitUi(it, computeStats(byHabit[it.id] ?: emptySet(), today), byHabit[it.id] ?: emptySet()) },
            game = game,
            badges = computeBadges(game),
        )
    }

    @Test fun home() = paparazzi.snapshot {
        HabitTheme { HomeScreen(sample(), {}, {}, {}, {}) }
    }

    @Test fun homeEmpty() = paparazzi.snapshot {
        HabitTheme { HomeScreen(UiState(loaded = true, today = today), {}, {}, {}, {}) }
    }

    @Test fun sky() = paparazzi.snapshot {
        HabitTheme { SkyScreen(sample()) }
    }

    @Test fun achievements() = paparazzi.snapshot {
        HabitTheme { AchievementsScreen(sample()) }
    }

    @Test fun detail() = paparazzi.snapshot {
        val s = sample()
        HabitTheme { DetailScreen(s.habits[0], today, {}, {}, {}, {}, {}) }
    }
}
