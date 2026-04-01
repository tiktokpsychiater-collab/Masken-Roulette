package com.maskenapp2.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.VideoCameraFront
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.LiveGift
import com.maskenapp2.data.model.StatsSnapshot
import com.maskenapp2.data.repository.MaskenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LiveUiState(
    val gifts: List<LiveGift> = emptyList(),
    val stats: StatsSnapshot? = null,
    val title: String = "Mafia-Fuck Live Session",
    val description: String = "Kabel-Masken-Mixer mit zwei Leitungen und giftgruenem FaceMesh-Glow.",
    val maskA: Float = 0.60f,
    val maskB: Float = 0.35f,
    val coHosting: Boolean = true
)

class LiveViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LiveUiState())
    val uiState: StateFlow<LiveUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            MaskenRepository.gifts.collect { gifts ->
                _uiState.update { it.copy(gifts = gifts) }
            }
        }
        viewModelScope.launch {
            MaskenRepository.stats.collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value) }
    fun updateMaskA(value: Float) = _uiState.update { it.copy(maskA = value) }
    fun updateMaskB(value: Float) = _uiState.update { it.copy(maskB = value) }
    fun toggleCoHosting(value: Boolean) = _uiState.update { it.copy(coHosting = value) }
    fun randomizeMasks() = _uiState.update { it.copy(maskA = Math.random().toFloat(), maskB = Math.random().toFloat()) }
    fun sendGift(user: SessionUser, gift: LiveGift): Boolean = MaskenRepository.sendGift(user, gift)
}

@Composable
fun CameraLiveScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit,
    viewModel: LiveViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var showLoginOverlay by remember { mutableStateOf(false) }
    val liveChat = remember {
        mutableStateListOf(
            "Semis XLR-Kabel joined den Co-Host Slot.",
            "toxische_zange wirft 90 Coins in den Mixer.",
            "neon_cutter spammt #kabellive im Chat."
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (hasCameraPermission) {
                LiveCameraPreview(modifier = Modifier.fillMaxWidth().height(260.dp))
            } else {
                SectionCard(title = "Kamera freischalten") {
                    Text("Live braucht Zugriff auf die Frontkamera fuer Kabel-Masken und Overlay-Mixer.")
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Icon(Icons.Default.VideoCameraFront, contentDescription = null)
                        Text("Kamera erlauben")
                    }
                }
            }

            SectionCard(title = "Live-Studio") {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::updateTitle,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Titel") }
                )
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = viewModel::updateDescription,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Beschreibung") }
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Co-Hosting")
                    Switch(checked = uiState.coHosting, onCheckedChange = viewModel::toggleCoHosting)
                    Button(onClick = viewModel::randomizeMasks) {
                        Icon(Icons.Default.Casino, contentDescription = null)
                        Text("Random")
                    }
                }
                Text("Maske A: ${(uiState.maskA * 100).toInt()}%")
                Slider(value = uiState.maskA, onValueChange = viewModel::updateMaskA)
                Text("Maske B: ${(uiState.maskB * 100).toInt()}%")
                Slider(value = uiState.maskB, onValueChange = viewModel::updateMaskB)
                Text("MediaPipe FaceMesh ist als Dependency verdrahtet; die Preview nutzt bereits den dualen Kabel-Masken-Mix als UI-Layer.")
            }

            SectionCard(title = "Gifts + Leaderboard") {
                GiftRow(
                    gifts = uiState.gifts,
                    onGiftTap = { gift ->
                        if (!viewModel.sendGift(user, gift)) {
                            showLoginOverlay = true
                        } else {
                            liveChat.add(0, "${user.nickname} hat ${gift.name} fuer ${gift.coinCost} Coins gezuendet.")
                        }
                    }
                )
                Text("Top-Viewer", style = MaterialTheme.typography.titleLarge)
                uiState.stats?.whoWatched?.forEach { stat ->
                    Text("${stat.viewerName}: ${stat.watchMinutes} Min, FYP ${stat.forYouBoost}%")
                }
            }

            SectionCard(title = "Live-Chat") {
                LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liveChat) { entry ->
                        Text(entry, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Live teilnehmen, Gifts senden und Co-Host Slots claimen geht nur nach Login.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}

@Composable
private fun GiftRow(gifts: List<LiveGift>, onGiftTap: (LiveGift) -> Unit) {
    val pulse = rememberInfiniteTransition(label = "giftPulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "giftAlpha"
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(gifts, key = { it.id }) { gift ->
            Button(onClick = { onGiftTap(gift) }, modifier = Modifier.alpha(alpha)) {
                Text("${gift.name} • ${gift.coinCost}")
            }
        }
    }
}

@Composable
private fun LiveCameraPreview(modifier: Modifier = Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current

    Box(modifier = modifier.background(Color.Black, RoundedCornerShape(28.dp))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE

                    val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
                    cameraProviderFuture.addListener(
                        {
                            val provider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = surfaceProvider
                            }

                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_FRONT_CAMERA,
                                preview
                            )
                        },
                        ContextCompat.getMainExecutor(viewContext)
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0x55FF00AA), Color(0x4400FF9F))
                    )
                )
        )

        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            XlrTag(label = "FaceMesh ON")
            XlrTag(label = "2x Kabel-Masken", icon = Icons.Default.Groups)
        }
    }
}