package com.example.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.screens.AdminScreenContent
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.CreateTeamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoinTeamScreen
import com.example.ui.screens.JoinedMatchesScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MatchRoomScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.TeamsScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.TournamentRegisterScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.SrmEsportsTheme

// Android Studio @Preview composables for every existing & proposed screen (Debug build only).

@Preview(name = "01. Splash Screen (Proposed)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewSplashScreen() {
    SrmEsportsTheme { ProposedSplashScreen(onEnterArena = {}) }
}

@Preview(name = "02. Login Screen", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewLoginScreen() {
    SrmEsportsTheme { LoginScreen(isBusy = false, onLogin = { _, _ -> }, onNavigateToRegister = {}) }
}

@Preview(name = "03. Player Registration Screen", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewRegisterScreen() {
    SrmEsportsTheme {
        RegisterScreen(
            isBusy = false,
            onShowError = {},
            onRegister = { _, _, _, _, _, _, _, _, _, _ -> },
            onNavigateToLogin = {}
        )
    }
}

@Preview(name = "04. Home Dashboard", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewHomeScreen() {
    SrmEsportsTheme {
        HomeScreen(
            state = PreviewSampleData.adminPreviewState,
            onRetrySync = {},
            onNavigateToTournaments = {},
            onNavigateToTournament = {},
            onNavigateToCreateTeam = {},
            onNavigateToLeaderboard = {},
            onNavigateToAnnouncements = {},
            onNavigateToPublicProfile = {}
        )
    }
}

@Preview(name = "05. Player Profile (Owner)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewProfileScreen() {
    SrmEsportsTheme {
        ProfileScreen(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            onShowError = {},
            onShowMessage = {},
            onUploadAvatar = {},
            onSaveProfile = { _, _, _, _, _ -> },
            onLeaveTeam = {},
            onLogout = {},
            onNavigateToLogin = {},
            onNavigateToCreateTeam = {},
            onNavigateToJoinTeam = {},
            onPlayerClick = {}
        )
    }
}

@Preview(name = "06. Public Player Profile", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewPublicProfileScreen() {
    SrmEsportsTheme {
        PublicProfileScreen(
            playerId = PreviewSampleData.PLAYER_BLAZE,
            state = PreviewSampleData.adminPreviewState,
            onShowMessage = {}
        )
    }
}

@Preview(name = "07. Performance Cards (Gold/Silver/Bronze)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewPerformanceCards() {
    SrmEsportsTheme { PerformanceCardsShowcaseScreen(state = PreviewSampleData.adminPreviewState) }
}

@Preview(name = "08. Achievement Badges (All 8)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAchievementBadges() {
    SrmEsportsTheme { BadgesShowcaseScreen(state = PreviewSampleData.adminPreviewState) }
}

@Preview(name = "09. Leaderboard (All Time / Monthly)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewLeaderboardScreen() {
    SrmEsportsTheme { LeaderboardScreen(state = PreviewSampleData.adminPreviewState, onPlayerClick = {}) }
}

@Preview(name = "10. Teams Directory", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewTeamsScreen() {
    SrmEsportsTheme {
        TeamsScreen(
            state = PreviewSampleData.adminPreviewState,
            onCreateTeamClick = {},
            onJoinTeamClick = {},
            onPlayerClick = {}
        )
    }
}

@Preview(name = "11. Team Details (Proposed)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewTeamDetailScreen() {
    SrmEsportsTheme {
        ProposedTeamDetailScreen(
            teamId = PreviewSampleData.TEAM_PHX,
            state = PreviewSampleData.adminPreviewState,
            onPlayerClick = {},
            onTournamentClick = {},
            onActionMessage = {}
        )
    }
}

@Preview(name = "12. Create Team", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewCreateTeamScreen() {
    SrmEsportsTheme {
        CreateTeamScreen(
            state = PreviewSampleData.adminPreviewState.copy(teamMembers = emptyList()),
            isBusy = false,
            onCreateTeam = { _, _, _ -> },
            onNavigateToLogin = {},
            onNavigateToProfile = {}
        )
    }
}

@Preview(name = "13. Join Team", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewJoinTeamScreen() {
    SrmEsportsTheme {
        JoinTeamScreen(
            state = PreviewSampleData.adminPreviewState.copy(
                teamMembers = PreviewSampleData.sampleTeamMembers.filter {
                    it.playerId != PreviewSampleData.PLAYER_BLAZE
                }
            ),
            isBusy = false,
            onJoinTeam = {},
            onNavigateToLogin = {},
            onNavigateToProfile = {}
        )
    }
}

@Preview(name = "14. Tournament List", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewTournamentsScreen() {
    SrmEsportsTheme {
        TournamentsScreen(state = PreviewSampleData.adminPreviewState, onSelectTournament = {})
    }
}

@Preview(name = "15. Tournament Details", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewTournamentDetailScreen() {
    SrmEsportsTheme {
        TournamentDetailScreen(
            tournamentId = PreviewSampleData.TOURNAMENT_LIVE,
            state = PreviewSampleData.adminPreviewState,
            onBackToTournaments = {},
            onRegisterClick = {},
            onMatchRoomClick = {},
            onPlayerClick = {}
        )
    }
}

@Preview(name = "16. Tournament Registration", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewTournamentRegisterScreen() {
    SrmEsportsTheme {
        TournamentRegisterScreen(
            tournamentId = PreviewSampleData.TOURNAMENT_UPCOMING,
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            onConfirmRegister = {},
            onNavigateToLogin = {},
            onNavigateToCreateTeam = {},
            onNavigateToJoinTeam = {}
        )
    }
}

@Preview(name = "16b. Joined Matches & Proof Upload", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewJoinedMatchesScreen() {
    SrmEsportsTheme {
        JoinedMatchesScreen(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            onShowError = {},
            onSubmitResult = { _, _, _, _, _ -> },
            onOpenMatchRoom = {},
            onOpenTournament = {},
            onBrowseTournaments = {},
            onNavigateToLogin = {}
        )
    }
}

@Preview(name = "17. All Matches Schedule (Proposed)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAllMatchesScreen() {
    SrmEsportsTheme {
        ProposedAllMatchesScreen(
            state = PreviewSampleData.adminPreviewState,
            onOpenMatchRoom = {},
            onOpenTournament = {}
        )
    }
}

@Preview(name = "18. Match Room (Unlocked)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewMatchRoomUnlocked() {
    SrmEsportsTheme {
        MatchRoomScreen(
            matchId = PreviewSampleData.MATCH_FINAL_1,
            state = PreviewSampleData.adminPreviewState,
            fetchRoom = { PreviewSampleData.sampleMatchRooms[PreviewSampleData.MATCH_FINAL_1] },
            onCopied = {},
            onNavigateToTournament = {},
            onNavigateToLogin = {}
        )
    }
}

@Preview(name = "19a. Match Room (Pending Registration Gate)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewMatchRoomPending() {
    SrmEsportsTheme {
        MatchRoomScreen(
            matchId = PreviewSampleData.MATCH_FINAL_1,
            state = PreviewSampleData.playerPreviewState.copy(
                currentUserId = PreviewSampleData.PLAYER_ACE
            ),
            fetchRoom = { null },
            onCopied = {},
            onNavigateToTournament = {},
            onNavigateToLogin = {}
        )
    }
}

@Preview(name = "19b. Match Room (Guest Locked Gate)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewMatchRoomLocked() {
    SrmEsportsTheme {
        MatchRoomScreen(
            matchId = PreviewSampleData.MATCH_FINAL_1,
            state = PreviewSampleData.unauthenticatedPreviewState,
            fetchRoom = { null },
            onCopied = {},
            onNavigateToTournament = {},
            onNavigateToLogin = {}
        )
    }
}

@Preview(name = "20. Match Results (Proposed)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewMatchResultsScreen() {
    SrmEsportsTheme {
        ProposedMatchResultsScreen(state = PreviewSampleData.adminPreviewState, onPlayerClick = {})
    }
}

@Preview(name = "21. Announcements", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAnnouncementsScreen() {
    SrmEsportsTheme { AnnouncementsScreen(state = PreviewSampleData.adminPreviewState) }
}

@Preview(name = "22. Settings (Proposed)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewSettingsScreen() {
    SrmEsportsTheme {
        ProposedSettingsScreen(
            state = PreviewSampleData.adminPreviewState,
            onActionMessage = {},
            onOpenProfile = {}
        )
    }
}

@Preview(name = "23. Admin · Players", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminPlayers() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 0
        )
    }
}

@Preview(name = "24. Admin · Badges", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminBadges() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 1
        )
    }
}

@Preview(name = "25. Admin · Teams", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminTeams() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 2
        )
    }
}

@Preview(name = "26. Admin · Tournaments", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminTournaments() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 3
        )
    }
}

@Preview(name = "27. Admin · Banners", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminBanners() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 4
        )
    }
}

@Preview(name = "28. Admin · Matches & Rooms", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminMatches() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 5
        )
    }
}

@Preview(name = "29. Admin · Results", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminResults() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 6
        )
    }
}

@Preview(name = "30. Admin · News", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewAdminNews() {
    SrmEsportsTheme {
        AdminScreenContent(
            state = PreviewSampleData.adminPreviewState,
            isBusy = false,
            actions = PreviewSampleData.previewAdminActions(),
            onNavigateToLogin = {},
            initialTabIndex = 7
        )
    }
}

@Preview(name = "00. Debug Preview Gallery Catalog", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun PreviewDebugGalleryCatalog() {
    SrmEsportsTheme { DebugPreviewGalleryRoot(onExitGallery = {}) }
}
