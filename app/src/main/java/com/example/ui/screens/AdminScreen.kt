package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Formatters
import com.example.data.PlayerRole
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TournamentStatus
import com.example.ui.SrmViewModel
import com.example.ui.components.BannerImage
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.components.StatusBadge
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmDestructive
import com.example.ui.theme.SrmInputBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

private enum class AdminTab(val label: String) {
    BANNERS("Banners"),
    TOURNAMENTS("Tournaments"),
    TEAMS("Teams"),
    PLAYERS("Players"),
    RESULTS("Results"),
    NEWS("News")
}

@Composable
fun AdminScreen(
    state: SrmState,
    viewModel: SrmViewModel,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser
    if (user?.role != PlayerRole.ADMIN) {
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
                    subtitle = "Log in with an admin account."
                )
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
            }
        }
        return
    }

    var activeTab by remember { mutableStateOf(AdminTab.BANNERS) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(eyebrow = "Control centre", title = "Admin dashboard")

            // 4 KPI Cards (2x2 on phones)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard("Tournaments", state.tournaments.size, Modifier.weight(1f))
                    AdminStatCard("Teams", state.teams.size, Modifier.weight(1f))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard("Players", state.players.size, Modifier.weight(1f))
                    AdminStatCard("Results", state.results.size, Modifier.weight(1f))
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
                AdminTab.BANNERS -> BannersAdminSection(state, viewModel)
                AdminTab.TOURNAMENTS -> TournamentsAdminSection(state, viewModel)
                AdminTab.TEAMS -> TeamsAdminSection(state, viewModel)
                AdminTab.PLAYERS -> PlayersAdminSection(state, viewModel)
                AdminTab.RESULTS -> ResultsAdminSection(state, viewModel)
                AdminTab.NEWS -> NewsAdminSection(state, viewModel)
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
private fun BannersAdminSection(state: SrmState, viewModel: SrmViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.banners.forEach { banner ->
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
                        BannerImage(
                            image = banner.image,
                            contentDescription = banner.title,
                            modifier = Modifier
                                .width(150.dp)
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        IconButton(onClick = { viewModel.deleteBanner(banner.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete banner", tint = SrmDestructive)
                        }
                    }
                    SrmTextField(
                        value = banner.title,
                        onValueChange = { viewModel.updateBanner(banner.id, title = it) },
                        label = "Banner title"
                    )
                    SrmTextField(
                        value = banner.subtitle,
                        onValueChange = { viewModel.updateBanner(banner.id, subtitle = it) },
                        label = "Banner subtitle"
                    )
                    SrmTextField(
                        value = banner.ctaLabel,
                        onValueChange = { viewModel.updateBanner(banner.id, ctaLabel = it) },
                        label = "Button label"
                    )
                    SrmTextField(
                        value = banner.image,
                        onValueChange = { viewModel.updateBanner(banner.id, image = it) },
                        label = "Image URL or asset key"
                    )
                }
            }
        }
        SrmGradientButton(
            text = "Add banner",
            onClick = { viewModel.addBanner() },
            testTag = "admin_add_banner_button"
        )
    }
}

@Composable
private fun TournamentsAdminSection(state: SrmState, viewModel: SrmViewModel) {
    var name by remember { mutableStateOf("") }
    var prize by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf("") }
    var slots by remember { mutableStateOf("12") }
    var map by remember { mutableStateOf("Bermuda") }
    var date by remember { mutableStateOf("2026-12-20T18:00") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        state.tournaments.forEach { tournament ->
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
                            Text(
                                text = tournament.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${Formatters.formatINR(tournament.prizePool)} · ${tournament.teamIds.size}/${tournament.slots} teams",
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
                                Text(tournament.status.label, color = MaterialTheme.colorScheme.onBackground)
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Change status")
                            }
                            DropdownMenu(
                                expanded = statusMenuOpen,
                                onDismissRequest = { statusMenuOpen = false }
                            ) {
                                TournamentStatus.entries.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st.label) },
                                        onClick = {
                                            viewModel.updateTournamentStatus(tournament.id, st)
                                            statusMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        IconButton(onClick = { viewModel.deleteTournament(tournament.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete tournament", tint = SrmDestructive)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SrmTextField(
                            value = tournament.room?.roomId ?: "",
                            onValueChange = { viewModel.updateTournamentRoom(tournament.id, roomId = it, password = null) },
                            label = "Room ID",
                            modifier = Modifier.weight(1f)
                        )
                        SrmTextField(
                            value = tournament.room?.password ?: "",
                            onValueChange = { viewModel.updateTournamentRoom(tournament.id, roomId = null, password = it) },
                            label = "Room password",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Create New Tournament Form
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
                    text = "NEW TOURNAMENT",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SrmTextField(value = name, onValueChange = { name = it }, label = "Name")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(
                        value = prize,
                        onValueChange = { prize = it.filter(Char::isDigit) },
                        label = "Prize ₹",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    SrmTextField(
                        value = fee,
                        onValueChange = { fee = it.filter(Char::isDigit) },
                        label = "Entry ₹",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(
                        value = slots,
                        onValueChange = { slots = it.filter(Char::isDigit) },
                        label = "Slots",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    SrmTextField(
                        value = map,
                        onValueChange = { map = it },
                        label = "Map",
                        modifier = Modifier.weight(1f)
                    )
                }
                SrmTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = "Start (YYYY-MM-DDTHH:mm)",
                    placeholder = "2026-12-20T18:00"
                )
                SrmGradientButton(
                    text = "Create",
                    onClick = {
                        val res = viewModel.createTournament(name, prize, fee, slots, map, date)
                        if (res is com.example.data.ActionResult.Success) {
                            name = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TeamsAdminSection(state: SrmState, viewModel: SrmViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.teams.forEach { team ->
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
                    Column {
                        Text(
                            text = "[${team.tag}] ${team.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${team.memberIds.size} members · code ${team.joinCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    IconButton(onClick = { viewModel.deleteTeam(team.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete team", tint = SrmDestructive)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayersAdminSection(state: SrmState, viewModel: SrmViewModel) {
    Surface(
        color = SrmSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            state.players.forEachIndexed { index, player ->
                if (index > 0) HorizontalDivider(color = SrmBorder)
                val teamTag = state.teams.find { it.id == player.teamId }?.tag ?: "—"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = player.ign,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (player.role == PlayerRole.ADMIN) {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SrmPrimary
                                )
                            }
                        }
                        Text(
                            text = "UID ${player.uid} · ${player.email} · [$teamTag]",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    if (player.role != PlayerRole.ADMIN) {
                        IconButton(onClick = { viewModel.deletePlayer(player.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove player", tint = SrmDestructive)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsAdminSection(state: SrmState, viewModel: SrmViewModel) {
    var selectedTournamentId by remember(state.tournaments) {
        mutableStateOf(state.tournaments.firstOrNull()?.id ?: "")
    }
    var selectedTeamId by remember(state.teams) {
        mutableStateOf(state.teams.firstOrNull()?.id ?: "")
    }
    var placement by remember { mutableStateOf("1") }
    var kills by remember { mutableStateOf("0") }
    var tournamentMenuOpen by remember { mutableStateOf(false) }
    var teamMenuOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.results.forEach { r ->
            val teamName = state.teams.find { it.id == r.teamId }?.name ?: "Unknown"
            val tournamentName = state.tournaments.find { it.id == r.tournamentId }?.name ?: "Unknown"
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
                            text = "#${r.placement} $teamName",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$tournamentName · ${r.kills} kills · ${Scoring.totalPoints(r.placement, r.kills)} pts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    IconButton(onClick = { viewModel.deleteResult(r.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete result", tint = SrmDestructive)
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
                Text(
                    text = "ADD RESULT",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Tournament selector
                Box {
                    val tName = state.tournaments.find { it.id == selectedTournamentId }?.name ?: "Select tournament"
                    OutlinedButton(
                        onClick = { tournamentMenuOpen = true },
                        border = BorderStroke(1.dp, SrmInputBorder),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tName, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select tournament")
                    }
                    DropdownMenu(
                        expanded = tournamentMenuOpen,
                        onDismissRequest = { tournamentMenuOpen = false }
                    ) {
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

                // Team selector
                Box {
                    val tmName = state.teams.find { it.id == selectedTeamId }?.name ?: "Select team"
                    OutlinedButton(
                        onClick = { teamMenuOpen = true },
                        border = BorderStroke(1.dp, SrmInputBorder),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tmName, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select team")
                    }
                    DropdownMenu(
                        expanded = teamMenuOpen,
                        onDismissRequest = { teamMenuOpen = false }
                    ) {
                        state.teams.forEach { tm ->
                            DropdownMenuItem(
                                text = { Text(tm.name) },
                                onClick = {
                                    selectedTeamId = tm.id
                                    teamMenuOpen = false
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

                SrmGradientButton(
                    text = "Add result",
                    onClick = {
                        viewModel.addResult(selectedTournamentId, selectedTeamId, placement, kills)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun NewsAdminSection(state: SrmState, viewModel: SrmViewModel) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.announcements.forEach { announcement ->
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
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = announcement.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { viewModel.togglePinAnnouncement(announcement.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (announcement.pinned) SrmPrimary else SrmSurfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(if (announcement.pinned) "Pinned" else "Pin")
                        }
                        IconButton(onClick = { viewModel.deleteAnnouncement(announcement.id) }) {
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
                Text(
                    text = "NEW ANNOUNCEMENT",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SrmTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title"
                )
                SrmTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = "Message",
                    singleLine = false,
                    minLines = 3
                )
                SrmGradientButton(
                    text = "Post",
                    onClick = {
                        val res = viewModel.addAnnouncement(title, body)
                        if (res is com.example.data.ActionResult.Success) {
                            title = ""
                            body = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
