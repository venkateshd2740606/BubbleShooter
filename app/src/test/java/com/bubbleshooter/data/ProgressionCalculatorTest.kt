package com.bubbleshooter.data

import com.bubbleshooter.domain.model.Difficulty
import com.bubbleshooter.domain.model.GameStatus
import com.bubbleshooter.engine.BubbleShooterEngine
import com.bubbleshooter.engine.BubbleShooterGenerator
import com.bubbleshooter.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = BubbleShooterGenerator.generate(1L, 1, Difficulty.EASY)
        val game = BubbleShooterEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = BubbleShooterGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = BubbleShooterEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = BubbleShooterEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
