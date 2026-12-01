package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BadgeEngine
import com.example.data.BadgeRuleRow
import com.example.data.BadgeType
import com.example.data.Formatters
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.ui.components.AnimatedBadgeCrest
import com.example.ui.components.BadgeInlineStrip
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmTextField
import com.example.ui.components.badgeStyle
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmDestructive
import com.example.ui.theme.SrmInputBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun BadgesAdminSection(
    state: SrmState,
    isBusy: Boolean,
    actions: AdminDashboardActions
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlayerId by remember(state.profiles) {
        mutableStateOf(state.profiles.firstOrNull()?.id ?: "")
    }
    var selectedBadge by remember { mutableStateOf(BadgeType.PRO) }
    var reason by remember { mutableStateOf("") }
    var selectedMonth by remember(state.results, state.matches) {
        mutableStateOf(BadgeEngine.currentYearMonthUtc())
    }
    var useMonthlyPeriod by remember { mutableStateOf(false) }

    val filteredPlayers = remember(state.profiles, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) state.profiles
        else state.profiles.filter { p ->
            (p.ign?.contains(q, ignoreCase = true) == true) ||
                (p.username?.contains(q, ignoreCase = true) == true) ||
                (p.ffUid?.contains(q, ignoreCase = true) == true) ||
                Formatters.deriveSrmPlayerId(p.id).contains(q, ignoreCase = true)
        }
    }

    val months = remember(state.results, state.matches) {
        BadgeEngine.availableResultMonths(state.results, state.matches)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (!state.badgesTableReady || !state.rulesTableReady) {
            Surface(
                color = Color(0xFF2B1212),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = "SQL migration required",
                        tint = SrmPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "BADGE SQL MIGRATION REQUIRED FOR DB PERSISTENCE",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Run supabase/migrations/20261130_achievement_badges.sql in your Supabase SQL Editor to enable persisting manual awards, revocations, and admin rules in player_badges & badge_rules.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                    }
                }
            }
        }

        // 1. Search Players & Select Recipient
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
                Text("1. SEARCH & SELECT PLAYER", style = MaterialTheme.typography.titleLarge)
                SrmTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search players",
                    placeholder = "IGN, @username, SRM ID, or FF UID",
                    testTag = "admin_badge_search_input"
                )

                if (filteredPlayers.isEmpty()) {
                    Text(
                        text = "No players match \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                } else {
                    filteredPlayers.take(8).forEach { player ->
                        val isSelected = player.id == selectedPlayerId
                        val stats = Scoring.computePlayerStats(player.id, state.results)
                        val pBadges = state.badgesFor(player.id)
                        Surface(
                            color = if (isSelected) SrmSurfaceVariant else SrmBackground,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) SrmPrimary else SrmBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPlayerId = player.id }
                                .testTag("admin_badge_player_${player.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                PlayerAvatar(
                                    avatarUrl = player.avatarUrl,
                                    contentDescription = player.ign ?: "Player",
                                    size = 38.dp
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${player.ign ?: player.username ?: "Player"} (${Formatters.deriveSrmPlayerId(player.id)})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${stats.totalPoints} pts · ${stats.totalKills} kills · ${stats.wins} wins · ${player.gameplayRole ?: "No Role"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                    if (pBadges.isNotEmpty()) {
                                        BadgeInlineStrip(badges = pBadges, maxVisible = 3)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Award Badge Form
        val selectedProfile = state.profiles.find { it.id == selectedPlayerId }
        Surface(
            color = SrmSurface,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, SrmBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "2. AWARD BADGE" + (selectedProfile?.let { " TO ${it.ign ?: it.username}" } ?: ""),
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    BadgeType.entries.forEach { badge ->
                        val style = badgeStyle(badge)
                        val selected = badge == selectedBadge
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedBadge = badge
                                useMonthlyPeriod = badge == BadgeType.MONTHLY_CHAMPION
                            },
                            label = {
                                Text(badge.displayName, style = MaterialTheme.typography.labelLarge)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = style.primary,
                                selectedLabelColor = Color.Black,
                                containerColor = SrmSurfaceVariant,
                                labelColor = SrmMutedText
                            ),
                            border = null,
                            modifier = Modifier.testTag("admin_select_badge_${badge.code.lowercase()}")
                        )
                    }
                }

                // Live Preview of Selected Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedBadgeCrest(type = selectedBadge, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedBadge.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = selectedBadge.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                        if (!selectedBadge.supportsAutoAward) {
                            Text(
                                text = "Admin-curated honor (database does not store per-match tactical role telemetry).",
                                style = MaterialTheme.typography.labelSmall,
                                color = SrmPrimary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (useMonthlyPeriod) "Monthly Award ($selectedMonth)" else "Standing Award (All-Time)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = useMonthlyPeriod,
                        onCheckedChange = { useMonthlyPeriod = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SrmPrimary)
                    )
                }

                if (useMonthlyPeriod) {
                    var monthMenuOpen by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { monthMenuOpen = true },
                            border = BorderStroke(1.dp, SrmInputBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Month: $selectedMonth", modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                            months.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m) },
                                    onClick = {
                                        selectedMonth = m
                                        monthMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                SrmTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Reason for awarding",
                    placeholder = "e.g. Tournament MVP · 14 kills in Grand Finals",
                    singleLine = false,
                    minLines = 2,
                    testTag = "admin_badge_reason_input"
                )

                val periodKey = if (useMonthlyPeriod) "month:$selectedMonth" else "all_time"
                SrmGradientButton(
                    text = if (isBusy) "Awarding..." else "Award ${selectedBadge.displayName}",
                    enabled = !isBusy && selectedPlayerId.isNotEmpty(),
                    onClick = {
                        actions.awardBadge(
                            playerId = selectedPlayerId,
                            badgeType = selectedBadge,
                            reason = reason,
                            periodKey = periodKey
                        ) {
                            reason = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_award_badge_submit"
                )
            }
        }

        // 3. Automatic Badge Sync & Monthly Champion Finalization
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("3. AUTOMATIC BADGE AWARDS", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Evaluates verified match results only (skipping invalid/unmatched entries) and avoids duplicate awards across monthly resets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmMutedText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SrmGradientButton(
                        text = "Sync Verified Auto",
                        enabled = !isBusy,
                        onClick = { actions.syncAutomaticBadges(monthToCrown = null) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_sync_auto_badges_btn"
                    )
                    Button(
                        enabled = !isBusy,
                        onClick = { actions.syncAutomaticBadges(monthToCrown = selectedMonth) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SrmSurfaceVariant,
                            contentColor = Color(0xFFFFD54F)
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Crown $selectedMonth #1")
                    }
                }
            }
        }

        // 4. Admin-Configurable Eligibility Rules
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
                Text("4. CONFIGURABLE AUTO-AWARD RULES", style = MaterialTheme.typography.titleLarge)
                BadgeType.entries.filter { it.supportsAutoAward }.forEach { badgeType ->
                    val existingRule = BadgeEngine.ruleFor(badgeType, state.badgeRules)
                    var enabled by remember(existingRule) { mutableStateOf(existingRule.enabled) }
                    var minMatches by remember(existingRule) { mutableStateOf(existingRule.minMatches.toString()) }
                    var minPts by remember(existingRule) { mutableStateOf(existingRule.minTotalPoints.toString()) }
                    var minAvg by remember(existingRule) { mutableStateOf(existingRule.minAvgPoints.toString()) }
                    var minKills by remember(existingRule) { mutableStateOf(existingRule.minTotalKills.toString()) }
                    var minWins by remember(existingRule) { mutableStateOf(existingRule.minWins.toString()) }
                    var minStars by remember(existingRule) { mutableStateOf(existingRule.minStarRating.toString()) }

                    HorizontalDivider(color = SrmBorder)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(badgeType.displayName, style = MaterialTheme.typography.titleMedium, color = badgeStyle(badgeType).primary)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SrmPrimary)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SrmTextField(
                            value = minMatches,
                            onValueChange = { minMatches = it.filter(Char::isDigit) },
                            label = "Min Matches",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        SrmTextField(
                            value = minPts,
                            onValueChange = { minPts = it.filter(Char::isDigit) },
                            label = "Min Pts",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        SrmTextField(
                            value = minKills,
                            onValueChange = { minKills = it.filter(Char::isDigit) },
                            label = "Min Kills",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SrmTextField(
                            value = minAvg,
                            onValueChange = { minAvg = it },
                            label = "Min Avg Pts",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        SrmTextField(
                            value = minWins,
                            onValueChange = { minWins = it.filter(Char::isDigit) },
                            label = "Min Wins",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        SrmTextField(
                            value = minStars,
                            onValueChange = { minStars = it },
                            label = "Min ★",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SrmGradientButton(
                        text = "Save ${badgeType.shortLabel} Rule",
                        enabled = !isBusy,
                        onClick = {
                            actions.saveBadgeRule(
                                existingRule.copy(
                                    badgeCode = badgeType.code,
                                    enabled = enabled,
                                    minMatches = minMatches.toIntOrNull() ?: existingRule.minMatches,
                                    minTotalPoints = minPts.toIntOrNull() ?: existingRule.minTotalPoints,
                                    minAvgPoints = minAvg.toDoubleOrNull() ?: existingRule.minAvgPoints,
                                    minTotalKills = minKills.toIntOrNull() ?: existingRule.minTotalKills,
                                    minWins = minWins.toIntOrNull() ?: existingRule.minWins,
                                    minStarRating = minStars.toDoubleOrNull() ?: existingRule.minStarRating
                                )
                            )
                        }
                    )
                }
            }
        }

        // 5. Active & Historical Badge Awards Ledger (with Revoke)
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
                Text("5. BADGE AWARD HISTORY & REVOKE", style = MaterialTheme.typography.titleLarge)
                val activeAwards = state.playerBadges.filter { it.revokedAt == null }
                if (activeAwards.isEmpty()) {
                    Text(
                        text = "No persisted badge awards in player_badges yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SrmMutedText
                    )
                } else {
                    activeAwards.forEach { row ->
                        val pName = state.profiles.find { it.id == row.playerId }?.ign
                            ?: state.profiles.find { it.id == row.playerId }?.username
                            ?: "Player"
                        val badgeType = BadgeType.fromCode(row.badgeCode)
                        HorizontalDivider(color = SrmBorder)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$pName · ${badgeType?.displayName ?: row.badgeCode}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${row.awardType.uppercase()} · ${row.periodKey.removePrefix("month:")} · ${Formatters.formatDate(row.awardedAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SrmPrimary
                                )
                                if (!row.reason.isNullOrBlank()) {
                                    Text(
                                        text = row.reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                            }
                            IconButton(
                                enabled = !isBusy,
                                onClick = { actions.revokeBadge(row.id) },
                                modifier = Modifier.testTag("admin_revoke_badge_${row.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Revoke badge",
                                    tint = SrmDestructive
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
