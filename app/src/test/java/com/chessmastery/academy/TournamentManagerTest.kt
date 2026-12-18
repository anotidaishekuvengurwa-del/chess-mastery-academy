package com.chessmastery.academy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentManagerTest {
    private val fourPlayers = listOf(
        TournamentPlayer("a", "Aster"),
        TournamentPlayer("b", "Bishop"),
        TournamentPlayer("c", "Cedar"),
        TournamentPlayer("d", "Dawn")
    )

    @Test
    fun roundRobinPairsEveryPlayerExactlyOncePerRound() {
        val matches = TournamentManager.createRoundRobin(fourPlayers)
        assertEquals(6, matches.size)
        assertEquals(3, matches.map { it.round }.distinct().size)
        val pairings = matches.map { setOf(it.whiteId, it.blackId) }
        assertEquals(6, pairings.distinct().size)
        matches.groupBy { it.round }.values.forEach { round ->
            val participants = round.flatMap { listOf(it.whiteId, it.blackId) }
            assertEquals(participants.size, participants.distinct().size)
        }
    }

    @Test
    fun oddNumberOfPlayersCreatesFairScheduleWithoutDuplicatePairings() {
        val players = fourPlayers + TournamentPlayer("e", "Elm")
        val matches = TournamentManager.createRoundRobin(players)
        assertEquals(10, matches.size)
        assertEquals(5, matches.map { it.round }.distinct().size)
        assertEquals(10, matches.map { setOf(it.whiteId, it.blackId) }.distinct().size)
    }

    @Test
    fun resultsProduceThreeOneAndZeroPointStandings() {
        var matches = TournamentManager.createRoundRobin(fourPlayers)
        val firstRound = matches.filter { it.round == 1 }
        matches = TournamentManager.recordResult(matches, 1, firstRound[0].whiteId, "WHITE_WIN")
        matches = TournamentManager.recordResult(matches, 1, firstRound[1].whiteId, "DRAW")
        val table = TournamentManager.standings(fourPlayers, matches)
        assertEquals(3, table.first { it.playerId == firstRound[0].whiteId }.points)
        assertEquals(1, table.first { it.playerId == firstRound[1].whiteId }.points)
        assertEquals(0, table.first { it.playerId == firstRound[1].blackId }.points)
        assertTrue(table.all { it.played <= 1 })
    }
}
