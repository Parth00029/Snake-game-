package com.example.game

import com.example.data.model.ArenaShape
import com.example.data.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class GridPoint(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: Direction): Boolean = dx == -other.dx && dy == -other.dy
}

/**
 * Pure geometric definition for all 8 arena shapes and obstacle maps.
 * Provides consistent cell containment, obstacle lookup, and polygon outlines
 * shared by both collision physics and vector rendering.
 */
object ArenaGeometry {

    fun gridSize(mode: GameMode, shape: ArenaShape): Pair<Int, Int> = when (mode) {
        GameMode.NO_WALL -> 18 to 18
        GameMode.SQUARE_WALL -> 18 to 18
        GameMode.SHAPED_ARENA -> shape.cols to shape.rows
    }

    fun isInsideOuterBoundary(mode: GameMode, shape: ArenaShape, x: Int, y: Int): Boolean {
        val (cols, rows) = gridSize(mode, shape)
        if (x < 0 || y < 0 || x >= cols || y >= rows) return false
        if (mode != GameMode.SHAPED_ARENA) return true

        val cx = (cols - 1) / 2.0
        val cy = (rows - 1) / 2.0
        val nx = (x - cx) / (cols / 2.0) // approx -1..1
        val ny = (y - cy) / (rows / 2.0)

        return when (shape) {
            ArenaShape.SQUARE -> true
            ArenaShape.RECTANGLE -> true
            ArenaShape.PILLAR_CROSS -> true
            ArenaShape.CIRCLE -> hypot(nx, ny) <= 0.94
            ArenaShape.DIAMOND -> (abs(nx) + abs(ny)) <= 1.02
            ArenaShape.OCTAGON -> {
                val ax = abs(nx)
                val ay = abs(ny)
                ax <= 0.96 && ay <= 0.96 && (ax + ay) <= 1.38
            }
            ArenaShape.HEXAGON -> {
                // Flat-top regular hexagon containment
                val ax = abs(nx)
                val ay = abs(ny)
                ay <= 0.89 && (0.866 * ax + 0.5 * ay) <= 0.89
            }
            ArenaShape.TRIANGLE -> {
                // Upright balanced isosceles triangle spanning full height
                val topY = 0.5
                val bottomY = rows - 1.5
                if (y < topY || y > bottomY) return false
                val progress = ((y - topY) / (bottomY - topY)).coerceIn(0.0, 1.0)
                val halfWidth = 1.2 + progress * (cx - 0.6)
                abs(x - cx) <= halfWidth
            }
        }
    }

    fun isObstacleCell(mode: GameMode, shape: ArenaShape, x: Int, y: Int): Boolean {
        if (mode != GameMode.SHAPED_ARENA || shape != ArenaShape.PILLAR_CROSS) return false
        // Symmetrical fortress corner pillars & twin side gates (center lane stays open)
        val pillars = fortressObstacles
        return GridPoint(x, y) in pillars
    }

    val fortressObstacles: Set<GridPoint> = buildSet {
        // 4 corner 2x2 stone bastions
        val corners = listOf(3 to 3, 14 to 3, 3 to 14, 14 to 14)
        for ((ox, oy) in corners) {
            add(GridPoint(ox, oy))
            add(GridPoint(ox + 1, oy))
            add(GridPoint(ox, oy + 1))
            add(GridPoint(ox + 1, oy + 1))
        }
        // Horizontal inner wing bars leaving a wide central cross highway
        listOf(7, 8, 10, 11).forEach { cx ->
            add(GridPoint(cx, 5))
            add(GridPoint(cx, 13))
        }
        // Keep vertical gate blocks balanced
        listOf(7, 11).forEach { cy ->
            add(GridPoint(5, cy))
            add(GridPoint(13, cy))
        }
    }

    fun isPlayableCell(mode: GameMode, shape: ArenaShape, x: Int, y: Int): Boolean {
        return isInsideOuterBoundary(mode, shape, x, y) && !isObstacleCell(mode, shape, x, y)
    }

    fun allPlayableCells(mode: GameMode, shape: ArenaShape): List<GridPoint> {
        val (cols, rows) = gridSize(mode, shape)
        return buildList {
            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    if (isPlayableCell(mode, shape, x, y)) {
                        add(GridPoint(x, y))
                    }
                }
            }
        }
    }

    fun spawnSnake(mode: GameMode, shape: ArenaShape): List<GridPoint> {
        val (cols, rows) = gridSize(mode, shape)
        val startX = cols / 2
        val startY = when {
            mode == GameMode.SHAPED_ARENA && shape == ArenaShape.TRIANGLE -> (rows * 2) / 3
            else -> rows / 2
        }
        val candidates = listOf(
            GridPoint(startX, startY),
            GridPoint(startX - 1, startY),
            GridPoint(startX - 2, startY),
        )
        return if (candidates.all { isPlayableCell(mode, shape, it.x, it.y) }) {
            candidates
        } else {
            val valid = allPlayableCells(mode, shape)
            val center = valid.minByOrNull { hypot((it.x - startX).toDouble(), (it.y - startY).toDouble()) }
                ?: GridPoint(startX, startY)
            listOf(center, GridPoint(center.x - 1, center.y), GridPoint(center.x - 2, center.y))
        }
    }

    /**
     * Normalized polygon vertices in [0f..1f] space matching the exact cell containment shapes.
     */
    fun normalizedPolygon(shape: ArenaShape): List<Pair<Float, Float>> = when (shape) {
        ArenaShape.SQUARE, ArenaShape.RECTANGLE, ArenaShape.PILLAR_CROSS -> listOf(
            0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f
        )
        ArenaShape.CIRCLE -> (0 until 48).map { i ->
            val a = i * (2.0 * PI / 48.0)
            (0.5 + 0.485 * cos(a)).toFloat() to (0.5 + 0.485 * sin(a)).toFloat()
        }
        ArenaShape.DIAMOND -> listOf(
            0.5f to 0.01f, 0.99f to 0.5f, 0.5f to 0.99f, 0.01f to 0.5f
        )
        ArenaShape.OCTAGON -> listOf(
            0.29f to 0.02f, 0.71f to 0.02f,
            0.98f to 0.29f, 0.98f to 0.71f,
            0.71f to 0.98f, 0.29f to 0.98f,
            0.02f to 0.71f, 0.02f to 0.29f,
        )
        ArenaShape.HEXAGON -> {
            val cx = 0.5
            val cy = 0.5
            val rx = 0.49
            val ry = 0.46
            (0 until 6).map { i ->
                val a = i * (PI / 3.0)
                (cx + rx * cos(a)).toFloat() to (cy + ry * sin(a)).toFloat()
            }
        }
        ArenaShape.TRIANGLE -> listOf(
            0.5f to 0.02f, 0.97f to 0.95f, 0.03f to 0.95f
        )
    }
}
