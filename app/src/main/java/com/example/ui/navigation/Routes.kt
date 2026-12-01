package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data object Tournaments : AppRoute
    @Serializable data class TournamentDetail(val id: String) : AppRoute
    @Serializable data class TournamentRegister(val id: String) : AppRoute
    @Serializable data class MatchRoom(val matchId: String) : AppRoute
    @Serializable data object JoinedMatches : AppRoute
    @Serializable data object Teams : AppRoute
    @Serializable data object CreateTeam : AppRoute
    @Serializable data object JoinTeam : AppRoute
    @Serializable data object Leaderboard : AppRoute
    @Serializable data object Announcements : AppRoute
    @Serializable data object Login : AppRoute
    @Serializable data object Register : AppRoute
    @Serializable data object Profile : AppRoute
    @Serializable data class PublicProfile(val playerId: String) : AppRoute
    @Serializable data object Admin : AppRoute
}
