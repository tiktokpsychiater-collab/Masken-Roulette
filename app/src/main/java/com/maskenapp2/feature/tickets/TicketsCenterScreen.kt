package com.maskenapp2.feature.tickets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.ui.screens.SectionCard
import kotlinx.coroutines.launch

@Composable
fun TicketsCenterScreen(
    user: SessionUser,
    onOpenReportedProfile: (String) -> Unit,
    viewModel: TicketsCenterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        TicketsRepository.seedIfEmpty()
    }

    val filtered = uiState.tickets.filter { ticket ->
        val statusOk = uiState.selectedStatus == null || ticket.status == uiState.selectedStatus
        val typeOk = uiState.selectedContentType == null || ticket.contentType == uiState.selectedContentType
        statusOk && typeOk
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Tickets Center") {
            Text("Filter nach Status, User und Content-Type. Admin-Workflow live.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TicketStatus.entries.forEach { status ->
                    FilterChip(
                        selected = uiState.selectedStatus == status,
                        onClick = { viewModel.toggleStatus(status) },
                        label = { Text(status.name) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TicketContentType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.selectedContentType == type,
                        onClick = { viewModel.toggleContentType(type) },
                        label = { Text(type.name) }
                    )
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.ticketId }) { ticket ->
                SectionCard(title = "Ticket #${ticket.ticketId.take(6)}") {
                    AssistChip(onClick = { onOpenReportedProfile(ticket.reportedUserUid) }, label = { Text("${ticket.reportedUsername} oeffnen") })
                    Text("Reason: ${ticket.reason}", fontWeight = FontWeight.Bold)
                    Text("Note: ${ticket.note}")
                    Text(
                        text = ticket.status.name,
                        color = when (ticket.status) {
                            TicketStatus.OPEN -> Color(0xFFFF00FF)
                            TicketStatus.IN_PROGRESS -> Color(0xFFFFC233)
                            TicketStatus.CLOSED -> Color(0xFF00FF9F)
                            TicketStatus.REJECTED -> Color(0xFFFF4D6D)
                        }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (user.hasPermission(Permission.EDIT_TICKETS)) {
                                scope.launch {
                                    TicketsRepository.updateStatus(ticket.ticketId, TicketStatus.IN_PROGRESS, "In Arbeit", user.username)
                                }
                            }
                        }) {
                            Text("In Bearbeitung nehmen")
                        }
                        Button(onClick = {
                            if (user.hasPermission(Permission.EDIT_TICKETS)) {
                                scope.launch {
                                    TicketsRepository.updateStatus(ticket.ticketId, TicketStatus.CLOSED, "Mafia-Note gesetzt", user.username)
                                }
                            }
                        }) {
                            Text("Schliessen mit Mafia-Note")
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (user.hasPermission(Permission.BLOCK_USER)) {
                                scope.launch {
                                    TicketsRepository.updateStatus(ticket.ticketId, TicketStatus.CLOSED, "Direkt blockiert", user.username)
                                }
                            }
                        }) {
                            Text("User direkt blocken")
                        }
                        Button(onClick = {
                            if (user.hasPermission(Permission.EDIT_TICKETS)) {
                                scope.launch {
                                    TicketsRepository.updateStatus(ticket.ticketId, TicketStatus.IN_PROGRESS, "Eskalation an Boss", user.username)
                                }
                            }
                        }) {
                            Text("Eskalieren an Boss")
                        }
                    }
                }
            }
        }

        if (!user.hasPermission(Permission.VIEW_TICKETS)) {
            Text("Read-only oder kein Zugriff auf globale Tickets.", color = MaterialTheme.colorScheme.error)
        }
    }
}
