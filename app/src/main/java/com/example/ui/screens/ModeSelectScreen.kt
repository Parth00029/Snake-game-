package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ArenaShape
import com.example.data.model.GameMode
import com.example.data.repository.PersistentGameState
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.PriceRow
import com.example.ui.components.ThemedBackdrop
import com.example.ui.render.drawArenaSurface
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalGameTheme
import kotlin.math.min

@Composable
fun ModeSelectScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectOrBuyShape: (ArenaShape) -> Unit,
    onPlayMode: (GameMode, ArenaShape) -> Unit,
) {
    val theme = LocalGameTheme.current
    BackHandler { onBack() }

    ThemedBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
            ) {
                GameTopBar(title = "Game Modes", coins = state.coins, onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ModeCard(
                        mode = GameMode.NO_WALL,
                        icon = Icons.Filled.AllInclusive,
                        selected = state.selectedMode == GameMode.NO_WALL,
                        accent = theme.accentPrimary,
                        onClick = { onSelectMode(GameMode.NO_WALL) },
                    )
                    ModeCard(
                        mode = GameMode.SQUARE_WALL,
                        icon = Icons.Filled.CropSquare,
                        selected = state.selectedMode == GameMode.SQUARE_WALL,
                        accent = theme.accentSecondary,
                        onClick = { onSelectMode(GameMode.SQUARE_WALL) },
                    )
                    ModeCard(
                        mode = GameMode.SHAPED_ARENA,
                        icon = Icons.Filled.Hexagon,
                        selected = state.selectedMode == GameMode.SHAPED_ARENA,
                        accent = Color(0xFFFFB74D),
                        onClick = { onSelectMode(GameMode.SHAPED_ARENA) },
                    )

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "8 Arena Shapes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Tap any unlocked shape to select it, or unlock with coins.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    ArenaShape.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { shape ->
                                val owned = shape in state.unlockedShapes
                                val active = state.selectedMode == GameMode.SHAPED_ARENA && state.selectedShape == shape
                                ShapeTile(
                                    shape = shape,
                                    owned = owned,
                                    active = active,
                                    affordable = state.coins >= shape.price,
                                    onClick = { onSelectOrBuyShape(shape) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    ArcadePrimaryButton(
                        text = "PLAY ${
                            if (state.selectedMode == GameMode.SHAPED_ARENA) state.selectedShape.title.uppercase()
                            else state.selectedMode.title.uppercase()
                        }",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { onPlayMode(state.selectedMode, state.selectedShape) },
                        modifier = Modifier.fillMaxWidth().testTag("mode_play_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    mode: GameMode,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.dbKey}"),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else theme.cardBg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else theme.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.18f),
                modifier = Modifier.size(50.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = accent, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun ShapeTile(
    shape: ArenaShape,
    owned: Boolean,
    active: Boolean,
    affordable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("shape_tile_${shape.dbKey}"),
        shape = RoundedCornerShape(18.dp),
        color = if (active) theme.accentPrimary.copy(alpha = 0.14f) else theme.cardBg,
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) theme.accentPrimary else theme.cardBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    val cell = min(size.width / shape.cols, size.height / shape.rows)
                    val origin = Offset(
                        (size.width - shape.cols * cell) / 2f,
                        (size.height - shape.rows * cell) / 2f,
                    )
                    drawArenaSurface(
                        theme = theme,
                        mode = GameMode.SHAPED_ARENA,
                        shape = shape,
                        cols = shape.cols,
                        rows = shape.rows,
                        cellSize = cell,
                        origin = origin,
                        timeSec = 0f,
                    )
                }
                if (!owned) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd),
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = Color.White,
                            modifier = Modifier.padding(4.dp).size(14.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = shape.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            when {
                active -> Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                owned -> Text("OWNED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                else -> PriceRow(price = shape.price, affordable = affordable)
            }
        }
    }
}
