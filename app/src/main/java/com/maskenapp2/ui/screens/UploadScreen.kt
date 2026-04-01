package com.maskenapp2.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.UploadDraft
import com.maskenapp2.data.repository.MaskenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UploadUiState(
    val draft: UploadDraft = UploadDraft(
        title = "Kabel-Maske im Neon-Sturm",
        description = "Semis XLR-Kabel Preview mit doppelter Leitung und trolligem Overlay.",
        location = "Neon-Bunker"
    ),
    val hashtagInput: String = "#maskenshow, #xlrkabel",
    val tagQuery: String = "semis"
)

class UploadViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun updateTitle(value: String) = _uiState.update { it.copy(draft = it.draft.copy(title = value)) }
    fun updateDescription(value: String) = _uiState.update { it.copy(draft = it.draft.copy(description = value)) }
    fun updateLocation(value: String) = _uiState.update { it.copy(draft = it.draft.copy(location = value)) }
    fun updateHashtags(value: String) = _uiState.update {
        it.copy(
            hashtagInput = value,
            draft = it.draft.copy(hashtags = value.split(',').map(String::trim).filter(String::isNotBlank))
        )
    }
    fun updateTagQuery(value: String) = _uiState.update { it.copy(tagQuery = value) }
    fun addTaggedUser(username: String) = _uiState.update {
        it.copy(draft = it.draft.copy(taggedUsers = (it.draft.taggedUsers + username).distinct()))
    }
    fun updateMusicTitle(value: String) = _uiState.update { it.copy(draft = it.draft.copy(musicTitle = value)) }
    fun updateMusicVolume(value: Float) = _uiState.update { it.copy(draft = it.draft.copy(musicVolume = value)) }
    fun updateMaskA(value: Float) = _uiState.update { it.copy(draft = it.draft.copy(maskIntensityA = value)) }
    fun updateMaskB(value: Float) = _uiState.update { it.copy(draft = it.draft.copy(maskIntensityB = value)) }
    fun setMedia(uri: String) = _uiState.update { it.copy(draft = it.draft.copy(mediaUri = uri)) }

    fun upload(user: SessionUser): Boolean = MaskenRepository.upload(_uiState.value.draft, user)
}

@Composable
fun UploadScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit,
    onUploaded: () -> Unit,
    viewModel: UploadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val suggestions = remember(uiState.tagQuery) { MaskenRepository.searchProfiles(uiState.tagQuery).take(4) }
    var showLoginOverlay by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.setMedia(it.toString()) }
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
            item {
                SectionCard(title = "Upload-Desk") {
                    OutlinedTextField(value = uiState.draft.title, onValueChange = viewModel::updateTitle, modifier = Modifier.fillMaxWidth(), label = { Text("Titel") })
                    OutlinedTextField(value = uiState.draft.description, onValueChange = viewModel::updateDescription, modifier = Modifier.fillMaxWidth(), label = { Text("Beschreibung") })
                    OutlinedTextField(value = uiState.draft.location, onValueChange = viewModel::updateLocation, modifier = Modifier.fillMaxWidth(), label = { Text("Standort") })
                    OutlinedTextField(value = uiState.hashtagInput, onValueChange = viewModel::updateHashtags, modifier = Modifier.fillMaxWidth(), label = { Text("Hashtags, komma-separiert") })
                    OutlinedTextField(value = uiState.tagQuery, onValueChange = viewModel::updateTagQuery, modifier = Modifier.fillMaxWidth(), label = { Text("User-Verlinkung suchen") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggestions.forEach { profile ->
                            AssistChip(onClick = { viewModel.addTaggedUser(profile.username) }, label = { Text("@${profile.username}") })
                        }
                    }
                    Text("Verlinkt: ${uiState.draft.taggedUsers.joinToString()}")
                }
            }

            item {
                SectionCard(title = "Musik + Maske") {
                    OutlinedTextField(value = uiState.draft.musicTitle, onValueChange = viewModel::updateMusicTitle, modifier = Modifier.fillMaxWidth(), label = { Text("Sound-Preview") })
                    Text("Lautstaerke ${(uiState.draft.musicVolume * 100).toInt()}%")
                    Slider(value = uiState.draft.musicVolume, onValueChange = viewModel::updateMusicVolume)
                    Text("Kabel-Maske A ${(uiState.draft.maskIntensityA * 100).toInt()}%")
                    Slider(value = uiState.draft.maskIntensityA, onValueChange = viewModel::updateMaskA)
                    Text("Kabel-Maske B ${(uiState.draft.maskIntensityB * 100).toInt()}%")
                    Slider(value = uiState.draft.maskIntensityB, onValueChange = viewModel::updateMaskB)
                }
            }

            item {
                SectionCard(title = "Video-Upload") {
                    Text(
                        text = if (uiState.draft.mediaUri.isBlank()) "Noch keine Datei gewaehlt." else uiState.draft.mediaUri,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {
                            if (user.isGuest) showLoginOverlay = true else mediaPicker.launch("video/*")
                        }) {
                            Text("Video waehlen")
                        }
                        Button(onClick = {
                            if (user.isGuest) showLoginOverlay = true else mediaPicker.launch("image/*")
                        }) {
                            Text("Thumbnail/Bild")
                        }
                    }
                    Text("Masken-Preview: Semis XLR-Kabel Overlay + Neon-Gruen FaceMesh-Mix")
                }
            }

            item {
                Button(
                    onClick = {
                        if (!viewModel.upload(user)) {
                            showLoginOverlay = true
                        } else {
                            onUploaded()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Upload posten")
                }
            }
        }

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Upload, User-Verlinkung und Media-Picker sind nur nach Login freigeschaltet.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}