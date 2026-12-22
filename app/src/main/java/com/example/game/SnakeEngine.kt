package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.model.ArenaShape
import com.example.data.model.DifficultyPreset
import com.example.data.model.GameMode
import kotlin.math.max
import kotlin.random.Random

enum class GamePhase {
    READY,
    PLAYING,
    PAUSED,
    GAME_OVER,
}

data class Particle(
    val x: Float, // grid coordinates
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float, // 0..1
    val size: Float,
)

data class FloatingPopup(
    val id: Long,
    val x: Float, // grid coordinates
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float, // 0..1
)

enum class StepEvent {
    MOVED,
    ATE_FOOD,
    ATE_BONUS,
    LEVEL_UP,
    CRASHED,
}

data class GameSnapshot(
    val phase: GamePhase = GamePhase.READY,
    val mode: GameMode = GameMode.NO_WALL,
    val shape: ArenaShape = ArenaShape.SQUARE,
    val difficulty: DifficultyPreset = DifficultyPreset.CLASSIC,
    val cols: Int = 18,
    val rows: Int = 18,
    val snake: List<GridPoint> = listOf(GridPoint(9, 9), GridPoint(8, 9), GridPoint(7, 9)),
    val prevSnake: List<GridPoint> = listOf(GridPoint(9, 9), GridPoint(8, 9), GridPoint(7, 9)),
    val direction: Direction = Direction.RIGHT,
    val headWrapped: Boolean = false,
    val food: GridPoint = GridPoint(13, 9),
    val bonusFood: GridPoint? = null,
    val bonusTicksLeft: Int = 0,
    val score: Int = 0,
    val coinsEarned: Int = 0,
    val foodCollected: Int = 0,
    val level: Int = 1,
    val elapsedMs: Long = 0L,
    val stepDurationMs: Long = 138L,
    val stepProgress: Float = 1f,
    val foodPulsePhase: Float = 0f,
    val isNewBest: Boolean = false,
    val crashReason: String = "",
    val particles: List<Particle> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
)

class SnakeEngine(private val random: Random = Random.Default) {
    private var mode: GameMode = GameMode.NO_WALL
    private var shape: ArenaShape = ArenaShape.SQUARE
    private var difficulty: DifficultyPreset = DifficultyPreset.CLASSIC
    private var foodCoinReward: Int = 5
    private var foodScoreBonus: Int = 10
    private var previousBest: Int = 0

    private var cols: Int = 18
    private var rows: Int = 18
    private var phase: GamePhase = GamePhase.READY
    private var snake: MutableList<GridPoint> = mutableListOf()
    private var prevSnake: List<GridPoint> = emptyList()
    private var direction: Direction = Direction.RIGHT
    private val inputQueue = ArrayDeque<Direction>(3)
    private var headWrapped: Boolean = false

    private var food: GridPoint = GridPoint(13, 9)
    private var bonusFood: GridPoint? = null
    private var bonusTicksLeft: Int = 0

    private var score: Int = 0
    private var coinsEarned: Int = 0
    private var foodCollected: Int = 0
    private var level: Int = 1
    private var elapsedMs: Long = 0L
    private var crashReason: String = ""
    private var particles = mutableListOf<Particle>()
    private var popups = mutableListOf<FloatingPopup>()
    private var popupIdCounter = 1L
    private var validCells: List<GridPoint> = emptyList()
    private var growPending: Int = 0

    fun reset(
        mode: GameMode,
        shape: ArenaShape,
        difficulty: DifficultyPreset,
        foodCoinReward: Int,
        foodScoreBonus: Int,
        previousBest: Int,
        autoStart: Boolean = true,
    ): GameSnapshot {
        this.mode = mode
        this.shape = shape
        this.difficulty = difficulty
        this.foodCoinReward = max(1, foodCoinReward)
        this.foodScoreBonus = max(1, foodScoreBonus)
        this.previousBest = previousBest

        val (c, r) = ArenaGeometry.gridSize(mode, shape)
        cols = c
        rows = r
        validCells = ArenaGeometry.allPlayableCells(mode, shape)

        val initialSnake = ArenaGeometry.spawnSnake(mode, shape)
        snake = initialSnake.toMutableList()
        prevSnake = initialSnake.toList()
        direction = Direction.RIGHT
        inputQueue.clear()
        headWrapped = false

        bonusFood = null
        bonusTicksLeft = 0
        score = 0
        coinsEarned = 0
        foodCollected = 0
        level = 1
        elapsedMs = 0L
        crashReason = ""
        particles.clear()
        popups.clear()
        growPending = 0
        phase = if (autoStart) GamePhase.PLAYING else GamePhase.READY

        food = spawnFoodPoint()
        return snapshot(stepProgress = 1f, foodPulsePhase = 0f)
    }

    fun startIfReady(): GameSnapshot {
        if (phase == GamePhase.READY) phase = GamePhase.PLAYING
        return snapshot(1f, 0f)
    }

    fun setPaused(paused: Boolean): GameSnapshot {
        if (paused && phase == GamePhase.PLAYING) phase = GamePhase.PAUSED
        else if (!paused && phase == GamePhase.PAUSED) phase = GamePhase.PLAYING
        return snapshot(1f, 0f)
    }

    fun enqueueDirection(next: Direction) {
        if (phase == GamePhase.READY) phase = GamePhase.PLAYING
        if (phase != GamePhase.PLAYING) return
        val lastPlanned = inputQueue.lastOrNull() ?: direction
        if (next == lastPlanned || next.isOpposite(lastPlanned)) return
        if (inputQueue.size < 2) {
            inputQueue.addLast(next)
        }
    }

    fun currentStepDurationMs(): Long {
        val speedReduction = (level - 1) * 7L
        val floor = when (difficulty) {
            DifficultyPreset.RELAXED -> 95L
            DifficultyPreset.CLASSIC -> 68L
            DifficultyPreset.TURBO -> 52L
        }
        return max(floor, difficulty.baseStepMs - speedReduction)
    }

    fun advanceStep(foodColor: Color, coinColor: Color): Pair<GameSnapshot, List<StepEvent>> {
        if (phase != GamePhase.PLAYING) return snapshot(1f, 0f) to emptyList()
        val events = mutableListOf<StepEvent>()

        prevSnake = snake.toList()
        if (inputQueue.isNotEmpty()) {
            val candidate = inputQueue.removeFirst()
            if (!candidate.isOpposite(direction)) {
                direction = candidate
            }
        }

        val head = snake.first()
        var nx = head.x + direction.dx
        var ny = head.y + direction.dy
        headWrapped = false

        if (mode == GameMode.NO_WALL) {
            if (nx < 0) {
                nx = cols - 1
                headWrapped = true
            } else if (nx >= cols) {
                nx = 0
                headWrapped = true
            }
            if (ny < 0) {
                ny = rows - 1
                headWrapped = true
            } else if (ny >= rows) {
                ny = 0
                headWrapped = true
            }
        } else {
            if (!ArenaGeometry.isInsideOuterBoundary(mode, shape, nx, ny)) {
                return crash("Hit the arena wall", foodColor)
            }
            if (ArenaGeometry.isObstacleCell(mode, shape, nx, ny)) {
                return crash("Hit an arena obstacle", foodColor)
            }
        }

        val nextHead = GridPoint(nx, ny)
        val willEatRegular = nextHead == food
        val willEatBonus = bonusFood != null && nextHead == bonusFood

        // Tail moves out of its cell unless growing this step
        val bodyToCheck = if (growPending > 0 || willEatRegular || willEatBonus) {
            snake
        } else {
            snake.dropLast(1)
        }
        if (nextHead in bodyToCheck) {
            return crash("Ran into your own tail", foodColor)
        }

        snake.add(0, nextHead)
        if (growPending > 0) {
            growPending--
        } else if (!willEatRegular && !willEatBonus) {
            snake.removeAt(snake.lastIndex)
        }

        elapsedMs += currentStepDurationMs()
        events.add(StepEvent.MOVED)

        if (bonusFood != null) {
            bonusTicksLeft--
            if (bonusTicksLeft <= 0 && !willEatBonus) {
                bonusFood = null
            }
        }

        if (willEatRegular) {
            foodCollected++
            val earnedCoins = foodCoinReward
            val earnedScore = foodScoreBonus
            coinsEarned += earnedCoins
            score += earnedScore
            events.add(StepEvent.ATE_FOOD)

            spawnParticles(nextHead.x + 0.5f, nextHead.y + 0.5f, foodColor, 10)
            spawnPopup(nextHead.x + 0.5f, nextHead.y + 0.2f, "+$earnedCoins", coinColor)

            val newLevel = 1 + (foodCollected / 5)
            if (newLevel > level) {
                level = newLevel
                events.add(StepEvent.LEVEL_UP)
                spawnPopup(cols / 2f, rows * 0.35f, "LEVEL $level!", Color(0xFF00FF9C))
            }

            food = spawnFoodPoint()
            if (foodCollected % 6 == 0 && bonusFood == null) {
                val bonusPt = spawnFoodPoint(avoid = food)
                if (bonusPt != food) {
                    bonusFood = bonusPt
                    bonusTicksLeft = 28
                }
            }
        } else if (willEatBonus) {
            foodCollected++
            val earnedCoins = foodCoinReward * 3
            val earnedScore = foodScoreBonus * 2
            coinsEarned += earnedCoins
            score += earnedScore
            growPending += 1
            bonusFood = null
            bonusTicksLeft = 0
            events.add(StepEvent.ATE_BONUS)

            spawnParticles(nextHead.x + 0.5f, nextHead.y + 0.5f, coinColor, 18)
            spawnPopup(nextHead.x + 0.5f, nextHead.y + 0.1f, "+$earnedCoins BONUS!", coinColor)
            val newLevel = 1 + (foodCollected / 5)
            if (newLevel > level) {
                level = newLevel
                events.add(StepEvent.LEVEL_UP)
            }
        }

        return snapshot(stepProgress = 0f, foodPulsePhase = 0f) to events
    }

    fun updateEffects(dtSec: Float) {
        if (particles.isNotEmpty()) {
            val iter = particles.listIterator()
            while (iter.hasNext()) {
                val p = iter.next()
                val nextLife = p.life - dtSec * 1.9f
                if (nextLife <= 0f) {
                    iter.remove()
                } else {
                    iter.set(
                        p.copy(
                            x = p.x + p.vx * dtSec,
                            y = p.y + p.vy * dtSec,
                            vx = p.vx * 0.94f,
                            vy = p.vy * 0.94f,
                            life = nextLife,
                        )
                    )
                }
            }
        }
        if (popups.isNotEmpty()) {
            val iter = popups.listIterator()
            while (iter.hasNext()) {
                val pop = iter.next()
                val nextLife = pop.life - dtSec * 1.15f
                if (nextLife <= 0f) {
                    iter.remove()
                } else {
                    iter.set(pop.copy(y = pop.y - dtSec * 1.8f, life = nextLife))
                }
            }
        }
    }

    fun snapshot(stepProgress: Float, foodPulsePhase: Float): GameSnapshot {
        return GameSnapshot(
            phase = phase,
            mode = mode,
            shape = shape,
            difficulty = difficulty,
            cols = cols,
            rows = rows,
            snake = snake.toList(),
            prevSnake = prevSnake,
            direction = direction,
            headWrapped = headWrapped,
            food = food,
            bonusFood = bonusFood,
            bonusTicksLeft = bonusTicksLeft,
            score = score,
            coinsEarned = coinsEarned,
            foodCollected = foodCollected,
            level = level,
            elapsedMs = elapsedMs,
            stepDurationMs = currentStepDurationMs(),
            stepProgress = stepProgress.coerceIn(0f, 1f),
            foodPulsePhase = foodPulsePhase,
            isNewBest = score > previousBest && score > 0,
            crashReason = crashReason,
            particles = particles.toList(),
            popups = popups.toList(),
        )
    }

    private fun crash(reason: String, burstColor: Color): Pair<GameSnapshot, List<StepEvent>> {
        phase = GamePhase.GAME_OVER
        crashReason = reason
        val head = snake.firstOrNull() ?: GridPoint(cols / 2, rows / 2)
        spawnParticles(head.x + 0.5f, head.y + 0.5f, Color(0xFFFF4D67), 22)
        spawnParticles(head.x + 0.5f, head.y + 0.5f, burstColor, 10)
        return snapshot(stepProgress = 1f, foodPulsePhase = 0f) to listOf(StepEvent.CRASHED)
    }

    private fun spawnFoodPoint(avoid: GridPoint? = null): GridPoint {
        val occupied = snake.toHashSet()
        if (avoid != null) occupied.add(avoid)
        if (bonusFood != null) occupied.add(bonusFood!!)
        val candidates = validCells.filter { it !in occupied }
        return if (candidates.isNotEmpty()) {
            candidates[random.nextInt(candidates.size)]
        } else {
            validCells.firstOrNull() ?: GridPoint(0, 0)
        }
    }

    private fun spawnParticles(cx: Float, cy: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = random.nextFloat() * 6.28318f
            val speed = 1.5f + random.nextFloat() * 4.5f
            particles.add(
                Particle(
                    x = cx,
                    y = cy,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    color = color,
                    life = 1f,
                    size = 0.12f + random.nextFloat() * 0.18f,
                )
            )
        }
    }

    private fun spawnPopup(x: Float, y: Float, text: String, color: Color) {
        popups.add(FloatingPopup(popupIdCounter++, x, y, text, color, 1f))
    }
}
