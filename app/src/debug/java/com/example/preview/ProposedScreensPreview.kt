package com.example.preview

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BadgeEngine
import com.example.data.BadgeType
import com.example.data.Formatters
import com.example.data.PlayerBadgeDisplay
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.AnimatedBadgeCrest
import com.example.ui.components.BadgeInlineStrip
import com.example.ui.components.BadgeMiniChip
import com.example.ui.components.EsportsPlayerCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PlayerBadgeCollectionSection
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.badgeStyle
import com.example.ui.theme.ChamferedShape
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmPrimaryGlow
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

/**
 * 1. PROPOSED SPLASH SCREEN (Debug Preview Only)
 */
@Composable
fun ProposedSplashScreen(
    onEnterArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "splash_pulse")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1D0B0C), SrmBackground, Color(0xFF0A0808))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        listOf(SrmPrimary.copy(alpha = 0.28f * glowAlpha), Color.Transparent)
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            Surface(
                color = SrmPrimary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "FREE FIRE · SEASON 4 ARENA",
                    style = MaterialTheme.typography.labelSmall,
                    color = SrmPrimary,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Spacer(Modifier.height(26.dp))

            Image(
                painter = painterResource(R.drawable.ic_srm_launcher_fg_1796056439582),
                contentDescription = "SRM ESPORTS emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(126.dp)
                    .clip(CircleShape)
                    .border(3.dp, SrmPrimary.copy(alpha = glowAlpha), CircleShape)
            )

            Spacer(Modifier.height(22.dp))

            Text(
                text = buildAnnotatedString {
                    append("SRM")
                    withStyle(SpanStyle(color = SrmPrimary)) {
                        append(" ESPORTS")
                    }
                },
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                letterSpacing = 2.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "COMPETE · CONQUER · REPEAT",
                style = MaterialTheme.typography.labelMedium,
                color = SrmMutedText,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(34.dp))

            LinearProgressIndicator(
                color = SrmPrimary,
                trackColor = SrmSurfaceVariant,
                modifier = Modifier
                    .width(210.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "SYNCING TOURNAMENTS & VERIFIED STATS...",
                style = MaterialTheme.typography.labelSmall,
                color = SrmMutedText,
                modifier = Modifier.alpha(glowAlpha)
            )

            Spacer(Modifier.height(32.dp))

            SrmGradientButton(
                text = "Enter Arena",
                onClick = onEnterArena
            )
        }
    }
}

/**
 * 2. PROPOSED SETTINGS SCREEN (Debug Preview Only)
 */
@Composable
fun ProposedSettingsScreen(
    state: SrmState,
    onActionMessage: (String) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var notifyMatchRooms by remember { mutableStateOf(true) }
    var notifyTournaments by remember { mutableStateOf(true) }
    var notifyAnnouncements by remember { mutableStateOf(true) }
    var highPerformanceMode by remember { mutableStateOf(false) }

    val profile = state.currentProfile
    val srmId = profile?.let { Formatters.deriveSrmPlayerId(it.id) } ?: "GUEST"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Proposed Screen · Preferences",
                title = "Settings",
                subtitle = "Manage notifications, display options, and account security."
            )
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    PlayerAvatar(
                        avatarUrl = profile?.avatarUrl,
                        contentDescription = "Account avatar",
                        size = 50.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.ign ?: "Not signed in",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$srmId · ${state.currentUserEmail ?: "Preview Guest"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    SrmOutlinedButton(
                        text = "Profile",
                        onClick = onOpenProfile
                    )
                }
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = SrmPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ALERTS & MATCH ROOMS", style = MaterialTheme.typography.titleMedium)
                    }
                    SettingsToggleRow(
                        title = "Match Room Credentials Alerts",
                        subtitle = "Notify 10 minutes before custom room opens",
                        checked = notifyMatchRooms,
                        onCheckedChange = {
                            notifyMatchRooms = it
                            onActionMessage("Preview: Match room alerts ${if (it) "enabled" else "muted"}")
                        }
                    )
                    HorizontalDivider(color = SrmBorder)
                    SettingsToggleRow(
                        title = "Tournament Registration Updates",
                        subtitle = "Status alerts for squad approvals & brackets",
                        checked = notifyTournaments,
                        onCheckedChange = {
                            notifyTournaments = it
                            onActionMessage("Preview: Tournament alerts ${if (it) "enabled" else "muted"}")
                        }
                    )
                    HorizontalDivider(color = SrmBorder)
                    SettingsToggleRow(
                        title = "Official Announcements",
                        subtitle = "Monthly Champion results & rule updates",
                        checked = notifyAnnouncements,
                        onCheckedChange = {
                            notifyAnnouncements = it
                            onActionMessage("Preview: News alerts ${if (it) "enabled" else "muted"}")
                        }
                    )
                }
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = SrmPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("VISUALS & PERFORMANCE", style = MaterialTheme.typography.titleMedium)
                    }
                    SettingsToggleRow(
                        title = "Battery Saver Badge Mode",
                        subtitle = "Reduce flame & spark shader intensity on older devices",
                        checked = highPerformanceMode,
                        onCheckedChange = {
                            highPerformanceMode = it
                            onActionMessage("Preview: Battery saver badge mode ${if (it) "ON" else "OFF"}")
                        }
                    )
                }
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = SrmPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("PRIVACY & PLAY COMPLIANCE", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "• Media selection uses zero-permission Android Photo Picker.\n• Official stats & achievement badges are server-verified and read-only.\n• Private email and mobile are never displayed on Public Profiles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                    HorizontalDivider(color = SrmBorder)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Build", style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                        Text("SRM ESPORTS v1.0 (Debug Preview)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            SrmOutlinedButton(
                text = "Sign out (Preview)",
                onClick = { onActionMessage("Preview only: Sign out simulated") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SrmPrimary)
        )
    }
}

/**
 * 3. PROPOSED TEAM DETAILS SCREEN (Debug Preview Only)
 */
@Composable
fun ProposedTeamDetailScreen(
    teamId: String,
    state: SrmState,
    onPlayerClick: (String) -> Unit,
    onTournamentClick: (String) -> Unit,
    onActionMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val team = state.teams.find { it.id == teamId } ?: state.teams.firstOrNull()
    val clipboard = LocalClipboardManager.current

    if (team == null) {
        Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().background(SrmBackground)) {
            Text("No sample team found.", color = SrmMutedText)
        }
        return
    }

    val members = state.teamMembers.filter { it.teamId == team.id }
    val memberStats = members.map { m ->
        val profile = state.profiles.find { it.id == m.playerId }
        val stats = Scoring.computePlayerStats(m.playerId, state.results, state.leaderboard.find { it.playerId == m.playerId })
        Triple(m, profile, stats)
    }
    val totalTeamKills = memberStats.sumOf { it.third.totalKills }
    val totalTeamPoints = memberStats.sumOf { it.third.totalPoints }
    val teamEvents = state.registrations.filter { it.teamId == team.id }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Proposed Screen · Squad Dossier",
                title = "[${team.tag ?: "SRM"}] ${team.name}",
                subtitle = team.description ?: "Registered SRM Free Fire competitive roster."
            )
        }

        // Squad Hero Crest & Summary
        item {
            Surface(
                color = SrmSurface,
                shape = ChamferedShape(14.dp),
                border = BorderStroke(1.2.dp, SrmPrimary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(SrmPrimary, SrmPrimaryGlow)))
                        ) {
                            Text(
                                text = team.tag ?: "SRM",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(team.name.uppercase(), style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${members.size}/4 ACTIVE PLAYERS · SQUAD ID ${team.id.take(8).uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TeamMetricBox("ROSTER", "${members.size}/4", Modifier.weight(1f))
                        TeamMetricBox("KILLS", totalTeamKills.toString(), Modifier.weight(1f))
                        TeamMetricBox("POINTS", totalTeamPoints.toString(), Modifier.weight(1f))
                        TeamMetricBox("EVENTS", teamEvents.size.toString(), Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SrmGradientButton(
                            text = "Copy Tag",
                            onClick = {
                                val tag = team.tag ?: team.name
                                clipboard.setText(AnnotatedString(tag))
                                onActionMessage("Copied squad tag [$tag]")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SrmOutlinedButton(
                            text = "Invite Player",
                            onClick = { onActionMessage("Preview only: Share squad invite link") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Full 4-Slot Roster with Roles & Badges
        item {
            Text("ACTIVE ROSTER (${members.size}/4)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                memberStats.forEach { (member, profile, stats) ->
                    val isCaptain = state.isTeamCaptain(member.playerId, team)
                    val badges = state.badgesFor(member.playerId)
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            width = if (isCaptain) 1.4.dp else 1.dp,
                            color = if (isCaptain) SrmPrimary.copy(alpha = 0.65f) else SrmBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayerClick(member.playerId) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            PlayerAvatar(
                                avatarUrl = profile?.avatarUrl,
                                contentDescription = profile?.ign ?: "Member",
                                size = 48.dp
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = profile?.ign ?: profile?.username ?: "Player",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (isCaptain) {
                                        Surface(color = SrmPrimary, shape = RoundedCornerShape(4.dp)) {
                                            Text(
                                                text = "CAPTAIN ★",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${profile?.gameplayRole ?: "Squad Member"} · UID ${profile?.ffUid ?: "—"} · ${stats.totalPoints} pts",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SrmMutedText
                                )
                                if (badges.isNotEmpty()) {
                                    BadgeInlineStrip(badges = badges, maxVisible = 3)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Registered Tournaments
        item {
            Text("TOURNAMENT ENTRIES", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (teamEvents.isEmpty()) {
                Text("No tournament registrations yet.", style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    teamEvents.forEach { reg ->
                        val t = state.tournaments.find { it.id == reg.tournamentId } ?: return@forEach
                        Surface(
                            color = SrmSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SrmBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTournamentClick(t.id) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${t.mode} · ${t.map ?: "Bermuda"} · ${Formatters.formatDate(t.startTime)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                                StatusBadge(status = reg.status ?: "confirmed")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = SrmBackground,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            Text(
                text = value,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                color = SrmPrimary
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = SrmMutedText)
        }
    }
}

/**
 * 4. PROPOSED ALL MATCHES SCHEDULE SCREEN (Debug Preview Only)
 */
@Composable
fun ProposedAllMatchesScreen(
    state: SrmState,
    onOpenMatchRoom: (String) -> Unit,
    onOpenTournament: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf("ALL") }
    val filteredMatches = remember(state.matches, filter) {
        state.matches.filter { m ->
            filter == "ALL" || m.status.equals(filter, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Proposed Screen · Schedule",
                title = "All Matches",
                subtitle = "Global match timetable across all SRM tournaments."
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                listOf("ALL", "LIVE", "UPCOMING", "COMPLETED").forEach { key ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(key, style = MaterialTheme.typography.labelLarge) },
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

        filteredMatches.forEach { match ->
            item(key = match.id) {
                val tournament = state.tournaments.find { it.id == match.tournamentId }
                Surface(
                    color = SrmSurface,
                    shape = ChamferedShape(10.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (match.status.equals("live", true)) SrmPrimary else SrmBorder
                    ),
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
                            Text(
                                text = (tournament?.name ?: "SRM Tournament").uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(status = match.status)
                        }
                        Text(match.matchName, style = MaterialTheme.typography.titleLarge)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Map, contentDescription = null, tint = SrmMutedText, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(match.map ?: "Bermuda", style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = SrmMutedText, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(Formatters.formatDate(match.scheduledAt), style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            SrmGradientButton(
                                text = "Match Room",
                                onClick = { onOpenMatchRoom(match.id) },
                                modifier = Modifier.weight(1f)
                            )
                            if (tournament != null) {
                                SrmOutlinedButton(
                                    text = "Event",
                                    onClick = { onOpenTournament(tournament.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 5. PROPOSED MATCH RESULTS SCREEN (Debug Preview Only)
 */
@Composable
fun ProposedMatchResultsScreen(
    state: SrmState,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val matchesWithResults = remember(state.matches, state.results) {
        val idsWithResults = state.results.mapNotNull { it.matchId }.toSet()
        state.matches.filter { it.id in idsWithResults }
    }
    var selectedMatchId by remember(matchesWithResults) {
        mutableStateOf(matchesWithResults.firstOrNull()?.id ?: "")
    }
    val selectedMatch = matchesWithResults.find { it.id == selectedMatchId }
    val matchResults = remember(state.results, selectedMatchId) {
        state.results
            .filter { it.matchId == selectedMatchId }
            .sortedWith(compareBy<com.example.data.ResultRow> { it.placement ?: 99 }.thenByDescending { it.totalPoints ?: 0 })
    }
    val booyahEntry = matchResults.firstOrNull { it.placement == 1 } ?: matchResults.firstOrNull()
    val booyahPlayer = booyahEntry?.playerId?.let { pid -> state.profiles.find { it.id == pid } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Proposed Screen · Official Standings",
                title = "Match Results",
                subtitle = "Verified per-match placement, kill points, and Booyah winners."
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                matchesWithResults.forEach { m ->
                    FilterChip(
                        selected = m.id == selectedMatchId,
                        onClick = { selectedMatchId = m.id },
                        label = { Text(m.matchName, style = MaterialTheme.typography.labelLarge) },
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

        if (booyahEntry != null && booyahPlayer != null) {
            item {
                val booyahPts = booyahEntry.totalPoints
                    ?: Scoring.totalPoints(booyahEntry.placement ?: 1, booyahEntry.kills ?: 0)
                Surface(
                    shape = ChamferedShape(12.dp),
                    border = BorderStroke(1.2.dp, Color(0xFFFFD54F).copy(alpha = 0.75f)),
                    color = Color(0xFF251D0A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayerClick(booyahPlayer.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        PlayerAvatar(
                            avatarUrl = booyahPlayer.avatarUrl,
                            contentDescription = booyahPlayer.ign ?: "Booyah Winner",
                            borderColor = Color(0xFFFFD54F),
                            size = 54.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BOOYAH #1 · ${selectedMatch?.map ?: "BERMUDA"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD54F)
                            )
                            Text(
                                text = booyahPlayer.ign ?: booyahPlayer.username ?: "Winner",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            BadgeInlineStrip(badges = state.badgesFor(booyahPlayer.id), maxVisible = 3)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$booyahPts PTS",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color(0xFFFFD54F)
                            )
                            Text(
                                text = "${booyahEntry.kills ?: 0} KILLS",
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmMutedText
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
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
                        Text("POS", style = MaterialTheme.typography.labelSmall, color = SrmMutedText, modifier = Modifier.weight(0.6f))
                        Text("PLAYER", style = MaterialTheme.typography.labelSmall, color = SrmMutedText, modifier = Modifier.weight(2f))
                        Text("KILLS", style = MaterialTheme.typography.labelSmall, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                        Text("PTS", style = MaterialTheme.typography.labelSmall, color = SrmMutedText, modifier = Modifier.weight(0.8f))
                    }
                    matchResults.forEach { res ->
                        HorizontalDivider(color = SrmBorder)
                        val player = state.profiles.find { it.id == res.playerId }
                        val pts = res.totalPoints ?: Scoring.totalPoints(res.placement ?: 99, res.kills ?: 0)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = player != null) { player?.let { onPlayerClick(it.id) } }
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "#${res.placement ?: "-"}",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (res.placement == 1) Color(0xFFFFD54F) else SrmPrimary,
                                modifier = Modifier.weight(0.6f)
                            )
                            Column(modifier = Modifier.weight(2f)) {
                                Text(
                                    text = player?.ign ?: player?.username ?: "Player",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                player?.let {
                                    BadgeInlineStrip(badges = state.badgesFor(it.id), maxVisible = 2)
                                }
                            }
                            Text((res.kills ?: 0).toString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(0.8f))
                            Text(pts.toString(), fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 6. DEDICATED PERFORMANCE CARDS TIER SHOWCASE (GOLD / SILVER / BRONZE)
 */
@Composable
fun PerformanceCardsShowcaseScreen(
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val allEightBadges = remember {
        BadgeType.entries.mapIndexed { idx, type ->
            PlayerBadgeDisplay(
                id = "all8_$idx",
                playerId = PreviewSampleData.PLAYER_BLAZE,
                type = type,
                isAutomatic = type.supportsAutoAward,
                reason = type.description,
                periodKey = if (type == BadgeType.MONTHLY_CHAMPION) "month:2026-10" else "all_time",
                awardedAt = "2026-11-28T20:00:00Z",
                isPersisted = true
            )
        }
    }

    val showcaseEntries = listOf(
        Triple(PreviewSampleData.PLAYER_BLAZE, "GOLD TIER · PRO + 4 EARNED BADGES", null),
        Triple(PreviewSampleData.PLAYER_BLAZE, "GOLD TIER · ALL 8 BADGES (NEAT UPPER-RIGHT STACK)", allEightBadges),
        Triple(PreviewSampleData.PLAYER_NOVA, "SILVER TIER · BEST IGL HONOR", null),
        Triple(PreviewSampleData.PLAYER_VIPER, "SILVER TIER · BEST SNIPER HONOR", null),
        Triple(PreviewSampleData.PLAYER_ACE, "BRONZE TIER · NO PHOTO (SRM LOGO FALLBACK)", null)
    )
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Performance Tier System",
                title = "Player Performance Cards",
                subtitle = "Prominent player portrait with face-safe upper-right floating badges, all 8 badge tiers, and SRM logo fallback when no photo exists."
            )
        }
        showcaseEntries.forEachIndexed { index, (pid, label, overrideBadges) ->
            val profile = state.profiles.find { it.id == pid } ?: return@forEachIndexed
            val team = state.teamForPlayer(pid)
            val stats = Scoring.computePlayerStats(pid, state.results, state.leaderboard.find { it.playerId == pid })
            val badges = overrideBadges ?: state.badgesFor(pid)
            item(key = "${pid}_$index") {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = SrmPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                EsportsPlayerCard(
                    profile = profile,
                    team = team,
                    stats = stats,
                    badges = badges
                )
            }
        }
    }
}

/**
 * 7. DEDICATED ACHIEVEMENT BADGE GALLERY (ALL 8 ANIMATED BADGES + COLLECTION)
 */
@Composable
fun BadgesShowcaseScreen(
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val allEightDisplay = remember {
        BadgeType.entries.mapIndexed { idx, type ->
            PlayerBadgeDisplay(
                id = "showcase_$idx",
                playerId = PreviewSampleData.PLAYER_BLAZE,
                type = type,
                isAutomatic = type.supportsAutoAward,
                reason = type.description,
                periodKey = if (type == BadgeType.MONTHLY_CHAMPION) "month:2026-10" else "all_time",
                awardedAt = "2026-11-28T20:00:00Z",
                isPersisted = true
            )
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
            SrmPageHeader(
                eyebrow = "8 Prestige Honors",
                title = "Achievement Badges",
                subtitle = "Live animated emblems, inline chips, and full profile badge collection."
            )
        }
        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("ALL 8 ANIMATED CRESTS", style = MaterialTheme.typography.titleMedium)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth >= 520.dp) 4 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BadgeType.entries.chunked(cols).forEach { rowTypes ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowTypes.forEach { badgeType ->
                                        val style = badgeStyle(badgeType)
                                        Surface(
                                            color = SrmBackground,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, style.primary.copy(alpha = 0.5f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(10.dp)
                                            ) {
                                                AnimatedBadgeCrest(type = badgeType, size = 62.dp)
                                                Text(
                                                    text = badgeType.displayName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = style.metallicLight,
                                                    textAlign = TextAlign.Center
                                                )
                                                BadgeMiniChip(
                                                    badge = allEightDisplay.first { it.type == badgeType }
                                                )
                                            }
                                        }
                                    }
                                    repeat(cols - rowTypes.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            PlayerBadgeCollectionSection(badges = allEightDisplay)
        }
    }
}
