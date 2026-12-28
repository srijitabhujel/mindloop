package com.example.data

enum class GameMode(val title: String, val shortTitle: String) {
    PATTERN_HUNTER("Pattern Hunter", "Patterns"),
    RULE_BREAKER("Rule Breaker", "Rules"),
    MEMORY_LOOP("Memory Loop", "Memory"),
    DAILY_CHALLENGE("Daily Mind Challenge", "Daily")
}

enum class Difficulty(val label: String, val basePoints: Int) {
    EASY("EASY", 100),
    MEDIUM("MEDIUM", 150),
    HARD("HARD", 200)
}

enum class ShapeKind {
    CIRCLE,
    SQUARE,
    TRIANGLE,
    DIAMOND,
    HEXAGON,
    STAR
}

enum class TileTone {
    CYAN,
    PURPLE,
    AMBER,
    EMERALD,
    CORAL,
    NEUTRAL
}

sealed interface PuzzleVisual {
    data class TextTile(val value: String, val tone: TileTone = TileTone.NEUTRAL) : PuzzleVisual
    data class ShapeTile(
        val shape: ShapeKind,
        val tone: TileTone,
        val badgeText: String? = null
    ) : PuzzleVisual
    data class MissingTile(val symbol: String = "?") : PuzzleVisual
}

data class TransformPair(
    val input: String,
    val output: String,
    val isQuestion: Boolean = false,
    val inputShape: ShapeKind? = null,
    val inputTone: TileTone = TileTone.CYAN
)

data class PuzzleOption(
    val label: String,
    val shape: ShapeKind? = null,
    val tone: TileTone = TileTone.NEUTRAL,
    val badgeText: String? = null
)

data class Puzzle(
    val id: String,
    val mode: GameMode,
    val difficulty: Difficulty,
    val levelNumber: Int,
    val title: String,
    val prompt: String,
    val sequence: List<PuzzleVisual> = emptyList(),
    val pairs: List<TransformPair> = emptyList(),
    val options: List<PuzzleOption>,
    val correctIndex: Int,
    val hint: String,
    val explanation: String,
    val isRuleShift: Boolean = false,
    val ruleShiftBanner: String? = null,
    val chapterLabel: String? = null
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String
)

enum class MemoryDifficulty(
    val label: String,
    val startLength: Int,
    val targetRounds: Int,
    val flashMs: Long,
    val shiftReverseFromRound: Int
) {
    EASY("Easy", startLength = 3, targetRounds = 4, flashMs = 560L, shiftReverseFromRound = 99),
    MEDIUM("Medium", startLength = 4, targetRounds = 5, flashMs = 460L, shiftReverseFromRound = 4),
    HARD("Hard", startLength = 5, targetRounds = 6, flashMs = 380L, shiftReverseFromRound = 3)
}

data class MemorySymbol(
    val index: Int,
    val shape: ShapeKind,
    val tone: TileTone,
    val label: String
)
