package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Formatters
import com.example.data.PerformanceTier
import com.example.data.PlayerBadgeDisplay
import com.example.data.PlayerMatchHistoryItem
import com.example.data.PlayerPerformanceStats
import com.example.data.ProfileRow
import com.example.data.Scoring
import com.example.data.TeamRow
import com.example.ui.theme.ChamferedShape
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

data class TierVisualPalette(
    val accent: Color,
    val secondary: Color,
    val cardBackground: Brush,
    val badgeBackground: Color,
    val badgeText: Color
)

fun tierPalette(tier: PerformanceTier): TierVisualPalette = when (tier) {
    PerformanceTier.GOLD -> TierVisualPalette(
        accent = Color(0xFFFFD54F),
        secondary = Color(0xFFFF9800),
        cardBackground = Brush.linearGradient(
            colors = listOf(Color(0xFF281F0B), Color(0xFF1A1412), Color(0xFF2D190C))
        ),
        badgeBackground = Color(0xFFFFD54F),
        badgeText = Color(0xFF1A1200)
    )
    PerformanceTier.SILVER -> TierVisualPalette(
        accent = Color(0xFFE2E8F0),
        secondary = Color(0xFF94A3B8),
        cardBackground = Brush.linearGradient(
            colors = listOf(Color(0xFF21262E), Color(0xFF171618), Color(0xFF262A32))
        ),
        badgeBackground = Color(0xFFE2E8F0),
        badgeText = Color(0xFF0F172A)
    )
    PerformanceTier.BRONZE -> TierVisualPalette(
        accent = Color(0xFFDF8C52),
        secondary = Color(0xFF9A4D24),
        cardBackground = Brush.linearGradient(
            colors = listOf(Color(0xFF281811), Color(0xFF171313), Color(0xFF261512))
        ),
        badgeBackground = Color(0xFFDF8C52),
        badgeText = Color(0xFF1C0C04)
    )
}

@Composable
private fun PlayerPhotoContent(
    avatarUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localResId = remember(avatarUrl, context) {
        if (avatarUrl != null && avatarUrl.startsWith("android.resource://")) {
            val resName = avatarUrl.substringAfterLast('/')
            context.resources.getIdentifier(resName, "drawable", context.packageName)
        } else 0
    }
    val portraitAlignment = remember { BiasAlignment(0f, -0.35f) }

    when {
        localResId != 0 -> {
            Image(
                painter = painterResource(localResId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                alignment = portraitAlignment,
                modifier = modifier
            )
        }
        avatarUrl.isNullOrBlank() -> {
            Image(
                painter = painterResource(R.drawable.ic_srm_launcher_fg_1796056439582),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            AsyncImage(
                model = avatarUrl,
                contentDescription = contentDescription,
                placeholder = painterResource(R.drawable.ic_srm_launcher_fg_1796056439582),
                error = painterResource(R.drawable.ic_srm_launcher_fg_1796056439582),
                contentScale = ContentScale.Crop,
                alignment = portraitAlignment,
                modifier = modifier
            )
        }
    }
}

@Composable
fun PlayerAvatar(
    avatarUrl: String?,
    contentDescription: String,
    borderColor: Color = SrmPrimary,
    size: Dp = 56.dp,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(2.dp, borderColor, shape)
            .background(SrmSurfaceVariant)
    ) {
        PlayerPhotoContent(
            avatarUrl = avatarUrl,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Prominent player portrait frame with earned achievement badges floating neatly along
 * the upper-right outer border edge so the player's face stays 100% unobstructed.
 */
@Composable
fun PlayerPortraitWithBadges(
    avatarUrl: String?,
    contentDescription: String,
    borderColor: Color,
    badges: List<PlayerBadgeDisplay>,
    onBadgeClick: ((PlayerBadgeDisplay) -> Unit)? = null,
    photoWidth: Dp = 108.dp,
    photoHeight: Dp = 128.dp,
    modifier: Modifier = Modifier
) {
    val distinctBadges = remember(badges) { badges.distinctBy { it.type } }
    val frameShape = ChamferedShape(14.dp)
    val hasBadges = distinctBadges.isNotEmpty()
    val leadBadge = distinctBadges.firstOrNull()
    val secondaryBadges = distinctBadges.drop(1).take(2)
    val extraCount = (distinctBadges.size - 3).coerceAtLeast(0)

    Box(
        modifier = modifier
            .padding(
                top = if (hasBadges) 12.dp else 0.dp,
                end = if (hasBadges) 24.dp else 0.dp
            )
    ) {
        // Prominent Player Portrait Frame (falls back to SRM logo only when avatarUrl is empty)
        Box(
            modifier = Modifier
                .width(photoWidth)
                .height(photoHeight)
                .clip(frameShape)
                .border(2.dp, borderColor, frameShape)
                .background(SrmSurfaceVariant)
                .testTag("player_prominent_photo")
        ) {
            PlayerPhotoContent(
                avatarUrl = avatarUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom edge vignette so frame border blends cleanly into dark esports surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xAA0A0909))
                        )
                    )
            )
        }

        // Upper-right edge floating/overlapping badge column — sits on outer rim, never over the face
        if (hasBadges) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-12).dp)
                    .testTag("player_photo_badge_stack")
            ) {
                leadBadge?.let { badge ->
                    val style = badgeStyle(badge.type)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xEB0B0A0B))
                            .border(1.2.dp, style.primary.copy(alpha = 0.65f), CircleShape)
                            .let { m ->
                                if (onBadgeClick != null) m.clickable { onBadgeClick(badge) } else m
                            }
                            .testTag("floating_badge_${badge.type.code.lowercase()}")
                    ) {
                        AnimatedBadgeCrest(type = badge.type, size = 44.dp)
                    }
                }

                secondaryBadges.forEach { badge ->
                    val style = badgeStyle(badge.type)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xEB0B0A0B))
                            .border(1.dp, style.primary.copy(alpha = 0.6f), CircleShape)
                            .let { m ->
                                if (onBadgeClick != null) m.clickable { onBadgeClick(badge) } else m
                            }
                            .testTag("floating_badge_${badge.type.code.lowercase()}")
                    ) {
                        AnimatedBadgeCrest(type = badge.type, size = 26.dp)
                    }
                }

                if (extraCount > 0) {
                    Surface(
                        color = Color(0xF0151213),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .let { m ->
                                if (onBadgeClick != null) {
                                    m.clickable { onBadgeClick(distinctBadges[3]) }
                                } else m
                            }
                            .testTag("floating_badge_more")
                    ) {
                        Text(
                            text = "+$extraCount",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            color = borderColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TierBadge(
    tier: PerformanceTier,
    modifier: Modifier = Modifier
) {
    val palette = tierPalette(tier)
    Surface(
        color = palette.badgeBackground,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = tier.label,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = palette.badgeText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StarRatingBar(
    rating: Double,
    tint: Color,
    starSize: Dp = 16.dp,
    showNumeric: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
    ) {
        for (i in 1..5) {
            val icon = when {
                rating >= i -> Icons.Filled.Star
                rating >= i - 0.5 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (rating >= i - 0.5) tint else SrmMutedText.copy(alpha = 0.5f),
                modifier = Modifier.size(starSize)
            )
        }
        if (showNumeric) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = String.format("%.1f/5", rating),
                style = MaterialTheme.typography.labelMedium,
                color = tint
            )
        }
    }
}

@Composable
fun EsportsPlayerCard(
    profile: ProfileRow,
    team: TeamRow?,
    stats: PlayerPerformanceStats,
    badges: List<PlayerBadgeDisplay> = emptyList(),
    gameplayRole: String? = profile.gameplayRole,
    modifier: Modifier = Modifier
) {
    val palette = tierPalette(stats.tier)
    val srmId = Formatters.deriveSrmPlayerId(profile.id)
    val shape = ChamferedShape(16.dp)
    var inspectedBadge by remember { mutableStateOf<PlayerBadgeDisplay?>(null) }

    Surface(
        shape = shape,
        border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.75f)),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .testTag("esports_player_card_${profile.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            // Top bar: SRM ID + Admin/Tier Badges
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = SrmBackground.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = srmId,
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.role.equals("admin", ignoreCase = true)) {
                        Surface(
                            color = SrmPrimary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Admin",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    TierBadge(tier = stats.tier)
                }
            }

            // Prominent Player Portrait with Upper-Right Floating Badges + Identity Block
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PlayerPortraitWithBadges(
                    avatarUrl = profile.avatarUrl,
                    contentDescription = "${profile.ign ?: profile.username ?: "Player"} photo",
                    borderColor = palette.accent,
                    badges = badges,
                    onBadgeClick = { inspectedBadge = it }
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = (profile.ign ?: profile.username ?: "PLAYER").uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${profile.username ?: "player"} · UID: ${profile.ffUid ?: "—"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!gameplayRole.isNullOrBlank()) {
                        Surface(
                            color = SrmSurfaceVariant,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, SrmBorder)
                        ) {
                            Text(
                                text = gameplayRole.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (team != null) "Squad: [${team.tag ?: "SRM"}] ${team.name}" else "Squad: Free Agent",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    StarRatingBar(rating = stats.starRating, tint = palette.accent)
                }
            }

            // Full Earned Badge Labels Row (neatly arranged, clickable for award reason)
            if (badges.isNotEmpty()) {
                BadgeInlineStrip(
                    badges = badges,
                    maxVisible = 8,
                    onBadgeClick = { inspectedBadge = it }
                )
            }

            // Status & Performance Score
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = SrmPrimary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stats.statusLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "PERF SCORE: ${stats.performanceScore}",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = palette.accent
                )
            }

            if (!profile.bio.isNullOrBlank()) {
                Text(
                    text = profile.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            // 4 Official Performance Stats Boxes (read-only, calculated from official results)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CardStatBox("MATCHES", stats.matchesPlayed.toString(), palette.accent, Modifier.weight(1f))
                CardStatBox("WINS", stats.wins.toString(), palette.accent, Modifier.weight(1f))
                CardStatBox("KILLS", stats.totalKills.toString(), palette.accent, Modifier.weight(1f))
                CardStatBox("POINTS", stats.totalPoints.toString(), palette.accent, Modifier.weight(1f))
            }
        }
    }

    inspectedBadge?.let { badge ->
        BadgeInspectionDialog(
            badge = badge,
            onDismiss = { inspectedBadge = null }
        )
    }
}

@Composable
private fun CardStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SrmBackground.copy(alpha = 0.72f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, SrmBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Text(
                text = value,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SrmMutedText
            )
        }
    }
}

@Composable
fun PlayerMatchHistorySection(
    history: List<PlayerMatchHistoryItem>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = SrmPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "MATCH HISTORY",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (history.isEmpty()) {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No official match results recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmMutedText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    history.forEachIndexed { index, item ->
                        if (index > 0) HorizontalDivider(color = SrmBorder)
                        val r = item.result
                        val pts = r.totalPoints ?: Scoring.totalPoints(r.placement ?: 99, r.kills ?: 0)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.match?.matchName ?: "Match",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = buildString {
                                        append(item.tournament?.name ?: "SRM Event")
                                        item.match?.map?.let { append(" · $it") }
                                        item.match?.scheduledAt?.let { append(" · ${Formatters.formatDate(it)}") }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SrmMutedText
                                )
                                if (!r.isVerified) {
                                    Spacer(Modifier.height(4.dp))
                                    VerificationStatusPill(status = r.verificationStatus)
                                    if (r.isRejected && !r.rejectionReason.isNullOrBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "Reason: ${r.rejectionReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SrmPrimary
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "#${r.placement ?: "-"} · ${r.kills ?: 0} KILLS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (r.placement == 1) Color(0xFFFFD54F) else SrmPrimary
                                )
                                Text(
                                    text = "$pts PTS",
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
