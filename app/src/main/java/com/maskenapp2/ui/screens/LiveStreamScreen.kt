package com.maskenapp2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.LiveGift
import com.maskenapp2.data.model.LiveGiftCatalog
import com.maskenapp2.data.model.LiveGiftFxSpec
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.feature.moderation.ModHammerButton
import com.maskenapp2.security.SecureRuntimeState
import com.maskenapp2.security.live.LiveSecurityPolicy
import com.maskenapp2.ui.design.QuantumProtectionBanner
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import android.os.SystemClock

@Composable
fun LiveStreamScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit,
    onSoundTrigger: (String) -> Unit = {}
) {
    val gifts by MaskenRepository.gifts.collectAsStateWithLifecycle()
    val liveSecurityPolicy = remember { LiveSecurityPolicy(SecureRuntimeState.quantumKeyManager) }
    val liveSecurityEnvelope = remember(user.id) {
        liveSecurityPolicy.createOfferEnvelope(
            roomId = "live-main-room",
            peerId = user.id,
            sdp = "v=0\no=masken 0 0 IN IP4 127.0.0.1"
        )
    }
    val audio = rememberLiveGiftAudioEngine()
    var showLoginOverlay by remember { mutableStateOf(false) }
    var activeGift by remember { mutableStateOf<LiveGiftFxSpec?>(null) }
    var selectedGift by remember { mutableStateOf(LiveGiftCatalog.allFxSpecs.first()) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var comboMultiplier by remember { mutableIntStateOf(1) }
    var comboAnnouncement by remember { mutableStateOf<String?>(null) }
    var lastGiftAtMs by remember { mutableStateOf(0L) }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                QuantumProtectionBanner("QUANTUM-PROTECTED LIVE")
            }

            item {
                SectionCard(title = "Masken-App LiveStream | Semis XLR-Kabel") {
                    Text("Gift-Hotbar mit 24 Animationen. Neon-Pink trifft Giftgruen, Mafia-Rauschen volle Leitung.")
                    Text("Aktiver Combo-Multiplikator: x$comboMultiplier", color = Color(0xFF00FF9F), fontWeight = FontWeight.ExtraBold)
                    Text("Combo-Streak: $comboStreak", color = Color(0xFFFFE15A), fontWeight = FontWeight.Bold)
                    Text("DTLS: ${liveSecurityEnvelope.dtlsPolicy}")
                    Text("Insertable E2EE: ${if (liveSecurityEnvelope.insertableStreamsE2ee) "ON" else "OFF"}")
                    Text("PQ-Hybrid: ${if (liveSecurityEnvelope.pqHybridEnabled) "ON" else "OFF"}")
                    ModHammerButton(
                        contentId = "live-main-room",
                        contentType = "live",
                        currentUser = user,
                        reportedUsername = "@semis_xlr_kabel"
                    )
                }
            }

            item {
                SectionCard(title = "Gift Hotbar (20-35 Range erfuellt)") {
                    GiftHotbar(gifts = gifts, onGiftTap = { gift ->
                        if (!MaskenRepository.sendGift(user, gift)) {
                            showLoginOverlay = true
                            return@GiftHotbar
                        }
                        LiveGiftCatalog.byId(gift.id)?.let { fx ->
                            val now = SystemClock.elapsedRealtime()
                            comboStreak = if (now - lastGiftAtMs <= 2200L) comboStreak + 1 else 1
                            comboMultiplier = when {
                                comboStreak >= 10 -> 10
                                comboStreak >= 5 -> 5
                                comboStreak >= 2 -> 2
                                else -> 1
                            }
                            comboAnnouncement = when (comboMultiplier) {
                                10 -> "X10 APOKALYPSE-COMBO: LEITUNG BRENNT"
                                5 -> "X5 BOSS-COMBO: KABELKERN IM ROTEN BEREICH"
                                2 -> "X2 DRUCKPHASE: COMMUNITY DREHT HOCH"
                                else -> null
                            }
                            lastGiftAtMs = now
                            activeGift = fx
                            selectedGift = fx
                            audio.play(fx.gift.soundTrigger)
                            onSoundTrigger(fx.gift.soundTrigger)
                        }
                    })
                }
            }

            item {
                SectionCard(title = "Ultra-Details je Geschenk") {
                    FxSpecDetails(spec = selectedGift)
                }
            }
        }

        GiftExplosionOverlay(
            spec = activeGift,
            comboMultiplier = comboMultiplier,
            onAnimationEnd = { activeGift = null }
        )

        ComboAnnouncementOverlay(message = comboAnnouncement)

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Live-Geschenke im Guest-Modus gesperrt. Login und dann Kabel-Feuer.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}

@Composable
private fun GiftHotbar(gifts: List<LiveGift>, onGiftTap: (LiveGift) -> Unit) {
    val pulse = rememberInfiniteTransition(label = "giftHotbarPulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "giftHotbarAlpha"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(gifts, key = { it.id }) { gift ->
            Button(
                onClick = { onGiftTap(gift) },
                modifier = Modifier.alpha(alpha)
            ) {
                Text("${gift.name} | ${gift.coinCost}c | ${gift.durationSeconds}s")
            }
        }
    }
}

@Composable
private fun FxSpecDetails(spec: LiveGiftFxSpec) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${spec.gift.name} • ${spec.gift.coinCost} Coins • ${spec.gift.durationSeconds}s", fontWeight = FontWeight.ExtraBold)
        Text("Visual: ${spec.visualTheme}")
        Text("Partikel: ${spec.particlePlan}")
        Text("Glitch: ${spec.glitchPlan}")
        Text("Screen-Shake: ${spec.shakePlan}")
        Text("Szene: ${spec.sceneCallout}", color = Color(0xFFFFE15A), fontWeight = FontWeight.Bold)
        Text("Sound-Trigger: ${spec.gift.soundTrigger}", color = Color(0xFFFF00AA))
        Text("Lottie-Asset: ${spec.lottieAssetPath}", color = Color(0xFF00FF9F))
        spec.stages.forEach { stage ->
            Text("${stage.startMs}ms-${stage.endMs}ms | ${stage.action}")
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF111111)
        ) {
            Text(
                text = spec.lottieJsonSuggestion,
                modifier = Modifier.padding(10.dp).heightIn(max = 210.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFBFFFE9),
                overflow = TextOverflow.Ellipsis,
                maxLines = 18
            )
        }
    }
}

@Composable
private fun GiftExplosionOverlay(
    spec: LiveGiftFxSpec?,
    comboMultiplier: Int,
    onAnimationEnd: () -> Unit
) {
    AnimatedVisibility(visible = spec != null) {
        if (spec == null) return@AnimatedVisibility

        val composition by rememberLottieComposition(LottieCompositionSpec.Asset(spec.lottieAssetPath))
        animateLottieCompositionAsState(
            composition = composition,
            isPlaying = true,
            iterations = 1,
            speed = 1f,
            restartOnPlay = true
        )

        val shake = remember(spec.gift.id) { Animatable(0f) }
        LaunchedEffect(spec.gift.id, comboMultiplier) {
            val amplitude = (spec.gift.coinCost / 70f).coerceIn(2f, 24f) * comboMultiplier.coerceAtMost(10)
            repeat(7) {
                shake.animateTo(amplitude, tween(34))
                shake.animateTo(-amplitude, tween(34))
            }
            shake.animateTo(0f, tween(70))
            delay((spec.gift.durationSeconds * 1000).toLong())
            onAnimationEnd()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shake.value.roundToInt(), 0) }
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x66FF00AA), Color(0x3300FF9F), Color(0x15000000))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xD90B0B0B)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(spec.gift.name, color = Color(0xFFFF00AA), fontWeight = FontWeight.ExtraBold)
                    Text("${spec.gift.coinCost} Coins | ${spec.gift.effectLabel}", color = Color.White)
                    Text(spec.sceneCallout, color = Color(0xFFFFE15A), fontWeight = FontWeight.Bold)
                    Text("${spec.gift.durationSeconds}s Shock-Window", color = Color(0xFF00FF9F))
                    Text("Combo x$comboMultiplier", color = Color(0xFFFFE15A), fontWeight = FontWeight.Black)
                    LottieAnimation(
                        composition = composition,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComboAnnouncementOverlay(message: String?) {
    var visibleMessage by remember(message) { mutableStateOf(message) }

    LaunchedEffect(message) {
        visibleMessage = message
        if (!message.isNullOrBlank()) {
            delay(1400)
            visibleMessage = null
        }
    }

    AnimatedVisibility(visible = !visibleMessage.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 34.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(color = Color(0xEE111111), shape = RoundedCornerShape(16.dp)) {
                Text(
                    text = visibleMessage ?: "",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    color = Color(0xFFFF00AA),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
