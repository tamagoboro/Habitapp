package com.tamagoboro.habitapp.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.tamagoboro.habitapp.Notifications
import com.tamagoboro.habitapp.Prefs
import com.tamagoboro.habitapp.data.Repository
import com.tamagoboro.habitapp.data.todayEpoch
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object Scheduler {
    private const val MIDNIGHT = "midnight"
    private const val REMINDER = "reminder"

    // 実行中のワーカー自身から REPLACE すると自分がキャンセル扱いになるので、その時は後ろにつなげる
    private fun policy(fromWorker: Boolean) =
        if (fromWorker) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE

    private fun delayUntil(time: LocalTime): Long {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(time)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }

    /** 日付が変わったらウィジェットを更新して「今日」の表示をリセットする */
    fun scheduleMidnight(context: Context, fromWorker: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<MidnightWorker>()
            .setInitialDelay(delayUntil(LocalTime.of(0, 0, 30)), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(MIDNIGHT, policy(fromWorker), request)
    }

    fun scheduleReminder(context: Context, fromWorker: Boolean = false) {
        val prefs = Prefs(context)
        val wm = WorkManager.getInstance(context)
        if (!prefs.reminderEnabled) {
            wm.cancelUniqueWork(REMINDER)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayUntil(LocalTime.of(prefs.reminderHour, prefs.reminderMinute)), TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(REMINDER, policy(fromWorker), request)
    }
}

class MidnightWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Repository(applicationContext).refreshWidget()
        Scheduler.scheduleMidnight(applicationContext, fromWorker = true)
        return Result.success()
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dao = Repository(applicationContext).dao
        val day = todayEpoch()
        val done = dao.checksNow().filter { it.day == day }.map { it.habitId }.toSet()
        val remaining = dao.habitsNow().filter { it.id !in done }
        if (remaining.isNotEmpty()) {
            Notifications.showReminder(applicationContext, remaining.size, remaining.map { "${it.emoji}${it.name}" })
        }
        Scheduler.scheduleReminder(applicationContext, fromWorker = true)
        return Result.success()
    }
}
