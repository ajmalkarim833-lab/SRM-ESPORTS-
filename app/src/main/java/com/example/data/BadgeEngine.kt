package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AutoBadgeCandidate(
    val playerId: String,
    val badgeType: BadgeType,
    val periodKey: String,
    val reason: String
)

/**
 * Deterministic badge & monthly ranking engine powered strictly by verified match results.
 */
object BadgeEngine {

    val DEFAULT_RULES: List<BadgeRuleRow> = listOf(
        BadgeRuleRow(
            badgeCode = BadgeType.PRO.code,
            enabled = true,
            minMatches = 3,
            minTotalPoints = 60,
            minAvgPoints = 15.0,
            minTotalKills = 15,
            minWins = 1,
            minStarRating = 3.8
        ),
        BadgeRuleRow(
            badgeCode = BadgeType.MONTHLY_CHAMPION.code,
            enabled = true,
            minMatches = 1,
            minTotalPoints = 1,
            minAvgPoints = 0.0,
            minTotalKills = 0,
            minWins = 0,
            minStarRating = 1.0
        ),
        BadgeRuleRow(
            badgeCode = BadgeType.TOP_FRAGGER.code,
            enabled = true,
            minMatches = 2,
            minTotalPoints = 0,
            minAvgPoints = 0.0,
            minTotalKills = 20,
            minWins = 0,
            minStarRating = 1.0
        ),
        BadgeRuleRow(
            badgeCode = BadgeType.MVP.code,
            enabled = true,
            minMatches = 1,
            minTotalPoints = 18,
            minAvgPoints = 12.0,
            minTotalKills = 6,
            minWins = 1,
            minStarRating = 3.5
        )
    )

    fun currentYearMonthUtc(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(nowMillis))
    }

    fun extractYearMonth(isoDate: String?): String? {
        if (isoDate.isNullOrBlank()) return null
        val match = Regex("^(\\d{4}-\\d{2})").find(isoDate.trim())
        return match?.groupValues?.getOrNull(1)
    }

    /**
     * A result is considered verified for automatic awards only if:
     * - Its verification_status is verified (or null for legacy pre-migration rows).
     * - It maps to a real profile ID and real match ID (if matches are loaded).
     * - Placement is >= 1 and kills >= 0 (no impossible/corrupt stats).
     */
    fun filterVerifiedResults(
        results: List<ResultRow>,
        matches: List<MatchRow>,
        profiles: List<ProfileRow>
    ): List<ResultRow> {
        val validMatchIds = matches.map { it.id }.toSet()
        val validPlayerIds = profiles.map { it.id }.toSet()
        return results.filter { res ->
            val pid = res.playerId
            val mid = res.matchId
            val placement = res.placement
            val kills = res.kills
            res.isVerified &&
                !pid.isNullOrBlank() &&
                !mid.isNullOrBlank() &&
                (validPlayerIds.isEmpty() || pid in validPlayerIds) &&
                (validMatchIds.isEmpty() || mid in validMatchIds) &&
                placement != null && placement >= 1 &&
                kills != null && kills >= 0
        }
    }

    fun availableResultMonths(
        results: List<ResultRow>,
        matches: List<MatchRow>,
        currentMonth: String = currentYearMonthUtc()
    ): List<String> {
        val matchMap = matches.associateBy { it.id }
        val months = linkedSetOf(currentMonth)
        results.filter { it.isVerified }.forEach { r ->
            val ym = extractYearMonth(matchMap[r.matchId]?.scheduledAt ?: r.createdAt)
            if (ym != null) months += ym
        }
        return months.sortedDescending()
    }

    /**
     * Computes monthly rankings using ONLY verified results in the target YYYY-MM month.
     * Ensures monthly resets work cleanly without erasing historical awards.
     */
    fun computeMonthlyRankings(
        monthKey: String,
        profiles: List<ProfileRow>,
        results: List<ResultRow>,
        matches: List<MatchRow>,
        teams: List<TeamRow>,
        teamMembers: List<TeamMemberRow>,
        limit: Int = 50
    ): List<RankedPlayerEntry> {
        val verified = filterVerifiedResults(results, matches, profiles)
        val matchMap = matches.associateBy { it.id }
        val monthResults = verified.filter { r ->
            val ym = extractYearMonth(matchMap[r.matchId]?.scheduledAt ?: r.createdAt)
            ym == monthKey
        }
        if (monthResults.isEmpty()) return emptyList()

        val monthPlayerIds = monthResults.mapNotNull { it.playerId }.toSet()
        val monthProfiles = profiles.filter { it.id in monthPlayerIds }
        return Scoring.buildTopPlayers(
            profiles = monthProfiles,
            leaderboard = emptyList(),
            results = monthResults,
            teams = teams,
            teamMembers = teamMembers,
            limit = limit
        )
    }

    fun ruleFor(badgeType: BadgeType, rules: List<BadgeRuleRow>): BadgeRuleRow {
        return rules.find { it.badgeCode.equals(badgeType.code, ignoreCase = true) }
            ?: DEFAULT_RULES.find { it.badgeCode == badgeType.code }
            ?: BadgeRuleRow(badgeCode = badgeType.code, enabled = false)
    }

    /**
     * Evaluates all eligible automatic awards from verified results & admin-configured rules.
     * - PRO: sustained multi-match performance thresholds.
     * - MONTHLY_CHAMPION: rank 1 player for completed months (< currentMonth), preserved across resets.
     * - TOP_FRAGGER: verified kill threshold.
     * - MVP: verified Booyah win + high-impact match performance.
     */
    fun evaluateAutomaticCandidates(
        profiles: List<ProfileRow>,
        results: List<ResultRow>,
        matches: List<MatchRow>,
        teams: List<TeamRow>,
        teamMembers: List<TeamMemberRow>,
        rules: List<BadgeRuleRow>,
        currentMonth: String = currentYearMonthUtc()
    ): List<AutoBadgeCandidate> {
        val verified = filterVerifiedResults(results, matches, profiles)
        if (verified.isEmpty() || profiles.isEmpty()) return emptyList()

        val candidates = mutableListOf<AutoBadgeCandidate>()
        val proRule = ruleFor(BadgeType.PRO, rules)
        val topFraggerRule = ruleFor(BadgeType.TOP_FRAGGER, rules)
        val mvpRule = ruleFor(BadgeType.MVP, rules)
        val monthlyRule = ruleFor(BadgeType.MONTHLY_CHAMPION, rules)

        profiles.forEach { profile ->
            val playerResults = verified.filter { it.playerId == profile.id }
            if (playerResults.isEmpty()) return@forEach

            val stats = Scoring.computePlayerStats(profile.id, playerResults, leaderboardEntry = null)
            val avgPoints = if (stats.matchesPlayed > 0) stats.totalPoints.toDouble() / stats.matchesPlayed else 0.0

            if (proRule.enabled &&
                stats.matchesPlayed >= proRule.minMatches &&
                stats.totalPoints >= proRule.minTotalPoints &&
                avgPoints >= proRule.minAvgPoints &&
                stats.totalKills >= proRule.minTotalKills &&
                stats.wins >= proRule.minWins &&
                stats.starRating >= proRule.minStarRating
            ) {
                candidates += AutoBadgeCandidate(
                    playerId = profile.id,
                    badgeType = BadgeType.PRO,
                    periodKey = "all_time",
                    reason = "Auto-qualified PRO: ${stats.matchesPlayed} verified matches, ${stats.totalPoints} pts (${String.format(Locale.US, "%.1f", avgPoints)} avg), ${stats.totalKills} kills, ${stats.wins} wins, ${stats.starRating}★."
                )
            }

            if (topFraggerRule.enabled &&
                stats.matchesPlayed >= topFraggerRule.minMatches &&
                stats.totalKills >= topFraggerRule.minTotalKills &&
                stats.starRating >= topFraggerRule.minStarRating
            ) {
                candidates += AutoBadgeCandidate(
                    playerId = profile.id,
                    badgeType = BadgeType.TOP_FRAGGER,
                    periodKey = "all_time",
                    reason = "Auto-qualified TOP FRAGGER: ${stats.totalKills} verified eliminations across ${stats.matchesPlayed} matches."
                )
            }

            val bestMvpMatch = playerResults.firstOrNull { r ->
                val pts = r.totalPoints ?: Scoring.totalPoints(r.placement ?: 99, r.kills ?: 0)
                val kills = r.kills ?: 0
                (r.placement == 1 || mvpRule.minWins == 0) &&
                    kills >= mvpRule.minTotalKills &&
                    pts >= mvpRule.minTotalPoints
            }
            if (mvpRule.enabled &&
                stats.matchesPlayed >= mvpRule.minMatches &&
                stats.starRating >= mvpRule.minStarRating &&
                bestMvpMatch != null
            ) {
                val mPts = bestMvpMatch.totalPoints ?: Scoring.totalPoints(bestMvpMatch.placement ?: 99, bestMvpMatch.kills ?: 0)
                candidates += AutoBadgeCandidate(
                    playerId = profile.id,
                    badgeType = BadgeType.MVP,
                    periodKey = "all_time",
                    reason = "Auto-qualified MVP: #${bestMvpMatch.placement} finish with ${bestMvpMatch.kills ?: 0} kills ($mPts pts) in verified match."
                )
            }
        }

        if (monthlyRule.enabled) {
            val completedMonths = availableResultMonths(verified, matches, currentMonth)
                .filter { it < currentMonth }
            completedMonths.forEach { monthKey ->
                val monthlyStandings = computeMonthlyRankings(
                    monthKey = monthKey,
                    profiles = profiles,
                    results = verified,
                    matches = matches,
                    teams = teams,
                    teamMembers = teamMembers,
                    limit = 1
                )
                val winner = monthlyStandings.firstOrNull()
                if (winner != null &&
                    winner.stats.matchesPlayed >= monthlyRule.minMatches &&
                    winner.stats.totalPoints >= monthlyRule.minTotalPoints &&
                    winner.stats.totalKills >= monthlyRule.minTotalKills &&
                    winner.stats.wins >= monthlyRule.minWins &&
                    winner.stats.starRating >= monthlyRule.minStarRating
                ) {
                    candidates += AutoBadgeCandidate(
                        playerId = winner.profile.id,
                        badgeType = BadgeType.MONTHLY_CHAMPION,
                        periodKey = "month:$monthKey",
                        reason = "Auto-awarded Monthly Champion ($monthKey): #1 overall with ${winner.stats.totalPoints} pts & ${winner.stats.totalKills} kills."
                    )
                }
            }
        }

        return candidates.distinctBy { Triple(it.playerId, it.badgeType, it.periodKey) }
    }

    /**
     * Combines active DB-persisted badges with read-only auto previews when the badge table is not yet populated/migrated,
     * while strictly avoiding duplicates across (playerId, badgeType, periodKey).
     */
    fun badgesForPlayer(
        playerId: String,
        persistedBadges: List<PlayerBadgeRow>,
        profiles: List<ProfileRow>,
        results: List<ResultRow>,
        matches: List<MatchRow>,
        teams: List<TeamRow>,
        teamMembers: List<TeamMemberRow>,
        rules: List<BadgeRuleRow>,
        includeLiveAutoPreview: Boolean,
        currentMonth: String = currentYearMonthUtc()
    ): List<PlayerBadgeDisplay> {
        val activePersisted = persistedBadges
            .filter { it.playerId == playerId && it.revokedAt == null }
            .mapNotNull { row ->
                val type = BadgeType.fromCode(row.badgeCode) ?: return@mapNotNull null
                PlayerBadgeDisplay(
                    id = row.id,
                    playerId = row.playerId,
                    type = type,
                    isAutomatic = row.awardType.equals("automatic", ignoreCase = true),
                    reason = row.reason?.takeIf { it.isNotBlank() } ?: type.description,
                    periodKey = row.periodKey,
                    awardedAt = row.awardedAt,
                    isPersisted = true
                )
            }

        val seenKeys = activePersisted.map { Pair(it.type, it.periodKey) }.toMutableSet()
        val combined = activePersisted.toMutableList()

        if (includeLiveAutoPreview) {
            val allProfiles = if (profiles.any { it.id == playerId }) {
                profiles
            } else {
                profiles + ProfileRow(id = playerId)
            }
            val autoCandidates = evaluateAutomaticCandidates(
                profiles = allProfiles,
                results = results,
                matches = matches,
                teams = teams,
                teamMembers = teamMembers,
                rules = rules,
                currentMonth = currentMonth
            )
            autoCandidates.filter { it.playerId == playerId }.forEach { candidate ->
                val key = Pair(candidate.badgeType, candidate.periodKey)
                if (key !in seenKeys) {
                    seenKeys += key
                    combined += PlayerBadgeDisplay(
                        id = "auto_${candidate.playerId}_${candidate.badgeType.code}_${candidate.periodKey}",
                        playerId = candidate.playerId,
                        type = candidate.badgeType,
                        isAutomatic = true,
                        reason = candidate.reason,
                        periodKey = candidate.periodKey,
                        awardedAt = null,
                        isPersisted = false
                    )
                }
            }
        }

        return combined.sortedWith(
            compareBy<PlayerBadgeDisplay> { it.type.ordinal }
                .thenByDescending { it.periodKey }
        )
    }
}
