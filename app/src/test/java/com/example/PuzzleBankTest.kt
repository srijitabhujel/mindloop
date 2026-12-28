package com.example

import com.example.data.Difficulty
import com.example.data.GameMode
import com.example.data.PuzzleBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleBankTest {

    @Test
    fun puzzleBank_has36UniquePuzzlesAcrossBalancedTiers() {
        val all = PuzzleBank.allLogicPuzzles
        assertEquals(36, all.size)
        assertEquals(all.size, all.map { it.id }.toSet().size)

        val pattern = PuzzleBank.patternHunterPuzzles
        val rule = PuzzleBank.ruleBreakerPuzzles
        assertEquals(18, pattern.size)
        assertEquals(18, rule.size)

        for (modeList in listOf(pattern, rule)) {
            assertEquals(6, modeList.count { it.difficulty == Difficulty.EASY })
            assertEquals(6, modeList.count { it.difficulty == Difficulty.MEDIUM })
            assertEquals(6, modeList.count { it.difficulty == Difficulty.HARD })
        }
    }

    @Test
    fun everyPuzzle_hasValidOptionsAnswerHintAndExplanation() {
        for (puzzle in PuzzleBank.allLogicPuzzles) {
            assertEquals("Puzzle ${puzzle.id} must have 4 options", 4, puzzle.options.size)
            assertTrue(
                "Puzzle ${puzzle.id} correctIndex out of range",
                puzzle.correctIndex in 0..3
            )
            assertTrue("Puzzle ${puzzle.id} hint blank", puzzle.hint.isNotBlank())
            assertTrue("Puzzle ${puzzle.id} explanation blank", puzzle.explanation.isNotBlank())
            assertTrue(
                "Puzzle ${puzzle.id} must have sequence or pairs",
                puzzle.sequence.isNotEmpty() || puzzle.pairs.isNotEmpty()
            )
        }
    }

    @Test
    fun ruleBreaker_hasRuleShiftTwists() {
        val shifts = PuzzleBank.ruleBreakerPuzzles.filter { it.isRuleShift }
        assertEquals(9, shifts.size)
        for (shift in shifts) {
            assertTrue(!shift.ruleShiftBanner.isNullOrBlank())
        }
    }

    @Test
    fun dailyChallenge_returnsThreeDistinctPuzzles() {
        val daily = PuzzleBank.getDailyPuzzles("2026-12-27")
        assertEquals(3, daily.size)
        assertEquals(3, daily.map { it.id }.toSet().size)
        assertEquals(GameMode.PATTERN_HUNTER, daily[0].mode)
        assertEquals(GameMode.RULE_BREAKER, daily[1].mode)
        assertTrue(daily[1].isRuleShift)
        assertEquals(Difficulty.HARD, daily[2].difficulty)
    }

    @Test
    fun verifyKeyRuleShiftMath() {
        // rb_02: 6 -> (6*2)+1 = 13
        val rb02 = PuzzleBank.findById("rb_02")!!
        assertEquals("13", rb02.options[rb02.correctIndex].label)

        // rb_10: |3-10|*2 = 14
        val rb10 = PuzzleBank.findById("rb_10")!!
        assertEquals("14", rb10.options[rb10.correctIndex].label)

        // rb_14: (5+2)*5 = 35
        val rb14 = PuzzleBank.findById("rb_14")!!
        assertEquals("35", rb14.options[rb14.correctIndex].label)

        // rb_18: odd 5 -> 3*5+1 = 16
        val rb18 = PuzzleBank.findById("rb_18")!!
        assertEquals("16", rb18.options[rb18.correctIndex].label)

        // ph_12: 2, 6, 7, 21, 22, ? -> 66
        val ph12 = PuzzleBank.findById("ph_12")!!
        assertEquals("66", ph12.options[ph12.correctIndex].label)

        // ph_17: 5! = 120, 6! = 720
        val ph17 = PuzzleBank.findById("ph_17")!!
        assertEquals("720", ph17.options[ph17.correctIndex].label)
    }
}
