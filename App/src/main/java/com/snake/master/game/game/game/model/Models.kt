package com.snake.master.game.game.model

/** A cell on the board grid. */
data class Point(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    val opposite: Direction
        get() = when (this) { UP -> DOWN; DOWN -> UP; LEFT -> RIGHT; RIGHT -> LEFT }
}

enum class GameStatus { READY, RUNNING, PAUSED, GAME_OVER, WON }

/** Tunable rules. Each game mode will supply its own config in later phases. */
data class GameConfig(
    val cols: Int = 20,
    val rows: Int = 28,
    val wrapWalls: Boolean = false,
    val pointsPerFood: Int = 10,
    val initialTickMs: Long = 180,
    val minTickMs: Long = 70,
    val speedUpEveryFoods: Int = 5,
    val speedUpStepMs: Long = 8,
    val initialLength: Int = 3,
)

/** Immutable snapshot of a game; the UI renders this. [snake] head is first. */
data class GameState(
    val snake: List<Point>,
    val direction: Direction,
    val food: Point?,
    val score: Int,
    val foodEaten: Int,
    val status: GameStatus,
    val tickMs: Long,
)
