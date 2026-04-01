package com.maskenapp2.feature.tickets

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.domain.model.role.UserRole
import kotlinx.coroutines.tasks.await

object FirebaseModerationSync {
    suspend fun upsertUserRole(
        uid: String,
        role: UserRole,
        modId: String?,
        permissionsOverride: Map<Permission, Boolean>,
        bio: String
    ) {
        runCatching {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .set(
                    mapOf(
                        "role" to role.key,
                        "modId" to modId,
                        "permissionsOverride" to permissionsOverride.mapKeys { it.key.name },
                        "bio" to bio,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }
    }

    suspend fun createModerationTicket(ticket: ModerationTicket) {
        runCatching {
            FirebaseFirestore.getInstance().collection("moderation_tickets").document(ticket.ticketId)
                .set(
                    mapOf(
                        "reportedByModUid" to ticket.reportedByModUid,
                        "reportedByModId" to ticket.reportedByModId,
                        "reportedUserUid" to ticket.reportedUserUid,
                        "reportedUsername" to ticket.reportedUsername,
                        "contentId" to ticket.contentId,
                        "contentType" to ticket.contentType.name,
                        "reason" to ticket.reason,
                        "note" to ticket.note,
                        "status" to ticket.status.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "adminNote" to ticket.adminNote,
                        "closedBy" to ticket.closedBy
                    )
                ).await()
        }
    }

    suspend fun updateTicketStatus(ticketId: String, status: TicketStatus, adminNote: String, closedBy: String) {
        runCatching {
            FirebaseFirestore.getInstance().collection("moderation_tickets").document(ticketId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "adminNote" to adminNote,
                        "closedBy" to closedBy,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }
    }
}
