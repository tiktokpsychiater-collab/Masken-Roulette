package com.maskenapp2.feature.moderation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.feature.tickets.ModerationTicket
import com.maskenapp2.feature.tickets.TicketContentType
import com.maskenapp2.feature.tickets.TicketsRepository
import com.maskenapp2.feature.tickets.WarningReason
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModHammerButton(
    contentId: String,
    contentType: String,
    modifier: Modifier = Modifier,
    currentUser: SessionUser = SessionUser.guest(),
    reportedUserUid: String = "",
    reportedUsername: String = "@semis_xlr_kabel",
    onTicketCreated: (ModerationTicket) -> Unit = {}
) {
    if (!currentUser.hasPermission(Permission.CREATE_WARNING)) return

    var showSheet by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf(WarningReason.INSULT) }
    var note by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val pulse = rememberInfiniteTransition(label = "modHammerPulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hammerScale"
    )

    IconButton(
        onClick = { showSheet = true },
        modifier = modifier
            .scale(scale)
            .background(
                Brush.radialGradient(listOf(Color(0x7700FF9F), Color(0x22FF00FF), Color.Transparent)),
                shape = RoundedCornerShape(50)
            )
            .border(1.dp, Color(0xFF00FF9F), RoundedCornerShape(50))
    ) {
        Icon(
            imageVector = Icons.Default.Gavel,
            contentDescription = "Warnung erstellen",
            tint = Color(0xFF00FF9F)
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = Color.Black,
            contentColor = Color(0xFF00FF9F)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Kabel-Alarm ⚡",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFFF00FF)
                )

                Column {
                    OutlinedTextField(
                        value = selectedReason.uiLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grund") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { dropdownExpanded = !dropdownExpanded }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        WarningReason.entries.forEach { reason ->
                            DropdownMenuItem(
                                text = { Text(reason.uiLabel) },
                                onClick = {
                                    selectedReason = reason
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6,
                    label = { Text("Notiz (max 500)") }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                val ticket = ModerationTicket(
                                    ticketId = TicketsRepository.nextTicketId(),
                                    reportedByModUid = currentUser.id,
                                    reportedByModId = currentUser.username,
                                    reportedUserUid = reportedUserUid,
                                    reportedUsername = reportedUsername,
                                    contentId = contentId,
                                    contentType = runCatching { TicketContentType.valueOf(contentType) }.getOrDefault(TicketContentType.post),
                                    reason = selectedReason.uiLabel,
                                    note = note.ifBlank { "Automatische Mod-Meldung" }
                                )
                                TicketsRepository.createTicket(ticket)
                                onTicketCreated(ticket)
                                showSheet = false
                                note = ""
                            }
                        },
                        enabled = note.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("An Tickets Center weiterleiten")
                    }
                    TextButton(onClick = { showSheet = false }) {
                        Text("Abbrechen")
                    }
                }
            }
        }
    }
}
