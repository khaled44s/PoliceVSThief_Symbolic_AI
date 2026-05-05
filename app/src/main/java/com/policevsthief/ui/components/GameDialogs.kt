package com.policevsthief.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.policevsthief.domain.model.GameStatus
import com.policevsthief.ui.theme.*

@Composable
fun WinDialog(level: Int, onPlayNext: () -> Unit) {
    val scale by rememberInfiniteTransition(label = "win").animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "scalePulse"
    )
    GameDialog(backgroundColor = NavyMid) {
        Text("🎉", fontSize = 56.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("LEVEL CLEARED!", color = GreenGoal, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Text("You reached Level ${level + 1}", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onPlayNext,
            modifier = Modifier.fillMaxWidth().scale(scale),
            colors = ButtonDefaults.buttonColors(containerColor = GreenGoal),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Text("NEXT LEVEL →", color = NavyDark, fontWeight = FontWeight.Black, fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp))
        }
    }
}

@Composable
fun LoseDialog(status: GameStatus, moveCount: Int, onRestart: () -> Unit) {
    val (emoji, title, subtitle) = when (status) {
        GameStatus.LOSE_TRAP   -> Triple("💥", "TRAPPED!", "You stepped on a hidden trap.")
        GameStatus.LOSE_SHOT   -> Triple("🔫", "SHOT!", "Police detected your diagonal position.")
        GameStatus.LOSE_CAUGHT -> Triple("🚔", "ARRESTED!", "Police caught you red-handed!")
        GameStatus.LOSE_MOVES  -> Triple("⏱️", "OUT OF MOVES!", "You used all $moveCount moves.")
        else                   -> Triple("❌", "GAME OVER", "Better luck next time.")
    }
    GameDialog(backgroundColor = Color(0xFF1A0A0A)) {
        Text(emoji, fontSize = 56.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(title, color = RedDanger, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Text(subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Text("TRY AGAIN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp))
        }
    }
}

@Composable
fun InstructionsDialog(onDismiss: () -> Unit) {
    GameDialog(backgroundColor = NavyMid) {
        Text("📖 HOW TO PLAY", fontWeight = FontWeight.Black, fontSize = 18.sp, color = CyanAccent)
        Spacer(Modifier.height(12.dp))
        InstructionLine("🕵️", "You are the THIEF. Tap adjacent cells to move.")
        InstructionLine("🏁", "Reach (5,5) to WIN and level up!")
        InstructionLine("👮", "Police chases you using smart heuristics.")
        InstructionLine("⚠️", "Yellow blink = trap nearby. Red = trap hit.")
        InstructionLine("🔫", "If Police is diagonal to you — SHOT!")
        InstructionLine("🚔", "Same cell as Police = ARRESTED!")
        InstructionLine("⏱️", "Max 20 moves. Plan wisely!")
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Text("GOT IT!", color = NavyDark, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
    }
}

@Composable
private fun InstructionLine(emoji: String, text: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 18.sp, modifier = Modifier.width(32.dp))
        Text(text = text, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun GameDialog(backgroundColor: Color, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = {}) {
        Column(
            modifier = Modifier.fillMaxWidth().background(backgroundColor, RoundedCornerShape(20.dp)).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}