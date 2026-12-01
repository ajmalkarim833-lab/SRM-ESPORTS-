package com.example

import com.example.data.BadgeEngine
import com.example.data.BadgeType
import com.example.data.Formatters
import com.example.data.LeaderboardRow
import com.example.data.MatchLifecycleStatus
import com.example.data.MatchRow
import com.example.data.ParsedProofRef
import com.example.data.ProfileRow
import com.example.data.ProofStorageRef
import com.example.data.RegistrationRow
import com.example.data.RegistrationValidationResult
import com.example.data.ResultRow
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TeamRow
import com.example.data.TournamentFormat
import com.example.data.TournamentRow
import com.example.data.TournamentRules
import com.example.data.UserRoleRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentWorkflowTest {

    private val p1 = ProfileRow(id = "p1", username = "blaze", ign = "BLAZE_SRM", ffUid = "123456789")
    private val p2 = ProfileRow(id = "p2", username = "nova", ign = "NOVA_IGL", ffUid = "987654321")
    private val teamAlpha = TeamRow(id = "team1", name = "Phoenix Raiders", tag = "PHX")

    @Test
    fun normalizeFormatHandlesBrSoloDuoAndSquadAliases() {
        assertEquals(TournamentFormat.BR_SOLO, TournamentRules.normalizeFormat("Solo"))
        assertEquals(TournamentFormat.BR_SOLO, TournamentRules.normalizeFormat("BR Solo"))
        assertEquals(TournamentFormat.BR_SOLO, TournamentRules.normalizeFormat("br_solo"))
        assertTrue(TournamentRules.isSoloFormat("BR Solo"))

        assertEquals(TournamentFormat.DUO, TournamentRules.normalizeFormat("Duo"))
        assertEquals(TournamentFormat.DUO, TournamentRules.normalizeFormat("BR Duo"))
        assertEquals(2, TournamentRules.requiredTeamSize("Duo"))

        assertEquals(TournamentFormat.SQUAD, TournamentRules.normalizeFormat("Squad"))
        assertEquals(TournamentFormat.SQUAD, TournamentRules.normalizeFormat("BR Squad"))
        assertEquals(4, TournamentRules.requiredTeamSize("Squad"))
    }

    @Test
    fun duoAndSquadRequireExactTeamSizesAndCaptain() {
        val duoEvent = TournamentRow(id = "t_duo", name = "Duo Cup", mode = "Duo", totalSlots = 12, status = "upcoming")
        val squadEvent = TournamentRow(id = "t_squad", name = "Squad Finals", mode = "Squad", totalSlots = 12, status = "upcoming")
        val brSoloEvent = TournamentRow(id = "t_solo", name = "BR Solo Cup", mode = "BR Solo", totalSlots = 24, status = "upcoming")

        // BR Solo allows individual player without a team
        assertTrue(
            TournamentRules.validateRegistration(
                tournament = brSoloEvent,
                userId = "p1",
                team = null,
                isCaptain = false,
                teamMemberCount = 0,
                allRegistrations = emptyList()
            ) is RegistrationValidationResult.Allowed
        )

        // Duo rejects 1 member and 3 members, accepts exact 2 for captain
        val duoOneMember = TournamentRules.validateRegistration(duoEvent, "p1", teamAlpha, true, 1, emptyList())
        assertTrue(duoOneMember is RegistrationValidationResult.Denied)
        val duoThreeMembers = TournamentRules.validateRegistration(duoEvent, "p1", teamAlpha, true, 3, emptyList())
        assertTrue(duoThreeMembers is RegistrationValidationResult.Denied)
        val duoTwoNonCaptain = TournamentRules.validateRegistration(duoEvent, "p2", teamAlpha, false, 2, emptyList())
        assertTrue(duoTwoNonCaptain is RegistrationValidationResult.Denied)
        val duoTwoCaptain = TournamentRules.validateRegistration(duoEvent, "p1", teamAlpha, true, 2, emptyList())
        assertTrue(duoTwoCaptain is RegistrationValidationResult.Allowed)

        // Squad rejects 2 or 3 members, accepts exact 4 for captain
        assertTrue(TournamentRules.validateRegistration(squadEvent, "p1", teamAlpha, true, 3, emptyList()) is RegistrationValidationResult.Denied)
        assertTrue(TournamentRules.validateRegistration(squadEvent, "p1", teamAlpha, true, 4, emptyList()) is RegistrationValidationResult.Allowed)
    }

    @Test
    fun rejectedRegistrationsDoNotConsumeSlotsAndAllowReapply() {
        val soloEvent = TournamentRow(id = "t_slots", name = "Limited Solo", mode = "BR Solo", totalSlots = 2, status = "upcoming")
        val regs = listOf(
            RegistrationRow(id = "r1", tournamentId = "t_slots", playerId = "p2", status = "confirmed"),
            RegistrationRow(id = "r2", tournamentId = "t_slots", playerId = "p1", status = "rejected")
        )

        // Rejected registration does NOT consume a slot -> active count is 1 / 2
        assertEquals(1, TournamentRules.activeRegistrationCount(regs, "t_slots"))

        // Previously rejected player p1 can re-apply since 1 slot remains
        assertTrue(
            TournamentRules.validateRegistration(soloEvent, "p1", null, false, 0, regs)
                is RegistrationValidationResult.Allowed
        )

        // Once a pending registration takes the second slot, capacity (2/2) blocks a 3rd player
        val fullRegs = regs + RegistrationRow(id = "r3", tournamentId = "t_slots", playerId = "p3", status = "pending")
        assertEquals(2, TournamentRules.activeRegistrationCount(fullRegs, "t_slots"))
        val thirdPlayerAttempt = TournamentRules.validateRegistration(soloEvent, "p1", null, false, 0, fullRegs)
        assertTrue(thirdPlayerAttempt is RegistrationValidationResult.Denied)
    }

    @Test
    fun roomAccessRestrictedStrictlyToConfirmedPlayersAndAdmins() {
        val match = MatchRow(id = "m1", tournamentId = "t1", matchName = "Finals M1", status = "live")
        val registrations = listOf(
            RegistrationRow(id = "r_conf", tournamentId = "t1", playerId = "p_cap", teamId = "team_confirmed", status = "confirmed"),
            RegistrationRow(id = "r_pend", tournamentId = "t1", playerId = "p_pend", teamId = "team_pending", status = "pending"),
            RegistrationRow(id = "r_rej", tournamentId = "t1", playerId = "p_rej", teamId = "team_rejected", status = "rejected"),
            RegistrationRow(id = "r_other", tournamentId = "t_other", playerId = "p_other", teamId = null, status = "confirmed")
        )

        // Admin always allowed even without registration
        assertTrue(TournamentRules.canAccessMatchRoom(match, isAdmin = true, userId = "admin1", userTeamId = null, registrations = registrations))

        // Confirmed captain and confirmed squad teammate allowed
        assertTrue(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = "p_cap", userTeamId = "team_confirmed", registrations = registrations))
        assertTrue(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = "p_teammate", userTeamId = "team_confirmed", registrations = registrations))

        // Pending, rejected, unrelated tournament, and guest strictly denied
        assertFalse(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = "p_pend", userTeamId = "team_pending", registrations = registrations))
        assertFalse(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = "p_rej", userTeamId = "team_rejected", registrations = registrations))
        assertFalse(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = "p_other", userTeamId = null, registrations = registrations))
        assertFalse(TournamentRules.canAccessMatchRoom(match, isAdmin = false, userId = null, userTeamId = null, registrations = registrations))
    }

    @Test
    fun matchStatusAndCountdownTrackScheduledTimeAccurately() {
        val futureMatch = MatchRow(
            id = "m_fut",
            tournamentId = "t1",
            matchName = "Upcoming Match",
            scheduledAt = "2026-12-01T12:00:00Z",
            status = "upcoming"
        )
        val tScheduled = Formatters.parseIsoMillis("2026-12-01T12:00:00Z")!!
        val ninetySecondsBefore = tScheduled - 90_000L

        assertEquals(MatchLifecycleStatus.UPCOMING, TournamentRules.resolveMatchStatus(futureMatch, ninetySecondsBefore))
        assertEquals("01m 30s", Formatters.formatCountdown(futureMatch.scheduledAt, ninetySecondsBefore))
        assertEquals("STARTS IN 01m 30s", TournamentRules.countdownBannerText(futureMatch, ninetySecondsBefore))

        // Once scheduled timestamp passes, upcoming match automatically becomes LIVE
        assertEquals(MatchLifecycleStatus.LIVE, TournamentRules.resolveMatchStatus(futureMatch, tScheduled + 1_000L))

        val completedMatch = futureMatch.copy(status = "completed")
        assertEquals(MatchLifecycleStatus.COMPLETED, TournamentRules.resolveMatchStatus(completedMatch, ninetySecondsBefore))
    }

    @Test
    fun pendingAndRejectedResultsNeverAffectStatsLeaderboardOrBadges() {
        val matches = listOf(
            MatchRow(id = "m1", tournamentId = "t1", matchName = "Match 1", scheduledAt = "2026-11-10T18:00:00Z"),
            MatchRow(id = "m2", tournamentId = "t1", matchName = "Match 2", scheduledAt = "2026-11-12T18:00:00Z"),
            MatchRow(id = "m3", tournamentId = "t1", matchName = "Match 3", scheduledAt = "2026-11-14T18:00:00Z")
        )
        val results = listOf(
            // p1 has 1 verified result (8 kills, #2 -> 9 + 8 = 17 pts)
            ResultRow(
                id = "res_ver",
                matchId = "m1",
                playerId = "p1",
                kills = 8,
                placement = 2,
                placementPoints = 9,
                totalPoints = 17,
                verificationStatus = "verified"
            ),
            // p1 also has huge pending & rejected claims that MUST NOT count
            ResultRow(
                id = "res_pend",
                matchId = "m2",
                playerId = "p1",
                kills = 30,
                placement = 1,
                placementPoints = 12,
                totalPoints = 42,
                verificationStatus = "pending"
            ),
            ResultRow(
                id = "res_rej",
                matchId = "m3",
                playerId = "p1",
                kills = 25,
                placement = 1,
                placementPoints = 12,
                totalPoints = 37,
                verificationStatus = "rejected",
                rejectionReason = "Edited screenshot"
            ),
            // p2 has 1 verified Booyah (10 kills, #1 -> 12 + 10 = 22 pts)
            ResultRow(
                id = "res_p2",
                matchId = "m1",
                playerId = "p2",
                kills = 10,
                placement = 1,
                placementPoints = 12,
                totalPoints = 22,
                verificationStatus = "verified"
            )
        )

        val p1Stats = Scoring.computePlayerStats("p1", results)
        assertEquals(1, p1Stats.matchesPlayed)
        assertEquals(8, p1Stats.totalKills)
        assertEquals(17, p1Stats.totalPoints)
        assertEquals(0, p1Stats.wins)

        val ranked = Scoring.buildTopPlayers(
            profiles = listOf(p1, p2),
            leaderboard = emptyList<LeaderboardRow>(),
            results = results,
            teams = emptyList(),
            teamMembers = emptyList()
        )
        assertEquals("p2", ranked.first().profile.id)
        assertEquals(22, ranked.first().stats.totalPoints)

        val verifiedOnly = BadgeEngine.filterVerifiedResults(results, matches, listOf(p1, p2))
        assertEquals(2, verifiedOnly.size)

        // p1 must NOT get PRO/TOP_FRAGGER from unverified claims
        val candidates = BadgeEngine.evaluateAutomaticCandidates(
            profiles = listOf(p1, p2),
            results = results,
            matches = matches,
            teams = emptyList(),
            teamMembers = emptyList(),
            rules = BadgeEngine.DEFAULT_RULES,
            currentMonth = "2026-12"
        )
        assertFalse(candidates.any { it.playerId == "p1" })
        assertTrue(candidates.any { it.playerId == "p2" && it.badgeType == BadgeType.MVP })
    }

    @Test
    fun proofStorageRefParsesPrivateBucketPathsAndRejectsUnsafeUrls() {
        val storedRef = ProofStorageRef.toStoredRef("user-123/proof_m1_1700000.jpg")
        assertEquals("match-proofs/user-123/proof_m1_1700000.jpg", storedRef)

        val parsedStored = ProofStorageRef.parse(storedRef)
        assertEquals(
            ParsedProofRef.PrivateStorageObject("match-proofs", "user-123/proof_m1_1700000.jpg"),
            parsedStored
        )

        val parsedLegacySignedOrPublic = ProofStorageRef.parse(
            "https://example.supabase.co/storage/v1/object/public/match-proofs/user-123/proof.jpg?token=old"
        )
        assertEquals(
            ParsedProofRef.PrivateStorageObject("match-proofs", "user-123/proof.jpg"),
            parsedLegacySignedOrPublic
        )

        assertTrue(ProofStorageRef.parse("android.resource://com.example/drawable/img") is ParsedProofRef.LocalResource)
        assertTrue(ProofStorageRef.parse("http://insecure.example.com/proof.jpg") is ParsedProofRef.Rejected)
        assertTrue(ProofStorageRef.parse("match-proofs/../other-user/secret.jpg") is ParsedProofRef.Rejected)
        assertTrue(ProofStorageRef.parse("javascript:alert(1)") is ParsedProofRef.Rejected)
        assertTrue(ProofStorageRef.parse("   ") is ParsedProofRef.Rejected)
    }

    @Test
    fun srmStateIsAdminRequiresAuthoritativeUserRoleAndIgnoresProfileRole() {
        val spoofedProfile = ProfileRow(id = "u1", username = "spoof", ign = "SPOOF", role = "admin")
        val stateWithoutUserRole = SrmState(
            profiles = listOf(spoofedProfile),
            userRoles = listOf(UserRoleRow(userId = "u1", role = "player")),
            currentUserId = "u1"
        )
        assertFalse(stateWithoutUserRole.isAdmin)

        val stateWithAdminRole = stateWithoutUserRole.copy(
            userRoles = listOf(UserRoleRow(userId = "u1", role = "admin"))
        )
        assertTrue(stateWithAdminRole.isAdmin)
    }
}
