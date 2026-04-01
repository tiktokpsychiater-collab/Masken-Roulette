package com.maskenapp2.feature.tickets

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.domain.model.role.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID

object TicketsRepository {
    private val _tickets = MutableStateFlow<List<ModerationTicket>>(emptyList())
    val tickets: StateFlow<List<ModerationTicket>> = _tickets.asStateFlow()

    fun seedIfEmpty() {
        if (_tickets.value.isNotEmpty()) return
        _tickets.value = listOf(
            ModerationTicket(
                ticketId = "420",
                reportedByModUid = "mod-1",
                reportedByModId = "MOD-420",
                reportedUserUid = "user-semis",
                reportedUsername = "semis_xlr_kabel",
                contentId = "feed-1",
                contentType = TicketContentType.post,
                reason = "Spam",
                note = "Mehrfach gleicher Upload in kurzer Zeit",
                status = TicketStatus.OPEN
            )
        )
    }

    suspend fun syncUserRole(uid: String, role: UserRole, modId: String?, bio: String, permissionsOverride: Map<Permission, Boolean>) {
        FirebaseModerationSync.upsertUserRole(uid, role, modId, permissionsOverride, bio)
    }

    suspend fun createTicket(ticket: ModerationTicket): Result<ModerationTicket> = runCatching {
        _tickets.update { (it + ticket).sortedByDescending { entry -> entry.createdAt } }

        FirebaseModerationSync.createModerationTicket(ticket)

        ticket
    }

    suspend fun updateStatus(ticketId: String, status: TicketStatus, adminNote: String, closedBy: String): Result<Unit> = runCatching {
        _tickets.update { entries ->
            entries.map { existing ->
                if (existing.ticketId == ticketId) {
                    existing.copy(status = status, adminNote = adminNote, closedBy = closedBy)
                } else {
                    existing
                }
            }
        }

        FirebaseModerationSync.updateTicketStatus(ticketId, status, adminNote, closedBy)
    }

    fun ownTickets(user: SessionUser): List<ModerationTicket> {
        return _tickets.value.filter { it.reportedByModUid == user.id }
    }

    fun canViewAllTickets(user: SessionUser): Boolean {
        return user.hasPermission(Permission.VIEW_TICKETS)
    }

    fun nextTicketId(): String {
        return UUID.randomUUID().toString()
    }
}
