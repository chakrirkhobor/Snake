package com.snake.master.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snake.master.game.game.GameViewModel
import com.snake.master.game.game.model.Direction
import com.snake.master.game.game.model.GameStatus
import com.snake.master.game.ui.theme.Neon
import kotlin.math.abs

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    // Auto-pause when the app goes to the background.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) vm.pause() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    Column(
        Modifier.fillMaxSize().background(Neon.Background).systemBarsPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("SCORE ${s.score}", color = Neon.Magenta, fontSize = 24.sp,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Board(vm, s)
            when (s.status) {
                GameStatus.READY -> Button(onClick = vm::start) { Text("Play") }
                GameStatus.PAUSED -> Button(onClick = vm::resume) { Text("Resume") }
                GameStatus.GAME_OVER, GameStatus.WON -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (s.status == GameStatus.WON) "YOU WIN" else "GAME OVER",
                        color = Neon.Magenta, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = vm::restart) { Text("Play again") }
                }
                else -> {}
            }
        }
        if (s.status == GameStatus.RUNNING) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = vm::pause) { Text("Pause") }
        }
    }
}

@Composable
private fun Board(vm: GameViewModel, s: com.snake.master.game.game.model.GameState) {
    val cols = vm.config.cols; val rows = vm.config.rows
    Canvas(
        Modifier
            .aspectRatio(cols / rows.toFloat())
            .fillMaxHeight()
            .pointerInput(Unit) {
                var dx = 0f; var dy = 0f
                detectDragGestures(
                    onDragStart = { dx = 0f; dy = 0f },
                    onDrag = { change, drag ->
                        change.consume(); dx += drag.x; dy += drag.y
                        val threshold = 36f
                        if (abs(dx) > threshold || abs(dy) > threshold) {
                            vm.turn(if (abs(dx) > abs(dy)) (if (dx > 0) Direction.RIGHT else Direction.LEFT)
                                    else (if (dy > 0) Direction.DOWN else Direction.UP))
                            dx = 0f; dy = 0f   // allow chained swipes without lifting the finger
                        }
                    },
                )
            }
    ) {
        val cell = size.width / cols
        // grid
        for (i in 0..cols) drawLine(Neon.Grid, Offset(i * cell, 0f), Offset(i * cell, size.height), 1f)
        for (j in 0..rows) drawLine(Neon.Grid, Offset(0f, j * cell), Offset(size.width, j * cell), 1f)
        drawRoundRect(Neon.Magenta, size = size, cornerRadius = CornerRadius(8f), style = Stroke(4f))

        // food: apple body + leaf
        s.food?.let { f ->
            val c = Offset((f.x + 0.5f) * cell, (f.y + 0.55f) * cell)
            drawCircle(Neon.Apple, cell * 0.4f, c)
            drawCircle(Neon.Leaf, cell * 0.12f, Offset(c.x + cell * 0.15f, c.y - cell * 0.4f))
        }

        // snake: glassy cyan segments, head brighter
        s.snake.forEachIndexed { i, p ->
            val inset = cell * 0.08f
            val tl = Offset(p.x * cell + inset, p.y * cell + inset)
            val sz = Size(cell - 2 * inset, cell - 2 * inset)
            val brush = Brush.linearGradient(
                listOf(if (i == 0) Neon.Cyan else Neon.Cyan.copy(alpha = 0.75f), Neon.CyanDeep.copy(alpha = 0.85f)),
                start = tl, end = Offset(tl.x + sz.width, tl.y + sz.height))
            drawRoundRect(brush, tl, sz, CornerRadius(cell * 0.3f))
        }
    }
}
