package com.policevsthief.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.policevsthief.domain.model.GameState
import com.policevsthief.domain.model.GameStatus
import com.policevsthief.domain.model.Position
import com.policevsthief.domain.model.Turn
import com.policevsthief.ui.theme.*

@Composable
fun GameBoard(
    gameState: GameState,
    onCellTapped: (Position) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 1..5) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in 1..5) {
                    val pos = Position(row, col)
                    GameCell(
                        position  = pos,
                        gameState = gameState,
                        onTap     = { onCellTapped(pos) },
                        modifier  = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun GameCell(
    position: Position,
    gameState: GameState,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isThief   = position == gameState.thiefPos
    val isPolice  = position == gameState.policePos
    val isGoal    = position == gameState.goalPos
    val isWarning = isThief && gameState.isWarningCell
    val isShootSrc = position == gameState.lastShootFrom
    val isShootTgt = position == gameState.lastShootTo

    val isThiefTurn = gameState.currentTurn == Turn.THIEF && gameState.status == GameStatus.PLAYING
    val isMovable   = isThiefTurn && isAdjacentTo(position, gameState.thiefPos)

    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse),
        label = "blinkAlpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isThief || isPolice || isGoal) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    val cellColor = when {
        isShootTgt -> RedDanger.copy(alpha = 0.85f)
        isShootSrc -> OrangeAccent.copy(alpha = 0.6f)
        isWarning  -> YellowWarn.copy(alpha = blinkAlpha)
        isThief    -> CyanAccent
        isPolice   -> OrangeAccent
        isGoal     -> GreenGoal
        isMovable  -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        else       -> MaterialTheme.colorScheme.surface
    }

    val animatedColor by animateColorAsState(
        targetValue = cellColor, animationSpec = tween(200), label = "cellColor"
    )

    val borderColor = when {
        isThief   -> CyanLight
        isPolice  -> OrangeLight
        isGoal    -> GreenGoal
        isMovable -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else      -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }

    val emoji = when {
        isThief  -> "🕵️"
        isPolice -> if (gameState.isShooting && isShootSrc) "🔫" else "👮"
        isGoal   -> "🏁"
        else     -> ""
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .shadow(
                elevation = if (isThief || isPolice || isGoal) 8.dp else 2.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = animatedColor.copy(alpha = 0.4f),
                spotColor = animatedColor.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(animatedColor)
            .border(
                width = if (isMovable) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = isMovable, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        if (emoji.isNotEmpty()) {
            Text(text = emoji, fontSize = 22.sp, textAlign = TextAlign.Center)
        } else {
            Text(
                text  = "${position.row},${position.col}",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                textAlign = TextAlign.Center
            )
        }
    }
}






private fun isAdjacentTo(pos: Position, thiefPos: Position): Boolean {
    val dr = Math.abs(pos.row - thiefPos.row)
    val dc = Math.abs(pos.col - thiefPos.col)
    return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
}
