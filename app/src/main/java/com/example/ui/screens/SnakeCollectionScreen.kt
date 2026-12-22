package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.catalog.SnakeCatalog
import com.example.data.model.SnakeSkin
import com.example.data.repository.PersistentGameState
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.PriceRow
import com.example.ui.components.TierBadge
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.components.tierColor
import com.example.ui.render.SnakePreviewCanvas
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme

@Composable
fun SnakeCollectionScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onSelectOrBuy: (Int) -> Unit,
) {
    val theme = LocalGameTheme.current
    // filter: 0 = All, -1 = Owned, 1..5 = Tiers
    var selectedFilter by remember { mutableIntStateOf(0) }
    var previewSnake by remember { mutableStateOf<SnakeSkin?>(null) }

    BackHandler {
        if (previewSnake != null) previewSnake = null else onBack()
    }

    val filterOptions = remember {
        listOf(
            0 to "All (100)",
            -1 to "Owned",
            1 to "Classic",
            2 to "Rare",
            3 to "Epic",
            4 to "Legendary",
            5 to "Mythic",
        )
    }

    val filteredSnakes = remember(selectedFilter, state.unlockedSnakes) {
        when (selectedFilter) {
            0 -> SnakeCatalog.all
            -1 -> SnakeCatalog.all.filter { it.id in state.unlockedSnakes }
            else -> SnakeCatalog.all.filter { it.tier == selectedFilter }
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
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
            ) {
                GameTopBar(
                    title = "Snakes (${state.unlockedSnakes.size}/100)",
                    coins = state.coins,
                    onBack = onBack,
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filterOptions) { (key, label) ->
                        val active = selectedFilter == key
                        FilterChip(
                            selected = active,
                            onClick = { selectedFilter = key },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.accentPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = theme.accentPrimary,
                            ),
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(filteredSnakes, key = { it.id }) { skin ->
                        val owned = skin.id in state.unlockedSnakes
                        val selected = state.selectedSnakeId == skin.id
                        SnakeGridCard(
                            skin = skin,
                            owned = owned,
                            selected = selected,
                            affordable = state.coins >= skin.price,
                            onClick = { previewSnake = skin },
                        )
                    }
                }
            }
        }
    }

    previewSnake?.let { skin ->
        val owned = skin.id in state.unlockedSnakes
        val selected = state.selectedSnakeId == skin.id
        SnakePreviewDialog(
            skin = skin,
            owned = owned,
            selected = selected,
            coins = state.coins,
            onDismiss = { previewSnake = null },
            onAction = {
                onSelectOrBuy(skin.id)
                if (owned || state.coins >= skin.price) {
                    previewSnake = null
                }
            },
        )
    }
}

@Composable
private fun SnakeGridCard(
    skin: SnakeSkin,
    owned: Boolean,
    selected: Boolean,
    affordable: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val tColor = tierColor(skin.tier)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("snake_card_${skin.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) theme.accentPrimary.copy(alpha = 0.14f) else theme.cardBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) theme.accentPrimary else theme.cardBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TierBadge(tier = skin.tier, label = "#${skin.id}")
                when {
                    selected -> Icon(Icons.Filled.CheckCircle, "Selected", tint = theme.accentPrimary, modifier = Modifier.size(18.dp))
                    !owned -> Icon(Icons.Filled.Lock, "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(skin.glowColor.copy(alpha = 0.22f), theme.bgBottom.copy(alpha = 0.8f))
                        )
                    ),
            ) {
                SnakePreviewCanvas(
                    skin = skin,
                    segmentCount = 5,
                    animate = false,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = skin.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = skin.tierLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = tColor,
                )
                when {
                    selected -> Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                    owned -> Text("OWNED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    else -> PriceRow(price = skin.price, affordable = affordable)
                }
            }
        }
    }
}

@Composable
private fun SnakePreviewDialog(
    skin: SnakeSkin,
    owned: Boolean,
    selected: Boolean,
    coins: Long,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val affordable = coins >= skin.price

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = theme.cardBg,
            border = BorderStroke(1.8.dp, tierColor(skin.tier).copy(alpha = 0.7f)),
            tonalElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TierBadge(tier = skin.tier, label = "${skin.tierLabel} • #${skin.id}")
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(skin.glowColor.copy(alpha = 0.28f), theme.bgBottom)
                            )
                        ),
                ) {
                    SnakePreviewCanvas(
                        skin = skin,
                        segmentCount = 7,
                        animate = true,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = skin.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = skin.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Style: ${skin.pattern.name.replace('_', ' ')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.accentSecondary,
                )

                Spacer(Modifier.height(18.dp))

                when {
                    selected -> ArcadePrimaryButton(
                        text = "CURRENTLY EQUIPPED",
                        onClick = onDismiss,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    owned -> ArcadePrimaryButton(
                        text = "SELECT SNAKE",
                        icon = Icons.Filled.CheckCircle,
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth().testTag("snake_dialog_select_button"),
                    )
                    else -> ArcadePrimaryButton(
                        text = if (affordable) "UNLOCK • ${formatExact(skin.price)}" else "NEED ${formatExact(skin.price)}",
                        icon = Icons.Filled.MonetizationOn,
                        enabled = affordable,
                        onClick = onAction,
                        containerColor = GoldCoin,
                        contentColor = Color(0xFF2B1C00),
                        modifier = Modifier.fillMaxWidth().testTag("snake_dialog_buy_button"),
                    )
                }
            }
        }
    }
}
