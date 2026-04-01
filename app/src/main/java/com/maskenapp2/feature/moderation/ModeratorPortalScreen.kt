package com.maskenapp2.feature.moderation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.ui.screens.SectionCard

@Composable
fun ModeratorPortalScreen(
    user: SessionUser,
    viewModel: ModeratorPortalViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    remember(user.id) {
        viewModel.bind(user)
        true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "Moderator Portal") {
            Text("Nur mit Login verfuegbar. Zugriff fuer Street Cops und hoeher.")
            Text("Angemeldet als @${user.username}", color = Color(0xFF00FF9F))
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(text = { Text("Eigene Tickets") }, selected = selectedTab == 0, onClick = { selectedTab = 0 })
            Tab(text = { Text("Live-Patrol") }, selected = selectedTab == 1, onClick = { selectedTab = 1 })
        }

        if (selectedTab == 0) {
            SectionCard(title = "Read-Only Tickets") {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.ownTickets, key = { it.ticketId }) { ticket ->
                        Text("#${ticket.ticketId.take(6)} | ${ticket.contentType.name} | ${ticket.status.name}")
                        Text("Reason: ${ticket.reason}")
                        Text("Note: ${ticket.note}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            SectionCard(title = "Live-Patrol") {
                if (!user.hasPermission(Permission.LIVE_PATROL)) {
                    Text("Noch nicht freigeschaltet, du kleiner Mod-Cop - warte auf den Mafia-Boss", color = Color.Gray)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.liveIds) { liveId ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(liveId)
                                AssistChip(
                                    onClick = { viewModel.warnLive(liveId) },
                                    label = { Text("Warn Live") }
                                )
                            }
                        }
                    }
                    uiState.patrolMessage?.let { message ->
                        Text(message, color = Color(0xFF00FF9F))
                    }
                }
            }
        }

        SectionCard(title = "Gesperrte Tools") {
            Text("Noch nicht freigeschaltet, du kleiner Mod-Cop - warte auf den Mafia-Boss", color = Color.Gray)
        }
    }
}
