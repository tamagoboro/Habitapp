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
    val group: String,
    val emoji: String,
    val name: String,
    val desc: String,
    val current: Int,
    val target: Int,
) {
    val unlocked: Boolean get() = current >= target
}

private class BadgeDef(
    val id: String,
    val group: String,
    val emoji: String,
    val name: String,
    val desc: String,
    val target: Int,
    val value: (Game) -> Int,
)

private const val G_COUNT = "チェック回数"
private const val G_STREAK = "連続"
private const val G_PERFECT = "ぜんぶ達成"
private const val G_OTHER = "いろいろ"

private val BadgeDefs = listOf(
    BadgeDef("first", G_COUNT, "🌱", "はじめの一歩", "はじめてチェック", 1) { it.totalChecks },
    BadgeDef("c10", G_COUNT, "🍀", "10回", "合計10回チェック", 10) { it.totalChecks },
    BadgeDef("c50", G_COUNT, "🌷", "50回", "合計50回チェック", 50) { it.totalChecks },
    BadgeDef("c100", G_COUNT, "🌻", "100回", "合計100回チェック", 100) { it.totalChecks },
    BadgeDef("c500", G_COUNT, "💐", "500回", "合計500回チェック", 500) { it.totalChecks },
    BadgeDef("c1000", G_COUNT, "🏵️", "1000回", "合計1000回チェック", 1000) { it.totalChecks },
    BadgeDef("s3", G_STREAK, "🔥", "三日坊主こえ", "どれかを3日連続", 3) { it.bestStreak },
    BadgeDef("s7", G_STREAK, "🎇", "1週間", "どれかを7日連続", 7) { it.bestStreak },
    BadgeDef("s14", G_STREAK, "🎆", "2週間", "どれかを14日連続", 14) { it.bestStreak },
    BadgeDef("s30", G_STREAK, "🏅", "1か月", "どれかを30日連続", 30) { it.bestStreak },
    BadgeDef("s100", G_STREAK, "🏆", "100日", "どれかを100日連続", 100) { it.bestStreak },
    BadgeDef("s365", G_STREAK, "👑", "1年", "どれかを365日連続", 365) { it.bestStreak },
    BadgeDef("p1", G_PERFECT, "🌟", "パーフェクト", "1日ぜんぶ達成", 1) { it.perfectDays },
    BadgeDef("p10", G_PERFECT, "💎", "パーフェクト10", "ぜんぶ達成の日が10日", 10) { it.perfectDays },
    BadgeDef("pp7", G_PERFECT, "🌈", "パーフェクト週間", "ぜんぶ達成を7日連続", 7) { it.bestPerfectStreak },
    BadgeDef("pp30", G_PERFECT, "🦄", "パーフェクト月間", "ぜんぶ達成を30日連続", 30) { it.bestPerfectStreak },
    BadgeDef("h5", G_OTHER, "🎒", "よくばり", "習慣を5個つくった", 5) { it.habitCount },
    BadgeDef("h12", G_OTHER, "🧺", "もっとよくばり", "習慣を12個つくった", 12) { it.habitCount },
    BadgeDef("h24", G_OTHER, "🗃️", "フルコース", "習慣を24個つくった", 24) { it.habitCount },
    BadgeDef("back", G_OTHER, "🐣", "おかえり", "3日以上あいても再開", 1) { if (it.comeback) 1 else 0 },
    BadgeDef("lv5", G_OTHER, "⭐", "一番星", "レベル5になった", 5) { it.level },
    BadgeDef("lv10", G_OTHER, "🌠", "流れ星の先へ", "レベル10になった", 10) { it.level },
    BadgeDef("lv20", G_OTHER, "🌌", "天の川", "レベル20になった", 20) { it.level },
)

fun computeBadges(game: Game): List<Badge> =
    BadgeDefs.map { Badge(it.id, it.group, it.emoji, it.name, it.desc, minOf(it.value(game), it.target), it.target) }
