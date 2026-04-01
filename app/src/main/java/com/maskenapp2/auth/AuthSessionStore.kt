package com.maskenapp2.auth

import android.content.Context
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.maskenapp2.domain.model.role.UserRole

private const val THIRTY_DAYS_MILLIS = 30L * 24L * 60L * 60L * 1000L

class AuthSessionStore(
    private val context: Context
) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "masken_auth_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveRememberedSession(
        sessionUser: SessionUser,
        authToken: String,
        expiresAtMillis: Long = System.currentTimeMillis() + THIRTY_DAYS_MILLIS
    ) {
        prefs.edit {
            putString(KEY_AUTH_TOKEN, authToken)
            putLong(KEY_EXPIRES_AT, expiresAtMillis)
            putString(KEY_USER_ID, sessionUser.id)
            putString(KEY_EMAIL, sessionUser.email)
            putString(KEY_USERNAME, sessionUser.username)
            putString(KEY_NICKNAME, sessionUser.nickname)
            putBoolean(KEY_VERIFIED, sessionUser.verified)
            putBoolean(KEY_IS_ADMIN, sessionUser.isAdmin)
            putString(KEY_ROLE_KEY, sessionUser.role.key)
            putString(KEY_PROFILE_IMAGE_URL, sessionUser.profileImageUrl)
            putString(KEY_ADMIN_BADGE_LABEL, sessionUser.adminBadgeLabel)
        }
    }

    fun hasValidRememberedSession(): Boolean {
        val authToken = prefs.getString(KEY_AUTH_TOKEN, null)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        val valid = !authToken.isNullOrBlank() && expiresAt > System.currentTimeMillis()
        if (!valid && (!authToken.isNullOrBlank() || expiresAt > 0L)) {
            clearRememberedSession()
        }
        return valid
    }

    fun restoreRememberedUser(): SessionUser? {
        if (!hasValidRememberedSession()) return null

        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        return SessionUser(
            id = id,
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            username = prefs.getString(KEY_USERNAME, "guest_masken").orEmpty(),
            nickname = prefs.getString(KEY_NICKNAME, "Gast im XLR-Bunker").orEmpty(),
            verified = prefs.getBoolean(KEY_VERIFIED, false),
            isGuest = false,
            isAdmin = prefs.getBoolean(KEY_IS_ADMIN, false),
            role = UserRole.fromKey(prefs.getString(KEY_ROLE_KEY, UserRole.Guest.key)),
            modId = null,
            permissionsOverride = emptyMap(),
            profileImageUrl = prefs.getString(KEY_PROFILE_IMAGE_URL, "").orEmpty(),
            adminBadgeLabel = prefs.getString(KEY_ADMIN_BADGE_LABEL, null)
        )
    }

    fun clearRememberedSession() {
        prefs.edit { clear() }
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_USERNAME = "username"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_VERIFIED = "verified"
        private const val KEY_IS_ADMIN = "is_admin"
        private const val KEY_ROLE_KEY = "role_key"
        private const val KEY_PROFILE_IMAGE_URL = "profile_image_url"
        private const val KEY_ADMIN_BADGE_LABEL = "admin_badge_label"
    }
}