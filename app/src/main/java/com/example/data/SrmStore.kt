package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SrmState(
    val banners: List<Banner> = SeedData.seedBanners,
    val tournaments: List<Tournament> = SeedData.seedTournaments,
    val teams: List<Team> = SeedData.seedTeams,
    val players: List<Player> = SeedData.seedPlayers,
    val results: List<MatchResult> = SeedData.seedResults,
    val announcements: List<Announcement> = SeedData.seedAnnouncements,
    val currentUserId: String? = null
) {
    val currentUser: Player?
        get() = players.find { it.id == currentUserId }
}

sealed interface ActionResult {
    data class Success(val message: String, val navigateTo: String? = null) : ActionResult
    data class Error(val message: String) : ActionResult
}

class SrmStore {
    private val _state = MutableStateFlow(SrmState())
    val state: StateFlow<SrmState> = _state.asStateFlow()

    fun login(email: String, password: String): ActionResult {
        val trimmed = email.trim()
        val player = _state.value.players.find { it.email.equals(trimmed, ignoreCase = true) }
        if (player == null || password.length < 6) {
            return ActionResult.Error("Invalid email or password.")
        }
        _state.update { it.copy(currentUserId = player.id) }
        val dest = if (player.role == PlayerRole.ADMIN) "admin" else "profile"
        return ActionResult.Success("Welcome back, ${player.ign}", navigateTo = dest)
    }

    fun logout() {
        _state.update { it.copy(currentUserId = null) }
    }

    fun registerPlayer(
        name: String,
        email: String,
        password: String,
        ign: String,
        ffUid: String
    ): ActionResult {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanIgn = ign.trim()
        val cleanUid = ffUid.trim()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanIgn.isEmpty()) {
            return ActionResult.Error("Please fill in all required fields.")
        }
        if (!Formatters.isValidFreeFireUid(cleanUid)) {
            return ActionResult.Error("Free Fire UID must be 8–12 digits.")
        }
        if (password.length < 6) {
            return ActionResult.Error("Password must be at least 6 characters.")
        }
        if (_state.value.players.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return ActionResult.Error("Email already registered.")
        }

        val id = Formatters.uid()
        val newPlayer = Player(
            id = id,
            name = cleanName,
            email = cleanEmail,
            ign = cleanIgn,
            uid = cleanUid,
            role = PlayerRole.PLAYER
        )
        _state.update {
            it.copy(
                players = it.players + newPlayer,
                currentUserId = id
            )
        }
        return ActionResult.Success("Account created!", navigateTo = "profile")
    }

    fun updateProfile(ign: String, ffUid: String): ActionResult {
        val user = _state.value.currentUser ?: return ActionResult.Error("Please log in first.")
        val cleanIgn = ign.trim()
        val cleanUid = ffUid.trim()
        if (cleanIgn.isEmpty()) return ActionResult.Error("In-game name is required.")
        if (!Formatters.isValidFreeFireUid(cleanUid)) {
            return ActionResult.Error("Free Fire UID must be 8–12 digits.")
        }
        _state.update { s ->
            s.copy(
                players = s.players.map { p ->
                    if (p.id == user.id) p.copy(ign = cleanIgn, uid = cleanUid) else p
                }
            )
        }
        return ActionResult.Success("Profile saved")
    }

    fun leaveTeam(): ActionResult {
        val user = _state.value.currentUser ?: return ActionResult.Error("Please log in first.")
        val team = _state.value.teams.find { it.id == user.teamId }
            ?: return ActionResult.Error("You are not in a team.")
        if (team.captainId == user.id) {
            return ActionResult.Error("Captains cannot leave their team.")
        }
        _state.update { s ->
            s.copy(
                teams = s.teams.map { t ->
                    if (t.id == team.id) t.copy(memberIds = t.memberIds.filterNot { it == user.id }) else t
                },
                players = s.players.map { p ->
                    if (p.id == user.id) p.copy(teamId = null) else p
                }
            )
        }
        return ActionResult.Success("Left ${team.name}")
    }

    fun createTeam(name: String, tag: String): ActionResult {
        val user = _state.value.currentUser ?: return ActionResult.Error("Log in to create a team.")
        if (user.teamId != null) return ActionResult.Error("You're already in a team.")
        val cleanName = name.trim()
        val cleanTag = tag.trim().uppercase()
        if (cleanName.isEmpty()) return ActionResult.Error("Team name is required.")
        if (cleanTag.length !in 2..4) return ActionResult.Error("Team tag must be 2–4 letters.")

        val id = Formatters.uid()
        val joinCode = Formatters.generateJoinCode(cleanTag)
        val team = Team(
            id = id,
            name = cleanName,
            tag = cleanTag,
            captainId = user.id,
            memberIds = listOf(user.id),
            joinCode = joinCode
        )
        _state.update { s ->
            s.copy(
                teams = s.teams + team,
                players = s.players.map { p -> if (p.id == user.id) p.copy(teamId = id) else p }
            )
        }
        return ActionResult.Success("Team created. Share join code $joinCode", navigateTo = "profile")
    }

    fun joinTeam(code: String): ActionResult {
        val user = _state.value.currentUser ?: return ActionResult.Error("Log in to join a team.")
        if (user.teamId != null) return ActionResult.Error("You're already in a team.")
        val cleanCode = code.trim().uppercase()
        val team = _state.value.teams.find { it.joinCode.equals(cleanCode, ignoreCase = true) }
            ?: return ActionResult.Error("No team with that code.")
        if (team.memberIds.size >= 4) {
            return ActionResult.Error("Team is full.")
        }
        _state.update { s ->
            s.copy(
                teams = s.teams.map { t ->
                    if (t.id == team.id) t.copy(memberIds = t.memberIds + user.id) else t
                },
                players = s.players.map { p ->
                    if (p.id == user.id) p.copy(teamId = team.id) else p
                }
            )
        }
        return ActionResult.Success("Joined ${team.name}", navigateTo = "profile")
    }

    fun registerTeamForTournament(tournamentId: String): ActionResult {
        val user = _state.value.currentUser ?: return ActionResult.Error("Log in first.")
        val team = _state.value.teams.find { it.id == user.teamId }
            ?: return ActionResult.Error("Join a team first.")
        val tournament = _state.value.tournaments.find { it.id == tournamentId }
            ?: return ActionResult.Error("Tournament not found.")

        if (tournament.teamIds.contains(team.id)) {
            return ActionResult.Error("Your team is already registered.")
        }
        if (tournament.teamIds.size >= tournament.slots) {
            return ActionResult.Error("Slots are full.")
        }
        if (team.captainId != user.id) {
            return ActionResult.Error("Only the team captain can register.")
        }
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { t ->
                    if (t.id == tournament.id) t.copy(teamIds = t.teamIds + team.id) else t
                }
            )
        }
        return ActionResult.Success("${team.name} registered!", navigateTo = "tournament_detail")
    }

    // --- Admin Banner Actions ---
    fun updateBanner(id: String, title: String? = null, subtitle: String? = null, ctaLabel: String? = null, image: String? = null) {
        _state.update { s ->
            s.copy(
                banners = s.banners.map { b ->
                    if (b.id != id) b
                    else b.copy(
                        title = title ?: b.title,
                        subtitle = subtitle ?: b.subtitle,
                        ctaLabel = ctaLabel ?: b.ctaLabel,
                        image = image ?: b.image
                    )
                }
            )
        }
    }

    fun deleteBanner(id: String) {
        _state.update { s -> s.copy(banners = s.banners.filterNot { it.id == id }) }
    }

    fun addBanner(): ActionResult {
        val newBanner = Banner(
            id = Formatters.uid(),
            title = "New banner",
            subtitle = "Describe it here",
            image = SeedData.ASSET_HERO,
            ctaLabel = "Learn more",
            ctaTo = "tournaments"
        )
        _state.update { s -> s.copy(banners = s.banners + newBanner) }
        return ActionResult.Success("Banner added")
    }

    // --- Admin Tournament Actions ---
    fun updateTournamentStatus(id: String, status: TournamentStatus) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { t ->
                    if (t.id == id) t.copy(status = status) else t
                }
            )
        }
    }

    fun updateTournamentRoom(id: String, roomId: String?, password: String?) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { t ->
                    if (t.id != id) t
                    else {
                        val current = t.room
                        val updated = Room(
                            roomId = roomId ?: (current?.roomId ?: ""),
                            password = password ?: (current?.password ?: ""),
                            map = t.map,
                            startTime = t.date
                        )
                        t.copy(room = updated)
                    }
                }
            )
        }
    }

    fun deleteTournament(id: String) {
        _state.update { s -> s.copy(tournaments = s.tournaments.filterNot { it.id == id }) }
    }

    fun createTournament(
        name: String,
        prize: String,
        fee: String,
        slots: String,
        map: String,
        date: String
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Error("Tournament name is required.")
        if (date.trim().isEmpty()) return ActionResult.Error("Start date/time is required.")
        val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        val id = "$slug-${Formatters.uid().take(3)}"
        val tournament = Tournament(
            id = id,
            name = cleanName,
            mode = TournamentMode.SQUAD,
            map = map.trim().ifEmpty { "Bermuda" },
            prizePool = prize.toIntOrNull() ?: 0,
            entryFee = fee.toIntOrNull() ?: 0,
            date = date.trim(),
            slots = (slots.toIntOrNull() ?: 12).coerceAtLeast(2),
            teamIds = emptyList(),
            status = TournamentStatus.UPCOMING,
            rules = listOf("Mobile devices only.", "Join room 10 minutes early.")
        )
        _state.update { s -> s.copy(tournaments = s.tournaments + tournament) }
        return ActionResult.Success("Tournament created")
    }

    // --- Admin Team & Player Actions ---
    fun deleteTeam(id: String) {
        _state.update { s ->
            s.copy(
                teams = s.teams.filterNot { it.id == id },
                players = s.players.map { p -> if (p.teamId == id) p.copy(teamId = null) else p },
                tournaments = s.tournaments.map { t -> t.copy(teamIds = t.teamIds.filterNot { it == id }) }
            )
        }
    }

    fun deletePlayer(id: String) {
        _state.update { s ->
            s.copy(
                players = s.players.filterNot { it.id == id && it.role != PlayerRole.ADMIN },
                teams = s.teams.map { t -> t.copy(memberIds = t.memberIds.filterNot { it == id }) }
            )
        }
    }

    // --- Admin Results Actions ---
    fun addResult(tournamentId: String, teamId: String, placementStr: String, killsStr: String): ActionResult {
        val placement = placementStr.toIntOrNull()
        val kills = killsStr.toIntOrNull()
        if (tournamentId.isEmpty() || teamId.isEmpty()) {
            return ActionResult.Error("Select a tournament and team.")
        }
        if (placement == null || placement < 1) {
            return ActionResult.Error("Placement must be 1 or higher.")
        }
        if (kills == null || kills < 0) {
            return ActionResult.Error("Kills must be 0 or higher.")
        }
        val result = MatchResult(
            id = Formatters.uid(),
            tournamentId = tournamentId,
            teamId = teamId,
            placement = placement,
            kills = kills
        )
        _state.update { s -> s.copy(results = s.results + result) }
        return ActionResult.Success("Result added")
    }

    fun deleteResult(id: String) {
        _state.update { s -> s.copy(results = s.results.filterNot { it.id == id }) }
    }

    // --- Admin Announcement Actions ---
    fun addAnnouncement(title: String, body: String): ActionResult {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            return ActionResult.Error("Title and message are required.")
        }
        val item = Announcement(
            id = Formatters.uid(),
            title = cleanTitle,
            body = cleanBody,
            date = Formatters.todayIsoDate(),
            pinned = false
        )
        _state.update { s -> s.copy(announcements = listOf(item) + s.announcements) }
        return ActionResult.Success("Posted")
    }

    fun togglePinAnnouncement(id: String) {
        _state.update { s ->
            s.copy(
                announcements = s.announcements.map { a ->
                    if (a.id == id) a.copy(pinned = !a.pinned) else a
                }
            )
        }
    }

    fun deleteAnnouncement(id: String) {
        _state.update { s -> s.copy(announcements = s.announcements.filterNot { it.id == id }) }
    }
}
