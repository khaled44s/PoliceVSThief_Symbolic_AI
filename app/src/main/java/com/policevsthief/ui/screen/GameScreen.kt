package com.policevsthief.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.policevsthief.domain.model.GameStatus
import com.policevsthief.ui.components.*
import com.policevsthief.ui.theme.*
import com.policevsthief.ui.viewmodel.GameViewModel

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val state by vm.gameState.collectAsState()
    var showInstructions by remember { mutableStateOf(false) }
    var boardOffsetPx by remember { mutableStateOf(Offset.Zero) }
    var boardWidthPx  by remember { mutableStateOf(0f) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
//            .background(Brush.verticalGradient(colors = listOf(NavyDark, NavyMid, Color(0xFF0A1828))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))
            Text("POLICE vs THIEF", color = CyanAccent, fontSize = 20.sp,
                fontWeight = FontWeight.Black, letterSpacing = 2.sp, textAlign = TextAlign.Center)
            Text("5×5 Tactical Edition", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(45.dp))
            TopBar(gameState = state)
            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .onGloballyPositioned { coords ->
                        boardOffsetPx = coords.positionInRoot()
                        boardWidthPx  = coords.size.width.toFloat()
                    }
            ) {
                GameBoard(gameState = state, onCellTapped = vm::onCellTapped, modifier = Modifier.fillMaxSize())

                if (state.isShooting && state.lastShootFrom != null && state.lastShootTo != null) {
                    val totalSpacingPx = with(density) { (6.dp * 4).toPx() }
                    val cellPx    = (boardWidthPx - totalSpacingPx) / 5f
                    val spacingPx = with(density) { 6.dp.toPx() }
                    ShootingEffect(
                        from = state.lastShootFrom!!,
                        to   = state.lastShootTo!!,
                        cellSize = cellPx, cellSpacing = spacingPx, boardOffset = boardOffsetPx,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            LegendRow()
            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = vm::restartGame, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeAccent)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart")
                    Spacer(Modifier.width(6.dp))
                    Text("RESTART", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { showInstructions = true }, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Instructions")
                    Spacer(Modifier.width(6.dp))
                    Text("HOW TO PLAY", fontWeight = FontWeight.Bold)
                }
            }
        }

        when (state.status) {
            GameStatus.WIN -> WinDialog(level = state.level, onPlayNext = vm::restartGame)
            GameStatus.LOSE_TRAP, GameStatus.LOSE_SHOT,
            GameStatus.LOSE_CAUGHT, GameStatus.LOSE_MOVES ->
                LoseDialog(status = state.status, moveCount = state.moveCount, onRestart = vm::restartGame)
            else -> {}
        }
        if (showInstructions) InstructionsDialog(onDismiss = { showInstructions = false })
    }
}



@Composable
private fun LegendRow() {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem("🕵️", "You",     CyanAccent)
        LegendItem("👮", "Police",  OrangeAccent)
        LegendItem("🏁", "Goal",    GreenGoal)
        LegendItem("⚠️", "Trap?",   YellowWarn)
        LegendItem("💥", "Danger",  RedDanger)
    }
}




@Composable
private fun LegendItem(emoji: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 16.sp)
        Text(label, color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
    }
}
