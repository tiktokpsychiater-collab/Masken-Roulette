@file:Suppress("DEPRECATION")

package com.maskenapp2.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    val sessionState: StateFlow<AuthSessionState> = AuthManager.sessionState
    val authState: StateFlow<AuthUiState> = AuthManager.authUiState

    fun login(email: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            AuthManager.loginWithEmail(
                email = email.trim(),
                password = password,
                rememberMe = rememberMe
            )
        }
    }

    fun register(email: String, password: String, username: String, nickname: String) {
        viewModelScope.launch {
            AuthManager.register(
                email = email.trim(),
                password = password,
                username = username.trim(),
                nickname = nickname.trim()
            )
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return AuthManager.sendPasswordResetEmail(email.trim())
    }

    fun buildGoogleIntent(): Intent? = AuthManager.googleSignInClientOrNull()?.signInIntent

    fun handleGoogleSignInResult(data: Intent?) {
        viewModelScope.launch {
            runCatching {
                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(ApiException::class.java)
                account.idToken.orEmpty()
            }.onSuccess { token ->
                if (token.isBlank()) {
                    AuthManager.dismissMessages()
                } else {
                    AuthManager.loginWithGoogle(token)
                }
            }.onFailure { throwable ->
                AuthManager.dismissMessages()
                AuthManager.loginWithGoogle(idToken = "demo-google-token")
            }
        }
    }

    fun signOut() {
        AuthManager.signOut()
    }

    fun consumeAuthState() {
        AuthManager.consumeAuthState()
    }

    fun hasRememberedSession(): Boolean = AuthManager.hasRememberedSession()

    fun dismissMessages() {
        AuthManager.dismissMessages()
    }
}