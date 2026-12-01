package com.example.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileRow(
    val id: String,
    val username: String? = null,
    @SerialName("ff_uid") val ffUid: String? = null,
    val ign: String? = null,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val role: String = "player",
    @SerialName("gameplay_role") val gameplayRole: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class UserRoleRow(
    @SerialName("user_id") val userId: String,
    val role: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class TeamRow(
    val id: String,
    val name: String,
    val tag: String? = null,
    val description: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class TeamMemberRow(
    @SerialName("team_id") val teamId: String,
    @SerialName("player_id") val playerId: String,
    @SerialName("member_role") val memberRole: String? = null
)

@Serializable
data class TournamentRow(
    val id: String,
    val name: String,
    val mode: String,
    val map: String? = null,
    @SerialName("total_slots") val totalSlots: Int? = null,
    val status: String? = null,
    val rules: String? = null,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("banner_url") val bannerUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class RegistrationRow(
    val id: String,
    @SerialName("tournament_id") val tournamentId: String? = null,
    @SerialName("player_id") val playerId: String? = null,
    @SerialName("team_id") val teamId: String? = null,
    val status: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class MatchRow(
    val id: String,
    @SerialName("tournament_id") val tournamentId: String? = null,
    @SerialName("match_name") val matchName: String,
    val map: String? = null,
    @SerialName("scheduled_at") val scheduledAt: String? = null,
    val status: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class MatchRoomRow(
    @SerialName("match_id") val matchId: String,
    @SerialName("room_id") val roomId: String? = null,
    @SerialName("room_password") val roomPassword: String? = null
)

@Serializable
data class ResultRow(
    val id: String,
    @SerialName("match_id") val matchId: String? = null,
    @SerialName("player_id") val playerId: String? = null,
    val kills: Int? = null,
    val placement: Int? = null,
    @SerialName("placement_points") val placementPoints: Int? = null,
    @SerialName("total_points") val totalPoints: Int? = null,
    @SerialName("proof_url") val proofUrl: String? = null,
    @SerialName("verification_status") val verificationStatus: String? = null,
    @SerialName("submitted_by") val submittedBy: String? = null,
    @SerialName("verified_by") val verifiedBy: String? = null,
    @SerialName("verified_at") val verifiedAt: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    val normalizedVerificationStatus: String
        get() = verificationStatus?.trim()?.lowercase().orEmpty().ifEmpty { "verified" }

    val isVerified: Boolean
        get() = verificationStatus == null || verificationStatus.equals("verified", ignoreCase = true)

    val isPendingVerification: Boolean
        get() = verificationStatus.equals("pending", ignoreCase = true)

    val isRejected: Boolean
        get() = verificationStatus.equals("rejected", ignoreCase = true)
}

@Serializable
data class LeaderboardRow(
    @SerialName("player_id") val playerId: String? = null,
    val ign: String? = null,
    val username: String? = null,
    @SerialName("total_kills") val totalKills: Long? = null,
    @SerialName("placement_points") val placementPoints: Long? = null,
    @SerialName("total_points") val totalPoints: Long? = null
)

@Serializable
data class AnnouncementRow(
    val id: String,
    val title: String,
    val message: String,
    val published: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null
)

enum class BadgeType(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val description: String,
    val supportsAutoAward: Boolean
) {
    PRO(
        code = "PRO",
        displayName = "PRO",
        shortLabel = "PRO",
        description = "Awarded to elite competitors who sustain top-tier consistency, high average points, and verified match wins.",
        supportsAutoAward = true
    ),
    MONTHLY_CHAMPION(
        code = "MONTHLY_CHAMPION",
        displayName = "MONTHLY CHAMPION",
        shortLabel = "CHAMP",
        description = "Crowned to the #1 overall ranked player of the month from verified match results.",
        supportsAutoAward = true
    ),
    TOP_FRAGGER(
        code = "TOP_FRAGGER",
        displayName = "TOP FRAGGER",
        shortLabel = "FRAGGER",
        description = "Recognizes devastating elimination dominance across verified SRM tournaments.",
        supportsAutoAward = true
    ),
    MVP(
        code = "MVP",
        displayName = "MVP",
        shortLabel = "MVP",
        description = "Most Valuable Player — awarded for match-winning Booyah performances and clutch carry impact.",
        supportsAutoAward = true
    ),
    BEST_IGL(
        code = "BEST_IGL",
        displayName = "BEST IGL",
        shortLabel = "IGL",
        description = "Master tactician recognized by Admin selection for elite rotations, zone calls, and squad leadership.",
        supportsAutoAward = false
    ),
    BEST_RUSHER(
        code = "BEST_RUSHER",
        displayName = "BEST RUSHER",
        shortLabel = "RUSHER",
        description = "Frontline entry-fragger recognized by Admin selection for fearless close-quarter aggression.",
        supportsAutoAward = false
    ),
    BEST_SNIPER(
        code = "BEST_SNIPER",
        displayName = "BEST SNIPER",
        shortLabel = "SNIPER",
        description = "Long-range sharpshooter recognized by Admin selection for surgical precision and picks.",
        supportsAutoAward = false
    ),
    BEST_SUPPORT(
        code = "BEST_SUPPORT",
        displayName = "BEST SUPPORT",
        shortLabel = "SUPPORT",
        description = "Backbone teammate recognized by Admin selection for revives, utility timing, and squad synergy.",
        supportsAutoAward = false
    );

    companion object {
        fun fromCode(code: String?): BadgeType? =
            entries.find { it.code.equals(code?.trim(), ignoreCase = true) }
    }
}

@Serializable
data class PlayerBadgeRow(
    val id: String,
    @SerialName("player_id") val playerId: String,
    @SerialName("badge_code") val badgeCode: String,
    @SerialName("award_type") val awardType: String = "manual",
    val reason: String? = null,
    @SerialName("period_key") val periodKey: String = "all_time",
    @SerialName("awarded_by") val awardedBy: String? = null,
    @SerialName("awarded_at") val awardedAt: String? = null,
    @SerialName("revoked_at") val revokedAt: String? = null
)

@Serializable
data class BadgeRuleRow(
    @SerialName("badge_code") val badgeCode: String,
    val enabled: Boolean = true,
    @SerialName("min_matches") val minMatches: Int = 3,
    @SerialName("min_total_points") val minTotalPoints: Int = 60,
    @SerialName("min_avg_points") val minAvgPoints: Double = 15.0,
    @SerialName("min_total_kills") val minTotalKills: Int = 15,
    @SerialName("min_wins") val minWins: Int = 1,
    @SerialName("min_star_rating") val minStarRating: Double = 3.8,
    @SerialName("updated_by") val updatedBy: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

data class PlayerBadgeDisplay(
    val id: String,
    val playerId: String,
    val type: BadgeType,
    val isAutomatic: Boolean,
    val reason: String,
    val periodKey: String,
    val awardedAt: String?,
    val isPersisted: Boolean
)

enum class GameplaySpecialty(val label: String) {
    RUSHER("Rusher"),
    IGL("IGL"),
    SNIPER("Sniper"),
    SUPPORT("Support"),
    ASSAULTER("Assaulter");

    companion object {
        val options: List<String> = entries.map { it.label }
    }
}

enum class PerformanceTier(val label: String) {
    BRONZE("BRONZE"),
    SILVER("SILVER"),
    GOLD("GOLD")
}

data class PlayerPerformanceStats(
    val playerId: String,
    val matchesPlayed: Int,
    val wins: Int,
    val totalKills: Int,
    val placementPoints: Int,
    val totalPoints: Int,
    val performanceScore: Int,
    val starRating: Double,
    val tier: PerformanceTier,
    val statusLabel: String
)

data class RankedPlayerEntry(
    val rank: Int,
    val profile: ProfileRow,
    val team: TeamRow?,
    val stats: PlayerPerformanceStats
)

data class PlayerMatchHistoryItem(
    val result: ResultRow,
    val match: MatchRow?,
    val tournament: TournamentRow?
)
