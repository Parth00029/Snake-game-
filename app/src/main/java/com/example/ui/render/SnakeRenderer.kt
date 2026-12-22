package com.example.ui.render

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.ArenaShape
import com.example.data.model.GameMode
import com.example.data.model.SnakePattern
import com.example.data.model.SnakeSkin
import com.example.game.ArenaGeometry
import com.example.game.Direction
import com.example.game.GridPoint
import com.example.ui.theme.ArenaDecorStyle
import com.example.ui.theme.GameThemeSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun DrawScope.drawArenaSurface(
    theme: GameThemeSpec,
    mode: GameMode,
    shape: ArenaShape,
    cols: Int,
    rows: Int,
    cellSize: Float,
    origin: Offset,
    timeSec: Float,
) {
    val arenaW = cols * cellSize
    val arenaH = rows * cellSize

    // Build boundary polygon path matching shape containment
    val polyVerts = ArenaGeometry.normalizedPolygon(shape)
    val boundaryPath = Path().apply {
        polyVerts.forEachIndexed { idx, (nx, ny) ->
            val px = origin.x + nx * arenaW
            val py = origin.y + ny * arenaH
            if (idx == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }

    // Outer ambient wall glow for walled/shaped modes
    if (mode != GameMode.NO_WALL) {
        val pulse = 0.72f + 0.28f * sin(timeSec * 3.0f)
        if (mode == GameMode.SQUARE_WALL || shape == ArenaShape.SQUARE || shape == ArenaShape.RECTANGLE || shape == ArenaShape.PILLAR_CROSS) {
            drawRoundRect(
                color = theme.wallGlow.copy(alpha = 0.26f * pulse),
                topLeft = Offset(origin.x - 8f, origin.y - 8f),
                size = Size(arenaW + 16f, arenaH + 16f),
                cornerRadius = CornerRadius(cellSize * 0.6f, cellSize * 0.6f),
                style = Stroke(width = 14f),
            )
        } else {
            drawPath(
                path = boundaryPath,
                color = theme.wallGlow.copy(alpha = 0.28f * pulse),
                style = Stroke(width = 14f, join = StrokeJoin.Round),
            )
        }
    }

    // Clip interior floor to arena shape
    val floorClip = if (mode == GameMode.SHAPED_ARENA && shape != ArenaShape.SQUARE && shape != ArenaShape.RECTANGLE && shape != ArenaShape.PILLAR_CROSS) {
        boundaryPath
    } else {
        Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    origin.x, origin.y, origin.x + arenaW, origin.y + arenaH,
                    CornerRadius(cellSize * 0.45f, cellSize * 0.45f)
                )
            )
        }
    }

    // Base soft floor inside
    drawPath(path = floorClip, color = theme.arenaFloor)

    clipPath(floorClip) {
        // Subtle checkerboard cells for spatial readability
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                if ((x + y) % 2 == 0) {
                    val playable = ArenaGeometry.isPlayableCell(mode, shape, x, y)
                    if (playable) {
                        drawRect(
                            color = theme.arenaFloorAlt,
                            topLeft = Offset(origin.x + x * cellSize, origin.y + y * cellSize),
                            size = Size(cellSize, cellSize),
                        )
                    }
                }
            }
        }

        // Theme-specific procedural backdrop ornament
        when (theme.decorStyle) {
            ArenaDecorStyle.LCD_DOTS -> {
                val dotR = (cellSize * 0.06f).coerceAtLeast(1f)
                for (y in 0..rows) {
                    for (x in 0..cols) {
                        drawCircle(
                            color = theme.arenaGrid,
                            radius = dotR,
                            center = Offset(origin.x + x * cellSize, origin.y + y * cellSize),
                        )
                    }
                }
            }
            ArenaDecorStyle.NEON_GRID -> {
                for (x in 1 until cols) {
                    val px = origin.x + x * cellSize
                    drawLine(theme.arenaGrid, Offset(px, origin.y), Offset(px, origin.y + arenaH), strokeWidth = 1f)
                }
                for (y in 1 until rows) {
                    val py = origin.y + y * cellSize
                    drawLine(theme.arenaGrid, Offset(origin.x, py), Offset(origin.x + arenaW, py), strokeWidth = 1f)
                }
            }
            ArenaDecorStyle.STARFIELD -> {
                // Distant ringed planet + twinkling stars
                val planetCenter = Offset(origin.x + arenaW * 0.72f, origin.y + arenaH * 0.28f)
                val planetR = min(arenaW, arenaH) * 0.16f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(theme.accentSecondary.copy(alpha = 0.26f), Color.Transparent),
                        center = planetCenter,
                        radius = planetR * 1.9f,
                    ),
                    radius = planetR * 1.9f,
                    center = planetCenter,
                )
                drawCircle(
                    color = Color(0xFF282061).copy(alpha = 0.55f),
                    radius = planetR,
                    center = planetCenter,
                )
                drawOval(
                    color = theme.accentPrimary.copy(alpha = 0.24f),
                    topLeft = Offset(planetCenter.x - planetR * 1.55f, planetCenter.y - planetR * 0.28f),
                    size = Size(planetR * 3.1f, planetR * 0.56f),
                    style = Stroke(width = planetR * 0.14f),
                )
                for (i in 0 until 32) {
                    val sx = ((i * 73) % 100) / 100f * arenaW + origin.x
                    val sy = ((i * 41 + 17) % 100) / 100f * arenaH + origin.y
                    val twinkle = 0.25f + 0.55f * (0.5f + 0.5f * sin(timeSec * (1.8f + (i % 4) * 0.5f) + i))
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle * 0.65f),
                        radius = (if (i % 5 == 0) 2.2f else 1.3f),
                        center = Offset(sx, sy),
                    )
                }
            }
            ArenaDecorStyle.BOTANICAL -> {
                // Soft sunlit canopy glow & subtle leaf motifs
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF81C784).copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(origin.x + arenaW * 0.25f, origin.y + arenaH * 0.2f),
                        radius = arenaW * 0.55f,
                    ),
                    radius = arenaW * 0.55f,
                    center = Offset(origin.x + arenaW * 0.25f, origin.y + arenaH * 0.2f),
                )
                for (i in 0 until 10) {
                    val lx = origin.x + ((i * 37 + 9) % 92) / 100f * arenaW
                    val ly = origin.y + ((i * 53 + 13) % 92) / 100f * arenaH
                    drawOval(
                        color = Color(0xFF6BD968).copy(alpha = 0.08f),
                        topLeft = Offset(lx, ly),
                        size = Size(cellSize * 1.4f, cellSize * 0.7f),
                    )
                }
            }
            ArenaDecorStyle.CYBER_MESH -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(theme.wallPrimary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(origin.x + arenaW * 0.2f, origin.y + arenaH * 0.25f),
                        radius = arenaW * 0.65f,
                    ),
                    radius = arenaW * 0.65f,
                    center = Offset(origin.x + arenaW * 0.2f, origin.y + arenaH * 0.25f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(theme.wallGlow.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(origin.x + arenaW * 0.85f, origin.y + arenaH * 0.78f),
                        radius = arenaW * 0.6f,
                    ),
                    radius = arenaW * 0.6f,
                    center = Offset(origin.x + arenaW * 0.85f, origin.y + arenaH * 0.78f),
                )
                for (x in 0..cols step 2) {
                    val px = origin.x + x * cellSize
                    drawLine(theme.arenaGrid, Offset(px, origin.y), Offset(px, origin.y + arenaH), strokeWidth = 1f)
                }
                for (y in 0..rows step 2) {
                    val py = origin.y + y * cellSize
                    drawLine(theme.arenaGrid, Offset(origin.x, py), Offset(origin.x + arenaW, py), strokeWidth = 1f)
                }
            }
        }

        // Shade non-playable edge corners in shaped arenas for unmistakable boundary clarity
        if (mode == GameMode.SHAPED_ARENA && shape != ArenaShape.SQUARE && shape != ArenaShape.RECTANGLE) {
            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    if (!ArenaGeometry.isInsideOuterBoundary(mode, shape, x, y)) {
                        drawRect(
                            color = theme.bgBottom.copy(alpha = 0.62f),
                            topLeft = Offset(origin.x + x * cellSize, origin.y + y * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f),
                        )
                    }
                }
            }
        }

        // Custom fortress obstacle bastions
        if (mode == GameMode.SHAPED_ARENA && shape == ArenaShape.PILLAR_CROSS) {
            for (pt in ArenaGeometry.fortressObstacles) {
                val left = origin.x + pt.x * cellSize
                val top = origin.y + pt.y * cellSize
                val pad = cellSize * 0.08f
                drawRoundRect(
                    color = theme.obstacleFill,
                    topLeft = Offset(left + pad, top + pad),
                    size = Size(cellSize - pad * 2, cellSize - pad * 2),
                    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                )
                drawRoundRect(
                    color = theme.obstacleEdge.copy(alpha = 0.85f),
                    topLeft = Offset(left + pad, top + pad),
                    size = Size(cellSize - pad * 2, cellSize - pad * 2),
                    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                    style = Stroke(width = (cellSize * 0.09f).coerceAtLeast(1.5f)),
                )
                drawCircle(
                    color = theme.obstacleEdge.copy(alpha = 0.45f),
                    radius = cellSize * 0.14f,
                    center = Offset(left + cellSize * 0.5f, top + cellSize * 0.5f),
                )
            }
        }
    }

    // Crisp outer border line
    if (mode == GameMode.NO_WALL) {
        // Subtle dashed-feel open frame signaling seamless wrap-around
        drawRoundRect(
            color = theme.accentPrimary.copy(alpha = 0.28f),
            topLeft = Offset(origin.x, origin.y),
            size = Size(arenaW, arenaH),
            cornerRadius = CornerRadius(cellSize * 0.45f, cellSize * 0.45f),
            style = Stroke(width = 2.5f),
        )
    } else if (mode == GameMode.SQUARE_WALL || shape == ArenaShape.SQUARE || shape == ArenaShape.RECTANGLE || shape == ArenaShape.PILLAR_CROSS) {
        drawRoundRect(
            color = theme.wallPrimary,
            topLeft = Offset(origin.x, origin.y),
            size = Size(arenaW, arenaH),
            cornerRadius = CornerRadius(cellSize * 0.45f, cellSize * 0.45f),
            style = Stroke(width = 4.5f),
        )
    } else {
        drawPath(
            path = boundaryPath,
            color = theme.wallPrimary,
            style = Stroke(width = 4.5f, join = StrokeJoin.Round),
        )
    }
}

fun DrawScope.drawSnake(
    skin: SnakeSkin,
    snake: List<GridPoint>,
    prevSnake: List<GridPoint>,
    direction: Direction,
    headWrapped: Boolean,
    stepProgress: Float,
    cellSize: Float,
    origin: Offset,
    timeSec: Float,
) {
    if (snake.isEmpty()) return

    val interpolatedCenters = snake.mapIndexed { idx, cur ->
        val prev = prevSnake.getOrNull(idx) ?: cur
        val jumpX = kotlin.math.abs(cur.x - prev.x)
        val jumpY = kotlin.math.abs(cur.y - prev.y)
        val shouldLerp = !headWrapped && jumpX <= 1 && jumpY <= 1
        val t = if (shouldLerp) stepProgress else 1f
        val gx = prev.x + (cur.x - prev.x) * t
        val gy = prev.y + (cur.y - prev.y) * t
        Offset(origin.x + (gx + 0.5f) * cellSize, origin.y + (gy + 0.5f) * cellSize)
    }

    // Soft outer glow halo for energized skins
    if (skin.pattern != SnakePattern.PIXEL_RETRO) {
        interpolatedCenters.forEachIndexed { idx, center ->
            val r = cellSize * if (idx == 0) 0.62f else 0.50f
            drawCircle(
                color = skin.glowColor.copy(alpha = 0.20f),
                radius = r,
                center = center,
            )
        }
    }

    // Draw tail-to-head so head always sits cleanly on top
    for (idx in interpolatedCenters.lastIndex downTo 0) {
        val center = interpolatedCenters[idx]
        val frac = if (interpolatedCenters.size > 1) idx.toFloat() / interpolatedCenters.lastIndex else 0f
        val segScale = 1f - frac * 0.24f
        val isHead = idx == 0

        if (isHead) {
            drawSnakeHead(skin, center, direction, cellSize, timeSec)
        } else {
            drawSnakeSegment(skin, center, cellSize * segScale, idx, timeSec)
        }
    }
}

private fun DrawScope.drawSnakeSegment(
    skin: SnakeSkin,
    center: Offset,
    sizePx: Float,
    index: Int,
    timeSec: Float,
) {
    val half = sizePx * 0.44f
    val baseColor = when (skin.pattern) {
        SnakePattern.RAINBOW_FLOW -> rainbowColor(index * 0.16f + timeSec * 1.4f)
        SnakePattern.STRIPES -> if (index % 2 == 0) skin.primary else skin.secondary
        else -> lerpColor(skin.primary, skin.secondary, (index % 3) * 0.22f)
    }

    when (skin.pattern) {
        SnakePattern.PIXEL_RETRO -> {
            val pad = sizePx * 0.08f
            val box = sizePx - pad * 2
            drawRect(
                color = baseColor,
                topLeft = Offset(center.x - box / 2f, center.y - box / 2f),
                size = Size(box, box),
            )
            drawRect(
                color = skin.accent.copy(alpha = 0.35f),
                topLeft = Offset(center.x - box / 2f + 2f, center.y - box / 2f + 2f),
                size = Size(box * 0.35f, box * 0.35f),
            )
        }
        SnakePattern.DIAMOND_SCALES -> {
            drawCircle(color = baseColor, radius = half, center = center)
            val d = half * 0.56f
            val diamond = Path().apply {
                moveTo(center.x, center.y - d)
                lineTo(center.x + d, center.y)
                lineTo(center.x, center.y + d)
                lineTo(center.x - d, center.y)
                close()
            }
            drawPath(diamond, color = skin.accent.copy(alpha = 0.72f))
        }
        SnakePattern.FLAME_TRAIL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(skin.accent, baseColor, skin.secondary),
                    center = center,
                    radius = half * 1.15f,
                ),
                radius = half,
                center = center,
            )
            val flicker = 0.7f + 0.3f * sin(timeSec * 10f + index)
            drawCircle(
                color = skin.accent.copy(alpha = 0.55f * flicker),
                radius = half * 0.42f,
                center = Offset(center.x, center.y - half * 0.14f),
            )
        }
        SnakePattern.ICE_CRYSTAL -> {
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0)
                    val px = center.x + (half * cos(a)).toFloat()
                    val py = center.y + (half * sin(a)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hex, color = baseColor)
            drawPath(hex, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.6f))
            drawCircle(color = Color.White.copy(alpha = 0.6f), radius = half * 0.28f, center = Offset(center.x - half * 0.2f, center.y - half * 0.2f))
        }
        SnakePattern.ELECTRIC_ARC -> {
            drawCircle(color = skin.secondary, radius = half, center = center)
            drawCircle(color = baseColor, radius = half * 0.85f, center = center, style = Stroke(width = 2.4f))
            val j = sin(timeSec * 22f + index * 3f) * half * 0.35f
            drawLine(
                color = skin.accent,
                start = Offset(center.x - half * 0.55f, center.y - j),
                end = Offset(center.x + half * 0.55f, center.y + j),
                strokeWidth = 2.1f,
                cap = StrokeCap.Round,
            )
        }
        SnakePattern.GALAXY_STARS -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(baseColor, skin.secondary), center = center, radius = half),
                radius = half,
                center = center,
            )
            val sparkle = 0.45f + 0.55f * sin(timeSec * 6f + index * 1.7f)
            drawCircle(
                color = Color.White.copy(alpha = sparkle),
                radius = half * 0.2f,
                center = Offset(center.x + ((index % 3) - 1) * half * 0.3f, center.y - half * 0.2f),
            )
            drawCircle(
                color = skin.accent.copy(alpha = 0.7f),
                radius = half * 0.14f,
                center = Offset(center.x - half * 0.28f, center.y + half * 0.26f),
            )
        }
        SnakePattern.CYBER_CIRCUIT -> {
            drawRoundRect(
                color = skin.secondary,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                cornerRadius = CornerRadius(half * 0.35f, half * 0.35f),
            )
            drawRoundRect(
                color = skin.primary,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                cornerRadius = CornerRadius(half * 0.35f, half * 0.35f),
                style = Stroke(width = 2.0f),
            )
            drawCircle(color = skin.accent, radius = half * 0.28f, center = center)
        }
        SnakePattern.LAVA_CRACKS -> {
            drawCircle(color = skin.secondary, radius = half, center = center)
            drawLine(
                color = skin.primary,
                start = Offset(center.x - half * 0.6f, center.y - half * 0.3f),
                end = Offset(center.x + half * 0.5f, center.y + half * 0.4f),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round,
            )
            drawCircle(color = skin.accent.copy(alpha = 0.85f), radius = half * 0.22f, center = center)
        }
        SnakePattern.ROYAL_CROWN -> {
            drawCircle(color = baseColor, radius = half, center = center)
            drawCircle(
                color = skin.accent,
                radius = half * 0.86f,
                center = center,
                style = Stroke(width = 2.2f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = half * 0.26f,
                center = Offset(center.x - half * 0.24f, center.y - half * 0.24f),
            )
        }
        SnakePattern.SHADOW_MIST -> {
            drawCircle(color = skin.accent.copy(alpha = 0.22f), radius = half * 1.18f, center = center)
            drawCircle(color = baseColor, radius = half * 0.92f, center = center)
            drawCircle(color = skin.accent.copy(alpha = 0.45f), radius = half * 0.55f, center = center, style = Stroke(width = 1.6f))
        }
        SnakePattern.TOXIC_BUBBLES -> {
            drawCircle(color = baseColor, radius = half, center = center)
            val bob = sin(timeSec * 5f + index) * half * 0.14f
            drawCircle(
                color = skin.accent.copy(alpha = 0.85f),
                radius = half * 0.28f,
                center = Offset(center.x - half * 0.22f, center.y + bob),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = half * 0.14f,
                center = Offset(center.x + half * 0.30f, center.y - half * 0.25f - bob),
            )
        }
        SnakePattern.SMOOTH_GLOW, SnakePattern.STRIPES, SnakePattern.RAINBOW_FLOW -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(baseColor, skin.secondary),
                    center = Offset(center.x - half * 0.2f, center.y - half * 0.2f),
                    radius = half * 1.25f,
                ),
                radius = half,
                center = center,
            )
            drawCircle(
                color = skin.accent.copy(alpha = 0.42f),
                radius = half * 0.32f,
                center = Offset(center.x - half * 0.24f, center.y - half * 0.24f),
            )
        }
    }
}

private fun DrawScope.drawSnakeHead(
    skin: SnakeSkin,
    center: Offset,
    dir: Direction,
    cellSize: Float,
    timeSec: Float,
) {
    val headR = cellSize * 0.48f
    // Subtle animated flicking tongue
    if (sin(timeSec * 5.2f) > 0.35f) {
        val tongueLen = cellSize * 0.36f
        val tx = center.x + dir.dx * (headR + tongueLen)
        val ty = center.y + dir.dy * (headR + tongueLen)
        val start = Offset(center.x + dir.dx * headR * 0.7f, center.y + dir.dy * headR * 0.7f)
        drawLine(Color(0xFFFF3D57), start, Offset(tx, ty), strokeWidth = (cellSize * 0.08f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        val perpX = -dir.dy.toFloat() * cellSize * 0.11f
        val perpY = dir.dx.toFloat() * cellSize * 0.11f
        drawLine(Color(0xFFFF3D57), Offset(tx, ty), Offset(tx + dir.dx * cellSize * 0.1f + perpX, ty + dir.dy * cellSize * 0.1f + perpY), strokeWidth = (cellSize * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        drawLine(Color(0xFFFF3D57), Offset(tx, ty), Offset(tx + dir.dx * cellSize * 0.1f - perpX, ty + dir.dy * cellSize * 0.1f - perpY), strokeWidth = (cellSize * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    }

    val headColor = if (skin.pattern == SnakePattern.RAINBOW_FLOW) rainbowColor(timeSec * 1.4f) else skin.primary

    when (skin.headStyle) {
        0 -> { // Retro Nokia block head
            drawRect(
                color = headColor,
                topLeft = Offset(center.x - headR, center.y - headR),
                size = Size(headR * 2f, headR * 2f),
            )
            drawRect(
                color = skin.accent.copy(alpha = 0.5f),
                topLeft = Offset(center.x - headR, center.y - headR),
                size = Size(headR * 2f, headR * 2f),
                style = Stroke(width = 2f),
            )
        }
        1 -> { // Sleek angular viper diamond
            val px = -dir.dy.toFloat()
            val py = dir.dx.toFloat()
            val path = Path().apply {
                moveTo(center.x + dir.dx * headR * 1.25f, center.y + dir.dy * headR * 1.25f)
                lineTo(center.x + px * headR * 0.95f, center.y + py * headR * 0.95f)
                lineTo(center.x - dir.dx * headR * 0.95f, center.y - dir.dy * headR * 0.95f)
                lineTo(center.x - px * headR * 0.95f, center.y - py * headR * 0.95f)
                close()
            }
            drawPath(path, color = headColor)
            drawPath(path, color = skin.accent.copy(alpha = 0.7f), style = Stroke(width = 1.8f))
        }
        2 -> { // Armored mecha visor head
            drawRoundRect(
                color = skin.secondary,
                topLeft = Offset(center.x - headR, center.y - headR),
                size = Size(headR * 2f, headR * 2f),
                cornerRadius = CornerRadius(headR * 0.35f, headR * 0.35f),
            )
            drawRoundRect(
                color = skin.accent,
                topLeft = Offset(center.x - headR, center.y - headR),
                size = Size(headR * 2f, headR * 2f),
                cornerRadius = CornerRadius(headR * 0.35f, headR * 0.35f),
                style = Stroke(width = 2.6f),
            )
        }
        3 -> { // Horned dragon / royal head
            val px = -dir.dy.toFloat()
            val py = dir.dx.toFloat()
            // Twin swept horns/crest
            val h1 = Path().apply {
                moveTo(center.x + px * headR * 0.5f, center.y + py * headR * 0.5f)
                lineTo(center.x - dir.dx * headR * 1.15f + px * headR * 0.95f, center.y - dir.dy * headR * 1.15f + py * headR * 0.95f)
                lineTo(center.x - dir.dx * headR * 0.4f + px * headR * 0.25f, center.y - dir.dy * headR * 0.4f + py * headR * 0.25f)
                close()
            }
            val h2 = Path().apply {
                moveTo(center.x - px * headR * 0.5f, center.y - py * headR * 0.5f)
                lineTo(center.x - dir.dx * headR * 1.15f - px * headR * 0.95f, center.y - dir.dy * headR * 1.15f - py * headR * 0.95f)
                lineTo(center.x - dir.dx * headR * 0.4f - px * headR * 0.25f, center.y - dir.dy * headR * 0.4f - py * headR * 0.25f)
                close()
            }
            drawPath(h1, color = skin.accent)
            drawPath(h2, color = skin.accent)
            drawCircle(color = headColor, radius = headR * 1.02f, center = center)
            drawCircle(color = skin.accent, radius = headR * 1.02f, center = center, style = Stroke(width = 2f))
        }
        else -> { // Smooth glossy rounded head
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(headColor, skin.secondary),
                    center = Offset(center.x - headR * 0.2f, center.y - headR * 0.2f),
                    radius = headR * 1.25f,
                ),
                radius = headR * 1.04f,
                center = center,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = headR * 0.32f,
                center = Offset(center.x - headR * 0.28f, center.y - headR * 0.28f),
            )
        }
    }

    // Crisp directional eyes
    val fwdX = dir.dx * headR * 0.34f
    val fwdY = dir.dy * headR * 0.34f
    val sideX = -dir.dy * headR * 0.42f
    val sideY = dir.dx * headR * 0.42f
    val eyeR = (cellSize * 0.115f).coerceAtLeast(2.2f)
    val e1 = Offset(center.x + fwdX + sideX, center.y + fwdY + sideY)
    val e2 = Offset(center.x + fwdX - sideX, center.y + fwdY - sideY)
    drawCircle(color = skin.eyeColor, radius = eyeR, center = e1)
    drawCircle(color = skin.eyeColor, radius = eyeR, center = e2)
    drawCircle(color = Color.Black.copy(alpha = 0.65f), radius = eyeR * 0.45f, center = Offset(e1.x + dir.dx * 1.2f, e1.y + dir.dy * 1.2f))
    drawCircle(color = Color.Black.copy(alpha = 0.65f), radius = eyeR * 0.45f, center = Offset(e2.x + dir.dx * 1.2f, e2.y + dir.dy * 1.2f))
}

fun rainbowColor(phase: Float): Color {
    val hue = ((phase * 360f) % 360f + 360f) % 360f
    return Color.hsv(hue, 0.92f, 1.0f)
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k,
    )
}

@Composable
fun SnakePreviewCanvas(
    skin: SnakeSkin,
    modifier: Modifier = Modifier,
    segmentCount: Int = 6,
    animate: Boolean = true,
    contentDescription: String = "${skin.name} preview",
) {
    val timeSec = if (animate) {
        val inf = rememberInfiniteTransition(label = "snake_preview_${skin.id}")
        val t by inf.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "phase",
        )
        t
    } else 0f

    Canvas(modifier = modifier.fillMaxSize().semantics { this.contentDescription = contentDescription }) {
        val w = size.width
        val h = size.height
        val cellSize = min(w / (segmentCount + 1.5f), h * 0.56f)
        val startX = w * 0.5f + ((segmentCount - 1) * cellSize * 0.42f) * 0.55f
        val midY = h * 0.5f

        val pts = (0 until segmentCount).map { i ->
            val px = startX - i * cellSize * 0.78f
            val wave = if (animate) sin(timeSec * 2f - i * 0.85f) * h * 0.14f else sin(i * 0.9f) * h * 0.12f
            Offset(px, midY + wave)
        }

        // Glow
        if (skin.pattern != SnakePattern.PIXEL_RETRO) {
            pts.forEachIndexed { idx, p ->
                drawCircle(
                    color = skin.glowColor.copy(alpha = 0.22f),
                    radius = cellSize * if (idx == 0) 0.72f else 0.58f,
                    center = p,
                )
            }
        }
        for (i in pts.lastIndex downTo 0) {
            val scale = 1f - (i.toFloat() / pts.size) * 0.24f
            if (i == 0) {
                drawSnakeHead(skin, pts[0], Direction.RIGHT, cellSize * 1.08f, timeSec)
            } else {
                drawSnakeSegment(skin, pts[i], cellSize * scale, i, timeSec)
            }
        }
    }
}
