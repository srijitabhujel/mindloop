package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Difficulty
import com.example.data.GameMode
import com.example.data.Puzzle
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.DifficultyPill
import com.example.ui.components.MindLoopTopBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import com.example.viewmodel.MindLoopUiState

@Composable
fun ModesScreen(
    uiState: MindLoopUiState,
    onSelectMode: (GameMode) -> Unit
) {
    val c = MindLoopColors
    val snap = uiState.snapshot
    val patternSolved = PuzzleBank.patternHunterPuzzles.count { it.id in snap.solvedPuzzleIds }
    val ruleSolved = PuzzleBank.ruleBreakerPuzzles.count { it.id in snap.solvedPuzzleIds }
    val dailySolved = uiState.dailyPuzzles.count { it.id in snap.dailySolvedIds }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = snap.reducedMotion, intensity = 0.65f)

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
                    text = stringResource(R.string.modes_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Choose how you want to think today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(22.dp))

                ModeEditorialCard(
                    index = "01",
                    title = stringResource(R.string.mode_rule_breaker),
                    description = stringResource(R.string.mode_rule_breaker_desc),
                    progressText = "$ruleSolved / ${PuzzleBank.ruleBreakerPuzzles.size}",
                    progress = ruleSolved.toFloat() / PuzzleBank.ruleBreakerPuzzles.size,
                    accentDot = true,
                    testTag = "modes_card_rule_breaker",
                    onClick = { onSelectMode(GameMode.RULE_BREAKER) }
                )
                Spacer(Modifier.height(12.dp))
                ModeEditorialCard(
                    index = "02",
                    title = stringResource(R.string.mode_pattern_hunter),
                    description = stringResource(R.string.mode_pattern_hunter_desc),
                    progressText = "$patternSolved / ${PuzzleBank.patternHunterPuzzles.size}",
                    progress = patternSolved.toFloat() / PuzzleBank.patternHunterPuzzles.size,
                    accentDot = false,
                    testTag = "modes_card_pattern_hunter",
                    onClick = { onSelectMode(GameMode.PATTERN_HUNTER) }
                )
                Spacer(Modifier.height(12.dp))
                ModeEditorialCard(
                    index = "03",
                    title = stringResource(R.string.mode_memory_loop),
                    description = stringResource(R.string.mode_memory_loop_desc),
                    progressText = "Best Rd ${snap.memoryBestRound}",
                    progress = (snap.memoryBestRound / 6f).coerceIn(0f, 1f),
                    accentDot = false,
                    testTag = "modes_card_memory_loop",
                    onClick = { onSelectMode(GameMode.MEMORY_LOOP) }
                )
                Spacer(Modifier.height(12.dp))
                ModeEditorialCard(
                    index = "04",
                    title = stringResource(R.string.daily_challenge),
                    description = stringResource(R.string.mode_daily_desc),
                    progressText = "$dailySolved / 3 today",
                    progress = dailySolved / 3f,
                    accentDot = !uiState.isDailyCompleteToday,
                    testTag = "modes_card_daily",
                    onClick = { onSelectMode(GameMode.DAILY_CHALLENGE) }
                )

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun ModeEditorialCard(
    index: String,
    title: String,
    description: String,
    progressText: String,
    progress: Float,
    accentDot: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val c = MindLoopColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = index,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (accentDot) c.accent else c.textSecondary
                    )
                    if (accentDot) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(c.accent)
                        )
                    }
                }
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = if (accentDot) c.accent else c.textPrimary,
                trackColor = c.border
            )
        }
    }
}

@Composable
fun LevelSelectScreen(
    mode: GameMode,
    uiState: MindLoopUiState,
    onBack: () -> Unit,
    onFilterChange: (Difficulty?) -> Unit,
    onSelectPuzzle: (Puzzle) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MindLoopColors
    val allPuzzles = PuzzleBank.getPuzzlesForMode(mode)
    val filter = uiState.selectedDifficultyFilter
    val filtered = if (filter == null) allPuzzles else allPuzzles.filter { it.difficulty == filter }
    val solvedSet = uiState.snapshot.solvedPuzzleIds
    val solvedCount = allPuzzles.count { it.id in solvedSet }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = uiState.snapshot.reducedMotion, intensity = 0.5f)

        Column(modifier = Modifier.fillMaxSize()) {
            MindLoopTopBar(
                title = mode.title,
                subtitle = "$solvedCount / ${allPuzzles.size} solved",
                onBack = onBack
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null to "All", Difficulty.EASY to "Easy", Difficulty.MEDIUM to "Medium", Difficulty.HARD to "Hard")
                    .forEach { (diff, label) ->
                        val selected = filter == diff
                        FilterChip(
                            selected = selected,
                            onClick = { onFilterChange(diff) },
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
                                .heightIn(min = 48.dp)
                                .testTag("filter_${label.lowercase()}")
                        )
                    }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = c.border, modifier = Modifier.widthIn(max = 560.dp))
                }
                items(filtered, key = { it.id }) { puzzle ->
                    val isSolved = puzzle.id in solvedSet
                    Column(modifier = Modifier.widthIn(max = 560.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectPuzzle(puzzle) }
                                .padding(vertical = 15.dp)
                                .testTag("level_item_${puzzle.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.width(34.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (isSolved) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Solved",
                                        tint = c.correct,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = "%02d".format(puzzle.levelNumber),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        color = if (puzzle.isRuleShift) c.accent else c.textSecondary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = puzzle.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.textPrimary
                                    )
                                    if (puzzle.isRuleShift) {
                                        Text(
                                            text = "SHIFT",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.accent
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                DifficultyPill(puzzle.difficulty)
                            }
                            Text(
                                text = "+${puzzle.difficulty.basePoints}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = c.textSecondary
                            )
                        }
                        HorizontalDivider(color = c.border)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
