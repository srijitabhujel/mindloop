package com.example.data

import java.util.Calendar

object PuzzleBank {

    val allAchievements: List<Achievement> = listOf(
        Achievement("first_spark", "First Spark", "Solve your very first puzzle.", "bolt"),
        Achievement("pattern_novice", "Pattern Seeker", "Solve 6 Pattern Hunter puzzles.", "grid"),
        Achievement("rule_shifter", "Rule Shifter", "Conquer 3 Rule Shift twists.", "swap"),
        Achievement("sharp_eye", "Sharp Eye", "Reach 80% accuracy after 5 attempts.", "eye"),
        Achievement("streak_keeper", "On A Roll", "Build a streak of 5 correct answers.", "flame"),
        Achievement("memory_ace", "Memory Ace", "Clear Round 4 in Memory Loop.", "memory"),
        Achievement("daily_devotee", "Daily Mind", "Finish a Daily Mind Challenge.", "sun"),
        Achievement("loop_master", "Loop Master", "Solve 25 or more logic puzzles.", "trophy")
    )

    val memorySymbols: List<MemorySymbol> = listOf(
        MemorySymbol(0, ShapeKind.CIRCLE, TileTone.CYAN, "Pulse"),
        MemorySymbol(1, ShapeKind.SQUARE, TileTone.PURPLE, "Prism"),
        MemorySymbol(2, ShapeKind.TRIANGLE, TileTone.AMBER, "Peak"),
        MemorySymbol(3, ShapeKind.DIAMOND, TileTone.EMERALD, "Shard"),
        MemorySymbol(4, ShapeKind.HEXAGON, TileTone.CORAL, "Core"),
        MemorySymbol(5, ShapeKind.STAR, TileTone.CYAN, "Spark")
    )

    val patternHunterPuzzles: List<Puzzle> = listOf(
        // EASY (6)
        Puzzle(
            id = "ph_01",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 1,
            title = "Steady Steps",
            prompt = "Which number completes the sequence?",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.TextTile("2", TileTone.CYAN),
                PuzzleVisual.TextTile("4", TileTone.CYAN),
                PuzzleVisual.TextTile("6", TileTone.CYAN),
                PuzzleVisual.TextTile("8", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("9"),
                PuzzleOption("10"),
                PuzzleOption("12"),
                PuzzleOption("11")
            ),
            correctIndex = 1,
            hint = "Look at how much is added to reach the next tile each time.",
            explanation = "Every step adds 2: 2 → 4 → 6 → 8 → 10."
        ),
        Puzzle(
            id = "ph_02",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 2,
            title = "Twin Echo",
            prompt = "Which shape comes next in the loop?",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("Circle", ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleOption("Square", ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleOption("Triangle", ShapeKind.TRIANGLE, TileTone.AMBER),
                PuzzleOption("Circle", ShapeKind.CIRCLE, TileTone.PURPLE)
            ),
            correctIndex = 0,
            hint = "Both shape and color alternate strictly every tile.",
            explanation = "The pattern alternates Cyan Circle and Purple Square, so Cyan Circle comes next."
        ),
        Puzzle(
            id = "ph_03",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 3,
            title = "Five Alive",
            prompt = "Find the missing number.",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.TextTile("5", TileTone.PURPLE),
                PuzzleVisual.TextTile("10", TileTone.PURPLE),
                PuzzleVisual.TextTile("15", TileTone.PURPLE),
                PuzzleVisual.TextTile("20", TileTone.PURPLE),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("24"),
                PuzzleOption("25"),
                PuzzleOption("30"),
                PuzzleOption("22")
            ),
            correctIndex = 1,
            hint = "Count forward in equal jumps from 5 to 10.",
            explanation = "Each number increases by 5: 20 + 5 = 25."
        ),
        Puzzle(
            id = "ph_04",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 4,
            title = "Double Vision",
            prompt = "What comes next?",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.TextTile("1", TileTone.CYAN),
                PuzzleVisual.TextTile("2", TileTone.CYAN),
                PuzzleVisual.TextTile("4", TileTone.CYAN),
                PuzzleVisual.TextTile("8", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("12"),
                PuzzleOption("14"),
                PuzzleOption("16"),
                PuzzleOption("10")
            ),
            correctIndex = 2,
            hint = "Instead of adding, try multiplying each number by a fixed value.",
            explanation = "Each number doubles (×2): 1, 2, 4, 8, 16."
        ),
        Puzzle(
            id = "ph_05",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 5,
            title = "Triad Rhythm",
            prompt = "Complete the repeating trio.",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.ShapeTile(ShapeKind.TRIANGLE, TileTone.AMBER),
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleVisual.ShapeTile(ShapeKind.TRIANGLE, TileTone.AMBER),
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("Triangle", ShapeKind.TRIANGLE, TileTone.AMBER),
                PuzzleOption("Circle", ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleOption("Square", ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleOption("Diamond", ShapeKind.DIAMOND, TileTone.EMERALD)
            ),
            correctIndex = 2,
            hint = "Group the tiles into repeating sets of three.",
            explanation = "The 3-shape cycle is Amber Triangle → Cyan Circle → Purple Square."
        ),
        Puzzle(
            id = "ph_06",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.EASY,
            levelNumber = 6,
            title = "Countdown",
            prompt = "Which number belongs at the end?",
            chapterLabel = "Warm-Up",
            sequence = listOf(
                PuzzleVisual.TextTile("20", TileTone.AMBER),
                PuzzleVisual.TextTile("17", TileTone.AMBER),
                PuzzleVisual.TextTile("14", TileTone.AMBER),
                PuzzleVisual.TextTile("11", TileTone.AMBER),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("9"),
                PuzzleOption("8"),
                PuzzleOption("7"),
                PuzzleOption("10")
            ),
            correctIndex = 1,
            hint = "Notice how fast the numbers drop each step.",
            explanation = "Each step subtracts 3: 11 − 3 = 8."
        ),

        // MEDIUM (6)
        Puzzle(
            id = "ph_07",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 7,
            title = "Perfect Tiles",
            prompt = "Find the next square number.",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.TextTile("1", TileTone.CYAN),
                PuzzleVisual.TextTile("4", TileTone.CYAN),
                PuzzleVisual.TextTile("9", TileTone.CYAN),
                PuzzleVisual.TextTile("16", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("20"),
                PuzzleOption("24"),
                PuzzleOption("25"),
                PuzzleOption("36")
            ),
            correctIndex = 2,
            hint = "Think of multiplying each position number by itself: 1×1, 2×2, 3×3...",
            explanation = "These are perfect squares: 1², 2², 3², 4², and 5² = 25 (gaps +3, +5, +7, +9)."
        ),
        Puzzle(
            id = "ph_08",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 8,
            title = "Growing Gaps",
            prompt = "What number comes next?",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.TextTile("2", TileTone.PURPLE),
                PuzzleVisual.TextTile("3", TileTone.PURPLE),
                PuzzleVisual.TextTile("5", TileTone.PURPLE),
                PuzzleVisual.TextTile("8", TileTone.PURPLE),
                PuzzleVisual.TextTile("12", TileTone.PURPLE),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("16"),
                PuzzleOption("17"),
                PuzzleOption("18"),
                PuzzleOption("15")
            ),
            correctIndex = 1,
            hint = "Write down the differences between neighboring numbers.",
            explanation = "The gaps grow by 1 each time (+1, +2, +3, +4, +5): 12 + 5 = 17."
        ),
        Puzzle(
            id = "ph_09",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 9,
            title = "Dual Orbit",
            prompt = "Track both shape and color. What comes next?",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.CYAN),
                PuzzleVisual.ShapeTile(ShapeKind.TRIANGLE, TileTone.PURPLE),
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.CYAN),
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.PURPLE),
                PuzzleVisual.ShapeTile(ShapeKind.TRIANGLE, TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("Square", ShapeKind.SQUARE, TileTone.CYAN),
                PuzzleOption("Square", ShapeKind.SQUARE, TileTone.PURPLE),
                PuzzleOption("Circle", ShapeKind.CIRCLE, TileTone.PURPLE),
                PuzzleOption("Triangle", ShapeKind.TRIANGLE, TileTone.PURPLE)
            ),
            correctIndex = 1,
            hint = "Follow shape alone first, then follow color alone.",
            explanation = "Shapes cycle every 3 (Circle → Triangle → Square) while color flips every step (Cyan ↔ Purple). Next is Purple Square."
        ),
        Puzzle(
            id = "ph_10",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 10,
            title = "Alphabet Leap",
            prompt = "Which letter fills the empty tile?",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.TextTile("A", TileTone.AMBER),
                PuzzleVisual.TextTile("C", TileTone.AMBER),
                PuzzleVisual.TextTile("F", TileTone.AMBER),
                PuzzleVisual.TextTile("J", TileTone.AMBER),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("M"),
                PuzzleOption("N"),
                PuzzleOption("O"),
                PuzzleOption("P")
            ),
            correctIndex = 2,
            hint = "Count how many letters are skipped between each pair.",
            explanation = "Skips grow by 1 each step: A (+2) C (+3) F (+4) J (+5) O."
        ),
        Puzzle(
            id = "ph_11",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 11,
            title = "Golden Echo",
            prompt = "Complete the classic spiral sequence.",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.TextTile("1", TileTone.EMERALD),
                PuzzleVisual.TextTile("1", TileTone.EMERALD),
                PuzzleVisual.TextTile("2", TileTone.EMERALD),
                PuzzleVisual.TextTile("3", TileTone.EMERALD),
                PuzzleVisual.TextTile("5", TileTone.EMERALD),
                PuzzleVisual.TextTile("8", TileTone.EMERALD),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("11"),
                PuzzleOption("12"),
                PuzzleOption("13"),
                PuzzleOption("14")
            ),
            correctIndex = 2,
            hint = "Combine the two tiles right before the missing spot.",
            explanation = "This is the Fibonacci sequence—each number is the sum of the two before it: 5 + 8 = 13."
        ),
        Puzzle(
            id = "ph_12",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 12,
            title = "Two-Beat Pulse",
            prompt = "Alternate two operations to solve it.",
            chapterLabel = "Momentum",
            sequence = listOf(
                PuzzleVisual.TextTile("2", TileTone.CYAN),
                PuzzleVisual.TextTile("6", TileTone.CYAN),
                PuzzleVisual.TextTile("7", TileTone.CYAN),
                PuzzleVisual.TextTile("21", TileTone.CYAN),
                PuzzleVisual.TextTile("22", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("23"),
                PuzzleOption("44"),
                PuzzleOption("66"),
                PuzzleOption("63")
            ),
            correctIndex = 2,
            hint = "Compare (2→6) with (7→21), then compare (6→7) with (21→22).",
            explanation = "The rule alternates ×3 and +1: 2×3=6, +1=7, ×3=21, +1=22, ×3=66."
        ),

        // HARD (6)
        Puzzle(
            id = "ph_13",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 13,
            title = "Double Plus One",
            prompt = "Crack the compounding pattern.",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.TextTile("2", TileTone.PURPLE),
                PuzzleVisual.TextTile("5", TileTone.PURPLE),
                PuzzleVisual.TextTile("11", TileTone.PURPLE),
                PuzzleVisual.TextTile("23", TileTone.PURPLE),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("45"),
                PuzzleOption("46"),
                PuzzleOption("47"),
                PuzzleOption("49")
            ),
            correctIndex = 2,
            hint = "Double each number, then notice how close you are to the next one.",
            explanation = "Each step multiplies by 2 and adds 1: (23 × 2) + 1 = 47."
        ),
        Puzzle(
            id = "ph_14",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 14,
            title = "Cubic Tower",
            prompt = "What number completes this power series?",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.TextTile("1", TileTone.CYAN),
                PuzzleVisual.TextTile("8", TileTone.CYAN),
                PuzzleVisual.TextTile("27", TileTone.CYAN),
                PuzzleVisual.TextTile("64", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("100"),
                PuzzleOption("125"),
                PuzzleOption("96"),
                PuzzleOption("128")
            ),
            correctIndex = 1,
            hint = "Multiply a counting number by itself three times: n × n × n.",
            explanation = "These are consecutive cubes: 1³=1, 2³=8, 3³=27, 4³=64, 5³=125."
        ),
        Puzzle(
            id = "ph_15",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 15,
            title = "Triple Signal",
            prompt = "Shape, color, and number each follow their own rule.",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.CYAN, "2"),
                PuzzleVisual.ShapeTile(ShapeKind.CIRCLE, TileTone.PURPLE, "4"),
                PuzzleVisual.ShapeTile(ShapeKind.TRIANGLE, TileTone.CYAN, "6"),
                PuzzleVisual.ShapeTile(ShapeKind.SQUARE, TileTone.PURPLE, "8"),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("10", ShapeKind.CIRCLE, TileTone.CYAN, "10"),
                PuzzleOption("10", ShapeKind.CIRCLE, TileTone.PURPLE, "10"),
                PuzzleOption("10", ShapeKind.TRIANGLE, TileTone.CYAN, "10"),
                PuzzleOption("12", ShapeKind.CIRCLE, TileTone.CYAN, "12")
            ),
            correctIndex = 0,
            hint = "Break it down: shape cycles every 3, color every 2, number adds +2.",
            explanation = "Shape: Square→Circle→Triangle→Square→Circle. Color flips Cyan↔Purple→Cyan. Value adds 2→10."
        ),
        Puzzle(
            id = "ph_16",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 16,
            title = "Twin Product",
            prompt = "Spot the next value in the chain.",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.TextTile("2", TileTone.AMBER),
                PuzzleVisual.TextTile("6", TileTone.AMBER),
                PuzzleVisual.TextTile("12", TileTone.AMBER),
                PuzzleVisual.TextTile("20", TileTone.AMBER),
                PuzzleVisual.TextTile("30", TileTone.AMBER),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("40"),
                PuzzleOption("42"),
                PuzzleOption("44"),
                PuzzleOption("36")
            ),
            correctIndex = 1,
            hint = "Check the gaps: +4, +6, +8, +10... what comes next?",
            explanation = "Each gap grows by 2 (30 + 12 = 42). It also equals n×(n+1): 6×7 = 42."
        ),
        Puzzle(
            id = "ph_17",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 17,
            title = "Factorial Climb",
            prompt = "Which number explodes onto the final tile?",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.TextTile("1", TileTone.EMERALD),
                PuzzleVisual.TextTile("2", TileTone.EMERALD),
                PuzzleVisual.TextTile("6", TileTone.EMERALD),
                PuzzleVisual.TextTile("24", TileTone.EMERALD),
                PuzzleVisual.TextTile("120", TileTone.EMERALD),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("600"),
                PuzzleOption("720"),
                PuzzleOption("480"),
                PuzzleOption("840")
            ),
            correctIndex = 1,
            hint = "Each multiplier increases by 1: ×2, ×3, ×4, ×5...",
            explanation = "These are factorials (n!). Multiplying 120 × 6 gives 720."
        ),
        Puzzle(
            id = "ph_18",
            mode = GameMode.PATTERN_HUNTER,
            difficulty = Difficulty.HARD,
            levelNumber = 18,
            title = "Zig-Zag Surge",
            prompt = "Find the final number in the alternating loop.",
            chapterLabel = "Mastery",
            sequence = listOf(
                PuzzleVisual.TextTile("4", TileTone.CYAN),
                PuzzleVisual.TextTile("6", TileTone.CYAN),
                PuzzleVisual.TextTile("12", TileTone.CYAN),
                PuzzleVisual.TextTile("14", TileTone.CYAN),
                PuzzleVisual.TextTile("28", TileTone.CYAN),
                PuzzleVisual.TextTile("30", TileTone.CYAN),
                PuzzleVisual.MissingTile()
            ),
            options = listOf(
                PuzzleOption("32"),
                PuzzleOption("58"),
                PuzzleOption("60"),
                PuzzleOption("62")
            ),
            correctIndex = 2,
            hint = "Notice pairs: (4→6), (12→14), (28→30), then the jump between pairs.",
            explanation = "The rule alternates +2 and ×2. After 28 + 2 = 30, multiply by 2 to get 60."
        )
    )

    val ruleBreakerPuzzles: List<Puzzle> = listOf(
        // EASY — Chapter 1: Hidden Machine (6)
        Puzzle(
            id = "rb_01",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 1,
            title = "Mirror Machine",
            prompt = "Discover the hidden rule transforming each number.",
            chapterLabel = "Hidden Machine",
            pairs = listOf(
                TransformPair("3", "6"),
                TransformPair("5", "10"),
                TransformPair("8", "16"),
                TransformPair("7", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("12"),
                PuzzleOption("13"),
                PuzzleOption("14"),
                PuzzleOption("15")
            ),
            correctIndex = 2,
            hint = "Compare each output with twice the input.",
            explanation = "Hidden rule: multiply the input by 2. So 7 × 2 = 14."
        ),
        Puzzle(
            id = "rb_02",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 2,
            title = "Mirror Machine II",
            prompt = "Same inputs, new outputs! What does 6 become?",
            chapterLabel = "Hidden Machine",
            isRuleShift = true,
            ruleShiftBanner = "The machine just added a twist. Don't trust the old rule!",
            pairs = listOf(
                TransformPair("3", "7"),
                TransformPair("5", "11"),
                TransformPair("8", "17"),
                TransformPair("6", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("12"),
                PuzzleOption("13"),
                PuzzleOption("14"),
                PuzzleOption("11")
            ),
            correctIndex = 1,
            hint = "It's still close to doubling — how much extra was added?",
            explanation = "Rule Shift! Now the machine computes (×2) + 1. So (6 × 2) + 1 = 13."
        ),
        Puzzle(
            id = "rb_03",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 3,
            title = "Word Counter",
            prompt = "How does this rule turn words into numbers?",
            chapterLabel = "Hidden Machine",
            pairs = listOf(
                TransformPair("CAT", "3"),
                TransformPair("LOOP", "4"),
                TransformPair("BRAIN", "5"),
                TransformPair("SHIFT", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("4"),
                PuzzleOption("5"),
                PuzzleOption("6"),
                PuzzleOption("3")
            ),
            correctIndex = 1,
            hint = "Don't look at the meaning — count what makes up each word.",
            explanation = "Hidden rule: count the total letters. S-H-I-F-T has 5 letters."
        ),
        Puzzle(
            id = "rb_04",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 4,
            title = "Vowel Scanner",
            prompt = "Watch out — the same words now yield smaller numbers.",
            chapterLabel = "Hidden Machine",
            isRuleShift = true,
            ruleShiftBanner = "Only certain letters count now!",
            pairs = listOf(
                TransformPair("LOOP", "2"),
                TransformPair("BRAIN", "2"),
                TransformPair("IDEA", "3"),
                TransformPair("PUZZLE", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("2"),
                PuzzleOption("3"),
                PuzzleOption("4"),
                PuzzleOption("6")
            ),
            correctIndex = 0,
            hint = "Focus only on A, E, I, O, U.",
            explanation = "Rule Shift! Now count vowels only. PUZZLE contains U and E → 2."
        ),
        Puzzle(
            id = "rb_05",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 5,
            title = "Star Operator",
            prompt = "What does the ★ symbol mean here?",
            chapterLabel = "Hidden Machine",
            pairs = listOf(
                TransformPair("2 ★ 3", "5"),
                TransformPair("4 ★ 1", "5"),
                TransformPair("6 ★ 2", "8"),
                TransformPair("5 ★ 4", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("8"),
                PuzzleOption("9"),
                PuzzleOption("20"),
                PuzzleOption("1")
            ),
            correctIndex = 1,
            hint = "Check the simplest possible way to combine the two numbers.",
            explanation = "Hidden rule: a ★ b = a + b. So 5 + 4 = 9."
        ),
        Puzzle(
            id = "rb_06",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.EASY,
            levelNumber = 6,
            title = "Star Overdrive",
            prompt = "The ★ symbol changed behavior. Solve 4 ★ 3.",
            chapterLabel = "Hidden Machine",
            isRuleShift = true,
            ruleShiftBanner = "The ★ operator just upgraded its rule!",
            pairs = listOf(
                TransformPair("2 ★ 3", "7"),
                TransformPair("4 ★ 1", "5"),
                TransformPair("3 ★ 5", "16"),
                TransformPair("4 ★ 3", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("12"),
                PuzzleOption("13"),
                PuzzleOption("14"),
                PuzzleOption("7")
            ),
            correctIndex = 1,
            hint = "Multiply the pair first, then compare with the output.",
            explanation = "Rule Shift! Now a ★ b = (a × b) + 1. So (4 × 3) + 1 = 13."
        ),

        // MEDIUM — Chapter 2: Twisted Logic (6)
        Puzzle(
            id = "rb_07",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 7,
            title = "Flip Digits",
            prompt = "Study how each two-digit number transforms.",
            chapterLabel = "Twisted Logic",
            pairs = listOf(
                TransformPair("12", "21"),
                TransformPair("34", "43"),
                TransformPair("58", "85"),
                TransformPair("29", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("92"),
                PuzzleOption("89"),
                PuzzleOption("29"),
                PuzzleOption("91")
            ),
            correctIndex = 0,
            hint = "Look at the order of the two digits.",
            explanation = "Hidden rule: reverse the digits. 29 reversed becomes 92."
        ),
        Puzzle(
            id = "rb_08",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 8,
            title = "Flip + Nudge",
            prompt = "The mirror flipped and nudged. What is 27?",
            chapterLabel = "Twisted Logic",
            isRuleShift = true,
            ruleShiftBanner = "Reversing alone isn't enough anymore!",
            pairs = listOf(
                TransformPair("12", "22"),
                TransformPair("34", "44"),
                TransformPair("51", "16"),
                TransformPair("27", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("72"),
                PuzzleOption("73"),
                PuzzleOption("71"),
                PuzzleOption("28")
            ),
            correctIndex = 1,
            hint = "Reverse the digits first, then look at the last digit.",
            explanation = "Rule Shift! Reverse the digits, then add 1. 27 → 72 → 73."
        ),
        Puzzle(
            id = "rb_09",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 9,
            title = "Diamond Duel",
            prompt = "Which number survives the ◇ duel?",
            chapterLabel = "Twisted Logic",
            pairs = listOf(
                TransformPair("4 ◇ 9", "9"),
                TransformPair("7 ◇ 2", "7"),
                TransformPair("15 ◇ 11", "15"),
                TransformPair("8 ◇ 13", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("8"),
                PuzzleOption("13"),
                PuzzleOption("21"),
                PuzzleOption("5")
            ),
            correctIndex = 1,
            hint = "Notice every output already appears in the input pair.",
            explanation = "Hidden rule: ◇ picks the larger of the two numbers. Between 8 and 13, 13 wins."
        ),
        Puzzle(
            id = "rb_10",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 10,
            title = "Gap Amplifier",
            prompt = "The ◇ symbol stopped picking winners. Decode it now!",
            chapterLabel = "Twisted Logic",
            isRuleShift = true,
            ruleShiftBanner = "Now focus on the distance between the two numbers!",
            pairs = listOf(
                TransformPair("4 ◇ 9", "10"),
                TransformPair("7 ◇ 2", "10"),
                TransformPair("15 ◇ 11", "8"),
                TransformPair("3 ◇ 10", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("7"),
                PuzzleOption("13"),
                PuzzleOption("14"),
                PuzzleOption("20")
            ),
            correctIndex = 2,
            hint = "Find the difference between the two numbers, then scale it.",
            explanation = "Rule Shift! Now a ◇ b = |a − b| × 2. For 3 and 10: |3 − 10| × 2 = 7 × 2 = 14."
        ),
        Puzzle(
            id = "rb_11",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 11,
            title = "Digit Sum",
            prompt = "Split the input apart to crack the code.",
            chapterLabel = "Twisted Logic",
            pairs = listOf(
                TransformPair("24", "6"),
                TransformPair("35", "8"),
                TransformPair("19", "10"),
                TransformPair("47", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("10"),
                PuzzleOption("11"),
                PuzzleOption("28"),
                PuzzleOption("12")
            ),
            correctIndex = 1,
            hint = "Treat the two digits separately and add them.",
            explanation = "Hidden rule: add the digits together. 4 + 7 = 11."
        ),
        Puzzle(
            id = "rb_12",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.MEDIUM,
            levelNumber = 12,
            title = "Digit Clash",
            prompt = "Adding won't match anymore. What gives 46 its output?",
            chapterLabel = "Twisted Logic",
            isRuleShift = true,
            ruleShiftBanner = "Same digit split — new operation!",
            pairs = listOf(
                TransformPair("24", "8"),
                TransformPair("35", "15"),
                TransformPair("19", "9"),
                TransformPair("46", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("10"),
                PuzzleOption("20"),
                PuzzleOption("24"),
                PuzzleOption("26")
            ),
            correctIndex = 2,
            hint = "Try multiplying the first digit by the second digit.",
            explanation = "Rule Shift! Now multiply the digits: 4 × 6 = 24."
        ),

        // HARD — Chapter 3: Master Shift (6)
        Puzzle(
            id = "rb_13",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 13,
            title = "Power Anchor",
            prompt = "Decode the ◈ operation.",
            chapterLabel = "Master Shift",
            pairs = listOf(
                TransformPair("2 ◈ 3", "7"),
                TransformPair("3 ◈ 4", "13"),
                TransformPair("4 ◈ 1", "17"),
                TransformPair("5 ◈ 2", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("14"),
                PuzzleOption("25"),
                PuzzleOption("27"),
                PuzzleOption("29")
            ),
            correctIndex = 2,
            hint = "Square the left number first, then look at the right number.",
            explanation = "Hidden rule: a ◈ b = a² + b. So 5² + 2 = 25 + 2 = 27."
        ),
        Puzzle(
            id = "rb_14",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 14,
            title = "Sum Amplifier",
            prompt = "The ◈ rule shifted! Solve 5 ◈ 2 now.",
            chapterLabel = "Master Shift",
            isRuleShift = true,
            ruleShiftBanner = "Squares are out. Re-read the relationship!",
            pairs = listOf(
                TransformPair("2 ◈ 3", "10"),
                TransformPair("3 ◈ 4", "21"),
                TransformPair("4 ◈ 1", "20"),
                TransformPair("5 ◈ 2", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("25"),
                PuzzleOption("30"),
                PuzzleOption("35"),
                PuzzleOption("14")
            ),
            correctIndex = 2,
            hint = "Try adding the two numbers first, then multiplying by the left number.",
            explanation = "Rule Shift! Now a ◈ b = (a + b) × a. So (5 + 2) × 5 = 7 × 5 = 35."
        ),
        Puzzle(
            id = "rb_15",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 15,
            title = "Edge Counter",
            prompt = "Every shape hides a number. Solve the sum!",
            chapterLabel = "Master Shift",
            pairs = listOf(
                TransformPair("Triangle", "3", inputShape = ShapeKind.TRIANGLE, inputTone = TileTone.AMBER),
                TransformPair("Square", "4", inputShape = ShapeKind.SQUARE, inputTone = TileTone.PURPLE),
                TransformPair("Hexagon", "6", inputShape = ShapeKind.HEXAGON, inputTone = TileTone.CYAN),
                TransformPair("Hexagon + Triangle", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("8"),
                PuzzleOption("9"),
                PuzzleOption("10"),
                PuzzleOption("12")
            ),
            correctIndex = 1,
            hint = "Count the straight sides on each polygon.",
            explanation = "Hidden rule: each shape equals its number of sides. Hexagon (6) + Triangle (3) = 9."
        ),
        Puzzle(
            id = "rb_16",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 16,
            title = "Missing Edge",
            prompt = "Every shape lost value! Solve Hexagon + Square.",
            chapterLabel = "Master Shift",
            isRuleShift = true,
            ruleShiftBanner = "Each shape is now worth 1 less than its sides!",
            pairs = listOf(
                TransformPair("Triangle", "2", inputShape = ShapeKind.TRIANGLE, inputTone = TileTone.AMBER),
                TransformPair("Square", "3", inputShape = ShapeKind.SQUARE, inputTone = TileTone.PURPLE),
                TransformPair("Hexagon", "5", inputShape = ShapeKind.HEXAGON, inputTone = TileTone.CYAN),
                TransformPair("Hexagon + Square", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("7"),
                PuzzleOption("8"),
                PuzzleOption("9"),
                PuzzleOption("10")
            ),
            correctIndex = 1,
            hint = "Read the new value of Hexagon and Square directly from the table.",
            explanation = "Rule Shift! Each shape equals (sides − 1). Hexagon (5) + Square (3) = 8."
        ),
        Puzzle(
            id = "rb_17",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 17,
            title = "Just Under",
            prompt = "Find the hidden curve behind these values.",
            chapterLabel = "Master Shift",
            pairs = listOf(
                TransformPair("3", "8"),
                TransformPair("4", "15"),
                TransformPair("5", "24"),
                TransformPair("6", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("34"),
                PuzzleOption("35"),
                PuzzleOption("36"),
                PuzzleOption("32")
            ),
            correctIndex = 1,
            hint = "Each output sits 1 below a familiar square number.",
            explanation = "Hidden rule: n² − 1. For n = 6: 36 − 1 = 35."
        ),
        Puzzle(
            id = "rb_18",
            mode = GameMode.RULE_BREAKER,
            difficulty = Difficulty.HARD,
            levelNumber = 18,
            title = "Parity Split",
            prompt = "Watch carefully — even and odd inputs obey different rules!",
            chapterLabel = "Master Shift",
            isRuleShift = true,
            ruleShiftBanner = "Split rule active: check whether the input is even or odd!",
            pairs = listOf(
                TransformPair("4", "2"),
                TransformPair("3", "10"),
                TransformPair("8", "4"),
                TransformPair("5", "?", isQuestion = true)
            ),
            options = listOf(
                PuzzleOption("12"),
                PuzzleOption("14"),
                PuzzleOption("16"),
                PuzzleOption("18")
            ),
            correctIndex = 2,
            hint = "Even numbers are halved (÷2). What happens to odd numbers like 3 → 10?",
            explanation = "Rule Shift! Even inputs divide by 2; odd inputs compute 3n + 1. Since 5 is odd: 3(5) + 1 = 16."
        )
    )

    val allLogicPuzzles: List<Puzzle> = patternHunterPuzzles + ruleBreakerPuzzles

    fun getPuzzlesForMode(mode: GameMode): List<Puzzle> = when (mode) {
        GameMode.PATTERN_HUNTER -> patternHunterPuzzles
        GameMode.RULE_BREAKER -> ruleBreakerPuzzles
        GameMode.DAILY_CHALLENGE -> getDailyPuzzles()
        GameMode.MEMORY_LOOP -> emptyList()
    }

    fun findById(id: String): Puzzle? = allLogicPuzzles.firstOrNull { it.id == id }

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    /**
     * Deterministic 3-puzzle Daily Mind Challenge:
     * 1 Pattern Hunter + 1 Rule Breaker (baseline or twist) + 1 Hard twist.
     */
    fun getDailyPuzzles(dateKey: String = todayKey()): List<Puzzle> {
        val seed = dateKey.fold(17) { acc, c -> acc * 31 + c.code }.let { if (it < 0) -it else it }
        val phPool = patternHunterPuzzles
        val rbShiftPool = ruleBreakerPuzzles.filter { it.isRuleShift }
        val hardPool = allLogicPuzzles.filter { it.difficulty == Difficulty.HARD }

        val pick1 = phPool[seed % phPool.size]
        val pick2 = rbShiftPool[(seed / 3) % rbShiftPool.size]
        val pick3Candidate = hardPool[(seed / 7) % hardPool.size]
        val pick3 = if (pick3Candidate.id != pick1.id && pick3Candidate.id != pick2.id) {
            pick3Candidate
        } else {
            hardPool.first { it.id != pick1.id && it.id != pick2.id }
        }
        return listOf(pick1, pick2, pick3)
    }
}
