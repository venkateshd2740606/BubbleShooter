package com.bubbleshooter.multiplayer

import com.bubbleshooter.domain.model.BubbleShooterGame
import com.bubbleshooter.domain.model.Difficulty
import com.bubbleshooter.domain.model.MultiplayerMode
import com.bubbleshooter.domain.model.MultiplayerSession
import com.bubbleshooter.engine.BubbleShooterEngine
import com.bubbleshooter.engine.BubbleShooterGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: BubbleShooterGame? = null
    private var botGame: BubbleShooterGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = BubbleShooterGenerator.generate(seed, 1, difficulty)
        val game = BubbleShooterEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): BubbleShooterGame? = playerGame

    fun applyPlayerShoot(angle: Float): BubbleShooterGame? {
        val game = playerGame ?: return null
        val aimed = BubbleShooterEngine.setAimAngle(game, angle)
        val updated = BubbleShooterEngine.shoot(aimed)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): BubbleShooterGame? {
        val game = botGame ?: return null
        val angle = BubbleShooterEngine.getHintAngle(game) ?: return game
        val updated = BubbleShooterEngine.shoot(BubbleShooterEngine.setAimAngle(game, angle))
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = BubbleShooterGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = BubbleShooterEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
