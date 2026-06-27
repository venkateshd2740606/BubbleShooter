package com.bubbleshooter.domain.repository

import com.bubbleshooter.domain.model.Achievement
import com.bubbleshooter.domain.model.ChallengeRecord
import com.bubbleshooter.domain.model.ChallengeType
import com.bubbleshooter.domain.model.BubbleShooterGame
import com.bubbleshooter.domain.model.BubbleShooterLevel
import com.bubbleshooter.domain.model.Difficulty
import com.bubbleshooter.domain.model.EconomyState
import com.bubbleshooter.domain.model.PuzzleProfile
import com.bubbleshooter.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): BubbleShooterGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): BubbleShooterGame
    suspend fun createTutorialGame(tutorialIndex: Int): BubbleShooterGame?
    suspend fun createEndlessGame(wave: Int): BubbleShooterGame
    suspend fun saveGame(game: BubbleShooterGame): Long
    suspend fun getGame(gameId: Long): BubbleShooterGame?
    suspend fun getInProgressGame(): BubbleShooterGame?
    fun observeInProgressGame(): Flow<BubbleShooterGame?>
    suspend fun completeGame(game: BubbleShooterGame): BubbleShooterGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): BubbleShooterLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): BubbleShooterGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: BubbleShooterGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: BubbleShooterGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.bubbleshooter.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.bubbleshooter.domain.model.UserPreferences) -> com.bubbleshooter.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
