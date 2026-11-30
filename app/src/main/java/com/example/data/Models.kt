package com.example.data

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    COMPLETED("Completed")
}

enum class TournamentMode(val label: String) {
    SOLO("Solo"),
    DUO("Duo"),
    SQUAD("Squad")
}

enum class PlayerRole {
    PLAYER,
    ADMIN
}

data class Banner(
    val id: String,
    val title: String,
    val subtitle: String,
    val image: String,
    val ctaLabel: String,
    val ctaTo: String
)

data class Room(
    val roomId: String,
    val password: String,
    val map: String,
    val startTime: String
)

data class Tournament(
    val id: String,
    val name: String,
    val mode: TournamentMode,
    val map: String,
    val prizePool: Int,
    val entryFee: Int,
    val date: String,
    val slots: Int,
    val teamIds: List<String>,
    val status: TournamentStatus,
    val rules: List<String>,
    val room: Room? = null
)

data class Team(
    val id: String,
    val name: String,
    val tag: String,
    val captainId: String,
    val memberIds: List<String>,
    val joinCode: String
)

data class Player(
    val id: String,
    val name: String,
    val email: String,
    val ign: String,
    val uid: String,
    val teamId: String? = null,
    val role: PlayerRole = PlayerRole.PLAYER
)

data class MatchResult(
    val id: String,
    val tournamentId: String,
    val teamId: String,
    val placement: Int,
    val kills: Int
)

data class Announcement(
    val id: String,
    val title: String,
    val body: String,
    val date: String,
    val pinned: Boolean
)

data class LeaderboardRow(
    val teamId: String,
    val points: Int,
    val kills: Int,
    val wins: Int,
    val matches: Int
)
