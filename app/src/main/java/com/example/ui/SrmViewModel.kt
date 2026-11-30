package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.SrmEsportsApp
import com.example.data.ActionResult
import com.example.data.SrmState
import com.example.data.SrmStore
import com.example.data.TournamentStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

data class UiBannerMessage(
    val text: String,
    val isError: Boolean = false
)

class SrmViewModel(private val store: SrmStore) : ViewModel() {
    val state: StateFlow<SrmState> = store.state

    private val _messages = MutableSharedFlow<UiBannerMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiBannerMessage> = _messages.asSharedFlow()

    private fun emitResult(result: ActionResult): ActionResult {
        when (result) {
            is ActionResult.Success -> _messages.tryEmit(UiBannerMessage(result.message, isError = false))
            is ActionResult.Error -> _messages.tryEmit(UiBannerMessage(result.message, isError = true))
        }
        return result
    }

    fun showMessage(text: String, isError: Boolean = false) {
        _messages.tryEmit(UiBannerMessage(text, isError))
    }

    fun login(email: String, password: String): ActionResult =
        emitResult(store.login(email, password))

    fun logout() {
        store.logout()
        showMessage("Logged out")
    }

    fun registerPlayer(
        name: String,
        email: String,
        password: String,
        ign: String,
        ffUid: String
    ): ActionResult = emitResult(store.registerPlayer(name, email, password, ign, ffUid))

    fun updateProfile(ign: String, ffUid: String): ActionResult =
        emitResult(store.updateProfile(ign, ffUid))

    fun leaveTeam(): ActionResult = emitResult(store.leaveTeam())

    fun createTeam(name: String, tag: String): ActionResult =
        emitResult(store.createTeam(name, tag))

    fun joinTeam(code: String): ActionResult =
        emitResult(store.joinTeam(code))

    fun registerTeamForTournament(tournamentId: String): ActionResult =
        emitResult(store.registerTeamForTournament(tournamentId))

    fun updateBanner(
        id: String,
        title: String? = null,
        subtitle: String? = null,
        ctaLabel: String? = null,
        image: String? = null
    ) = store.updateBanner(id, title, subtitle, ctaLabel, image)

    fun deleteBanner(id: String) = store.deleteBanner(id)

    fun addBanner(): ActionResult = emitResult(store.addBanner())

    fun updateTournamentStatus(id: String, status: TournamentStatus) =
        store.updateTournamentStatus(id, status)

    fun updateTournamentRoom(id: String, roomId: String?, password: String?) =
        store.updateTournamentRoom(id, roomId, password)

    fun deleteTournament(id: String) = store.deleteTournament(id)

    fun createTournament(
        name: String,
        prize: String,
        fee: String,
        slots: String,
        map: String,
        date: String
    ): ActionResult = emitResult(store.createTournament(name, prize, fee, slots, map, date))

    fun deleteTeam(id: String) = store.deleteTeam(id)

    fun deletePlayer(id: String) = store.deletePlayer(id)

    fun addResult(
        tournamentId: String,
        teamId: String,
        placement: String,
        kills: String
    ): ActionResult = emitResult(store.addResult(tournamentId, teamId, placement, kills))

    fun deleteResult(id: String) = store.deleteResult(id)

    fun addAnnouncement(title: String, body: String): ActionResult =
        emitResult(store.addAnnouncement(title, body))

    fun togglePinAnnouncement(id: String) = store.togglePinAnnouncement(id)

    fun deleteAnnouncement(id: String) = store.deleteAnnouncement(id)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SrmEsportsApp
                SrmViewModel(app.store)
            }
        }
    }
}
