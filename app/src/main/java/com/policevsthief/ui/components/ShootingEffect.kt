package com.policevsthief.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.policevsthief.domain.model.Position
import com.policevsthief.ui.theme.OrangeAccent
import com.policevsthief.ui.theme.RedDanger

@Composable
fun ShootingEffect(
    from: Position,
    to: Position,
    cellSize: Float,
    cellSpacing: Float,
    boardOffset: Offset,
    modifier: Modifier = Modifier
) {
    val alpha by rememberInfiniteTransition(label = "shoot").animateFloat(
        initialValue = 1f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(150), RepeatMode.Reverse),
        label = "shootAlpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val fromCenter = positionToOffset(from, cellSize, cellSpacing, boardOffset)
        val toCenter   = positionToOffset(to,   cellSize, cellSpacing, boardOffset)

        drawLine(color = OrangeAccent.copy(alpha = alpha * 0.4f), start = fromCenter, end = toCenter,
            strokeWidth = cellSize * 0.4f, cap = StrokeCap.Round)
        drawLine(color = RedDanger.copy(alpha = alpha), start = fromCenter, end = toCenter,
            strokeWidth = cellSize * 0.12f, cap = StrokeCap.Round)
        drawLine(color = Color.White.copy(alpha = alpha * 0.8f), start = fromCenter, end = toCenter,
            strokeWidth = cellSize * 0.04f, cap = StrokeCap.Round)
    }
}

private fun positionToOffset(pos: Position, cellSize: Float, cellSpacing: Float, boardOffset: Offset): Offset {
    val step = cellSize + cellSpacing
    return Offset(
        x = boardOffset.x + (pos.col - 1) * step + cellSize / 2f,
        y = boardOffset.y + (pos.row - 1) * step + cellSize / 2f
    )
}
