package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SrmState
import com.example.data.TeamRow
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.theme.ChamferedShape
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmPrimaryGlow
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun TeamsScreen(
    state: SrmState,
    onCreateTeamClick: () -> Unit,
    onJoinTeamClick: () -> Unit,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(eyebrow = "Squads", title = "Teams")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SrmGradientButton(
                    text = "Create team",
                    onClick = onCreateTeamClick,
                    testTag = "teams_create_button"
                )
                SrmOutlinedButton(
                    text = "Join team",
                    onClick = onJoinTeamClick,
                    testTag = "teams_join_button"
                )
            }
        }

        if (state.teams.isEmpty()) {
            item {
                Text(
                    text = "No teams created yet.",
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
                    val rows = state.teams.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowTeams ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowTeams.forEach { team ->
                                    TeamCard(
                                        team = team,
                                        state = state,
                                        onPlayerClick = onPlayerClick,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowTeams.size) {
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
private fun TeamCard(
    team: TeamRow,
    state: SrmState,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val members = state.teamMembers.filter { it.teamId == team.id }
    val shape = ChamferedShape(12.dp)

    Surface(
        color = SrmSurface,
        shape = shape,
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.linearGradient(listOf(SrmPrimary, SrmPrimaryGlow)))
                ) {
                    Text(
                        text = team.tag ?: "SRM",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${members.size}/4 members",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                }
            }

            if (!team.description.isNullOrBlank()) {
                Text(
                    text = team.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmMutedText
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                members.forEach { m ->
                    val player = state.profiles.find { it.id == m.playerId }
                    val ign = player?.ign ?: player?.username ?: "Player"
                    val isCaptain = team.createdBy == m.playerId ||
                        m.memberRole.equals("captain", ignoreCase = true)
                    Surface(
                        color = SrmSurfaceVariant,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.clickable { onPlayerClick(m.playerId) }
                    ) {
                        Text(
                            text = if (isCaptain) "$ign ★" else ign,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateTeamScreen(
    state: SrmState,
    isBusy: Boolean,
    onCreateTeam: (name: String, tag: String, description: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = state.currentUserId
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp)) {
            if (userId == null) {
                SrmPageHeader(title = "Log in to create a team")
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                return@Column
            }
            if (state.teamForPlayer(userId) != null) {
                SrmPageHeader(title = "You're already in a team")
                SrmGradientButton(text = "View my team", onClick = onNavigateToProfile)
                return@Column
            }

            SrmPageHeader(
                eyebrow = "Squad up",
                title = "Create team",
                subtitle = "You'll be registered as the squad captain."
            )

            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    SrmTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Team name",
                        placeholder = "e.g. Phoenix Raiders",
                        testTag = "create_team_name_input"
                    )
                    SrmTextField(
                        value = tag,
                        onValueChange = { if (it.length <= 5) tag = it.uppercase() },
                        label = "Team tag (2–5 letters)",
                        placeholder = "e.g. PHX",
                        testTag = "create_team_tag_input"
                    )
                    SrmTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Description (optional)",
                        placeholder = "Squad playstyle or campus roster note",
                        singleLine = false,
                        minLines = 2
                    )
                    SrmGradientButton(
                        text = if (isBusy) "Creating..." else "Create team",
                        enabled = !isBusy,
                        onClick = { onCreateTeam(name, tag, description) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "create_team_submit"
                    )
                }
            }
        }
    }
}

@Composable
fun JoinTeamScreen(
    state: SrmState,
    isBusy: Boolean,
    onJoinTeam: (teamId: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = state.currentUserId
    var query by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 580.dp)) {
                if (userId == null) {
                    SrmPageHeader(title = "Log in to join a team")
                    SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                    return@Column
                }
                if (state.teamForPlayer(userId) != null) {
                    SrmPageHeader(title = "You're already in a team")
                    SrmGradientButton(text = "View my team", onClick = onNavigateToProfile)
                    return@Column
                }

                SrmPageHeader(
                    eyebrow = "Squad up",
                    title = "Join team",
                    subtitle = "Search by team name or tag to join an open squad."
                )

                SrmTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "Search teams",
                    placeholder = "Team name or tag",
                    modifier = Modifier.padding(bottom = 14.dp)
                )

                val openTeams = state.teams.filter { team ->
                    val count = state.teamMembers.count { it.teamId == team.id }
                    val matchesQuery = query.isBlank() ||
                        team.name.contains(query, ignoreCase = true) ||
                        (team.tag?.contains(query, ignoreCase = true) == true)
                    count < 4 && matchesQuery
                }

                if (openTeams.isEmpty()) {
                    Text(
                        text = "No open teams match your search.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SrmMutedText
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        openTeams.forEach { team ->
                            val count = state.teamMembers.count { it.teamId == team.id }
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
                                            text = "$count/4 members" + (team.description?.let { " · $it" } ?: ""),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SrmMutedText
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    SrmGradientButton(
                                        text = "Join",
                                        enabled = !isBusy,
                                        onClick = { onJoinTeam(team.id) }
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
