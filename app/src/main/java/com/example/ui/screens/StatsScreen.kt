package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Achievement
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import com.example.viewmodel.MindLoopUiState

@Composable
fun StatsScreen(uiState: MindLoopUiState) {
    val c = MindLoopColors
    val snap = uiState.snapshot
    val totalLogic = PuzzleBank.allLogicPuzzles.size
    val solvedLogic = snap.solvedPuzzleIds.size
    val overallProgress = solvedLogic.toFloat() / totalLogic.coerceAtLeast(1)

    val patternSolved = PuzzleBank.patternHunterPuzzles.count { it.id in snap.solvedPuzzleIds }
    val ruleSolved = PuzzleBank.ruleBreakerPuzzles.count { it.id in snap.solvedPuzzleIds }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = snap.reducedMotion, intensity = 0.55f)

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
                    text = stringResource(R.string.stats_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(22.dp))

                // Overall summary row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressRing(
                        progress = overallProgress,
                        size = 80.dp,
                        strokeWidth = 5.dp
                    ) {
                        Text(
                            text = "${(overallProgress * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = c.textPrimary
                        )
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text(
                            text = "LEVEL ${uiState.playerLevel}  ·  ${uiState.playerRank.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = c.accent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$solvedLogic / $totalLogic puzzles solved",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.textPrimary
                        )
                        Text(
                            text = "${snap.ruleShiftSolvedCount} Rule Shifts  ·  ${snap.hintsUsed} hints used",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(18.dp))

                // Minimal 4-stat hairline row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatColumn("SCORE", "${snap.totalScore}")
                    StatColumn("BEST", "${snap.bestScore}")
                    StatColumn("ACCURACY", "${uiState.accuracyPercent}%")
                    StatColumn("STREAK", "${snap.bestStreak}")
                }

                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(24.dp))

                Text(
                    text = "MODE PROGRESS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                ModeProgressBar("Rule Breaker", ruleSolved, PuzzleBank.ruleBreakerPuzzles.size, c.accent)
                Spacer(Modifier.height(14.dp))
                ModeProgressBar("Pattern Hunter", patternSolved, PuzzleBank.patternHunterPuzzles.size, c.textPrimary)
                Spacer(Modifier.height(14.dp))
                ModeProgressBar("Memory Loop", snap.memoryBestRound.coerceAtMost(6), 6, c.correct, "Rd ${snap.memoryBestRound}")
                Spacer(Modifier.height(14.dp))
                ModeProgressBar("Daily Challenge", snap.dailyDaysCompleted.coerceAtMost(7), 7, c.sand, "${snap.dailyDaysCompleted} days")

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "BADGES  (${snap.unlockedBadges.size}/${PuzzleBank.allAchievements.size})",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.textSecondary
                )
                Spacer(Modifier.height(12.dp))

                val badgeRows = PuzzleBank.allAchievements.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    badgeRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                val unlocked = badge.id in snap.unlockedBadges
                                BadgeTile(
                                    badge = badge,
                                    unlocked = unlocked,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    val c = MindLoopColors
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = c.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textSecondary
        )
    }
}

@Composable
private fun ModeProgressBar(
    label: String,
    value: Int,
    total: Int,
    color: Color,
    overrideLabel: String? = null
) {
    val c = MindLoopColors
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(
                text = overrideLabel ?: "$value / $total",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = c.textSecondary
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = color,
            trackColor = c.border
        )
    }
}

@Composable
private fun BadgeTile(
    badge: Achievement,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val c = MindLoopColors
    val icon: ImageVector = when (badge.iconKey) {
        "bolt" -> Icons.Outlined.Bolt
        "grid" -> Icons.Outlined.GridView
        "swap" -> Icons.Outlined.SwapHoriz
        "eye" -> Icons.Outlined.Visibility
        "flame" -> Icons.Outlined.LocalFireDepartment
        "memory" -> Icons.Outlined.Memory
        "sun" -> Icons.Outlined.WbSunny
        else -> Icons.Outlined.EmojiEvents
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (unlocked) c.surface else c.background)
            .border(
                1.dp,
                if (unlocked) c.accent.copy(alpha = 0.55f) else c.border,
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp)
    ) {
        Icon(
            imageVector = if (unlocked) icon else Icons.Outlined.Lock,
            contentDescription = badge.title,
            tint = if (unlocked) c.accent else c.textSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (unlocked) c.textPrimary else c.textSecondary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = badge.description,
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            lineHeight = 15.sp
        )
    }
}
