package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Formatters
import com.example.data.MatchRoomRow
import com.example.data.RegistrationValidationResult
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TournamentRules
import com.example.ui.components.BadgeInlineStrip
import com.example.ui.components.BannerImage
import com.example.ui.components.LiveMatchCountdownBanner
import com.example.ui.components.OpenFreeFireButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TournamentCard
import com.example.ui.components.rememberLiveNowMillis
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

private enum class TournamentFilter(val label: String, val key: String?) {
    ALL("All", null),
    LIVE("Live", "live"),
    UPCOMING("Upcoming", "upcoming"),
    COMPLETED("Completed", "completed")
}

@Composable
fun TournamentsScreen(
    state: SrmState,
    onSelectTournament: (String) -> Unit,
    onNavigateToJoinedMatches: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(TournamentFilter.ALL) }
    val filtered = remember(state.tournaments, selectedFilter) {
        state.tournaments.filter { t ->
            selectedFilter.key == null || t.status.equals(selectedFilter.key, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SrmPageHeader(
                    eyebrow = "Compete",
                    title = "Tournaments",
                    subtitle = "Pick your battle and register your squad.",
                    modifier = Modifier.weight(1f)
                )
                if (state.currentUserId != null) {
                    SrmOutlinedButton(
                        text = "My Matches",
                        onClick = onNavigateToJoinedMatches,
                        testTag = "tournaments_joined_matches_btn"
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                TournamentFilter.entries.forEach { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SrmPrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = SrmSurfaceVariant,
                            labelColor = SrmMutedText
                        ),
                        border = null,
                        modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "No tournaments found.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SrmMutedText
                )
            }
        } else {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 840.dp -> 3
                        maxWidth >= 560.dp -> 2
                        else -> 1
                    }
                    val rows = filtered.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowItems.forEach { tournament ->
                                    val regCount = state.registrations.count {
                                        it.tournamentId == tournament.id &&
                                            !it.status.equals("rejected", ignoreCase = true)
                                    }
                                    TournamentCard(
                                        tournament = tournament,
                                        registeredCount = regCount,
                                        onClick = { onSelectTournament(tournament.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TournamentDetailScreen(
    tournamentId: String,
    state: SrmState,
    onBackToTournaments: () -> Unit,
    onRegisterClick: (String) -> Unit,
    onMatchRoomClick: (String) -> Unit,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tournament = state.tournaments.find { it.id == tournamentId }
    if (tournament == null) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxSize()
                .background(SrmBackground)
                .padding(24.dp)
        ) {
            Text(
                text = "Tournament not found.",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(12.dp))
            SrmOutlinedButton(text = "Back to tournaments", onClick = onBackToTournaments)
        }
        return
    }

    val registrations = remember(state.registrations, tournament.id) {
        state.registrations.filter {
            it.tournamentId == tournament.id && TournamentRules.isActiveSlotRegistration(it)
        }
    }
    val userTeamId = state.currentUserId?.let { state.teamForPlayer(it)?.id }
    val myRegistration = remember(state.registrations, tournament.id, state.currentUserId, userTeamId) {
        TournamentRules.findUserRegistrationForTournament(
            registrations = state.registrations,
            tournamentId = tournament.id,
            userId = state.currentUserId,
            userTeamId = userTeamId
        )
    }
    val nowMillis = rememberLiveNowMillis()
    val matches = remember(state.matches, tournament.id) {
        state.matches.filter { it.tournamentId == tournament.id }
    }
    val matchIds = remember(matches) { matches.map { it.id }.toSet() }
    val results = remember(state.results, matchIds) {
        state.results
            .filter { it.isVerified && it.matchId != null && matchIds.contains(it.matchId) }
            .sortedByDescending {
                it.totalPoints ?: Scoring.totalPoints(it.placement ?: 99, it.kills ?: 0)
            }
    }

    val totalSlots = tournament.totalSlots ?: 0
    val isFull = totalSlots > 0 && registrations.size >= totalSlots
    val isCompleted = tournament.status.equals("completed", ignoreCase = true)

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                BannerImage(
                    imageUrl = tournament.bannerUrl,
                    contentDescription = tournament.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    SrmBackground.copy(alpha = 0.72f),
                                    SrmBackground
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    StatusBadge(status = tournament.status)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tournament.name.uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                // Action Card
                if (!isCompleted) {
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "TOURNAMENT REGISTRATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmMutedText
                            )
                            Text(
                                text = "${TournamentRules.normalizeFormat(tournament.mode).label.uppercase()} · ${if (totalSlots > 0) "${registrations.size}/$totalSlots" else "${registrations.size}"} ACTIVE SLOTS",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            val myStatus = myRegistration?.status?.trim()?.lowercase()
                            when (myStatus) {
                                "confirmed" -> Text(
                                    text = "CONFIRMED · Approved by Admin. Custom room credentials unlocked.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SrmSuccess
                                )
                                "pending" -> Text(
                                    text = "PENDING APPROVAL · Submitted and consuming 1 provisional slot until Admin reviews.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFD54F)
                                )
                                "rejected" -> Text(
                                    text = "PREVIOUS REGISTRATION REJECTED · Does not occupy a slot. Fix squad/eligibility and re-apply below.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SrmPrimary
                                )
                            }
                            SrmGradientButton(
                                text = when {
                                    myStatus == "confirmed" -> "View registration"
                                    myStatus == "pending" -> "Awaiting approval"
                                    isFull -> "Slots full"
                                    myStatus == "rejected" -> "Re-apply now"
                                    else -> "Register now"
                                },
                                enabled = !isFull || myStatus == "confirmed" || myStatus == "pending",
                                onClick = { onRegisterClick(tournament.id) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "register_team_button"
                            )
                        }
                    }
                }

                // 4 Stat Tiles
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatTile(
                            icon = Icons.Filled.EmojiEvents,
                            label = "Mode",
                            value = tournament.mode,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.Group,
                            label = "Slots",
                            value = if (totalSlots > 0) "${registrations.size}/$totalSlots" else "${registrations.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatTile(
                            icon = Icons.Filled.Map,
                            label = "Map",
                            value = tournament.map ?: "Bermuda",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.CalendarToday,
                            label = "Starts",
                            value = Formatters.formatDate(tournament.startTime),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Rules
                if (!tournament.rules.isNullOrBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "RULES",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        tournament.rules.lines().filter { it.isNotBlank() }.forEach { rule ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "▸", color = SrmPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = rule.trim(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                // Matches Schedule & Match Rooms
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "MATCHES",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (matches.isEmpty()) {
                        Text(
                            text = "No matches scheduled yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    } else {
                        matches.forEach { match ->
                            val resolvedLifecycle = TournamentRules.resolveMatchStatus(match, nowMillis)
                            val roomUnlocked = TournamentRules.canAccessMatchRoom(
                                match = match,
                                isAdmin = state.isAdmin,
                                userId = state.currentUserId,
                                userTeamId = userTeamId,
                                registrations = state.registrations
                            )
                            Surface(
                                color = SrmSurface,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SrmBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = match.matchName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                                StatusBadge(status = resolvedLifecycle.label)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${match.map ?: tournament.map ?: "Bermuda"} · ${Formatters.formatDate(match.scheduledAt)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SrmMutedText
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        SrmOutlinedButton(
                                            text = if (roomUnlocked) "Room" else "Locked",
                                            onClick = { onMatchRoomClick(match.id) },
                                            testTag = "match_room_btn_${match.id}"
                                        )
                                    }
                                    LiveMatchCountdownBanner(
                                        match = match,
                                        nowMillis = nowMillis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Registered Participant Cards (with player photos & earned badges)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "REGISTERED PARTICIPANTS",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (registrations.isEmpty()) {
                        Text(
                            text = "No registrations yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            registrations.forEach { reg ->
                                val team = reg.teamId?.let { tid -> state.teams.find { it.id == tid } }
                                val player = reg.playerId?.let { pid -> state.profiles.find { it.id == pid } }
                                val teamRosterIds = if (team != null) {
                                    state.teamMembers.filter { it.teamId == team.id }.map { it.playerId }
                                } else {
                                    listOfNotNull(player?.id)
                                }
                                val participantBadges = teamRosterIds
                                    .flatMap { state.badgesFor(it) }
                                    .distinctBy { it.type }
                                val leadProfile = player ?: teamRosterIds.firstOrNull()?.let { pid ->
                                    state.profiles.find { it.id == pid }
                                }
                                val titleLabel = when {
                                    team != null -> "[${team.tag ?: "SRM"}] ${team.name}"
                                    player != null -> player.ign ?: player.username ?: "Player"
                                    else -> "Participant"
                                }
                                val subtitleLabel = when {
                                    team != null && leadProfile != null ->
                                        "Captain: ${leadProfile.ign ?: leadProfile.username ?: "Player"} · ${teamRosterIds.size} members"
                                    player != null ->
                                        "${Formatters.deriveSrmPlayerId(player.id)} · UID ${player.ffUid ?: "—"}"
                                    else -> "Registered Entry"
                                }

                                Surface(
                                    color = SrmSurface,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, SrmBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .let {
                                            if (leadProfile != null) it.clickable { onPlayerClick(leadProfile.id) }
                                            else it
                                        }
                                        .testTag("participant_card_${reg.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        PlayerAvatar(
                                            avatarUrl = leadProfile?.avatarUrl,
                                            contentDescription = "$titleLabel avatar",
                                            size = 44.dp
                                        )
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = titleLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Text(
                                                text = subtitleLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SrmMutedText
                                            )
                                            if (participantBadges.isNotEmpty()) {
                                                BadgeInlineStrip(badges = participantBadges, maxVisible = 3)
                                            }
                                        }
                                        StatusBadge(status = reg.status ?: "confirmed")
                                    }
                                }
                            }
                        }
                    }
                }

                // Results Table
                if (results.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "RESULTS",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            color = SrmSurface,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, SrmBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SrmSurfaceVariant)
                                        .padding(12.dp)
                                ) {
                                    Text("POS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(0.7f))
                                    Text("PLAYER", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(2f))
                                    Text("KILLS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                                    Text("PTS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                                }
                                results.forEach { r ->
                                    HorizontalDivider(color = SrmBorder)
                                    val player = state.profiles.find { it.id == r.playerId }
                                    val pts = r.totalPoints ?: Scoring.totalPoints(r.placement ?: 99, r.kills ?: 0)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = player != null) {
                                                player?.let { onPlayerClick(it.id) }
                                            }
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = "#${r.placement ?: "-"}",
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = SrmPrimary,
                                            modifier = Modifier.weight(0.7f)
                                        )
                                        Text(
                                            text = player?.ign ?: player?.username ?: "Player",
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(2f)
                                        )
                                        Text(
                                            text = (r.kills ?: 0).toString(),
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(0.8f)
                                        )
                                        Text(
                                            text = pts.toString(),
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SrmSurface,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SrmPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SrmMutedText
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun TournamentRegisterScreen(
    tournamentId: String,
    state: SrmState,
    isBusy: Boolean,
    onConfirmRegister: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToJoinTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tournament = state.tournaments.find { it.id == tournamentId }
    val userId = state.currentUserId
    val userProfile = state.currentProfile

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 580.dp)) {
            if (tournament == null) {
                Text("Tournament not found.", color = MaterialTheme.colorScheme.onBackground)
                return@Column
            }
            if (userId == null) {
                SrmPageHeader(
                    title = "Log in first",
                    subtitle = "You need an account to register."
                )
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                return@Column
            }

            val format = TournamentRules.normalizeFormat(tournament.mode)
            val isSolo = TournamentRules.isSoloFormat(tournament.mode)
            val team = state.teamForPlayer(userId)
            val isCaptain = team != null && state.isTeamCaptain(userId, team)
            val teamMemberCount = if (team != null) {
                state.teamMembers.count { it.teamId == team.id }
            } else 0

            if (!isSolo && team == null) {
                SrmPageHeader(
                    title = "Join a team first",
                    subtitle = "${format.label} tournaments require a squad (${format.requiredSquadSize ?: "team"} players)."
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SrmGradientButton(text = "Create team", onClick = onNavigateToCreateTeam)
                    SrmOutlinedButton(text = "Join team", onClick = onNavigateToJoinTeam)
                }
                return@Column
            }

            val existingReg = TournamentRules.findUserRegistrationForTournament(
                registrations = state.registrations,
                tournamentId = tournament.id,
                userId = userId,
                userTeamId = team?.id
            )
            val validation = TournamentRules.validateRegistration(
                tournament = tournament,
                userId = userId,
                team = team,
                isCaptain = isCaptain,
                teamMemberCount = teamMemberCount,
                allRegistrations = state.registrations
            )

            SrmPageHeader(eyebrow = "Registration", title = tournament.name)

            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (team != null && !isSolo) {
                        KeyValueLine("Team", "[${team.tag ?: "SRM"}] ${team.name}")
                        val requiredCount = format.requiredSquadSize
                        if (requiredCount != null) {
                            KeyValueLine("Squad Size", "$teamMemberCount / $requiredCount required")
                        }
                    } else {
                        KeyValueLine("Player", userProfile?.ign ?: userProfile?.username ?: "You")
                    }
                    KeyValueLine("Format", format.label)
                    KeyValueLine("Map", tournament.map ?: "Bermuda")
                    val activeSlots = TournamentRules.activeRegistrationCount(state.registrations, tournament.id)
                    KeyValueLine(
                        "Active Slots",
                        if ((tournament.totalSlots ?: 0) > 0) "$activeSlots / ${tournament.totalSlots}" else "$activeSlots"
                    )

                    if (team != null && !isSolo) {
                        val members = state.teamMembers.filter { it.teamId == team.id }
                        Column {
                            Text(
                                text = "ROSTER",
                                style = MaterialTheme.typography.labelMedium,
                                color = SrmMutedText,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            members.forEach { member ->
                                val player = state.profiles.find { it.id == member.playerId }
                                HorizontalDivider(color = SrmBorder)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = player?.ign ?: player?.username ?: "Player",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "UID ${player?.ffUid ?: "—"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                            }
                        }
                    }

                    val regStatus = existingReg?.status?.trim()?.lowercase()
                    when {
                        regStatus == "confirmed" -> {
                            Text(
                                text = "Registration CONFIRMED by Admin! Custom Room ID & Password are unlocked for your matches.",
                                style = MaterialTheme.typography.titleMedium,
                                color = SrmSuccess
                            )
                        }
                        regStatus == "pending" -> {
                            Text(
                                text = "Registration PENDING Admin approval. Room credentials stay locked until an Admin approves your entry.",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFD54F)
                            )
                        }
                        validation is RegistrationValidationResult.Denied -> {
                            Text(
                                text = validation.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmPrimary
                            )
                            SrmGradientButton(
                                text = "Submit for approval",
                                enabled = false,
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "confirm_tournament_register"
                            )
                        }
                        else -> {
                            if (regStatus == "rejected") {
                                Text(
                                    text = "Your previous registration was rejected. Submitting now creates a new pending request.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SrmPrimary
                                )
                            } else {
                                Text(
                                    text = "New registrations start as PENDING and require Admin approval before unlocking match rooms.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SrmMutedText
                                )
                            }
                            SrmGradientButton(
                                text = if (isBusy) "Submitting..." else "Submit for approval",
                                enabled = !isBusy,
                                onClick = { onConfirmRegister(tournament.id) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "confirm_tournament_register"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyValueLine(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = SrmMutedText)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun MatchRoomScreen(
    matchId: String,
    state: SrmState,
    fetchRoom: suspend (String) -> MatchRoomRow?,
    onCopied: (String) -> Unit,
    onNavigateToTournament: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val match = state.matches.find { it.id == matchId }
    val userId = state.currentUserId
    val clipboard = LocalClipboardManager.current
    val nowMillis = rememberLiveNowMillis()

    val myTeam = userId?.let { state.teamForPlayer(it) }
    val allowed = match != null && TournamentRules.canAccessMatchRoom(
        match = match,
        isAdmin = state.isAdmin,
        userId = userId,
        userTeamId = myTeam?.id,
        registrations = state.registrations
    )

    val myRegistration = if (match?.tournamentId != null) {
        TournamentRules.findUserRegistrationForTournament(
            registrations = state.registrations,
            tournamentId = match.tournamentId,
            userId = userId,
            userTeamId = myTeam?.id
        )
    } else null

    var loadingRoom by remember(matchId, allowed) { mutableStateOf(allowed) }
    var room by remember(matchId, state.matchRoomsCache, allowed) {
        mutableStateOf(if (allowed) state.matchRoomsCache[matchId] else null)
    }

    // Security check: only query match_rooms when user is Admin or has a CONFIRMED registration
    LaunchedEffect(matchId, userId, allowed) {
        if (!allowed) {
            room = null
            loadingRoom = false
            return@LaunchedEffect
        }
        loadingRoom = true
        room = fetchRoom(matchId)
        loadingRoom = false
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 580.dp)) {
            if (match == null) {
                Text(
                    text = "Match not found.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                return@Column
            }

            val lifecycle = TournamentRules.resolveMatchStatus(match, nowMillis)

            SrmPageHeader(
                eyebrow = "Match room · ${lifecycle.label}",
                title = match.matchName,
                subtitle = "${match.map ?: "Bermuda"} · ${Formatters.formatDate(match.scheduledAt)}"
            )

            LiveMatchCountdownBanner(
                match = match,
                nowMillis = nowMillis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            )

            when {
                !allowed -> {
                    val regStatus = myRegistration?.status?.trim()?.lowercase()
                    val lockMessage = when {
                        userId == null -> "Log in to verify your confirmed tournament registration and unlock Room credentials."
                        regStatus == "pending" -> "Your registration is PENDING Admin approval. Room ID & Password remain locked until your entry is confirmed."
                        regStatus == "rejected" -> "Your registration was REJECTED. Only Admin-confirmed participants can view Room ID & Password."
                        else -> "Room details are protected and visible only to Admin-confirmed participants."
                    }
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = SrmPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = lockMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (userId != null && match.tournamentId != null) {
                                SrmGradientButton(
                                    text = "View tournament",
                                    onClick = { onNavigateToTournament(match.tournamentId) }
                                )
                            } else {
                                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                            }
                        }
                    }
                }
                loadingRoom -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        CircularProgressIndicator(color = SrmPrimary)
                    }
                }
                room == null || (room?.roomId.isNullOrBlank() && room?.roomPassword.isNullOrBlank()) -> {
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "No match room credentials published yet. Check back 10 minutes before match start.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SrmMutedText
                            )
                            OpenFreeFireButton(
                                onLaunchFeedback = { result -> onCopied(result.message) }
                            )
                        }
                    }
                }
                else -> {
                    val activeRoom = room!!
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(
                            "Room ID" to (activeRoom.roomId ?: "—"),
                            "Password" to (activeRoom.roomPassword ?: "—")
                        ).forEach { (label, value) ->
                            Surface(
                                color = SrmSurface,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SrmMutedText
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = value,
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 24.sp,
                                            letterSpacing = 3.sp,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(value))
                                            onCopied("Copied $label")
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = SrmSurfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("copy_${label.lowercase().replace(" ", "_")}")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label")
                                    }
                                }
                            }
                        }

                        OpenFreeFireButton(
                            onLaunchFeedback = { result -> onCopied(result.message) }
                        )

                        Text(
                            text = "Do not share these room credentials outside your confirmed squad.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                }
            }
        }
    }
}
