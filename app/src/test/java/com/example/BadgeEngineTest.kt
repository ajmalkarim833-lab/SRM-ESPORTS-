package com.example

import com.example.data.BadgeEngine
import com.example.data.BadgeType
import com.example.data.MatchRow
import com.example.data.PlayerBadgeRow
import com.example.data.ProfileRow
import com.example.data.ResultRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeEngineTest {

    private val profiles = listOf(
        ProfileRow(id = "p1", username = "alpha", ign = "SRM•ALPHA"),
        ProfileRow(id = "p2", username = "bravo", ign = "SRM•BRAVO")
    )

    private val matches = listOf(
        MatchRow(id = "m_oct1", tournamentId = "t1", matchName = "Oct Match 1", scheduledAt = "2026-10-10T18:00:00Z"),
        MatchRow(id = "m_oct2", tournamentId = "t1", matchName = "Oct Match 2", scheduledAt = "2026-10-15T18:00:00Z"),
        MatchRow(id = "m_oct3", tournamentId = "t1", matchName = "Oct Match 3", scheduledAt = "2026-10-20T18:00:00Z"),
        MatchRow(id = "m_nov1", tournamentId = "t2", matchName = "Nov Match 1", scheduledAt = "2026-11-05T18:00:00Z")
    )

    @Test
    fun proQualificationAndMonthlyChampionSurviveMonthlyReset() {
        val results = listOf(
            // p1 dominates October (3 matches, 65 pts, 29 kills, 2 wins -> qualifies PRO + Oct #1)
            ResultRow(id = "r1", matchId = "m_oct1", playerId = "p1", kills = 12, placement = 1, placementPoints = 12, totalPoints = 24),
            ResultRow(id = "r2", matchId = "m_oct2", playerId = "p1", kills = 10, placement = 1, placementPoints = 12, totalPoints = 22),
            ResultRow(id = "r3", matchId = "m_oct3", playerId = "p1", kills = 7, placement = 1, placementPoints = 12, totalPoints = 19),
            // p2 beats p1 in November
            ResultRow(id = "r4", matchId = "m_nov1", playerId = "p2", kills = 11, placement = 1, placementPoints = 12, totalPoints = 23),
            ResultRow(id = "r5", matchId = "m_nov1", playerId = "p1", kills = 2, placement = 5, placementPoints = 6, totalPoints = 8)
        )

        val candidates = BadgeEngine.evaluateAutomaticCandidates(
            profiles = profiles,
            results = results,
            matches = matches,
            teams = emptyList(),
            teamMembers = emptyList(),
            rules = BadgeEngine.DEFAULT_RULES,
            currentMonth = "2026-11"
        )

        // p1 earns PRO and MONTHLY_CHAMPION for 2026-10
        assertTrue(candidates.any { it.playerId == "p1" && it.badgeType == BadgeType.PRO })
        assertTrue(
            candidates.any {
                it.playerId == "p1" && it.badgeType == BadgeType.MONTHLY_CHAMPION && it.periodKey == "month:2026-10"
            }
        )

        // Monthly reset: November rankings rank p2 #1 cleanly without October points bleeding in
        val novStandings = BadgeEngine.computeMonthlyRankings(
            monthKey = "2026-11",
            profiles = profiles,
            results = results,
            matches = matches,
            teams = emptyList(),
            teamMembers = emptyList()
        )
        assertEquals("p2", novStandings.first().profile.id)
        assertEquals(23, novStandings.first().stats.totalPoints)
    }

    @Test
    fun unverifiedResultsAreExcludedFromAwards() {
        val fakeOrCorruptResults = listOf(
            // Invalid placement = 0
            ResultRow(id = "bad1", matchId = "m_oct1", playerId = "p2", kills = 50, placement = 0, totalPoints = 999),
            // Unmatched matchId
            ResultRow(id = "bad2", matchId = "non_existent", playerId = "p2", kills = 30, placement = 1, totalPoints = 42),
            // Negative kills
            ResultRow(id = "bad3", matchId = "m_oct2", playerId = "p2", kills = -4, placement = 1, totalPoints = 12)
        )

        val verified = BadgeEngine.filterVerifiedResults(fakeOrCorruptResults, matches, profiles)
        assertTrue(verified.isEmpty())
    }

    @Test
    fun badgesForPlayerDeduplicatesAndRespectsRevocations() {
        val results = listOf(
            ResultRow(id = "r1", matchId = "m_oct1", playerId = "p1", kills = 12, placement = 1, totalPoints = 24),
            ResultRow(id = "r2", matchId = "m_oct2", playerId = "p1", kills = 10, placement = 1, totalPoints = 22),
            ResultRow(id = "r3", matchId = "m_oct3", playerId = "p1", kills = 7, placement = 1, totalPoints = 19)
        )
        val persisted = listOf(
            PlayerBadgeRow(
                id = "b1",
                playerId = "p1",
                badgeCode = "PRO",
                awardType = "automatic",
                reason = "Persisted PRO",
                periodKey = "all_time"
            ),
            PlayerBadgeRow(
                id = "b2",
                playerId = "p1",
                badgeCode = "BEST_IGL",
                awardType = "manual",
                reason = "Revoked test",
                periodKey = "all_time",
                revokedAt = "2026-11-20T00:00:00Z"
            )
        )

        val display = BadgeEngine.badgesForPlayer(
            playerId = "p1",
            persistedBadges = persisted,
            profiles = profiles,
            results = results,
            matches = matches,
            teams = emptyList(),
            teamMembers = emptyList(),
            rules = BadgeEngine.DEFAULT_RULES,
            includeLiveAutoPreview = true,
            currentMonth = "2026-11"
        )

        // Exactly one PRO badge (no duplicate from live preview)
        assertEquals(1, display.count { it.type == BadgeType.PRO })
        // Revoked badge is hidden
        assertFalse(display.any { it.type == BadgeType.BEST_IGL })
    }
}
