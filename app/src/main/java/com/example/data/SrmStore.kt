package com.example.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.minutes

data class SrmState(
    val isConfigured: Boolean = SupabaseClientProvider.isConfigured,
    val missingConfig: List<String> = SupabaseClientProvider.missingConfigItems,
    val storageBucket: String = SupabaseClientProvider.storageBucket,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val profiles: List<ProfileRow> = emptyList(),
    val userRoles: List<UserRoleRow> = emptyList(),
    val teams: List<TeamRow> = emptyList(),
    val teamMembers: List<TeamMemberRow> = emptyList(),
    val tournaments: List<TournamentRow> = emptyList(),
    val registrations: List<RegistrationRow> = emptyList(),
    val matches: List<MatchRow> = emptyList(),
    val results: List<ResultRow> = emptyList(),
    val leaderboard: List<LeaderboardRow> = emptyList(),
    val announcements: List<AnnouncementRow> = emptyList(),
    val playerBadges: List<PlayerBadgeRow> = emptyList(),
    val badgeRules: List<BadgeRuleRow> = BadgeEngine.DEFAULT_RULES,
    val badgesTableReady: Boolean = false,
    val rulesTableReady: Boolean = false,
    val matchRoomsCache: Map<String, MatchRoomRow> = emptyMap(),
    val currentUserId: String? = null,
    val currentUserEmail: String? = null,
    val currentUserFullName: String? = null,
    val currentUserMobile: String? = null,
    val currentUserGameplayRole: String? = null
) {
    val currentProfile: ProfileRow?
        get() = profiles.find { it.id == currentUserId }

    val isAdmin: Boolean
        get() {
            val uid = currentUserId ?: return false
            return userRoles.any { it.userId == uid && it.role.equals("admin", ignoreCase = true) }
        }

    fun badgesFor(playerId: String): List<PlayerBadgeDisplay> {
        return BadgeEngine.badgesForPlayer(
            playerId = playerId,
            persistedBadges = playerBadges,
            profiles = profiles,
            results = results,
            matches = matches,
            teams = teams,
            teamMembers = teamMembers,
            rules = badgeRules,
            includeLiveAutoPreview = !badgesTableReady
        )
    }

    fun teamForPlayer(playerId: String): TeamRow? {
        val membership = teamMembers.find { it.playerId == playerId } ?: return null
        return teams.find { it.id == membership.teamId }
    }

    fun memberRoleForPlayer(playerId: String): String? {
        return teamMembers.find { it.playerId == playerId }?.memberRole
    }

    fun isTeamCaptain(playerId: String, team: TeamRow): Boolean {
        val role = teamMembers.find { it.teamId == team.id && it.playerId == playerId }?.memberRole
        return team.createdBy == playerId ||
            role.equals("captain", ignoreCase = true) ||
            role.equals("leader", ignoreCase = true)
    }
}

sealed interface ActionResult {
    data class Success(val message: String, val navigateTo: String? = null) : ActionResult
    data class Error(val message: String) : ActionResult
}

@Serializable
private data class ProfileUpsertDto(
    val id: String,
    val username: String,
    @SerialName("ff_uid") val ffUid: String,
    val ign: String,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String,
    val role: String = "player"
)

@Serializable
private data class ProfileUpsertWithGameplayDto(
    val id: String,
    val username: String,
    @SerialName("ff_uid") val ffUid: String,
    val ign: String,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String,
    val role: String = "player",
    @SerialName("gameplay_role") val gameplayRole: String? = null
)

@Serializable
private data class PlayerBadgeUpsertDto(
    @SerialName("player_id") val playerId: String,
    @SerialName("badge_code") val badgeCode: String,
    @SerialName("award_type") val awardType: String,
    val reason: String? = null,
    @SerialName("period_key") val periodKey: String = "all_time",
    @SerialName("awarded_by") val awardedBy: String? = null,
    @SerialName("revoked_at") val revokedAt: String? = null
)

@Serializable
private data class TeamInsertDto(
    val name: String,
    val tag: String,
    val description: String? = null,
    @SerialName("created_by") val createdBy: String
)

@Serializable
private data class RegistrationInsertDto(
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("player_id") val playerId: String,
    @SerialName("team_id") val teamId: String? = null,
    val status: String = "pending"
)

@Serializable
private data class TournamentInsertDto(
    val name: String,
    val mode: String,
    val map: String? = null,
    @SerialName("total_slots") val totalSlots: Int? = null,
    val status: String = "upcoming",
    val rules: String? = null,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("banner_url") val bannerUrl: String? = null
)

@Serializable
private data class MatchInsertDto(
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("match_name") val matchName: String,
    val map: String? = null,
    @SerialName("scheduled_at") val scheduledAt: String? = null,
    val status: String = "upcoming"
)

@Serializable
private data class ResultAdminInsertDto(
    @SerialName("match_id") val matchId: String,
    @SerialName("player_id") val playerId: String,
    val placement: Int,
    val kills: Int,
    @SerialName("placement_points") val placementPoints: Int,
    @SerialName("total_points") val totalPoints: Int,
    @SerialName("proof_url") val proofUrl: String? = null,
    @SerialName("verification_status") val verificationStatus: String = "verified",
    @SerialName("submitted_by") val submittedBy: String? = null,
    @SerialName("verified_by") val verifiedBy: String? = null,
    @SerialName("verified_at") val verifiedAt: String? = null
)

@Serializable
private data class ResultSubmitDto(
    @SerialName("match_id") val matchId: String,
    @SerialName("player_id") val playerId: String,
    val placement: Int,
    val kills: Int,
    @SerialName("placement_points") val placementPoints: Int,
    @SerialName("total_points") val totalPoints: Int,
    @SerialName("proof_url") val proofUrl: String,
    @SerialName("verification_status") val verificationStatus: String = "pending",
    @SerialName("submitted_by") val submittedBy: String
)

@Serializable
private data class AnnouncementInsertDto(
    val title: String,
    val message: String,
    val published: Boolean = true
)

private data class CachedSignedProofUrl(
    val url: String,
    val expiresAtMillis: Long
)

class SrmStore {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(SrmState())
    val state: StateFlow<SrmState> = _state.asStateFlow()
    private val signedProofCache = ConcurrentHashMap<String, CachedSignedProofUrl>()

    init {
        val client = SupabaseClientProvider.client
        if (client != null) {
            scope.launch {
                client.auth.sessionStatus.collect { status ->
                    when (status) {
                        is SessionStatus.Authenticated -> {
                            val user = client.auth.currentUserOrNull()
                            val meta = user?.userMetadata
                            _state.update {
                                it.copy(
                                    currentUserId = user?.id,
                                    currentUserEmail = user?.email,
                                    currentUserFullName = meta?.get("full_name")?.jsonPrimitive?.contentOrNull,
                                    currentUserMobile = meta?.get("mobile_number")?.jsonPrimitive?.contentOrNull,
                                    currentUserGameplayRole = meta?.get("gameplay_role")?.jsonPrimitive?.contentOrNull
                                )
                            }
                            refreshAll()
                        }
                        is SessionStatus.NotAuthenticated -> {
                            signedProofCache.clear()
                            _state.update {
                                it.copy(
                                    currentUserId = null,
                                    currentUserEmail = null,
                                    currentUserFullName = null,
                                    currentUserMobile = null,
                                    currentUserGameplayRole = null,
                                    matchRoomsCache = emptyMap()
                                )
                            }
                            refreshAll()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun requireClient(): io.github.jan.supabase.SupabaseClient? = SupabaseClientProvider.client

    suspend fun refreshAll() {
        val client = requireClient() ?: run {
            _state.update {
                it.copy(
                    isConfigured = false,
                    isLoading = false,
                    errorMessage = "Supabase credentials missing: ${SupabaseClientProvider.missingConfigItems.joinToString(", ")}"
                )
            }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        val errors = mutableListOf<String>()

        suspend fun <T> safeFetch(name: String, fallback: T, block: suspend () -> T): T {
            return try {
                block()
            } catch (e: Exception) {
                errors += "$name: ${e.message ?: "fetch failed"}"
                fallback
            }
        }

        val profiles = safeFetch("profiles", _state.value.profiles) {
            client.from("profiles").select().decodeList<ProfileRow>()
        }
        val userRoles = safeFetch("srm_user_roles", emptyList()) {
            client.from("srm_user_roles").select().decodeList<UserRoleRow>()
        }
        val teams = safeFetch("teams", _state.value.teams) {
            client.from("teams").select { order("created_at", Order.DESCENDING) }.decodeList<TeamRow>()
        }
        val teamMembers = safeFetch("team_members", _state.value.teamMembers) {
            client.from("team_members").select().decodeList<TeamMemberRow>()
        }
        val tournaments = safeFetch("tournaments", _state.value.tournaments) {
            client.from("tournaments").select { order("start_time", Order.ASCENDING) }.decodeList<TournamentRow>()
        }
        val registrations = safeFetch("registrations", _state.value.registrations) {
            client.from("registrations").select().decodeList<RegistrationRow>()
        }
        val matches = safeFetch("matches", _state.value.matches) {
            client.from("matches").select { order("scheduled_at", Order.ASCENDING) }.decodeList<MatchRow>()
        }
        val results = safeFetch("results", _state.value.results) {
            client.from("results").select { order("created_at", Order.DESCENDING) }.decodeList<ResultRow>()
        }
        val leaderboard = safeFetch("leaderboard", _state.value.leaderboard) {
            client.from("leaderboard").select().decodeList<LeaderboardRow>()
        }
        val announcements = safeFetch("announcements", _state.value.announcements) {
            client.from("announcements").select { order("created_at", Order.DESCENDING) }.decodeList<AnnouncementRow>()
        }

        var badgesReady = _state.value.badgesTableReady
        val playerBadges = try {
            val rows = client.from("player_badges").select {
                order("awarded_at", Order.DESCENDING)
            }.decodeList<PlayerBadgeRow>()
            badgesReady = true
            rows
        } catch (_: Exception) {
            badgesReady = false
            emptyList()
        }

        var rulesReady = _state.value.rulesTableReady
        val badgeRules = try {
            val rows = client.from("badge_rules").select().decodeList<BadgeRuleRow>()
            rulesReady = true
            rows.ifEmpty { BadgeEngine.DEFAULT_RULES }
        } catch (_: Exception) {
            rulesReady = false
            BadgeEngine.DEFAULT_RULES
        }

        val uid = client.auth.currentUserOrNull()?.id ?: _state.value.currentUserId
        val userProfile = profiles.find { it.id == uid }
        val userTeamId = uid?.let { id -> teamMembers.find { it.playerId == id }?.teamId }
        val isAdminUser = uid != null &&
            userRoles.any { it.userId == uid && it.role.equals("admin", ignoreCase = true) }
        val roomsCache = if (isAdminUser) {
            try {
                client.from("match_rooms").select().decodeList<MatchRoomRow>()
                    .associateBy { it.matchId }
            } catch (_: Exception) {
                _state.value.matchRoomsCache
            }
        } else {
            _state.value.matchRoomsCache.filterKeys { matchId ->
                val match = matches.find { it.id == matchId } ?: return@filterKeys false
                TournamentRules.canAccessMatchRoom(
                    match = match,
                    isAdmin = false,
                    userId = uid,
                    userTeamId = userTeamId,
                    registrations = registrations
                )
            }
        }

        val meta = client.auth.currentUserOrNull()?.userMetadata
        _state.update {
            it.copy(
                isLoading = false,
                errorMessage = if (errors.isNotEmpty() && profiles.isEmpty() && tournaments.isEmpty()) {
                    errors.first()
                } else null,
                profiles = profiles,
                userRoles = userRoles,
                teams = teams,
                teamMembers = teamMembers,
                tournaments = tournaments,
                registrations = registrations,
                matches = matches,
                results = results,
                leaderboard = leaderboard,
                announcements = announcements,
                playerBadges = playerBadges,
                badgeRules = badgeRules,
                badgesTableReady = badgesReady,
                rulesTableReady = rulesReady,
                matchRoomsCache = roomsCache,
                currentUserFullName = meta?.get("full_name")?.jsonPrimitive?.contentOrNull ?: it.currentUserFullName,
                currentUserMobile = meta?.get("mobile_number")?.jsonPrimitive?.contentOrNull ?: it.currentUserMobile,
                currentUserGameplayRole = userProfile?.gameplayRole
                    ?: meta?.get("gameplay_role")?.jsonPrimitive?.contentOrNull
                    ?: it.currentUserGameplayRole
            )
        }
    }

    suspend fun login(email: String, password: String): ActionResult {
        val client = requireClient()
            ?: return ActionResult.Error("Supabase is not configured. Missing: ${SupabaseClientProvider.missingConfigItems.joinToString(", ")}")

        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.length < 6) {
            return ActionResult.Error("Enter a valid email and 6+ character password.")
        }

        return try {
            client.auth.signInWith(Email) {
                this.email = cleanEmail
                this.password = password
            }
            val user = client.auth.currentUserOrNull()
            _state.update {
                it.copy(
                    currentUserId = user?.id,
                    currentUserEmail = user?.email
                )
            }
            refreshAll()
            val dest = if (_state.value.isAdmin) "admin" else "profile"
            val displayIgn = _state.value.currentProfile?.ign ?: cleanEmail
            ActionResult.Success("Welcome back, $displayIgn", navigateTo = dest)
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Login failed.")
        }
    }

    suspend fun logout() {
        val client = requireClient() ?: return
        try {
            client.auth.signOut()
        } catch (_: Exception) {
            // Clear local session state regardless
        }
        signedProofCache.clear()
        _state.update {
            it.copy(
                currentUserId = null,
                currentUserEmail = null,
                currentUserFullName = null,
                currentUserMobile = null,
                currentUserGameplayRole = null,
                matchRoomsCache = emptyMap()
            )
        }
    }

    suspend fun registerPlayer(
        fullName: String,
        email: String,
        password: String,
        username: String,
        ign: String,
        ffUid: String,
        mobile: String,
        gameplayRole: String,
        bio: String,
        avatarBytes: ByteArray?
    ): ActionResult {
        val client = requireClient()
            ?: return ActionResult.Error("Supabase is not configured. Missing: ${SupabaseClientProvider.missingConfigItems.joinToString(", ")}")

        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "")
        val cleanIgn = ign.trim()
        val cleanUid = ffUid.trim()
        val cleanMobile = mobile.trim()
        val cleanGameplayRole = gameplayRole.trim().ifEmpty { GameplaySpecialty.RUSHER.label }
        val cleanBio = bio.trim().ifEmpty { null }

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanUsername.isEmpty() || cleanIgn.isEmpty()) {
            return ActionResult.Error("Please fill in full name, email, username, and Free Fire IGN.")
        }
        if (password.length < 6) {
            return ActionResult.Error("Password must be at least 6 characters.")
        }
        if (!Formatters.isValidFreeFireUid(cleanUid)) {
            return ActionResult.Error("Free Fire UID must be 8–12 digits.")
        }
        if (!Formatters.isValidMobile(cleanMobile)) {
            return ActionResult.Error("Enter a valid mobile number (10–15 digits).")
        }
        if (avatarBytes == null || avatarBytes.isEmpty()) {
            return ActionResult.Error("Profile photo is compulsory. Capture or select a photo to register.")
        }

        return try {
            val signedUpUser = client.auth.signUpWith(Email) {
                this.email = cleanEmail
                this.password = password
                data = buildJsonObject {
                    put("full_name", cleanName)
                    put("mobile_number", cleanMobile)
                    put("username", cleanUsername)
                    put("ign", cleanIgn)
                    put("ff_uid", cleanUid)
                    put("gameplay_role", cleanGameplayRole)
                }
            }

            val userId = signedUpUser?.id ?: client.auth.currentUserOrNull()?.id
                ?: return ActionResult.Error("Registration failed: could not resolve user ID.")

            val session = client.auth.currentSessionOrNull()
            if (session == null) {
                return ActionResult.Success(
                    "Account created! Verify your email, then log in to finish uploading your profile photo.",
                    navigateTo = "login"
                )
            }

            val avatarUrl = uploadAvatarBytes(client, userId, avatarBytes)

            try {
                client.from("profiles").upsert(
                    ProfileUpsertWithGameplayDto(
                        id = userId,
                        username = cleanUsername,
                        ffUid = cleanUid,
                        ign = cleanIgn,
                        bio = cleanBio,
                        avatarUrl = avatarUrl,
                        role = "player",
                        gameplayRole = cleanGameplayRole
                    )
                )
            } catch (_: Exception) {
                client.from("profiles").upsert(
                    ProfileUpsertDto(
                        id = userId,
                        username = cleanUsername,
                        ffUid = cleanUid,
                        ign = cleanIgn,
                        bio = cleanBio,
                        avatarUrl = avatarUrl,
                        role = "player"
                    )
                )
            }

            _state.update {
                it.copy(
                    currentUserId = userId,
                    currentUserEmail = cleanEmail,
                    currentUserFullName = cleanName,
                    currentUserMobile = cleanMobile,
                    currentUserGameplayRole = cleanGameplayRole
                )
            }
            refreshAll()
            ActionResult.Success("Player account created!", navigateTo = "profile")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Registration failed.")
        }
    }

    private suspend fun uploadAvatarBytes(
        client: io.github.jan.supabase.SupabaseClient,
        userId: String,
        bytes: ByteArray
    ): String {
        val bucketName = SupabaseClientProvider.storageBucket
        val path = "$userId/avatar_${System.currentTimeMillis()}.jpg"
        val bucket = client.storage.from(bucketName)
        bucket.upload(path, bytes) {
            upsert = true
        }
        return bucket.publicUrl(path)
    }

    suspend fun uploadMyAvatar(bytes: ByteArray): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val userId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (bytes.isEmpty()) return ActionResult.Error("Selected image is empty.")

        return try {
            val url = uploadAvatarBytes(client, userId, bytes)
            client.from("profiles").update({
                set("avatar_url", url)
            }) {
                filter { eq("id", userId) }
            }
            refreshAll()
            ActionResult.Success("Profile photo updated")
        } catch (e: Exception) {
            ActionResult.Error("Photo upload failed (${SupabaseClientProvider.storageBucket}): ${e.message}")
        }
    }

    suspend fun updateProfile(
        username: String,
        ign: String,
        ffUid: String,
        gameplayRole: String,
        bio: String
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val userId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "")
        val cleanIgn = ign.trim()
        val cleanUid = ffUid.trim()
        val cleanGameplayRole = gameplayRole.trim().ifEmpty { GameplaySpecialty.RUSHER.label }
        val cleanBio = bio.trim()

        if (cleanUsername.isEmpty() || cleanIgn.isEmpty()) {
            return ActionResult.Error("Username and In-game name are required.")
        }
        if (!Formatters.isValidFreeFireUid(cleanUid)) {
            return ActionResult.Error("Free Fire UID must be 8–12 digits.")
        }

        return try {
            try {
                client.auth.updateUser {
                    data = buildJsonObject {
                        put("gameplay_role", cleanGameplayRole)
                        put("username", cleanUsername)
                        put("ign", cleanIgn)
                        put("ff_uid", cleanUid)
                    }
                }
            } catch (_: Exception) {
                // Non-fatal if metadata update fails
            }

            try {
                client.from("profiles").update({
                    set("username", cleanUsername)
                    set("ign", cleanIgn)
                    set("ff_uid", cleanUid)
                    set("gameplay_role", cleanGameplayRole)
                    set("bio", cleanBio.ifEmpty { null })
                }) {
                    filter { eq("id", userId) }
                }
            } catch (_: Exception) {
                client.from("profiles").update({
                    set("username", cleanUsername)
                    set("ign", cleanIgn)
                    set("ff_uid", cleanUid)
                    set("bio", cleanBio.ifEmpty { null })
                }) {
                    filter { eq("id", userId) }
                }
            }
            _state.update { it.copy(currentUserGameplayRole = cleanGameplayRole) }
            refreshAll()
            ActionResult.Success("Profile saved")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to save profile.")
        }
    }

    suspend fun createTeam(name: String, tag: String, description: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val userId = _state.value.currentUserId ?: return ActionResult.Error("Log in to create a team.")
        if (_state.value.teamForPlayer(userId) != null) {
            return ActionResult.Error("You're already in a team.")
        }

        val cleanName = name.trim()
        val cleanTag = tag.trim().uppercase()
        val cleanDesc = description.trim().ifEmpty { null }
        if (cleanName.isEmpty()) return ActionResult.Error("Team name is required.")
        if (cleanTag.length !in 2..5) return ActionResult.Error("Team tag must be 2–5 characters.")

        return try {
            val insertedTeam = client.from("teams").insert(
                TeamInsertDto(
                    name = cleanName,
                    tag = cleanTag,
                    description = cleanDesc,
                    createdBy = userId
                )
            ) {
                select()
            }.decodeSingle<TeamRow>()

            client.from("team_members").insert(
                TeamMemberRow(
                    teamId = insertedTeam.id,
                    playerId = userId,
                    memberRole = "captain"
                )
            )
            refreshAll()
            ActionResult.Success("Team ${insertedTeam.name} created!", navigateTo = "profile")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to create team.")
        }
    }

    private fun hasActiveTeamTournamentLock(teamId: String): Boolean {
        val currentState = _state.value
        val tournamentStatusById = currentState.tournaments.associate { it.id to (it.status ?: "upcoming") }
        return currentState.registrations.any { reg ->
            if (reg.teamId != teamId) return@any false
            val regStatus = reg.status?.trim()?.lowercase() ?: "pending"
            if (regStatus !in setOf("pending", "confirmed")) return@any false
            val tStatus = tournamentStatusById[reg.tournamentId]?.trim()?.lowercase() ?: "upcoming"
            tStatus !in setOf("completed", "finished", "ended")
        }
    }

    suspend fun joinTeam(teamId: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val userId = _state.value.currentUserId ?: return ActionResult.Error("Log in to join a team.")
        if (_state.value.teamForPlayer(userId) != null) {
            return ActionResult.Error("You're already in a team.")
        }
        val team = _state.value.teams.find { it.id == teamId }
            ?: return ActionResult.Error("Team not found.")
        if (hasActiveTeamTournamentLock(team.id)) {
            return ActionResult.Error("This squad roster is locked while registered in an active tournament.")
        }
        val memberCount = _state.value.teamMembers.count { it.teamId == team.id }
        if (memberCount >= 4) {
            return ActionResult.Error("Team is full (4/4).")
        }

        return try {
            client.from("team_members").insert(
                TeamMemberRow(
                    teamId = team.id,
                    playerId = userId,
                    memberRole = "member"
                )
            )
            refreshAll()
            ActionResult.Success("Joined ${team.name}", navigateTo = "profile")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to join team.")
        }
    }

    suspend fun leaveTeam(): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val userId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        val team = _state.value.teamForPlayer(userId)
            ?: return ActionResult.Error("You are not in a team.")
        if (_state.value.isTeamCaptain(userId, team)) {
            return ActionResult.Error("Team captains cannot leave their own team.")
        }
        if (hasActiveTeamTournamentLock(team.id)) {
            return ActionResult.Error("Squad roster is locked while your team is registered in an active tournament.")
        }

        return try {
            client.from("team_members").delete {
                filter {
                    eq("team_id", team.id)
                    eq("player_id", userId)
                }
            }
            refreshAll()
            ActionResult.Success("Left ${team.name}")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to leave team.")
        }
    }

    suspend fun registerForTournament(tournamentId: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val currentState = _state.value
        val userId = currentState.currentUserId ?: return ActionResult.Error("Log in first.")
        val tournament = currentState.tournaments.find { it.id == tournamentId }
            ?: return ActionResult.Error("Tournament not found.")

        val team = currentState.teamForPlayer(userId)
        val isCaptain = team != null && currentState.isTeamCaptain(userId, team)
        val teamMemberCount = if (team != null) {
            currentState.teamMembers.count { it.teamId == team.id }
        } else 0

        val validation = TournamentRules.validateRegistration(
            tournament = tournament,
            userId = userId,
            team = team,
            isCaptain = isCaptain,
            teamMemberCount = teamMemberCount,
            allRegistrations = currentState.registrations
        )
        if (validation is RegistrationValidationResult.Denied) {
            return ActionResult.Error(validation.reason)
        }

        val isSolo = TournamentRules.isSoloFormat(tournament.mode)

        return try {
            client.from("registrations").insert(
                RegistrationInsertDto(
                    tournamentId = tournament.id,
                    playerId = userId,
                    teamId = if (isSolo) null else team?.id,
                    status = "pending"
                )
            )
            refreshAll()
            ActionResult.Success(
                "Registration submitted! Awaiting admin approval.",
                navigateTo = "tournament_detail"
            )
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Registration failed.")
        }
    }

    suspend fun fetchMatchRoom(matchId: String): MatchRoomRow? {
        val client = requireClient() ?: return null
        val currentState = _state.value
        val match = currentState.matches.find { it.id == matchId } ?: return null
        val userTeamId = currentState.currentUserId?.let { currentState.teamForPlayer(it)?.id }
        val allowed = TournamentRules.canAccessMatchRoom(
            match = match,
            isAdmin = currentState.isAdmin,
            userId = currentState.currentUserId,
            userTeamId = userTeamId,
            registrations = currentState.registrations
        )
        if (!allowed) return null

        return try {
            val room = client.from("match_rooms").select {
                filter { eq("match_id", matchId) }
            }.decodeSingleOrNull<MatchRoomRow>()
            if (room != null) {
                _state.update { it.copy(matchRoomsCache = it.matchRoomsCache + (matchId to room)) }
            }
            room
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun uploadProofBytes(
        client: io.github.jan.supabase.SupabaseClient,
        userId: String,
        matchId: String,
        bytes: ByteArray
    ): String {
        val bucketName = SupabaseClientProvider.proofStorageBucket
        val path = "$userId/proof_${matchId}_${System.currentTimeMillis()}.jpg"
        val bucket = client.storage.from(bucketName)
        bucket.upload(path, bytes) {
            upsert = false
        }
        return ProofStorageRef.toStoredRef(path)
    }

    suspend fun resolveProofSignedUrl(
        rawProofRef: String,
        forceRefresh: Boolean = false
    ): Result<String> {
        return when (val parsed = ProofStorageRef.parse(rawProofRef)) {
            is ParsedProofRef.LocalResource -> Result.success(parsed.uri)
            is ParsedProofRef.ExternalHttps -> Result.success(parsed.url)
            is ParsedProofRef.Rejected -> Result.failure(IllegalArgumentException(parsed.reason))
            is ParsedProofRef.PrivateStorageObject -> {
                val client = requireClient()
                    ?: return Result.failure(IllegalStateException("Supabase is not configured."))
                val activeUid = _state.value.currentUserId ?: client.auth.currentUserOrNull()?.id
                if (activeUid == null) {
                    return Result.failure(IllegalStateException("Log in to view private match proofs."))
                }

                val cacheKey = "${parsed.bucket}/${parsed.objectPath}"
                val now = System.currentTimeMillis()
                if (!forceRefresh) {
                    val cached = signedProofCache[cacheKey]
                    if (cached != null && now < cached.expiresAtMillis - 60_000L) {
                        return Result.success(cached.url)
                    }
                } else {
                    signedProofCache.remove(cacheKey)
                }

                return try {
                    val signedRaw = client.storage
                        .from(parsed.bucket)
                        .createSignedUrl(path = parsed.objectPath, expiresIn = 15.minutes)
                    val resolvedUrl = if (signedRaw.startsWith("/")) {
                        "${SupabaseClientProvider.supabaseUrl.trimEnd('/')}$signedRaw"
                    } else {
                        signedRaw
                    }
                    signedProofCache[cacheKey] = CachedSignedProofUrl(
                        url = resolvedUrl,
                        expiresAtMillis = now + 15 * 60_000L
                    )
                    Result.success(resolvedUrl)
                } catch (e: Exception) {
                    Result.failure(
                        IllegalStateException(
                            "Could not generate signed proof URL (${e.message ?: "unauthorized or expired"})."
                        )
                    )
                }
            }
        }
    }

    suspend fun submitPlayerResult(
        matchId: String,
        placementStr: String,
        killsStr: String,
        proofBytes: ByteArray?
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val currentState = _state.value
        val userId = currentState.currentUserId ?: return ActionResult.Error("Log in first.")
        val match = currentState.matches.find { it.id == matchId }
            ?: return ActionResult.Error("Match not found.")

        val userTeamId = currentState.teamForPlayer(userId)?.id
        val eligible = TournamentRules.canAccessMatchRoom(
            match = match,
            isAdmin = currentState.isAdmin,
            userId = userId,
            userTeamId = userTeamId,
            registrations = currentState.registrations
        )
        if (!eligible) {
            return ActionResult.Error("Only confirmed participants can submit results for this match.")
        }

        val placement = placementStr.toIntOrNull()
        val kills = killsStr.toIntOrNull()
        if (placement == null || placement < 1) {
            return ActionResult.Error("Placement must be 1 or higher.")
        }
        if (kills == null || kills < 0) {
            return ActionResult.Error("Kills must be 0 or higher.")
        }
        if (proofBytes == null || proofBytes.isEmpty()) {
            return ActionResult.Error("Screenshot proof is required to submit your match result.")
        }

        val existingForMatch = currentState.results.filter {
            it.matchId == matchId && it.playerId == userId
        }
        if (existingForMatch.any { it.isVerified }) {
            return ActionResult.Error("Your result for this match is already verified.")
        }
        if (existingForMatch.any { it.isPendingVerification }) {
            return ActionResult.Error("You already have a pending result awaiting admin review.")
        }

        val pPts = Scoring.placementPoints(placement)
        val tPts = pPts + kills

        return try {
            val uploadedProofRef = uploadProofBytes(client, userId, matchId, proofBytes)
            val rejectedExisting = existingForMatch.firstOrNull { it.isRejected }
            if (rejectedExisting != null) {
                if (rejectedExisting.matchId != matchId) {
                    return ActionResult.Error("Match mismatch detected during resubmission.")
                }
                client.from("results").update({
                    set("placement", placement)
                    set("kills", kills)
                    set("placement_points", pPts)
                    set("total_points", tPts)
                    set("proof_url", uploadedProofRef)
                    set("verification_status", "pending")
                    set("rejection_reason", null as String?)
                    set("verified_by", null as String?)
                    set("verified_at", null as String?)
                }) {
                    filter {
                        eq("id", rejectedExisting.id)
                        eq("match_id", matchId)
                        eq("player_id", userId)
                    }
                }
            } else {
                client.from("results").insert(
                    ResultSubmitDto(
                        matchId = matchId,
                        playerId = userId,
                        placement = placement,
                        kills = kills,
                        placementPoints = pPts,
                        totalPoints = tPts,
                        proofUrl = uploadedProofRef,
                        verificationStatus = "pending",
                        submittedBy = userId
                    )
                )
            }
            refreshAll()
            ActionResult.Success("Result submitted ($tPts pts) — pending admin verification!")
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            if (msg.contains("verification_status", ignoreCase = true) || msg.contains("column", ignoreCase = true)) {
                ActionResult.Error("Apply the BR workflow SQL migration in Supabase to enable player result verification.")
            } else {
                ActionResult.Error(e.message ?: "Failed to submit result.")
            }
        }
    }

    // --- Admin Actions (enforced server-side by Supabase RLS) ---

    suspend fun createTournament(
        name: String,
        mode: String,
        map: String,
        totalSlots: String,
        rules: String,
        startTime: String,
        bannerUrl: String
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can create tournaments.")
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Error("Tournament name is required.")
        val cleanBanner = bannerUrl.trim()
        if (cleanBanner.isNotEmpty() && !cleanBanner.startsWith("https://", ignoreCase = true)) {
            return ActionResult.Error("Banner URL must use HTTPS.")
        }

        return try {
            client.from("tournaments").insert(
                TournamentInsertDto(
                    name = cleanName,
                    mode = mode.trim().ifEmpty { "Squad" },
                    map = map.trim().ifEmpty { "Bermuda" },
                    totalSlots = totalSlots.toIntOrNull() ?: 12,
                    status = "upcoming",
                    rules = rules.trim().ifEmpty { null },
                    startTime = startTime.trim().ifEmpty { null },
                    bannerUrl = cleanBanner.ifEmpty { null }
                )
            )
            refreshAll()
            ActionResult.Success("Tournament created")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to create tournament.")
        }
    }

    suspend fun updateTournamentStatus(id: String, status: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update tournament status.")
        val cleanStatus = status.trim().lowercase()
        if (cleanStatus !in setOf("upcoming", "live", "completed")) {
            return ActionResult.Error("Invalid tournament status: $status")
        }
        return try {
            client.from("tournaments").update({ set("status", cleanStatus) }) {
                filter { eq("id", id) }
            }
            refreshAll()
            ActionResult.Success("Status updated to $cleanStatus")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update status.")
        }
    }

    suspend fun updateTournamentBanner(id: String, bannerUrl: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update tournament banners.")
        val cleanBanner = bannerUrl.trim()
        if (cleanBanner.isNotEmpty() && !cleanBanner.startsWith("https://", ignoreCase = true)) {
            return ActionResult.Error("Banner URL must use HTTPS.")
        }
        return try {
            client.from("tournaments").update({
                set("banner_url", cleanBanner.ifEmpty { null })
            }) {
                filter { eq("id", id) }
            }
            refreshAll()
            ActionResult.Success("Banner updated")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update banner.")
        }
    }

    suspend fun deleteTournament(id: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can delete tournaments.")
        return try {
            client.from("tournaments").delete { filter { eq("id", id) } }
            refreshAll()
            ActionResult.Success("Tournament deleted")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to delete tournament.")
        }
    }

    suspend fun updateRegistrationStatus(id: String, status: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val currentState = _state.value
        if (!currentState.isAdmin) {
            return ActionResult.Error("Only verified admins can approve or reject registrations.")
        }
        val cleanStatus = status.trim().lowercase()
        if (cleanStatus !in setOf("pending", "confirmed", "rejected")) {
            return ActionResult.Error("Invalid registration status: $status")
        }
        val reg = currentState.registrations.find { it.id == id }
        val regTournamentId = reg?.tournamentId
        if (cleanStatus == "confirmed" && regTournamentId != null && reg.status.equals("rejected", ignoreCase = true)) {
            val tournament = currentState.tournaments.find { it.id == regTournamentId }
            val totalSlots = tournament?.totalSlots ?: 0
            if (totalSlots > 0) {
                val activeCount = TournamentRules.activeRegistrationCount(currentState.registrations, regTournamentId)
                if (activeCount >= totalSlots) {
                    return ActionResult.Error("Cannot re-approve: tournament slots ($totalSlots) are already full.")
                }
            }
        }
        return try {
            client.from("registrations").update({ set("status", cleanStatus) }) {
                filter { eq("id", id) }
            }
            refreshAll()
            ActionResult.Success("Registration marked as $cleanStatus")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update registration.")
        }
    }

    suspend fun createMatch(
        tournamentId: String,
        matchName: String,
        map: String,
        scheduledAt: String
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can create matches.")
        if (tournamentId.isEmpty() || matchName.trim().isEmpty()) {
            return ActionResult.Error("Tournament and match name are required.")
        }
        return try {
            client.from("matches").insert(
                MatchInsertDto(
                    tournamentId = tournamentId,
                    matchName = matchName.trim(),
                    map = map.trim().ifEmpty { null },
                    scheduledAt = scheduledAt.trim().ifEmpty { null },
                    status = "upcoming"
                )
            )
            refreshAll()
            ActionResult.Success("Match created")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to create match.")
        }
    }

    suspend fun updateMatchStatus(matchId: String, status: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update match status.")
        val cleanStatus = status.trim().lowercase()
        if (cleanStatus !in setOf("upcoming", "live", "completed")) {
            return ActionResult.Error("Invalid match status: $status")
        }
        return try {
            client.from("matches").update({ set("status", cleanStatus) }) {
                filter { eq("id", matchId) }
            }
            refreshAll()
            ActionResult.Success("Match status updated")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update match status.")
        }
    }

    suspend fun upsertMatchRoom(matchId: String, roomId: String, password: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can manage match room credentials.")
        if (matchId.isEmpty()) return ActionResult.Error("Select a match first.")
        return try {
            val dto = MatchRoomRow(
                matchId = matchId,
                roomId = roomId.trim().ifEmpty { null },
                roomPassword = password.trim().ifEmpty { null }
            )
            client.from("match_rooms").upsert(dto)
            _state.update { it.copy(matchRoomsCache = it.matchRoomsCache + (matchId to dto)) }
            ActionResult.Success("Room details saved")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to save room details.")
        }
    }

    suspend fun addResult(
        matchId: String,
        playerId: String,
        placementStr: String,
        killsStr: String,
        proofUrl: String,
        proofBytes: ByteArray? = null
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can record results.")

        val placement = placementStr.toIntOrNull()
        val kills = killsStr.toIntOrNull()
        if (matchId.isEmpty() || playerId.isEmpty()) {
            return ActionResult.Error("Select a match and player.")
        }
        if (placement == null || placement < 1) {
            return ActionResult.Error("Placement must be 1 or higher.")
        }
        if (kills == null || kills < 0) {
            return ActionResult.Error("Kills must be 0 or higher.")
        }

        val cleanManualProof = proofUrl.trim()
        if ((proofBytes == null || proofBytes.isEmpty()) && cleanManualProof.isNotEmpty()) {
            val parsed = ProofStorageRef.parse(cleanManualProof)
            if (parsed is ParsedProofRef.Rejected) {
                return ActionResult.Error(parsed.reason)
            }
        }

        val pPts = Scoring.placementPoints(placement)
        val tPts = pPts + kills

        return try {
            val resolvedProofRef = if (proofBytes != null && proofBytes.isNotEmpty()) {
                uploadProofBytes(client, adminId, matchId, proofBytes)
            } else {
                cleanManualProof.ifEmpty { null }
            }

            client.from("results").insert(
                ResultAdminInsertDto(
                    matchId = matchId,
                    playerId = playerId,
                    placement = placement,
                    kills = kills,
                    placementPoints = pPts,
                    totalPoints = tPts,
                    proofUrl = resolvedProofRef,
                    verificationStatus = "verified",
                    submittedBy = adminId,
                    verifiedBy = adminId,
                    verifiedAt = Formatters.nowUtcIso()
                )
            )
            refreshAll()
            ActionResult.Success("Verified result recorded ($tPts pts)")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to record result.")
        }
    }

    suspend fun updateResult(
        resultId: String,
        placementStr: String,
        killsStr: String,
        proofUrl: String? = null,
        proofBytes: ByteArray? = null
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can edit results.")

        val placement = placementStr.toIntOrNull() ?: return ActionResult.Error("Invalid placement.")
        val kills = killsStr.toIntOrNull() ?: return ActionResult.Error("Invalid kills.")
        if (placement < 1 || kills < 0) return ActionResult.Error("Invalid placement or kills.")

        val cleanManualProof = proofUrl?.trim()
        if ((proofBytes == null || proofBytes.isEmpty()) && !cleanManualProof.isNullOrEmpty()) {
            val parsed = ProofStorageRef.parse(cleanManualProof)
            if (parsed is ParsedProofRef.Rejected) {
                return ActionResult.Error(parsed.reason)
            }
        }

        val pPts = Scoring.placementPoints(placement)
        val tPts = pPts + kills
        val existingMatchId = _state.value.results.find { it.id == resultId }?.matchId ?: "edit"

        return try {
            val uploadedProofRef = if (proofBytes != null && proofBytes.isNotEmpty()) {
                uploadProofBytes(client, adminId, existingMatchId, proofBytes)
            } else {
                cleanManualProof?.ifEmpty { null }
            }
            val shouldUpdateProof = proofBytes != null || proofUrl != null

            client.from("results").update({
                set("placement", placement)
                set("kills", kills)
                set("placement_points", pPts)
                set("total_points", tPts)
                if (shouldUpdateProof) {
                    set("proof_url", uploadedProofRef)
                }
            }) {
                filter { eq("id", resultId) }
            }
            refreshAll()
            ActionResult.Success("Result updated ($tPts pts)")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update result.")
        }
    }

    suspend fun verifyResult(resultId: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can verify results.")

        return try {
            client.from("results").update({
                set("verification_status", "verified")
                set("verified_by", adminId)
                set("verified_at", Formatters.nowUtcIso())
                set("rejection_reason", null as String?)
            }) {
                filter { eq("id", resultId) }
            }
            refreshAll()
            ActionResult.Success("Result verified! Leaderboard & stats updated.")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to verify result.")
        }
    }

    suspend fun rejectResult(resultId: String, reason: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can reject results.")
        val cleanReason = reason.trim()
        if (cleanReason.isEmpty()) {
            return ActionResult.Error("Rejection reason is mandatory.")
        }

        return try {
            client.from("results").update({
                set("verification_status", "rejected")
                set("verified_by", adminId)
                set("verified_at", Formatters.nowUtcIso())
                set("rejection_reason", cleanReason)
            }) {
                filter { eq("id", resultId) }
            }
            refreshAll()
            ActionResult.Success("Result rejected and excluded from rankings.")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to reject result.")
        }
    }

    suspend fun deleteResult(id: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can delete results.")
        return try {
            client.from("results").delete { filter { eq("id", id) } }
            refreshAll()
            ActionResult.Success("Result deleted")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to delete result.")
        }
    }

    suspend fun updatePlayerRole(playerId: String, newRole: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update player roles.")
        val cleanRole = newRole.trim().lowercase()
        if (cleanRole !in setOf("player", "admin")) {
            return ActionResult.Error("Invalid role: $newRole")
        }
        if (playerId == _state.value.currentUserId && cleanRole != "admin") {
            return ActionResult.Error("You cannot demote your own active admin account.")
        }
        return try {
            val existingRole = _state.value.userRoles.find { it.userId == playerId }
            if (existingRole != null) {
                client.from("srm_user_roles").update({ set("role", cleanRole) }) {
                    filter { eq("user_id", playerId) }
                }
            } else {
                client.from("srm_user_roles").insert(UserRoleRow(userId = playerId, role = cleanRole))
            }
            client.from("profiles").update({ set("role", cleanRole) }) {
                filter { eq("id", playerId) }
            }
            refreshAll()
            ActionResult.Success("Role updated to $cleanRole")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update role.")
        }
    }

    suspend fun deleteTeam(teamId: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can delete teams.")
        return try {
            client.from("team_members").delete { filter { eq("team_id", teamId) } }
            client.from("teams").delete { filter { eq("id", teamId) } }
            refreshAll()
            ActionResult.Success("Team deleted")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to delete team.")
        }
    }

    suspend fun addAnnouncement(title: String, message: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can publish announcements.")
        if (title.trim().isEmpty() || message.trim().isEmpty()) {
            return ActionResult.Error("Title and message are required.")
        }
        return try {
            client.from("announcements").insert(
                AnnouncementInsertDto(
                    title = title.trim(),
                    message = message.trim(),
                    published = true
                )
            )
            refreshAll()
            ActionResult.Success("Announcement published")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to publish announcement.")
        }
    }

    suspend fun toggleAnnouncementPublished(id: String, currentPublished: Boolean): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update announcements.")
        return try {
            client.from("announcements").update({ set("published", !currentPublished) }) {
                filter { eq("id", id) }
            }
            refreshAll()
            ActionResult.Success(if (!currentPublished) "Published" else "Moved to draft")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to update announcement.")
        }
    }

    suspend fun deleteAnnouncement(id: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can delete announcements.")
        return try {
            client.from("announcements").delete { filter { eq("id", id) } }
            refreshAll()
            ActionResult.Success("Announcement deleted")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to delete announcement.")
        }
    }

    // --- Admin Badge Management & Verified Auto-Award Synchronization ---

    suspend fun awardBadge(
        playerId: String,
        badgeType: BadgeType,
        reason: String,
        periodKey: String = "all_time"
    ): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can award badges.")
        if (!_state.value.badgesTableReady) {
            return ActionResult.Error("Run the additive SQL migration (player_badges) in Supabase first.")
        }
        val cleanPeriod = periodKey.trim().ifEmpty { "all_time" }
        val cleanReason = reason.trim().ifEmpty { "Awarded by Admin: ${badgeType.displayName}" }

        return try {
            val dto = PlayerBadgeUpsertDto(
                playerId = playerId,
                badgeCode = badgeType.code,
                awardType = "manual",
                reason = cleanReason,
                periodKey = cleanPeriod,
                awardedBy = adminId,
                revokedAt = null
            )
            client.from("player_badges").upsert(dto) {
                onConflict = "player_id,badge_code,period_key"
            }
            refreshAll()
            ActionResult.Success("${badgeType.displayName} awarded!")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to award badge.")
        }
    }

    suspend fun revokeBadge(badgeId: String): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can revoke badges.")
        if (!_state.value.badgesTableReady) {
            return ActionResult.Error("Run the additive SQL migration (player_badges) in Supabase first.")
        }

        return try {
            client.from("player_badges").update({
                set("revoked_at", Formatters.nowUtcIso())
            }) {
                filter { eq("id", badgeId) }
            }
            refreshAll()
            ActionResult.Success("Badge revoked")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to revoke badge.")
        }
    }

    suspend fun saveBadgeRule(rule: BadgeRuleRow): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can update badge rules.")
        if (!_state.value.rulesTableReady) {
            return ActionResult.Error("Run the additive SQL migration (badge_rules) in Supabase first.")
        }

        return try {
            client.from("badge_rules").upsert(
                rule.copy(
                    updatedBy = adminId,
                    updatedAt = Formatters.nowUtcIso()
                )
            )
            refreshAll()
            ActionResult.Success("Eligibility rules updated for ${rule.badgeCode}")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to save rule.")
        }
    }

    suspend fun syncAutomaticBadges(monthToCrown: String? = null): ActionResult {
        val client = requireClient() ?: return ActionResult.Error("Supabase is not configured.")
        val adminId = _state.value.currentUserId ?: return ActionResult.Error("Log in first.")
        if (!_state.value.isAdmin) return ActionResult.Error("Only verified admins can sync automatic awards.")
        if (!_state.value.badgesTableReady) {
            return ActionResult.Error("Run the additive SQL migration (player_badges) in Supabase first.")
        }

        val currentState = _state.value
        val candidates = BadgeEngine.evaluateAutomaticCandidates(
            profiles = currentState.profiles,
            results = currentState.results,
            matches = currentState.matches,
            teams = currentState.teams,
            teamMembers = currentState.teamMembers,
            rules = currentState.badgeRules
        ).toMutableList()

        if (!monthToCrown.isNullOrBlank()) {
            val monthlyWinner = BadgeEngine.computeMonthlyRankings(
                monthKey = monthToCrown,
                profiles = currentState.profiles,
                results = currentState.results,
                matches = currentState.matches,
                teams = currentState.teams,
                teamMembers = currentState.teamMembers,
                limit = 1
            ).firstOrNull()
            if (monthlyWinner != null) {
                candidates += AutoBadgeCandidate(
                    playerId = monthlyWinner.profile.id,
                    badgeType = BadgeType.MONTHLY_CHAMPION,
                    periodKey = "month:$monthToCrown",
                    reason = "Monthly Champion ($monthToCrown): #1 with ${monthlyWinner.stats.totalPoints} pts & ${monthlyWinner.stats.totalKills} kills."
                )
            }
        }

        val existingKeys = currentState.playerBadges.map {
            Triple(it.playerId, it.badgeCode, it.periodKey)
        }.toSet()

        val newAwards = candidates
            .distinctBy { Triple(it.playerId, it.badgeType.code, it.periodKey) }
            .filter { Triple(it.playerId, it.badgeType.code, it.periodKey) !in existingKeys }

        if (newAwards.isEmpty()) {
            return ActionResult.Success("All verified automatic badges are already up to date.")
        }

        return try {
            newAwards.forEach { candidate ->
                client.from("player_badges").insert(
                    PlayerBadgeUpsertDto(
                        playerId = candidate.playerId,
                        badgeCode = candidate.badgeType.code,
                        awardType = "automatic",
                        reason = candidate.reason,
                        periodKey = candidate.periodKey,
                        awardedBy = adminId
                    )
                )
            }
            refreshAll()
            ActionResult.Success("Issued ${newAwards.size} verified automatic badge(s)!")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Failed to sync automatic badges.")
        }
    }
}
