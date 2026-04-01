package com.maskenapp2.auth

import androidx.compose.runtime.Immutable
import com.maskenapp2.domain.model.role.Permission
import com.maskenapp2.domain.model.role.UserRole

@Immutable
data class SessionUser(
    val id: String,
    val email: String,
    val username: String,
    val nickname: String,
    val verified: Boolean,
    val isGuest: Boolean,
    val isAdmin: Boolean = false,
    val role: UserRole = UserRole.Normal,
    val modId: String? = null,
    val permissionsOverride: Map<Permission, Boolean> = emptyMap(),
    val profileImageUrl: String = "",
    val adminBadgeLabel: String? = null
) {
    fun effectivePermissions(): Set<Permission> {
        if (isGuest) return setOf(Permission.VIEW_FEED)
        val mutable = role.permissions.toMutableSet()
        permissionsOverride.forEach { (permission, enabled) ->
            if (enabled) mutable.add(permission) else mutable.remove(permission)
        }
        return mutable
    }

    fun hasPermission(permission: Permission): Boolean {
        return effectivePermissions().contains(permission)
    }

    companion object {
        fun guest() = SessionUser(
            id = "guest-mode",
            email = "",
            username = "guest_masken",
            nickname = "Gast im XLR-Bunker",
            verified = false,
            isGuest = true,
            isAdmin = false,
            role = UserRole.Guest,
            modId = null,
            permissionsOverride = emptyMap(),
            profileImageUrl = "",
            adminBadgeLabel = null
        )
    }
}

@Immutable
data class AuthSessionState(
    val currentUser: SessionUser = SessionUser.guest(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isFirebaseEnabled: Boolean = false,
    val infoMessage: String? = null
)