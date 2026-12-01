package com.example

import com.example.data.Formatters
import com.example.data.LeaderboardRow
import com.example.data.PerformanceTier
import com.example.data.ProfileRow
import com.example.data.ResultRow
import com.example.data.Scoring
import com.example.data.TeamMemberRow
import com.example.data.TeamRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringAndStoreTest {

    @Test
    fun booyahWith10KillsEquals22Points() {
        assertEquals(22, Scoring.totalPoints(placement = 1, kills = 10))
    }

    @Test
    fun placementPointsFollowFreeFireScale() {
        assertEquals(12, Scoring.placementPoints(1))
        assertEquals(9, Scoring.placementPoints(2))
        assertEquals(1, Scoring.placementPoints(10))
        assertEquals(0, Scoring.placementPoints(12))
    }

    @Test
    fun srmPlayerIdIsDerivedDeterministicallyFromUuid() {
        val id = Formatters.deriveSrmPlayerId("9a7b3c1d-1234-5678-90ab-cdef12345678")
        assertEquals("SRM-9A7B3C1D", id)
    }

    @Test
    fun uidAndMobileValidationWorks() {
        assertTrue(Formatters.isValidFreeFireUid("912345678"))
        assertFalse(Formatters.isValidFreeFireUid("12345"))
        assertTrue(Formatters.isValidMobile("+919876543210"))
        assertFalse(Formatters.isValidMobile("12345"))
    }

    @Test
    fun computePlayerStatsAssignsGoldTierAndHighStarRating() {
        val results = listOf(
            ResultRow(id = "r1", matchId = "m1", playerId = "p1", kills = 10, placement = 1, placementPoints = 12, totalPoints = 22),
            ResultRow(id = "r2", matchId = "m2", playerId = "p1", kills = 8, placement = 1, placementPoints = 12, totalPoints = 20),
            ResultRow(id = "r3", matchId = "m3", playerId = "p1", kills = 9, placement = 2, placementPoints = 9, totalPoints = 18)
        )
        val stats = Scoring.computePlayerStats("p1", results)
        assertEquals(3, stats.matchesPlayed)
        assertEquals(2, stats.wins)
        assertEquals(27, stats.totalKills)
        assertEquals(60, stats.totalPoints)
        assertEquals(PerformanceTier.GOLD, stats.tier)
        assertEquals(4.8, stats.starRating, 0.01)
    }

    @Test
    fun topPlayersRanksByTotalPointsThenKillsAndIncludesTeam() {
        val profiles = listOf(
            ProfileRow(id = "p1", username = "alpha", ign = "SRM•ALPHA"),
            ProfileRow(id = "p2", username = "bravo", ign = "SRM•BRAVO")
        )
        val results = listOf(
            ResultRow(id = "r1", matchId = "m1", playerId = "p1", kills = 5, placement = 2, placementPoints = 9, totalPoints = 14),
            ResultRow(id = "r2", matchId = "m1", playerId = "p2", kills = 6, placement = 1, placementPoints = 12, totalPoints = 18)
        )
        val teams = listOf(TeamRow(id = "t1", name = "Crimson Five", tag = "CRM"))
        val members = listOf(TeamMemberRow(teamId = "t1", playerId = "p2", memberRole = "captain"))

        val ranked = Scoring.buildTopPlayers(
            profiles = profiles,
            leaderboard = emptyList<LeaderboardRow>(),
            results = results,
            teams = teams,
            teamMembers = members,
            limit = 10
        )

        assertEquals(2, ranked.size)
        assertEquals("p2", ranked[0].profile.id)
        assertEquals(1, ranked[0].rank)
        assertEquals("Crimson Five", ranked[0].team?.name)
        assertEquals("p1", ranked[1].profile.id)
    }

    @Test
    fun computePlayerStatsIgnoresUnverifiedLeaderboardFallback() {
        val unverifiedResults = listOf(
            ResultRow(
                id = "r_pend",
                matchId = "m1",
                playerId = "p1",
                kills = 20,
                placement = 1,
                placementPoints = 12,
                totalPoints = 32,
                verificationStatus = "pending"
            )
        )
        val staleLeaderboard = LeaderboardRow(
            playerId = "p1",
            ign = "SRM•ALPHA",
            username = "alpha",
            totalKills = 99,
            placementPoints = 60,
            totalPoints = 159
        )

        val stats = Scoring.computePlayerStats("p1", unverifiedResults, staleLeaderboard)
        assertEquals(0, stats.matchesPlayed)
        assertEquals(0, stats.totalKills)
        assertEquals(0, stats.placementPoints)
        assertEquals(0, stats.totalPoints)
        assertEquals(PerformanceTier.BRONZE, stats.tier)
        assertEquals(1.0, stats.starRating, 0.001)
    }

    @Test
    fun buildTopPlayersIgnoresUnverifiedLeaderboardRows() {
        val profiles = listOf(
            ProfileRow(id = "p1", username = "alpha", ign = "SRM•ALPHA")
        )
        val leaderboard = listOf(
            LeaderboardRow(
                playerId = "p1",
                ign = "SRM•ALPHA",
                username = "alpha",
                totalKills = 50,
                placementPoints = 40,
                totalPoints = 90
            ),
            LeaderboardRow(
                playerId = "phantom",
                ign = "PHANTOM",
                username = "phantom",
                totalKills = 99,
                placementPoints = 99,
                totalPoints = 198
            )
        )

        val ranked = Scoring.buildTopPlayers(
            profiles = profiles,
            leaderboard = leaderboard,
            results = emptyList(),
            teams = emptyList(),
            teamMembers = emptyList()
        )

        assertEquals(1, ranked.size)
        assertEquals("p1", ranked[0].profile.id)
        assertEquals(0, ranked[0].stats.totalPoints)
        assertEquals(0, ranked[0].stats.totalKills)
        assertFalse(ranked.any { it.profile.id == "phantom" })
    }
}
