package com.tamagoboro.habitapp.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** 習慣ごとに選べる色（パステル寄り） */
val HabitColors = listOf(
    Color(0xFFFF8FB1), // ピンク
    Color(0xFFFFA96B), // オレンジ
    Color(0xFFF2BF3F), // きいろ
    Color(0xFF6FD19B), // みどり
    Color(0xFF52C3D3), // みずいろ
    Color(0xFF7AA2FF), // あお
    Color(0xFFB08AFF), // むらさき
    Color(0xFF9C9AB4), // グレー
)

private val Light = lightColorScheme(
    primary = Color(0xFF9A72F0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE3FF),
    onPrimaryContainer = Color(0xFF2E1A5C),
    secondary = Color(0xFFFF8FB1),
    background = Color(0xFFFBF7FF),
    onBackground = Color(0xFF3B3355),
    surface = Color(0xFFFBF7FF),
    onSurface = Color(0xFF3B3355),
    surfaceVariant = Color(0xFFEEE8F7),
    onSurfaceVariant = Color(0xFF8A82A3),
    surfaceContainer = Color(0xFFF4EEFC),
    surfaceContainerHigh = Color(0xFFEFE8FA),
    surfaceContainerHighest = Color(0xFFE9E1F7),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFC4A9FF),
    onPrimary = Color(0xFF2E1A5C),
    primaryContainer = Color(0xFF45357A),
    onPrimaryContainer = Color(0xFFEDE3FF),
    secondary = Color(0xFFFF8FB1),
    background = Color(0xFF17141F),
    onBackground = Color(0xFFECE6F7),
    surface = Color(0xFF17141F),
    onSurface = Color(0xFFECE6F7),
    surfaceVariant = Color(0xFF2A2536),
    onSurfaceVariant = Color(0xFFA9A1C0),
    surfaceContainer = Color(0xFF211D2B),
    surfaceContainerHigh = Color(0xFF2A2536),
    surfaceContainerHighest = Color(0xFF332D40),
)

@Composable
fun HabitTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
