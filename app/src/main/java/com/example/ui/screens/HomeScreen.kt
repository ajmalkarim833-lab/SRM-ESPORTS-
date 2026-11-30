package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.BannerImage
import com.example.ui.components.SrmFooter
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.TournamentCard
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun HomeScreen(
    state: SrmState,
    onNavigateToTournaments: () -> Unit,
    onNavigateToTournament: (String) -> Unit,
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    onBannerCta: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bannerIndex by remember { mutableIntStateOf(0) }
    val banners = state.banners
    val activeBanner = if (banners.isNotEmpty()) banners[bannerIndex % banners.size] else null
    val topBoard = remember(state.results) { Scoring.buildLeaderboard(state.results).take(5) }
    val recentAnnouncements = remember(state.announcements) { state.announcements.take(3) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        // Hero Banner Carousel
        if (activeBanner != null) {
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                ) {
                    BannerImage(
                        image = activeBanner.image,
                        contentDescription = activeBanner.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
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
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    ) {
                        Text(
                            text = "FREE FIRE · SEASON 1",
                            style = MaterialTheme.typography.labelMedium,
                            color = SrmPrimary,
                            letterSpacing = 3.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activeBanner.title.uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 3
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activeBanner.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SrmMutedText
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SrmGradientButton(
                                text = activeBanner.ctaLabel,
                                onClick = { onBannerCta(activeBanner.ctaTo) },
                                testTag = "hero_cta_button"
                            )
                            SrmOutlinedButton(
                                text = "Create team",
                                onClick = onNavigateToCreateTeam,
                                testTag = "hero_create_team_button"
                            )
                            Spacer(Modifier.weight(1f))
                            if (banners.size > 1) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            bannerIndex = (bannerIndex - 1 + banners.size) % banners.size
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = SrmSurfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("banner_prev_button")
                                    ) {
                                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous banner")
                                    }
                                    Text(
                                        text = "${(bannerIndex % banners.size) + 1}/${banners.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    IconButton(
                                        onClick = {
                                            bannerIndex = (bannerIndex + 1) % banners.size
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = SrmSurfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("banner_next_button")
                                    ) {
                                        Icon(Icons.Filled.ChevronRight, contentDescription = "Next banner")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tournaments Section
        item(key = "tournaments_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "TOURNAMENTS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onNavigateToTournaments)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("view_all_tournaments")
                    ) {
                        Text(
                            text = "VIEW ALL",
                            style = MaterialTheme.typography.labelLarge,
                            color = SrmPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View all tournaments",
                            tint = SrmPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 840.dp -> 3
                        maxWidth >= 560.dp -> 2
                        else -> 1
                    }
                    val chunked = state.tournaments.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        chunked.forEach { rowItems ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowItems.forEach { tournament ->
                                    TournamentCard(
                                        tournament = tournament,
                                        onClick = { onNavigateToTournament(tournament.id) },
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

        // Top Teams + Announcements
        item(key = "top_and_news") {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val twoColumns = maxWidth >= 720.dp
                if (twoColumns) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TopTeamsBlock(
                            state = state,
                            topBoard = topBoard,
                            onSeeAll = onNavigateToLeaderboard,
                            modifier = Modifier.weight(1f)
                        )
                        AnnouncementsPreviewBlock(
                            announcements = recentAnnouncements,
                            onSeeAll = onNavigateToAnnouncements,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        TopTeamsBlock(
                            state = state,
                            topBoard = topBoard,
                            onSeeAll = onNavigateToLeaderboard,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnnouncementsPreviewBlock(
                            announcements = recentAnnouncements,
                            onSeeAll = onNavigateToAnnouncements,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item(key = "footer") {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SrmFooter(modifier = Modifier.widthIn(max = 900.dp))
            }
        }
    }
}

@Composable
private fun TopTeamsBlock(
    state: SrmState,
    topBoard: List<com.example.data.LeaderboardRow>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = SrmPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "TOP TEAMS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "FULL TABLE →",
                style = MaterialTheme.typography.labelLarge,
                color = SrmPrimary,
                modifier = Modifier
                    .clickable(onClick = onSeeAll)
                    .padding(4.dp)
            )
        }

        Surface(
            color = SrmSurface,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, SrmBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                if (topBoard.isEmpty()) {
                    Text(
                        text = "No results recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    topBoard.forEachIndexed { idx, row ->
                        if (idx > 0) {
                            HorizontalDivider(color = SrmBorder)
                        }
                        val teamName = state.teams.find { it.id == row.teamId }?.name ?: "Unknown"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = if (idx == 0) SrmPrimary else SrmMutedText
                            )
                            Text(
                                text = teamName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${row.points} PTS",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementsPreviewBlock(
    announcements: List<com.example.data.Announcement>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = null,
                    tint = SrmPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ANNOUNCEMENTS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "ALL NEWS →",
                style = MaterialTheme.typography.labelLarge,
                color = SrmPrimary,
                modifier = Modifier
                    .clickable(onClick = onSeeAll)
                    .padding(4.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            announcements.forEach { announcement ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SrmSurface, RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(92.dp)
                            .background(SrmPrimary)
                    )
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = announcement.date.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = SrmMutedText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = announcement.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                }
            }
        }
    }
}
