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
    fun everyLessonHasCompleteUniqueStudyMetadataAndAPlayableLine() {
        val failures = mutableListOf<String>()
        if (academyLessons.map { it.title }.distinct().size != academyLessons.size) failures += "Lesson titles must be unique"
        academyLessons.forEach { lesson ->
            if (lesson.title.isBlank()) failures += "A lesson has no title"
            if (lesson.opening.isBlank()) failures += "${lesson.title}: missing repertoire category"
            if (lesson.objective.isBlank()) failures += "${lesson.title}: missing objective"
            if (lesson.moves.isBlank()) failures += "${lesson.title}: missing human-readable model line"
            if (lesson.uciMoves.isEmpty()) failures += "${lesson.title}: missing interactive move sequence"
            if (lesson.uciMoves.any { it.length !in 4..5 }) failures += "${lesson.title}: malformed UCI move entry"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun everyOpeningLessonExplainsAllThreeGamePhases() {        academyLessons.forEach { lesson ->
            assertTrue("${lesson.title} is missing opening guidance", lesson.keyIdeas.any { it.startsWith("OPENING:") })
            assertTrue("${lesson.title} is missing middlegame guidance", lesson.keyIdeas.any { it.startsWith("MIDDLEGAME:") })
            assertTrue("${lesson.title} is missing endgame guidance", lesson.keyIdeas.any { it.startsWith("ENDGAME:") })
        }
    }
}
