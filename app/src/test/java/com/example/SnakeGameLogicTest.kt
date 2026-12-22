package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.model.ArenaShape
import com.example.data.model.DifficultyPreset
import com.example.data.model.GameMode
import com.example.game.ArenaGeometry
import com.example.game.Direction
import com.example.game.GamePhase
import com.example.game.SnakeEngine
import com.example.game.StepEvent
import com.example.ui.theme.GameThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeGameLogicTest {

    @Test
    fun catalogsContainExactRequiredCountsAndFreeStarters() {
        assertEquals(100, SnakeCatalog.all.size)
        assertEquals(100, FoodCatalog.all.size)
        assertEquals(5, GameThemes.all.size)
        assertEquals(8, ArenaShape.entries.size)

        assertEquals(0L, SnakeCatalog.byId(1).price)
        assertEquals(0L, FoodCatalog.byId(1).price)
        assertEquals(0L, GameThemes.classic.price)
        assertEquals(0L, ArenaShape.SQUARE.price)

        assertEquals(100, SnakeCatalog.all.map { it.id }.toSet().size)
        assertEquals(100, FoodCatalog.all.map { it.id }.toSet().size)
    }

    @Test
    fun allEightShapesHavePlayableCenterSpawnsAndNoObstaclesOnSpawn() {
        for (shape in ArenaShape.entries) {
            val spawn = ArenaGeometry.spawnSnake(GameMode.SHAPED_ARENA, shape)
            assertEquals("Spawn must have 3 segments for $shape", 3, spawn.size)
            for (pt in spawn) {
                assertTrue(
                    "Spawn point $pt must be playable in $shape",
                    ArenaGeometry.isPlayableCell(GameMode.SHAPED_ARENA, shape, pt.x, pt.y)
                )
            }
            assertTrue(
                "Shape $shape must have generous playable cells",
                ArenaGeometry.allPlayableCells(GameMode.SHAPED_ARENA, shape).size >= 100
            )
        }
    }

    @Test
    fun noWallModeWrapsAcrossEdgesWithoutDying() {
        val engine = SnakeEngine(Random(42))
        engine.reset(
            mode = GameMode.NO_WALL,
            shape = ArenaShape.SQUARE,
            difficulty = DifficultyPreset.CLASSIC,
            foodCoinReward = 5,
            foodScoreBonus = 10,
            previousBest = 0,
        )
        var wrappedSeen = false
        repeat(25) {
            val (snap, events) = engine.advanceStep(Color.Red, Color.Yellow)
            assertFalse("Snake must not crash into walls in NO_WALL mode", events.contains(StepEvent.CRASHED))
            if (snap.headWrapped) wrappedSeen = true
        }
        assertTrue("Expected snake to wrap around right edge", wrappedSeen)
    }

    @Test
    fun squareWallModeEndsGameOnBoundaryCollision() {
        val engine = SnakeEngine(Random(7))
        engine.reset(
            mode = GameMode.SQUARE_WALL,
            shape = ArenaShape.SQUARE,
            difficulty = DifficultyPreset.CLASSIC,
            foodCoinReward = 5,
            foodScoreBonus = 10,
            previousBest = 0,
        )
        var crashed = false
        repeat(20) {
            val (snap, events) = engine.advanceStep(Color.Red, Color.Yellow)
            if (events.contains(StepEvent.CRASHED)) {
                assertEquals(GamePhase.GAME_OVER, snap.phase)
                crashed = true
                return@repeat
            }
        }
        assertTrue("Snake must crash into square boundary", crashed)
    }

    @Test
    fun engineBlocksInstant180DegreeReversal() {
        val engine = SnakeEngine(Random(11))
        val initial = engine.reset(
            mode = GameMode.NO_WALL,
            shape = ArenaShape.SQUARE,
            difficulty = DifficultyPreset.CLASSIC,
            foodCoinReward = 5,
            foodScoreBonus = 10,
            previousBest = 0,
        )
        assertEquals(Direction.RIGHT, initial.direction)
        engine.enqueueDirection(Direction.LEFT) // illegal 180 reversal
        val (after, events) = engine.advanceStep(Color.Red, Color.Yellow)
        assertEquals(Direction.RIGHT, after.direction)
        assertFalse(events.contains(StepEvent.CRASHED))
    }
}
