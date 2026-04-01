package com.maskenapp2.feature.tickets

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
enum class TicketContentType {
    post,
    comment,
    live,
    dm
}

@Immutable
@Serializable
enum class TicketStatus {
    OPEN,
    IN_PROGRESS,
    CLOSED,
    REJECTED
}

@Immutable
@Serializable
enum class WarningReason(val uiLabel: String) {
    INSULT("Beleidigung"),
    SPAM("Spam"),
    MASK_ABUSE("Masken-Missbrauch"),
    WEAK_TROLL("Zu schwach getrollt"),
    OTHER("Sonstiges")
}

@Immutable
@Serializable
data class ModerationTicket(
    val ticketId: String,
    val reportedByModUid: String,
    val reportedByModId: String,
    val reportedUserUid: String,
    val reportedUsername: String,
    val contentId: String,
    val contentType: TicketContentType,
    val reason: String,
    val note: String,
    val status: TicketStatus = TicketStatus.OPEN,
    val createdAt: Long = System.currentTimeMillis(),
    val adminNote: String = "",
    val closedBy: String = ""
)

@Immutable
@Serializable
data class ModerationUserDoc(
    val role: String,
    val modId: String? = null,
    val permissionsOverride: Map<String, Boolean> = emptyMap(),
    val bio: String = ""
)
