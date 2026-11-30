package com.example

import com.example.data.ActionResult
import com.example.data.MatchResult
import com.example.data.Scoring
import com.example.data.SrmStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringAndStoreTest {

    @Test
    fun booyahWith10KillsEquals22Points() {
        assertEquals(22, Scoring.totalPoints(placement = 1, kills = 10))
    }

    @Test
    fun leaderboardRanksByPointsThenKills() {
        val rows = Scoring.buildLeaderboard(
            listOf(
                MatchResult(id = "1", tournamentId = "x", teamId = "a", placement = 2, kills = 3),
                MatchResult(id = "2", tournamentId = "x", teamId = "b", placement = 1, kills = 0)
            )
        )
        assertEquals(listOf("a", "b"), rows.map { it.teamId })
    }

    @Test
    fun captainCanRegisterTeamForUpcomingTournament() {
        val store = SrmStore()
        // Register a new player, create a team, and register for srm-championship
        val regRes = store.registerPlayer(
            name = "Test Player",
            email = "test@srm.gg",
            password = "password123",
            ign = "SRM•TEST",
            ffUid = "912345678"
        )
        assertTrue(regRes is ActionResult.Success)

        val teamRes = store.createTeam(name = "Apex Squad", tag = "APX")
        assertTrue(teamRes is ActionResult.Success)

        val tourneyRes = store.registerTeamForTournament("srm-championship")
        assertTrue(tourneyRes is ActionResult.Success)

        val updated = store.state.value.tournaments.first { it.id == "srm-championship" }
        val newTeamId = store.state.value.currentUser?.teamId
        assertTrue(newTeamId != null && updated.teamIds.contains(newTeamId))
    }
}
