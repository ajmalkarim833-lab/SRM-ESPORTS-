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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.SrmPageHeader
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmAccent
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun LeaderboardScreen(
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val rows = remember(state.results) { Scoring.buildLeaderboard(state.results) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Season 1",
                title = "Leaderboard",
                subtitle = "Placement points plus 1 point per kill."
            )
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.widthIn(min = 520.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SrmSurfaceVariant)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text("RANK", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(64.dp))
                            Text("TEAM", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(170.dp))
                            Text("MATCHES", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(78.dp))
                            Text("BOOYAHS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(82.dp))
                            Text("KILLS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(68.dp))
                            Text("POINTS", style = MaterialTheme.typography.labelMedium, color = SrmMutedText, modifier = Modifier.width(74.dp))
                        }

                        if (rows.isEmpty()) {
                            Text(
                                text = "No results yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SrmMutedText,
                                modifier = Modifier.padding(18.dp)
                            )
                        } else {
                            rows.forEachIndexed { index, row ->
                                HorizontalDivider(color = SrmBorder)
                                val teamName = state.teams.find { it.id == row.teamId }?.name ?: "Unknown"
                                val rowBg = if (index == 0) SrmAccent else SrmSurface
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowBg)
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = if (index < 3) SrmPrimary else SrmMutedText,
                                        modifier = Modifier.width(64.dp)
                                    )
                                    Text(
                                        text = teamName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.width(170.dp)
                                    )
                                    Text(row.matches.toString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.width(78.dp))
                                    Text(row.wins.toString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.width(82.dp))
                                    Text(row.kills.toString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.width(68.dp))
                                    Text(
                                        text = row.points.toString(),
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.width(74.dp)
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

@Composable
fun AnnouncementsScreen(
    state: SrmState,
    modifier: Modifier = Modifier
) {
    val sorted = remember(state.announcements) {
        state.announcements.sortedWith(
            compareByDescending<com.example.data.Announcement> { it.pinned }
                .thenByDescending { it.date }
        )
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

        items(sorted, key = { it.id }) { announcement ->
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (announcement.pinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = "Pinned",
                                    tint = SrmPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = announcement.date.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmMutedText
                            )
                        }
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = announcement.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SrmMutedText
                        )
                    }
                }
            }
        }
    }
}
