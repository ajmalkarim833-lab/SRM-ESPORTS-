package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BadgeType
import com.example.data.Formatters
import com.example.data.PlayerBadgeDisplay
import com.example.ui.theme.ChamferedShape
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class BadgeVisualStyle(
    val primary: Color,
    val secondary: Color,
    val metallicLight: Color,
    val metallicDark: Color,
    val surfaceTop: Color,
    val surfaceBottom: Color,
    val icon: ImageVector
)

fun badgeStyle(type: BadgeType): BadgeVisualStyle = when (type) {
    BadgeType.PRO -> BadgeVisualStyle(
        primary = Color(0xFFFF3B30),
        secondary = Color(0xFFFFB300),
        metallicLight = Color(0xFFFFE082),
        metallicDark = Color(0xFF7A3E00),
        surfaceTop = Color(0xFF2B0E0B),
        surfaceBottom = Color(0xFF140909),
        icon = Icons.Filled.LocalFireDepartment
    )
    BadgeType.MONTHLY_CHAMPION -> BadgeVisualStyle(
        primary = Color(0xFFFFD54F),
        secondary = Color(0xFFFF8F00),
        metallicLight = Color(0xFFFFF8E1),
        metallicDark = Color(0xFF8C5A00),
        surfaceTop = Color(0xFF2A2107),
        surfaceBottom = Color(0xFF151006),
        icon = Icons.Filled.EmojiEvents
    )
    BadgeType.MVP -> BadgeVisualStyle(
        primary = Color(0xFFFF1744),
        secondary = Color(0xFFE2E8F0),
        metallicLight = Color(0xFFFFFFFF),
        metallicDark = Color(0xFF64748B),
        surfaceTop = Color(0xFF2B0D16),
        surfaceBottom = Color(0xFF130B10),
        icon = Icons.Filled.Star
    )
    BadgeType.TOP_FRAGGER -> BadgeVisualStyle(
        primary = Color(0xFFFF5252),
        secondary = Color(0xFFFF6E40),
        metallicLight = Color(0xFFFFCCBC),
        metallicDark = Color(0xFF7F1D1D),
        surfaceTop = Color(0xFF291010),
        surfaceBottom = Color(0xFF130909),
        icon = Icons.Filled.Whatshot
    )
    BadgeType.BEST_IGL -> BadgeVisualStyle(
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFF818CF8),
        metallicLight = Color(0xFFE0F2FE),
        metallicDark = Color(0xFF1E3A8A),
        surfaceTop = Color(0xFF0D1E2E),
        surfaceBottom = Color(0xFF09101A),
        icon = Icons.Filled.MilitaryTech
    )
    BadgeType.BEST_RUSHER -> BadgeVisualStyle(
        primary = Color(0xFFFF6D00),
        secondary = Color(0xFFFF3D00),
        metallicLight = Color(0xFFFFE0B2),
        metallicDark = Color(0xFF7C2D12),
        surfaceTop = Color(0xFF2B1609),
        surfaceBottom = Color(0xFF140B07),
        icon = Icons.Filled.Bolt
    )
    BadgeType.BEST_SNIPER -> BadgeVisualStyle(
        primary = Color(0xFF2DD4BF),
        secondary = Color(0xFF22D3EE),
        metallicLight = Color(0xFFCCFBF1),
        metallicDark = Color(0xFF115E59),
        surfaceTop = Color(0xFF0B2424),
        surfaceBottom = Color(0xFF071314),
        icon = Icons.Filled.GpsFixed
    )
    BadgeType.BEST_SUPPORT -> BadgeVisualStyle(
        primary = Color(0xFFA7F3D0),
        secondary = Color(0xFF34D399),
        metallicLight = Color(0xFFECFDF5),
        metallicDark = Color(0xFF065F46),
        surfaceTop = Color(0xFF0E241C),
        surfaceBottom = Color(0xFF081410),
        icon = Icons.Filled.Security
    )
}

/**
 * Animated metallic emblem canvas.
 * For PRO: renders flickering multi-layer flames, glowing radial aura, rising sparks, metallic rim, and exact "PRO" text.
 * For other badges: renders distinctive geometric/radar/glow animations tailored to each role.
 */
@Composable
fun AnimatedBadgeCrest(
    type: BadgeType,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val style = badgeStyle(type)
    val transition = rememberInfiniteTransition(label = "badge_${type.code}")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val flamePath = remember { Path() }
    val innerFlamePath = remember { Path() }
    val shieldPath = remember { Path() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.38f

            // Outer aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.primary.copy(alpha = 0.42f * pulse),
                        style.secondary.copy(alpha = 0.16f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.38f
                ),
                radius = r * 1.38f,
                center = Offset(cx, cy)
            )

            if (type == BadgeType.PRO) {
                // Animated flame tongues rising behind the metallic PRO shield
                val wave = sin(phase * 2f * PI.toFloat())
                val wave2 = cos(phase * 2f * PI.toFloat())

                flamePath.reset()
                flamePath.moveTo(cx - r * 0.78f, cy + r * 0.42f)
                flamePath.quadraticTo(
                    cx - r * 1.08f, cy - r * 0.25f,
                    cx - r * 0.48f + wave * r * 0.08f, cy - r * 1.05f
                )
                flamePath.quadraticTo(
                    cx - r * 0.18f, cy - r * 0.55f,
                    cx + wave2 * r * 0.06f, cy - r * 1.24f
                )
                flamePath.quadraticTo(
                    cx + r * 0.22f, cy - r * 0.52f,
                    cx + r * 0.54f - wave * r * 0.08f, cy - r * 1.02f
                )
                flamePath.quadraticTo(
                    cx + r * 1.08f, cy - r * 0.22f,
                    cx + r * 0.78f, cy + r * 0.42f
                )
                flamePath.close()

                drawPath(
                    path = flamePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFD54F),
                            Color(0xFFFF6D00),
                            Color(0xFFE50914).copy(alpha = 0.9f)
                        ),
                        startY = cy - r * 1.24f,
                        endY = cy + r * 0.5f
                    )
                )

                innerFlamePath.reset()
                innerFlamePath.moveTo(cx - r * 0.52f, cy + r * 0.35f)
                innerFlamePath.quadraticTo(
                    cx - r * 0.65f, cy - r * 0.3f,
                    cx + wave * r * 0.07f, cy - r * 0.96f
                )
                innerFlamePath.quadraticTo(
                    cx + r * 0.65f, cy - r * 0.3f,
                    cx + r * 0.52f, cy + r * 0.35f
                )
                innerFlamePath.close()
                drawPath(
                    path = innerFlamePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF8E1),
                            Color(0xFFFFAB00).copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        startY = cy - r * 0.96f,
                        endY = cy + r * 0.4f
                    )
                )

                // Rising golden-ember sparks (deterministic, zero allocation)
                for (i in 0 until 7) {
                    val p = (phase + i * 0.143f) % 1f
                    val spread = sin(i * 2.1f + p * 4f) * r * 0.72f
                    val sparkX = cx + spread
                    val sparkY = cy + r * 0.55f - p * r * 1.85f
                    val sparkAlpha = (1f - p) * 0.95f
                    val sparkRadius = (1.5f + (i % 3) * 0.9f) * (1f - p * 0.45f)
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFE082).copy(alpha = sparkAlpha)
                        else Color(0xFFFF6D00).copy(alpha = sparkAlpha),
                        radius = sparkRadius,
                        center = Offset(sparkX, sparkY)
                    )
                }
            } else {
                // Orbiting prestige ring / tactical glint for other badges
                val orbitAngle = phase * 360f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            style.metallicLight.copy(alpha = 0.85f),
                            style.primary,
                            Color.Transparent
                        )
                    ),
                    startAngle = orbitAngle,
                    sweepAngle = 115f,
                    useCenter = false,
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
                    topLeft = Offset(cx - r * 1.06f, cy - r * 1.06f),
                    size = androidx.compose.ui.geometry.Size(r * 2.12f, r * 2.12f)
                )
            }

            // Metallic hexagonal/shield core plate
            shieldPath.reset()
            for (i in 0 until 6) {
                val angle = (i * 60f - 90f) * (PI / 180.0)
                val px = cx + (r * 0.88f) * cos(angle).toFloat()
                val py = cy + (r * 0.88f) * sin(angle).toFloat()
                if (i == 0) shieldPath.moveTo(px, py) else shieldPath.lineTo(px, py)
            }
            shieldPath.close()

            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(style.surfaceTop, Color(0xFF0A0A0B), style.surfaceBottom),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Brushed metallic rim with animated sheen highlight
            val sheenShift = (phase * 2f - 0.5f) * w
            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        style.metallicDark,
                        style.metallicLight,
                        style.primary,
                        style.metallicLight,
                        style.metallicDark
                    ),
                    start = Offset(sheenShift, 0f),
                    end = Offset(sheenShift + w * 0.7f, h)
                ),
                style = Stroke(width = maxOf(2.5f, w * 0.055f))
            )
        }

        if (type == BadgeType.PRO) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "PRO",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = when {
                        size >= 60.dp -> 15.sp
                        size >= 42.dp -> 10.sp
                        else -> 7.5.sp
                    },
                    letterSpacing = if (size >= 42.dp) 1.sp else 0.4.sp,
                    color = Color(0xFFFFF8E1),
                    maxLines = 1
                )
            }
        } else {
            Icon(
                imageVector = style.icon,
                contentDescription = type.displayName,
                tint = style.metallicLight,
                modifier = Modifier.size(size * 0.42f)
            )
        }
    }
}

/**
 * Compact badge pill rendered beside profile photos, on Top 10 / Leaderboard rows,
 * Performance Cards, and Tournament Participant Cards.
 */
@Composable
fun BadgeMiniChip(
    badge: PlayerBadgeDisplay,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = badgeStyle(badge.type)
    val transition = rememberInfiniteTransition(label = "mini_${badge.type.code}")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val borderColor = if (badge.type == BadgeType.PRO) {
        style.secondary.copy(alpha = glowAlpha)
    } else {
        style.primary.copy(alpha = 0.7f)
    }

    val chipShape = RoundedCornerShape(5.dp)
    Surface(
        shape = chipShape,
        border = BorderStroke(1.dp, borderColor),
        color = Color.Transparent,
        modifier = modifier
            .clip(chipShape)
            .background(
                Brush.horizontalGradient(
                    listOf(style.surfaceTop, style.surfaceBottom)
                )
            )
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .testTag("badge_chip_${badge.type.code.lowercase()}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = badge.type.displayName,
                tint = if (badge.type == BadgeType.PRO) Color(0xFFFFD54F) else style.primary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (badge.type == BadgeType.PRO) "PRO" else badge.type.displayName,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                letterSpacing = 0.7.sp,
                color = if (badge.type == BadgeType.PRO) Color(0xFFFFF8E1) else style.metallicLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BadgeInlineStrip(
    badges: List<PlayerBadgeDisplay>,
    maxVisible: Int = 3,
    onBadgeClick: ((PlayerBadgeDisplay) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (badges.isEmpty()) return
    val visible = badges.take(maxVisible)
    val extra = badges.size - visible.size

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        visible.forEach { badge ->
            BadgeMiniChip(
                badge = badge,
                onClick = onBadgeClick?.let { handler -> { handler(badge) } }
            )
        }
        if (extra > 0) {
            Surface(
                color = SrmSurfaceVariant,
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(1.dp, SrmBorder)
            ) {
                Text(
                    text = "+$extra",
                    style = MaterialTheme.typography.labelSmall,
                    color = SrmMutedText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun PlayerBadgeCollectionSection(
    badges: List<PlayerBadgeDisplay>,
    modifier: Modifier = Modifier
) {
    var inspectedBadge by remember { mutableStateOf<PlayerBadgeDisplay?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_badge_collection")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ACHIEVEMENT BADGES (${badges.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (badges.isEmpty()) {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No achievement badges earned yet. Compete in verified SRM tournaments to unlock PRO, MVP, Top Fragger, and Monthly Champion honors.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmMutedText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 560.dp) 2 else 1
                val chunked = badges.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    chunked.forEach { rowBadges ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowBadges.forEach { badge ->
                                ShowcaseBadgeCard(
                                    badge = badge,
                                    onClick = { inspectedBadge = badge },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (columns == 2 && rowBadges.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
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
fun BadgeInspectionDialog(
    badge: PlayerBadgeDisplay,
    onDismiss: () -> Unit
) {
    val style = badgeStyle(badge.type)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SrmSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedBadgeCrest(type = badge.type, size = 56.dp)
                Column {
                    Text(
                        text = badge.type.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = style.metallicLight
                    )
                    Text(
                        text = if (badge.isAutomatic) "AUTO-EARNED · VERIFIED" else "ADMIN AWARDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.primary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = badge.type.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = SrmBackground,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "AWARD REASON",
                            style = MaterialTheme.typography.labelSmall,
                            color = SrmMutedText
                        )
                        Text(
                            text = badge.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Period: ${badge.periodKey.removePrefix("month:")}" +
                                (badge.awardedAt?.let { " · ${Formatters.formatDate(it)}" } ?: ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = style.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = SrmPrimary)
            }
        }
    )
}

@Composable
private fun ShowcaseBadgeCard(
    badge: PlayerBadgeDisplay,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = badgeStyle(badge.type)
    val shape = ChamferedShape(12.dp)

    Surface(
        shape = shape,
        border = BorderStroke(1.2.dp, style.primary.copy(alpha = 0.65f)),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(style.surfaceTop, SrmBackground, style.surfaceBottom))
            )
            .clickable(onClick = onClick)
            .testTag("showcase_badge_${badge.type.code.lowercase()}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            AnimatedBadgeCrest(type = badge.type, size = 64.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = badge.type.displayName,
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = style.metallicLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = style.primary.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, style.primary.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = if (badge.isAutomatic) "AUTO" else "ADMIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = style.metallicLight,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = badge.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val periodLabel = if (badge.periodKey.startsWith("month:")) {
                    "Month: ${badge.periodKey.removePrefix("month:")}"
                } else {
                    "Standing Honor"
                }
                val dateSuffix = badge.awardedAt?.let { " · ${Formatters.formatDate(it)}" }
                    ?: if (!badge.isPersisted) " · Verified Formula" else ""
                Text(
                    text = "$periodLabel$dateSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.primary
                )
            }
        }
    }
}
