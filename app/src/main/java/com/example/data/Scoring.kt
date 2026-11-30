package com.example.data

/** Free Fire style placement points + 1 point per kill. */
object Scoring {
    private val PLACEMENT_POINTS = intArrayOf(12, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0)

    fun placementPoints(placement: Int): Int {
        val index = placement - 1
        return if (index in PLACEMENT_POINTS.indices) PLACEMENT_POINTS[index] else 0
    }

    fun totalPoints(placement: Int, kills: Int): Int {
        return placementPoints(placement) + kills
    }

    fun buildLeaderboard(results: List<MatchResult>): List<LeaderboardRow> {
        val map = linkedMapOf<String, LeaderboardRow>()
        for (r in results) {
            val existing = map[r.teamId] ?: LeaderboardRow(
                teamId = r.teamId,
                points = 0,
                kills = 0,
                wins = 0,
                matches = 0
            )
            map[r.teamId] = existing.copy(
                points = existing.points + totalPoints(r.placement, r.kills),
                kills = existing.kills + r.kills,
                wins = existing.wins + if (r.placement == 1) 1 else 0,
                matches = existing.matches + 1
            )
        }
        return map.values.sortedWith(
            compareByDescending<LeaderboardRow> { it.points }
                .thenByDescending { it.kills }
        )
    }
}
