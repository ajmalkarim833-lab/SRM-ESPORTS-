package com.example.preview

import com.example.BuildConfig
import com.example.data.AnnouncementRow
import com.example.data.BadgeEngine
import com.example.data.BadgeRuleRow
import com.example.data.BadgeType
import com.example.data.LeaderboardRow
import com.example.data.MatchRoomRow
import com.example.data.MatchRow
import com.example.data.PlayerBadgeRow
import com.example.data.ProfileRow
import com.example.data.RegistrationRow
import com.example.data.ResultRow
import com.example.data.SrmState
import com.example.data.TeamMemberRow
import com.example.data.TeamRow
import com.example.data.TournamentRow
import com.example.data.UserRoleRow
import com.example.ui.screens.AdminDashboardActions

/**
 * Strictly in-memory preview sample data for visual inspection.
 * Never writes to or touches any live Supabase database.
 */
object PreviewSampleData {

    const val PLAYER_BLAZE = "11111111-aaaa-4111-8111-000000000001"
    const val PLAYER_NOVA = "22222222-bbbb-4222-8222-000000000002"
    const val PLAYER_VIPER = "33333333-cccc-4333-8333-000000000003"
    const val PLAYER_REX = "44444444-dddd-4444-8444-000000000004"
    const val PLAYER_KIRA = "55555555-eeee-4555-8555-000000000005"
    const val PLAYER_ACE = "66666666-ffff-4666-8666-000000000006"

    private fun debugDrawableUri(name: String): String =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/$name"

    private fun relativeUtcIso(minutesOffset: Long): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return sdf.format(java.util.Date(System.currentTimeMillis() + minutesOffset * 60_000L))
    }

    const val TEAM_PHX = "t1111111-0000-4000-8000-000000000001"
    const val TEAM_APEX = "t2222222-0000-4000-8000-000000000002"
    const val TEAM_VTX = "t3333333-0000-4000-8000-000000000003"

    const val TOURNAMENT_LIVE = "e1111111-0000-4000-8000-000000000001"
    const val TOURNAMENT_UPCOMING = "e2222222-0000-4000-8000-000000000002"
    const val TOURNAMENT_SCRIMS = "e3333333-0000-4000-8000-000000000003"
    const val TOURNAMENT_SOLO = "e4444444-0000-4000-8000-000000000004"

    const val MATCH_FINAL_1 = "m1111111-0000-4000-8000-000000000001"
    const val MATCH_FINAL_2 = "m2222222-0000-4000-8000-000000000002"
    const val MATCH_UPCOMING = "m3333333-0000-4000-8000-000000000003"
    const val MATCH_OCT = "m4444444-0000-4000-8000-000000000004"
    const val MATCH_SOLO_1 = "m5555555-0000-4000-8000-000000000005"

    val sampleProfiles = listOf(
        ProfileRow(
            id = PLAYER_BLAZE,
            username = "blaze_srm",
            ffUid = "2489104431",
            ign = "BLAZE_SRM",
            bio = "Main entry rusher · 3x SRM Campus MVP · Aggro Bermuda rotations.",
            avatarUrl = debugDrawableUri("preview_player_blaze"),
            role = "admin",
            gameplayRole = "Rusher",
            createdAt = "2026-08-12T10:00:00Z"
        ),
        ProfileRow(
            id = PLAYER_NOVA,
            username = "nova_igl",
            ffUid = "3190448821",
            ign = "NOVA_IGL",
            bio = "Squad captain & zone caller for Phoenix Raiders.",
            avatarUrl = debugDrawableUri("preview_player_nova"),
            role = "player",
            gameplayRole = "IGL",
            createdAt = "2026-08-15T12:00:00Z"
        ),
        ProfileRow(
            id = PLAYER_VIPER,
            username = "viper_awm",
            ffUid = "4098123390",
            ign = "VIPER_AWM",
            bio = "Double AWM specialist · Long-range anchor.",
            avatarUrl = debugDrawableUri("preview_player_viper"),
            role = "player",
            gameplayRole = "Sniper",
            createdAt = "2026-09-01T14:30:00Z"
        ),
        ProfileRow(
            id = PLAYER_REX,
            username = "rex_support",
            ffUid = "5520194422",
            ign = "REX_SUPPORT",
            bio = "Grenadier & revive support · Always holding backline.",
            avatarUrl = debugDrawableUri("preview_player_viper"),
            role = "player",
            gameplayRole = "Support",
            createdAt = "2026-09-10T09:15:00Z"
        ),
        ProfileRow(
            id = PLAYER_KIRA,
            username = "kira_clutch",
            ffUid = "6123980045",
            ign = "KIRA_CLUTCH",
            bio = "Apex Predators flanker · 1v3 clutch specialist.",
            avatarUrl = debugDrawableUri("preview_player_nova"),
            role = "player",
            gameplayRole = "Assaulter",
            createdAt = "2026-09-18T11:45:00Z"
        ),
        ProfileRow(
            id = PLAYER_ACE,
            username = "ace_rookie",
            ffUid = "7788123490",
            ign = "ACE_ROOKIE",
            bio = "First semester SRM contender (no photo uploaded yet — SRM logo fallback).",
            avatarUrl = null,
            role = "player",
            gameplayRole = "Rusher",
            createdAt = "2026-10-20T16:00:00Z"
        )
    )

    val sampleUserRoles = listOf(
        UserRoleRow(userId = PLAYER_BLAZE, role = "admin", createdAt = "2026-08-12T10:00:00Z"),
        UserRoleRow(userId = PLAYER_NOVA, role = "player", createdAt = "2026-08-15T12:00:00Z")
    )

    val sampleTeams = listOf(
        TeamRow(
            id = TEAM_PHX,
            name = "Phoenix Raiders",
            tag = "PHX",
            description = "SRM Flagship Squad · Season 4 Defending Champions.",
            createdBy = PLAYER_BLAZE,
            createdAt = "2026-08-20T10:00:00Z"
        ),
        TeamRow(
            id = TEAM_APEX,
            name = "Apex Predators",
            tag = "APEX",
            description = "Fast-drop Clock Tower squad looking for 1 sniper.",
            createdBy = PLAYER_KIRA,
            createdAt = "2026-09-02T14:00:00Z"
        ),
        TeamRow(
            id = TEAM_VTX,
            name = "Vortex Campus",
            tag = "VTX",
            description = "Open SRM scrimmage roster · Recruiting active players.",
            createdBy = PLAYER_ACE,
            createdAt = "2026-10-05T18:00:00Z"
        )
    )

    val sampleTeamMembers = listOf(
        TeamMemberRow(teamId = TEAM_PHX, playerId = PLAYER_BLAZE, memberRole = "captain"),
        TeamMemberRow(teamId = TEAM_PHX, playerId = PLAYER_NOVA, memberRole = "member"),
        TeamMemberRow(teamId = TEAM_PHX, playerId = PLAYER_VIPER, memberRole = "member"),
        TeamMemberRow(teamId = TEAM_PHX, playerId = PLAYER_REX, memberRole = "member"),
        TeamMemberRow(teamId = TEAM_APEX, playerId = PLAYER_KIRA, memberRole = "captain"),
        TeamMemberRow(teamId = TEAM_VTX, playerId = PLAYER_ACE, memberRole = "captain")
    )

    val sampleTournaments = listOf(
        TournamentRow(
            id = TOURNAMENT_LIVE,
            name = "SRM Campus Showdown S4",
            mode = "Squad",
            map = "Bermuda",
            totalSlots = 12,
            status = "live",
            rules = "Mobile devices only (no emulators or triggers).\nAll 4 squad members must join the custom room 10 mins early.\nCharacter skills ON · Gun attributes OFF.",
            startTime = "2026-11-30T18:00:00Z",
            bannerUrl = null,
            createdAt = "2026-11-10T10:00:00Z"
        ),
        TournamentRow(
            id = TOURNAMENT_UPCOMING,
            name = "Free Fire Booyah Clash",
            mode = "Squad",
            map = "Purgatory",
            totalSlots = 16,
            status = "upcoming",
            rules = "Squad captains register the full 4-man roster.\nScreenshot match results for verification.",
            startTime = "2026-12-08T19:30:00Z",
            bannerUrl = null,
            createdAt = "2026-11-22T12:00:00Z"
        ),
        TournamentRow(
            id = TOURNAMENT_SCRIMS,
            name = "Bermuda Pro Scrims #12",
            mode = "Duo",
            map = "Kalahari",
            totalSlots = 24,
            status = "completed",
            rules = "2v2 point series across 3 custom rooms.\nTop 3 duos earn PRO ranking points.",
            startTime = "2026-10-25T17:00:00Z",
            bannerUrl = null,
            createdAt = "2026-10-15T09:00:00Z"
        ),
        TournamentRow(
            id = TOURNAMENT_SOLO,
            name = "SRM Solo Gauntlet",
            mode = "Solo",
            map = "Bermuda",
            totalSlots = 48,
            status = "upcoming",
            rules = "Open solo elimination bracket.\n1st place wins direct MVP nomination.",
            startTime = "2026-12-14T16:00:00Z",
            bannerUrl = null,
            createdAt = "2026-11-26T15:00:00Z"
        )
    )

    val sampleRegistrations = listOf(
        RegistrationRow(id = "r1", tournamentId = TOURNAMENT_LIVE, playerId = PLAYER_BLAZE, teamId = TEAM_PHX, status = "confirmed", createdAt = "2026-11-20T10:00:00Z"),
        RegistrationRow(id = "r2", tournamentId = TOURNAMENT_LIVE, playerId = PLAYER_KIRA, teamId = TEAM_APEX, status = "confirmed", createdAt = "2026-11-21T11:00:00Z"),
        RegistrationRow(id = "r3", tournamentId = TOURNAMENT_LIVE, playerId = PLAYER_ACE, teamId = TEAM_VTX, status = "pending", createdAt = "2026-11-25T14:00:00Z"),
        RegistrationRow(id = "r4", tournamentId = TOURNAMENT_UPCOMING, playerId = PLAYER_BLAZE, teamId = TEAM_PHX, status = "confirmed", createdAt = "2026-11-27T09:00:00Z"),
        RegistrationRow(id = "r5", tournamentId = TOURNAMENT_SOLO, playerId = PLAYER_BLAZE, teamId = null, status = "pending", createdAt = "2026-11-29T11:00:00Z"),
        RegistrationRow(id = "r6", tournamentId = TOURNAMENT_SOLO, playerId = PLAYER_VIPER, teamId = null, status = "rejected", createdAt = "2026-11-29T12:00:00Z")
    )

    val sampleMatches = listOf(
        MatchRow(
            id = MATCH_FINAL_1,
            tournamentId = TOURNAMENT_LIVE,
            matchName = "Grand Finals · Match 1",
            map = "Bermuda",
            scheduledAt = relativeUtcIso(-15),
            status = "live",
            createdAt = "2026-11-28T10:00:00Z"
        ),
        MatchRow(
            id = MATCH_FINAL_2,
            tournamentId = TOURNAMENT_LIVE,
            matchName = "Grand Finals · Match 2",
            map = "Purgatory",
            scheduledAt = relativeUtcIso(38),
            status = "upcoming",
            createdAt = "2026-11-28T10:05:00Z"
        ),
        MatchRow(
            id = MATCH_UPCOMING,
            tournamentId = TOURNAMENT_UPCOMING,
            matchName = "Qualifier Lobby A",
            map = "Purgatory",
            scheduledAt = relativeUtcIso(60 * 26),
            status = "upcoming",
            createdAt = "2026-11-28T12:00:00Z"
        ),
        MatchRow(
            id = MATCH_SOLO_1,
            tournamentId = TOURNAMENT_SOLO,
            matchName = "Solo Gauntlet · Round 1",
            map = "Bermuda",
            scheduledAt = relativeUtcIso(145),
            status = "upcoming",
            createdAt = "2026-11-29T10:00:00Z"
        ),
        MatchRow(
            id = MATCH_OCT,
            tournamentId = TOURNAMENT_SCRIMS,
            matchName = "October Finale · Kalahari",
            map = "Kalahari",
            scheduledAt = "2026-10-25T18:00:00Z",
            status = "completed",
            createdAt = "2026-10-20T10:00:00Z"
        )
    )

    val sampleMatchRooms = mapOf(
        MATCH_FINAL_1 to MatchRoomRow(matchId = MATCH_FINAL_1, roomId = "48291044", roomPassword = "SRM99"),
        MATCH_FINAL_2 to MatchRoomRow(matchId = MATCH_FINAL_2, roomId = "77319022", roomPassword = "BOOYAH")
    )

    val sampleResults = listOf(
        // Verified results — affect stats, leaderboard, and badges
        ResultRow(id = "res1", matchId = MATCH_FINAL_1, playerId = PLAYER_BLAZE, kills = 11, placement = 1, placementPoints = 12, totalPoints = 23, proofUrl = debugDrawableUri("img_arena_stage"), verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),
        ResultRow(id = "res2", matchId = MATCH_FINAL_2, playerId = PLAYER_BLAZE, kills = 9, placement = 1, placementPoints = 12, totalPoints = 21, proofUrl = debugDrawableUri("img_hero_battle"), verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-27T19:45:00Z", createdAt = "2026-11-27T19:30:00Z"),
        ResultRow(id = "res3", matchId = MATCH_OCT, playerId = PLAYER_BLAZE, kills = 14, placement = 1, placementPoints = 12, totalPoints = 26, proofUrl = debugDrawableUri("img_arena_stage"), verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-10-25T19:20:00Z", createdAt = "2026-10-25T19:00:00Z"),
        ResultRow(id = "res4", matchId = MATCH_FINAL_1, playerId = PLAYER_BLAZE, kills = 16, placement = 2, placementPoints = 9, totalPoints = 25, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-28T20:15:00Z", createdAt = "2026-11-28T20:00:00Z"),
        ResultRow(id = "res5", matchId = MATCH_OCT, playerId = PLAYER_BLAZE, kills = 12, placement = 3, placementPoints = 8, totalPoints = 20, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-10-24T19:15:00Z", createdAt = "2026-10-24T19:00:00Z"),

        ResultRow(id = "res6", matchId = MATCH_FINAL_1, playerId = PLAYER_NOVA, kills = 7, placement = 1, placementPoints = 12, totalPoints = 19, proofUrl = debugDrawableUri("img_arena_stage"), verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),
        ResultRow(id = "res7", matchId = MATCH_FINAL_2, playerId = PLAYER_NOVA, kills = 8, placement = 2, placementPoints = 9, totalPoints = 17, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-27T19:45:00Z", createdAt = "2026-11-27T19:30:00Z"),
        ResultRow(id = "res8", matchId = MATCH_OCT, playerId = PLAYER_NOVA, kills = 6, placement = 2, placementPoints = 9, totalPoints = 15, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-10-25T19:20:00Z", createdAt = "2026-10-25T19:00:00Z"),

        ResultRow(id = "res9", matchId = MATCH_FINAL_1, playerId = PLAYER_VIPER, kills = 9, placement = 3, placementPoints = 8, totalPoints = 17, proofUrl = debugDrawableUri("img_hero_battle"), verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),
        ResultRow(id = "res10", matchId = MATCH_FINAL_2, playerId = PLAYER_VIPER, kills = 10, placement = 4, placementPoints = 7, totalPoints = 17, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-27T19:45:00Z", createdAt = "2026-11-27T19:30:00Z"),

        ResultRow(id = "res11", matchId = MATCH_FINAL_1, playerId = PLAYER_KIRA, kills = 8, placement = 2, placementPoints = 9, totalPoints = 17, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),
        ResultRow(id = "res12", matchId = MATCH_FINAL_2, playerId = PLAYER_KIRA, kills = 6, placement = 3, placementPoints = 8, totalPoints = 14, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-27T19:45:00Z", createdAt = "2026-11-27T19:30:00Z"),

        ResultRow(id = "res13", matchId = MATCH_FINAL_1, playerId = PLAYER_REX, kills = 4, placement = 4, placementPoints = 7, totalPoints = 11, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),
        ResultRow(id = "res14", matchId = MATCH_FINAL_1, playerId = PLAYER_ACE, kills = 3, placement = 7, placementPoints = 4, totalPoints = 7, verificationStatus = "verified", verifiedBy = PLAYER_BLAZE, verifiedAt = "2026-11-25T19:15:00Z", createdAt = "2026-11-25T19:00:00Z"),

        // Pending & Rejected player proof submissions (MUST NOT count toward leaderboard, stats, or badges)
        ResultRow(
            id = "res15",
            matchId = MATCH_FINAL_2,
            playerId = PLAYER_REX,
            kills = 12,
            placement = 1,
            placementPoints = 12,
            totalPoints = 24,
            proofUrl = debugDrawableUri("img_arena_stage"),
            verificationStatus = "pending",
            submittedBy = PLAYER_REX,
            createdAt = "2026-11-30T09:30:00Z"
        ),
        ResultRow(
            id = "res16",
            matchId = MATCH_UPCOMING,
            playerId = PLAYER_BLAZE,
            kills = 5,
            placement = 5,
            placementPoints = 6,
            totalPoints = 11,
            proofUrl = debugDrawableUri("img_hero_battle"),
            verificationStatus = "rejected",
            submittedBy = PLAYER_BLAZE,
            verifiedBy = PLAYER_BLAZE,
            verifiedAt = "2026-11-30T10:00:00Z",
            rejectionReason = "Scoreboard screenshot cropped — upload full post-match Booyah summary.",
            createdAt = "2026-11-30T09:45:00Z"
        )
    )

    val sampleLeaderboard = listOf(
        LeaderboardRow(playerId = PLAYER_BLAZE, ign = "BLAZE_SRM", username = "blaze_srm", totalKills = 62, placementPoints = 53, totalPoints = 115),
        LeaderboardRow(playerId = PLAYER_NOVA, ign = "NOVA_IGL", username = "nova_igl", totalKills = 21, placementPoints = 30, totalPoints = 51),
        LeaderboardRow(playerId = PLAYER_VIPER, ign = "VIPER_AWM", username = "viper_awm", totalKills = 19, placementPoints = 15, totalPoints = 34),
        LeaderboardRow(playerId = PLAYER_KIRA, ign = "KIRA_CLUTCH", username = "kira_clutch", totalKills = 14, placementPoints = 17, totalPoints = 31),
        LeaderboardRow(playerId = PLAYER_REX, ign = "REX_SUPPORT", username = "rex_support", totalKills = 4, placementPoints = 7, totalPoints = 11),
        LeaderboardRow(playerId = PLAYER_ACE, ign = "ACE_ROOKIE", username = "ace_rookie", totalKills = 3, placementPoints = 4, totalPoints = 7)
    )

    val sampleAnnouncements = listOf(
        AnnouncementRow(
            id = "ann1",
            title = "Season 4 Grand Finals Room Rules & Anti-Cheat Check",
            message = "All qualified squads must enter the Grand Finals room 10 minutes before drop. Screen recording is mandatory for MVP & Top Fragger verification.",
            published = true,
            createdAt = "2026-11-29T14:00:00Z"
        ),
        AnnouncementRow(
            id = "ann2",
            title = "Monthly Champion Crowned · October 2026",
            message = "Congratulations to BLAZE_SRM for securing #1 overall in October with 46 verified points and 26 eliminations!",
            published = true,
            createdAt = "2026-11-02T10:30:00Z"
        ),
        AnnouncementRow(
            id = "ann3",
            title = "Booyah Clash Squad Registrations Now Open",
            message = "Captains can lock in their 4-player Purgatory roster directly under Events -> Free Fire Booyah Clash.",
            published = true,
            createdAt = "2026-11-25T09:00:00Z"
        )
    )

    val sampleBadges = listOf(
        PlayerBadgeRow(
            id = "pb1",
            playerId = PLAYER_BLAZE,
            badgeCode = BadgeType.PRO.code,
            awardType = "automatic",
            reason = "Sustained 23.0 avg pts & 3 Booyah wins across 5 verified matches.",
            periodKey = "all_time",
            awardedAt = "2026-11-28T21:00:00Z"
        ),
        PlayerBadgeRow(
            id = "pb2",
            playerId = PLAYER_BLAZE,
            badgeCode = BadgeType.MONTHLY_CHAMPION.code,
            awardType = "automatic",
            reason = "Monthly Champion (2026-10): #1 overall with 46 pts & 26 kills.",
            periodKey = "month:2026-10",
            awardedAt = "2026-11-01T00:05:00Z"
        ),
        PlayerBadgeRow(
            id = "pb3",
            playerId = PLAYER_BLAZE,
            badgeCode = BadgeType.TOP_FRAGGER.code,
            awardType = "automatic",
            reason = "62 verified eliminations across Season 4 events.",
            periodKey = "all_time",
            awardedAt = "2026-11-28T21:00:00Z"
        ),
        PlayerBadgeRow(
            id = "pb4",
            playerId = PLAYER_BLAZE,
            badgeCode = BadgeType.MVP.code,
            awardType = "manual",
            reason = "Grand Finals Match 1 Booyah carry (11 kills, 23 pts).",
            periodKey = "all_time",
            awardedBy = PLAYER_BLAZE,
            awardedAt = "2026-11-25T20:00:00Z"
        ),
        PlayerBadgeRow(
            id = "pb5",
            playerId = PLAYER_BLAZE,
            badgeCode = BadgeType.BEST_RUSHER.code,
            awardType = "manual",
            reason = "Admin Honor: Unmatched Clock Tower entry fragging.",
            periodKey = "all_time",
            awardedBy = PLAYER_BLAZE,
            awardedAt = "2026-11-20T18:00:00Z"
        ),
        PlayerBadgeRow(
            id = "pb6",
            playerId = PLAYER_NOVA,
            badgeCode = BadgeType.BEST_IGL.code,
            awardType = "manual",
            reason = "Admin Honor: Flawless zone rotations & endgame calls.",
            periodKey = "all_time",
            awardedBy = PLAYER_BLAZE,
            awardedAt = "2026-11-26T15:00:00Z"
        ),
        PlayerBadgeRow(
            id = "pb7",
            playerId = PLAYER_VIPER,
            badgeCode = BadgeType.BEST_SNIPER.code,
            awardType = "manual",
            reason = "Admin Honor: 82% AWM opening knock rate in Grand Finals.",
            periodKey = "all_time",
            awardedBy = PLAYER_BLAZE,
            awardedAt = "2026-11-26T15:05:00Z"
        ),
        PlayerBadgeRow(
            id = "pb8",
            playerId = PLAYER_REX,
            badgeCode = BadgeType.BEST_SUPPORT.code,
            awardType = "manual",
            reason = "Admin Honor: 11 clutch revives & utility cover across Finals.",
            periodKey = "all_time",
            awardedBy = PLAYER_BLAZE,
            awardedAt = "2026-11-26T15:10:00Z"
        )
    )

    val adminPreviewState = SrmState(
        isConfigured = true,
        missingConfig = emptyList(),
        storageBucket = "avatars",
        isLoading = false,
        errorMessage = null,
        profiles = sampleProfiles,
        userRoles = sampleUserRoles,
        teams = sampleTeams,
        teamMembers = sampleTeamMembers,
        tournaments = sampleTournaments,
        registrations = sampleRegistrations,
        matches = sampleMatches,
        results = sampleResults,
        leaderboard = sampleLeaderboard,
        announcements = sampleAnnouncements,
        playerBadges = sampleBadges,
        badgeRules = BadgeEngine.DEFAULT_RULES,
        badgesTableReady = true,
        rulesTableReady = true,
        matchRoomsCache = sampleMatchRooms,
        currentUserId = PLAYER_BLAZE,
        currentUserEmail = "blaze.srm@campus.edu",
        currentUserFullName = "Arjun Menon",
        currentUserMobile = "+919876543210",
        currentUserGameplayRole = "Rusher"
    )

    val playerPreviewState = adminPreviewState.copy(
        currentUserId = PLAYER_VIPER,
        currentUserEmail = "viper.awm@campus.edu",
        currentUserFullName = "Rohan Sharma",
        currentUserMobile = "+919811223344",
        currentUserGameplayRole = "Sniper"
    )

    val unauthenticatedPreviewState = adminPreviewState.copy(
        currentUserId = null,
        currentUserEmail = null,
        currentUserFullName = null,
        currentUserMobile = null,
        currentUserGameplayRole = null,
        matchRoomsCache = emptyMap()
    )

    fun previewAdminActions(onNotify: (String) -> Unit = {}): AdminDashboardActions =
        object : AdminDashboardActions {
            override fun updatePlayerRole(playerId: String, role: String) =
                onNotify("Preview only: Set player role -> $role (DB untouched)")

            override fun deleteTeam(teamId: String) =
                onNotify("Preview only: Delete team simulated (DB untouched)")

            override fun createTournament(
                name: String,
                mode: String,
                map: String,
                totalSlots: String,
                rules: String,
                startTime: String,
                bannerUrl: String,
                onSuccess: () -> Unit
            ) {
                onNotify("Preview only: Created tournament '$name' (DB untouched)")
                onSuccess()
            }

            override fun updateTournamentStatus(id: String, status: String) =
                onNotify("Preview only: Status -> $status (DB untouched)")

            override fun updateTournamentBanner(id: String, bannerUrl: String) =
                onNotify("Preview only: Banner updated (DB untouched)")

            override fun deleteTournament(id: String) =
                onNotify("Preview only: Delete tournament simulated (DB untouched)")

            override fun updateRegistrationStatus(id: String, status: String) =
                onNotify("Preview only: Registration -> $status (DB untouched)")

            override fun createMatch(
                tournamentId: String,
                matchName: String,
                map: String,
                scheduledAt: String,
                onSuccess: () -> Unit
            ) {
                onNotify("Preview only: Created match '$matchName' (DB untouched)")
                onSuccess()
            }

            override fun updateMatchStatus(matchId: String, status: String) =
                onNotify("Preview only: Match status -> $status (DB untouched)")

            override fun upsertMatchRoom(matchId: String, roomId: String, password: String) =
                onNotify("Preview only: Room ID $roomId saved locally (DB untouched)")

            override fun addResult(
                matchId: String,
                playerId: String,
                placement: String,
                kills: String,
                proofUrl: String,
                proofBytes: ByteArray?,
                onSuccess: () -> Unit
            ) {
                val proofInfo = if (proofBytes != null) " + uploaded proof (${proofBytes.size}B)" else ""
                onNotify("Preview only: Added verified result #$placement / $kills kills$proofInfo (DB untouched)")
                onSuccess()
            }

            override fun updateResult(
                resultId: String,
                placement: String,
                kills: String,
                proofUrl: String?,
                proofBytes: ByteArray?
            ) = onNotify("Preview only: Updated result #$placement / $kills kills (DB untouched)")

            override fun verifyResult(resultId: String) =
                onNotify("Preview only: Marked result $resultId VERIFIED (DB untouched)")

            override fun rejectResult(resultId: String, reason: String) =
                onNotify("Preview only: Rejected result $resultId — $reason (DB untouched)")

            override fun deleteResult(id: String) =
                onNotify("Preview only: Deleted result simulated (DB untouched)")

            override fun addAnnouncement(title: String, message: String, onSuccess: () -> Unit) {
                onNotify("Preview only: Posted '$title' (DB untouched)")
                onSuccess()
            }

            override fun toggleAnnouncementPublished(id: String, currentPublished: Boolean) =
                onNotify("Preview only: Toggled announcement visibility (DB untouched)")

            override fun deleteAnnouncement(id: String) =
                onNotify("Preview only: Deleted announcement simulated (DB untouched)")

            override fun awardBadge(
                playerId: String,
                badgeType: BadgeType,
                reason: String,
                periodKey: String,
                onSuccess: () -> Unit
            ) {
                onNotify("Preview only: Awarded ${badgeType.displayName} locally (DB untouched)")
                onSuccess()
            }

            override fun revokeBadge(badgeId: String) =
                onNotify("Preview only: Revoked badge simulated (DB untouched)")

            override fun saveBadgeRule(rule: BadgeRuleRow) =
                onNotify("Preview only: Saved ${rule.badgeCode} rule locally (DB untouched)")

            override fun syncAutomaticBadges(monthToCrown: String?) =
                onNotify("Preview only: Synced verified auto-awards locally (DB untouched)")
        }
}
