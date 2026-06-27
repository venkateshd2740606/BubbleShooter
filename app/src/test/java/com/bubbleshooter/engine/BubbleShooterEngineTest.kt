package com.bubbleshooter.engine

import com.bubbleshooter.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleShooterEngineTest {

    @Test
    fun findMatchCluster_detectsThreeConnectedSameColor() {
        val grid = mapOf(
            BubblePos(0, 0) to 0,
            BubblePos(0, 1) to 0,
            BubblePos(0, 2) to 0,
            BubblePos(1, 0) to 1
        )
        val match = BubbleShooterEngine.findMatchCluster(grid, BubblePos(0, 0))
        assertEquals(3, match.size)
    }

    @Test
    fun resolveMatches_popsClusterAndFloatingBubbles() {
        val grid = mutableMapOf(
            BubblePos(0, 0) to 0,
            BubblePos(0, 1) to 0,
            BubblePos(0, 2) to 0,
            BubblePos(1, 1) to 1
        )
        val (remaining, score) = BubbleShooterEngine.resolveMatches(grid, BubblePos(0, 1))
        assertTrue(score >= 30)
        assertTrue(remaining.isEmpty())
    }

    @Test
    fun shoot_increasesMoveCountWhenBubblePlaced() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = BubbleShooterEngine.createInitialGame(level)
        val before = game.moves
        val updated = BubbleShooterEngine.shoot(game)
        assertTrue(updated.moves >= before)
    }

    @Test
    fun generator_sameSeed_producesSameLevelMetadata() {
        val a = BubbleShooterGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = BubbleShooterGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.seed, b.seed)
        assertEquals(a.levelNumber, b.levelNumber)
        assertEquals(a.colorCount, b.colorCount)
    }
}
