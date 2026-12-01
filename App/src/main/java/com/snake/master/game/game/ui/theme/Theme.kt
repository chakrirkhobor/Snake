package com.snake.master.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Neon palette taken from the concept art: cyan glass snake, magenta glow, red apple. */
object Neon {
    val Background = Color(0xFF05070D)
    val Cyan = Color(0xFF4FE3E0)
    val CyanDeep = Color(0xFF1B9AA6)
    val Magenta = Color(0xFFFF4FD8)
    val Apple = Color(0xFFE5243B)
    val Leaf = Color(0xFF58C46A)
    val Grid = Color(0x334FE3E0)
}

@Composable
fun SnakeMasterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Neon.Cyan, secondary = Neon.Magenta,
            background = Neon.Background, surface = Neon.Background),
        content = content,
    )
}
