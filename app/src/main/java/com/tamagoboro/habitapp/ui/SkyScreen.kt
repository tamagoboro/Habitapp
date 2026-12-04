package com.tamagoboro.habitapp.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

private class SkyStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val color: Color,
    val phase: Float,
    val speed: Float,
    /** 0 = 今日, 大きいほど昔 */
    val age: Long,
)

private val SkyTop = Color(0xFF0B1030)
private val SkyMid = Color(0xFF1D1747)
private val SkyBottom = Color(0xFF3E2766)

/**
 * チェック1回 = 星1個。やればやるほど夜空が埋まっていく。
 * 星の位置は (習慣, 日付) から決まるので、毎回同じ場所に光る。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkyScreen(state: UiState, modifier: Modifier = Modifier) {
    val stars = remember(state.habits, state.today) {
        state.habits.flatMap { ui ->
            val base = HabitColors.getOrElse(ui.habit.color) { HabitColors[0] }
            ui.days.map { day ->
                val rnd = Random(ui.habit.id * 1_000_003L + day * 7_919L)
                val age = state.today - day
                SkyStar(
                    x = rnd.nextFloat(),
                    y = 0.16f + rnd.nextFloat() * 0.64f,
                    radius = 1.5f + rnd.nextFloat() * 1.9f,
                    color = lerp(base, Color.White, 0.35f + rnd.nextFloat() * 0.3f),
                    phase = rnd.nextFloat() * 6.28f,
                    speed = 0.8f + rnd.nextFloat() * 1.8f,
                    age = age,
                )
            }
        }
    }
    val dust = remember {
        val rnd = Random(42)
        List(90) { Offset(rnd.nextFloat(), rnd.nextFloat()) to (0.5f + rnd.nextFloat()) }
    }
    val time by rememberInfiniteTransition(label = "sky").animateFloat(
        initialValue = 0f,
        targetValue = 3600f,
        animationSpec = infiniteRepeatable(tween(3_600_000, easing = LinearEasing)),
        label = "t",
    )
    val game = state.game

    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 天の川
            rotate(-28f, pivot = center) {
                val band = h * 0.16f
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x1FB9A6FF), Color(0x2EFFC6E0), Color(0x1FB9A6FF), Color.Transparent),
                        startY = center.y - band,
                        endY = center.y + band,
                    ),
                    topLeft = Offset(-w, center.y - band),
                    size = Size(w * 3f, band * 2f),
                )
            }
            // 三日月
            val moon = Offset(w * 0.84f, h * 0.085f)
            val mr = 18.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x40FFF3C4), Color(0x14FFF3C4), Color.Transparent),
                    center = moon,
                    radius = mr * 3.5f,
                ),
                radius = mr * 3.5f,
                center = moon,
            )
            val crescent = Path().apply {
                op(
                    Path().apply { addOval(Rect(moon, mr)) },
                    Path().apply { addOval(Rect(moon + Offset(mr * 0.55f, -mr * 0.3f), mr * 0.92f)) },
                    PathOperation.Difference,
                )
            }
            drawPath(crescent, Color(0xFFFFF3C4))
            for ((p, s) in dust) {
                drawCircle(Color.White, radius = s, center = Offset(p.x * w, p.y * h), alpha = 0.18f)
            }
            for (s in stars) {
                val twinkle = 0.65f + 0.35f * sin(time * s.speed + s.phase)
                val c = Offset(s.x * w, s.y * h)
                val r = s.radius.dp.toPx()
                when {
                    s.age == 0L -> {
                        // 今日の星は大きくキラキラ
                        drawCircle(s.color, radius = r * 6f, center = c, alpha = 0.18f * twinkle)
                        drawStar(c, r * 3.4f, s.color, alpha = twinkle, rotationDeg = time * 20f)
                    }
                    s.age < 7 -> {
                        drawCircle(s.color, radius = r * 3.5f, center = c, alpha = 0.12f * twinkle)
                        drawStar(c, r * 2.2f, s.color, alpha = 0.9f * twinkle)
                    }
                    else -> {
                        drawCircle(s.color, radius = r * 2.5f, center = c, alpha = 0.08f * twinkle)
                        drawCircle(s.color, radius = r, center = c, alpha = 0.85f * twinkle)
                    }
                }
            }
            // ときどき流れ星
            if (stars.isNotEmpty()) {
                val period = 9f
                val cycle = floor(time / period)
                val ph = (time - cycle * period) / period
                if (ph < 0.12f) {
                    val rnd = Random(cycle.toInt())
                    val start = Offset(w * (0.3f + rnd.nextFloat() * 0.7f), h * (0.08f + rnd.nextFloat() * 0.3f))
                    val dir = Offset(-w * 0.45f, h * 0.22f)
                    val k = ph / 0.12f
                    val head = start + dir * k
                    val tail = start + dir * maxOf(0f, k - 0.35f)
                    drawLine(
                        brush = Brush.linearGradient(listOf(Color.Transparent, Color.White), start = tail, end = head),
                        start = tail,
                        end = head,
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        alpha = 1f - k * 0.6f,
                    )
                    drawCircle(Color.White, radius = 2.5.dp.toPx(), center = head, alpha = 1f - k * 0.6f)
                }
            }
        }

        Column(Modifier.statusBarsPadding().padding(20.dp)) {
            Text("✦ わたしの星空", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                buildString {
                    append("星 ${stars.size} 個")
                    if (game != null) append("　・　Lv.${game.level} ${game.title.emoji} ${game.title.name}")
                },
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
            )
        }

        if (stars.isEmpty()) {
            Text(
                "習慣をチェックするたびに\nここに星がひとつ増えていくよ ✧",
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        FlowRow(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            state.habits.forEach { ui ->
                val c = HabitColors.getOrElse(ui.habit.color) { HabitColors[0] }
                Text(
                    "${ui.habit.emoji} ${ui.days.size}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(CircleShape).background(c.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
