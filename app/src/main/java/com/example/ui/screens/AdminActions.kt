package com.example.ui.screens

import com.example.data.BadgeRuleRow
import com.example.data.BadgeType
import com.example.ui.SrmViewModel

interface AdminDashboardActions {
    fun updatePlayerRole(playerId: String, role: String)
    fun deleteTeam(teamId: String)
    fun createTournament(
        name: String,
        mode: String,
        map: String,
        totalSlots: String,
        rules: String,
        startTime: String,
        bannerUrl: String,
        onSuccess: () -> Unit
    )
    fun updateTournamentStatus(id: String, status: String)
    fun updateTournamentBanner(id: String, bannerUrl: String)
    fun deleteTournament(id: String)
    fun updateRegistrationStatus(id: String, status: String)
    fun createMatch(
        tournamentId: String,
        matchName: String,
        map: String,
        scheduledAt: String,
        onSuccess: () -> Unit
    )
    fun updateMatchStatus(matchId: String, status: String)
    fun upsertMatchRoom(matchId: String, roomId: String, password: String)
    fun addResult(
        matchId: String,
        playerId: String,
        placement: String,
        kills: String,
        proofUrl: String,
        proofBytes: ByteArray? = null,
        onSuccess: () -> Unit
    )
    fun updateResult(
        resultId: String,
        placement: String,
        kills: String,
        proofUrl: String? = null,
        proofBytes: ByteArray? = null
    )
    fun verifyResult(resultId: String)
    fun rejectResult(resultId: String, reason: String)
    fun deleteResult(id: String)
    fun addAnnouncement(title: String, message: String, onSuccess: () -> Unit)
    fun toggleAnnouncementPublished(id: String, currentPublished: Boolean)
    fun deleteAnnouncement(id: String)
    fun awardBadge(
        playerId: String,
        badgeType: BadgeType,
        reason: String,
        periodKey: String,
        onSuccess: () -> Unit
    )
    fun revokeBadge(badgeId: String)
    fun saveBadgeRule(rule: BadgeRuleRow)
    fun syncAutomaticBadges(monthToCrown: String?)
}

fun SrmViewModel.asAdminActions(): AdminDashboardActions = object : AdminDashboardActions {
    override fun updatePlayerRole(playerId: String, role: String) =
        this@asAdminActions.updatePlayerRole(playerId, role)

    override fun deleteTeam(teamId: String) =
        this@asAdminActions.deleteTeam(teamId)

    override fun createTournament(
        name: String,
        mode: String,
        map: String,
        totalSlots: String,
        rules: String,
        startTime: String,
        bannerUrl: String,
        onSuccess: () -> Unit
    ) = this@asAdminActions.createTournament(name, mode, map, totalSlots, rules, startTime, bannerUrl, onSuccess)

    override fun updateTournamentStatus(id: String, status: String) =
        this@asAdminActions.updateTournamentStatus(id, status)

    override fun updateTournamentBanner(id: String, bannerUrl: String) =
        this@asAdminActions.updateTournamentBanner(id, bannerUrl)

    override fun deleteTournament(id: String) =
        this@asAdminActions.deleteTournament(id)

    override fun updateRegistrationStatus(id: String, status: String) =
        this@asAdminActions.updateRegistrationStatus(id, status)

    override fun createMatch(
        tournamentId: String,
        matchName: String,
        map: String,
        scheduledAt: String,
        onSuccess: () -> Unit
    ) = this@asAdminActions.createMatch(tournamentId, matchName, map, scheduledAt, onSuccess)

    override fun updateMatchStatus(matchId: String, status: String) =
        this@asAdminActions.updateMatchStatus(matchId, status)

    override fun upsertMatchRoom(matchId: String, roomId: String, password: String) =
        this@asAdminActions.upsertMatchRoom(matchId, roomId, password)

    override fun addResult(
        matchId: String,
        playerId: String,
        placement: String,
        kills: String,
        proofUrl: String,
        proofBytes: ByteArray?,
        onSuccess: () -> Unit
    ) = this@asAdminActions.addResult(matchId, playerId, placement, kills, proofUrl, proofBytes, onSuccess)

    override fun updateResult(
        resultId: String,
        placement: String,
        kills: String,
        proofUrl: String?,
        proofBytes: ByteArray?
    ) = this@asAdminActions.updateResult(resultId, placement, kills, proofUrl, proofBytes)

    override fun verifyResult(resultId: String) =
        this@asAdminActions.verifyResult(resultId)

    override fun rejectResult(resultId: String, reason: String) =
        this@asAdminActions.rejectResult(resultId, reason)

    override fun deleteResult(id: String) =
        this@asAdminActions.deleteResult(id)

    override fun addAnnouncement(title: String, message: String, onSuccess: () -> Unit) =
        this@asAdminActions.addAnnouncement(title, message, onSuccess)

    override fun toggleAnnouncementPublished(id: String, currentPublished: Boolean) =
        this@asAdminActions.toggleAnnouncementPublished(id, currentPublished)

    override fun deleteAnnouncement(id: String) =
        this@asAdminActions.deleteAnnouncement(id)

    override fun awardBadge(
        playerId: String,
        badgeType: BadgeType,
        reason: String,
        periodKey: String,
        onSuccess: () -> Unit
    ) = this@asAdminActions.awardBadge(playerId, badgeType, reason, periodKey, onSuccess)

    override fun revokeBadge(badgeId: String) =
        this@asAdminActions.revokeBadge(badgeId)

    override fun saveBadgeRule(rule: BadgeRuleRow) =
        this@asAdminActions.saveBadgeRule(rule)

    override fun syncAutomaticBadges(monthToCrown: String?) =
        this@asAdminActions.syncAutomaticBadges(monthToCrown)
}
