package com.maskenapp2.ui.design

import android.media.audiofx.Visualizer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import kotlinx.coroutines.delay
import kotlin.math.abs
import androidx.compose.ui.text.font.FontWeight

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — SOUND-REACTIVE MASK + MAFIA-MODE
//  Masken-Pulse stärker bei Mic-Input ("Hate-Volume")
//  5x Profil-Tap → Mafia-Mode (blood-red 8s)
//  Visualizer API für realtime amplitude
// ──────────────────────────────────────────────────────────────────────────

/**
 * Sound-Reactive PirateClownMask – pulsiert stärker bei Mic/Audio Input.
 * Nutzt Android AudioRecord-Amplitude-Level oder Visualizer (wenn audioSessionId bekannt).
 * Fallback: nutzt einen fakeAmplitude-Parameter für Tests ohne Mic.
 */
@Composable
fun SoundReactiveMask(
    modifier: Modifier = Modifier,
    audioSessionId: Int = 0,    // 0 = kein Visualizer, nutzt fakeAmplitude
    fakeAmplitude: Float = 0f,  // 0..1, für Testing ohne Mic
    maskSize: androidx.compose.ui.unit.Dp = 160.dp
) {
    var amplitude by remember { mutableFloatStateOf(0f) }
    val smoothAmplitude = remember { Animatable(0f) }

    // Visualizer Setup (nur wenn echte audioSessionId vorhanden)
    if (audioSessionId != 0) {
        DisposableEffect(audioSessionId) {
            val visualizer = try {
                Visualizer(audioSessionId).also { v ->
                    v.captureSize = Visualizer.getCaptureSizeRange()[0]
                    v.setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            vis: Visualizer, waveform: ByteArray, samplingRate: Int
                        ) {
                            // RMS calculation
                            val rms = waveform.map { abs(it.toInt()) }.average().toFloat() / 128f
                            amplitude = rms.coerceIn(0f, 1f)
                        }
                        override fun onFftDataCapture(
                            vis: Visualizer, fft: ByteArray, samplingRate: Int
                        ) {}
                    }, Visualizer.getMaxCaptureRate() / 2, true, false)
                    v.enabled = true
                }
            } catch (_: Exception) { null }
            onDispose { visualizer?.release() }
        }
    } else {
        // Use fakeAmplitude for testing
        LaunchedEffect(fakeAmplitude) {
            smoothAmplitude.animateTo(fakeAmplitude, tween(80, easing = FastOutSlowInEasing))
        }
    }

    // Smooth the amplitude for non-janky animation
    LaunchedEffect(amplitude) {
        smoothAmplitude.animateTo(amplitude, tween(60, easing = FastOutSlowInEasing))
    }

    // Pulse scale based on amplitude: 1.0 → 1.4 at max volume
    val pulseScale = 1f + smoothAmplitude.value * 0.4f

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = pulseScale
            scaleY = pulseScale
        },
        contentAlignment = Alignment.Center
    ) {
        PirateClownMask(
            size = maskSize,
            pulsate = smoothAmplitude.value < 0.1f,   // manual pulse when quiet
            glitch = smoothAmplitude.value > 0.8f      // glitch at loud audio
        )
    }
}

/**
 * Mafia-Mode wrapper – 5x Profil-Tap aktiviert blood-red Mode für 8 Sekunden.
 * Kann über mehrere Screens gebroadcastet werden via shared MafiaMode-State.
 */
@Composable
fun MafiaModeWrapper(
    isMafiaMode: Boolean,
    content: @Composable () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "mafiaFlicker")
    val flicker by inf.animateFloat(
        initialValue = 0.95f,
        targetValue  = 1.0f,
        animationSpec = infiniteRepeatable(
            tween(80, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "mafiaFlick"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isMafiaMode) Modifier
                    .graphicsLayer { alpha = flicker }
                    .backgroundScanlineGlitch(opacityPercent = 0.12f, intervalMs = 300)
                else Modifier
            )
    ) {
        content()

        // Blood-red corner vignette in Mafia-Mode
        if (isMafiaMode) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            BloodRed.copy(alpha = 0.35f)
                        ),
                        center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.9f
                    ),
                    size = size,
                    blendMode = androidx.compose.ui.graphics.BlendMode.Multiply
                )
            }
        }
    }
}

/**
 * Shareable Mask Story Card – exportierbar als PNG/MP4.
 * Zeigt animierte Maske + User-Text "Ich bin der neue Maskenficker".
 */
@Composable
fun ShareableMaskStoryCard(
    userText: String = "Ich bin der neue Maskenficker",
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "story")
    val bgPulse by inf.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bgP"
    )

    Box(
        modifier = modifier
            .size(360.dp, 640.dp)
            .then(Modifier.backgroundScanlineGlitch(0.05f, 1800)),
        contentAlignment = Alignment.Center
    ) {
        // Background neon gradient
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(
                        NeonPinkParticle.copy(alpha = bgPulse * 0.18f),
                        ToxicGreenParticle.copy(alpha = bgPulse * 0.10f),
                        androidx.compose.ui.graphics.Color.Black
                    ),
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension
                )
            )
        }

        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            PirateClownMask(size = 200.dp, pulsate = true, glitch = false)
            androidx.compose.foundation.layout.Spacer(Modifier.size(16.dp))
            DrippingNeonText(
                text = userText.uppercase(),
                fontSize = 22.sp,
                textColor = NeonPinkParticle
            )
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
            androidx.compose.material3.Text(
                text = "MASKENROULETTE.APP",
                color = ToxicGreenParticle.copy(alpha = 0.7f),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
        }
    }

    @Composable
    fun DrippingNeonText(
        text: String,
        fontSize: androidx.compose.ui.unit.TextUnit = 22.sp,
        textColor: androidx.compose.ui.graphics.Color = NeonPinkParticle,
        modifier: Modifier = Modifier
    ) {
        androidx.compose.foundation.layout.Box(modifier = modifier, contentAlignment = Alignment.Center) {
            // soft glow layers
            Text(
                text = text,
                fontSize = fontSize,
                color = textColor.copy(alpha = 0.18f),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { translationY = 4f; alpha = 0.9f }
            )
            Text(
                text = text,
                fontSize = fontSize,
                color = textColor.copy(alpha = 0.38f),
                fontWeight = FontWeight.Bold
            )

            // simple dripping decoration below text
            androidx.compose.foundation.Canvas(modifier = Modifier
                .size(width = (fontSize.value * text.length / 2).dp, height = 14.dp)
                .offset(y = (fontSize.value / 2).dp)
            ) {
                val w = size.width
                val h = size.height
                val dripW = w / (text.length.coerceAtLeast(4))
                for (i in 0 until (text.length.coerceAtLeast(4))) {
                    val left = i * dripW + dripW * 0.2f
                    val top = h * (0.2f + (i % 3) * 0.18f)
                    drawRoundRect(
                        color = textColor.copy(alpha = 0.6f),
                        topLeft = androidx.compose.ui.geometry.Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(dripW * 0.6f, h - top),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                }
            }
        }
    }
}
