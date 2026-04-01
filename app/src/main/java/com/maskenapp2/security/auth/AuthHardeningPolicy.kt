package com.maskenapp2.security.auth

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.credentials.CredentialManager

data class AuthHardeningState(
    val passkeyReady: Boolean,
    val biometricStrongReady: Boolean,
    val hardwareBackedReady: Boolean,
    val recommendation: String
)

object AuthHardeningPolicy {
    fun evaluate(context: Context): AuthHardeningState {
        val biometric = BiometricManager.from(context)
        val biometricStrongReady = biometric.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        ) == BiometricManager.BIOMETRIC_SUCCESS

        val passkeyReady = runCatching {
            CredentialManager.create(context)
            true
        }.getOrDefault(false)

        val recommendation = when {
            !passkeyReady -> "Passkey-Provider fehlt oder nicht initialisiert."
            !biometricStrongReady -> "Biometrie Strong nicht verfuegbar."
            else -> "Passkey + Biometrie bereit. Custom Token Signatur aktivieren."
        }

        return AuthHardeningState(
            passkeyReady = passkeyReady,
            biometricStrongReady = biometricStrongReady,
            hardwareBackedReady = biometricStrongReady,
            recommendation = recommendation
        )
    }
}
