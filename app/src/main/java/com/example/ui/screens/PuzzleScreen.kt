package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Puzzle
import com.example.data.PuzzleOption
import com.example.data.PuzzleVisual
import com.example.data.TransformPair
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.DifficultyPill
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
import com.example.viewmodel.ActivePuzzleUi
import com.example.viewmodel.AnswerFeedbackState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuzzleScreen(
    active: ActivePuzzleUi,
    totalScore: Int,
    currentStreak: Int,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onToggleHint: () -> Unit,
    onRetry: () -> Unit,
    onRestartFresh: () -> Unit,
    onRevealLogic: () -> Unit,
    onNext: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MindLoopColors
    val puzzle = active.puzzle

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.One, Key.A -> { onSelectOption(0); true }
                        Key.Two, Key.B -> { onSelectOption(1); true }
                        Key.Three, Key.C -> { onSelectOption(2); true }
                        Key.Four, Key.D -> { onSelectOption(3); true }
                        Key.Enter -> {
                            if (active.feedback == AnswerFeedbackState.CORRECT || active.feedback == AnswerFeedbackState.REVEALED) {
                                onNext(); true
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        AnimatedLoopBackground(reducedMotion = reducedMotion, intensity = 0.55f)

        Column(modifier = Modifier.fillMaxSize()) {
            MindLoopTopBar(
                title = active.mode.shortTitle,
                subtitle = "${active.indexInList + 1} / ${active.totalInList}",
                onBack = onBack,
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(end = 14.dp)
                    ) {
                        if (currentStreak >= 2) {
                            Text(
                                text = "${currentStreak}×",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.accent
                            )
                        }
                        Text(
                            text = "$totalScore pts",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.textPrimary
                        )
                    }
                }
            )

            LinearProgressIndicator(
                progress = { (active.indexInList + 1).toFloat() / active.totalInList.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(2.dp)
                    .clip(CircleShape),
                color = if (puzzle.isRuleShift) c.accent else c.textPrimary,
                trackColor = c.border
            )

            AnimatedContent(
                targetState = active.puzzle,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                    } else {
                        (fadeIn(tween(220)) + slideInHorizontally { it / 8 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally { -it / 8 })
                    }
                },
                label = "puzzle_transition",
                modifier = Modifier.weight(1f)
            ) { currentPuzzle ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = Modifier.widthIn(max = 540.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DifficultyPill(currentPuzzle.difficulty)
                            if (currentPuzzle.chapterLabel != null) {
                                Text(
                                    text = "·  ${currentPuzzle.chapterLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = currentPuzzle.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = c.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentPuzzle.prompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = c.textSecondary
                        )

                        if (currentPuzzle.isRuleShift && currentPuzzle.ruleShiftBanner != null) {
                            Spacer(Modifier.height(16.dp))
                            RuleShiftBanner(
                                message = currentPuzzle.ruleShiftBanner,
                                pulsing = active.showRuleShiftPulse,
                                reducedMotion = reducedMotion
                            )
                        }

                        Spacer(Modifier.height(22.dp))

                        // Puzzle board
                        MindLoopCard(
                            borderColor = if (currentPuzzle.isRuleShift) c.accent.copy(alpha = 0.4f) else c.border,
                            contentPadding = 20.dp
                        ) {
                            if (currentPuzzle.sequence.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    currentPuzzle.sequence.forEach { tile ->
                                        SequenceTileView(tile)
                                    }
                                }
                            } else if (currentPuzzle.pairs.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    currentPuzzle.pairs.forEach { pair ->
                                        TransformPairRow(pair)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Hint & Reset quiet utility row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onToggleHint,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("puzzle_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = stringResource(R.string.cd_hint),
                                    tint = c.sand,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (active.hintVisible) stringResource(R.string.hide_hint)
                                    else stringResource(R.string.hint),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.sand
                                )
                            }
                            TextButton(
                                onClick = onRestartFresh,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("puzzle_retry_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = stringResource(R.string.retry_level),
                                    tint = c.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.retry_level),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.textSecondary
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = active.hintVisible,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.sandContainer)
                                    .border(1.dp, c.sand.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = currentPuzzle.hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.textPrimary
                                )
                            }
                        }

                        // Clean 2x2 options
                        val optionRows = currentPuzzle.options.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            optionRows.forEachIndexed { rowIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEachIndexed { colIdx, option ->
                                        val optIndex = rowIdx * 2 + colIdx
                                        AnswerOptionCard(
                                            letter = ('A' + optIndex).toString(),
                                            option = option,
                                            isSelected = active.selectedOptionIndex == optIndex,
                                            isCorrectOption = optIndex == currentPuzzle.correctIndex,
                                            wasTriedWrong = optIndex in active.wrongAttempts,
                                            feedback = active.feedback,
                                            onClick = { onSelectOption(optIndex) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("option_button_$optIndex")
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        AnimatedVisibility(
                            visible = active.feedback != AnswerFeedbackState.NONE,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            FeedbackCard(
                                puzzle = currentPuzzle,
                                active = active,
                                onTryAgain = onRetry,
                                onRevealLogic = onRevealLogic,
                                onNext = onNext
                            )
                        }

                        Spacer(Modifier.height(26.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SequenceTileView(tile: PuzzleVisual) {
    val c = MindLoopColors
    when (tile) {
        is PuzzleVisual.TextTile -> {
            Box(
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceElevated)
                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tile.value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = c.textPrimary
                )
            }
        }
        is PuzzleVisual.ShapeTile -> {
            val bg = tileToneContainer(tile.tone)
            val accent = tileToneColor(tile.tone)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                GeometricShapeIcon(
                    shape = tile.shape,
                    tone = tile.tone,
                    size = 40.dp,
                    badgeText = tile.badgeText
                )
            }
        }
        is PuzzleVisual.MissingTile -> {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.accentContainer)
                    .border(1.5.dp, c.accent, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tile.symbol,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = c.accent
                )
            }
        }
    }
}

@Composable
private fun TransformPairRow(pair: TransformPair) {
    val c = MindLoopColors
    val bg = if (pair.isQuestion) c.accentContainer else c.surfaceElevated
    val borderColor = if (pair.isQuestion) c.accent.copy(alpha = 0.7f) else c.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(if (pair.isQuestion) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (pair.inputShape != null) {
                GeometricShapeIcon(
                    shape = pair.inputShape,
                    tone = pair.inputTone,
                    size = 26.dp
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = pair.input,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                color = c.textPrimary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "transforms to",
            tint = if (pair.isQuestion) c.accent else c.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (pair.isQuestion) c.surface else c.background.copy(alpha = 0.4f))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = pair.output,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (pair.isQuestion) c.accent else c.textPrimary
            )
        }
    }
}

@Composable
private fun AnswerOptionCard(
    letter: String,
    option: PuzzleOption,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    wasTriedWrong: Boolean,
    feedback: AnswerFeedbackState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MindLoopColors
    val locked = feedback == AnswerFeedbackState.CORRECT || feedback == AnswerFeedbackState.REVEALED

    val (bg, borderColor) = when {
        locked && isCorrectOption -> c.correctContainer to c.correct
        isSelected && feedback == AnswerFeedbackState.INCORRECT -> c.wrongContainer to c.wrong
        wasTriedWrong -> c.surface.copy(alpha = 0.6f) to c.wrong.copy(alpha = 0.35f)
        isSelected -> c.surfaceElevated to c.textPrimary
        else -> c.surface to c.border
    }

    Surface(
        onClick = onClick,
        enabled = !locked,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (isSelected || (locked && isCorrectOption)) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.heightIn(min = 66.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = letter,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = c.textSecondary
            )
            Spacer(Modifier.width(10.dp))
            if (option.shape != null) {
                GeometricShapeIcon(
                    shape = option.shape,
                    tone = option.tone,
                    size = 34.dp,
                    badgeText = option.badgeText
                )
                if (option.badgeText == null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = option.label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    puzzle: Puzzle,
    active: ActivePuzzleUi,
    onTryAgain: () -> Unit,
    onRevealLogic: () -> Unit,
    onNext: () -> Unit
) {
    val c = MindLoopColors
    when (active.feedback) {
        AnswerFeedbackState.CORRECT -> {
            MindLoopCard(
                backgroundColor = c.correctContainer,
                borderColor = c.correct.copy(alpha = 0.6f),
                contentPadding = 18.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Correct",
                        tint = c.correct,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (puzzle.isRuleShift) "Rule Shift adapted" else "Correct",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.correct,
                        modifier = Modifier.weight(1f)
                    )
                    val ptsText = if (active.earnedStreakBonus > 0) {
                        "+${active.earnedPoints} (+${active.earnedStreakBonus})"
                    } else {
                        "+${active.earnedPoints}"
                    }
                    Text(
                        text = ptsText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = c.correct
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = puzzle.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                MindLoopPrimaryButton(
                    text = if (active.indexInList + 1 >= active.totalInList) "View Results"
                    else stringResource(R.string.next_level),
                    onClick = onNext,
                    testTag = "puzzle_next_button"
                )
            }
        }
        AnswerFeedbackState.INCORRECT -> {
            MindLoopCard(
                backgroundColor = c.wrongContainer,
                borderColor = c.wrong.copy(alpha = 0.5f),
                contentPadding = 18.dp
            ) {
                Text(
                    text = "Not quite",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.wrong
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (puzzle.isRuleShift) {
                        "The rule shifted — compare each input and output again."
                    } else {
                        "No penalty. Look closely at what changes between tiles."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MindLoopSecondaryButton(
                        text = stringResource(R.string.try_again),
                        onClick = onTryAgain,
                        testTag = "puzzle_try_again_button",
                        modifier = Modifier.weight(1f)
                    )
                    MindLoopSecondaryButton(
                        text = stringResource(R.string.reveal_logic),
                        onClick = onRevealLogic,
                        testTag = "puzzle_reveal_button",
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = c.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
        AnswerFeedbackState.REVEALED -> {
            MindLoopCard(
                backgroundColor = c.surfaceElevated,
                borderColor = c.border,
                contentPadding = 18.dp
            ) {
                Text(
                    text = "EXPLANATION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = c.accent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = puzzle.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                MindLoopPrimaryButton(
                    text = stringResource(R.string.next_level),
                    onClick = onNext,
                    testTag = "puzzle_next_button"
                )
            }
        }
        AnswerFeedbackState.NONE -> Unit
    }
}
