package com.chessmastery.academy

import com.github.bhlangonijr.chesslib.Board
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningRepertoireTest {
    @Test
    fun everyPublishedModelLineContainsOnlyLegalMoves() {
        val failures = mutableListOf<String>()
        academyLessons.forEach { lesson ->
            val board = Board()
            lesson.uciMoves.forEachIndexed { ply, uci ->
                val move = board.legalMoves().firstOrNull { it.toString() == uci }
                if (move == null) {
                    failures += "${lesson.title}: illegal move ${uci} at ply ${ply + 1} from ${board.getFen()}"
                } else {
                    board.doMove(move, true)
                }
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun everyOpeningLessonExplainsAllThreeGamePhases() {
        academyLessons.forEach { lesson ->
            assertTrue("${lesson.title} is missing opening guidance", lesson.keyIdeas.any { it.startsWith("OPENING:") })
            assertTrue("${lesson.title} is missing middlegame guidance", lesson.keyIdeas.any { it.startsWith("MIDDLEGAME:") })
            assertTrue("${lesson.title} is missing endgame guidance", lesson.keyIdeas.any { it.startsWith("ENDGAME:") })
        }
    }
}
