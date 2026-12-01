package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.SrmEsportsApp
import com.example.data.ActionResult
import com.example.data.BadgeRuleRow
import com.example.data.BadgeType
import com.example.data.MatchRoomRow
import com.example.data.SrmState
import com.example.data.SrmStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiBannerMessage(
    val text: String,
    val isError: Boolean = false
)

class SrmViewModel(private val store: SrmStore) : ViewModel() {
    val state: StateFlow<SrmState> = store.state

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<UiBannerMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiBannerMessage> = _messages.asSharedFlow()

    private fun runAction(
        onSuccess: ((ActionResult.Success) -> Unit)? = null,
        block: suspend () -> ActionResult
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                when (val result = block()) {
                    is ActionResult.Success -> {
                        _messages.tryEmit(UiBannerMessage(result.message, isError = false))
                        onSuccess?.invoke(result)
                    }
                    is ActionResult.Error -> {
                        _messages.tryEmit(UiBannerMessage(result.message, isError = true))
                    }
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun showMessage(text: String, isError: Boolean = false) {
        _messages.tryEmit(UiBannerMessage(text, isError))
    }

    fun refresh() {
        viewModelScope.launch {
            store.refreshAll()
        }
    }

    fun login(email: String, password: String, onSuccess: (String?) -> Unit) {
        runAction(onSuccess = { onSuccess(it.navigateTo) }) {
            store.login(email, password)
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            store.logout()
            showMessage("Logged out")
            onDone()
        }
    }

    fun registerPlayer(
        fullName: String,
        email: String,
        password: String,
        username: String,
        ign: String,
        ffUid: String,
        mobile: String,
        gameplayRole: String,
        bio: String,
        avatarBytes: ByteArray?,
        onSuccess: (String?) -> Unit
    ) {
        runAction(onSuccess = { onSuccess(it.navigateTo) }) {
            store.registerPlayer(
                fullName, email, password, username, ign, ffUid, mobile, gameplayRole, bio, avatarBytes
            )
        }
    }

    fun uploadMyAvatar(bytes: ByteArray) {
        runAction { store.uploadMyAvatar(bytes) }
    }

    fun updateProfile(
        username: String,
        ign: String,
        ffUid: String,
        gameplayRole: String,
        bio: String
    ) {
        runAction { store.updateProfile(username, ign, ffUid, gameplayRole, bio) }
    }

    fun createTeam(name: String, tag: String, description: String, onSuccess: () -> Unit) {
        runAction(onSuccess = { onSuccess() }) {
            store.createTeam(name, tag, description)
        }
    }

    fun joinTeam(teamId: String, onSuccess: () -> Unit) {
        runAction(onSuccess = { onSuccess() }) {
            store.joinTeam(teamId)
        }
    }

    fun leaveTeam() {
        runAction { store.leaveTeam() }
    }

    fun registerForTournament(tournamentId: String, onSuccess: () -> Unit) {
        runAction(onSuccess = { onSuccess() }) {
            store.registerForTournament(tournamentId)
        }
    }

    fun submitPlayerResult(
        matchId: String,
        placement: String,
        kills: String,
        proofBytes: ByteArray?,
        onSuccess: () -> Unit
    ) {
        runAction(onSuccess = { onSuccess() }) {
            store.submitPlayerResult(matchId, placement, kills, proofBytes)
        }
    }

    suspend fun fetchMatchRoom(matchId: String): MatchRoomRow? = store.fetchMatchRoom(matchId)

    suspend fun resolveProofSignedUrl(
        rawProofRef: String,
        forceRefresh: Boolean = false
    ): Result<String> = store.resolveProofSignedUrl(rawProofRef, forceRefresh)

    // --- Admin Actions ---
    fun createTournament(
        name: String,
        mode: String,
        map: String,
        totalSlots: String,
        rules: String,
        startTime: String,
        bannerUrl: String,
        onSuccess: () -> Unit
    ) {
        runAction(onSuccess = { onSuccess() }) {
            store.createTournament(name, mode, map, totalSlots, rules, startTime, bannerUrl)
        }
    }

    fun updateTournamentStatus(id: String, status: String) {
        runAction { store.updateTournamentStatus(id, status) }
    }

    fun updateTournamentBanner(id: String, bannerUrl: String) {
        runAction { store.updateTournamentBanner(id, bannerUrl) }
    }

    fun deleteTournament(id: String) {
        runAction { store.deleteTournament(id) }
    }

    fun updateRegistrationStatus(id: String, status: String) {
        runAction { store.updateRegistrationStatus(id, status) }
    }

    fun createMatch(
        tournamentId: String,
        matchName: String,
        map: String,
        scheduledAt: String,
        onSuccess: () -> Unit
    ) {
        runAction(onSuccess = { onSuccess() }) {
            store.createMatch(tournamentId, matchName, map, scheduledAt)
        }
    }

    fun updateMatchStatus(matchId: String, status: String) {
        runAction { store.updateMatchStatus(matchId, status) }
    }

    fun upsertMatchRoom(matchId: String, roomId: String, password: String) {
        runAction { store.upsertMatchRoom(matchId, roomId, password) }
    }

    fun addResult(
        matchId: String,
        playerId: String,
        placement: String,
        kills: String,
        proofUrl: String,
        proofBytes: ByteArray? = null,
        onSuccess: () -> Unit
    ) {
        runAction(onSuccess = { onSuccess() }) {
            store.addResult(matchId, playerId, placement, kills, proofUrl, proofBytes)
        }
    }

    fun updateResult(
        resultId: String,
        placement: String,
        kills: String,
        proofUrl: String? = null,
        proofBytes: ByteArray? = null
    ) {
        runAction { store.updateResult(resultId, placement, kills, proofUrl, proofBytes) }
    }

    fun verifyResult(resultId: String) {
        runAction { store.verifyResult(resultId) }
    }

    fun rejectResult(resultId: String, reason: String) {
        runAction { store.rejectResult(resultId, reason) }
    }

    fun deleteResult(id: String) {
        runAction { store.deleteResult(id) }
    }

    fun updatePlayerRole(playerId: String, role: String) {
        runAction { store.updatePlayerRole(playerId, role) }
    }

    fun deleteTeam(teamId: String) {
        runAction { store.deleteTeam(teamId) }
    }

    fun addAnnouncement(title: String, message: String, onSuccess: () -> Unit) {
        runAction(onSuccess = { onSuccess() }) {
            store.addAnnouncement(title, message)
        }
    }

    fun toggleAnnouncementPublished(id: String, currentPublished: Boolean) {
        runAction { store.toggleAnnouncementPublished(id, currentPublished) }
    }

    fun deleteAnnouncement(id: String) {
        runAction { store.deleteAnnouncement(id) }
    }

    fun awardBadge(
        playerId: String,
        badgeType: BadgeType,
        reason: String,
        periodKey: String = "all_time",
        onSuccess: () -> Unit = {}
    ) {
        runAction(onSuccess = { onSuccess() }) {
            store.awardBadge(playerId, badgeType, reason, periodKey)
        }
    }

    fun revokeBadge(badgeId: String) {
        runAction { store.revokeBadge(badgeId) }
    }

    fun saveBadgeRule(rule: BadgeRuleRow) {
        runAction { store.saveBadgeRule(rule) }
    }

    fun syncAutomaticBadges(monthToCrown: String? = null) {
        runAction { store.syncAutomaticBadges(monthToCrown) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SrmEsportsApp
                SrmViewModel(app.store)
            }
        }
    }
}
