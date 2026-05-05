package com.policevsthief.domain.engine

import com.policevsthief.domain.model.GameState
import com.policevsthief.domain.model.GameStatus
import com.policevsthief.domain.model.Position
import com.policevsthief.domain.model.Turn

class GameEngine {

    private val policeAgent = PoliceAgent()

    fun newGame(level: Int = 1): GameState {
        val thief = Position.THIEF_START
        val goal = Position.GOAL
        val policePos = generatePoliceSpawn(thief, goal)
        val traps = generateTraps(thief, goal, policePos)
        return GameState(
            thiefPos = thief,
            policePos = policePos,
            goalPos = goal,
            traps = traps,
            moveCount = 0,
            currentTurn = Turn.THIEF,
            status = GameStatus.PLAYING,
            level = level,
            isShooting = false,
            isWarningCell = false,
        )
    }

    fun moveThief(state: GameState, target: Position): GameState {
        if (state.status != GameStatus.PLAYING || state.currentTurn != Turn.THIEF) return state
        if (!isAdjacentMove(state.thiefPos, target) || !target.isValid()) return state

        val newMoveCount = state.moveCount + 1

        if (target in state.traps) {
            return state.copy(thiefPos = target, moveCount = newMoveCount, status = GameStatus.LOSE_TRAP, currentTurn = Turn.THIEF)
        }
        if (target == state.goalPos) {
            return state.copy(thiefPos = target, moveCount = newMoveCount, status = GameStatus.WIN, currentTurn = Turn.THIEF)
        }
        if (target == state.policePos) {
            return state.copy(thiefPos = target, moveCount = newMoveCount, status = GameStatus.LOSE_CAUGHT, currentTurn = Turn.THIEF)
        }
        if (newMoveCount >= state.maxMoves) {
            return state.copy(thiefPos = target, moveCount = newMoveCount, status = GameStatus.LOSE_MOVES, currentTurn = Turn.THIEF)
        }

        val warning = isAdjacentToTrap(target, state.traps)
        return state.copy(
            thiefPos = target,
            moveCount = newMoveCount,
            currentTurn = Turn.POLICE,
            status = GameStatus.PLAYING,
            isWarningCell = warning,
            isShooting = false,
            lastShootFrom = null,
            lastShootTo = null
        )
    }

    fun movePolice(state: GameState): GameState {
        if (state.status != GameStatus.PLAYING || state.currentTurn != Turn.POLICE) return state

        val decision = policeAgent.decideMove(
            policePos = state.policePos,
            thiefPos = state.thiefPos,
            goalPos = state.goalPos,
            traps = state.traps
        )



        return when (decision) {
            is PoliceDecision.Shoot -> state.copy(
                status = GameStatus.LOSE_SHOT,
                isShooting = true,
                lastShootFrom = decision.from,
                lastShootTo = decision.target,
                currentTurn = Turn.THIEF
            )
            is PoliceDecision.Move -> {
                val caught = decision.to == state.thiefPos
                state.copy(
                    policePos = decision.to,
                    currentTurn = Turn.THIEF,
                    status = if (caught) GameStatus.LOSE_CAUGHT else GameStatus.PLAYING,
                    isShooting = false,
                    lastShootFrom = null,
                    lastShootTo = null
                )
            }
        }


    }



    fun isAdjacentMove(from: Position, to: Position): Boolean {
        val dr = Math.abs(from.row - to.row)
        val dc = Math.abs(from.col - to.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }

    private fun isAdjacentToTrap(pos: Position, traps: Set<Position>): Boolean {
        return listOf(
            Position(pos.row - 1, pos.col),
            Position(pos.row + 1, pos.col),
            Position(pos.row, pos.col - 1),
            Position(pos.row, pos.col + 1)
        ).any { it in traps }
    }

    private fun generatePoliceSpawn(thief: Position, goal: Position): Position {
        val valid = (1..5).flatMap { r -> (1..5).map { c -> Position(r, c) } }
            .filter { it != thief && it != goal }
        return valid.random()
    }


    private fun generateTraps(thief: Position, goal: Position, police: Position): Set<Position> {
        val valid = (1..5).flatMap { r -> (1..5).map { c -> Position(r, c) } }
            .filter { it != thief && it != goal && it != police }
        return valid.shuffled().take(3).toHashSet()
    }
}
