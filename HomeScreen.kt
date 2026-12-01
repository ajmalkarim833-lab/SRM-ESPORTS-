package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Formatters
import com.example.data.PlayerBadgeDisplay
import com.example.data.RankedPlayerEntry
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.BadgeInlineStrip
import com.example.ui.components.BannerImage
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SrmFooter
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.StarRatingBar
import com.example.ui.components.SupabaseStatusNotice
import com.example.ui.components.TierBadge
import com.example.ui.components.TournamentCard
import com.example.ui.components.tierPalette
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
    onRetrySync: () -> Unit,
    onNavigateToTournaments: () -> Unit,
    onNavigateToTournament: (String) -> Unit,
    onNavigateToJoinedMatches: () -> Unit = {},
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    onNavigateToPublicProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bannerIndex by remember { mutableIntStateOf(0) }
    val heroTournaments = remember(state.tournaments) {
        val withBanners = state.tournaments.filter { !it.bannerUrl.isNullOrBlank() }
        withBanners.ifEmpty { state.tournaments }
    }
    val activeHero = if (heroTournaments.isNotEmpty()) {
        heroTournaments[bannerIndex % heroTournaments.size]
    } else null

    val top10Players = remember(state.profiles, state.leaderboard, state.results, state.teams, state.teamMembers) {
        Scoring.buildTopPlayers(
            profiles = state.profiles,
            leaderboard = state.leaderboard,
            results = state.results,
            teams = state.teams,
            teamMembers = state.teamMembers,
            limit = 10
        )
    }

    val publishedNews = remember(state.announcements) {
        state.announcements.filter { it.published != false }.take(3)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        if (state.isLoading) {
            item(key = "loading") {
                LinearProgressIndicator(
                    color = SrmPrimary,
                    trackColor = SrmSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (state.missingConfig.isNotEmpty() || !state.errorMessage.isNullOrBlank()) {
            item(key = "status_notice") {
                SupabaseStatusNotice(
                    missingConfig = state.missingConfig,
                    errorMessage = state.errorMessage,
                    onRetry = onRetrySync,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        // Hero Banner Carousel (from live tournaments.banner_url)
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
            ) {
                BannerImage(
                    imageUrl = activeHero?.bannerUrl,
                    contentDescription = activeHero?.name ?: "SRM ESPORTS Arena",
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
                        .padding(horizontal = 16.dp, vertical = 22.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF030305))
                                .padding(2.dp)
                                .testTag("home_header_logo")
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_srm_official_logo),
                                contentDescription = "SRM ESPORTS official logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "SRM ESPORTS",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (activeHero != null) {
                                    "${activeHero.mode.uppercase()} · ${(activeHero.map ?: "BERMUDA").uppercase()}"
                                } else {
                                    "OFFICIAL FREE FIRE ARENA"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = SrmPrimary,
                                letterSpacing = 2.5.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = (activeHero?.name ?: "SRM ESPORTS ARENA").uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 3
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (activeHero != null) {
                            "${Formatters.formatDate(activeHero.startTime)} · ${activeHero.totalSlots ?: 0} Slots · ${(activeHero.status ?: "upcoming").uppercase()}"
                        } else {
                            "Official SRM Free Fire tournaments, player rankings, and live match rooms."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = SrmMutedText
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SrmGradientButton(
                            text = if (activeHero != null) "View tournament" else "Tournaments",
                            onClick = {
                                if (activeHero != null) onNavigateToTournament(activeHero.id)
                                else onNavigateToTournaments()
                            },
                            testTag = "hero_cta_button"
                        )
                        if (state.currentUserId != null) {
                            SrmOutlinedButton(
                                text = "My Matches",
                                onClick = onNavigateToJoinedMatches,
                                testTag = "hero_joined_matches_button"
                            )
                        } else {
                            SrmOutlinedButton(
                                text = "Create team",
                                onClick = onNavigateToCreateTeam,
                                testTag = "hero_create_team_button"
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (heroTournaments.size > 1) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        bannerIndex = (bannerIndex - 1 + heroTournaments.size) % heroTournaments.size
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = SrmSurfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onBackground
                                    )
                                ) {
                                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous banner")
                                }
                                Text(
                                    text = "${(bannerIndex % heroTournaments.size) + 1}/${heroTournaments.size}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                IconButton(
                                    onClick = {
                                        bannerIndex = (bannerIndex + 1) % heroTournaments.size
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = SrmSurfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onBackground
                                    )
                                ) {
                                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next banner")
                                }
                            }
                        }
                    }
                }
            }
        }

        // DASHBOARD — TOP 10 PLAYERS
        item(key = "top_10_players") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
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
                            text = "TOP 10 PLAYERS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onNavigateToLeaderboard)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "FULL TABLE",
                            style = MaterialTheme.typography.labelLarge,
                            color = SrmPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Full leaderboard",
                            tint = SrmPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (top10Players.isEmpty()) {
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No ranked players found yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SrmMutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        top10Players.forEach { entry ->
                            val badges = state.badgesFor(entry.profile.id)
                            TopPlayerDashboardRow(
                                entry = entry,
                                badges = badges,
                                onClick = { onNavigateToPublicProfile(entry.profile.id) }
                            )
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

                if (state.tournaments.isEmpty()) {
                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No tournaments published yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SrmMutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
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
                                        val regCount = state.registrations.count {
                                            it.tournamentId == tournament.id &&
                                                !it.status.equals("rejected", ignoreCase = true)
                                        }
                                        TournamentCard(
                                            tournament = tournament,
                                            registeredCount = regCount,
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
        }

        // Announcements Preview
        item(key = "announcements_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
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
                            .clickable(onClick = onNavigateToAnnouncements)
                            .padding(4.dp)
                    )
                }

                if (publishedNews.isEmpty()) {
                    Text(
                        text = "No announcements published yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        publishedNews.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SrmSurface, RoundedCornerShape(4.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(86.dp)
                                        .background(SrmPrimary)
                                )
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = Formatters.formatDate(item.createdAt).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SrmMutedText
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = item.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                            }
                        }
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
fun TopPlayerDashboardRow(
    entry: RankedPlayerEntry,
    badges: List<PlayerBadgeDisplay> = emptyList(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = tierPalette(entry.stats.tier)
    val srmId = Formatters.deriveSrmPlayerId(entry.profile.id)

    Surface(
        color = SrmSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            width = if (entry.rank == 1) 1.5.dp else 1.dp,
            color = if (entry.rank <= 3) palette.accent.copy(alpha = 0.5f) else SrmBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("top_player_row_${entry.profile.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "#${entry.rank}",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = if (entry.rank <= 3) palette.accent else SrmMutedText,
                modifier = Modifier.width(38.dp)
            )

            PlayerAvatar(
                avatarUrl = entry.profile.avatarUrl,
                contentDescription = "${entry.profile.ign ?: "Player"} avatar",
                borderColor = palette.accent,
                size = 46.dp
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
                        text = (entry.profile.ign ?: entry.profile.username ?: "PLAYER"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    TierBadge(tier = entry.stats.tier)
                }
                if (badges.isNotEmpty()) {
                    BadgeInlineStrip(badges = badges, maxVisible = 3)
                }
                Text(
                    text = "$srmId · ${entry.team?.name ?: "Free Agent"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StarRatingBar(
                    rating = entry.stats.starRating,
                    tint = palette.accent,
                    starSize = 13.dp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.stats.totalPoints} PTS",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = palette.accent
                )
                Text(
                    text = "${entry.stats.totalKills} KILLS",
                    style = MaterialTheme.typography.labelSmall,
                    color = SrmMutedText
                )
            }
        }
    }
}
