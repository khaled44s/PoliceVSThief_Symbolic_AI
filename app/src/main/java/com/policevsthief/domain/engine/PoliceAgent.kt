package com.policevsthief.domain.engine

import com.policevsthief.domain.model.Position

class PoliceAgent {

    fun decideMove(
        policePos: Position,
        thiefPos: Position,
        goalPos: Position,
        traps: Set<Position>
    ): PoliceDecision {

        if (policePos.isDiagonalTo(thiefPos)) {
            return PoliceDecision.Shoot(from = policePos, target = thiefPos)
        }

        val candidates = getValidMoves(policePos, traps)

        if (candidates.isEmpty()) {
            return PoliceDecision.Move(policePos)
        }

        val captureMove = candidates.firstOrNull { it == thiefPos }
        if (captureMove != null) {
            return PoliceDecision.Move(captureMove)
        }

        val blockMove = findBlockMove(candidates, thiefPos, goalPos)
        if (blockMove != null) {
            return PoliceDecision.Move(blockMove)
        }

        val chaseMove = candidates.minByOrNull { it.distanceTo(thiefPos) }!!
        return PoliceDecision.Move(chaseMove)
    }

    private fun getValidMoves(pos: Position, traps: Set<Position>): List<Position> {
        val directions = listOf(
            Position(pos.row - 1, pos.col),
            Position(pos.row + 1, pos.col),
            Position(pos.row, pos.col - 1),
            Position(pos.row, pos.col + 1)
        )
        val valid = directions.filter { it.isValid() }
        val nonTrap = valid.filter { it !in traps }
        return nonTrap.ifEmpty { valid }
    }

    private fun findBlockMove(
        candidates: List<Position>,
        thiefPos: Position,
        goalPos: Position
    ): Position? {
        val pathCells = mutableSetOf<Position>()
        var r = thiefPos.row
        var c = thiefPos.col
        val dr = if (goalPos.row > r) 1 else if (goalPos.row < r) -1 else 0
        val dc = if (goalPos.col > c) 1 else if (goalPos.col < c) -1 else 0

        while (c != goalPos.col) {
            c += dc
            pathCells.add(Position(r, c))
        }
        while (r != goalPos.row) {
            r += dr
            pathCells.add(Position(r, c))
        }

        return candidates
            .filter { it in pathCells }
            .minByOrNull { it.distanceTo(thiefPos) }
    }
}

sealed class PoliceDecision {
    data class Move(val to: Position) : PoliceDecision()
    data class Shoot(val from: Position, val target: Position) : PoliceDecision()
}
