package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.theme.MindLoopColors
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.MindLoopUiState

@Composable
fun SettingsScreen(
    uiState: MindLoopUiState,
    onSetTheme: (ThemeMode) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onViewWelcome: () -> Unit,
    onResetProgress: () -> Unit
) {
    val c = MindLoopColors
    val snap = uiState.snapshot
    var showResetDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = snap.reducedMotion, intensity = 0.48f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp)) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(26.dp))

                Text(
                    text = "APPEARANCE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ThemeMode.DARK to "Dark",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.SYSTEM to "System"
                    ).forEach { (mode, label) ->
                        val selected = snap.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSetTheme(mode) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = c.primaryButtonBg,
                                selectedLabelColor = c.primaryButtonFg,
                                containerColor = c.surface,
                                labelColor = c.textSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = c.border,
                                selectedBorderColor = c.primaryButtonBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("theme_chip_${label.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))
                Text(
                    text = "PREFERENCES",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = c.border)

                SettingSwitchRow(
                    title = "Sound Effects",
                    subtitle = "Subtle chimes for taps, wins & shifts",
                    checked = snap.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "setting_sound_switch"
                )
                HorizontalDivider(color = c.border)
                SettingSwitchRow(
                    title = "Haptic Feedback",
                    subtitle = "Light tactile taps on interactions",
                    checked = snap.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "setting_haptics_switch"
                )
                HorizontalDivider(color = c.border)
                SettingSwitchRow(
                    title = "Reduced Motion",
                    subtitle = "Pause ambient background drift",
                    checked = snap.reducedMotion,
                    onCheckedChange = onToggleReducedMotion,
                    testTag = "setting_motion_switch"
                )
                HorizontalDivider(color = c.border)

                Spacer(Modifier.height(26.dp))
                Text(
                    text = "DATA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = c.border)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clickable(onClick = onViewWelcome)
                        .padding(vertical = 12.dp)
                        .testTag("setting_welcome_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("View Welcome Screen", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("Replay the intro overview", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
                HorizontalDivider(color = c.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clickable { showResetDialog = true }
                        .padding(vertical = 12.dp)
                        .testTag("setting_reset_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reset Progress", style = MaterialTheme.typography.titleSmall, color = c.wrong)
                        Text("Clear scores, streaks, solved puzzles & badges", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
                HorizontalDivider(color = c.border)

                Spacer(Modifier.height(26.dp))
                Text(
                    text = "MINDLOOP v1.0  ·  ${PuzzleBank.allLogicPuzzles.size} offline puzzles  ·  Stored locally",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(28.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = c.surface,
            title = { Text("Reset all progress?", color = c.textPrimary) },
            text = {
                Text(
                    "Your solved puzzles, scores, streaks, and badges will be cleared. Your theme and sound settings will stay.",
                    color = c.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset", color = c.wrong, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = c.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val c = MindLoopColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.primaryButtonFg,
                checkedTrackColor = c.accent,
                uncheckedThumbColor = c.textSecondary,
                uncheckedTrackColor = c.surfaceElevated,
                uncheckedBorderColor = c.border
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
