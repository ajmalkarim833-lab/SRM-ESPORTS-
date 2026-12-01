package com.example.data

enum class TournamentFormat(val label: String, val requiredSquadSize: Int?) {
    BR_SOLO("BR Solo", null),
    DUO("Duo", 2),
    SQUAD("Squad", 4),
    OTHER("Custom", null)
}

enum class MatchLifecycleStatus(val label: String) {
    UPCOMING("UPCOMING"),
    LIVE("LIVE"),
    COMPLETED("COMPLETED")
}

sealed interface RegistrationValidationResult {
    data object Allowed : RegistrationValidationResult
    data class Denied(val reason: String) : RegistrationValidationResult
}

/**
 * Pure domain rules for BR Solo / Duo / Squad formats, slot limits, registration approval,
 * match room access, and live match status/countdown display.
 */
object TournamentRules {

    fun normalizeFormat(mode: String?): TournamentFormat {
        val clean = mode?.trim()?.lowercase()?.replace(Regex("[_-]+"), " ")?.replace(Regex("\\s+"), " ")
            ?: return TournamentFormat.OTHER
        return when (clean) {
            "solo", "br solo" -> TournamentFormat.BR_SOLO
            "duo", "br duo" -> TournamentFormat.DUO
            "squad", "br squad" -> TournamentFormat.SQUAD
            else -> TournamentFormat.OTHER
        }
    }

    fun isSoloFormat(mode: String?): Boolean = normalizeFormat(mode) == TournamentFormat.BR_SOLO

    fun requiredTeamSize(mode: String?): Int? = normalizeFormat(mode).requiredSquadSize

    fun isActiveSlotRegistration(reg: RegistrationRow): Boolean =
        !reg.status.equals("rejected", ignoreCase = true)

    fun isConfirmedRegistration(reg: RegistrationRow): Boolean =
        reg.status.equals("confirmed", ignoreCase = true)

    fun activeRegistrationCount(registrations: List<RegistrationRow>, tournamentId: String): Int =
        registrations.count { it.tournamentId == tournamentId && isActiveSlotRegistration(it) }

    fun findUserRegistrationForTournament(
        registrations: List<RegistrationRow>,
        tournamentId: String,
        userId: String?,
        userTeamId: String?
    ): RegistrationRow? {
        if (userId == null) return null
        val matching = registrations.filter { reg ->
            reg.tournamentId == tournamentId &&
                (reg.playerId == userId || (userTeamId != null && reg.teamId == userTeamId))
        }
        return matching.firstOrNull { isConfirmedRegistration(it) }
            ?: matching.firstOrNull { isActiveSlotRegistration(it) }
            ?: matching.firstOrNull()
    }

    fun validateRegistration(
        tournament: TournamentRow,
        userId: String,
        team: TeamRow?,
        isCaptain: Boolean,
        teamMemberCount: Int,
        allRegistrations: List<RegistrationRow>
    ): RegistrationValidationResult {
        if (tournament.status.equals("completed", ignoreCase = true) ||
            tournament.status.equals("finished", ignoreCase = true) ||
            tournament.status.equals("ended", ignoreCase = true)
        ) {
            return RegistrationValidationResult.Denied("This tournament is already completed.")
        }

        val format = normalizeFormat(tournament.mode)
        val isSolo = format == TournamentFormat.BR_SOLO

        if (!isSolo) {
            if (team == null) {
                return RegistrationValidationResult.Denied(
                    "Join or create a team first for ${tournament.mode} mode."
                )
            }
            if (!isCaptain) {
                return RegistrationValidationResult.Denied(
                    "Only the team captain can register the squad."
                )
            }
            val requiredSize = format.requiredSquadSize
            if (requiredSize != null && teamMemberCount != requiredSize) {
                return RegistrationValidationResult.Denied(
                    "${format.label} tournaments require exactly $requiredSize players in your squad (currently $teamMemberCount)."
                )
            }
        }

        val activeForTournament = allRegistrations.filter {
            it.tournamentId == tournament.id && isActiveSlotRegistration(it)
        }

        val alreadyActive = if (isSolo) {
            activeForTournament.any { it.playerId == userId }
        } else {
            activeForTournament.any { it.teamId == team?.id }
        }
        if (alreadyActive) {
            return RegistrationValidationResult.Denied(
                "Already registered (or pending approval) for this tournament."
            )
        }

        val totalSlots = tournament.totalSlots ?: 0
        if (totalSlots > 0 && activeForTournament.size >= totalSlots) {
            return RegistrationValidationResult.Denied("Tournament slots are full.")
        }

        return RegistrationValidationResult.Allowed
    }

    /**
     * Strict room visibility rule: ONLY verified Admins and players whose tournament registration
     * is explicitly confirmed (status == "confirmed") may access Room ID & Password.
     * Pending and rejected registrations are strictly denied.
     */
    fun canAccessMatchRoom(
        match: MatchRow,
        isAdmin: Boolean,
        userId: String?,
        userTeamId: String?,
        registrations: List<RegistrationRow>
    ): Boolean {
        if (isAdmin) return true
        if (userId == null || match.tournamentId == null) return false
        return registrations.any { reg ->
            reg.tournamentId == match.tournamentId &&
                isConfirmedRegistration(reg) &&
                (reg.playerId == userId || (userTeamId != null && reg.teamId == userTeamId))
        }
    }

    fun resolveMatchStatus(match: MatchRow, nowMillis: Long = System.currentTimeMillis()): MatchLifecycleStatus {
        val raw = match.status?.trim()?.lowercase().orEmpty()
        if (raw in setOf("completed", "finished", "ended")) {
            return MatchLifecycleStatus.COMPLETED
        }
        if (raw in setOf("live", "ongoing", "active")) {
            return MatchLifecycleStatus.LIVE
        }
        val scheduledMillis = Formatters.parseIsoMillis(match.scheduledAt)
        return if (scheduledMillis != null && nowMillis >= scheduledMillis) {
            MatchLifecycleStatus.LIVE
        } else {
            MatchLifecycleStatus.UPCOMING
        }
    }

    fun countdownBannerText(match: MatchRow, nowMillis: Long = System.currentTimeMillis()): String {
        return when (resolveMatchStatus(match, nowMillis)) {
            MatchLifecycleStatus.COMPLETED -> "COMPLETED · Match finished"
            MatchLifecycleStatus.LIVE -> {
                if (match.status.equals("live", ignoreCase = true) ||
                    match.status.equals("ongoing", ignoreCase = true) ||
                    match.status.equals("active", ignoreCase = true)
                ) {
                    "LIVE NOW · Lobby open"
                } else {
                    "LIVE / STARTING NOW"
                }
            }
            MatchLifecycleStatus.UPCOMING -> {
                val remaining = Formatters.formatCountdown(match.scheduledAt, nowMillis)
                if (remaining != null) "STARTS IN $remaining" else "SCHEDULE TBD"
            }
        }
    }
}
