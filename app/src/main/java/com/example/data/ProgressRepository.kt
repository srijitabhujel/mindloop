package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mindLoopDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mindloop_progress"
)

data class PlayerSnapshot(
    val hasSeenWelcome: Boolean = false,
    val totalScore: Int = 0,
    val bestScore: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val correctAttempts: Int = 0,
    val totalAttempts: Int = 0,
    val hintsUsed: Int = 0,
    val solvedPuzzleIds: Set<String> = emptySet(),
    val ruleShiftSolvedCount: Int = 0,
    val memoryBestRound: Int = 0,
    val memoryHighScore: Int = 0,
    val dailyCompletedDate: String = "",
    val dailySolvedIds: Set<String> = emptySet(),
    val dailyDaysCompleted: Int = 0,
    val lastModeName: String = "PATTERN_HUNTER",
    val lastPuzzleId: String = "ph_01",
    val unlockedBadges: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
        val TOTAL_SCORE = intPreferencesKey("total_score")
        val BEST_SCORE = intPreferencesKey("best_score")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val CORRECT_ATTEMPTS = intPreferencesKey("correct_attempts")
        val TOTAL_ATTEMPTS = intPreferencesKey("total_attempts")
        val HINTS_USED = intPreferencesKey("hints_used")
        val SOLVED_PUZZLE_IDS = stringSetPreferencesKey("solved_puzzle_ids")
        val RULE_SHIFT_SOLVED = intPreferencesKey("rule_shift_solved")
        val MEMORY_BEST_ROUND = intPreferencesKey("memory_best_round")
        val MEMORY_HIGH_SCORE = intPreferencesKey("memory_high_score")
        val DAILY_COMPLETED_DATE = stringPreferencesKey("daily_completed_date")
        val DAILY_SOLVED_IDS = stringSetPreferencesKey("daily_solved_ids")
        val DAILY_DAYS_COMPLETED = intPreferencesKey("daily_days_completed")
        val DAILY_ACTIVE_DATE = stringPreferencesKey("daily_active_date")
        val LAST_MODE = stringPreferencesKey("last_mode")
        val LAST_PUZZLE_ID = stringPreferencesKey("last_puzzle_id")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val snapshotFlow: Flow<PlayerSnapshot> = context.mindLoopDataStore.data.map { prefs ->
        val storedTheme = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val themeMode = runCatching { ThemeMode.valueOf(storedTheme) }.getOrDefault(ThemeMode.DARK)
        val todayStr = PuzzleBank.todayKey()
        val activeDailyDate = prefs[Keys.DAILY_ACTIVE_DATE] ?: ""
        val dailySolved = if (activeDailyDate == todayStr) {
            prefs[Keys.DAILY_SOLVED_IDS] ?: emptySet()
        } else {
            emptySet()
        }
        PlayerSnapshot(
            hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false,
            totalScore = prefs[Keys.TOTAL_SCORE] ?: 0,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            correctAttempts = prefs[Keys.CORRECT_ATTEMPTS] ?: 0,
            totalAttempts = prefs[Keys.TOTAL_ATTEMPTS] ?: 0,
            hintsUsed = prefs[Keys.HINTS_USED] ?: 0,
            solvedPuzzleIds = prefs[Keys.SOLVED_PUZZLE_IDS] ?: emptySet(),
            ruleShiftSolvedCount = prefs[Keys.RULE_SHIFT_SOLVED] ?: 0,
            memoryBestRound = prefs[Keys.MEMORY_BEST_ROUND] ?: 0,
            memoryHighScore = prefs[Keys.MEMORY_HIGH_SCORE] ?: 0,
            dailyCompletedDate = prefs[Keys.DAILY_COMPLETED_DATE] ?: "",
            dailySolvedIds = dailySolved,
            dailyDaysCompleted = prefs[Keys.DAILY_DAYS_COMPLETED] ?: 0,
            lastModeName = prefs[Keys.LAST_MODE] ?: GameMode.PATTERN_HUNTER.name,
            lastPuzzleId = prefs[Keys.LAST_PUZZLE_ID] ?: "ph_01",
            unlockedBadges = prefs[Keys.UNLOCKED_BADGES] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            themeMode = themeMode
        )
    }

    suspend fun saveSnapshot(snapshot: PlayerSnapshot) {
        val todayStr = PuzzleBank.todayKey()
        context.mindLoopDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_WELCOME] = snapshot.hasSeenWelcome
            prefs[Keys.TOTAL_SCORE] = snapshot.totalScore
            prefs[Keys.BEST_SCORE] = snapshot.bestScore
            prefs[Keys.CURRENT_STREAK] = snapshot.currentStreak
            prefs[Keys.BEST_STREAK] = snapshot.bestStreak
            prefs[Keys.CORRECT_ATTEMPTS] = snapshot.correctAttempts
            prefs[Keys.TOTAL_ATTEMPTS] = snapshot.totalAttempts
            prefs[Keys.HINTS_USED] = snapshot.hintsUsed
            prefs[Keys.SOLVED_PUZZLE_IDS] = snapshot.solvedPuzzleIds
            prefs[Keys.RULE_SHIFT_SOLVED] = snapshot.ruleShiftSolvedCount
            prefs[Keys.MEMORY_BEST_ROUND] = snapshot.memoryBestRound
            prefs[Keys.MEMORY_HIGH_SCORE] = snapshot.memoryHighScore
            prefs[Keys.DAILY_COMPLETED_DATE] = snapshot.dailyCompletedDate
            prefs[Keys.DAILY_ACTIVE_DATE] = todayStr
            prefs[Keys.DAILY_SOLVED_IDS] = snapshot.dailySolvedIds
            prefs[Keys.DAILY_DAYS_COMPLETED] = snapshot.dailyDaysCompleted
            prefs[Keys.LAST_MODE] = snapshot.lastModeName
            prefs[Keys.LAST_PUZZLE_ID] = snapshot.lastPuzzleId
            prefs[Keys.UNLOCKED_BADGES] = snapshot.unlockedBadges
            prefs[Keys.SOUND_ENABLED] = snapshot.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = snapshot.hapticsEnabled
            prefs[Keys.REDUCED_MOTION] = snapshot.reducedMotion
            prefs[Keys.THEME_MODE] = snapshot.themeMode.name
        }
    }

    suspend fun resetProgressKeepSettings(current: PlayerSnapshot) {
        saveSnapshot(
            PlayerSnapshot(
                hasSeenWelcome = true,
                soundEnabled = current.soundEnabled,
                hapticsEnabled = current.hapticsEnabled,
                reducedMotion = current.reducedMotion,
                themeMode = current.themeMode
            )
        )
    }
}
