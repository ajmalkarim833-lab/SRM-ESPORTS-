package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Formatters
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TournamentRules
import com.example.ui.SrmViewModel
import com.example.ui.components.BannerImage
import com.example.ui.components.LiveMatchCountdownBanner
import com.example.ui.components.ProofImagePreviewDialog
import com.example.ui.components.ProofThumbnail
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerificationStatusPill
import com.example.ui.components.rememberLiveNowMillis
import com.example.ui.components.rememberSrmImagePickers
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmDestructive
import com.example.ui.theme.SrmInputBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

private enum class AdminTab(val label: String) {
    PLAYERS("Players"),
    BADGES("Badges"),
    TEAMS("Teams"),
    TOURNAMENTS("Tournaments"),
    BANNERS("Banners"),
    MATCHES("Matches & Rooms"),
    RESULTS("Results"),
    NEWS("News")
}

@Composable
fun AdminScreen(
    state: SrmState,
    isBusy: Boolean,
    viewModel: SrmViewModel,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = remember(viewModel) { viewModel.asAdminActions() }
    AdminScreenContent(
        state = state,
        isBusy = isBusy,
        actions = actions,
        onNavigateToLogin = onNavigateToLogin,
        onShowError = { msg -> viewModel.showMessage(msg, isError = true) },
        onResolveProofUrl = { ref, forceRefresh -> viewModel.resolveProofSignedUrl(ref, forceRefresh) },
        modifier = modifier
    )
}

@Composable
fun AdminScreenContent(
    state: SrmState,
    isBusy: Boolean,
    actions: AdminDashboardActions,
    onNavigateToLogin: () -> Unit,
    initialTabIndex: Int = 0,
    onShowError: (String) -> Unit = {},
    onResolveProofUrl: suspend (String, Boolean) -> Result<String> = { ref, _ -> Result.success(ref) },
    modifier: Modifier = Modifier
) {
    if (!state.isAdmin) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = modifier
                .fillMaxSize()
                .background(SrmBackground)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                SrmPageHeader(
                    title = "Admins only",
                    subtitle = "Log in with an administrator account verified by Supabase."
                )
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
            }
        }
        return
    }

    val safeIndex = initialTabIndex.coerceIn(0, AdminTab.entries.lastIndex)
    var activeTab by remember(safeIndex) { mutableStateOf(AdminTab.entries[safeIndex]) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(eyebrow = "Control centre", title = "Admin dashboard")

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard("Players", state.profiles.size, Modifier.weight(1f))
                    AdminStatCard("Teams", state.teams.size, Modifier.weight(1f))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard("Tournaments", state.tournaments.size, Modifier.weight(1f))
                    AdminStatCard("Results", state.results.size, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Transparent Performance Formula Explanation
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "OFFICIAL PERFORMANCE & TIER FORMULA",
                        style = MaterialTheme.typography.labelLarge,
                        color = SrmPrimary
                    )
                    Text(
                        text = Scoring.FORMULA_EXPLANATION,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                AdminTab.entries.forEach { tab ->
                    FilterChip(
                        selected = tab == activeTab,
                        onClick = { activeTab = tab },
                        label = {
                            Text(
                                text = tab.label.uppercase(),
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
                        modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        item {
            when (activeTab) {
                AdminTab.PLAYERS -> PlayersAdminSection(state, isBusy, actions)
                AdminTab.BADGES -> BadgesAdminSection(state, isBusy, actions)
                AdminTab.TEAMS -> TeamsAdminSection(state, actions)
                AdminTab.TOURNAMENTS -> TournamentsAdminSection(state, isBusy, actions)
                AdminTab.BANNERS -> BannersAdminSection(state, isBusy, actions)
                AdminTab.MATCHES -> MatchesAdminSection(state, isBusy, actions)
                AdminTab.RESULTS -> ResultsAdminSection(state, isBusy, actions, onShowError, onResolveProofUrl)
                AdminTab.NEWS -> NewsAdminSection(state, isBusy, actions)
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        color = SrmSurface,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SrmMutedText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = count.toString(),
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                color = SrmPrimary
            )
        }
    }
}

@Composable
private fun PlayersAdminSection(state: SrmState, isBusy: Boolean, actions: AdminDashboardActions) {
    Surface(
        color = SrmSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            state.profiles.forEachIndexed { index, profile ->
                if (index > 0) HorizontalDivider(color = SrmBorder)
                val team = state.teamForPlayer(profile.id)
                val stats = Scoring.computePlayerStats(profile.id, state.results)
                val effectiveRole = state.userRoles
                    .find { it.userId == profile.id }
                    ?.role
                    ?: "player"
                val nextRole = if (effectiveRole.equals("admin", ignoreCase = true)) "player" else "admin"

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${profile.ign ?: profile.username ?: "Player"} (${effectiveRole.uppercase()})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${Formatters.deriveSrmPlayerId(profile.id)} · UID ${profile.ffUid ?: "—"} · ${team?.tag ?: "Free Agent"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                        Text(
                            text = "${stats.tier.label} · ${stats.starRating}★ · ${stats.totalPoints} pts · ${stats.totalKills} kills",
                            style = MaterialTheme.typography.labelSmall,
                            color = SrmPrimary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = !isBusy,
                        onClick = { actions.updatePlayerRole(profile.id, nextRole) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (nextRole == "admin") SrmSurfaceVariant else SrmPrimary,
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(if (nextRole == "admin") "Make Admin" else "Set Player")
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamsAdminSection(state: SrmState, actions: AdminDashboardActions) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.teams.forEach { team ->
            val memberCount = state.teamMembers.count { it.teamId == team.id }
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "[${team.tag ?: "SRM"}] ${team.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$memberCount/4 members" + (team.description?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    IconButton(onClick = { actions.deleteTeam(team.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete team", tint = SrmDestructive)
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentsAdminSection(state: SrmState, isBusy: Boolean, actions: AdminDashboardActions) {
    var name by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Squad") }
    var map by remember { mutableStateOf("Bermuda") }
    var totalSlots by remember { mutableStateOf("12") }
    var rules by remember { mutableStateOf("Mobile devices only.\nJoin room 10 minutes early.") }
    var startTime by remember { mutableStateOf("2026-12-20T18:00:00Z") }
    var bannerUrl by remember { mutableStateOf("") }

    var regFilter by remember { mutableStateOf("ALL") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        state.tournaments.forEach { tournament ->
            var statusMenuOpen by remember { mutableStateOf(false) }
            val regCount = TournamentRules.activeRegistrationCount(state.registrations, tournament.id)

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
                            Text(
                                text = tournament.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${TournamentRules.normalizeFormat(tournament.mode).label} · ${tournament.map ?: "Bermuda"} · $regCount/${tournament.totalSlots ?: 0} active slots",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                        }
                        StatusBadge(status = tournament.status)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { statusMenuOpen = true },
                                border = BorderStroke(1.dp, SrmInputBorder),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(tournament.status ?: "upcoming", color = MaterialTheme.colorScheme.onBackground)
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Change status")
                            }
                            DropdownMenu(
                                expanded = statusMenuOpen,
                                onDismissRequest = { statusMenuOpen = false }
                            ) {
                                listOf("upcoming", "live", "completed").forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st.uppercase()) },
                                        onClick = {
                                            actions.updateTournamentStatus(tournament.id, st)
                                            statusMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        IconButton(onClick = { actions.deleteTournament(tournament.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete tournament", tint = SrmDestructive)
                        }
                    }
                }
            }
        }

        // Registrations Management (Pending / Confirmed / Rejected)
        if (state.registrations.isNotEmpty()) {
            val pendingCount = state.registrations.count { (it.status ?: "pending").equals("pending", ignoreCase = true) }
            val filteredRegs = state.registrations.filter { reg ->
                regFilter == "ALL" || (reg.status ?: "pending").equals(regFilter, ignoreCase = true)
            }
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "REGISTRATIONS (${pendingCount} PENDING)",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        listOf("ALL", "PENDING", "CONFIRMED", "REJECTED").forEach { statusOpt ->
                            FilterChip(
                                selected = regFilter == statusOpt,
                                onClick = { regFilter = statusOpt },
                                label = { Text(statusOpt, style = MaterialTheme.typography.labelSmall) },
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
                    filteredRegs.forEach { reg ->
                        val tName = state.tournaments.find { it.id == reg.tournamentId }?.name ?: "Tournament"
                        val player = state.profiles.find { it.id == reg.playerId }
                        val pName = player?.ign ?: player?.username ?: "Player"
                        val tmName = state.teams.find { it.id == reg.teamId }?.name
                        val currentStatus = (reg.status ?: "pending").lowercase()
                        HorizontalDivider(color = SrmBorder)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tmName ?: pName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "$tName · ${currentStatus.uppercase()}" +
                                        (player?.ffUid?.let { " · UID $it" } ?: ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when (currentStatus) {
                                        "confirmed" -> SrmSuccess
                                        "rejected" -> SrmPrimary
                                        else -> Color(0xFFFFD54F)
                                    }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    enabled = !isBusy && currentStatus != "confirmed",
                                    onClick = { actions.updateRegistrationStatus(reg.id, "confirmed") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SrmPrimary)
                                ) {
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    enabled = !isBusy && currentStatus != "rejected",
                                    onClick = { actions.updateRegistrationStatus(reg.id, "rejected") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Create Tournament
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
                Text("NEW TOURNAMENT", style = MaterialTheme.typography.titleLarge)
                SrmTextField(value = name, onValueChange = { name = it }, label = "Name")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(value = mode, onValueChange = { mode = it }, label = "Mode (BR Solo/Duo/Squad)", modifier = Modifier.weight(1f))
                    SrmTextField(value = map, onValueChange = { map = it }, label = "Map", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(
                        value = totalSlots,
                        onValueChange = { totalSlots = it.filter(Char::isDigit) },
                        label = "Total slots",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    SrmTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = "Start ISO time",
                        modifier = Modifier.weight(1f)
                    )
                }
                SrmTextField(value = bannerUrl, onValueChange = { bannerUrl = it }, label = "Banner image URL")
                SrmTextField(value = rules, onValueChange = { rules = it }, label = "Rules", singleLine = false, minLines = 2)
                SrmGradientButton(
                    text = if (isBusy) "Creating..." else "Create tournament",
                    enabled = !isBusy,
                    onClick = {
                        actions.createTournament(name, mode, map, totalSlots, rules, startTime, bannerUrl) {
                            name = ""
                            bannerUrl = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun BannersAdminSection(state: SrmState, isBusy: Boolean, actions: AdminDashboardActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Manage tournament hero banners stored on tournaments.banner_url.",
            style = MaterialTheme.typography.bodyMedium,
            color = SrmMutedText
        )
        state.tournaments.forEach { tournament ->
            var url by remember(tournament.id, tournament.bannerUrl) {
                mutableStateOf(tournament.bannerUrl ?: "")
            }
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
                    Text(tournament.name, style = MaterialTheme.typography.titleMedium)
                    BannerImage(
                        imageUrl = url.ifBlank { null },
                        contentDescription = tournament.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7f)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    SrmTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = "Banner URL",
                        placeholder = "https://..."
                    )
                    SrmGradientButton(
                        text = "Save banner",
                        enabled = !isBusy,
                        onClick = { actions.updateTournamentBanner(tournament.id, url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchesAdminSection(state: SrmState, isBusy: Boolean, actions: AdminDashboardActions) {
    var selectedTournamentId by remember(state.tournaments) {
        mutableStateOf(state.tournaments.firstOrNull()?.id ?: "")
    }
    var tournamentMenuOpen by remember { mutableStateOf(false) }
    var matchName by remember { mutableStateOf("") }
    var map by remember { mutableStateOf("Bermuda") }
    var scheduledAt by remember { mutableStateOf("2026-12-20T18:30:00Z") }

    val nowMillis = rememberLiveNowMillis()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        state.matches.forEach { match ->
            val cachedRoom = state.matchRoomsCache[match.id]
            var roomId by remember(match.id, cachedRoom) { mutableStateOf(cachedRoom?.roomId ?: "") }
            var roomPass by remember(match.id, cachedRoom) { mutableStateOf(cachedRoom?.roomPassword ?: "") }
            var statusMenuOpen by remember { mutableStateOf(false) }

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
                            Text(match.matchName, style = MaterialTheme.typography.titleMedium)
                            val tName = state.tournaments.find { it.id == match.tournamentId }?.name ?: "Tournament"
                            Text(
                                text = "$tName · ${match.map ?: "Bermuda"} · ${Formatters.formatDate(match.scheduledAt)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                        }
                        Box {
                            OutlinedButton(
                                onClick = { statusMenuOpen = true },
                                border = BorderStroke(1.dp, SrmInputBorder)
                            ) {
                                Text(match.status ?: "upcoming")
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Match status")
                            }
                            DropdownMenu(expanded = statusMenuOpen, onDismissRequest = { statusMenuOpen = false }) {
                                listOf("upcoming", "live", "completed").forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st.uppercase()) },
                                        onClick = {
                                            actions.updateMatchStatus(match.id, st)
                                            statusMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    LiveMatchCountdownBanner(
                        match = match,
                        nowMillis = nowMillis,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SrmTextField(value = roomId, onValueChange = { roomId = it }, label = "Room ID", modifier = Modifier.weight(1f))
                        SrmTextField(value = roomPass, onValueChange = { roomPass = it }, label = "Room password", modifier = Modifier.weight(1f))
                    }
                    SrmGradientButton(
                        text = "Save room details",
                        enabled = !isBusy,
                        onClick = { actions.upsertMatchRoom(match.id, roomId, roomPass) }
                    )
                }
            }
        }

        // Create Match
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
                Text("NEW MATCH", style = MaterialTheme.typography.titleLarge)
                Box {
                    val tName = state.tournaments.find { it.id == selectedTournamentId }?.name ?: "Select tournament"
                    OutlinedButton(
                        onClick = { tournamentMenuOpen = true },
                        border = BorderStroke(1.dp, SrmInputBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tName, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = tournamentMenuOpen, onDismissRequest = { tournamentMenuOpen = false }) {
                        state.tournaments.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    selectedTournamentId = t.id
                                    tournamentMenuOpen = false
                                }
                            )
                        }
                    }
                }
                SrmTextField(value = matchName, onValueChange = { matchName = it }, label = "Match name", placeholder = "Match 1 - Qualifiers")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(value = map, onValueChange = { map = it }, label = "Map", modifier = Modifier.weight(1f))
                    SrmTextField(value = scheduledAt, onValueChange = { scheduledAt = it }, label = "Scheduled ISO", modifier = Modifier.weight(1f))
                }
                SrmGradientButton(
                    text = "Create match",
                    enabled = !isBusy,
                    onClick = {
                        actions.createMatch(selectedTournamentId, matchName, map, scheduledAt) {
                            matchName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ResultsAdminSection(
    state: SrmState,
    isBusy: Boolean,
    actions: AdminDashboardActions,
    onShowError: (String) -> Unit,
    onResolveProofUrl: suspend (String, Boolean) -> Result<String>
) {
    var selectedMatchId by remember(state.matches) {
        mutableStateOf(state.matches.firstOrNull()?.id ?: "")
    }
    var selectedPlayerId by remember(state.profiles) {
        mutableStateOf(state.profiles.firstOrNull()?.id ?: "")
    }
    var playerSearchQuery by remember { mutableStateOf("") }
    var placement by remember { mutableStateOf("1") }
    var kills by remember { mutableStateOf("0") }
    var proofUrl by remember { mutableStateOf("") }
    var addProofBytes by remember { mutableStateOf<ByteArray?>(null) }

    var matchMenuOpen by remember { mutableStateOf(false) }
    var playerMenuOpen by remember { mutableStateOf(false) }

    var statusFilter by remember { mutableStateOf("ALL") }
    var editingResultId by remember { mutableStateOf<String?>(null) }
    var editPlacement by remember { mutableStateOf("") }
    var editKills by remember { mutableStateOf("") }
    var editProofUrl by remember { mutableStateOf("") }
    var editProofBytes by remember { mutableStateOf<ByteArray?>(null) }

    var rejectingResultId by remember { mutableStateOf<String?>(null) }
    var rejectionReasonInput by remember { mutableStateOf("") }
    var inspectedProof by remember { mutableStateOf<Pair<String, String>?>(null) }

    val (openAddGallery, openAddCamera) = rememberSrmImagePickers(
        maxDim = 1280,
        capturePrefix = "admin_proof",
        onImageReady = { bytes -> addProofBytes = bytes },
        onError = onShowError
    )
    val (openEditGallery, openEditCamera) = rememberSrmImagePickers(
        maxDim = 1280,
        capturePrefix = "admin_edit_proof",
        onImageReady = { bytes -> editProofBytes = bytes },
        onError = onShowError
    )

    val filteredProfiles = remember(state.profiles, playerSearchQuery) {
        val q = playerSearchQuery.trim()
        if (q.isEmpty()) {
            state.profiles
        } else {
            state.profiles.filter { p ->
                (p.ign ?: "").contains(q, ignoreCase = true) ||
                    (p.username ?: "").contains(q, ignoreCase = true) ||
                    (p.ffUid ?: "").contains(q, ignoreCase = true) ||
                    Formatters.deriveSrmPlayerId(p.id).contains(q, ignoreCase = true)
            }
        }
    }

    val pendingCount = state.results.count { it.isPendingVerification }
    val verifiedCount = state.results.count { it.isVerified }
    val rejectedCount = state.results.count { it.isRejected }

    val filteredResults = remember(state.results, statusFilter) {
        state.results.filter { r ->
            when (statusFilter) {
                "PENDING" -> r.isPendingVerification
                "VERIFIED" -> r.isVerified
                "REJECTED" -> r.isRejected
                else -> true
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Filter Bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            listOf(
                "ALL" to "ALL (${state.results.size})",
                "PENDING" to "PENDING ($pendingCount)",
                "VERIFIED" to "VERIFIED ($verifiedCount)",
                "REJECTED" to "REJECTED ($rejectedCount)"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = statusFilter == key,
                    onClick = { statusFilter = key },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SrmPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = SrmSurfaceVariant,
                        labelColor = SrmMutedText
                    ),
                    border = null,
                    modifier = Modifier.testTag("admin_result_filter_${key.lowercase()}")
                )
            }
        }

        filteredResults.forEach { r ->
            val player = state.profiles.find { it.id == r.playerId }
            val playerName = player?.ign ?: player?.username ?: "Player"
            val srmId = r.playerId?.let { Formatters.deriveSrmPlayerId(it) } ?: "SRM-UNKNOWN"
            val ffUid = player?.ffUid ?: "—"
            val matchName = state.matches.find { it.id == r.matchId }?.matchName ?: "Match"
            val pts = r.totalPoints ?: Scoring.totalPoints(r.placement ?: 99, r.kills ?: 0)

            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (r.isPendingVerification) Color(0xFFFFD54F).copy(alpha = 0.6f) else SrmBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_result_card_${r.id}")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("#${r.placement ?: "-"} $playerName", style = MaterialTheme.typography.titleMedium)
                                VerificationStatusPill(status = r.verificationStatus)
                            }
                            Text(
                                text = "$srmId · FF UID: $ffUid",
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmPrimary
                            )
                            Text(
                                "$matchName · ${r.kills ?: 0} kills · $pts pts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                            if (r.isRejected && !r.rejectionReason.isNullOrBlank()) {
                                Text(
                                    text = "Rejection reason: ${r.rejectionReason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SrmPrimary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!r.proofUrl.isNullOrBlank()) {
                                ProofThumbnail(
                                    proofRef = r.proofUrl,
                                    contentDescription = "Result proof thumbnail",
                                    resolveSignedUrl = onResolveProofUrl,
                                    onClick = {
                                        inspectedProof = "$playerName · $matchName" to r.proofUrl
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("admin_proof_thumb_${r.id}")
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            IconButton(onClick = {
                                if (editingResultId == r.id) {
                                    editingResultId = null
                                    editProofBytes = null
                                } else {
                                    editingResultId = r.id
                                    editPlacement = (r.placement ?: 1).toString()
                                    editKills = (r.kills ?: 0).toString()
                                    editProofUrl = r.proofUrl ?: ""
                                    editProofBytes = null
                                }
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit result", tint = SrmPrimary)
                            }
                            IconButton(onClick = { actions.deleteResult(r.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete result", tint = SrmDestructive)
                            }
                        }
                    }

                    // Verification actions (Verify / Reject)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!r.isVerified) {
                            Button(
                                enabled = !isBusy,
                                onClick = { actions.verifyResult(r.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SrmSuccess),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.testTag("admin_verify_result_${r.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Verify", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!r.isRejected) {
                            OutlinedButton(
                                enabled = !isBusy,
                                onClick = {
                                    rejectingResultId = r.id
                                    rejectionReasonInput = r.rejectionReason ?: ""
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.testTag("admin_reject_result_${r.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = SrmPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Reject", color = SrmPrimary)
                            }
                        }
                        if (!r.proofUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { inspectedProof = "$playerName · $matchName" to r.proofUrl },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("View Proof", color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }

                    if (editingResultId == r.id) {
                        HorizontalDivider(color = SrmBorder)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SrmTextField(
                                value = editPlacement,
                                onValueChange = { editPlacement = it.filter(Char::isDigit) },
                                label = "Placement",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            SrmTextField(
                                value = editKills,
                                onValueChange = { editKills = it.filter(Char::isDigit) },
                                label = "Kills",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val editPreview = remember(editProofBytes) {
                            editProofBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
                        }
                        if (editPreview != null) {
                            Image(
                                bitmap = editPreview,
                                contentDescription = "Replacement proof preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 120.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SrmOutlinedButton(text = "Camera Proof", onClick = openEditCamera, modifier = Modifier.weight(1f))
                            SrmOutlinedButton(text = "Gallery Proof", onClick = openEditGallery, modifier = Modifier.weight(1f))
                        }
                        SrmTextField(
                            value = editProofUrl,
                            onValueChange = { editProofUrl = it },
                            label = "Or proof image URL"
                        )
                        SrmGradientButton(
                            text = "Save correction",
                            enabled = !isBusy,
                            onClick = {
                                actions.updateResult(
                                    resultId = r.id,
                                    placement = editPlacement,
                                    kills = editKills,
                                    proofUrl = editProofUrl,
                                    proofBytes = editProofBytes
                                )
                                editingResultId = null
                                editProofBytes = null
                            }
                        )
                    }
                }
            }
        }

        // Add Result (with IGN/SRM ID/UID player search & proof camera/gallery upload)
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
                Text("ENTER VERIFIED MATCH RESULT", style = MaterialTheme.typography.titleLarge)

                Box {
                    val mName = state.matches.find { it.id == selectedMatchId }?.matchName ?: "Select match"
                    OutlinedButton(
                        onClick = { matchMenuOpen = true },
                        border = BorderStroke(1.dp, SrmInputBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(mName, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = matchMenuOpen, onDismissRequest = { matchMenuOpen = false }) {
                        state.matches.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.matchName) },
                                onClick = {
                                    selectedMatchId = m.id
                                    matchMenuOpen = false
                                }
                            )
                        }
                    }
                }

                SrmTextField(
                    value = playerSearchQuery,
                    onValueChange = { playerSearchQuery = it },
                    label = "Filter player (IGN, SRM ID, or FF UID)",
                    placeholder = "e.g. BLAZE, SRM-1111, or 248910...",
                    testTag = "admin_result_player_search"
                )

                Box {
                    val selectedProfile = state.profiles.find { it.id == selectedPlayerId }
                    val pLabel = selectedProfile?.let {
                        "${it.ign ?: it.username ?: "Player"} · ${Formatters.deriveSrmPlayerId(it.id)} · UID ${it.ffUid ?: "—"}"
                    } ?: "Select player (${filteredProfiles.size} matches)"
                    OutlinedButton(
                        onClick = { playerMenuOpen = true },
                        border = BorderStroke(1.dp, SrmInputBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(pLabel, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = playerMenuOpen, onDismissRequest = { playerMenuOpen = false }) {
                        filteredProfiles.forEach { p ->
                            DropdownMenuItem(
                                text = {
                                    Text("${p.ign ?: p.username ?: "Player"} · ${Formatters.deriveSrmPlayerId(p.id)} · UID ${p.ffUid ?: "—"}")
                                },
                                onClick = {
                                    selectedPlayerId = p.id
                                    playerMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(
                        value = placement,
                        onValueChange = { placement = it.filter(Char::isDigit) },
                        label = "Placement",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    SrmTextField(
                        value = kills,
                        onValueChange = { kills = it.filter(Char::isDigit) },
                        label = "Kills",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }

                val pVal = placement.toIntOrNull()
                val kVal = kills.toIntOrNull()
                if (pVal != null && pVal >= 1 && kVal != null && kVal >= 0) {
                    Text(
                        text = "Auto Score: ${Scoring.totalPoints(pVal, kVal)} pts (Placement ${Scoring.placementPoints(pVal)} + $kVal kills)",
                        fontFamily = OrbitronFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFD54F)
                    )
                }

                val addPreview = remember(addProofBytes) {
                    addProofBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
                }
                if (addPreview != null) {
                    Image(
                        bitmap = addPreview,
                        contentDescription = "Selected proof image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 130.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmOutlinedButton(text = "Camera Proof", onClick = openAddCamera, modifier = Modifier.weight(1f))
                    SrmOutlinedButton(text = "Gallery Proof", onClick = openAddGallery, modifier = Modifier.weight(1f))
                }
                SrmTextField(value = proofUrl, onValueChange = { proofUrl = it }, label = "Or proof screenshot URL (optional)")

                SrmGradientButton(
                    text = if (isBusy) "Saving..." else "Add verified result",
                    enabled = !isBusy,
                    onClick = {
                        actions.addResult(selectedMatchId, selectedPlayerId, placement, kills, proofUrl, addProofBytes) {
                            proofUrl = ""
                            addProofBytes = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    rejectingResultId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { rejectingResultId = null },
            containerColor = SrmSurface,
            title = { Text("REJECT SUBMISSION", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter a clear reason so the player knows why their screenshot/result was rejected and can resubmit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SrmMutedText
                    )
                    SrmTextField(
                        value = rejectionReasonInput,
                        onValueChange = { rejectionReasonInput = it },
                        label = "Rejection reason (required)",
                        placeholder = "e.g. Blurry scoreboard / UID mismatch / duplicate",
                        singleLine = false,
                        minLines = 2,
                        testTag = "admin_rejection_reason_input"
                    )
                }
            },
            confirmButton = {
                SrmGradientButton(
                    text = "Confirm Reject",
                    enabled = !isBusy && rejectionReasonInput.trim().isNotEmpty(),
                    onClick = {
                        actions.rejectResult(targetId, rejectionReasonInput)
                        rejectingResultId = null
                        rejectionReasonInput = ""
                    },
                    testTag = "admin_confirm_reject_btn"
                )
            },
            dismissButton = {
                TextButton(onClick = { rejectingResultId = null }) {
                    Text("CANCEL", color = SrmMutedText)
                }
            }
        )
    }

    inspectedProof?.let { (title, url) ->
        ProofImagePreviewDialog(
            proofUrl = url,
            title = title,
            resolveSignedUrl = onResolveProofUrl,
            onDismiss = { inspectedProof = null }
        )
    }
}

@Composable
private fun NewsAdminSection(state: SrmState, isBusy: Boolean, actions: AdminDashboardActions) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.announcements.forEach { announcement ->
            val isPublished = announcement.published != false
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(announcement.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(announcement.message, style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { actions.toggleAnnouncementPublished(announcement.id, isPublished) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPublished) SrmPrimary else SrmSurfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(if (isPublished) "Published" else "Draft")
                        }
                        IconButton(onClick = { actions.deleteAnnouncement(announcement.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete announcement", tint = SrmDestructive)
                        }
                    }
                }
            }
        }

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
                Text("NEW ANNOUNCEMENT", style = MaterialTheme.typography.titleLarge)
                SrmTextField(value = title, onValueChange = { title = it }, label = "Title")
                SrmTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = "Message",
                    singleLine = false,
                    minLines = 3
                )
                SrmGradientButton(
                    text = if (isBusy) "Publishing..." else "Post announcement",
                    enabled = !isBusy,
                    onClick = {
                        actions.addAnnouncement(title, message) {
                            title = ""
                            message = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
