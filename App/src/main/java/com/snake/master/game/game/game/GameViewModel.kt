package com.snake.master.game.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snake.master.game.game.engine.SnakeEngine
import com.snake.master.game.game.engine.TickResult
import com.snake.master.game.game.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Owns the engine and the game loop; survives rotation. The loop only runs while RUNNING. */
class GameViewModel : ViewModel() {
    private val engine = SnakeEngine()
    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<GameState> = _state.asStateFlow()
    val config = GameConfig()

    private var loop: Job? = null

    fun start() { engine.start(); publish(); startLoop() }
    fun pause() { engine.pause(); publish(); loop?.cancel() }
    fun resume() { engine.resume(); publish(); startLoop() }
    fun restart() { loop?.cancel(); engine.reset(); publish(); start() }
    fun turn(d: Direction) = engine.queueDirection(d)

    private fun startLoop() {
        loop?.cancel()
        loop = viewModelScope.launch {
            while (isActive && engine.state.status == GameStatus.RUNNING) {
                delay(engine.state.tickMs)
                val r = engine.tick()
                publish()
                if (r == TickResult.HIT_WALL || r == TickResult.HIT_SELF) break
            }
        }
    }

    private fun publish() { _state.value = engine.state }
}
