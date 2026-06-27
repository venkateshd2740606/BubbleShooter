package com.bubbleshooter.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bubbleshooter.R
import com.bubbleshooter.domain.model.BubbleShooterGame
import com.bubbleshooter.engine.BubbleShooterEngine
import com.bubbleshooter.engine.BubbleShooterPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BubbleShooterBoard(
    game: BubbleShooterGame,
    reducedMotion: Boolean,
    onAimChange: (Float) -> Unit,
    onShoot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.color_sort)
    val grid = BubbleShooterEngine.bubblesToMap(game.bubbles)
    val bubbleRadius = 18f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .pointerInput(game.id, game.moves) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val shooterX = w / 2f
                        val shooterY = h - bubbleRadius * 2
                        val dx = change.position.x - shooterX
                        val dy = change.position.y - shooterY
                        val angle = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble())).toFloat()
                        onAimChange(angle.coerceIn(BubbleShooterEngine.MIN_AIM, BubbleShooterEngine.MAX_AIM))
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = BubbleShooterEngine.COLS_ODD
                val cellW = size.width / (cols + 0.5f)
                val cellH = cellW * 0.866f
                val shooterX = size.width / 2f
                val shooterY = size.height - cellH

                grid.forEach { (pos, color) ->
                    val cx = (pos.col + if (pos.row % 2 == 1) 0.5f else 0f) * cellW + cellW / 2f
                    val cy = pos.row * cellH + cellH
                    drawCircle(
                        color = BubbleShooterPalette.colorForIndex(color),
                        radius = cellW * 0.38f,
                        center = Offset(cx, cy)
                    )
                }

                val aimRad = Math.toRadians(game.aimAngle.toDouble())
                val aimLen = size.height * 0.45f
                drawLine(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.35f),
                    start = Offset(shooterX, shooterY),
                    end = Offset(
                        shooterX + sin(aimRad).toFloat() * aimLen,
                        shooterY - cos(aimRad).toFloat() * aimLen
                    ),
                    strokeWidth = 3f
                )

                drawCircle(
                    color = BubbleShooterPalette.colorForIndex(game.shooterColor),
                    radius = cellW * 0.42f,
                    center = Offset(shooterX, shooterY)
                )
                drawCircle(
                    color = BubbleShooterPalette.colorForIndex(game.nextColor),
                    radius = cellW * 0.28f,
                    center = Offset(shooterX + cellW * 1.2f, shooterY),
                    style = Stroke(width = 2f)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onShoot,
                enabled = game.status == com.bubbleshooter.domain.model.GameStatus.IN_PROGRESS
            ) {
                Text(stringResource(R.string.shoot))
            }
        }
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
