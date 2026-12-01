package com.snake.master.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.snake.master.game.ui.screens.GameScreen
import com.snake.master.game.ui.theme.SnakeMasterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SnakeMasterTheme { GameScreen() } }
    }
}
