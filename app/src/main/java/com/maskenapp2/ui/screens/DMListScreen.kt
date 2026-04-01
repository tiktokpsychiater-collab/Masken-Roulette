package com.maskenapp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.DirectMessageThread
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.feature.moderation.ModHammerButton
import com.maskenapp2.security.SecureRuntimeState
import com.maskenapp2.security.crypto.DmE2eeService
import com.maskenapp2.security.crypto.EncryptedPayload
import com.maskenapp2.ui.design.ActiveReactionOverlay
import com.maskenapp2.ui.design.AnimationRegistryViewModel
import com.maskenapp2.ui.design.CommentDmFxOverlay
import com.maskenapp2.ui.design.LottieReactionKey
import com.maskenapp2.ui.design.QuantumProtectionBanner
import com.maskenapp2.ui.design.ReactionPickerSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DmUiState(
    val threads: List<DirectMessageThread> = emptyList(),
    val query: String = "",
    val showArchived: Boolean = false,
    val unreadOnly: Boolean = false,
    val selectedThreadId: String? = null,
    val draft: String = ""
)

class DmViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DmUiState())
    val uiState: StateFlow<DmUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            MaskenRepository.threads.collect { threads ->
                _uiState.update { state ->
                    val selected = state.selectedThreadId ?: threads.firstOrNull()?.id
                    state.copy(threads = threads, selectedThreadId = selected)
                }
            }
        }
    }

    fun updateQuery(value: String) = _uiState.update { it.copy(query = value) }
    fun toggleArchived() = _uiState.update { it.copy(showArchived = !it.showArchived) }
    fun toggleUnreadOnly() = _uiState.update { it.copy(unreadOnly = !it.unreadOnly) }
    fun selectThread(threadId: String) = _uiState.update { it.copy(selectedThreadId = threadId) }
    fun updateDraft(value: String) = _uiState.update { it.copy(draft = value) }

    fun archiveThread(threadId: String, user: SessionUser): Boolean = MaskenRepository.archiveThread(threadId, user)
    fun toggleRead(threadId: String, user: SessionUser): Boolean = MaskenRepository.toggleRead(threadId, user)

    fun sendMessage(user: SessionUser, encryptedPayload: EncryptedPayload? = null): Boolean {
        val threadId = _uiState.value.selectedThreadId ?: return false
        val success = MaskenRepository.sendDirectMessage(threadId, _uiState.value.draft, user, encryptedPayload)
        if (success) {
            _uiState.update { it.copy(draft = "") }
        }
        return success
    }
}

@Composable
fun DMListScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit,
    viewModel: DmViewModel = viewModel(),
    animationRegistryViewModel: AnimationRegistryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val animationRegistryState by animationRegistryViewModel.state.collectAsStateWithLifecycle()
    var showLoginOverlay by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }
    var activeReaction by remember { mutableStateOf<LottieReactionKey?>(null) }
    var dmFxTrigger by remember { mutableStateOf(0) }
    val e2eeService = remember { DmE2eeService(SecureRuntimeState.quantumKeyManager) }

    val filteredThreads = uiState.threads.filter { thread ->
        val matchesQuery = uiState.query.isBlank() || thread.title.contains(uiState.query, ignoreCase = true)
        val matchesArchive = if (uiState.showArchived) thread.archived else !thread.archived
        val matchesUnread = if (uiState.unreadOnly) thread.unreadCount > 0 else true
        matchesQuery && matchesArchive && matchesUnread
    }
    val selectedThread = filteredThreads.firstOrNull { it.id == uiState.selectedThreadId } ?: filteredThreads.firstOrNull()

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
            QuantumProtectionBanner()

            Text(
                text = "Sticker-Cache: ${animationRegistryState.loadedCount}/${animationRegistryState.totalCount}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::updateQuery,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("DMs filtern") }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AssistChip(onClick = viewModel::toggleUnreadOnly, label = { Text(if (uiState.unreadOnly) "Unread only: ON" else "Unread only") })
                AssistChip(onClick = viewModel::toggleArchived, label = { Text(if (uiState.showArchived) "Archiv: ON" else "Archiv anzeigen") })
            }

            SectionCard(title = "Threads") {
                LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredThreads, key = { it.id }) { thread ->
                        Surface(
                            onClick = { viewModel.selectThread(thread.id) },
                            color = if (thread.id == selectedThread?.id) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(thread.title, style = MaterialTheme.typography.titleLarge)
                                Text("Unread: ${thread.unreadCount} • Archiv: ${if (thread.archived) "Ja" else "Nein"}")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ModHammerButton(
                                        contentId = thread.id,
                                        contentType = "dm",
                                        currentUser = user,
                                        reportedUsername = thread.title
                                    )
                                    Button(onClick = {
                                        if (!viewModel.toggleRead(thread.id, user)) showLoginOverlay = true
                                    }) {
                                        Text("Read/Unread")
                                    }
                                    Button(onClick = {
                                        if (!viewModel.archiveThread(thread.id, user)) showLoginOverlay = true
                                    }) {
                                        Text("Archiv")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            selectedThread?.let { thread ->
                SectionCard(title = thread.title) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        thread.hashtagSuggestions.forEach { hashtag ->
                            AssistChip(onClick = { viewModel.updateDraft("${uiState.draft} $hashtag".trim()) }, label = { Text(hashtag) })
                        }
                    }
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(thread.messages, key = { it.id }) { message ->
                            Surface(
                                color = if (message.isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    val resolvedBody = if (
                                        !message.cipherTextB64.isNullOrBlank() &&
                                        !message.ivB64.isNullOrBlank() &&
                                        !message.aadB64.isNullOrBlank()
                                    ) {
                                        runCatching {
                                            e2eeService.decryptMessage(
                                                roomId = thread.id,
                                                peerId = user.id,
                                                payload = EncryptedPayload(
                                                    cipherTextB64 = message.cipherTextB64,
                                                    ivB64 = message.ivB64,
                                                    aadB64 = message.aadB64,
                                                    algorithm = message.algorithm ?: "AES-256-GCM"
                                                )
                                            )
                                        }.getOrElse { "FED RAID INCOMING - Entschluesselung fehlgeschlagen" }
                                    } else {
                                        message.body
                                    }
                                    Text(message.senderName, color = MaterialTheme.colorScheme.secondary)
                                    Text(resolvedBody, color = MaterialTheme.colorScheme.onSurface)
                                    Text(message.timestampLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    ModHammerButton(
                                        contentId = "${thread.id}:${message.id}",
                                        contentType = "dm",
                                        currentUser = user,
                                        reportedUsername = message.senderName
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = uiState.draft,
                        onValueChange = viewModel::updateDraft,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("GIF, Smiley oder Foto-Link senden") }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showReactionPicker = true }) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = "Reaction Picker",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Button(onClick = {
                            val encryptedPayload = selectedThread.id.let { threadId ->
                                if (uiState.draft.isBlank()) {
                                    null
                                } else {
                                    runCatching {
                                        e2eeService.encryptMessage(
                                            roomId = threadId,
                                            peerId = user.id,
                                            message = uiState.draft
                                        )
                                    }.getOrNull()
                                }
                            }
                            if (!viewModel.sendMessage(user, encryptedPayload)) {
                                showLoginOverlay = true
                            } else {
                                dmFxTrigger += 1
                            }
                        }) {
                            Text("Senden")
                        }
                    }
                }
            }
        }

        CommentDmFxOverlay(
            newEventTrigger = dmFxTrigger,
            modifier = Modifier.fillMaxSize()
        )

        ActiveReactionOverlay(
            reactionKey = activeReaction,
            modifier = Modifier.fillMaxSize(),
            onFinished = { activeReaction = null }
        )

        ReactionPickerSheet(
            visible = showReactionPicker,
            onDismiss = { showReactionPicker = false },
            onReactionSelected = { key ->
                activeReaction = key
                dmFxTrigger += 1
            }
        )

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "DMs, Archivieren und Nachrichten schicken sind hinter dem Login-Gate.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}