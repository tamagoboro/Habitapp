package com.tamagoboro.habitapp.data

import java.time.LocalDate

fun todayEpoch(): Long = LocalDate.now().toEpochDay()

data class Stats(
    /** 今の連続日数。今日まだでも昨日までつながっていれば数える */
    val current: Int,
    val best: Int,
    val total: Int,
    val doneToday: Boolean,
)

fun computeStats(days: Set<Long>, today: Long): Stats {
    val doneToday = today in days
    var current = 0
    var d = if (doneToday) today else today - 1
    while (d in days) {
        current++
        d--
    }
    var best = 0
    var run = 0
    var prev = Long.MIN_VALUE
    for (day in days.sorted()) {
        run = if (day == prev + 1) run + 1 else 1
        if (run > best) best = run
        prev = day
    }
    return Stats(current, best, days.size, doneToday)
}

fun groupChecks(checks: List<Check>): Map<Long, Set<Long>> =
    checks.groupBy({ it.habitId }, { it.day }).mapValues { it.value.toSet() }
