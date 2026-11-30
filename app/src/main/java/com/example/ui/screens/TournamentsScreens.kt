package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.data.PlayerRole
import com.example.data.Scoring
import com.example.data.SeedData
import com.example.data.SrmState
import com.example.data.TournamentStatus
import com.example.ui.components.BannerImage
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TournamentCard
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

private enum class TournamentFilter(val label: String, val status: TournamentStatus?) {
    ALL("All", null),
    LIVE("Live", TournamentStatus.LIVE),
    UPCOMING("Upcoming", TournamentStatus.UPCOMING),
    COMPLETED("Completed", TournamentStatus.COMPLETED)
}

@Composable
fun TournamentsScreen(
    state: SrmState,
    onSelectTournament: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(TournamentFilter.ALL) }
    val filtered = remember(state.tournaments, selectedFilter) {
        state.tournaments.filter { selectedFilter.status == null || it.status == selectedFilter.status }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Compete",
                title = "Tournaments",
                subtitle = "Pick your battle and register your squad."
            )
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
                    text = "No tournaments here yet.",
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
                                    TournamentCard(
                                        tournament = tournament,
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

    val results = remember(state.results, tournament.id) {
        state.results
            .filter { it.tournamentId == tournament.id }
            .sortedByDescending { Scoring.totalPoints(it.placement, it.kills) }
    }
    val isFull = tournament.teamIds.size >= tournament.slots

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                BannerImage(
                    image = SeedData.ASSET_HERO,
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
                // Entry Fee + Action Card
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
                            text = "ENTRY FEE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SrmMutedText
                        )
                        Text(
                            text = Formatters.formatINR(tournament.entryFee),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (tournament.status == TournamentStatus.UPCOMING) {
                            SrmGradientButton(
                                text = if (isFull) "Slots full" else "Register team",
                                enabled = !isFull,
                                onClick = { onRegisterClick(tournament.id) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "register_team_button"
                            )
                        }
                        if (tournament.room != null && tournament.status != TournamentStatus.COMPLETED) {
                            SrmOutlinedButton(
                                text = "Match room",
                                onClick = { onMatchRoomClick(tournament.id) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "match_room_button"
                            )
                        }
                    }
                }

                // 4 Stat Tiles (2x2 grid on phones)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatTile(
                            icon = Icons.Filled.EmojiEvents,
                            label = "Prize pool",
                            value = Formatters.formatINR(tournament.prizePool),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.Group,
                            label = "Teams",
                            value = "${tournament.teamIds.size}/${tournament.slots}",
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
                            value = tournament.map,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.CalendarToday,
                            label = "Starts",
                            value = Formatters.formatDate(tournament.date),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Rules
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RULES",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    tournament.rules.forEach { rule ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "▸",
                                color = SrmPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = rule,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Registered Teams
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "REGISTERED TEAMS",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (tournament.teamIds.isEmpty()) {
                        Text(
                            text = "No teams registered yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tournament.teamIds.forEach { tid ->
                                val team = state.teams.find { it.id == tid }
                                Surface(
                                    color = SrmSurfaceVariant,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "[${team?.tag ?: "?"}] ${team?.name ?: "Unknown"}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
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
                                    Text("TEAM", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(2f))
                                    Text("KILLS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                                    Text("PTS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                                }
                                results.forEach { r ->
                                    HorizontalDivider(color = SrmBorder)
                                    val teamName = state.teams.find { it.id == r.teamId }?.name ?: "Unknown"
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = "#${r.placement}",
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = SrmPrimary,
                                            modifier = Modifier.weight(0.7f)
                                        )
                                        Text(
                                            text = teamName,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(2f)
                                        )
                                        Text(
                                            text = r.kills.toString(),
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(0.8f)
                                        )
                                        Text(
                                            text = Scoring.totalPoints(r.placement, r.kills).toString(),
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
    onConfirmRegister: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToJoinTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tournament = state.tournaments.find { it.id == tournamentId }
    val user = state.currentUser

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
            if (user == null) {
                SrmPageHeader(
                    title = "Log in first",
                    subtitle = "You need an account to register."
                )
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                return@Column
            }
            val team = state.teams.find { it.id == user.teamId }
            if (team == null) {
                SrmPageHeader(
                    title = "Join a team first",
                    subtitle = "Tournaments are played as teams."
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SrmGradientButton(text = "Create team", onClick = onNavigateToCreateTeam)
                    SrmOutlinedButton(text = "Join team", onClick = onNavigateToJoinTeam)
                }
                return@Column
            }

            val alreadyRegistered = tournament.teamIds.contains(team.id)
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
                    KeyValueLine("Team", "[${team.tag}] ${team.name}")
                    KeyValueLine("Mode", tournament.mode.label)
                    KeyValueLine("Entry fee", Formatters.formatINR(tournament.entryFee))

                    Column {
                        Text(
                            text = "ROSTER",
                            style = MaterialTheme.typography.labelMedium,
                            color = SrmMutedText,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        team.memberIds.forEach { memberId ->
                            val player = state.players.find { it.id == memberId }
                            HorizontalDivider(color = SrmBorder)
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = player?.ign ?: "Unknown",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "UID ${player?.uid ?: "—"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SrmMutedText
                                )
                            }
                        }
                    }

                    if (alreadyRegistered) {
                        Text(
                            text = "Your team is registered.",
                            style = MaterialTheme.typography.titleMedium,
                            color = SrmSuccess
                        )
                    } else {
                        SrmGradientButton(
                            text = "Confirm registration",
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
    tournamentId: String,
    state: SrmState,
    onCopied: (String) -> Unit,
    onNavigateToTournament: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tournament = state.tournaments.find { it.id == tournamentId }
    val room = tournament?.room
    val user = state.currentUser
    val clipboard = LocalClipboardManager.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 580.dp)) {
            if (tournament == null || room == null) {
                Text(
                    text = "No match room published yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                return@Column
            }

            SrmPageHeader(
                eyebrow = "Match room",
                title = tournament.name,
                subtitle = "${room.map} · ${Formatters.formatDate(room.startTime)}"
            )

            val allowed = user != null && (
                user.role == PlayerRole.ADMIN ||
                    (user.teamId != null && tournament.teamIds.contains(user.teamId))
                )

            if (allowed) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Room ID" to room.roomId, "Password" to room.password).forEach { (label, value) ->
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
                    Text(
                        text = "Do not share these details outside your team.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                }
            } else {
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
                            text = "Room details are visible only to registered teams.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (user != null) {
                            SrmGradientButton(
                                text = "Register team",
                                onClick = { onNavigateToTournament(tournament.id) }
                            )
                        } else {
                            SrmGradientButton(
                                text = "Log in",
                                onClick = onNavigateToLogin
                            )
                        }
                    }
                }
            }
        }
    }
}
