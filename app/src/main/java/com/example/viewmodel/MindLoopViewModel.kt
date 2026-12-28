package com.example.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.Difficulty
import com.example.data.GameMode
import com.example.data.MemoryDifficulty
import com.example.data.ProgressRepository
import com.example.data.PlayerSnapshot
import com.example.data.Puzzle
import com.example.data.PuzzleBank
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class MindLoopScreen {
    data object Welcome : MindLoopScreen()
    data object Home : MindLoopScreen()
    data object Modes : MindLoopScreen()
    data class LevelSelect(val mode: GameMode) : MindLoopScreen()
    data class PuzzlePlay(val mode: GameMode, val puzzleId: String) : MindLoopScreen()
    data class MemoryPlay(val difficulty: MemoryDifficulty = MemoryDifficulty.EASY) : MindLoopScreen()
    data class LevelComplete(
        val mode: GameMode,
        val title: String,
        val subtitle: String,
        val sessionScore: Int,
        val sessionCorrect: Int,
        val sessionTotal: Int,
        val sessionBestStreak: Int,
        val newlyUnlockedBadgeIds: List<String>,
        val nextMode: GameMode? = null,
        val nextPuzzleId: String? = null
    ) : MindLoopScreen()
    data object Stats : MindLoopScreen()
    data object Settings : MindLoopScreen()
}

enum class AnswerFeedbackState {
    NONE,
    CORRECT,
    INCORRECT,
    REVEALED
}

data class ActivePuzzleUi(
    val mode: GameMode,
    val puzzle: Puzzle,
    val indexInList: Int,
    val totalInList: Int,
    val selectedOptionIndex: Int? = null,
    val wrongAttempts: Set<Int> = emptySet(),
    val feedback: AnswerFeedbackState = AnswerFeedbackState.NONE,
    val hintVisible: Boolean = false,
    val hintUsedOnThisPuzzle: Boolean = false,
    val earnedPoints: Int = 0,
    val earnedStreakBonus: Int = 0,
    val showRuleShiftPulse: Boolean = false
)

enum class MemoryPhase {
    READY,
    SHOWING,
    INPUT,
    ROUND_CLEAR,
    MISTAKE
}

data class MemoryUiState(
    val difficulty: MemoryDifficulty = MemoryDifficulty.EASY,
    val round: Int = 1,
    val sequence: List<Int> = emptyList(),
    val playerInput: List<Int> = emptyList(),
    val activeTileIndex: Int? = null,
    val phase: MemoryPhase = MemoryPhase.READY,
    val isReversedShift: Boolean = false,
    val sessionScore: Int = 0,
    val roundsCleared: Int = 0,
    val mistakeHint: String = ""
)

data class MindLoopUiState(
    val isLoaded: Boolean = false,
    val backstack: List<MindLoopScreen> = listOf(MindLoopScreen.Home),
    val snapshot: PlayerSnapshot = PlayerSnapshot(),
    val selectedDifficultyFilter: Difficulty? = null,
    val activePuzzle: ActivePuzzleUi? = null,
    val memoryState: MemoryUiState = MemoryUiState(),
    val dailyPuzzles: List<Puzzle> = PuzzleBank.getDailyPuzzles(),
    val lastSessionScore: Int = 0,
    val lastSessionCorrect: Int = 0,
    val lastSessionTotal: Int = 0,
    val lastSessionStreak: Int = 0,
    val lastSessionNewBadges: List<String> = emptyList(),
    val pendingToastMessage: String? = null
) {
    val currentScreen: MindLoopScreen
        get() = backstack.lastOrNull() ?: MindLoopScreen.Home

    val playerLevel: Int
        get() = (snapshot.totalScore / 450) + 1

    val levelProgress: Float
        get() = (snapshot.totalScore % 450) / 450f

    val playerRank: String
        get() = when (playerLevel) {
            1 -> "Loop Spark"
            2 -> "Pattern Seeker"
            3 -> "Signal Reader"
            4 -> "Rule Breaker"
            5 -> "Mind Architect"
            else -> "Loop Master"
        }

    val accuracyPercent: Int
        get() = if (snapshot.totalAttempts == 0) 0
        else ((snapshot.correctAttempts * 100f) / snapshot.totalAttempts).toInt().coerceIn(0, 100)

    val isDailyCompleteToday: Boolean
        get() = snapshot.dailyCompletedDate == PuzzleBank.todayKey()
}

class MindLoopViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)
    val soundManager = SoundManager()

    private val _uiState = MutableStateFlow(MindLoopUiState())
    val uiState: StateFlow<MindLoopUiState> = _uiState.asStateFlow()

    private var memoryJob: Job? = null
    private var ruleShiftPulseJob: Job? = null

    init {
        viewModelScope.launch {
            val initial = repository.snapshotFlow.first()
            soundManager.enabled = initial.soundEnabled
            val startScreen = if (initial.hasSeenWelcome) MindLoopScreen.Home else MindLoopScreen.Welcome
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    snapshot = initial,
                    dailyPuzzles = PuzzleBank.getDailyPuzzles(),
                    backstack = listOf(startScreen)
                )
            }
        }
    }

    private fun persist(updated: PlayerSnapshot) {
        soundManager.enabled = updated.soundEnabled
        _uiState.update { it.copy(snapshot = updated) }
        viewModelScope.launch {
            repository.saveSnapshot(updated)
        }
    }

    private fun buzz(durationMs: Long = 22L) {
        if (!_uiState.value.snapshot.hapticsEnabled) return
        runCatching {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Vibrator::class.java)
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(pendingToastMessage = null) }
    }

    fun completeWelcomeAndEnterHome() {
        soundManager.playTap()
        val updated = _uiState.value.snapshot.copy(hasSeenWelcome = true)
        persist(updated)
        _uiState.update { it.copy(backstack = listOf(MindLoopScreen.Home)) }
    }

    fun navigateTopTab(screen: MindLoopScreen) {
        soundManager.playTap()
        memoryJob?.cancel()
        _uiState.update { it.copy(backstack = listOf(screen)) }
    }

    fun pushScreen(screen: MindLoopScreen) {
        soundManager.playTap()
        _uiState.update { it.copy(backstack = it.backstack + screen) }
    }

    fun popBack() {
        soundManager.playTap()
        memoryJob?.cancel()
        _uiState.update { state ->
            if (state.backstack.size > 1) {
                state.copy(backstack = state.backstack.dropLast(1))
            } else {
                state.copy(backstack = listOf(MindLoopScreen.Home))
            }
        }
    }

    fun setDifficultyFilter(difficulty: Difficulty?) {
        soundManager.playTap()
        _uiState.update { it.copy(selectedDifficultyFilter = difficulty) }
    }

    fun playNowSmart() {
        soundManager.playTap()
        val snap = _uiState.value.snapshot
        val firstUnsolvedPattern = PuzzleBank.patternHunterPuzzles.firstOrNull {
            it.id !in snap.solvedPuzzleIds
        }
        val firstUnsolvedRule = PuzzleBank.ruleBreakerPuzzles.firstOrNull {
            it.id !in snap.solvedPuzzleIds
        }
        val target = firstUnsolvedPattern ?: firstUnsolvedRule ?: PuzzleBank.patternHunterPuzzles.first()
        startPuzzle(target.mode, target.id, resetSession = true)
    }

    fun continuePlaying() {
        soundManager.playTap()
        val snap = _uiState.value.snapshot
        val lastMode = runCatching { GameMode.valueOf(snap.lastModeName) }
            .getOrDefault(GameMode.PATTERN_HUNTER)
        when (lastMode) {
            GameMode.MEMORY_LOOP -> startMemoryGame(MemoryDifficulty.EASY)
            GameMode.DAILY_CHALLENGE -> startDailyChallenge()
            GameMode.PATTERN_HUNTER, GameMode.RULE_BREAKER -> {
                val list = PuzzleBank.getPuzzlesForMode(lastMode)
                val target = list.firstOrNull { it.id !in snap.solvedPuzzleIds }
                    ?: PuzzleBank.findById(snap.lastPuzzleId)?.takeIf { it.mode == lastMode }
                    ?: list.first()
                startPuzzle(lastMode, target.id, resetSession = true)
            }
        }
    }

    fun startDailyChallenge() {
        val daily = PuzzleBank.getDailyPuzzles()
        val snap = _uiState.value.snapshot
        val target = daily.firstOrNull { it.id !in snap.dailySolvedIds } ?: daily.first()
        _uiState.update { it.copy(dailyPuzzles = daily) }
        startPuzzle(GameMode.DAILY_CHALLENGE, target.id, resetSession = true)
    }

    fun openModeLevelSelect(mode: GameMode) {
        when (mode) {
            GameMode.DAILY_CHALLENGE -> startDailyChallenge()
            GameMode.MEMORY_LOOP -> {
                pushScreen(MindLoopScreen.MemoryPlay(MemoryDifficulty.EASY))
                prepareMemoryIdle(MemoryDifficulty.EASY)
            }
            GameMode.PATTERN_HUNTER, GameMode.RULE_BREAKER -> {
                _uiState.update { it.copy(selectedDifficultyFilter = null) }
                pushScreen(MindLoopScreen.LevelSelect(mode))
            }
        }
    }

    fun startPuzzle(mode: GameMode, puzzleId: String, resetSession: Boolean = false) {
        val list = if (mode == GameMode.DAILY_CHALLENGE) {
            _uiState.value.dailyPuzzles.ifEmpty { PuzzleBank.getDailyPuzzles() }
        } else {
            PuzzleBank.getPuzzlesForMode(mode)
        }
        val idx = list.indexOfFirst { it.id == puzzleId }.coerceAtLeast(0)
        val puzzle = list[idx]

        val updatedSnap = _uiState.value.snapshot.copy(
            lastModeName = mode.name,
            lastPuzzleId = puzzle.id
        )
        persist(updatedSnap)

        val showPulse = puzzle.isRuleShift
        val active = ActivePuzzleUi(
            mode = mode,
            puzzle = puzzle,
            indexInList = idx,
            totalInList = list.size,
            showRuleShiftPulse = showPulse
        )

        _uiState.update { state ->
            val baseStack = if (state.backstack.lastOrNull() is MindLoopScreen.PuzzlePlay) {
                state.backstack.dropLast(1)
            } else {
                state.backstack
            }
            state.copy(
                activePuzzle = active,
                backstack = baseStack + MindLoopScreen.PuzzlePlay(mode, puzzle.id),
                lastSessionScore = if (resetSession) 0 else state.lastSessionScore,
                lastSessionCorrect = if (resetSession) 0 else state.lastSessionCorrect,
                lastSessionTotal = if (resetSession) 0 else state.lastSessionTotal,
                lastSessionStreak = if (resetSession) 0 else state.lastSessionStreak,
                lastSessionNewBadges = if (resetSession) emptyList() else state.lastSessionNewBadges
            )
        }

        if (showPulse) {
            soundManager.playRuleShift()
            buzz(36L)
            ruleShiftPulseJob?.cancel()
            ruleShiftPulseJob = viewModelScope.launch {
                delay(1600L)
                _uiState.update { s ->
                    val ap = s.activePuzzle ?: return@update s
                    s.copy(activePuzzle = ap.copy(showRuleShiftPulse = false))
                }
            }
        } else {
            soundManager.playTap()
        }
    }

    fun toggleHint() {
        val ap = _uiState.value.activePuzzle ?: return
        soundManager.playTap()
        val willShow = !ap.hintVisible
        val alreadyCounted = ap.hintUsedOnThisPuzzle
        _uiState.update {
            it.copy(
                activePuzzle = ap.copy(
                    hintVisible = willShow,
                    hintUsedOnThisPuzzle = alreadyCounted || willShow
                )
            )
        }
        if (willShow && !alreadyCounted) {
            persist(_uiState.value.snapshot.copy(hintsUsed = _uiState.value.snapshot.hintsUsed + 1))
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val state = _uiState.value
        val ap = state.activePuzzle ?: return
        if (ap.feedback == AnswerFeedbackState.CORRECT || ap.feedback == AnswerFeedbackState.REVEALED) return
        if (optionIndex !in ap.puzzle.options.indices) return

        val snap = state.snapshot
        val isCorrect = optionIndex == ap.puzzle.correctIndex

        if (isCorrect) {
            soundManager.playCorrect()
            buzz(26L)

            val firstTryOnPuzzle = ap.wrongAttempts.isEmpty()
            val newStreak = snap.currentStreak + 1
            val newBestStreak = maxOf(snap.bestStreak, newStreak)

            val base = ap.puzzle.difficulty.basePoints
            val hintPenalty = if (ap.hintUsedOnThisPuzzle) (base * 0.2f).toInt() else 0
            val alreadySolved = ap.puzzle.id in snap.solvedPuzzleIds
            val effectiveBase = if (alreadySolved) base / 2 else base
            val adjustedBase = (effectiveBase - hintPenalty).coerceAtLeast(25)
            val streakBonus = if (newStreak >= 2 && firstTryOnPuzzle) {
                minOf((newStreak - 1) * 15, 75)
            } else {
                0
            }
            val totalEarned = adjustedBase + streakBonus

            val newSolved = snap.solvedPuzzleIds + ap.puzzle.id
            val newRuleShiftCount = if (ap.puzzle.isRuleShift && !alreadySolved) {
                snap.ruleShiftSolvedCount + 1
            } else {
                snap.ruleShiftSolvedCount
            }

            var newDailySolved = snap.dailySolvedIds
            var newDailyCompletedDate = snap.dailyCompletedDate
            var newDailyDaysCompleted = snap.dailyDaysCompleted
            if (ap.mode == GameMode.DAILY_CHALLENGE) {
                newDailySolved = snap.dailySolvedIds + ap.puzzle.id
                val allDailyIds = state.dailyPuzzles.map { it.id }.toSet()
                val today = PuzzleBank.todayKey()
                if (allDailyIds.isNotEmpty() && newDailySolved.containsAll(allDailyIds) && snap.dailyCompletedDate != today) {
                    newDailyCompletedDate = today
                    newDailyDaysCompleted = snap.dailyDaysCompleted + 1
                }
            }

            val newTotalScore = snap.totalScore + totalEarned
            val newBestScore = maxOf(snap.bestScore, newTotalScore)
            val newCorrectAttempts = snap.correctAttempts + 1
            val newTotalAttempts = snap.totalAttempts + 1

            val preBadgeSnap = snap.copy(
                totalScore = newTotalScore,
                bestScore = newBestScore,
                currentStreak = newStreak,
                bestStreak = newBestStreak,
                correctAttempts = newCorrectAttempts,
                totalAttempts = newTotalAttempts,
                solvedPuzzleIds = newSolved,
                ruleShiftSolvedCount = newRuleShiftCount,
                dailyCompletedDate = newDailyCompletedDate,
                dailySolvedIds = newDailySolved,
                dailyDaysCompleted = newDailyDaysCompleted
            )

            val freshBadges = computeNewlyUnlockedBadges(preBadgeSnap)
            val finalSnap = preBadgeSnap.copy(unlockedBadges = preBadgeSnap.unlockedBadges + freshBadges)
            persist(finalSnap)

            _uiState.update { s ->
                s.copy(
                    activePuzzle = ap.copy(
                        selectedOptionIndex = optionIndex,
                        feedback = AnswerFeedbackState.CORRECT,
                        earnedPoints = adjustedBase,
                        earnedStreakBonus = streakBonus
                    ),
                    lastSessionScore = s.lastSessionScore + totalEarned,
                    lastSessionCorrect = s.lastSessionCorrect + if (firstTryOnPuzzle) 1 else 0,
                    lastSessionTotal = s.lastSessionTotal + 1,
                    lastSessionStreak = maxOf(s.lastSessionStreak, newStreak),
                    lastSessionNewBadges = (s.lastSessionNewBadges + freshBadges).distinct()
                )
            }
        } else {
            soundManager.playWrong()
            buzz(18L)
            val updatedSnap = snap.copy(
                currentStreak = 0,
                totalAttempts = snap.totalAttempts + 1
            )
            persist(updatedSnap)
            _uiState.update { s ->
                s.copy(
                    activePuzzle = ap.copy(
                        selectedOptionIndex = optionIndex,
                        wrongAttempts = ap.wrongAttempts + optionIndex,
                        feedback = AnswerFeedbackState.INCORRECT
                    )
                )
            }
        }
    }

    fun retryCurrentPuzzle() {
        val ap = _uiState.value.activePuzzle ?: return
        soundManager.playTap()
        _uiState.update {
            it.copy(
                activePuzzle = ap.copy(
                    selectedOptionIndex = null,
                    feedback = AnswerFeedbackState.NONE
                )
            )
        }
    }

    fun restartPuzzleFresh() {
        val ap = _uiState.value.activePuzzle ?: return
        startPuzzle(ap.mode, ap.puzzle.id, resetSession = false)
    }

    fun revealSolution() {
        val ap = _uiState.value.activePuzzle ?: return
        soundManager.playTap()
        _uiState.update {
            it.copy(
                activePuzzle = ap.copy(
                    selectedOptionIndex = ap.puzzle.correctIndex,
                    feedback = AnswerFeedbackState.REVEALED
                )
            )
        }
    }

    fun nextPuzzle() {
        val state = _uiState.value
        val ap = state.activePuzzle ?: return
        val list = if (ap.mode == GameMode.DAILY_CHALLENGE) {
            state.dailyPuzzles.ifEmpty { PuzzleBank.getDailyPuzzles() }
        } else {
            PuzzleBank.getPuzzlesForMode(ap.mode)
        }
        val nextIndex = ap.indexInList + 1
        val currentChapter = ap.puzzle.chapterLabel
        val nextPuzzle = list.getOrNull(nextIndex)

        if (ap.mode == GameMode.DAILY_CHALLENGE && nextPuzzle == null) {
            soundManager.playLevelComplete()
            val completeScreen = MindLoopScreen.LevelComplete(
                mode = GameMode.DAILY_CHALLENGE,
                title = "Daily Challenge Cleared!",
                subtitle = "Come back tomorrow for a fresh trio of puzzles.",
                sessionScore = state.lastSessionScore,
                sessionCorrect = state.lastSessionCorrect.coerceAtLeast(1),
                sessionTotal = list.size,
                sessionBestStreak = state.lastSessionStreak,
                newlyUnlockedBadgeIds = state.lastSessionNewBadges
            )
            _uiState.update { it.copy(backstack = it.backstack.dropLast(1) + completeScreen) }
            return
        }

        if (nextPuzzle == null) {
            soundManager.playLevelComplete()
            val otherMode = if (ap.mode == GameMode.PATTERN_HUNTER) {
                GameMode.RULE_BREAKER
            } else {
                GameMode.PATTERN_HUNTER
            }
            val completeScreen = MindLoopScreen.LevelComplete(
                mode = ap.mode,
                title = "${ap.mode.title} Complete!",
                subtitle = "Every puzzle in this mode is solved. Try ${otherMode.title} next!",
                sessionScore = state.lastSessionScore,
                sessionCorrect = state.lastSessionCorrect.coerceAtLeast(1),
                sessionTotal = list.size,
                sessionBestStreak = state.lastSessionStreak,
                newlyUnlockedBadgeIds = state.lastSessionNewBadges,
                nextMode = otherMode,
                nextPuzzleId = PuzzleBank.getPuzzlesForMode(otherMode).firstOrNull()?.id
            )
            _uiState.update { it.copy(backstack = it.backstack.dropLast(1) + completeScreen) }
            return
        }

        // Celebrate chapter milestones every 6 puzzles!
        if (currentChapter != null && nextPuzzle.chapterLabel != currentChapter && ap.mode != GameMode.DAILY_CHALLENGE) {
            soundManager.playLevelComplete()
            val completeScreen = MindLoopScreen.LevelComplete(
                mode = ap.mode,
                title = "$currentChapter Complete!",
                subtitle = "Ready for ${nextPuzzle.chapterLabel ?: "the next tier"}?",
                sessionScore = state.lastSessionScore,
                sessionCorrect = state.lastSessionCorrect.coerceAtLeast(1),
                sessionTotal = 6,
                sessionBestStreak = state.lastSessionStreak,
                newlyUnlockedBadgeIds = state.lastSessionNewBadges,
                nextMode = ap.mode,
                nextPuzzleId = nextPuzzle.id
            )
            _uiState.update { it.copy(backstack = it.backstack.dropLast(1) + completeScreen) }
        } else {
            startPuzzle(ap.mode, nextPuzzle.id, resetSession = false)
        }
    }

    // ---- MEMORY LOOP ----
    fun selectMemoryDifficulty(difficulty: MemoryDifficulty) {
        soundManager.playTap()
        prepareMemoryIdle(difficulty)
    }

    private fun prepareMemoryIdle(difficulty: MemoryDifficulty) {
        memoryJob?.cancel()
        _uiState.update {
            it.copy(
                memoryState = MemoryUiState(
                    difficulty = difficulty,
                    round = 1,
                    phase = MemoryPhase.READY
                )
            )
        }
    }

    fun startMemoryGame(difficulty: MemoryDifficulty = _uiState.value.memoryState.difficulty) {
        memoryJob?.cancel()
        persist(_uiState.value.snapshot.copy(lastModeName = GameMode.MEMORY_LOOP.name))
        if (_uiState.value.currentScreen !is MindLoopScreen.MemoryPlay) {
            pushScreen(MindLoopScreen.MemoryPlay(difficulty))
        }
        launchMemoryRound(difficulty, round = 1, previousScore = 0, roundsCleared = 0)
    }

    fun replayCurrentMemoryRound() {
        val ms = _uiState.value.memoryState
        if (ms.sequence.isEmpty()) {
            launchMemoryRound(ms.difficulty, ms.round, ms.sessionScore, ms.roundsCleared)
        } else {
            playbackMemorySequence(ms.difficulty, ms.sequence, ms.isReversedShift)
        }
    }

    private fun launchMemoryRound(
        difficulty: MemoryDifficulty,
        round: Int,
        previousScore: Int,
        roundsCleared: Int
    ) {
        val length = difficulty.startLength + (round - 1)
        val seq = List(length) { Random.nextInt(PuzzleBank.memorySymbols.size) }
        val isReversed = round >= difficulty.shiftReverseFromRound

        _uiState.update {
            it.copy(
                memoryState = MemoryUiState(
                    difficulty = difficulty,
                    round = round,
                    sequence = seq,
                    playerInput = emptyList(),
                    activeTileIndex = null,
                    phase = MemoryPhase.SHOWING,
                    isReversedShift = isReversed,
                    sessionScore = previousScore,
                    roundsCleared = roundsCleared
                )
            )
        }

        if (isReversed) {
            soundManager.playRuleShift()
            buzz(32L)
        }
        playbackMemorySequence(difficulty, seq, isReversed)
    }

    private fun playbackMemorySequence(
        difficulty: MemoryDifficulty,
        seq: List<Int>,
        isReversed: Boolean
    ) {
        memoryJob?.cancel()
        memoryJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    memoryState = it.memoryState.copy(
                        phase = MemoryPhase.SHOWING,
                        playerInput = emptyList(),
                        activeTileIndex = null
                    )
                )
            }
            delay(if (isReversed) 950L else 520L)
            for (symbolIdx in seq) {
                _uiState.update {
                    it.copy(memoryState = it.memoryState.copy(activeTileIndex = symbolIdx))
                }
                soundManager.playMemoryTile(symbolIdx)
                delay(difficulty.flashMs)
                _uiState.update {
                    it.copy(memoryState = it.memoryState.copy(activeTileIndex = null))
                }
                delay(200L)
            }
            _uiState.update {
                it.copy(memoryState = it.memoryState.copy(phase = MemoryPhase.INPUT))
            }
        }
    }

    fun onMemoryTileTap(symbolIndex: Int) {
        val state = _uiState.value
        val ms = state.memoryState
        if (ms.phase != MemoryPhase.INPUT) return

        val expectedOrder = if (ms.isReversedShift) ms.sequence.reversed() else ms.sequence
        val nextPos = ms.playerInput.size
        if (nextPos >= expectedOrder.size) return

        soundManager.playMemoryTile(symbolIndex)
        buzz(16L)

        // Quick tap glow
        memoryJob?.cancel()
        _uiState.update { it.copy(memoryState = ms.copy(activeTileIndex = symbolIndex)) }
        memoryJob = viewModelScope.launch {
            delay(180L)
            _uiState.update {
                it.copy(memoryState = it.memoryState.copy(activeTileIndex = null))
            }
        }

        if (symbolIndex == expectedOrder[nextPos]) {
            val newInput = ms.playerInput + symbolIndex
            if (newInput.size == expectedOrder.size) {
                // Round cleared!
                val points = 80 + (ms.sequence.size * 25) + if (ms.isReversedShift) 60 else 0
                val newSessionScore = ms.sessionScore + points
                val newRoundsCleared = ms.roundsCleared + 1
                val snap = state.snapshot
                val newTotalScore = snap.totalScore + points
                val newBestMemRound = maxOf(snap.memoryBestRound, ms.round)
                val newBestMemScore = maxOf(snap.memoryHighScore, newSessionScore)
                val preBadgeSnap = snap.copy(
                    totalScore = newTotalScore,
                    bestScore = maxOf(snap.bestScore, newTotalScore),
                    memoryBestRound = newBestMemRound,
                    memoryHighScore = newBestMemScore
                )
                val freshBadges = computeNewlyUnlockedBadges(preBadgeSnap)
                persist(preBadgeSnap.copy(unlockedBadges = preBadgeSnap.unlockedBadges + freshBadges))

                if (ms.round >= ms.difficulty.targetRounds) {
                    soundManager.playLevelComplete()
                    val complete = MindLoopScreen.LevelComplete(
                        mode = GameMode.MEMORY_LOOP,
                        title = "Memory Loop Cleared!",
                        subtitle = "You conquered all ${ms.difficulty.targetRounds} ${ms.difficulty.label} rounds.",
                        sessionScore = newSessionScore,
                        sessionCorrect = newRoundsCleared,
                        sessionTotal = ms.difficulty.targetRounds,
                        sessionBestStreak = newRoundsCleared,
                        newlyUnlockedBadgeIds = freshBadges
                    )
                    _uiState.update {
                        it.copy(
                            memoryState = ms.copy(
                                playerInput = newInput,
                                sessionScore = newSessionScore,
                                roundsCleared = newRoundsCleared,
                                phase = MemoryPhase.ROUND_CLEAR
                            ),
                            backstack = it.backstack.dropLast(1) + complete
                        )
                    }
                } else {
                    soundManager.playCorrect()
                    _uiState.update {
                        it.copy(
                            memoryState = ms.copy(
                                playerInput = newInput,
                                sessionScore = newSessionScore,
                                roundsCleared = newRoundsCleared,
                                phase = MemoryPhase.ROUND_CLEAR
                            )
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(memoryState = ms.copy(playerInput = newInput))
                }
            }
        } else {
            soundManager.playWrong()
            buzz(28L)
            val expectedSymbol = PuzzleBank.memorySymbols[expectedOrder[nextPos]].label
            val hint = if (ms.isReversedShift) {
                "Rule Shift active — tap in REVERSE order! Next was $expectedSymbol."
            } else {
                "Close! The next symbol was $expectedSymbol. Try watching it again."
            }
            _uiState.update {
                it.copy(
                    memoryState = ms.copy(
                        phase = MemoryPhase.MISTAKE,
                        mistakeHint = hint
                    )
                )
            }
        }
    }

    fun advanceMemoryRound() {
        val ms = _uiState.value.memoryState
        launchMemoryRound(
            difficulty = ms.difficulty,
            round = ms.round + 1,
            previousScore = ms.sessionScore,
            roundsCleared = ms.roundsCleared
        )
    }

    // ---- SETTINGS ----
    fun setThemeMode(mode: ThemeMode) {
        soundManager.playTap()
        persist(_uiState.value.snapshot.copy(themeMode = mode))
    }

    fun setSoundEnabled(enabled: Boolean) {
        val updated = _uiState.value.snapshot.copy(soundEnabled = enabled)
        persist(updated)
        if (enabled) soundManager.playTap()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        soundManager.playTap()
        persist(_uiState.value.snapshot.copy(hapticsEnabled = enabled))
        if (enabled) buzz(18L)
    }

    fun setReducedMotion(enabled: Boolean) {
        soundManager.playTap()
        persist(_uiState.value.snapshot.copy(reducedMotion = enabled))
    }

    fun showWelcomeIntro() {
        soundManager.playTap()
        pushScreen(MindLoopScreen.Welcome)
    }

    fun resetAllProgress() {
        soundManager.playTap()
        val current = _uiState.value.snapshot
        viewModelScope.launch {
            repository.resetProgressKeepSettings(current)
            val clean = PlayerSnapshot(
                hasSeenWelcome = true,
                soundEnabled = current.soundEnabled,
                hapticsEnabled = current.hapticsEnabled,
                reducedMotion = current.reducedMotion,
                themeMode = current.themeMode
            )
            _uiState.update {
                it.copy(
                    snapshot = clean,
                    activePuzzle = null,
                    memoryState = MemoryUiState(),
                    pendingToastMessage = "Progress reset. Ready for a fresh loop!"
                )
            }
        }
    }

    private fun computeNewlyUnlockedBadges(snap: PlayerSnapshot): List<String> {
        val already = snap.unlockedBadges
        val candidates = mutableListOf<String>()

        val patternSolved = PuzzleBank.patternHunterPuzzles.count { it.id in snap.solvedPuzzleIds }
        val accuracy = if (snap.totalAttempts > 0) (snap.correctAttempts * 100) / snap.totalAttempts else 0

        if (snap.solvedPuzzleIds.isNotEmpty() && "first_spark" !in already) candidates += "first_spark"
        if (patternSolved >= 6 && "pattern_novice" !in already) candidates += "pattern_novice"
        if (snap.ruleShiftSolvedCount >= 3 && "rule_shifter" !in already) candidates += "rule_shifter"
        if (snap.totalAttempts >= 5 && accuracy >= 80 && "sharp_eye" !in already) candidates += "sharp_eye"
        if (snap.bestStreak >= 5 && "streak_keeper" !in already) candidates += "streak_keeper"
        if (snap.memoryBestRound >= 4 && "memory_ace" !in already) candidates += "memory_ace"
        if (snap.dailyDaysCompleted >= 1 && "daily_devotee" !in already) candidates += "daily_devotee"
        if (snap.solvedPuzzleIds.size >= 25 && "loop_master" !in already) candidates += "loop_master"

        return candidates
    }
}
