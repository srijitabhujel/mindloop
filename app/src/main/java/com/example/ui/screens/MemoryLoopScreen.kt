package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemoryDifficulty
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.GeometricShapeIcon
import com.example.ui.components.MindLoopCard
import com.example.ui.components.MindLoopPrimaryButton
import com.example.ui.components.MindLoopSecondaryButton
import com.example.ui.components.MindLoopTopBar
import com.example.ui.components.RuleShiftBanner
import com.example.ui.components.tileToneColor
import com.example.ui.components.tileToneContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import com.example.viewmodel.MemoryPhase
import com.example.viewmodel.MemoryUiState

@Composable
fun MemoryLoopScreen(
    state: MemoryUiState,
    bestRound: Int,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onSelectDifficulty: (MemoryDifficulty) -> Unit,
    onStart: () -> Unit,
    onTileTap: (Int) -> Unit,
    onReplaySequence: () -> Unit,
    onNextRound: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MindLoopColors

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = reducedMotion, intensity = 0.5f)

        Column(modifier = Modifier.fillMaxSize()) {
            MindLoopTopBar(
                title = "Memory Loop",
                subtitle = "Round ${state.round} / ${state.difficulty.targetRounds}  ·  Best Rd $bestRound",
                onBack = onBack,
                trailing = {
                    Text(
                        text = "${state.sessionScore} pts",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.textPrimary,
                        modifier = Modifier.padding(end = 14.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 500.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.phase == MemoryPhase.READY) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            MemoryDifficulty.entries.forEach { diff ->
                                val selected = state.difficulty == diff
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectDifficulty(diff) },
                                    label = {
                                        Text(
                                            text = diff.label,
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
                                        .heightIn(min = 48.dp)
                                        .testTag("memory_diff_${diff.label.lowercase()}")
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    if (state.isReversedShift && state.phase != MemoryPhase.READY) {
                        RuleShiftBanner(
                            message = "Tap the sequence in REVERSE order.",
                            pulsing = state.phase == MemoryPhase.SHOWING,
                            reducedMotion = reducedMotion
                        )
                        Spacer(Modifier.height(14.dp))
                    }

                    MindLoopCard(contentPadding = 16.dp) {
                        val (headline, subline, accent) = when (state.phase) {
                            MemoryPhase.READY -> Triple(
                                "Memorize & echo",
                                "Watch ${state.difficulty.startLength} shapes pulse, then tap them back.",
                                c.textPrimary
                            )
                            MemoryPhase.SHOWING -> Triple(
                                "Watch closely",
                                "${state.sequence.size} flashes in order",
                                c.accent
                            )
                            MemoryPhase.INPUT -> Triple(
                                if (state.isReversedShift) "Reverse order" else "Your turn",
                                "${state.playerInput.size} of ${state.sequence.size} matched",
                                c.textPrimary
                            )
                            MemoryPhase.ROUND_CLEAR -> Triple(
                                "Round ${state.round} cleared",
                                "Ready for one more symbol?",
                                c.correct
                            )
                            MemoryPhase.MISTAKE -> Triple(
                                "Loop broken",
                                state.mistakeHint,
                                c.wrong
                            )
                        }

                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subline,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (state.sequence.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                state.sequence.indices.forEach { i ->
                                    val filled = i < state.playerInput.size
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    state.phase == MemoryPhase.ROUND_CLEAR -> c.correct
                                                    filled -> c.accent
                                                    else -> c.border
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    val rows = PuzzleBank.memorySymbols.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { sym ->
                                    val isLit = state.activeTileIndex == sym.index
                                    val toneColor = tileToneColor(sym.tone)
                                    val baseBg = tileToneContainer(sym.tone)
                                    val bg by animateColorAsState(
                                        targetValue = if (isLit) toneColor else baseBg,
                                        animationSpec = tween(140),
                                        label = "mem_tile_bg"
                                    )
                                    val scale by animateFloatAsState(
                                        targetValue = if (isLit && !reducedMotion) 1.03f else 1f,
                                        animationSpec = tween(120),
                                        label = "mem_tile_scale"
                                    )
                                    val activeContent = if (c.isDark) Color(0xFF111113) else Color.White
                                    Surface(
                                        onClick = { onTileTap(sym.index) },
                                        enabled = state.phase == MemoryPhase.INPUT,
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            width = if (isLit) 1.5.dp else 1.dp,
                                            color = if (isLit) toneColor else c.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1.38f)
                                            .scale(scale)
                                            .testTag("memory_tile_${sym.index}")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            GeometricShapeIcon(
                                                shape = sym.shape,
                                                tone = sym.tone,
                                                size = 38.dp,
                                                overrideColor = if (isLit) activeContent else toneColor
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = sym.label,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                color = if (isLit) activeContent else c.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    when (state.phase) {
                        MemoryPhase.READY -> {
                            MindLoopPrimaryButton(
                                text = "Start Round 1",
                                onClick = onStart,
                                testTag = "memory_start_button"
                            )
                        }
                        MemoryPhase.ROUND_CLEAR -> {
                            MindLoopPrimaryButton(
                                text = "Next Round (${state.round + 1})",
                                onClick = onNextRound,
                                testTag = "memory_next_round_button",
                                accentCyan = true
                            )
                        }
                        MemoryPhase.MISTAKE -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MindLoopSecondaryButton(
                                    text = "Watch Again",
                                    onClick = onReplaySequence,
                                    testTag = "memory_replay_button",
                                    modifier = Modifier.weight(1f)
                                )
                                MindLoopPrimaryButton(
                                    text = "Restart",
                                    onClick = onStart,
                                    testTag = "memory_restart_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        MemoryPhase.SHOWING, MemoryPhase.INPUT -> {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (state.difficulty.shiftReverseFromRound <= state.difficulty.targetRounds) {
                                    "Reverse Shift begins at Round ${state.difficulty.shiftReverseFromRound}"
                                } else {
                                    "Tap each shape in the exact order shown."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
