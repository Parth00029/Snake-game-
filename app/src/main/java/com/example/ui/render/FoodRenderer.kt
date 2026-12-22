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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.FoodItem
import com.example.data.model.FoodShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun DrawScope.drawFoodItem(
    food: FoodItem,
    center: Offset,
    cellSize: Float,
    timeSec: Float,
    isBonus: Boolean = false,
) {
    val pulse = 0.94f + 0.08f * sin(timeSec * if (isBonus) 8f else 4.2f)
    val r = cellSize * (if (isBonus) 0.44f else 0.40f) * pulse

    // Soft glow halo for rich visibility on any theme
    drawCircle(
        color = (if (isBonus) Color(0xFFFFD700) else food.primary).copy(alpha = if (isBonus) 0.34f else 0.22f),
        radius = r * 1.38f,
        center = center,
    )

    if (isBonus) {
        drawStarPolygon(center, r * 1.05f, r * 0.52f, 5, Color(0xFFFFD700), Color(0xFFFFFFFF))
        drawSparkles(center, r * 1.25f, timeSec, Color(0xFFFFF59D))
        return
    }

    when (food.shape) {
        FoodShape.APPLE -> {
            drawCircle(food.primary, r * 0.72f, Offset(center.x - r * 0.22f, center.y + r * 0.08f))
            drawCircle(food.primary, r * 0.72f, Offset(center.x + r * 0.22f, center.y + r * 0.08f))
            // Stem & leaf
            drawLine(Color(0xFF5D4037), Offset(center.x, center.y - r * 0.52f), Offset(center.x + r * 0.1f, center.y - r * 0.98f), strokeWidth = (r * 0.18f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
            drawOval(food.secondary, topLeft = Offset(center.x + r * 0.06f, center.y - r * 0.96f), size = Size(r * 0.62f, r * 0.34f))
            drawCircle(food.accent.copy(alpha = 0.75f), r * 0.22f, Offset(center.x - r * 0.32f, center.y - r * 0.16f))
        }
        FoodShape.BANANA -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.75f, center.y - r * 0.45f)
                quadraticTo(center.x - r * 0.15f, center.y + r * 0.95f, center.x + r * 0.85f, center.y + r * 0.05f)
                quadraticTo(center.x + r * 0.05f, center.y + r * 0.32f, center.x - r * 0.55f, center.y - r * 0.58f)
                close()
            }
            drawPath(path, food.primary)
            drawPath(path, food.secondary.copy(alpha = 0.45f), style = Stroke(width = 1.6f))
            drawCircle(food.secondary, r * 0.16f, Offset(center.x - r * 0.65f, center.y - r * 0.52f))
        }
        FoodShape.STRAWBERRY -> {
            val body = Path().apply {
                moveTo(center.x, center.y + r * 0.92f)
                quadraticTo(center.x - r * 0.92f, center.y + r * 0.2f, center.x - r * 0.62f, center.y - r * 0.52f)
                quadraticTo(center.x, center.y - r * 0.78f, center.x + r * 0.62f, center.y - r * 0.52f)
                quadraticTo(center.x + r * 0.92f, center.y + r * 0.2f, center.x, center.y + r * 0.92f)
                close()
            }
            drawPath(body, food.primary)
            // Crown leaves
            drawOval(food.secondary, Offset(center.x - r * 0.52f, center.y - r * 0.85f), Size(r * 1.04f, r * 0.42f))
            // Seeds
            listOf(-0.28f to -0.1f, 0.28f to -0.1f, 0f to 0.15f, -0.2f to 0.42f, 0.2f to 0.42f).forEach { (ox, oy) ->
                drawCircle(food.accent, r * 0.09f, Offset(center.x + ox * r, center.y + oy * r))
            }
        }
        FoodShape.WATERMELON -> {
            val rind = Path().apply {
                moveTo(center.x - r * 0.95f, center.y - r * 0.12f)
                lineTo(center.x + r * 0.95f, center.y - r * 0.12f)
                quadraticTo(center.x, center.y + r * 1.15f, center.x - r * 0.95f, center.y - r * 0.12f)
                close()
            }
            val flesh = Path().apply {
                moveTo(center.x - r * 0.78f, center.y - r * 0.10f)
                lineTo(center.x + r * 0.78f, center.y - r * 0.10f)
                quadraticTo(center.x, center.y + r * 0.88f, center.x - r * 0.78f, center.y - r * 0.10f)
                close()
            }
            drawPath(rind, food.secondary)
            drawPath(flesh, food.primary)
            listOf(-0.28f to 0.18f, 0f to 0.34f, 0.28f to 0.18f).forEach { (ox, oy) ->
                drawCircle(food.accent, r * 0.09f, Offset(center.x + ox * r, center.y + oy * r))
            }
        }
        FoodShape.ORANGE -> {
            drawCircle(food.primary, r * 0.86f, center)
            drawCircle(food.accent.copy(alpha = 0.55f), r * 0.24f, Offset(center.x - r * 0.3f, center.y - r * 0.3f))
            drawOval(food.secondary, Offset(center.x - r * 0.05f, center.y - r * 1.02f), Size(r * 0.58f, r * 0.32f))
        }
        FoodShape.GRAPES -> {
            val gR = r * 0.34f
            listOf(
                -0.36f to -0.25f, 0.36f to -0.25f, 0f to -0.25f,
                -0.2f to 0.18f, 0.2f to 0.18f,
                0f to 0.58f,
            ).forEach { (ox, oy) ->
                drawCircle(food.primary, gR, Offset(center.x + ox * r, center.y + oy * r))
                drawCircle(food.accent.copy(alpha = 0.5f), gR * 0.34f, Offset(center.x + ox * r - gR * 0.25f, center.y + oy * r - gR * 0.25f))
            }
            drawOval(food.secondary, Offset(center.x - r * 0.18f, center.y - r * 0.92f), Size(r * 0.55f, r * 0.28f))
        }
        FoodShape.PINEAPPLE -> {
            // Spiky crown
            val crown = Path().apply {
                moveTo(center.x - r * 0.48f, center.y - r * 0.38f)
                lineTo(center.x - r * 0.25f, center.y - r * 0.98f)
                lineTo(center.x, center.y - r * 0.55f)
                lineTo(center.x + r * 0.18f, center.y - r * 1.02f)
                lineTo(center.x + r * 0.48f, center.y - r * 0.38f)
                close()
            }
            drawPath(crown, food.secondary)
            drawOval(food.primary, Offset(center.x - r * 0.62f, center.y - r * 0.46f), Size(r * 1.24f, r * 1.38f))
            drawLine(food.accent.copy(alpha = 0.55f), Offset(center.x - r * 0.38f, center.y - r * 0.2f), Offset(center.x + r * 0.38f, center.y + r * 0.6f), strokeWidth = 1.6f)
            drawLine(food.accent.copy(alpha = 0.55f), Offset(center.x + r * 0.38f, center.y - r * 0.2f), Offset(center.x - r * 0.38f, center.y + r * 0.6f), strokeWidth = 1.6f)
        }
        FoodShape.CHERRY -> {
            drawLine(food.secondary, Offset(center.x - r * 0.42f, center.y + r * 0.2f), Offset(center.x + r * 0.05f, center.y - r * 0.85f), strokeWidth = (r * 0.16f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
            drawLine(food.secondary, Offset(center.x + r * 0.44f, center.y + r * 0.25f), Offset(center.x + r * 0.05f, center.y - r * 0.85f), strokeWidth = (r * 0.16f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
            drawCircle(food.primary, r * 0.46f, Offset(center.x - r * 0.42f, center.y + r * 0.38f))
            drawCircle(food.primary, r * 0.46f, Offset(center.x + r * 0.42f, center.y + r * 0.42f))
            drawCircle(food.accent.copy(alpha = 0.8f), r * 0.14f, Offset(center.x - r * 0.55f, center.y + r * 0.25f))
            drawCircle(food.accent.copy(alpha = 0.8f), r * 0.14f, Offset(center.x + r * 0.29f, center.y + r * 0.28f))
        }
        FoodShape.BURGER -> {
            drawRoundRect(food.primary, Offset(center.x - r * 0.86f, center.y - r * 0.68f), Size(r * 1.72f, r * 0.58f), CornerRadius(r * 0.5f, r * 0.5f))
            drawRoundRect(food.accent, Offset(center.x - r * 0.92f, center.y - r * 0.16f), Size(r * 1.84f, r * 0.22f), CornerRadius(r * 0.12f, r * 0.12f))
            drawRoundRect(food.secondary, Offset(center.x - r * 0.88f, center.y + r * 0.04f), Size(r * 1.76f, r * 0.32f), CornerRadius(r * 0.14f, r * 0.14f))
            drawRoundRect(food.primary, Offset(center.x - r * 0.84f, center.y + r * 0.34f), Size(r * 1.68f, r * 0.34f), CornerRadius(r * 0.22f, r * 0.22f))
            drawCircle(Color(0xFFFFF8E1), r * 0.08f, Offset(center.x - r * 0.3f, center.y - r * 0.44f))
            drawCircle(Color(0xFFFFF8E1), r * 0.08f, Offset(center.x + r * 0.25f, center.y - r * 0.48f))
        }
        FoodShape.PIZZA -> {
            val slice = Path().apply {
                moveTo(center.x, center.y - r * 0.92f)
                lineTo(center.x + r * 0.86f, center.y + r * 0.72f)
                lineTo(center.x - r * 0.86f, center.y + r * 0.72f)
                close()
            }
            drawPath(slice, food.primary)
            drawLine(food.secondary, Offset(center.x - r * 0.84f, center.y + r * 0.7f), Offset(center.x + r * 0.84f, center.y + r * 0.7f), strokeWidth = (r * 0.32f).coerceAtLeast(3f), cap = StrokeCap.Round)
            drawCircle(food.accent, r * 0.17f, Offset(center.x - r * 0.22f, center.y + r * 0.24f))
            drawCircle(food.accent, r * 0.17f, Offset(center.x + r * 0.26f, center.y + r * 0.32f))
            drawCircle(food.accent, r * 0.14f, Offset(center.x, center.y - r * 0.2f))
        }
        FoodShape.DONUT -> {
            drawCircle(food.secondary, r * 0.86f, center)
            drawCircle(food.primary, r * 0.78f, center)
            drawCircle(Color(0xFF0A0F14), r * 0.32f, center)
            // Sprinkles
            listOf(-0.48f to -0.18f, 0.46f to -0.1f, 0f to -0.56f, -0.25f to 0.48f, 0.3f to 0.44f).forEach { (ox, oy) ->
                drawCircle(food.accent, r * 0.1f, Offset(center.x + ox * r, center.y + oy * r))
            }
        }
        FoodShape.CUPCAKE -> {
            val base = Path().apply {
                moveTo(center.x - r * 0.68f, center.y + r * 0.05f)
                lineTo(center.x + r * 0.68f, center.y + r * 0.05f)
                lineTo(center.x + r * 0.48f, center.y + r * 0.86f)
                lineTo(center.x - r * 0.48f, center.y + r * 0.86f)
                close()
            }
            drawPath(base, food.secondary)
            drawCircle(food.primary, r * 0.56f, Offset(center.x - r * 0.22f, center.y - r * 0.12f))
            drawCircle(food.primary, r * 0.56f, Offset(center.x + r * 0.22f, center.y - r * 0.12f))
            drawCircle(food.primary, r * 0.48f, Offset(center.x, center.y - r * 0.46f))
            drawCircle(food.accent, r * 0.2f, Offset(center.x, center.y - r * 0.82f))
        }
        FoodShape.CHOCOLATE -> {
            drawRoundRect(food.primary, Offset(center.x - r * 0.72f, center.y - r * 0.84f), Size(r * 1.44f, r * 1.68f), CornerRadius(r * 0.18f, r * 0.18f))
            for (row in 0..1) {
                for (col in 0..1) {
                    drawRoundRect(
                        food.secondary,
                        Offset(center.x - r * 0.54f + col * r * 0.58f, center.y - r * 0.66f + row * r * 0.56f),
                        Size(r * 0.48f, r * 0.46f),
                        CornerRadius(r * 0.08f, r * 0.08f),
                    )
                }
            }
            drawRect(food.accent, Offset(center.x - r * 0.72f, center.y + r * 0.36f), Size(r * 1.44f, r * 0.48f))
        }
        FoodShape.ICE_CREAM -> {
            val cone = Path().apply {
                moveTo(center.x - r * 0.54f, center.y - r * 0.02f)
                lineTo(center.x + r * 0.54f, center.y - r * 0.02f)
                lineTo(center.x, center.y + r * 0.96f)
                close()
            }
            drawPath(cone, food.secondary)
            drawCircle(food.accent, r * 0.52f, Offset(center.x, center.y - r * 0.52f))
            drawCircle(food.primary, r * 0.58f, Offset(center.x, center.y - r * 0.12f))
        }
        FoodShape.SANDWICH -> {
            val tri = Path().apply {
                moveTo(center.x - r * 0.86f, center.y + r * 0.55f)
                lineTo(center.x + r * 0.86f, center.y + r * 0.55f)
                lineTo(center.x, center.y - r * 0.72f)
                close()
            }
            drawPath(tri, food.primary)
            drawLine(food.secondary, Offset(center.x - r * 0.72f, center.y + r * 0.28f), Offset(center.x + r * 0.72f, center.y + r * 0.28f), strokeWidth = (r * 0.2f).coerceAtLeast(2f))
            drawLine(food.accent, Offset(center.x - r * 0.56f, center.y + r * 0.06f), Offset(center.x + r * 0.56f, center.y + r * 0.06f), strokeWidth = (r * 0.16f).coerceAtLeast(1.8f))
        }
        FoodShape.CANDY -> {
            val leftWrap = Path().apply {
                moveTo(center.x - r * 0.45f, center.y)
                lineTo(center.x - r * 0.96f, center.y - r * 0.42f)
                lineTo(center.x - r * 0.96f, center.y + r * 0.42f)
                close()
            }
            val rightWrap = Path().apply {
                moveTo(center.x + r * 0.45f, center.y)
                lineTo(center.x + r * 0.96f, center.y - r * 0.42f)
                lineTo(center.x + r * 0.96f, center.y + r * 0.42f)
                close()
            }
            drawPath(leftWrap, food.secondary)
            drawPath(rightWrap, food.secondary)
            drawCircle(food.primary, r * 0.56f, center)
            drawLine(food.accent.copy(alpha = 0.85f), Offset(center.x - r * 0.3f, center.y - r * 0.32f), Offset(center.x + r * 0.3f, center.y + r * 0.32f), strokeWidth = (r * 0.2f).coerceAtLeast(2f), cap = StrokeCap.Round)
        }
        FoodShape.CAKE -> {
            drawRoundRect(food.primary, Offset(center.x - r * 0.78f, center.y - r * 0.2f), Size(r * 1.56f, r * 0.92f), CornerRadius(r * 0.18f, r * 0.18f))
            drawRoundRect(food.secondary, Offset(center.x - r * 0.8f, center.y - r * 0.32f), Size(r * 1.6f, r * 0.38f), CornerRadius(r * 0.18f, r * 0.18f))
            drawRect(food.accent, Offset(center.x - r * 0.1f, center.y - r * 0.78f), Size(r * 0.2f, r * 0.48f))
            drawCircle(Color(0xFFFFEA00), r * 0.16f, Offset(center.x, center.y - r * 0.9f))
        }
        FoodShape.CARROT -> {
            val body = Path().apply {
                moveTo(center.x - r * 0.46f, center.y - r * 0.36f)
                lineTo(center.x + r * 0.46f, center.y - r * 0.36f)
                lineTo(center.x, center.y + r * 0.95f)
                close()
            }
            drawPath(body, food.primary)
            drawOval(food.secondary, Offset(center.x - r * 0.44f, center.y - r * 0.9f), Size(r * 0.44f, r * 0.62f))
            drawOval(food.secondary, Offset(center.x, center.y - r * 0.9f), Size(r * 0.44f, r * 0.62f))
        }
        FoodShape.MUSHROOM -> {
            drawRoundRect(food.secondary, Offset(center.x - r * 0.34f, center.y + r * 0.05f), Size(r * 0.68f, r * 0.8f), CornerRadius(r * 0.2f, r * 0.2f))
            drawArc(food.primary, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.76f), size = Size(r * 1.76f, r * 1.66f))
            drawCircle(food.accent, r * 0.17f, Offset(center.x - r * 0.36f, center.y - r * 0.28f))
            drawCircle(food.accent, r * 0.19f, Offset(center.x + r * 0.22f, center.y - r * 0.42f))
            drawCircle(food.accent, r * 0.12f, Offset(center.x + r * 0.42f, center.y - r * 0.08f))
        }
        FoodShape.CHEESE -> {
            val wedge = Path().apply {
                moveTo(center.x - r * 0.88f, center.y + r * 0.56f)
                lineTo(center.x + r * 0.88f, center.y + r * 0.56f)
                lineTo(center.x + r * 0.88f, center.y - r * 0.25f)
                lineTo(center.x - r * 0.45f, center.y - r * 0.62f)
                close()
            }
            drawPath(wedge, food.primary)
            drawCircle(food.secondary, r * 0.2f, Offset(center.x - r * 0.25f, center.y + r * 0.15f))
            drawCircle(food.secondary, r * 0.16f, Offset(center.x + r * 0.38f, center.y + r * 0.22f))
            drawCircle(food.accent, r * 0.14f, Offset(center.x + r * 0.15f, center.y - r * 0.18f))
        }
        FoodShape.DRINK_CUP -> {
            val cup = Path().apply {
                moveTo(center.x - r * 0.56f, center.y - r * 0.48f)
                lineTo(center.x + r * 0.56f, center.y - r * 0.48f)
                lineTo(center.x + r * 0.40f, center.y + r * 0.85f)
                lineTo(center.x - r * 0.40f, center.y + r * 0.85f)
                close()
            }
            drawPath(cup, food.primary)
            drawRoundRect(food.secondary, Offset(center.x - r * 0.64f, center.y - r * 0.58f), Size(r * 1.28f, r * 0.24f), CornerRadius(r * 0.12f, r * 0.12f))
            drawLine(food.accent, Offset(center.x + r * 0.12f, center.y - r * 0.56f), Offset(center.x + r * 0.36f, center.y - r * 1.02f), strokeWidth = (r * 0.16f).coerceAtLeast(2f), cap = StrokeCap.Round)
            drawCircle(Color(0xFF3E2723), r * 0.12f, Offset(center.x - r * 0.16f, center.y + r * 0.58f))
            drawCircle(Color(0xFF3E2723), r * 0.12f, Offset(center.x + r * 0.16f, center.y + r * 0.52f))
        }
        FoodShape.SUSHI -> {
            drawOval(food.secondary, Offset(center.x - r * 0.85f, center.y - r * 0.42f), Size(r * 1.7f, r * 1.05f))
            drawOval(food.primary, Offset(center.x - r * 0.68f, center.y - r * 0.52f), Size(r * 1.36f, r * 0.72f))
            drawCircle(food.accent, r * 0.32f, Offset(center.x, center.y - r * 0.16f))
        }
        FoodShape.BOWL -> {
            drawArc(food.primary, 0f, 180f, true, Offset(center.x - r * 0.86f, center.y - r * 0.68f), Size(r * 1.72f, r * 1.62f))
            drawOval(food.secondary, Offset(center.x - r * 0.78f, center.y - r * 0.22f), Size(r * 1.56f, r * 0.46f))
            drawLine(food.accent, Offset(center.x - r * 0.2f, center.y - r * 0.16f), Offset(center.x + r * 0.76f, center.y - r * 0.84f), strokeWidth = (r * 0.12f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        }
        FoodShape.STAR_GEM -> {
            drawStarPolygon(center, r * 0.96f, r * 0.48f, 5, food.primary, food.accent)
        }
    }

    if (food.hasSparkle) {
        drawSparkles(center, r * 1.15f, timeSec, food.accent)
    }
}

private fun DrawScope.drawStarPolygon(
    center: Offset,
    outerR: Float,
    innerR: Float,
    points: Int,
    fill: Color,
    stroke: Color,
) {
    val path = Path().apply {
        val total = points * 2
        for (i in 0 until total) {
            val rad = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * (PI / points)
            val px = center.x + (rad * cos(angle)).toFloat()
            val py = center.y + (rad * sin(angle)).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, fill)
    drawPath(path, stroke, style = Stroke(width = 2f))
}

private fun DrawScope.drawSparkles(center: Offset, radius: Float, timeSec: Float, color: Color) {
    for (i in 0 until 3) {
        val a = timeSec * 2.2f + i * 2.09f
        val sx = center.x + cos(a) * radius * 0.9f
        val sy = center.y + sin(a) * radius * 0.9f
        val alpha = 0.45f + 0.55f * sin(timeSec * 6f + i * 1.5f)
        drawCircle(color.copy(alpha = alpha), radius = 2.6f, center = Offset(sx, sy))
    }
}

@Composable
fun FoodPreviewCanvas(
    food: FoodItem,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    contentDescription: String = "${food.name} preview",
) {
    val timeSec = if (animate || food.hasSparkle) {
        val inf = rememberInfiniteTransition(label = "food_preview_${food.id}")
        val t by inf.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "food_phase",
        )
        t
    } else 0f

    Canvas(modifier = modifier.fillMaxSize().semantics { this.contentDescription = contentDescription }) {
        val cell = min(size.width, size.height) * 0.92f
        drawFoodItem(
            food = food,
            center = Offset(size.width / 2f, size.height / 2f),
            cellSize = cell,
            timeSec = timeSec,
            isBonus = false,
        )
    }
}
