package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.MissionStatus
import com.example.data.repository.PersistentGameState
import com.example.ui.components.GameTopBar
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme

@Composable
fun MissionsScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onClaimMission: (String) -> Unit,
) {
    val dailyMissions = state.missions.filter { it.def.isDaily }
    val milestones = state.missions.filter { !it.def.isDaily }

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
                GameTopBar(title = "Missions", coins = state.coins, onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Daily Challenges",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    dailyMissions.forEach { status ->
                        MissionCard(status = status, onClaim = { onClaimMission(status.def.id) })
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Career Milestones",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    milestones.forEach { status ->
                        MissionCard(status = status, onClaim = { onClaimMission(status.def.id) })
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    status: MissionStatus,
    onClaim: () -> Unit,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${status.def.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (status.canClaim) GoldCoin.copy(alpha = 0.12f) else theme.cardBg,
        border = BorderStroke(
            width = if (status.canClaim) 1.8.dp else 1.dp,
            color = when {
                status.canClaim -> GoldCoin
                status.claimed -> EmeraldSuccess.copy(alpha = 0.45f)
                else -> theme.cardBorder
            },
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = status.def.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = status.def.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(10.dp))
                when {
                    status.claimed -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.CheckCircle, "Claimed", tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                            Text("DONE", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                    status.canClaim -> {
                        Button(
                            onClick = onClaim,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldCoin,
                                contentColor = Color(0xFF2B1C00),
                            ),
                            modifier = Modifier.height(48.dp).testTag("claim_mission_${status.def.id}"),
                        ) {
                            Text("Claim +${formatExact(status.def.rewardCoins)}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    else -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.MonetizationOn, null, tint = GoldCoin, modifier = Modifier.size(16.dp))
                            Text(
                                text = "+${formatExact(status.def.rewardCoins)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldCoin,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LinearProgressIndicator(
                    progress = { status.fraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (status.isComplete) EmeraldSuccess else theme.accentPrimary,
                    trackColor = theme.bgBottom.copy(alpha = 0.7f),
                )
                Text(
                    text = "${minOf(status.progress, status.def.target)} / ${status.def.target}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
