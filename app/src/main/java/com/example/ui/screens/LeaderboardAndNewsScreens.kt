package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.BadgeEngine
import com.example.data.Formatters
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.SrmPageHeader
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun LeaderboardScreen(
    state: SrmState,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val months = remember(state.results, state.matches) {
        BadgeEngine.availableResultMonths(state.results, state.matches)
    }
    var selectedScope by remember { mutableStateOf("ALL_TIME") }

    val rankedPlayers = remember(
        selectedScope,
        state.profiles,
        state.leaderboard,
        state.results,
        state.matches,
        state.teams,
        state.teamMembers
    ) {
        if (selectedScope == "ALL_TIME") {
            Scoring.buildTopPlayers(
                profiles = state.profiles,
                leaderboard = state.leaderboard,
                results = state.results,
                teams = state.teams,
                teamMembers = state.teamMembers,
                limit = 50
            )
        } else {
            BadgeEngine.computeMonthlyRankings(
                monthKey = selectedScope,
                profiles = state.profiles,
                results = state.results,
                matches = state.matches,
                teams = state.teams,
                teamMembers = state.teamMembers,
                limit = 50
            )
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Season & Monthly Standings",
                title = if (selectedScope == "ALL_TIME") "Leaderboard" else "Monthly Ranks · $selectedScope",
                subtitle = "Verified results only. Tap any player to inspect their card & badges."
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = selectedScope == "ALL_TIME",
                    onClick = { selectedScope = "ALL_TIME" },
                    label = { Text("ALL TIME", style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SrmPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = SrmSurfaceVariant,
                        labelColor = SrmMutedText
                    ),
                    border = null
                )
                months.forEach { month ->
                    FilterChip(
                        selected = selectedScope == month,
                        onClick = { selectedScope = month },
                        label = { Text(month, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFD54F),
                            selectedLabelColor = Color(0xFF1A1200),
                            containerColor = SrmSurfaceVariant,
                            labelColor = SrmMutedText
                        ),
                        border = null
                    )
                }
            }
        }

        if (rankedPlayers.isEmpty()) {
            item {
                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selectedScope == "ALL_TIME") {
                            "No official player rankings yet."
                        } else {
                            "No verified match results recorded for $selectedScope yet."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = SrmMutedText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(rankedPlayers, key = { "${selectedScope}_${it.profile.id}" }) { entry ->
                TopPlayerDashboardRow(
                    entry = entry,
                    badges = state.badgesFor(entry.profile.id),
                    onClick = { onPlayerClick(entry.profile.id) }
                )
            }
        }
    }
}

@Composable
fun AnnouncementsScreen(
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val published = remember(state.announcements) {
        state.announcements.filter { it.published != false }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(eyebrow = "News", title = "Announcements")
        }

        if (published.isEmpty()) {
            item {
                Text(
                    text = "No announcements published yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SrmMutedText
                )
            }
        } else {
            items(published, key = { it.id }) { announcement ->
                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(108.dp)
                                .background(SrmPrimary)
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = Formatters.formatDate(announcement.createdAt).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmMutedText
                            )
                            Text(
                                text = announcement.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = announcement.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SrmMutedText
                            )
                        }
                    }
                }
            }
        }
    }
}
