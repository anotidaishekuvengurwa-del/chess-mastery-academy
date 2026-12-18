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
        matches.groupBy { it.round }.values.forEach { round ->
            val participants = round.flatMap { listOf(it.whiteId, it.blackId) }
            assertEquals(participants.size, participants.distinct().size)
            assertEquals(4, participants.size)
        }
        (fourPlayers + TournamentPlayer("e", "Elm")).forEach { player ->
            assertEquals(4, matches.count { it.whiteId == player.id || it.blackId == player.id })
        }
        val table = TournamentManager.standings(fourPlayers + TournamentPlayer("e", "Elm"), matches)
        assertTrue(table.all { it.byes == 1 && it.points == 1 })
    }


    @Test
    fun fixtureResultIsRecordedAgainstExactOpponentAndCanBeSerialized() {
        val schedule = TournamentManager.createRoundRobin(fourPlayers)
        val fixture = schedule.first()
        val recorded = TournamentManager.recordFixtureResult(schedule, fixture.round, fixture.whiteId, fixture.blackId, "BLACK_WIN")
        val restored = TournamentManager.restoreResults(TournamentManager.createRoundRobin(fourPlayers), TournamentManager.serializeResults(recorded))
        assertEquals("BLACK_WIN", restored.first { it.round == fixture.round && it.whiteId == fixture.whiteId && it.blackId == fixture.blackId }.result)
        assertEquals(0, TournamentManager.standings(fourPlayers, restored).first { it.playerId == fixture.whiteId }.points)
        assertEquals(3, TournamentManager.standings(fourPlayers, restored).first { it.playerId == fixture.blackId }.points)
    }

    @Test
    fun restoreResultsIgnoresUnknownAndDuplicateRows() {
        val schedule = TournamentManager.createRoundRobin(fourPlayers)
        val fixture = schedule.first()
        val row = "${fixture.round},${fixture.whiteId},${fixture.blackId},DRAW"
        val restored = TournamentManager.restoreResults(schedule, row + ";" + row + ";99,x,y,WHITE_WIN;broken")
        assertEquals(1, restored.count { it.result != null })
        assertEquals("DRAW", restored.first { it.round == fixture.round && it.whiteId == fixture.whiteId }.result)
    }


 
    @Test
    fun oddFieldsOfThreeFiveAndSevenGiveEveryPlayerExactlyOneBye() {
        listOf(3, 5, 7).forEach { count ->
            val players = (1..count).map { TournamentPlayer("p$it", "Player $it") }
            val schedule = TournamentManager.createRoundRobin(players)
            assertEquals(count * (count - 1) / 2, schedule.size)
            assertEquals(count, schedule.map { it.round }.distinct().size)
            schedule.groupBy { it.round }.values.forEach { round ->
                assertEquals(count - 1, round.flatMap { listOf(it.whiteId, it.blackId) }.distinct().size)
            }
            val standings = TournamentManager.standings(players, schedule)
            assertTrue(standings.all { it.byes == 1 && it.points == 1 })
        }
    }
    @Test
    fun activeFixtureValidationOnlyReturnsAnUnfinishedExactFixture() {
        val schedule = TournamentManager.createRoundRobin(fourPlayers)
        val fixture = schedule.first()
        val key = TournamentManager.activeFixtureKey(fixture)
        assertEquals(fixture, TournamentManager.findActiveFixture(schedule, key))
        assertEquals(null, TournamentManager.findActiveFixture(schedule, "broken"))
        assertEquals(null, TournamentManager.findActiveFixture(schedule, "99,a,b"))
        val completed = TournamentManager.recordFixtureResult(schedule, fixture.round, fixture.whiteId, fixture.blackId, "DRAW")
        assertEquals(null, TournamentManager.findActiveFixture(completed, key))
    }
    @Test
    fun byePointsDoNotCountAsPlayedGames() {
        val players = fourPlayers + TournamentPlayer("e", "Elm")
        val schedule = TournamentManager.createRoundRobin(players)
        val table = TournamentManager.standings(players, schedule)
        assertTrue(table.all { it.played == 0 })
        assertTrue(table.all { it.byes == 1 && it.points == 1 })
    }

    @Test
    fun exactFixtureRecordingRejectsWrongOpponentAndSecondResult() {
        val schedule = TournamentManager.createRoundRobin(fourPlayers)
        val fixture = schedule.first()
        val recorded = TournamentManager.recordFixtureResult(
            schedule, fixture.round, fixture.whiteId, fixture.blackId, "DRAW"
        )
        val wrongOpponent = runCatching {
            TournamentManager.recordFixtureResult(
                schedule, fixture.round, fixture.whiteId, "not-the-opponent", "DRAW"
            )
        }
        val duplicate = runCatching {
            TournamentManager.recordFixtureResult(
                recorded, fixture.round, fixture.whiteId, fixture.blackId, "WHITE_WIN"
            )
        }
        assertTrue(wrongOpponent.isFailure)
        assertTrue(duplicate.isFailure)
    }

    @Test
    fun resultsProduceThreeOneAndZeroPointStandings() {
        var matches = TournamentManager.createRoundRobin(fourPlayers)
        val firstRound = matches.filter { it.round == 1 }
        val decisive = firstRound[0]
        val drawn = firstRound[1]

        matches = TournamentManager.recordResult(matches, 1, decisive.whiteId, "WHITE_WIN")
        matches = TournamentManager.recordResult(matches, 1, drawn.whiteId, "DRAW")

        val table = TournamentManager.standings(fourPlayers, matches)
        assertEquals(3, table.first { it.playerId == decisive.whiteId }.points)
        assertEquals(0, table.first { it.playerId == decisive.blackId }.points)
        assertEquals(1, table.first { it.playerId == drawn.whiteId }.points)
        assertEquals(1, table.first { it.playerId == drawn.blackId }.points)
        assertTrue(table.all { it.played <= 1 })
    }
    @Test
    fun completeRoundRobinLifecycleRecordsEveryFixtureAndFinishesWithConsistentStandings() {
        val players = fourPlayers
        var matches = TournamentManager.createRoundRobin(players)
        val scheduledFixtures = matches.size

        matches.toList().forEach { fixture ->
            matches = TournamentManager.recordFixtureResult(
                matches, fixture.round, fixture.whiteId, fixture.blackId, "DRAW"
            )
        }

        assertEquals(scheduledFixtures, matches.count { it.result != null })
        assertTrue(matches.all { it.result == "DRAW" })
        val standings = TournamentManager.standings(players, matches)
        assertTrue(standings.all { it.played == players.size - 1 })
        assertTrue(standings.all { it.draws == players.size - 1 })
        assertTrue(standings.all { it.wins == 0 && it.losses == 0 })
        assertTrue(standings.all { it.points == players.size - 1 })
    }
}