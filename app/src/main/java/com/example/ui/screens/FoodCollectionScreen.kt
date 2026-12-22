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
import com.example.data.catalog.FoodCatalog
import com.example.data.model.FoodCategory
import com.example.data.model.FoodItem
import com.example.data.repository.PersistentGameState
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.PriceRow
import com.example.ui.components.TierBadge
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.components.tierColor
import com.example.ui.render.FoodPreviewCanvas
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme

@Composable
fun FoodCollectionScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onSelectOrBuy: (Int) -> Unit,
) {
    val theme = LocalGameTheme.current
    var showOwnedOnly by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(FoodCategory.ALL) }
    var previewFood by remember { mutableStateOf<FoodItem?>(null) }

    BackHandler {
        if (previewFood != null) previewFood = null else onBack()
    }

    val filteredFoods = remember(selectedCategory, showOwnedOnly, state.unlockedFoods) {
        FoodCatalog.all.filter { item ->
            val catOk = selectedCategory == FoodCategory.ALL || item.category == selectedCategory
            val ownedOk = !showOwnedOnly || item.id in state.unlockedFoods
            catOk && ownedOk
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
                    title = "Foods (${state.unlockedFoods.size}/100)",
                    coins = state.coins,
                    onBack = onBack,
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = showOwnedOnly,
                            onClick = { showOwnedOnly = !showOwnedOnly },
                            label = {
                                Text("Owned", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldSuccess.copy(alpha = 0.22f),
                                selectedLabelColor = EmeraldSuccess,
                            ),
                        )
                    }
                    items(FoodCategory.entries) { cat ->
                        val active = selectedCategory == cat
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(cat.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.accentPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = theme.accentPrimary,
                            ),
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(filteredFoods, key = { it.id }) { food ->
                        val owned = food.id in state.unlockedFoods
                        val selected = state.selectedFoodId == food.id
                        FoodGridCard(
                            food = food,
                            owned = owned,
                            selected = selected,
                            affordable = state.coins >= food.price,
                            onClick = { previewFood = food },
                        )
                    }
                }
            }
        }
    }

    previewFood?.let { food ->
        val owned = food.id in state.unlockedFoods
        val selected = state.selectedFoodId == food.id
        FoodPreviewDialog(
            food = food,
            owned = owned,
            selected = selected,
            coins = state.coins,
            onDismiss = { previewFood = null },
            onAction = {
                onSelectOrBuy(food.id)
                if (owned || state.coins >= food.price) {
                    previewFood = null
                }
            },
        )
    }
}

@Composable
private fun FoodGridCard(
    food: FoodItem,
    owned: Boolean,
    selected: Boolean,
    affordable: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("food_card_${food.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) theme.accentPrimary.copy(alpha = 0.14f) else theme.cardBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) theme.accentPrimary else theme.cardBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "+${food.coinReward}c",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin,
                    fontWeight = FontWeight.Bold,
                )
                when {
                    selected -> Icon(Icons.Filled.CheckCircle, "Selected", tint = theme.accentPrimary, modifier = Modifier.size(16.dp))
                    !owned -> Icon(Icons.Filled.Lock, "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                }
            }

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                FoodPreviewCanvas(food = food, animate = false)
            }

            Text(
                text = food.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            when {
                selected -> Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                owned -> Text("OWNED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                else -> PriceRow(price = food.price, affordable = affordable)
            }
        }
    }
}

@Composable
private fun FoodPreviewDialog(
    food: FoodItem,
    owned: Boolean,
    selected: Boolean,
    coins: Long,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val affordable = coins >= food.price

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = theme.cardBg,
            border = BorderStroke(1.8.dp, tierColor(food.tier).copy(alpha = 0.7f)),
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
                    TierBadge(tier = food.tier, label = "${food.tierLabel} • ${food.category.title}")
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(food.primary.copy(alpha = 0.25f), theme.bgBottom)
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    FoodPreviewCanvas(food = food, animate = true)
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = food.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = GoldCoin.copy(alpha = 0.14f),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Coins / Bite", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("+${food.coinReward}", style = MaterialTheme.typography.titleLarge, color = GoldCoin, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = theme.accentPrimary.copy(alpha = 0.14f),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Score / Bite", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("+${food.scoreBonus}", style = MaterialTheme.typography.titleLarge, color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                when {
                    selected -> ArcadePrimaryButton(
                        text = "CURRENTLY EQUIPPED",
                        onClick = onDismiss,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    owned -> ArcadePrimaryButton(
                        text = "SELECT FOOD",
                        icon = Icons.Filled.CheckCircle,
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth().testTag("food_dialog_select_button"),
                    )
                    else -> ArcadePrimaryButton(
                        text = if (affordable) "BUY • ${formatExact(food.price)}" else "NEED ${formatExact(food.price)}",
                        icon = Icons.Filled.MonetizationOn,
                        enabled = affordable,
                        onClick = onAction,
                        containerColor = GoldCoin,
                        contentColor = Color(0xFF2B1C00),
                        modifier = Modifier.fillMaxWidth().testTag("food_dialog_buy_button"),
                    )
                }
            }
        }
    }
}
