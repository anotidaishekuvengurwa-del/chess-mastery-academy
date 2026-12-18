package com.chessmastery.academy

import com.github.bhlangonijr.chesslib.Board
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractivePuzzleTest {
    @Test
    fun everyBoardPuzzleHasALegalSolutionAndCorrectTacticalOutcome() {
        val failures = mutableListOf<String>()
        trainingPuzzles.filter { it.fen != null && it.expectedMove != null }.forEach { puzzle ->
            val board = Board()
            runCatching { board.loadFromFen(puzzle.fen) }.onFailure {
                failures += "${puzzle.theme}: invalid FEN: ${it.message}"
            }
            val move = board.legalMoves().firstOrNull { it.toString() == puzzle.expectedMove }
            if (move == null) {
                failures += "${puzzle.theme}: expected move ${puzzle.expectedMove} is illegal"
            } else {
                board.doMove(move, true)
                if (puzzle.requiresMate && !board.isMated()) {
                    failures += "${puzzle.theme}: solution does not produce checkmate"
                }
                if (puzzle.theme == "KNIGHT FORK") {
                    val queenStillAttacked = board.legalMoves().any { it.toString().startsWith("b5") }
                    if (!board.isKingAttacked() || !queenStillAttacked) {
                        failures += "KNIGHT FORK: move must check the king and leave the queen attacked"
                    }
                }
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
