package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.MindLoopBottomBar
import com.example.ui.components.MindLoopLogoMark
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelCompleteScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MemoryLoopScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MindLoopColors
import com.example.ui.theme.MindLoopTheme
import com.example.viewmodel.MindLoopScreen
import com.example.viewmodel.MindLoopViewModel
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MindLoopViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MindLoopTheme(themeMode = uiState.snapshot.themeMode) {
                MindLoopApp(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

@Composable
private fun MindLoopApp(
    viewModel: MindLoopViewModel,
    uiState: com.example.viewmodel.MindLoopUiState
) {
    val c = MindLoopColors
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pendingToastMessage) {
        val msg = uiState.pendingToastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    if (!uiState.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.background),
            contentAlignment = Alignment.Center
        ) {
            MindLoopLogoMark(size = 84.dp)
        }
        return
    }

    val current = uiState.currentScreen
    val showBottomBar = current is MindLoopScreen.Home ||
        current is MindLoopScreen.Modes ||
        current is MindLoopScreen.Stats ||
        current is MindLoopScreen.Settings

    if (current is MindLoopScreen.Welcome) {
        WelcomeScreen(
            reducedMotion = uiState.snapshot.reducedMotion,
            onStart = viewModel::completeWelcomeAndEnterHome
        )
        return
    }

    Scaffold(
        containerColor = c.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                MindLoopBottomBar(
                    currentScreen = current,
                    onSelect = viewModel::navigateTopTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .then(if (!showBottomBar) Modifier.navigationBarsPadding() else Modifier)
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    fadeIn(tween(if (uiState.snapshot.reducedMotion) 60 else 200)) togetherWith
                        fadeOut(tween(if (uiState.snapshot.reducedMotion) 60 else 150))
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    is MindLoopScreen.Welcome -> Unit
                    is MindLoopScreen.Home -> HomeScreen(
                        uiState = uiState,
                        onPlayNow = viewModel::playNowSmart,
                        onContinuePlaying = viewModel::continuePlaying,
                        onOpenDaily = viewModel::startDailyChallenge,
                        onOpenMode = viewModel::openModeLevelSelect,
                        onOpenSettings = { viewModel.navigateTopTab(MindLoopScreen.Settings) },
                        onOpenStats = { viewModel.navigateTopTab(MindLoopScreen.Stats) }
                    )
                    is MindLoopScreen.Modes -> ModesScreen(
                        uiState = uiState,
                        onSelectMode = viewModel::openModeLevelSelect
                    )
                    is MindLoopScreen.LevelSelect -> LevelSelectScreen(
                        mode = screen.mode,
                        uiState = uiState,
                        onBack = viewModel::popBack,
                        onFilterChange = viewModel::setDifficultyFilter,
                        onSelectPuzzle = { puzzle ->
                            viewModel.startPuzzle(screen.mode, puzzle.id, resetSession = true)
                        }
                    )
                    is MindLoopScreen.PuzzlePlay -> {
                        val active = uiState.activePuzzle
                        if (active != null) {
                            PuzzleScreen(
                                active = active,
                                totalScore = uiState.snapshot.totalScore,
                                currentStreak = uiState.snapshot.currentStreak,
                                reducedMotion = uiState.snapshot.reducedMotion,
                                onBack = viewModel::popBack,
                                onSelectOption = viewModel::submitAnswer,
                                onToggleHint = viewModel::toggleHint,
                                onRetry = viewModel::retryCurrentPuzzle,
                                onRestartFresh = viewModel::restartPuzzleFresh,
                                onRevealLogic = viewModel::revealSolution,
                                onNext = viewModel::nextPuzzle
                            )
                        }
                    }
                    is MindLoopScreen.MemoryPlay -> MemoryLoopScreen(
                        state = uiState.memoryState,
                        bestRound = uiState.snapshot.memoryBestRound,
                        reducedMotion = uiState.snapshot.reducedMotion,
                        onBack = viewModel::popBack,
                        onSelectDifficulty = viewModel::selectMemoryDifficulty,
                        onStart = { viewModel.startMemoryGame(uiState.memoryState.difficulty) },
                        onTileTap = viewModel::onMemoryTileTap,
                        onReplaySequence = viewModel::replayCurrentMemoryRound,
                        onNextRound = viewModel::advanceMemoryRound
                    )
                    is MindLoopScreen.LevelComplete -> LevelCompleteScreen(
                        data = screen,
                        reducedMotion = uiState.snapshot.reducedMotion,
                        onContinue = {
                            if (screen.nextMode != null && screen.nextPuzzleId != null) {
                                viewModel.startPuzzle(screen.nextMode, screen.nextPuzzleId, resetSession = true)
                            } else {
                                viewModel.navigateTopTab(MindLoopScreen.Home)
                            }
                        },
                        onHome = { viewModel.navigateTopTab(MindLoopScreen.Home) }
                    )
                    is MindLoopScreen.Stats -> StatsScreen(uiState = uiState)
                    is MindLoopScreen.Settings -> SettingsScreen(
                        uiState = uiState,
                        onSetTheme = viewModel::setThemeMode,
                        onToggleSound = viewModel::setSoundEnabled,
                        onToggleHaptics = viewModel::setHapticsEnabled,
                        onToggleReducedMotion = viewModel::setReducedMotion,
                        onViewWelcome = viewModel::showWelcomeIntro,
                        onResetProgress = viewModel::resetAllProgress
                    )
                }
            }
        }
    }
}
