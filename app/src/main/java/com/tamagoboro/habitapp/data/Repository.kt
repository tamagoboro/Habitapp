package com.tamagoboro.habitapp.data

import android.content.Context
import com.tamagoboro.habitapp.widget.HabitWidget
import androidx.glance.appwidget.updateAll

/** DB を書き換えたら必ずウィジェットも更新する */
class Repository(private val context: Context) {
    val dao = AppDatabase.get(context).dao()

    suspend fun toggle(habitId: Long, day: Long = todayEpoch()): Boolean {
        val result = dao.toggle(habitId, day)
        refreshWidget()
        return result
    }

    suspend fun add(name: String, emoji: String, color: Int): Boolean {
        if (dao.count() >= MAX_HABITS) return false
        val order = (dao.maxOrder() ?: -1) + 1
        dao.insert(Habit(name = name, emoji = emoji, color = color, sortOrder = order, createdDay = todayEpoch()))
        refreshWidget()
        return true
    }

    suspend fun update(habit: Habit) {
        dao.update(listOf(habit))
        refreshWidget()
    }

    suspend fun delete(habit: Habit) {
        dao.delete(habit)
        refreshWidget()
    }

    /** delta = -1 で上へ、+1 で下へ */
    suspend fun move(habitId: Long, delta: Int) {
        val list = dao.habitsNow().toMutableList()
        val i = list.indexOfFirst { it.id == habitId }
        val j = i + delta
        if (i < 0 || j !in list.indices) return
        val tmp = list[i]
        list[i] = list[j]
        list[j] = tmp
        dao.update(list.mapIndexed { index, h -> h.copy(sortOrder = index) })
        refreshWidget()
    }

    suspend fun refreshWidget() {
        runCatching { HabitWidget().updateAll(context) }
    }
}
