@file:Suppress("DEPRECATION")

package com.maskenapp2.auth

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.maskenapp2.BuildConfig
import com.maskenapp2.data.model.UserProfile
import com.maskenapp2.data.repository.FirebaseFirestoreSync
import com.maskenapp2.domain.model.role.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID

private const val ADMIN_EMAIL = "tiktokpsychiater@gmail.com"
private const val ADMIN_PASSWORD = "FranziSina1!"
private const val AUTH_TAG = "AuthManager"

object AuthManager {
    private var appContext: Context? = null
    private var authSessionStore: AuthSessionStore? = null
    private var initialized = false
    private var firebaseEnabled = false

    private val _sessionState = MutableStateFlow(AuthSessionState())
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    fun initialize(context: Context) {
        if (initialized) return
        appContext = context.applicationContext
        authSessionStore = AuthSessionStore(requireAppContext())
        firebaseEnabled = FirebaseBootstrap.initializeIfPossible(requireAppContext())
        initialized = true
        restoreStartupSession()
    }

    fun googleSignInClientOrNull(): GoogleSignInClient? {
        if (!initialized || BuildConfig.FIREBASE_WEB_CLIENT_ID.isBlank()) return null
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(BuildConfig.FIREBASE_WEB_CLIENT_ID)
            .build()
        return GoogleSignIn.getClient(requireAppContext(), options)
    }

    fun dismissMessages() {
        _sessionState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun consumeAuthState() {
        _authUiState.value = AuthUiState.Idle
    }

    fun hasRememberedSession(): Boolean {
        return initialized && requireAuthSessionStore().hasValidRememberedSession()
    }

    suspend fun loginWithEmail(email: String, password: String, rememberMe: Boolean): Result<Unit> = runCatching {
        setLoading(true)
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail == ADMIN_EMAIL && password == ADMIN_PASSWORD) {
            val localAdmin = SessionUser(
                id = "admin-semis-xlr",
                email = ADMIN_EMAIL,
                username = "admin",
                nickname = "Admin",
                verified = true,
                isGuest = false,
                isAdmin = true,
                role = UserRole.Admin,
                profileImageUrl = "admin_mask_commander",
                adminBadgeLabel = "ADMIN"
            )
            publishAuthenticatedSession(
                currentUser = localAdmin,
                infoMessage = "Admin-Modus aktiv. Moderationswerkzeuge sind entsperrt.",
                rememberMe = rememberMe
            )
            return@runCatching
        }
        if (firebaseEnabled) {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
            refreshSession(
                infoMessage = "Login entsperrt den ganzen Kabel-Kosmos.",
                rememberMe = rememberMe
            )
        } else {
            val localUser = SessionUser(
                id = UUID.randomUUID().toString(),
                email = email,
                username = email.substringBefore('@').ifBlank { "semis_xlr_kabel" },
                nickname = "Semis XLR-Kabel",
                verified = true,
                isGuest = false,
                isAdmin = false,
                role = UserRole.Verified,
                profileImageUrl = "",
                adminBadgeLabel = null
            )
            publishAuthenticatedSession(
                currentUser = localUser,
                infoMessage = "Lokaler Demo-Login aktiv. Firebase kann spaeter nachgeruestet werden.",
                rememberMe = rememberMe
            )
        }
    }.onFailure { throwable ->
        Log.e(AUTH_TAG, "loginWithEmail failed", throwable)
        publishError(
            message = throwable.message ?: "Login fehlgeschlagen."
        )
    }.also {
        setLoading(false)
    }

    suspend fun register(
        email: String,
        password: String,
        username: String,
        nickname: String
    ): Result<Unit> = runCatching {
        setLoading(true)
        if (firebaseEnabled) {
            val result = FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password).await()
            result.user?.sendEmailVerification()?.await()
            FirebaseFirestore.getInstance().collection("profiles").document(result.user?.uid.orEmpty())
                .set(
                    mapOf(
                        "email" to email,
                        "username" to username,
                        "nickname" to nickname,
                        "verified" to false,
                        "bio" to "Mafia-Fuck-Mood mit Kabel-Maske"
                    )
                ).await()
            FirebaseFirestoreSync.upsertProfile(
                UserProfile(
                    id = result.user?.uid.orEmpty(),
                    username = username,
                    nickname = nickname,
                    bio = "Mafia-Fuck-Mood mit Kabel-Maske",
                    profileImageUrl = "",
                    location = "Neon-Bunker",
                    isVerified = false,
                    isLive = false,
                    coinBalance = 0,
                    followers = 0,
                    following = 0,
                    ageBracket = "18-24"
                )
            )
            refreshSession(infoMessage = "Account erstellt. E-Mail-Verifizierung wurde angestossen.")
        } else {
            val localUser = SessionUser(
                id = UUID.randomUUID().toString(),
                email = email,
                username = username,
                nickname = nickname,
                verified = false,
                isGuest = false,
                isAdmin = false,
                role = UserRole.Normal,
                profileImageUrl = "",
                adminBadgeLabel = null
            )
            publishAuthenticatedSession(
                currentUser = localUser,
                infoMessage = "Lokale Registrierung aktiv. Hinterlege Firebase-Keys fuer Live-Auth.",
                rememberMe = false
            )
        }
    }.onFailure { throwable ->
        Log.e(AUTH_TAG, "register failed", throwable)
        publishError(
            message = throwable.message ?: "Registrierung fehlgeschlagen."
        )
    }.also {
        setLoading(false)
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = runCatching {
        if (email.isBlank()) error("Bitte gib eine E-Mail-Adresse ein.")
        if (!firebaseEnabled) error("Firebase ist fuer Passwort-Reset noch nicht konfiguriert.")
        FirebaseAuth.getInstance().sendPasswordResetEmail(email).await()
        Unit
    }.onFailure { throwable ->
        Log.e(AUTH_TAG, "sendPasswordResetEmail failed", throwable)
    }

    suspend fun loginWithGoogle(idToken: String): Result<Unit> = runCatching {
        setLoading(true)
        if (firebaseEnabled) {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            FirebaseAuth.getInstance().signInWithCredential(credential).await()
            refreshSession(infoMessage = "Google-Login hat alle Meme-Gates geoeffnet.")
        } else {
            publishAuthenticatedSession(
                currentUser = SessionUser(
                    id = UUID.randomUUID().toString(),
                    email = "semis@xlr.demo",
                    username = "semis_xlr_kabel",
                    nickname = "Semis XLR-Kabel",
                    verified = true,
                    isGuest = false,
                    isAdmin = false,
                    role = UserRole.Verified,
                    profileImageUrl = "",
                    adminBadgeLabel = null
                ),
                infoMessage = "Google-Demo-Login aktiv. Fuer echten Login BuildConfig-Keys setzen.",
                rememberMe = false
            )
        }
    }.onFailure { throwable ->
        Log.e(AUTH_TAG, "loginWithGoogle failed", throwable)
        publishError(
            message = throwable.message ?: "Google-Login fehlgeschlagen."
        )
    }.also {
        setLoading(false)
    }

    fun signOut() {
        if (firebaseEnabled) {
            FirebaseAuth.getInstance().signOut()
            googleSignInClientOrNull()?.signOut()
        }
        requireAuthSessionStore().clearRememberedSession()
        _sessionState.value = AuthSessionState(
            currentUser = SessionUser.guest(),
            isFirebaseEnabled = firebaseEnabled,
            infoMessage = "Guest-Modus aktiv. Zuschauen ja, interagieren nein."
        )
        _authUiState.value = AuthUiState.Idle
    }

    private suspend fun publishAuthenticatedSession(
        currentUser: SessionUser,
        infoMessage: String,
        rememberMe: Boolean
    ) {
        persistRememberedSessionIfNeeded(rememberMe = rememberMe, currentUser = currentUser)
        _sessionState.value = AuthSessionState(
            currentUser = currentUser,
            isLoading = false,
            errorMessage = null,
            isFirebaseEnabled = firebaseEnabled,
            infoMessage = infoMessage
        )
        _authUiState.value = AuthUiState.Success
    }

    private fun publishError(message: String) {
        _sessionState.update {
            it.copy(
                isLoading = false,
                errorMessage = message,
                infoMessage = null
            )
        }
        _authUiState.value = AuthUiState.Error(message)
    }

    private suspend fun persistRememberedSessionIfNeeded(rememberMe: Boolean, currentUser: SessionUser) {
        val sessionStore = requireAuthSessionStore()
        if (!rememberMe) {
            sessionStore.clearRememberedSession()
            return
        }

        val token = if (firebaseEnabled) FirebaseAuth.getInstance().currentUser?.uid.orEmpty() else currentUser.id

        if (token.isBlank()) {
            sessionStore.clearRememberedSession()
            return
        }

        sessionStore.saveRememberedSession(
            sessionUser = currentUser,
            authToken = token
        )
    }

    private fun restoreStartupSession() {
        val sessionStore = requireAuthSessionStore()
        val firebaseUser = if (firebaseEnabled) FirebaseAuth.getInstance().currentUser else null
        val rememberedUser = sessionStore.restoreRememberedUser()
        val hasRememberedSession = sessionStore.hasValidRememberedSession()

        val resolvedUser = when {
            firebaseUser != null && hasRememberedSession -> firebaseUser.toSessionUser()
            firebaseUser != null -> {
                FirebaseAuth.getInstance().signOut()
                googleSignInClientOrNull()?.signOut()
                rememberedUser ?: SessionUser.guest()
            }
            rememberedUser != null -> rememberedUser
            else -> SessionUser.guest()
        }

        _sessionState.value = AuthSessionState(
            currentUser = resolvedUser,
            isFirebaseEnabled = firebaseEnabled,
            isLoading = false,
            errorMessage = null,
            infoMessage = null
        )
        _authUiState.value = if (resolvedUser.isGuest) AuthUiState.Idle else AuthUiState.Success
    }

    private suspend fun refreshSession(
        infoMessage: String? = null,
        rememberMe: Boolean? = null
    ) {
        val sessionStore = requireAuthSessionStore()
        val firebaseUser = if (firebaseEnabled) FirebaseAuth.getInstance().currentUser else null
        val rememberedUser = sessionStore.restoreRememberedUser()

        val resolvedUser = when {
            firebaseUser != null -> firebaseUser.toSessionUser()
            rememberedUser != null -> rememberedUser
            else -> SessionUser.guest()
        }

        if (rememberMe != null && !resolvedUser.isGuest) {
            persistRememberedSessionIfNeeded(rememberMe = rememberMe, currentUser = resolvedUser)
        }

        _sessionState.value = AuthSessionState(
            currentUser = resolvedUser,
            isFirebaseEnabled = firebaseEnabled,
            isLoading = false,
            errorMessage = null,
            infoMessage = infoMessage
        )
        _authUiState.value = if (resolvedUser.isGuest) AuthUiState.Idle else AuthUiState.Success
    }

    private fun setLoading(isLoading: Boolean) {
        _sessionState.update { it.copy(isLoading = isLoading) }
        _authUiState.value = if (isLoading) AuthUiState.Loading else _authUiState.value
    }

    private fun requireAppContext(): Context {
        return checkNotNull(appContext) { "AuthManager not initialized: appContext missing" }
    }

    private fun requireAuthSessionStore(): AuthSessionStore {
        return checkNotNull(authSessionStore) { "AuthManager not initialized: authSessionStore missing" }
    }
}

private fun com.google.firebase.auth.FirebaseUser.toSessionUser(): SessionUser {
    val resolvedName = displayName ?: email?.substringBefore('@') ?: "semis_xlr_kabel"
    val normalizedEmail = email.orEmpty().trim().lowercase()
    val isAdmin = normalizedEmail == ADMIN_EMAIL
    return SessionUser(
        id = uid,
        email = email.orEmpty(),
        username = resolvedName.lowercase().replace(' ', '_'),
        nickname = resolvedName,
        verified = isEmailVerified,
        isGuest = false,
        isAdmin = isAdmin,
        role = when {
            isAdmin -> UserRole.Admin
            isEmailVerified -> UserRole.Verified
            else -> UserRole.Normal
        },
        profileImageUrl = if (isAdmin) "admin_mask_commander" else "",
        adminBadgeLabel = if (isAdmin) "ADMIN" else null
    )
}

private object FirebaseBootstrap {
    fun initializeIfPossible(context: Context): Boolean {
        if (FirebaseApp.getApps(context).isNotEmpty()) return true
        val hasRequiredConfig = listOf(
            BuildConfig.FIREBASE_API_KEY,
            BuildConfig.FIREBASE_APP_ID,
            BuildConfig.FIREBASE_PROJECT_ID
        ).all { it.isNotBlank() }
        if (!hasRequiredConfig) return false

        val builder = FirebaseOptions.Builder()
            .setApiKey(BuildConfig.FIREBASE_API_KEY)
            .setApplicationId(BuildConfig.FIREBASE_APP_ID)
            .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)

        if (BuildConfig.FIREBASE_STORAGE_BUCKET.isNotBlank()) {
            builder.setStorageBucket(BuildConfig.FIREBASE_STORAGE_BUCKET)
        }
        if (BuildConfig.FIREBASE_GCM_SENDER_ID.isNotBlank()) {
            builder.setGcmSenderId(BuildConfig.FIREBASE_GCM_SENDER_ID)
        }

        FirebaseApp.initializeApp(context, builder.build())
        return true
    }
}