package com.example.data

import kotlin.math.roundToInt

/** Free Fire placement points + 1 point per kill, plus transparent Bronze/Silver/Gold & 1-5 star rating system. */
object Scoring {
    private val PLACEMENT_POINTS = intArrayOf(12, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0)

    const val FORMULA_EXPLANATION =
        "Points = Placement Pts (1st: 12, 2nd: 9, 3rd: 8, ..., 10th: 1) + 1 Pt/Kill.\n" +
            "Performance Score = Total Points + (Booyah Wins × 5).\n" +
            "Tiers: GOLD (100+ pts, or 3+ matches with ≥18.0 avg pts) · " +
            "SILVER (40+ pts, or ≥10.0 avg pts) · BRONZE (starting/under 40 pts).\n" +
            "Star Rating (1.0–5.0★): 1.0★ for 0 matches; otherwise clamp(1.0 + (Avg Pts / 6.0) + (Wins × 0.25), 1.0, 5.0)."

    fun placementPoints(placement: Int): Int {
        val index = placement - 1
        return if (index in PLACEMENT_POINTS.indices) PLACEMENT_POINTS[index] else 0
    }

    fun totalPoints(placement: Int, kills: Int): Int {
        return placementPoints(placement) + kills
    }

    @Suppress("UNUSED_PARAMETER")
    fun computePlayerStats(
        playerId: String,
        results: List<ResultRow>,
        leaderboardEntry: LeaderboardRow? = null
    ): PlayerPerformanceStats {
        val playerResults = results.filter { it.playerId == playerId && it.isVerified }
        val matchesPlayed = playerResults.size
        val wins = playerResults.count { it.placement == 1 }

        val totalKills = playerResults.sumOf { it.kills ?: 0 }
        val placementPts = playerResults.sumOf {
            it.placementPoints ?: it.placement?.let(::placementPoints) ?: 0
        }
        val totalPts = playerResults.sumOf {
            it.totalPoints ?: totalPoints(it.placement ?: 99, it.kills ?: 0)
        }

        val avgPoints = if (matchesPlayed > 0) totalPts.toDouble() / matchesPlayed else 0.0
        val performanceScore = totalPts + (wins * 5)

        val tier = when {
            matchesPlayed >= 1 && (totalPts >= 100 || (matchesPlayed >= 3 && avgPoints >= 18.0)) -> PerformanceTier.GOLD
            matchesPlayed >= 1 && (totalPts >= 40 || avgPoints >= 10.0) -> PerformanceTier.SILVER
            else -> PerformanceTier.BRONZE
        }

        val rawRating = if (matchesPlayed == 0) {
            1.0
        } else {
            (1.0 + (avgPoints / 6.0) + (wins * 0.25)).coerceIn(1.0, 5.0)
        }
        val starRating = (rawRating * 10.0).roundToInt() / 10.0

        val statusLabel = when {
            matchesPlayed == 0 -> "Verified Recruit"
            tier == PerformanceTier.GOLD && starRating >= 4.2 -> "Elite Champion"
            tier == PerformanceTier.GOLD -> "Gold Vanguard"
            tier == PerformanceTier.SILVER -> "Pro Contender"
            else -> "Active Competitor"
        }

        return PlayerPerformanceStats(
            playerId = playerId,
            matchesPlayed = matchesPlayed,
            wins = wins,
            totalKills = totalKills,
            placementPoints = placementPts,
            totalPoints = totalPts,
            performanceScore = performanceScore,
            starRating = starRating,
            tier = tier,
            statusLabel = statusLabel
        )
    }

    @Suppress("UNUSED_PARAMETER")
    fun buildTopPlayers(
        profiles: List<ProfileRow>,
        leaderboard: List<LeaderboardRow>,
        results: List<ResultRow>,
        teams: List<TeamRow>,
        teamMembers: List<TeamMemberRow>,
        limit: Int = 10
    ): List<RankedPlayerEntry> {
        val verifiedResults = results.filter { it.isVerified }
        val profileMap = profiles.associateBy { it.id }
        val teamMap = teams.associateBy { it.id }
        val memberTeamMap = teamMembers.associateBy({ it.playerId }, { it.teamId })

        val playerIds = linkedSetOf<String>().apply {
            verifiedResults.mapNotNullTo(this) { it.playerId }
            profiles.mapTo(this) { it.id }
        }

        val entries = playerIds.mapNotNull { pid ->
            profileMap[pid]?.let { prof ->
                val stats = computePlayerStats(pid, verifiedResults)
                val team = memberTeamMap[pid]?.let { teamMap[it] }
                Triple(prof, team, stats)
            }
        }.sortedWith(
            compareByDescending<Triple<ProfileRow, TeamRow?, PlayerPerformanceStats>> { it.third.totalPoints }
                .thenByDescending { it.third.totalKills }
                .thenByDescending { it.third.wins }
                .thenBy { it.first.ign ?: it.first.username ?: "" }
        )

        return entries.take(limit).mapIndexed { index, (profile, team, stats) ->
            RankedPlayerEntry(
                rank = index + 1,
                profile = profile,
                team = team,
                stats = stats
            )
        }
    }
}
