package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SrmState
import com.example.data.Team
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
                    text = "Join with code",
                    onClick = onJoinTeamClick,
                    testTag = "teams_join_button"
                )
            }
        }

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamCard(
    team: Team,
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val shape = ChamferedShape(12.dp)
    Surface(
        color = SrmSurface,
        shape = shape,
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        text = team.tag,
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
                        text = "${team.memberIds.size}/4 members",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                team.memberIds.forEach { memberId ->
                    val ign = state.players.find { it.id == memberId }?.ign ?: "Unknown"
                    Surface(
                        color = SrmSurfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = ign,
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
    onCreateTeam: (name: String, tag: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp)) {
            if (user == null) {
                SrmPageHeader(title = "Log in to create a team")
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                return@Column
            }
            if (user.teamId != null) {
                SrmPageHeader(title = "You're already in a team")
                SrmGradientButton(text = "View my team", onClick = onNavigateToProfile)
                return@Column
            }

            SrmPageHeader(
                eyebrow = "Squad up",
                title = "Create team",
                subtitle = "You'll be the captain. Share the join code with up to 3 teammates."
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
                        onValueChange = { if (it.length <= 4) tag = it.uppercase() },
                        label = "Team tag (2–4 letters)",
                        placeholder = "e.g. PHX",
                        testTag = "create_team_tag_input"
                    )
                    SrmGradientButton(
                        text = "Create team",
                        onClick = { onCreateTeam(name, tag) },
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
    onJoinTeam: (code: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser
    var code by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp)) {
            if (user == null) {
                SrmPageHeader(title = "Log in to join a team")
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
                return@Column
            }
            if (user.teamId != null) {
                SrmPageHeader(title = "You're already in a team")
                SrmGradientButton(text = "View my team", onClick = onNavigateToProfile)
                return@Column
            }

            SrmPageHeader(
                eyebrow = "Squad up",
                title = "Join team",
                subtitle = "Ask your captain for the join code."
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
                        value = code,
                        onValueChange = { code = it.uppercase() },
                        label = "Join code",
                        placeholder = "e.g. CRX7Q2",
                        testTag = "join_team_code_input"
                    )
                    SrmGradientButton(
                        text = "Join team",
                        onClick = { onJoinTeam(code) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "join_team_submit"
                    )
                }
            }
        }
    }
}
