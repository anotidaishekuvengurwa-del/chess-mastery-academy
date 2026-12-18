package com.chessmastery.academy

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessRulesTest {
    @Test
    fun standardPositionHasTwentyLegalMoves() {
        val board = Board()
        assertEquals(20, board.legalMoves().size)
    }

    @Test
    fun e4IsLegalAndChangesSideToMove() {
        val board = Board()
        val e4 = board.legalMoves().firstOrNull { it.toString() == "e2e4" }
        assertTrue("e2e4 should be legal", e4 != null)
        assertTrue(board.doMove(e4!!, true))
        assertEquals("BLACK", board.getSideToMove().toString())
    }

    @Test
    fun mateInOnePuzzleSolutionIsActuallyCheckmate() {
        val board = Board()
        board.loadFromFen("7k/8/5KQ1/8/8/8/8/8 w - - 0 1")
        val mate = board.legalMoves().firstOrNull { it.toString() == "g6g7" }
        assertTrue("Qg7 must be legal", mate != null)
        assertTrue(board.doMove(mate!!, true))
        assertTrue("Qg7 must deliver checkmate", board.isMated())
    }

    @Test
    fun openingPositionCanBeRestoredFromFen() {
        val original = Board()
        val restored = Board()
        restored.loadFromFen(original.getFen())
        assertEquals(original.getFen(), restored.getFen())
    }

    @Test
    fun castlingPositionExposesLegalKingSideCastle() {
        val board = Board()
        board.loadFromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertTrue(board.legalMoves().any { it.toString() == "e1g1" })
    }

    @Test
    fun promotionPositionOffersPromotionMoves() {
        val board = Board()
        board.loadFromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        assertTrue(board.legalMoves().any { it.toString().startsWith("a7a8") })
    }

    @Test
    fun boardOrientationMapsEverySquareExactlyOnce() {
        val whiteView = (0..7).flatMap { row -> (0..7).map { col -> displaySquare(row, col, false) } }
        val blackView = (0..7).flatMap { row -> (0..7).map { col -> displaySquare(row, col, true) } }
        assertEquals(64, whiteView.toSet().size)
        assertEquals(64, blackView.toSet().size)
        assertEquals("a8", displaySquare(0, 0, false))
        assertEquals("h1", displaySquare(7, 7, false))
        assertEquals("h1", displaySquare(0, 0, true))
        assertEquals("a8", displaySquare(7, 7, true))
    }
}
