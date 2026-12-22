package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.model.GameMode
import com.example.data.repository.PersistentGameState
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatCoins
import com.example.ui.render.drawArenaSurface
import com.example.ui.render.drawFoodItem
import com.example.ui.render.drawSnake
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.Screen
import com.example.game.Direction
import com.example.game.GridPoint
import kotlin.math.PI
import kotlin.math.min

@Composable
fun MainMenuScreen(
    state: PersistentGameState,
    onPlay: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onToggleMute: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val equippedSnake = SnakeCatalog.byId(state.selectedSnakeId)
    val equippedFood = FoodCatalog.byId(state.selectedFoodId)
    val claimableMissionsCount = state.missions.count { it.canClaim }

    val inf = rememberInfiniteTransition(label = "menu_hero")
    val animPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "menu_phase",
    )

    ThemedBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top HUD strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = theme.cardBg.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, theme.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = stringResource(R.string.label_best),
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "BEST ${formatCoins(state.highScore.toLong())}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CoinBalancePill(coins = state.coins)
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("menu_mute_button"),
                        ) {
                            Icon(
                                imageVector = if (state.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (state.isMuted) "Unmute audio" else "Mute audio",
                                tint = if (state.isMuted) Color(0xFFFF8A80) else theme.accentPrimary,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Title block
                Text(
                    text = "ENDLESS",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 40.sp,
                        letterSpacing = 3.sp,
                    ),
                    color = theme.accentPrimary,
                    maxLines = 1,
                )
                Text(
                    text = "SNAKE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 46.sp,
                        letterSpacing = 6.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = theme.accentPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, theme.accentPrimary.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "${theme.title.uppercase()} • ${
                            if (state.selectedMode == GameMode.SHAPED_ARENA) state.selectedShape.title.uppercase()
                            else state.selectedMode.title.uppercase()
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.accentPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Live animated hero showcase bezel
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onPlay() }
                        .testTag("hero_arena_preview"),
                    shape = RoundedCornerShape(24.dp),
                    color = theme.cardBg,
                    border = BorderStroke(2.dp, theme.wallPrimary.copy(alpha = 0.7f)),
                    tonalElevation = 8.dp,
                ) {
                    Box(Modifier.fillMaxSize().padding(10.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cols = 14
                            val rows = 6
                            val cellSize = min(size.width / cols, size.height / rows)
                            val origin = Offset(
                                (size.width - cols * cellSize) / 2f,
                                (size.height - rows * cellSize) / 2f,
                            )
                            drawArenaSurface(
                                theme = theme,
                                mode = GameMode.SQUARE_WALL,
                                shape = state.selectedShape,
                                cols = cols,
                                rows = rows,
                                cellSize = cellSize,
                                origin = origin,
                                timeSec = animPhase,
                            )
                            val demoSnake = listOf(
                                GridPoint(8, 2), GridPoint(7, 2), GridPoint(6, 2),
                                GridPoint(5, 2), GridPoint(5, 3), GridPoint(4, 3),
                                GridPoint(3, 3), GridPoint(2, 3),
                            )
                            drawFoodItem(
                                food = equippedFood,
                                center = Offset(origin.x + 11.5f * cellSize, origin.y + 2.5f * cellSize),
                                cellSize = cellSize * 1.15f,
                                timeSec = animPhase,
                            )
                            drawSnake(
                                skin = equippedSnake,
                                snake = demoSnake,
                                prevSnake = demoSnake,
                                direction = Direction.RIGHT,
                                headWrapped = false,
                                stepProgress = 1f,
                                cellSize = cellSize,
                                origin = origin,
                                timeSec = animPhase,
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = theme.bgBottom.copy(alpha = 0.78f),
                        ) {
                            Text(
                                text = "${equippedSnake.name} • ${equippedFood.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Primary Play Button
                ArcadePrimaryButton(
                    text = "PLAY GAME",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("play_game_button"),
                    containerColor = theme.accentPrimary,
                    contentColor = theme.colorScheme.onPrimary,
                )

                Spacer(Modifier.height(14.dp))

                // Menu Grid Row 1: Mode + Snakes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MenuTile(
                        title = "Game Mode",
                        subtitle = if (state.selectedMode == GameMode.SHAPED_ARENA) state.selectedShape.title else state.selectedMode.title,
                        icon = Icons.Filled.GridView,
                        accent = theme.accentSecondary,
                        onClick = { onNavigate(Screen.ModeSelect) },
                        modifier = Modifier.weight(1f).testTag("menu_mode_button"),
                    )
                    MenuTile(
                        title = "Snakes",
                        subtitle = "${state.unlockedSnakes.size} / 100 owned",
                        icon = Icons.Filled.Pets,
                        accent = theme.accentPrimary,
                        onClick = { onNavigate(Screen.Snakes) },
                        modifier = Modifier.weight(1f).testTag("menu_snakes_button"),
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Menu Grid Row 2: Foods + Themes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MenuTile(
                        title = "Foods",
                        subtitle = "${state.unlockedFoods.size} / 100 owned",
                        icon = Icons.Filled.Fastfood,
                        accent = Color(0xFFFF8A65),
                        onClick = { onNavigate(Screen.Foods) },
                        modifier = Modifier.weight(1f).testTag("menu_foods_button"),
                    )
                    MenuTile(
                        title = "Themes",
                        subtitle = "${state.unlockedThemes.size} / 5 owned",
                        icon = Icons.Filled.Palette,
                        accent = Color(0xFFC084FC),
                        onClick = { onNavigate(Screen.Themes) },
                        modifier = Modifier.weight(1f).testTag("menu_themes_button"),
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Menu Grid Row 3: Daily Rewards + Missions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MenuTile(
                        title = "Daily Rewards",
                        subtitle = if (state.canClaimDaily) "Ready to claim!" else "Day ${state.dailyStreakDay}/7 done",
                        icon = Icons.Filled.CardGiftcard,
                        accent = GoldCoin,
                        badgeText = if (state.canClaimDaily) "!" else null,
                        onClick = { onNavigate(Screen.DailyRewards) },
                        modifier = Modifier.weight(1f).testTag("menu_rewards_button"),
                    )
                    MenuTile(
                        title = "Missions",
                        subtitle = if (claimableMissionsCount > 0) "$claimableMissionsCount ready" else "${state.missions.count { it.claimed }}/${state.missions.size} done",
                        icon = Icons.Filled.TrackChanges,
                        accent = Color(0xFF38BDF8),
                        badgeText = if (claimableMissionsCount > 0) "$claimableMissionsCount" else null,
                        onClick = { onNavigate(Screen.Missions) },
                        modifier = Modifier.weight(1f).testTag("menu_missions_button"),
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Settings wide bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(Screen.Settings) }
                        .testTag("menu_settings_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = theme.cardBg.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, theme.cardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Settings & Audio",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = theme.cardBg.copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.34f)),
        tonalElevation = 4.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(13.dp),
        ) {
            if (badgeText != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    shape = CircleShape,
                    color = Color(0xFFFF3D57),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
