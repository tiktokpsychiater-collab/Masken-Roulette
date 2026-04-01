package com.maskenapp2.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maskenapp2.auth.AuthUiState
import com.maskenapp2.auth.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("semis_xlr_kabel") }
    var nickname by remember { mutableStateOf("Semis XLR-Kabel") }
    var rememberMe by remember { mutableStateOf(authViewModel.hasRememberedSession()) }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        authViewModel.handleGoogleSignInResult(result.data)
    }

    LaunchedEffect(authState) {
        when (val state = authState) {
            AuthUiState.Success -> {
                authViewModel.consumeAuthState()
                onLoginSuccess()
            }

            is AuthUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                authViewModel.consumeAuthState()
            }

            else -> Unit
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Zurueck")
            }

            SectionCard(title = if (isRegisterMode) "Kabel-Account erstellen" else "In den XLR-Bunker einloggen") {
                Text(
                    text = "Guest-Modus zeigt alles. Likes, Kommentare, DMs, Upload und Live-Gifts werden erst nach Login entsperrt.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!sessionState.isFirebaseEnabled) {
                    Surface(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
                        Text(
                            text = "Firebase ist aktuell nicht konfiguriert. E-Mail, Register und Google laufen im lokalen Demo-Modus fehlerfrei weiter.",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("E-Mail") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Passwort") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )

                if (isRegisterMode) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Username") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nickname") },
                        singleLine = true
                    )
                }

                if (!isRegisterMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it }
                        )
                        Text("Angemeldet bleiben (30 Tage)")
                    }

                    TextButton(
                        onClick = {
                            resetEmail = email
                            showResetDialog = true
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Passwort vergessen?")
                    }
                }

                Button(
                    onClick = {
                        if (isRegisterMode) {
                            authViewModel.register(email, password, username, nickname)
                        } else {
                            authViewModel.login(email, password, rememberMe)
                        }
                    },
                    enabled = email.isNotBlank() && password.length >= 6 && authState !is AuthUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (authState is AuthUiState.Loading) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    } else {
                        Text(if (isRegisterMode) "Registrieren und Verifizierung starten" else "Einloggen")
                    }
                }

                OutlinedButton(
                    onClick = {
                        val intent = authViewModel.buildGoogleIntent()
                        if (intent != null) {
                            googleLauncher.launch(intent)
                        } else {
                            authViewModel.handleGoogleSignInResult(null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null)
                    Text("Mit Google rein")
                }

                OutlinedButton(
                    onClick = {
                        email = "tiktokpsychiater@gmail.com"
                        password = "FranziSina1!"
                        isRegisterMode = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Admin-Login vorfuellen")
                }

                Text(
                    text = if (isRegisterMode) "Schon drin? Zum Login wechseln" else "Noch kein Account? Registrierung oeffnen",
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .then(Modifier),
                )

                Button(
                    onClick = { isRegisterMode = !isRegisterMode },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRegisterMode) "Zum Login" else "Zur Registrierung")
                }

                if (showResetDialog) {
                    AlertDialog(
                        onDismissRequest = {
                            showResetDialog = false
                        },
                        title = { Text("Passwort zuruecksetzen") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = resetEmail,
                                    onValueChange = {
                                        resetEmail = it
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("E-Mail") },
                                    singleLine = true
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        authViewModel.sendPasswordReset(resetEmail)
                                            .onSuccess {
                                                showResetDialog = false
                                                Toast.makeText(context, "Link gesendet", Toast.LENGTH_SHORT).show()
                                            }
                                            .onFailure { throwable ->
                                                snackbarHostState.showSnackbar(
                                                    throwable.message ?: "Reset-Link konnte nicht gesendet werden."
                                                )
                                            }
                                    }
                                },
                                enabled = resetEmail.isNotBlank()
                            ) {
                                Text("Senden")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showResetDialog = false
                                }
                            ) {
                                Text("Abbrechen")
                            }
                        }
                    )
                }
            }
        }
    }
}