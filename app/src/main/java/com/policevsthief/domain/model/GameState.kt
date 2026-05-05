package com.policevsthief.domain.model

data class GameState(
    val thiefPos: Position = Position.THIEF_START,
    val policePos: Position = Position(3, 3),
    val goalPos: Position = Position.GOAL,
    val traps: Set<Position> = emptySet(),
    val moveCount: Int = 0,
    val maxMoves: Int = 20,
    val currentTurn: Turn = Turn.THIEF,
    val status: GameStatus = GameStatus.PLAYING,
    val level: Int = 1,
    val isShooting: Boolean = false,
    val isWarningCell: Boolean = false,
    val lastShootFrom: Position? = null,
    val lastShootTo: Position? = null,
)

enum class Turn { THIEF, POLICE }

enum class GameStatus {
    PLAYING,
    WIN,
    LOSE_TRAP,
    LOSE_SHOT,
    LOSE_CAUGHT,
    LOSE_MOVES
}
