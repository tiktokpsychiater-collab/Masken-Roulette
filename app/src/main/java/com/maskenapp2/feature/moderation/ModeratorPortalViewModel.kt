package com.maskenapp2.feature.moderation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.feature.tickets.ModerationTicket
import com.maskenapp2.feature.tickets.TicketsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class ModeratorPortalUiState(
    val ownTickets: List<ModerationTicket> = emptyList(),
    val liveIds: List<String> = listOf("live-main-room", "live-neon-circus", "live-xlr-club"),
    val patrolMessage: String? = null
)

class ModeratorPortalViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ModeratorPortalUiState())
    val uiState: StateFlow<ModeratorPortalUiState> = _uiState.asStateFlow()

    fun bind(user: SessionUser) {
        viewModelScope.launch {
            TicketsRepository.tickets.collect { allTickets ->
                _uiState.update { state ->
                    state.copy(ownTickets = allTickets.filter { it.reportedByModUid == user.id })
                }
            }
        }
    }

    fun warnLive(liveId: String) {
        _uiState.update { it.copy(patrolMessage = "Warnung fuer $liveId abgeschickt") }
    }
}
