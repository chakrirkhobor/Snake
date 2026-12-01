package com.snake.master.game.game.engine

import com.snake.master.game.game.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class SnakeEngineTest {
    private fun engine(cfg: GameConfig = GameConfig()) = SnakeEngine(cfg, Random(42)).also { it.start() }

    @Test fun movesForwardEachTick() {
        val e = engine(); val head = e.state.snake.first()
        assertEquals(TickResult.MOVED, e.tick())
        assertEquals(Point(head.x + 1, head.y), e.state.snake.first())
        assertEquals(3, e.state.snake.size)
    }

    @Test fun ignoresReverseDirection() {
        val e = engine(); e.queueDirection(Direction.LEFT); e.tick()
        assertEquals(Direction.RIGHT, e.state.direction)
    }

    @Test fun growsAndScoresWhenEating() {
        val e = engine(); val h = e.state.snake.first()
        e.setStateForTest(e.state.copy(food = Point(h.x + 1, h.y)))
        assertEquals(TickResult.ATE, e.tick())
        assertEquals(4, e.state.snake.size); assertEquals(10, e.state.score)
        assertFalse(e.state.food in e.state.snake)
    }

    @Test fun wallCollisionEndsGame() {
        val e = engine(GameConfig(cols = 5, rows = 5)); var r = TickResult.NONE
        repeat(6) { r = e.tick() }
        assertEquals(TickResult.HIT_WALL, r); assertEquals(GameStatus.GAME_OVER, e.state.status)
    }

    @Test fun wrapWallsContinues() {
        val e = engine(GameConfig(cols = 5, rows = 5, wrapWalls = true)); repeat(10) { e.tick() }
        assertEquals(GameStatus.RUNNING, e.state.status)
    }

    @Test fun selfCollisionEndsGame() {
        val e = engine()
        e.setStateForTest(e.state.copy(
            snake = listOf(Point(5,5), Point(5,6), Point(6,6), Point(6,5), Point(6,4), Point(5,4)),
            direction = Direction.UP, food = Point(0, 0)))
        e.queueDirection(Direction.RIGHT)           // head (5,5) -> (6,5) which is body
        assertEquals(TickResult.HIT_SELF, e.tick())
    }

    @Test fun pauseStopsTicksAndResumeRestores() {
        val e = engine(); e.pause()
        assertEquals(TickResult.NONE, e.tick()); e.resume()
        assertEquals(TickResult.MOVED, e.tick())
    }

    @Test fun speedIncreasesGraduallyWithFloor() {
        val cfg = GameConfig(); val e = engine(cfg)
        repeat(100) { i ->
            val h = e.state.snake.first(); val d = e.state.direction
            e.setStateForTest(e.state.copy(food = Point(h.x + d.dx, h.y + d.dy), foodEaten = i))
            if (e.state.snake.first().x in 1..17) e.tick() else e.reset().also { e.start() }
        }
        assertTrue(e.state.tickMs >= cfg.minTickMs)
    }

    @Test fun foodNeverSpawnsOnSnake() {
        repeat(200) { seed ->
            val e = SnakeEngine(GameConfig(cols = 6, rows = 6), Random(seed))
            assertFalse(e.state.food in e.state.snake)
        }
    }
}
