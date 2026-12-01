package com.example.preview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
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
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant
import kotlinx.coroutines.launch

enum class PreviewCategory(val label: String) {
    ALL("All"),
    PLAYER("Player"),
    PROPOSED("Proposed"),
    ADMIN("Admin-Only")
}

enum class PreviewOrigin(val badgeText: String, val badgeColor: Color) {
    EXISTING("EXISTING", SrmSuccess),
    PROPOSED("PROPOSED", Color(0xFFFFD54F)),
    ADMIN("ADMIN ONLY", SrmPrimary)
}

enum class PreviewScreenEntry(
    val title: String,
    val subtitle: String,
    val category: PreviewCategory,
    val origin: PreviewOrigin
) {
    SPLASH("Splash Screen", "Animated arena launch crest & loading pulse", PreviewCategory.PROPOSED, PreviewOrigin.PROPOSED),
    LOGIN("Login", "Email & password authentication entry", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    REGISTER("Player Registration", "Compulsory camera/gallery photo, FF UID, mobile & squad role", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    HOME("Home Dashboard", "Hero carousel, Top 10 Players, Tournaments & Announcements", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    PROFILE("Player Profile", "Owner profile, private info, badges, edit details & My Team", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    PUBLIC_PROFILE("Public Player Profile", "Visitor-safe performance card, badges & match history", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    PERFORMANCE_CARD("Performance Card Tiers", "Gold, Silver & Bronze visual cards with read-only official stats", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    ACHIEVEMENT_BADGES("Achievement Badges (All 8)", "PRO flame/spark crest + 7 prestige badges & collection grid", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    LEADERBOARD("Leaderboard (All Time / Monthly)", "Verified standings with monthly YYYY-MM & All-Time filter chips", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    TEAMS("Teams Directory", "Squad cards with tags, rosters & captain markers", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    TEAM_DETAIL("Team Details", "Squad dossier, combined stats, 4-slot roster & tournament entries", PreviewCategory.PROPOSED, PreviewOrigin.PROPOSED),
    CREATE_TEAM("Create Team", "Captain squad creation form", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    JOIN_TEAM("Join Team", "Search & join open squads (<4 members)", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    TOURNAMENTS("Tournament List", "Live, Upcoming & Completed filterable tournament cards", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    TOURNAMENT_DETAIL("Tournament Details", "Hero banner, approval status, countdowns, matches & verified results", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    TOURNAMENT_REGISTER("Tournament Registration", "Format rules (BR Solo / Duo=2 / Squad=4) & pending approval submit", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    JOINED_MATCHES("Joined Matches & Proof Upload", "My registered tournaments, live countdowns, room lock & proof submission", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    ALL_MATCHES("All Matches Schedule", "Global match timetable across tournaments with Room shortcuts", PreviewCategory.PROPOSED, PreviewOrigin.PROPOSED),
    MATCH_ROOM_UNLOCKED("Match Room (Confirmed + Open FF)", "Live countdown, copyable Room ID/Password & Open Free Fire button", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    MATCH_ROOM_PENDING("Match Room (Pending/Rejected Gate)", "Credential block shown to unapproved/pending player registrations", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    MATCH_ROOM_LOCKED("Match Room (Guest Locked Gate)", "Locked credential prompt shown to non-logged-in users", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    MATCH_RESULTS("Match Results & History", "Booyah #1 spotlight & ranked kill/placement breakdown", PreviewCategory.PROPOSED, PreviewOrigin.PROPOSED),
    ANNOUNCEMENTS("Announcements", "Official news & event updates feed", PreviewCategory.PLAYER, PreviewOrigin.EXISTING),
    SETTINGS("Settings", "Notification alerts, badge performance toggle & privacy summary", PreviewCategory.PROPOSED, PreviewOrigin.PROPOSED),
    ADMIN_PLAYERS("Admin · Players", "Player roster, SRM IDs, tiers & role toggle", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_BADGES("Admin · Badges", "Search players, award/revoke 8 badges, auto-sync & rules", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_TEAMS("Admin · Teams", "Manage registered squads & remove teams", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_TOURNAMENTS("Admin · Tournaments", "Create events, status dropdown & registration approve/reject", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_BANNERS("Admin · Banners", "Edit & preview tournament hero banner URLs", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_MATCHES("Admin · Matches & Rooms", "Create matches, countdowns & publish Room ID/Password", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_RESULTS("Admin · Results & Verification", "Filter Pending/Verified/Rejected, player search picker, proof viewer & Verify/Reject", PreviewCategory.ADMIN, PreviewOrigin.ADMIN),
    ADMIN_NEWS("Admin · News", "Publish, draft & delete announcements", PreviewCategory.ADMIN, PreviewOrigin.ADMIN)
}

@Composable
fun DebugPreviewGalleryRoot(
    onExitGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedScreen by remember { mutableStateOf<PreviewScreenEntry?>(null) }
    var focusedPlayerId by remember { mutableStateOf(PreviewSampleData.PLAYER_BLAZE) }
    var focusedTournamentId by remember { mutableStateOf(PreviewSampleData.TOURNAMENT_LIVE) }
    var focusedMatchId by remember { mutableStateOf(PreviewSampleData.MATCH_FINAL_1) }
    var focusedTeamId by remember { mutableStateOf(PreviewSampleData.TEAM_PHX) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showPreviewToast: (String) -> Unit = remember {
        { msg ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    BackHandler(enabled = true) {
        if (selectedScreen != null) {
            selectedScreen = null
        } else {
            onExitGallery()
        }
    }

    val adminState = PreviewSampleData.adminPreviewState
    val guestState = PreviewSampleData.unauthenticatedPreviewState
    val adminActions = remember(showPreviewToast) {
        PreviewSampleData.previewAdminActions(showPreviewToast)
    }

    Scaffold(
        containerColor = SrmBackground,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SrmSurfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    actionColor = SrmPrimary
                )
            }
        },
        topBar = {
            DebugGalleryHeaderBar(
                selectedScreen = selectedScreen,
                onBackToCatalog = { selectedScreen = null },
                onPrevScreen = {
                    val current = selectedScreen ?: return@DebugGalleryHeaderBar
                    val entries = PreviewScreenEntry.entries
                    val prevIdx = (current.ordinal - 1 + entries.size) % entries.size
                    selectedScreen = entries[prevIdx]
                },
                onNextScreen = {
                    val current = selectedScreen ?: return@DebugGalleryHeaderBar
                    val entries = PreviewScreenEntry.entries
                    val nextIdx = (current.ordinal + 1) % entries.size
                    selectedScreen = entries[nextIdx]
                },
                onCloseGallery = onExitGallery
            )
        },
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val active = selectedScreen
            if (active == null) {
                DebugGalleryCatalog(
                    onOpenScreen = { entry ->
                        focusedPlayerId = PreviewSampleData.PLAYER_BLAZE
                        focusedTournamentId = PreviewSampleData.TOURNAMENT_LIVE
                        focusedMatchId = PreviewSampleData.MATCH_FINAL_1
                        focusedTeamId = PreviewSampleData.TEAM_PHX
                        selectedScreen = entry
                    }
                )
            } else {
                when (active) {
                    PreviewScreenEntry.SPLASH -> ProposedSplashScreen(
                        onEnterArena = { selectedScreen = PreviewScreenEntry.HOME }
                    )
                    PreviewScreenEntry.LOGIN -> LoginScreen(
                        isBusy = false,
                        onLogin = { email, _ ->
                            showPreviewToast("Preview only: Logged in as $email (DB untouched)")
                            selectedScreen = PreviewScreenEntry.PROFILE
                        },
                        onNavigateToRegister = { selectedScreen = PreviewScreenEntry.REGISTER }
                    )
                    PreviewScreenEntry.REGISTER -> RegisterScreen(
                        isBusy = false,
                        onShowError = showPreviewToast,
                        onRegister = { _, _, _, _, ign, _, _, _, _, _ ->
                            showPreviewToast("Preview only: Registered $ign (DB untouched)")
                            selectedScreen = PreviewScreenEntry.PROFILE
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN }
                    )
                    PreviewScreenEntry.HOME -> HomeScreen(
                        state = adminState,
                        onRetrySync = { showPreviewToast("Preview mode: using in-memory sample data") },
                        onNavigateToTournaments = { selectedScreen = PreviewScreenEntry.TOURNAMENTS },
                        onNavigateToTournament = { id ->
                            focusedTournamentId = id
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToJoinedMatches = { selectedScreen = PreviewScreenEntry.JOINED_MATCHES },
                        onNavigateToCreateTeam = { selectedScreen = PreviewScreenEntry.CREATE_TEAM },
                        onNavigateToLeaderboard = { selectedScreen = PreviewScreenEntry.LEADERBOARD },
                        onNavigateToAnnouncements = { selectedScreen = PreviewScreenEntry.ANNOUNCEMENTS },
                        onNavigateToPublicProfile = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.PROFILE -> ProfileScreen(
                        state = adminState,
                        isBusy = false,
                        onShowError = showPreviewToast,
                        onShowMessage = showPreviewToast,
                        onUploadAvatar = { showPreviewToast("Preview only: Photo upload simulated (DB untouched)") },
                        onSaveProfile = { _, ign, _, role, _ ->
                            showPreviewToast("Preview only: Saved $ign ($role) locally")
                        },
                        onLeaveTeam = { showPreviewToast("Preview only: Captains cannot leave their own team") },
                        onLogout = {
                            showPreviewToast("Preview only: Logged out")
                            selectedScreen = PreviewScreenEntry.LOGIN
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onNavigateToCreateTeam = { selectedScreen = PreviewScreenEntry.CREATE_TEAM },
                        onNavigateToJoinTeam = { selectedScreen = PreviewScreenEntry.JOIN_TEAM },
                        onNavigateToJoinedMatches = { selectedScreen = PreviewScreenEntry.JOINED_MATCHES },
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.PUBLIC_PROFILE -> Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SrmSurfaceVariant)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            listOf(
                                PreviewSampleData.PLAYER_BLAZE to "BLAZE (PRO+4)",
                                PreviewSampleData.PLAYER_NOVA to "NOVA (IGL)",
                                PreviewSampleData.PLAYER_VIPER to "VIPER (SNIPER)",
                                PreviewSampleData.PLAYER_REX to "REX (SUPPORT)",
                                PreviewSampleData.PLAYER_ACE to "ACE (NO PHOTO)"
                            ).forEach { (pid, label) ->
                                FilterChip(
                                    selected = focusedPlayerId == pid,
                                    onClick = { focusedPlayerId = pid },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SrmPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = SrmSurface,
                                        labelColor = SrmMutedText
                                    ),
                                    border = null
                                )
                            }
                        }
                        PublicProfileScreen(
                            playerId = focusedPlayerId,
                            state = adminState,
                            onShowMessage = showPreviewToast,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PreviewScreenEntry.PERFORMANCE_CARD -> PerformanceCardsShowcaseScreen(state = adminState)
                    PreviewScreenEntry.ACHIEVEMENT_BADGES -> BadgesShowcaseScreen(state = adminState)
                    PreviewScreenEntry.LEADERBOARD -> LeaderboardScreen(
                        state = adminState,
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.TEAMS -> TeamsScreen(
                        state = adminState,
                        onCreateTeamClick = { selectedScreen = PreviewScreenEntry.CREATE_TEAM },
                        onJoinTeamClick = { selectedScreen = PreviewScreenEntry.JOIN_TEAM },
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.TEAM_DETAIL -> ProposedTeamDetailScreen(
                        teamId = focusedTeamId,
                        state = adminState,
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        },
                        onTournamentClick = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onActionMessage = showPreviewToast
                    )
                    PreviewScreenEntry.CREATE_TEAM -> CreateTeamScreen(
                        state = adminState.copy(teamMembers = emptyList()),
                        isBusy = false,
                        onCreateTeam = { name, tag, _ ->
                            showPreviewToast("Preview only: Created [$tag] $name locally")
                            selectedScreen = PreviewScreenEntry.TEAM_DETAIL
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onNavigateToProfile = { selectedScreen = PreviewScreenEntry.PROFILE }
                    )
                    PreviewScreenEntry.JOIN_TEAM -> JoinTeamScreen(
                        state = adminState.copy(teamMembers = adminState.teamMembers.filter { it.playerId != adminState.currentUserId }),
                        isBusy = false,
                        onJoinTeam = {
                            showPreviewToast("Preview only: Joined squad locally (DB untouched)")
                            selectedScreen = PreviewScreenEntry.PROFILE
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onNavigateToProfile = { selectedScreen = PreviewScreenEntry.PROFILE }
                    )
                    PreviewScreenEntry.TOURNAMENTS -> TournamentsScreen(
                        state = adminState,
                        onSelectTournament = { id ->
                            focusedTournamentId = id
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToJoinedMatches = { selectedScreen = PreviewScreenEntry.JOINED_MATCHES }
                    )
                    PreviewScreenEntry.TOURNAMENT_DETAIL -> TournamentDetailScreen(
                        tournamentId = focusedTournamentId,
                        state = adminState,
                        onBackToTournaments = { selectedScreen = PreviewScreenEntry.TOURNAMENTS },
                        onRegisterClick = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_REGISTER
                        },
                        onMatchRoomClick = { mid ->
                            focusedMatchId = mid
                            selectedScreen = PreviewScreenEntry.MATCH_ROOM_UNLOCKED
                        },
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.TOURNAMENT_REGISTER -> TournamentRegisterScreen(
                        tournamentId = PreviewSampleData.TOURNAMENT_SOLO,
                        state = adminState,
                        isBusy = false,
                        onConfirmRegister = {
                            showPreviewToast("Preview only: Submitted pending registration (DB untouched)")
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onNavigateToCreateTeam = { selectedScreen = PreviewScreenEntry.CREATE_TEAM },
                        onNavigateToJoinTeam = { selectedScreen = PreviewScreenEntry.JOIN_TEAM }
                    )
                    PreviewScreenEntry.JOINED_MATCHES -> JoinedMatchesScreen(
                        state = adminState,
                        isBusy = false,
                        onShowError = showPreviewToast,
                        onSubmitResult = { _, placement, kills, proofBytes, onSuccess ->
                            val sizeLabel = proofBytes?.size ?: 0
                            showPreviewToast("Preview only: Submitted #$placement / $kills kills with proof (${sizeLabel}B) as PENDING")
                            onSuccess()
                        },
                        onOpenMatchRoom = { mid ->
                            focusedMatchId = mid
                            selectedScreen = if (mid == PreviewSampleData.MATCH_SOLO_1) {
                                PreviewScreenEntry.MATCH_ROOM_PENDING
                            } else {
                                PreviewScreenEntry.MATCH_ROOM_UNLOCKED
                            }
                        },
                        onOpenTournament = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onBrowseTournaments = { selectedScreen = PreviewScreenEntry.TOURNAMENTS },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN }
                    )
                    PreviewScreenEntry.ALL_MATCHES -> ProposedAllMatchesScreen(
                        state = adminState,
                        onOpenMatchRoom = { mid ->
                            focusedMatchId = mid
                            selectedScreen = PreviewScreenEntry.MATCH_ROOM_UNLOCKED
                        },
                        onOpenTournament = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        }
                    )
                    PreviewScreenEntry.MATCH_ROOM_UNLOCKED -> MatchRoomScreen(
                        matchId = focusedMatchId,
                        state = adminState,
                        fetchRoom = { id -> PreviewSampleData.sampleMatchRooms[id] },
                        onCopied = showPreviewToast,
                        onNavigateToTournament = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN }
                    )
                    PreviewScreenEntry.MATCH_ROOM_PENDING -> MatchRoomScreen(
                        matchId = PreviewSampleData.MATCH_FINAL_1,
                        state = PreviewSampleData.playerPreviewState.copy(
                            currentUserId = PreviewSampleData.PLAYER_ACE,
                            currentUserEmail = "ace.rookie@campus.edu"
                        ),
                        fetchRoom = { null },
                        onCopied = showPreviewToast,
                        onNavigateToTournament = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN }
                    )
                    PreviewScreenEntry.MATCH_ROOM_LOCKED -> MatchRoomScreen(
                        matchId = PreviewSampleData.MATCH_FINAL_1,
                        state = guestState,
                        fetchRoom = { null },
                        onCopied = showPreviewToast,
                        onNavigateToTournament = { tid ->
                            focusedTournamentId = tid
                            selectedScreen = PreviewScreenEntry.TOURNAMENT_DETAIL
                        },
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN }
                    )
                    PreviewScreenEntry.MATCH_RESULTS -> ProposedMatchResultsScreen(
                        state = adminState,
                        onPlayerClick = { pid ->
                            focusedPlayerId = pid
                            selectedScreen = PreviewScreenEntry.PUBLIC_PROFILE
                        }
                    )
                    PreviewScreenEntry.ANNOUNCEMENTS -> AnnouncementsScreen(state = adminState)
                    PreviewScreenEntry.SETTINGS -> ProposedSettingsScreen(
                        state = adminState,
                        onActionMessage = showPreviewToast,
                        onOpenProfile = { selectedScreen = PreviewScreenEntry.PROFILE }
                    )
                    PreviewScreenEntry.ADMIN_PLAYERS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 0
                    )
                    PreviewScreenEntry.ADMIN_BADGES -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 1
                    )
                    PreviewScreenEntry.ADMIN_TEAMS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 2
                    )
                    PreviewScreenEntry.ADMIN_TOURNAMENTS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 3
                    )
                    PreviewScreenEntry.ADMIN_BANNERS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 4
                    )
                    PreviewScreenEntry.ADMIN_MATCHES -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        initialTabIndex = 5
                    )
                    PreviewScreenEntry.ADMIN_RESULTS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onShowError = showPreviewToast,
                        initialTabIndex = 6
                    )
                    PreviewScreenEntry.ADMIN_NEWS -> AdminScreenContent(
                        state = adminState,
                        isBusy = false,
                        actions = adminActions,
                        onNavigateToLogin = { selectedScreen = PreviewScreenEntry.LOGIN },
                        onShowError = showPreviewToast,
                        initialTabIndex = 7
                    )
                }
            }
        }
    }
}

@Composable
private fun DebugGalleryHeaderBar(
    selectedScreen: PreviewScreenEntry?,
    onBackToCatalog: () -> Unit,
    onPrevScreen: () -> Unit,
    onNextScreen: () -> Unit,
    onCloseGallery: () -> Unit
) {
    Surface(
        color = Color(0xFF1F0C0D),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                if (selectedScreen != null) {
                    IconButton(onClick = onBackToCatalog) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to preview list",
                            tint = Color.White
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.Preview,
                        contentDescription = null,
                        tint = SrmPrimary,
                        modifier = Modifier.padding(start = 8.dp, end = 4.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedScreen?.title?.uppercase() ?: "DEBUG PREVIEW GALLERY",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedScreen != null) {
                            "${selectedScreen.ordinal + 1}/${PreviewScreenEntry.entries.size} · ${selectedScreen.origin.badgeText} · SAMPLE DATA"
                        } else {
                            "DEBUG ONLY · IN-MEMORY SAMPLE DATA · SUPABASE UNTOUCHED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD54F),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedScreen != null) {
                    IconButton(onClick = onPrevScreen, modifier = Modifier.testTag("preview_prev_btn")) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous screen", tint = Color.White)
                    }
                    IconButton(onClick = onNextScreen, modifier = Modifier.testTag("preview_next_btn")) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Next screen", tint = Color.White)
                    }
                }

                IconButton(onClick = onCloseGallery, modifier = Modifier.testTag("preview_close_btn")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close debug gallery", tint = Color.White)
                }
            }
            HorizontalDivider(color = SrmPrimary.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun DebugGalleryCatalog(
    onOpenScreen: (PreviewScreenEntry) -> Unit
) {
    var category by remember { mutableStateOf(PreviewCategory.ALL) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(category, search) {
        val q = search.trim()
        PreviewScreenEntry.entries.filter { item ->
            (category == PreviewCategory.ALL || item.category == category) &&
                (q.isEmpty() || item.title.contains(q, true) || item.subtitle.contains(q, true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Pre-APK Design Inspection",
                title = "All App Screens (${PreviewScreenEntry.entries.size})",
                subtitle = "Tap any screen to inspect layout, typography, colors, images, and navigation using in-memory sample data."
            )

            SrmTextField(
                value = search,
                onValueChange = { search = it },
                label = "Filter screens",
                placeholder = "Search Home, Admin, Splash, Badges, Room...",
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                PreviewCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = {
                            Text(
                                text = cat.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SrmPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = SrmSurfaceVariant,
                            labelColor = SrmMutedText
                        ),
                        border = null
                    )
                }
            }
        }

        itemsIndexed(filtered, key = { _, e -> e.name }) { _, entry ->
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (entry.origin == PreviewOrigin.PROPOSED) {
                        Color(0xFFFFD54F).copy(alpha = 0.45f)
                    } else {
                        SrmBorder
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenScreen(entry) }
                    .testTag("preview_item_${entry.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                color = entry.origin.badgeColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, entry.origin.badgeColor.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    if (entry.origin == PreviewOrigin.ADMIN) {
                                        Icon(
                                            imageVector = Icons.Filled.Shield,
                                            contentDescription = null,
                                            tint = entry.origin.badgeColor,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Text(
                                        text = entry.origin.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = entry.origin.badgeColor
                                    )
                                }
                            }
                        }
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open ${entry.title}",
                        tint = SrmPrimary
                    )
                }
            }
        }
    }
}
