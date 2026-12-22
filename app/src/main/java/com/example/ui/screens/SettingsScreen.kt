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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ControlScheme
import com.example.data.model.DifficultyPreset
import com.example.data.repository.PersistentGameState
import com.example.ui.components.GameTopBar
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.formatExact
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.LocalGameTheme

@Composable
fun SettingsScreen(
    state: PersistentGameState,
    onBack: () -> Unit,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onToggleMoveSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectControls: (ControlScheme) -> Unit,
    onSelectDifficulty: (DifficultyPreset) -> Unit,
    onResetProgress: () -> Unit,
) {
    val theme = LocalGameTheme.current
    var showResetConfirm by remember { mutableStateOf(false) }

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
                GameTopBar(title = "Settings", coins = state.coins, onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Audio card
                    SectionCard(title = "Audio") {
                        SwitchRow(
                            title = "Mute All Audio",
                            subtitle = "Silence background music and effects",
                            checked = state.isMuted,
                            onCheckedChange = { onToggleMute() },
                            testTag = "settings_mute_switch",
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.MusicNote, null, tint = theme.accentPrimary)
                            Text("Music Volume", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text("${(state.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = theme.accentPrimary)
                        }
                        Slider(
                            value = state.musicVolume,
                            onValueChange = onMusicVolume,
                            enabled = !state.isMuted,
                            colors = SliderDefaults.colors(thumbColor = theme.accentPrimary, activeTrackColor = theme.accentPrimary),
                            modifier = Modifier.testTag("settings_music_slider"),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.VolumeUp, null, tint = theme.accentSecondary)
                            Text("Sound Effects", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text("${(state.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = theme.accentSecondary)
                        }
                        Slider(
                            value = state.sfxVolume,
                            onValueChange = onSfxVolume,
                            enabled = !state.isMuted,
                            colors = SliderDefaults.colors(thumbColor = theme.accentSecondary, activeTrackColor = theme.accentSecondary),
                            modifier = Modifier.testTag("settings_sfx_slider"),
                        )
                        SwitchRow(
                            title = "Movement Tick Sound",
                            subtitle = "Subtle retro click on directional turns",
                            checked = state.moveSoundEnabled,
                            onCheckedChange = { onToggleMoveSound() },
                            testTag = "settings_move_sound_switch",
                        )
                    }

                    // Controls & Gameplay card
                    SectionCard(title = "Controls & Gameplay") {
                        Text("Control Style", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ControlScheme.entries.forEach { scheme ->
                                FilterChip(
                                    selected = state.controlScheme == scheme,
                                    onClick = { onSelectControls(scheme) },
                                    label = { Text(scheme.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = theme.accentPrimary.copy(alpha = 0.22f),
                                        selectedLabelColor = theme.accentPrimary,
                                    ),
                                    modifier = Modifier.weight(1f).testTag("control_${scheme.dbKey}"),
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("Base Speed", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DifficultyPreset.entries.forEach { diff ->
                                FilterChip(
                                    selected = state.difficulty == diff,
                                    onClick = { onSelectDifficulty(diff) },
                                    label = { Text(diff.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = theme.accentSecondary.copy(alpha = 0.22f),
                                        selectedLabelColor = theme.accentSecondary,
                                    ),
                                    modifier = Modifier.weight(1f).testTag("difficulty_${diff.dbKey}"),
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        SwitchRow(
                            title = "Haptic Feedback",
                            subtitle = "Gentle tactile pulse on turns",
                            checked = state.hapticsEnabled,
                            onCheckedChange = { onToggleHaptics() },
                            testTag = "settings_haptics_switch",
                        )
                    }

                    // Stats summary card
                    SectionCard(title = "Lifetime Stats") {
                        StatRow("Games Played", formatExact(state.gamesPlayed.toLong()))
                        StatRow("Highest Score", formatExact(state.highScore.toLong()))
                        StatRow("Food Collected", formatExact(state.totalFoodCollected.toLong()))
                        StatRow("Lifetime Coins", formatExact(state.lifetimeCoinsEarned))
                        StatRow("Best Survival", "${state.bestSurvivalSeconds}s")
                        StatRow("Collection", "${state.unlockedSnakes.size}/100 Snakes • ${state.unlockedFoods.size}/100 Foods")
                    }

                    // Reset section
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_reset_button"),
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null)
                        Text("  Reset Saved Progress", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears all coins, high scores, unlocked snakes, foods, themes, shapes, and mission progress.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CrimsonAlert),
                ) {
                    Text("Reset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = theme.cardBg,
        border = BorderStroke(1.dp, theme.cardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = theme.accentPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
