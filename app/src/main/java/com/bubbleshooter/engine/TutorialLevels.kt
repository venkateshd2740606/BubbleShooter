package com.bubbleshooter.engine

import com.bubbleshooter.domain.model.BubbleShooterLevel
import com.bubbleshooter.domain.model.Difficulty

object TutorialLevels {

    val all: List<BubbleShooterLevel> = listOf(
        level1Basics(),
        level2Match(),
        level3Cluster(),
        level4Rows(),
        level5Challenge()
    )

    fun getTutorialLevel(index: Int): BubbleShooterLevel? = all.getOrNull(index)

    private fun level1Basics(): BubbleShooterLevel = BubbleShooterLevel(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        colorCount = 3,
        rowCount = 3,
        dangerRow = 10,
        initialBubbles = listOf(
            0, 0, 0, 0, 1, 1, 0, 2, 2,
            1, 0, 0, 1, 1, 1, 1, 2, 2,
            2, 0, 1, 2, 1, 0, 2, 2, 1
        )
    )

    private fun level2Match(): BubbleShooterLevel = BubbleShooterLevel(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        colorCount = 3,
        rowCount = 3,
        dangerRow = 10,
        initialBubbles = listOf(
            0, 1, 0, 0, 2, 0, 0, 3, 0,
            0, 0, 1, 0, 1, 1, 0, 2, 2,
            1, 0, 0, 1, 2, 1, 1, 0, 2
        )
    )

    private fun level3Cluster(): BubbleShooterLevel = BubbleShooterLevel(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        colorCount = 4,
        rowCount = 4,
        dangerRow = 10,
        initialBubbles = listOf(
            0, 0, 0, 0, 1, 1, 0, 2, 0,
            0, 1, 0, 0, 0, 1, 0, 1, 1,
            1, 0, 2, 1, 2, 2, 1, 3, 0,
            2, 0, 1, 2, 1, 0, 2, 2, 1
        )
    )

    private fun level4Rows(): BubbleShooterLevel = BubbleShooterLevel(
        seed = 4,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        colorCount = 4,
        rowCount = 5,
        dangerRow = 10,
        initialBubbles = buildRowsLayout(5, 4)
    )

    private fun level5Challenge(): BubbleShooterLevel = BubbleShooterLevel(
        seed = 5,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        colorCount = 5,
        rowCount = 6,
        dangerRow = 10,
        initialBubbles = buildRowsLayout(6, 5)
    )

    private fun buildRowsLayout(rows: Int, colorCount: Int): List<Int> {
        val bubbles = mutableListOf<Int>()
        for (row in 0 until rows) {
            val cols = BubbleShooterEngine.colsInRow(row)
            for (col in 0 until cols) {
                bubbles.add(row)
                bubbles.add(col)
                bubbles.add((row + col) % colorCount)
            }
        }
        return bubbles
    }
}
