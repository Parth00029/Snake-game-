package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyRewardDef
import com.example.data.model.GameCatalogDefaults
import com.example.data.repository.PersistentGameState
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme

@Composable
fun DailyRewardsScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onClaim: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val nextReward = GameCatalogDefaults.dailyRewards.find { it.day == state.nextDailyDay }
        ?: GameCatalogDefaults.dailyRewards.first()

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
                GameTopBar(title = "Daily Rewards", coins = state.coins, onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Hero banner card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = theme.cardBg,
                        border = BorderStroke(1.5.dp, GoldCoin.copy(alpha = 0.55f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(GoldCoin.copy(alpha = 0.16f), Color.Transparent)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = GoldCoin,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (state.canClaimDaily) "Day ${state.nextDailyDay} Reward Ready!" else "Come Back Tomorrow!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (state.canClaimDaily) {
                                    "Open Endless Snake daily to build your 7-day coin streak."
                                } else {
                                    "Current streak: ${state.dailyStreakDay} / 7 days claimed."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // 7-day reward grid
                    val rewards = GameCatalogDefaults.dailyRewards
                    rewards.take(6).chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { def ->
                                val isClaimed = if (state.canClaimDaily) {
                                    def.day < state.nextDailyDay
                                } else {
                                    def.day <= state.dailyStreakDay
                                }
                                val isToday = state.canClaimDaily && def.day == state.nextDailyDay
                                DailyRewardTile(
                                    def = def,
                                    claimed = isClaimed,
                                    isToday = isToday,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Day 7 grand bonus wide card
                    val day7 = rewards.last()
                    val day7Claimed = if (state.canClaimDaily) false else state.dailyStreakDay >= 7
                    val day7Today = state.canClaimDaily && state.nextDailyDay == 7
                    DailyRewardTile(
                        def = day7,
                        claimed = day7Claimed,
                        isToday = day7Today,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    ArcadePrimaryButton(
                        text = if (state.canClaimDaily) "CLAIM +${formatExact(nextReward.coins)} COINS" else "CLAIMED TODAY",
                        icon = if (state.canClaimDaily) Icons.Filled.MonetizationOn else Icons.Filled.CheckCircle,
                        enabled = state.canClaimDaily,
                        onClick = onClaim,
                        containerColor = GoldCoin,
                        contentColor = Color(0xFF2B1C00),
                        modifier = Modifier.fillMaxWidth().testTag("claim_daily_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyRewardTile(
    def: DailyRewardDef,
    claimed: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = when {
            isToday -> GoldCoin.copy(alpha = 0.18f)
            claimed -> EmeraldSuccess.copy(alpha = 0.12f)
            else -> theme.cardBg
        },
        border = BorderStroke(
            width = if (isToday) 2.dp else 1.dp,
            color = when {
                isToday -> GoldCoin
                claimed -> EmeraldSuccess.copy(alpha = 0.6f)
                else -> theme.cardBorder
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = def.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) GoldCoin else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
                if (claimed) {
                    Icon(Icons.Filled.CheckCircle, "Claimed", tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Filled.MonetizationOn, null, tint = GoldCoin, modifier = Modifier.size(20.dp))
                Text(
                    text = "+${formatExact(def.coins)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (claimed) EmeraldSuccess else GoldCoin,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
