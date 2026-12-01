package com.snake.master.game.game.engine

import com.snake.master.game.game.model.*
import kotlin.random.Random

/**
 * Pure-Kotlin snake rules (no Android dependencies, fully unit-testable).
 * The caller drives it by invoking [tick] at the interval given by [GameState.tickMs].
 */
class SnakeEngine(
    private val config: GameConfig = GameConfig(),
    private val random: Random = Random.Default,
) {
    /** Buffered turns (max 2) so quick swipes between ticks are kept in order but not spammed. */
    private val inputQueue = ArrayDeque<Direction>()

    var state: GameState = newState()
        private set

    fun reset() { inputQueue.clear(); state = newState() }

    fun start() { if (state.status == GameStatus.READY) state = state.copy(status = GameStatus.RUNNING) }
    fun pause() { if (state.status == GameStatus.RUNNING) state = state.copy(status = GameStatus.PAUSED) }
    fun resume() { if (state.status == GameStatus.PAUSED) state = state.copy(status = GameStatus.RUNNING) }

    /** Queues a turn. Ignores repeats and 180° reversals relative to the last queued direction. */
    fun queueDirection(d: Direction) {
        if (state.status != GameStatus.RUNNING && state.status != GameStatus.READY) return
        val last = inputQueue.lastOrNull() ?: state.direction
        if (d == last || d == last.opposite) return
        if (inputQueue.size < MAX_QUEUED) inputQueue.addLast(d)
    }

    /** Advances one step. Returns what happened so the UI can play sounds/effects. */
    fun tick(): TickResult {
        val s = state
        if (s.status != GameStatus.RUNNING) return TickResult.NONE

        val dir = inputQueue.removeFirstOrNull() ?: s.direction
        val head = s.snake.first()
        var next = Point(head.x + dir.dx, head.y + dir.dy)

        if (config.wrapWalls) {
            next = Point(Math.floorMod(next.x, config.cols), Math.floorMod(next.y, config.rows))
        } else if (next.x !in 0 until config.cols || next.y !in 0 until config.rows) {
            state = s.copy(direction = dir, status = GameStatus.GAME_OVER)
            return TickResult.HIT_WALL
        }

        val eats = next == s.food
        // When not eating the tail cell is vacated this tick, so moving into it is legal.
        val body = if (eats) s.snake else s.snake.dropLast(1)
        if (next in body) {
            state = s.copy(direction = dir, status = GameStatus.GAME_OVER)
            return TickResult.HIT_SELF
        }

        val newSnake = listOf(next) + body
        if (!eats) {
            state = s.copy(snake = newSnake, direction = dir)
            return TickResult.MOVED
        }

        val eaten = s.foodEaten + 1
        val food = spawnFood(newSnake)
        state = s.copy(
            snake = newSnake,
            direction = dir,
            food = food,
            score = s.score + config.pointsPerFood,
            foodEaten = eaten,
            tickMs = tickFor(eaten),
            status = if (food == null) GameStatus.WON else s.status,
        )
        return TickResult.ATE
    }

    private fun tickFor(eaten: Int): Long =
        (config.initialTickMs - (eaten / config.speedUpEveryFoods) * config.speedUpStepMs)
            .coerceAtLeast(config.minTickMs)

    /** Picks a random free cell; null if the board is full. Never lands on the snake. */
    private fun spawnFood(snake: List<Point>): Point? {
        val occupied = snake.toHashSet()
        val free = ArrayList<Point>()
        for (y in 0 until config.rows) for (x in 0 until config.cols) {
            val p = Point(x, y)
            if (p !in occupied) free.add(p)
        }
        return if (free.isEmpty()) null else free[random.nextInt(free.size)]
    }

    private fun newState(): GameState {
        val cx = config.cols / 2
        val cy = config.rows / 2
        val snake = List(config.initialLength) { Point(cx - it, cy) }
        return GameState(snake, Direction.RIGHT, spawnFood(snake), 0, 0, GameStatus.READY, config.initialTickMs)
    }

    /** Test hook: replace state directly. */
    internal fun setStateForTest(s: GameState) { inputQueue.clear(); state = s }

    private companion object { const val MAX_QUEUED = 2 }
}

enum class TickResult { NONE, MOVED, ATE, HIT_WALL, HIT_SELF }
