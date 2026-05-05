package com.policevsthief.domain.model


data class Position(val row: Int, val col: Int) {

    fun distanceTo(other: Position): Int =
        Math.abs(row - other.row) + Math.abs(col - other.col)



    fun isValid(): Boolean = row in 1..5 && col in 1..5

    fun isDiagonalTo(other: Position): Boolean =
        Math.abs(row - other.row) == Math.abs(col - other.col) &&
                row != other.row


    companion object {
        val THIEF_START = Position(1, 1)
        val GOAL = Position(5, 5)
    }


}
