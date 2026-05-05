package com.policevsthief.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.policevsthief.domain.model.GameState
import com.policevsthief.domain.model.Turn
import com.policevsthief.ui.theme.CyanAccent
import com.policevsthief.ui.theme.OrangeAccent

@Composable
fun TopBar(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LevelBadge(level = gameState.level)
        TurnIndicator(turn = gameState.currentTurn)
        StatBadge(
            label = "MOVES",
            value = "${gameState.moveCount} / ${gameState.maxMoves}",
            tint  = if (gameState.moveCount >= gameState.maxMoves - 5)
                OrangeAccent else MaterialTheme.colorScheme.primary
        )
    }
}




@Composable
private fun LevelBadge(level: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CyanAccent.copy(alpha = 0f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text          = "LEVEL $level",
            color         = Color.Black,
            fontWeight    = FontWeight.Black,
            fontSize      = 14.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun StatBadge(label: String, value: String, tint: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Text(
            text       = value,
            style      = MaterialTheme.typography.titleLarge,
            color      = tint,
            fontWeight = FontWeight.Black,
            fontSize   = 20.sp
        )
    }
}

@Composable
private fun TurnIndicator(turn: Turn) {
    val isThief = turn == Turn.THIEF
    val color by animateColorAsState(
        targetValue    = if (isThief) CyanAccent else OrangeAccent,
        animationSpec  = tween(300),
        label          = "turnColor"
    )
    val label = if (isThief) "🕵️ YOUR TURN" else "👮 POLICE TURN"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0f))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = label,
            color      = color,
            fontWeight = FontWeight.Bold,
            fontSize   = 15.sp,
            letterSpacing = 0.5.sp
        )
    }
}
