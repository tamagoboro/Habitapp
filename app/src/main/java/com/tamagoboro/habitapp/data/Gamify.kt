package com.tamagoboro.habitapp.data

/**
 * ゲーム要素。保存はせず、チェック履歴から毎回計算する（過去を直しても矛盾しない）。
 *
 * XP：1回チェック 10 ＋ 連続ボーナス（連続日数-1、最大+10）
 *     その日にある習慣をぜんぶやった日（パーフェクト）は +30
 */
data class Game(
    val xp: Int,
    val level: Int,
    val levelXp: Int,
    val levelNeed: Int,
    val title: Title,
    val nextTitle: Title?,
    val totalChecks: Int,
    val perfectDays: Int,
    val bestPerfectStreak: Int,
    val bestStreak: Int,
    val habitCount: Int,
    val comeback: Boolean,
    val todayXp: Int,
)

data class Title(val minLevel: Int, val emoji: String, val name: String)

val Titles = listOf(
    Title(1, "✧", "ちいさな星くず"),
    Title(3, "✦", "きらめく星"),
    Title(5, "⭐", "一番星"),
    Title(8, "🌠", "流れ星"),
    Title(12, "🌙", "月の友だち"),
    Title(16, "✨", "星座のあるじ"),
    Title(20, "🌌", "天の川"),
    Title(25, "🪐", "銀河の守り人"),
    Title(35, "💫", "宇宙そのもの"),
)

fun needForLevel(level: Int) = 100 + 50 * (level - 1)

const val PERFECT_BONUS = 30

fun checkXp(run: Int) = 10 + minOf(run - 1, 10)

fun computeGame(habits: List<Habit>, checks: List<Check>, today: Long): Game {
    val byHabit = checks.groupBy({ it.habitId }, { it.day }).mapValues { it.value.sorted() }
    var xp = 0
    var todayXp = 0
    var bestStreak = 0
    var comeback = false
    for ((_, days) in byHabit) {
        var run = 0
        var prev = Long.MIN_VALUE
        for (d in days) {
            if (prev != Long.MIN_VALUE && d - prev >= 4) comeback = true
            run = if (d == prev + 1) run + 1 else 1
            prev = d
            val gain = checkXp(run)
            xp += gain
            if (d == today) todayXp += gain
            if (run > bestStreak) bestStreak = run
        }
    }

    val byDay = checks.groupBy({ it.day }, { it.habitId }).mapValues { it.value.toSet() }
    val perfect = byDay.filter { (day, ids) ->
        val existing = habits.filter { it.createdDay <= day }
        existing.isNotEmpty() && existing.all { it.id in ids }
    }.keys.sorted()
    xp += perfect.size * PERFECT_BONUS
    if (today in perfect) todayXp += PERFECT_BONUS

    var bestPerfect = 0
    var run = 0
    var prev = Long.MIN_VALUE
    for (d in perfect) {
        run = if (d == prev + 1) run + 1 else 1
        prev = d
        if (run > bestPerfect) bestPerfect = run
    }

    var level = 1
    var base = 0
    while (xp >= base + needForLevel(level)) {
        base += needForLevel(level)
        level++
    }
    val title = Titles.last { it.minLevel <= level }
    val next = Titles.firstOrNull { it.minLevel > level }

    return Game(
        xp = xp,
        level = level,
        levelXp = xp - base,
        levelNeed = needForLevel(level),
        title = title,
        nextTitle = next,
        totalChecks = checks.size,
        perfectDays = perfect.size,
        bestPerfectStreak = bestPerfect,
        bestStreak = bestStreak,
        habitCount = habits.size,
        comeback = comeback,
        todayXp = todayXp,
    )
}

data class Badge(
    val id: String,
    val emoji: String,
    val name: String,
    val desc: String,
    val unlocked: Boolean,
)

private class BadgeDef(val id: String, val emoji: String, val name: String, val desc: String, val test: (Game) -> Boolean)

private val BadgeDefs = listOf(
    BadgeDef("first", "🌱", "はじめの一歩", "はじめてチェックした") { it.totalChecks >= 1 },
    BadgeDef("c10", "🍀", "10回チェック", "合計10回チェック") { it.totalChecks >= 10 },
    BadgeDef("c50", "🌷", "50回チェック", "合計50回チェック") { it.totalChecks >= 50 },
    BadgeDef("c100", "🌻", "100回チェック", "合計100回チェック") { it.totalChecks >= 100 },
    BadgeDef("c500", "💐", "500回チェック", "合計500回チェック") { it.totalChecks >= 500 },
    BadgeDef("c1000", "🏵️", "1000回チェック", "合計1000回チェック") { it.totalChecks >= 1000 },
    BadgeDef("s3", "🔥", "三日坊主こえ", "どれかを3日連続") { it.bestStreak >= 3 },
    BadgeDef("s7", "🎇", "1週間つづいた", "どれかを7日連続") { it.bestStreak >= 7 },
    BadgeDef("s14", "🎆", "2週間つづいた", "どれかを14日連続") { it.bestStreak >= 14 },
    BadgeDef("s30", "🏅", "1か月つづいた", "どれかを30日連続") { it.bestStreak >= 30 },
    BadgeDef("s100", "🏆", "100日つづいた", "どれかを100日連続") { it.bestStreak >= 100 },
    BadgeDef("s365", "👑", "1年つづいた", "どれかを365日連続") { it.bestStreak >= 365 },
    BadgeDef("p1", "🌟", "パーフェクト", "1日ぜんぶ達成") { it.perfectDays >= 1 },
    BadgeDef("p10", "💎", "パーフェクト10", "ぜんぶ達成した日が10日") { it.perfectDays >= 10 },
    BadgeDef("pp7", "🌈", "パーフェクト週間", "ぜんぶ達成を7日連続") { it.bestPerfectStreak >= 7 },
    BadgeDef("pp30", "🦄", "パーフェクト月間", "ぜんぶ達成を30日連続") { it.bestPerfectStreak >= 30 },
    BadgeDef("h5", "🎒", "よくばり", "習慣を5個つくった") { it.habitCount >= 5 },
    BadgeDef("h12", "🧺", "もっとよくばり", "習慣を12個つくった") { it.habitCount >= 12 },
    BadgeDef("h24", "🗃️", "フルコース", "習慣を24個つくった") { it.habitCount >= 24 },
    BadgeDef("back", "🐣", "おかえり", "3日以上あいても、また再開した") { it.comeback },
    BadgeDef("lv5", "⭐", "一番星", "レベル5になった") { it.level >= 5 },
    BadgeDef("lv10", "🌠", "流れ星の先へ", "レベル10になった") { it.level >= 10 },
    BadgeDef("lv20", "🌌", "天の川", "レベル20になった") { it.level >= 20 },
)

fun computeBadges(game: Game): List<Badge> =
    BadgeDefs.map { Badge(it.id, it.emoji, it.name, it.desc, it.test(game)) }
