package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.ActionResult
import com.example.data.PlayerRole
import com.example.ui.SrmViewModel
import com.example.ui.components.SrmLogo
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.CreateTeamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoinTeamScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MatchRoomScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.TeamsScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.TournamentRegisterScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.SrmAccent
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmEsportsTheme
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SrmEsportsTheme {
                SrmEsportsRoot()
            }
        }
    }
}

private data class TopLevelNavItem(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(AppRoute.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelNavItem(AppRoute.Tournaments, "Events", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopLevelNavItem(AppRoute.Teams, "Teams", Icons.Filled.Groups, Icons.Outlined.Groups),
    TopLevelNavItem(AppRoute.Leaderboard, "Ranks", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    TopLevelNavItem(AppRoute.Announcements, "News", Icons.Filled.Campaign, Icons.Outlined.Campaign)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SrmEsportsRoot(
    viewModel: SrmViewModel = viewModel(factory = SrmViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg.text)
        }
    }

    val isTopLevel = currentDestination?.let { dest ->
        topLevelDestinations.any { dest.hasRoute(it.route::class) }
    } ?: true

    val navigateTopLevel: (AppRoute) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val user = state.currentUser

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        val useRail = maxWidth >= 720.dp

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
                Surface(color = SrmBackground.copy(alpha = 0.94f)) {
                    Box {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            navigationIcon = {
                                if (!isTopLevel) {
                                    IconButton(
                                        onClick = { navController.popBackStack() },
                                        modifier = Modifier.testTag("nav_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                }
                            },
                            title = {
                                SrmLogo(onClick = { navigateTopLevel(AppRoute.Home) })
                            },
                            actions = {
                                if (user?.role == PlayerRole.ADMIN) {
                                    TextButton(
                                        onClick = { navController.navigate(AppRoute.Admin) },
                                        modifier = Modifier.testTag("topbar_admin_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Shield,
                                            contentDescription = "Admin",
                                            tint = SrmPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "ADMIN",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SrmPrimary
                                        )
                                    }
                                }
                                if (user != null) {
                                    Surface(
                                        color = SrmSurfaceVariant,
                                        shape = RoundedCornerShape(6.dp),
                                        onClick = { navController.navigate(AppRoute.Profile) },
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .testTag("topbar_profile_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = "Profile",
                                                tint = SrmPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = user.ign,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                } else {
                                    TextButton(
                                        onClick = { navController.navigate(AppRoute.Login) },
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .testTag("topbar_login_button")
                                    ) {
                                        Text(
                                            text = "LOG IN",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SrmPrimary
                                        )
                                    }
                                }
                            }
                        )
                        HorizontalDivider(
                            color = SrmBorder,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SrmSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SrmPrimary,
                                    selectedTextColor = SrmPrimary,
                                    indicatorColor = SrmAccent,
                                    unselectedIconColor = SrmMutedText,
                                    unselectedTextColor = SrmMutedText
                                ),
                                modifier = Modifier.testTag("bottom_nav_${item.label.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SrmSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SrmPrimary,
                                    selectedTextColor = SrmPrimary,
                                    indicatorColor = SrmAccent,
                                    unselectedIconColor = SrmMutedText,
                                    unselectedTextColor = SrmMutedText
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoute.Home,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<AppRoute.Home> {
                        HomeScreen(
                            state = state,
                            onNavigateToTournaments = { navigateTopLevel(AppRoute.Tournaments) },
                            onNavigateToTournament = { id -> navController.navigate(AppRoute.TournamentDetail(id)) },
                            onNavigateToCreateTeam = { navController.navigate(AppRoute.CreateTeam) },
                            onNavigateToLeaderboard = { navigateTopLevel(AppRoute.Leaderboard) },
                            onNavigateToAnnouncements = { navigateTopLevel(AppRoute.Announcements) },
                            onBannerCta = { ctaTo ->
                                when {
                                    ctaTo.contains("teams/create") -> navController.navigate(AppRoute.CreateTeam)
                                    ctaTo.contains("teams") -> navigateTopLevel(AppRoute.Teams)
                                    ctaTo.contains("leaderboard") -> navigateTopLevel(AppRoute.Leaderboard)
                                    ctaTo.contains("announcements") -> navigateTopLevel(AppRoute.Announcements)
                                    else -> navigateTopLevel(AppRoute.Tournaments)
                                }
                            }
                        )
                    }

                    composable<AppRoute.Tournaments> {
                        TournamentsScreen(
                            state = state,
                            onSelectTournament = { id -> navController.navigate(AppRoute.TournamentDetail(id)) }
                        )
                    }

                    composable<AppRoute.TournamentDetail> { entry ->
                        val route = entry.toRoute<AppRoute.TournamentDetail>()
                        TournamentDetailScreen(
                            tournamentId = route.id,
                            state = state,
                            onBackToTournaments = { navigateTopLevel(AppRoute.Tournaments) },
                            onRegisterClick = { id -> navController.navigate(AppRoute.TournamentRegister(id)) },
                            onMatchRoomClick = { id -> navController.navigate(AppRoute.MatchRoom(id)) }
                        )
                    }

                    composable<AppRoute.TournamentRegister> { entry ->
                        val route = entry.toRoute<AppRoute.TournamentRegister>()
                        TournamentRegisterScreen(
                            tournamentId = route.id,
                            state = state,
                            onConfirmRegister = { id ->
                                val res = viewModel.registerTeamForTournament(id)
                                if (res is ActionResult.Success) {
                                    navController.popBackStack()
                                }
                            },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) },
                            onNavigateToCreateTeam = { navController.navigate(AppRoute.CreateTeam) },
                            onNavigateToJoinTeam = { navController.navigate(AppRoute.JoinTeam) }
                        )
                    }

                    composable<AppRoute.MatchRoom> { entry ->
                        val route = entry.toRoute<AppRoute.MatchRoom>()
                        MatchRoomScreen(
                            tournamentId = route.id,
                            state = state,
                            onCopied = { msg -> viewModel.showMessage(msg) },
                            onNavigateToTournament = { id -> navController.navigate(AppRoute.TournamentDetail(id)) },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) }
                        )
                    }

                    composable<AppRoute.Teams> {
                        TeamsScreen(
                            state = state,
                            onCreateTeamClick = { navController.navigate(AppRoute.CreateTeam) },
                            onJoinTeamClick = { navController.navigate(AppRoute.JoinTeam) }
                        )
                    }

                    composable<AppRoute.CreateTeam> {
                        CreateTeamScreen(
                            state = state,
                            onCreateTeam = { name, tag ->
                                val res = viewModel.createTeam(name, tag)
                                if (res is ActionResult.Success) {
                                    navController.navigate(AppRoute.Profile) {
                                        popUpTo(AppRoute.CreateTeam) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) },
                            onNavigateToProfile = { navController.navigate(AppRoute.Profile) }
                        )
                    }

                    composable<AppRoute.JoinTeam> {
                        JoinTeamScreen(
                            state = state,
                            onJoinTeam = { code ->
                                val res = viewModel.joinTeam(code)
                                if (res is ActionResult.Success) {
                                    navController.navigate(AppRoute.Profile) {
                                        popUpTo(AppRoute.JoinTeam) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) },
                            onNavigateToProfile = { navController.navigate(AppRoute.Profile) }
                        )
                    }

                    composable<AppRoute.Leaderboard> {
                        LeaderboardScreen(state = state)
                    }

                    composable<AppRoute.Announcements> {
                        AnnouncementsScreen(state = state)
                    }

                    composable<AppRoute.Login> {
                        LoginScreen(
                            onLogin = { email, password ->
                                val res = viewModel.login(email, password)
                                if (res is ActionResult.Success) {
                                    val target = if (res.navigateTo == "admin") AppRoute.Admin else AppRoute.Profile
                                    navController.navigate(target) {
                                        popUpTo(AppRoute.Login) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToRegister = { navController.navigate(AppRoute.Register) }
                        )
                    }

                    composable<AppRoute.Register> {
                        RegisterScreen(
                            onRegister = { name, email, password, ign, uid ->
                                val res = viewModel.registerPlayer(name, email, password, ign, uid)
                                if (res is ActionResult.Success) {
                                    navController.navigate(AppRoute.Profile) {
                                        popUpTo(AppRoute.Register) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) }
                        )
                    }

                    composable<AppRoute.Profile> {
                        ProfileScreen(
                            state = state,
                            onSaveProfile = { ign, uid -> viewModel.updateProfile(ign, uid) },
                            onLeaveTeam = { viewModel.leaveTeam() },
                            onLogout = {
                                viewModel.logout()
                                navigateTopLevel(AppRoute.Home)
                            },
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) },
                            onNavigateToCreateTeam = { navController.navigate(AppRoute.CreateTeam) },
                            onNavigateToJoinTeam = { navController.navigate(AppRoute.JoinTeam) }
                        )
                    }

                    composable<AppRoute.Admin> {
                        AdminScreen(
                            state = state,
                            viewModel = viewModel,
                            onNavigateToLogin = { navController.navigate(AppRoute.Login) }
                        )
                    }
                }
            }
        }
    }
}
