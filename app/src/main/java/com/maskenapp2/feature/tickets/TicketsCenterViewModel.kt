package com.maskenapp2.feature.tickets

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class TicketsCenterUiState(
    val tickets: List<ModerationTicket> = emptyList(),
    val selectedStatus: TicketStatus? = null,
    val selectedContentType: TicketContentType? = null
)

class TicketsCenterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TicketsCenterUiState())
    val uiState: StateFlow<TicketsCenterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            TicketsRepository.tickets.collect { tickets ->
                _uiState.update { it.copy(tickets = tickets) }
            }
        }
    }

    fun toggleStatus(status: TicketStatus) {
        _uiState.update { current ->
            current.copy(selectedStatus = if (current.selectedStatus == status) null else status)
        }
    }

    fun toggleContentType(contentType: TicketContentType) {
        _uiState.update { current ->
            current.copy(selectedContentType = if (current.selectedContentType == contentType) null else contentType)
        }
    }
}
