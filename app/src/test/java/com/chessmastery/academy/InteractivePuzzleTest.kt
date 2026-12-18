package com.chessmastery.academy

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractivePuzzleTest {
    @Test
    fun everyPuzzleHasValidPromptAnswerAndExplanation() {
        val failures = mutableListOf<String>()
        trainingPuzzles.forEachIndexed { index, puzzle ->
            if (puzzle.theme.isBlank()) failures += "Puzzle ${index + 1}: missing theme"
            if (puzzle.question.isBlank()) failures += "Puzzle ${index + 1}: missing question"
            if (puzzle.explanation.isBlank()) failures += "Puzzle ${index + 1}: missing explanation"
            if (puzzle.fen == null && puzzle.options.size < 2) failures += "Puzzle ${index + 1}: multiple-choice puzzle needs at least two answer choices"
            if (puzzle.fen == null && puzzle.answer !in puzzle.options.indices) failures += "Puzzle ${index + 1}: answer index is outside the choices"
            if ((puzzle.fen == null) != (puzzle.expectedMove == null)) failures += "Puzzle ${index + 1}: FEN and expected move must be supplied together"
            if (puzzle.requiresMate && puzzle.expectedMove == null) failures += "Puzzle ${index + 1}: mate puzzle has no expected move"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun everyBoardPuzzleStartsFromAValidPositionAndItsSolutionIsLegal() {
        val failures = mutableListOf<String>()
        trainingPuzzles.filter { it.fen != null && it.expectedMove != null }.forEach { puzzle ->
            val board = Board()
            val loaded = runCatching { board.loadFromFen(puzzle.fen) }.isSuccess
            if (!loaded) failures += "${puzzle.theme}: FEN could not be loaded"
            else if (board.legalMoves().none { it.toString() == puzzle.expectedMove }) failures += "${puzzle.theme}: expected solution ${puzzle.expectedMove} is not legal"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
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
                if (puzzle.requiresMate && !(board.isKingAttacked() && board.legalMoves().isEmpty())) {
                    failures += "${puzzle.theme}: solution does not produce checkmate"
                }
                if (puzzle.theme == "KNIGHT FORK") {
                    val queenRemainsOnForkSquare = board.getPiece(Square.F7) == Piece.BLACK_QUEEN
                    if (!board.isKingAttacked() || !queenRemainsOnForkSquare) {
                        failures += "KNIGHT FORK: move must check the king and leave the queen attacked"
                    }
                }
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
