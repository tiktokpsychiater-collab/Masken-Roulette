package com.maskenapp2.domain.model.role

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Immutable
@Serializable
sealed class UserRole(
    val key: String,
    val displayName: String,
    val badgeDrawable: Int?,
    @Serializable(with = ColorAsLongSerializer::class)
    val badgeColor: Color,
    val description: String,
    private val rolePermissions: Set<Permission>? = emptySet(),
    val bioExtension: String = "",
    val showPublicBadge: Boolean = true,
    val algorithmReachBoost: Int = 0,
    val roleRank: Int = 0
) {
    val permissions: Set<Permission>
        get() = rolePermissions ?: emptySet()

    @Serializable
    data object Guest : UserRole(
        key = "guest",
        displayName = "Guest",
        badgeDrawable = null,
        badgeColor = Color(0xFF474747),
        description = "Gastrolle ohne aktive Rechte. Der Feed bleibt ueber SessionUser gesteuert sichtbar.",
        rolePermissions = emptySet(),
        showPublicBadge = false,
        roleRank = 0
    )

    @Serializable
    data object Normal : UserRole(
        key = "normal",
        displayName = "Masken-Troll",
        badgeDrawable = null,
        badgeColor = Color(0xFF6D6D6D),
        description = "Standard-Rolle. Kann den Feed sehen und nach Login aktiv werden.",
        rolePermissions = setOf(Permission.VIEW_FEED, Permission.LIKE, Permission.COMMENT, Permission.UPLOAD, Permission.REPORT_CONTENT),
        roleRank = 1
    )

    @Serializable
    data object Verified : UserRole(
        key = "verified",
        displayName = "Verifizierter Psycho",
        badgeDrawable = null,
        badgeColor = Color(0xFF2E8BFF),
        description = "Verifiziertes Profil mit stabiler Reichweiten-Priorisierung.",
        rolePermissions = Normal.permissions,
        algorithmReachBoost = 8,
        roleRank = 2
    )

    @Serializable
    data object Legend : UserRole(
        key = "legend",
        displayName = "Masken-Legende",
        badgeDrawable = null,
        badgeColor = Color(0xFFFFC233),
        description = "Crown-Level Creator mit For-You-Boost und priorisierter Ausspielung.",
        rolePermissions = Normal.permissions + setOf(Permission.PIN_MEME),
        algorithmReachBoost = 16,
        roleRank = 3
    )

    @Serializable
    data object TrollKing : UserRole(
        key = "troll_king",
        displayName = "Troll-King XLR",
        badgeDrawable = null,
        badgeColor = Color(0xFFFF00FF),
        description = "Kann Memes pinnen und bekommt Eventrechte waehrend Roulette-Slots.",
        rolePermissions = Legend.permissions + setOf(Permission.PIN_EVENT_POST),
        algorithmReachBoost = 20,
        roleRank = 4
    )

    @Serializable
    data object Moderator : UserRole(
        key = "moderator",
        displayName = "Street Cop",
        badgeDrawable = null,
        badgeColor = Color(0xFF00FF9F),
        description = "Neon-Hammer fuer Warnungen in Feed, Kommentaren, Live und DMs.",
        rolePermissions = setOf(
            Permission.VIEW_FEED,
            Permission.LIKE,
            Permission.COMMENT,
            Permission.UPLOAD,
            Permission.LIVE_PARTICIPATE,
            Permission.SEND_DM,
            Permission.REPORT_CONTENT,
            Permission.CREATE_WARNING,
            Permission.VIEW_OWN_TICKETS,
            Permission.LIVE_PATROL
        ),
        bioExtension = "\n\nDKM Street Cop Team | Nur fuer die kleinen Chaoten",
        roleRank = 5
    )

    @Serializable
    data object CoHost : UserRole(
        key = "co_host",
        displayName = "Co-Host",
        badgeDrawable = null,
        badgeColor = Color(0xFF56FFD0),
        description = "Live-Co-Moderator mit Chat-Reinigung, Gift-Verteilung und Kick-Tools.",
        rolePermissions = Moderator.permissions + setOf(
            Permission.LIVE_CHAT_DELETE,
            Permission.LIVE_GIFT_DISTRIBUTE,
            Permission.LIVE_KICK_USER
        ),
        roleRank = 6
    )

    @Serializable
    data object EventMaster : UserRole(
        key = "event_master",
        displayName = "EventMaster",
        badgeDrawable = null,
        badgeColor = Color(0xFFFF5A36),
        description = "Temporare Event-Rolle fuer Roulette-Naechte mit Event-Pins.",
        rolePermissions = TrollKing.permissions + setOf(Permission.PIN_EVENT_POST, Permission.LIVE_PARTICIPATE),
        roleRank = 6
    )

    @Serializable
    data object ShadowMod : UserRole(
        key = "shadow_mod",
        displayName = "ShadowMod",
        badgeDrawable = null,
        badgeColor = Color(0xFF8A8A8A),
        description = "Unsichtbarer Mod fuer harte Faelle. Keine oeffentliche Badge-Anzeige.",
        rolePermissions = Moderator.permissions + setOf(Permission.SHADOW_ACTIONS),
        showPublicBadge = false,
        roleRank = 7
    )

    @Serializable
    data object XlrEnforcer : UserRole(
        key = "xlr_enforcer",
        displayName = "XLR-Enforcer",
        badgeDrawable = null,
        badgeColor = Color(0xFF7CFF00),
        description = "Erweiterter Mod. Kann nach Regelverlauf sofort blocken.",
        rolePermissions = Moderator.permissions + setOf(Permission.BLOCK_USER, Permission.VIEW_TICKETS),
        roleRank = 8
    )

    @Serializable
    data object Admin : UserRole(
        key = "admin",
        displayName = "Mafia-Boss",
        badgeDrawable = null,
        badgeColor = Color(0xFFFF004C),
        description = "Volle Macht ueber Rollen, Tickets, Security und Moderation.",
        rolePermissions = Permission.entries.toSet(),
        roleRank = 99
    )

    companion object {
        val all: List<UserRole> = listOf(
            Normal,
            Verified,
            Legend,
            TrollKing,
            Moderator,
            CoHost,
            EventMaster,
            ShadowMod,
            XlrEnforcer,
            Admin
        )

        fun fromKey(key: String?): UserRole {
            return when (key) {
                Guest.key -> Guest
                else -> all.firstOrNull { it.key == key } ?: Normal
            }
        }
    }
}
