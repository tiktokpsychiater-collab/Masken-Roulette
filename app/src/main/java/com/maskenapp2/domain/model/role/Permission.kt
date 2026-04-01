package com.maskenapp2.domain.model.role

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
enum class Permission {
    VIEW_FEED,
    LIKE,
    COMMENT,
    UPLOAD,
    LIVE_PARTICIPATE,
    SEND_DM,
    REPORT_CONTENT,
    CREATE_WARNING,
    VIEW_TICKETS,
    VIEW_OWN_TICKETS,
    EDIT_TICKETS,
    BLOCK_USER,
    ASSIGN_ROLE,
    LIVE_PATROL,
    PIN_MEME,
    PIN_EVENT_POST,
    LIVE_CHAT_DELETE,
    LIVE_GIFT_DISTRIBUTE,
    LIVE_KICK_USER,
    SHADOW_ACTIONS,
    SECURITY_RULES_WRITE
}
