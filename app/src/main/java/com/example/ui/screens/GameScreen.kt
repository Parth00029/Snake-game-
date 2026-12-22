package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.model.ControlScheme
import com.example.data.model.GameMode
import com.example.data.repository.PersistentGameState
import com.example.game.Direction
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.TactileDPad
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatCoins
import com.example.ui.components.formatExact
import com.example.ui.render.drawArenaSurface
import com.example.ui.render.drawFoodItem
import com.example.ui.render.drawSnake
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import kotlin.math.abs
import kotlin.math.min

@Composable
fun GameScreen(
    persistentState: PersistentGameState,
    snapshot: GameSnapshot,
    onDirection: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val haptics = LocalHapticFeedback.current
    val snakeSkin = remember(persistentState.selectedSnakeId) { SnakeCatalog.byId(persistentState.selectedSnakeId) }
    val foodItem = remember(persistentState.selectedFoodId) { FoodCatalog.byId(persistentState.selectedFoodId) }
    val showDPad = persistentState.controlScheme != ControlScheme.SWIPE
    val enableSwipe = persistentState.controlScheme != ControlScheme.DPAD

    BackHandler {
        if (snapshot.phase == GamePhase.PLAYING) onTogglePause()
        else onExitToMenu()
    }

    val popupPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    ThemedBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // HUD Header Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = theme.cardBg.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, theme.cardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        HudStat(
                            label = stringResource(R.string.label_score),
                            value = formatCoins(snapshot.score.toLong()),
                            valueColor = theme.accentPrimary,
                        )
                        HudStat(
                            label = stringResource(R.string.label_best),
                            value = formatCoins(maxOf(persistentState.highScore, snapshot.score).toLong()),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                        )
                        HudStat(
                            label = stringResource(R.string.label_coins),
                            value = "+${formatCoins(snapshot.coinsEarned.toLong())}",
                            valueColor = GoldCoin,
                        )
                        HudStat(
                            label = "LV ${snapshot.level}",
                            value = "${snapshot.elapsedMs / 1000}s",
                            valueColor = theme.accentSecondary,
                        )
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("game_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (snapshot.phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = stringResource(R.string.action_pause),
                                tint = theme.accentPrimary,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Responsive Arena + Optional D-Pad container
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    val availW = maxWidth
                    val availH = maxHeight
                    val reserveDPadH = if (showDPad) 196.dp else 16.dp
                    val arenaMaxH = (availH - reserveDPadH).coerceAtLeast(180.dp)

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Centered Arena Canvas maintaining exact grid proportions
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .pointerInput(enableSwipe, persistentState.hapticsEnabled) {
                                    if (!enableSwipe) return@pointerInput
                                    var accX = 0f
                                    var accY = 0f
                                    var fired = false
                                    detectDragGestures(
                                        onDragStart = {
                                            accX = 0f
                                            accY = 0f
                                            fired = false
                                        },
                                        onDrag = { _, dragAmount ->
                                            if (fired) return@detectDragGestures
                                            accX += dragAmount.x
                                            accY += dragAmount.y
                                            val threshold = 24f
                                            if (abs(accX) >= threshold || abs(accY) >= threshold) {
                                                val dir = if (abs(accX) > abs(accY)) {
                                                    if (accX > 0) Direction.RIGHT else Direction.LEFT
                                                } else {
                                                    if (accY > 0) Direction.DOWN else Direction.UP
                                                }
                                                if (persistentState.hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onDirection(dir)
                                                fired = true
                                            }
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                                    .testTag("game_arena_canvas"),
                            ) {
                                val padPx = 10f
                                val usableW = (size.width - padPx * 2f).coerceAtLeast(40f)
                                val usableH = (size.height - padPx * 2f).coerceAtLeast(40f)
                                val cellSize = min(usableW / snapshot.cols, usableH / snapshot.rows)
                                val arenaW = snapshot.cols * cellSize
                                val arenaH = snapshot.rows * cellSize
                                val origin = Offset(
                                    (size.width - arenaW) / 2f,
                                    (size.height - arenaH) / 2f,
                                )

                                drawArenaSurface(
                                    theme = theme,
                                    mode = snapshot.mode,
                                    shape = snapshot.shape,
                                    cols = snapshot.cols,
                                    rows = snapshot.rows,
                                    cellSize = cellSize,
                                    origin = origin,
                                    timeSec = snapshot.foodPulsePhase,
                                )

                                // Regular food
                                drawFoodItem(
                                    food = foodItem,
                                    center = Offset(
                                        origin.x + (snapshot.food.x + 0.5f) * cellSize,
                                        origin.y + (snapshot.food.y + 0.5f) * cellSize,
                                    ),
                                    cellSize = cellSize,
                                    timeSec = snapshot.foodPulsePhase,
                                    isBonus = false,
                                )

                                // Bonus Golden Star Food
                                snapshot.bonusFood?.let { bf ->
                                    drawFoodItem(
                                        food = foodItem,
                                        center = Offset(
                                            origin.x + (bf.x + 0.5f) * cellSize,
                                            origin.y + (bf.y + 0.5f) * cellSize,
                                        ),
                                        cellSize = cellSize,
                                        timeSec = snapshot.foodPulsePhase,
                                        isBonus = true,
                                    )
                                }

                                // Snake
                                drawSnake(
                                    skin = snakeSkin,
                                    snake = snapshot.snake,
                                    prevSnake = snapshot.prevSnake,
                                    direction = snapshot.direction,
                                    headWrapped = snapshot.headWrapped,
                                    stepProgress = snapshot.stepProgress,
                                    cellSize = cellSize,
                                    origin = origin,
                                    timeSec = snapshot.foodPulsePhase,
                                )

                                // Particle bursts
                                for (p in snapshot.particles) {
                                    drawCircle(
                                        color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                                        radius = cellSize * p.size * (0.4f + p.life * 0.6f),
                                        center = Offset(origin.x + p.x * cellSize, origin.y + p.y * cellSize),
                                    )
                                }

                                // Floating coin / level popups
                                popupPaint.textSize = (cellSize * 0.62f).coerceIn(22f, 46f)
                                for (pop in snapshot.popups) {
                                    popupPaint.color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)).toArgb()
                                    drawContext.canvas.nativeCanvas.drawText(
                                        pop.text,
                                        origin.x + pop.x * cellSize,
                                        origin.y + pop.y * cellSize,
                                        popupPaint,
                                    )
                                }
                            }
                        }

                        // Tiny subtle status hint + D-Pad
                        if (showDPad) {
                            val dpadBtn = when {
                                arenaMaxH < 300.dp || availW < 360.dp -> 52.dp
                                else -> 58.dp
                            }
                            Spacer(Modifier.height(6.dp))
                            TactileDPad(
                                onDirection = onDirection,
                                hapticsEnabled = persistentState.hapticsEnabled,
                                buttonSize = dpadBtn,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        } else {
                            Text(
                                text = "Swipe anywhere to steer • ${
                                    if (snapshot.mode == GameMode.NO_WALL) "Edges wrap around"
                                    else if (snapshot.mode == GameMode.SQUARE_WALL) "Avoid walls & tail"
                                    else "${snapshot.shape.title} arena"
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Pause Overlay
            AnimatedVisibility(
                visible = snapshot.phase == GamePhase.PAUSED,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 360.dp)
                            .fillMaxWidth()
                            .padding(24.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = theme.cardBg,
                        border = BorderStroke(1.6.dp, theme.accentPrimary.copy(alpha = 0.55f)),
                        tonalElevation = 12.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.paused_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = theme.accentPrimary,
                            )
                            Text(
                                text = "Score ${snapshot.score} • +${snapshot.coinsEarned} coins",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            ArcadePrimaryButton(
                                text = stringResource(R.string.action_resume),
                                icon = Icons.Filled.PlayArrow,
                                onClick = onTogglePause,
                                modifier = Modifier.fillMaxWidth().testTag("resume_button"),
                            )
                            ArcadePrimaryButton(
                                text = stringResource(R.string.action_restart),
                                icon = Icons.Filled.Refresh,
                                onClick = onRestart,
                                containerColor = theme.cardBorder,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth().testTag("pause_restart_button"),
                            )
                            ArcadePrimaryButton(
                                text = stringResource(R.string.action_main_menu),
                                icon = Icons.Filled.Home,
                                onClick = onExitToMenu,
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth().testTag("pause_menu_button"),
                            )
                        }
                    }
                }
            }

            // Game Over Overlay
            AnimatedVisibility(
                visible = snapshot.phase == GamePhase.GAME_OVER,
                enter = fadeIn() + scaleIn(initialScale = 0.90f),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 380.dp)
                            .fillMaxWidth()
                            .padding(24.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = theme.cardBg,
                        border = BorderStroke(2.dp, if (snapshot.isNewBest) GoldCoin else CrimsonAlert.copy(alpha = 0.75f)),
                        tonalElevation = 14.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (snapshot.isNewBest) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = GoldCoin.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, GoldCoin),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(Icons.Filled.EmojiEvents, null, tint = GoldCoin, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = stringResource(R.string.new_best_badge),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldCoin,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            Text(
                                text = stringResource(R.string.game_over_title),
                                style = MaterialTheme.typography.displayMedium,
                                color = CrimsonAlert,
                            )
                            if (snapshot.crashReason.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = snapshot.crashReason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GameOverStatCard(
                                    label = "Final Score",
                                    value = formatExact(snapshot.score.toLong()),
                                    color = theme.accentPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                GameOverStatCard(
                                    label = "High Score",
                                    value = formatExact(maxOf(persistentState.highScore, snapshot.score).toLong()),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = GoldCoin.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, null, tint = GoldCoin, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Coins Earned: +${formatExact(snapshot.coinsEarned.toLong())}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldCoin,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            ArcadePrimaryButton(
                                text = stringResource(R.string.action_restart),
                                icon = Icons.Filled.Refresh,
                                onClick = onRestart,
                                containerColor = theme.accentPrimary,
                                contentColor = theme.colorScheme.onPrimary,
                                modifier = Modifier.fillMaxWidth().testTag("game_over_restart_button"),
                            )
                            Spacer(Modifier.height(10.dp))
                            ArcadePrimaryButton(
                                text = stringResource(R.string.action_main_menu),
                                icon = Icons.Filled.Home,
                                onClick = onExitToMenu,
                                containerColor = theme.cardBorder,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth().testTag("game_over_menu_button"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
            color = valueColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun GameOverStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = theme.bgBottom.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, theme.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}
