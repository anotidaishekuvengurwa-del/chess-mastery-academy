package com.chessmastery.academy

data class TournamentPlayer(val id: String, val name: String)

data class TournamentMatch(
    val round: Int,
    val whiteId: String,
    val blackId: String,
    val result: String? = null
)

data class TournamentStanding(
    val playerId: String,
    val name: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val points: Int
)

/**
 * Deterministic single round-robin scheduler and standings calculator.
 * Results are recorded as WHITE_WIN, BLACK_WIN or DRAW.
 */
object TournamentManager {
    fun createRoundRobin(players: List<TournamentPlayer>): List<TournamentMatch> {
        require(players.size >= 2) { "A tournament needs at least two players." }
        require(players.map { it.id }.distinct().size == players.size) { "Player IDs must be unique." }
        val slots = players.toMutableList<TournamentPlayer?>()
        if (slots.size % 2 != 0) slots.add(null)
        val fixed = slots.first()
        val rotating = slots.drop(1).toMutableList()
        val rounds = slots.size - 1
        val matches = mutableListOf<TournamentMatch>()
        repeat(rounds) { roundIndex ->
            val current = listOf(fixed) + rotating
            for (i in 0 until current.size / 2) {
                val first = current[i]
                val second = current[current.lastIndex - i]
                if (first != null && second != null) {
                    val white = if ((roundIndex + i) % 2 == 0) first else second
                    val black = if (white === first) second else first
                    matches += TournamentMatch(roundIndex + 1, white.id, black.id)
                }
            }
            if (rotating.isNotEmpty()) {
                val last = rotating.removeAt(rotating.lastIndex)
                rotating.add(0, last)
            }
        }
        return matches
    }

    fun recordResult(
        matches: List<TournamentMatch>,
        round: Int,
        whiteId: String,
        result: String
    ): List<TournamentMatch> {
        require(result in setOf("WHITE_WIN", "BLACK_WIN", "DRAW")) { "Unsupported result." }
        val index = matches.indexOfFirst { it.round == round && it.whiteId == whiteId }
        require(index >= 0) { "Match not found." }
        require(matches[index].result == null) { "This match already has a result." }
        return matches.toMutableList().also { it[index] = it[index].copy(result = result) }
    }

    fun standings(players: List<TournamentPlayer>, matches: List<TournamentMatch>): List<TournamentStanding> {
        return players.map { player ->
            val games = matches.filter { it.result != null && (it.whiteId == player.id || it.blackId == player.id) }
            val wins = games.count {
                (it.whiteId == player.id && it.result == "WHITE_WIN") ||
                    (it.blackId == player.id && it.result == "BLACK_WIN")
            }
            val draws = games.count { it.result == "DRAW" }
            val losses = games.size - wins - draws
            TournamentStanding(player.id, player.name, games.size, wins, draws, losses, wins * 3 + draws)
        }.sortedWith(compareByDescending<TournamentStanding> { it.points }
            .thenByDescending { it.wins }
            .thenBy { it.name.lowercase() })
    }
}
