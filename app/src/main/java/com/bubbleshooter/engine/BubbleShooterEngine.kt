package com.bubbleshooter.engine

import androidx.compose.ui.graphics.Color
import com.bubbleshooter.domain.model.BubbleShooterGame
import com.bubbleshooter.domain.model.BubbleShooterLevel
import com.bubbleshooter.domain.model.GameStatus
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class BubblePos(val row: Int, val col: Int)

object BubbleShooterPalette {
    val liquidColors: List<Color> = listOf(
        Color(0xFFEF5350),
        Color(0xFF42A5F5),
        Color(0xFF66BB6A),
        Color(0xFFFFA726),
        Color(0xFFAB47BC),
        Color(0xFF26A69A),
        Color(0xFF5C6BC0),
        Color(0xFFEC407A)
    )

    fun colorForIndex(index: Int): Color = liquidColors[index % liquidColors.size]
}

object BubbleShooterEngine {
    const val COLS_ODD = 8
    const val COLS_EVEN = 7
    const val MAX_ROWS = 14
    const val MIN_AIM = 20f
    const val MAX_AIM = 160f

    fun colsInRow(row: Int): Int = if (row % 2 == 0) COLS_ODD else COLS_EVEN

    fun createInitialGame(level: BubbleShooterLevel): BubbleShooterGame {
        val rnd = Random(level.seed xor 0xB00B1E5L)
        val colors = (0 until level.colorCount.coerceAtLeast(1)).toList()
        return BubbleShooterGame(
            level = level,
            bubbles = level.initialBubbles.toList(),
            aimAngle = 90f,
            shooterColor = colors[rnd.nextInt(colors.size)],
            nextColor = colors[rnd.nextInt(colors.size)]
        )
    }

    fun setAimAngle(game: BubbleShooterGame, angle: Float): BubbleShooterGame =
        game.copy(aimAngle = angle.coerceIn(MIN_AIM, MAX_AIM), lastPlayedAt = System.currentTimeMillis())

    fun shoot(game: BubbleShooterGame): BubbleShooterGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val grid = bubblesToMap(game.bubbles)
        val landing = computeLanding(grid, game.aimAngle) ?: return game
        if (grid.containsKey(landing)) return game

        val updated = grid.toMutableMap()
        updated[landing] = game.shooterColor
        val rnd = Random(game.level.seed xor game.moves.toLong())
        val colors = (0 until game.level.colorCount.coerceAtLeast(1)).toList()
        val nextShooter = game.nextColor
        val nextNext = colors[rnd.nextInt(colors.size)]

        val (cleared, gained) = resolveMatches(updated, landing)
        val score = game.score + gained
        val won = cleared.isEmpty()
        val lost = !won && cleared.keys.any { it.row >= game.level.dangerRow }
        val status = when {
            won -> GameStatus.COMPLETED
            lost -> GameStatus.FAILED
            else -> GameStatus.IN_PROGRESS
        }
        return game.copy(
            bubbles = mapToBubbles(cleared),
            shooterColor = nextShooter,
            nextColor = nextNext,
            score = score,
            moves = game.moves + 1,
            status = status,
            completedAt = if (status != GameStatus.IN_PROGRESS) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    /** BFS match of 3+ same color connected bubbles. */
    fun findMatchCluster(grid: Map<BubblePos, Int>, start: BubblePos): Set<BubblePos> {
        val color = grid[start] ?: return emptySet()
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<BubblePos>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            neighbors(current).forEach { neighbor ->
                if (neighbor !in visited && grid[neighbor] == color) {
                    visited.add(neighbor)
                    queue.add(neighbor)
                }
            }
        }
        return if (visited.size >= 3) visited else emptySet()
    }

    /** Remove matched clusters and drop floating bubbles until stable. */
    fun resolveMatches(grid: MutableMap<BubblePos, Int>, @Suppress("UNUSED_PARAMETER") landing: BubblePos): Pair<Map<BubblePos, Int>, Int> {
        var current = grid.toMutableMap()
        var totalScore = 0
        while (true) {
            val matches = mutableSetOf<BubblePos>()
            current.keys.forEach { pos ->
                matches.addAll(findMatchCluster(current, pos))
            }
            if (matches.isEmpty()) break
            matches.forEach { current.remove(it) }
            totalScore += matches.size * 10
            current = dropFloating(current).toMutableMap()
        }
        return current to totalScore
    }

    /** Remove bubbles not connected to the ceiling (row 0). */
    fun dropFloating(grid: Map<BubblePos, Int>): Map<BubblePos, Int> {
        if (grid.isEmpty()) return grid
        val anchored = findAnchored(grid)
        return grid.filterKeys { it in anchored }
    }

    fun findAnchored(grid: Map<BubblePos, Int>): Set<BubblePos> {
        val anchored = mutableSetOf<BubblePos>()
        val queue = ArrayDeque<BubblePos>()
        grid.keys.filter { it.row == 0 }.forEach {
            anchored.add(it)
            queue.add(it)
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            neighbors(current).forEach { neighbor ->
                if (neighbor in grid && neighbor !in anchored) {
                    anchored.add(neighbor)
                    queue.add(neighbor)
                }
            }
        }
        return anchored
    }

    fun neighbors(pos: BubblePos): List<BubblePos> {
        val (row, col) = pos
        val offsets = if (row % 2 == 0) {
            listOf(-1 to -1, -1 to 0, 0 to -1, 0 to 1, 1 to -1, 1 to 0)
        } else {
            listOf(-1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to 0, 1 to 1)
        }
        return offsets.map { (dr, dc) -> BubblePos(row + dr, col + dc) }
            .filter { it.row >= 0 && it.row < MAX_ROWS && it.col >= 0 && it.col < colsInRow(it.row) }
    }

    fun computeLanding(grid: Map<BubblePos, Int>, angleDeg: Float): BubblePos? {
        val rad = Math.toRadians(angleDeg.toDouble())
        val dx = sin(rad).toFloat()
        val dy = -cos(rad).toFloat()
        val shooterCol = (COLS_ODD - 1) / 2f
        var x = shooterCol
        var y = (MAX_ROWS + 1).toFloat()
        val step = 0.08f
        repeat(400) {
            x += dx * step
            y += dy * step
            if (y < -0.5f) {
                val col = x.roundToInt().coerceIn(0, colsInRow(0) - 1)
                val top = BubblePos(0, col)
                return if (top !in grid) top else findEmptyNeighbor(grid, top)
            }
            val hit = bubbleAtPoint(grid, x, y)
            if (hit != null) {
                return findSnapCell(grid, hit, x, y)
            }
        }
        return null
    }

    private fun bubbleAtPoint(grid: Map<BubblePos, Int>, x: Float, y: Float): BubblePos? {
        val row = y.roundToInt().coerceIn(0, MAX_ROWS - 1)
        val searchRows = (row - 1..row + 1).filter { it in 0 until MAX_ROWS }
        var closest: BubblePos? = null
        var closestDist = Float.MAX_VALUE
        for (r in searchRows) {
            for (c in 0 until colsInRow(r)) {
                val pos = BubblePos(r, c)
                if (pos !in grid) continue
                val cx = c + if (r % 2 == 1) 0.5f else 0f
                val cy = r.toFloat()
                val dist = sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy))
                if (dist < 0.85f && dist < closestDist) {
                    closestDist = dist
                    closest = pos
                }
            }
        }
        return closest
    }

    private fun findSnapCell(grid: Map<BubblePos, Int>, hit: BubblePos, fromX: Float, fromY: Float): BubblePos? {
        return neighbors(hit)
            .filter { it !in grid }
            .minByOrNull { pos ->
                val cx = pos.col + if (pos.row % 2 == 1) 0.5f else 0f
                val cy = pos.row.toFloat()
                sqrt((fromX - cx) * (fromX - cx) + (fromY - cy) * (fromY - cy))
            }
    }

    private fun findEmptyNeighbor(grid: Map<BubblePos, Int>, occupied: BubblePos): BubblePos? =
        neighbors(occupied).firstOrNull { it !in grid }

    fun isWon(game: BubbleShooterGame): Boolean = game.bubbles.isEmpty()

    fun isLost(game: BubbleShooterGame): Boolean =
        bubblesToMap(game.bubbles).keys.any { it.row >= game.level.dangerRow }

    fun getHintAngle(game: BubbleShooterGame): Float? {
        if (isWon(game)) return null
        val grid = bubblesToMap(game.bubbles)
        for (angle in listOf(90f, 75f, 105f, 60f, 120f, 45f, 135f)) {
            val landing = computeLanding(grid, angle) ?: continue
            if (landing !in grid) {
                val test = grid.toMutableMap()
                test[landing] = game.shooterColor
                if (findMatchCluster(test, landing).isNotEmpty()) return angle
            }
        }
        for (angle in 30..150 step 5) {
            val landing = computeLanding(grid, angle.toFloat()) ?: continue
            if (landing !in grid) return angle.toFloat()
        }
        return null
    }

    fun applyHint(game: BubbleShooterGame): BubbleShooterGame {
        val angle = getHintAngle(game) ?: return game
        return shoot(game.copy(aimAngle = angle)).copy(hintsUsed = game.hintsUsed + 1)
    }

    fun optimalMoveCount(game: BubbleShooterGame): Int =
        (game.bubbles.size / 3).coerceAtLeast(5)

    fun bubblesToMap(bubbles: List<Int>): Map<BubblePos, Int> {
        val map = mutableMapOf<BubblePos, Int>()
        var i = 0
        while (i + 2 < bubbles.size) {
            map[BubblePos(bubbles[i], bubbles[i + 1])] = bubbles[i + 2]
            i += 3
        }
        return map
    }

    fun mapToBubbles(grid: Map<BubblePos, Int>): List<Int> =
        grid.entries.sortedWith(compareBy({ it.key.row }, { it.key.col }))
            .flatMap { listOf(it.key.row, it.key.col, it.value) }

    fun validateLevel(level: BubbleShooterLevel): Boolean =
        level.initialBubbles.isNotEmpty() && level.colorCount > 0
}
