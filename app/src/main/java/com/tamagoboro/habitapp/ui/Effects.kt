package com.tamagoboro.habitapp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamagoboro.habitapp.data.Title
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val Gold = Color(0xFFFFD45C)

/** 5つ角の星を描く */
fun DrawScope.drawStar(center: Offset, radius: Float, color: Color, alpha: Float = 1f, rotationDeg: Float = 0f) {
    val path = Path()
    val inner = radius * 0.45f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else inner
        val a = (rotationDeg - 90f + i * 36f) * (PI / 180f).toFloat()
        val x = center.x + r * cos(a)
        val y = center.y + r * sin(a)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color, alpha = alpha.coerceIn(0f, 1f))
}

/** チェックした瞬間に星がはじける。trigger が増えるたびに再生 */
@Composable
fun StarBurst(trigger: Int, color: Color, modifier: Modifier = Modifier) {
    val p = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            p.snapTo(0f)
            p.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier) {
        val t = p.value
        if (t >= 1f) return@Canvas
        val c = center
        val dist = 18.dp.toPx() + 26.dp.toPx() * t
        for (i in 0 until 8) {
            val a = (i * 45f + 22.5f) * (PI / 180f).toFloat()
            val pos = Offset(c.x + dist * cos(a), c.y + dist * sin(a))
            val col = if (i % 2 == 0) color else Gold
            drawStar(pos, 5.dp.toPx() * (1f - t * 0.5f), col, alpha = 1f - t, rotationDeg = t * 180f)
        }
    }
}

private class Falling(val x: Float, val delay: Float, val speed: Float, val size: Float, val spin: Float, val color: Color, val sway: Float)

/** 今日ぜんぶ達成したときの星のシャワー */
@Composable
fun CelebrationOverlay(bonusXp: Int, onDone: () -> Unit) {
    val p = remember { Animatable(0f) }
    val textScale = remember { Animatable(0.3f) }
    val palette = remember { HabitColors + listOf(Gold, Gold, Color.White) }
    val stars = remember {
        val rnd = Random(System.currentTimeMillis())
        List(70) {
            Falling(
                x = rnd.nextFloat(),
                delay = rnd.nextFloat() * 0.35f,
                speed = 0.8f + rnd.nextFloat() * 0.7f,
                size = 5f + rnd.nextFloat() * 9f,
                spin = (rnd.nextFloat() - 0.5f) * 720f,
                color = palette[rnd.nextInt(palette.size)],
                sway = rnd.nextFloat() * 6f,
            )
        }
    }
    LaunchedEffect(Unit) {
        launch { textScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) }
        p.animateTo(1f, tween(2800, easing = LinearEasing))
        onDone()
    }
    val fade = if (p.value > 0.8f) (1f - p.value) / 0.2f else 1f
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f * fade))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDone() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            for (s in stars) {
                val local = ((p.value - s.delay) / (1f - s.delay)).coerceIn(0f, 1f)
                if (local <= 0f) continue
                val y = -40f + (size.height + 80f) * local * s.speed
                val x = s.x * size.width + sin(local * s.sway * PI.toFloat()) * 30f
                drawStar(Offset(x, y), s.size.dp.toPx() / 2f, s.color, alpha = fade, rotationDeg = s.spin * local)
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(textScale.value).alpha(fade),
        ) {
            Text("✨", fontSize = 56.sp)
            Text("今日ぜんぶ達成！", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text("パーフェクトボーナス +$bonusXp XP", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
        }
    }
}

/** レベルアップ演出 */
@Composable
fun LevelUpOverlay(level: Int, title: Title, newTitle: Boolean, onDone: () -> Unit) {
    val appear = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { spin.animateTo(360f, tween(6000, easing = LinearEasing)) }
        appear.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        delay(2600)
        onDone()
    }
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDone() },
        contentAlignment = Alignment.Center,
    ) {
        // うしろでゆっくり回る光
        Canvas(Modifier.size(320.dp).rotate(spin.value).alpha(appear.value.coerceIn(0f, 1f))) {
            val c = center
            for (i in 0 until 12) {
                rotate(i * 30f, c) {
                    drawRect(
                        color = Gold.copy(alpha = 0.18f),
                        topLeft = Offset(c.x - 10.dp.toPx(), 0f),
                        size = androidx.compose.ui.geometry.Size(20.dp.toPx(), c.y),
                    )
                }
            }
            for (i in 0 until 6) {
                val a = (i * 60f) * (PI / 180f).toFloat()
                drawStar(Offset(c.x + 130.dp.toPx() * cos(a), c.y + 130.dp.toPx() * sin(a)), 9.dp.toPx(), Gold)
            }
        }
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.scale(appear.value),
        ) {
            Column(Modifier.padding(horizontal = 36.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LEVEL UP!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Lv.$level", fontSize = 52.sp, fontWeight = FontWeight.Bold)
                if (newTitle) {
                    Text("新しい称号", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${title.emoji} ${title.name}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
