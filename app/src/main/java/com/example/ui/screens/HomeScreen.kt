package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameMode
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.MindLoopLogoMark
import com.example.ui.components.MindLoopPrimaryButton
import com.example.ui.components.MindLoopSecondaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import com.example.viewmodel.MindLoopUiState

@Composable
fun HomeScreen(
    uiState: MindLoopUiState,
    onPlayNow: () -> Unit,
    onContinuePlaying: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenMode: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit
) {
    val c = MindLoopColors
    val snap = uiState.snapshot
    val totalLogic = PuzzleBank.allLogicPuzzles.size
    val solvedLogic = snap.solvedPuzzleIds.size
    val dailySolvedCount = uiState.dailyPuzzles.count { it.id in snap.dailySolvedIds }
    val patternSolved = PuzzleBank.patternHunterPuzzles.count { it.id in snap.solvedPuzzleIds }
    val ruleSolved = PuzzleBank.ruleBreakerPuzzles.count { it.id in snap.solvedPuzzleIds }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(
            reducedMotion = snap.reducedMotion,
            intensity = 0.8f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp)) {
                Spacer(Modifier.height(14.dp))

                // Minimal Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MindLoopLogoMark(size = 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "MINDLOOP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 2.6.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = c.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Calm editorial hero block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LEVEL ${uiState.playerLevel}  ·  ${uiState.playerRank.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.sp
                            ),
                            color = c.accent
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${snap.totalScore}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = c.textPrimary
                        )
                        Text(
                            text = "$solvedLogic of $totalLogic solved  ·  Best ${snap.bestScore}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                    }
                    CircularProgressRing(
                        progress = uiState.levelProgress,
                        size = 72.dp,
                        strokeWidth = 4.dp
                    ) {
                        Text(
                            text = "${(uiState.levelProgress * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = c.textPrimary
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                MindLoopPrimaryButton(
                    text = stringResource(R.string.play_now),
                    onClick = onPlayNow,
                    testTag = "home_play_now_button"
                )

                if (snap.solvedPuzzleIds.isNotEmpty() || snap.totalAttempts > 0) {
                    Spacer(Modifier.height(10.dp))
                    val lastModeTitle = runCatching { GameMode.valueOf(snap.lastModeName).title }
                        .getOrDefault(GameMode.PATTERN_HUNTER.title)
                    MindLoopSecondaryButton(
                        text = "Continue $lastModeTitle",
                        onClick = onContinuePlaying,
                        testTag = "home_continue_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = c.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(Modifier.height(26.dp))

                // Minimal Daily Trio card — calm editorial surface, zero neon banner
                Surface(
                    onClick = onOpenDaily,
                    shape = RoundedCornerShape(18.dp),
                    color = c.surface,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.isDailyCompleteToday) c.correct.copy(alpha = 0.5f) else c.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_daily_challenge_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isDailyCompleteToday) "DAILY  ·  DONE" else "DAILY CHALLENGE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.1.sp
                                ),
                                color = if (uiState.isDailyCompleteToday) c.correct else c.accent
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (uiState.isDailyCompleteToday) {
                                    "All three complete today"
                                } else {
                                    "Three curated puzzles"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = c.textPrimary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(3) { i ->
                                    val done = i < dailySolvedCount
                                    Box(
                                        modifier = Modifier
                                            .height(4.dp)
                                            .width(if (done) 26.dp else 18.dp)
                                            .clip(CircleShape)
                                            .background(if (done) c.accent else c.border)
                                    )
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$dailySolvedCount/3",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                color = c.textPrimary
                            )
                            if (snap.currentStreak > 0) {
                                Text(
                                    text = "${snap.currentStreak} streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(30.dp))

                // Clean editorial mode index (hairline rows instead of stacked busy cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MODES",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = c.textSecondary
                    )
                    Text(
                        text = "Stats",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenStats)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("home_view_stats_link")
                    )
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = c.border)

                MinimalModeRow(
                    index = "01",
                    title = "Rule Breaker",
                    subtitle = "Hidden rules that shift mid-puzzle",
                    meta = "$ruleSolved/${PuzzleBank.ruleBreakerPuzzles.size}",
                    testTag = "home_mode_rule_breaker",
                    onClick = { onOpenMode(GameMode.RULE_BREAKER) }
                )
                HorizontalDivider(color = c.border)
                MinimalModeRow(
                    index = "02",
                    title = "Pattern Hunter",
                    subtitle = "Numbers, shapes & visual sequences",
                    meta = "$patternSolved/${PuzzleBank.patternHunterPuzzles.size}",
                    testTag = "home_mode_pattern_hunter",
                    onClick = { onOpenMode(GameMode.PATTERN_HUNTER) }
                )
                HorizontalDivider(color = c.border)
                MinimalModeRow(
                    index = "03",
                    title = "Memory Loop",
                    subtitle = "Echo sequences in forward & reverse",
                    meta = "Rd ${snap.memoryBestRound}",
                    testTag = "home_mode_memory_loop",
                    onClick = { onOpenMode(GameMode.MEMORY_LOOP) }
                )
                HorizontalDivider(color = c.border)

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun MinimalModeRow(
    index: String,
    title: String,
    subtitle: String,
    meta: String,
    testTag: String,
    onClick: () -> Unit
) {
    val c = MindLoopColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = index,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = c.accent
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = meta,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 13.sp,
            color = c.textSecondary
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}
