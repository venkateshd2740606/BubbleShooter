package com.bubbleshooter.engine

import com.bubbleshooter.domain.model.BubbleShooterLevel
import com.bubbleshooter.domain.model.Difficulty
import com.bubbleshooter.domain.model.GenerationProfile
import kotlin.random.Random

object BubbleShooterGenerator {

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long =
        levelNumber.toLong() * 31_337L + difficulty.ordinal * 1_000_003L

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): BubbleShooterLevel = generate(seed, levelNumber, difficulty)

    fun generate(seed: Long, levelNumber: Int, difficulty: Difficulty): BubbleShooterLevel {
        val rnd = Random(seed)
        val colorCount = colorCountFor(difficulty, levelNumber)
        val rows = rowsFor(difficulty, levelNumber)
        val bubbles = buildLayout(rnd, rows, colorCount)
        return BubbleShooterLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            initialBubbles = bubbles,
            rowCount = rows,
            colorCount = colorCount,
            dangerRow = (rows + 2).coerceAtMost(BubbleShooterEngine.MAX_ROWS - 2),
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): BubbleShooterLevel = generate(seed, levelNumber, difficulty)

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Bubble Shooter • Level $levelNumber • ${difficulty.displayName} • Seed $seed"

    private fun colorCountFor(difficulty: Difficulty, levelNumber: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 3
            Difficulty.EASY -> 4
            Difficulty.MEDIUM -> 5
            Difficulty.HARD -> 6
            Difficulty.EXPERT, Difficulty.MASTER -> 6
            Difficulty.ENDLESS -> 4 + (levelNumber / 5)
        }
        return base.coerceIn(3, 6)
    }

    private fun rowsFor(difficulty: Difficulty, levelNumber: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 3
            Difficulty.EASY -> 4
            Difficulty.MEDIUM -> 5
            Difficulty.HARD -> 6
            Difficulty.EXPERT -> 7
            Difficulty.MASTER -> 8
            Difficulty.ENDLESS -> 4 + (levelNumber / 3)
        }
        return (base + levelNumber / 10).coerceIn(3, 9)
    }

    private fun buildLayout(rnd: Random, rows: Int, colorCount: Int): List<Int> {
        val bubbles = mutableListOf<Int>()
        for (row in 0 until rows) {
            val cols = BubbleShooterEngine.colsInRow(row)
            for (col in 0 until cols) {
                if (rnd.nextFloat() < 0.12f) continue
                val color = rnd.nextInt(colorCount)
                bubbles.add(row)
                bubbles.add(col)
                bubbles.add(color)
            }
        }
        if (bubbles.isEmpty()) {
            bubbles.addAll(listOf(0, 0, 0, 0, 1, 1, 0, 2, 2))
        }
        return bubbles
    }
}
