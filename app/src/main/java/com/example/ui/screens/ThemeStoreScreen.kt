package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.model.ArenaShape
import com.example.data.model.GameMode
import com.example.data.repository.PersistentGameState
import com.example.game.Direction
import com.example.game.GridPoint
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.render.drawArenaSurface
import com.example.ui.render.drawFoodItem
import com.example.ui.render.drawSnake
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GameThemeSpec
import com.example.ui.theme.GameThemes
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.theme.ThemeId
import kotlin.math.min

@Composable
fun ThemeStoreScreen(
    state: PersistentGameState,
    previewThemeId: ThemeId?,
    onBack: () -> Unit,
    onPreviewTheme: (ThemeId?) -> Unit,
    onSelectOrBuyTheme: (ThemeId) -> Unit,
) {
    val activeTheme = LocalGameTheme.current
    val snakeSkin = SnakeCatalog.byId(state.selectedSnakeId)
    val foodItem = FoodCatalog.byId(state.selectedFoodId)

    BackHandler {
        if (previewThemeId != null) onPreviewTheme(null) else onBack()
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
            ) {
                GameTopBar(title = "Theme Store", coins = state.coins, onBack = onBack)

                if (previewThemeId != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = activeTheme.accentPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, activeTheme.accentPrimary),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Previewing ${GameThemes.byId(previewThemeId).title} theme",
                                style = MaterialTheme.typography.labelMedium,
                                color = activeTheme.accentPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedButton(
                                onClick = { onPreviewTheme(null) },
                                border = BorderStroke(1.dp, activeTheme.accentPrimary.copy(alpha = 0.6f)),
                            ) {
                                Text("Exit", style = MaterialTheme.typography.labelSmall, color = activeTheme.accentPrimary)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    GameThemes.all.forEach { spec ->
                        val owned = spec.id in state.unlockedThemes
                        val selected = state.selectedThemeId == spec.id
                        val isPreviewing = previewThemeId == spec.id
                        ThemeShowcaseCard(
                            spec = spec,
                            owned = owned,
                            selected = selected,
                            isPreviewing = isPreviewing,
                            affordable = state.coins >= spec.price,
                            previewSnake = snakeSkin,
                            previewFood = foodItem,
                            onPreview = { onPreviewTheme(if (isPreviewing) null else spec.id) },
                            onAction = { onSelectOrBuyTheme(spec.id) },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun ThemeShowcaseCard(
    spec: GameThemeSpec,
    owned: Boolean,
    selected: Boolean,
    isPreviewing: Boolean,
    affordable: Boolean,
    previewSnake: com.example.data.model.SnakeSkin,
    previewFood: com.example.data.model.FoodItem,
    onPreview: () -> Unit,
    onAction: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${spec.id.dbKey}"),
        shape = RoundedCornerShape(22.dp),
        color = spec.cardBg,
        border = BorderStroke(
            width = if (selected || isPreviewing) 2.2.dp else 1.2.dp,
            color = when {
                selected -> spec.accentPrimary
                isPreviewing -> GoldCoin
                else -> spec.cardBorder
            },
        ),
        tonalElevation = 6.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = spec.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = spec.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = spec.colorScheme.onSurfaceVariant,
                    )
                }
                if (selected) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = spec.accentPrimary.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = spec.accentPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                } else if (owned) {
                    Text(
                        text = "OWNED",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Miniature live arena preview
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(102.dp),
            ) {
                val cols = 14
                val rows = 5
                val cell = min(size.width / cols, size.height / rows)
                val origin = Offset((size.width - cols * cell) / 2f, (size.height - rows * cell) / 2f)
                drawArenaSurface(
                    theme = spec,
                    mode = GameMode.SQUARE_WALL,
                    shape = ArenaShape.SQUARE,
                    cols = cols,
                    rows = rows,
                    cellSize = cell,
                    origin = origin,
                    timeSec = 1.2f,
                )
                val pts = listOf(GridPoint(7, 2), GridPoint(6, 2), GridPoint(5, 2), GridPoint(4, 2), GridPoint(3, 2))
                drawFoodItem(previewFood, Offset(origin.x + 10.5f * cell, origin.y + 2.5f * cell), cell * 1.15f, 0.5f)
                drawSnake(previewSnake, pts, pts, Direction.RIGHT, false, 1f, cell, origin, 0.5f)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier.height(48.dp).testTag("theme_preview_${spec.id.dbKey}"),
                    border = BorderStroke(1.dp, spec.accentPrimary.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = spec.accentPrimary),
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isPreviewing) "Stop" else "Preview", style = MaterialTheme.typography.labelLarge)
                }

                when {
                    selected -> ArcadePrimaryButton(
                        text = "EQUIPPED",
                        onClick = {},
                        enabled = false,
                        containerColor = spec.accentPrimary,
                        contentColor = spec.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f).height(48.dp),
                    )
                    owned -> ArcadePrimaryButton(
                        text = "APPLY",
                        icon = Icons.Filled.CheckCircle,
                        onClick = onAction,
                        containerColor = spec.accentPrimary,
                        contentColor = spec.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("theme_apply_${spec.id.dbKey}"),
                    )
                    else -> ArcadePrimaryButton(
                        text = formatExact(spec.price),
                        icon = Icons.Filled.MonetizationOn,
                        enabled = affordable,
                        onClick = onAction,
                        containerColor = GoldCoin,
                        contentColor = Color(0xFF2B1C00),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("theme_buy_${spec.id.dbKey}"),
                    )
                }
            }
        }
    }
}
