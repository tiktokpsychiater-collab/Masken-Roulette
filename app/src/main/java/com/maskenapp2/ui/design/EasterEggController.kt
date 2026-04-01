package com.maskenapp2.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — EASTER EGG CONTROLLER
//  3x Logo-Tap → 5s Full-Screen Glitch Mode
//  5x Profil-Tap → 8s Mafia-Mode (blood-red)
//  Logo-State → GlobalGlitchOverlay
// ──────────────────────────────────────────────────────────────────────────

/**
 * Wrapper für das App-Logo – bei 3x schnellem Tap → 5s Glitch Mode.
 */
@Composable
fun EasterEggLogoWrapper(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var tapCount   by remember { mutableIntStateOf(0) }
    var lastTapMs  by remember { mutableStateOf(0L) }
    var glitchActive by remember { mutableStateOf(false) }

    LaunchedEffect(glitchActive) {
        if (!glitchActive) return@LaunchedEffect
        delay(5000)
        glitchActive = false
        tapCount = 0
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures {
                    val now = System.currentTimeMillis()
                    tapCount = if (now - lastTapMs < 400) tapCount + 1 else 1
                    lastTapMs = now
                    if (tapCount >= 3) {
                        glitchActive = true
                    }
                }
            }
            .then(
                if (glitchActive) Modifier.fullScreenGlitchMode(active = true, onFinished = {})
                else Modifier
            )
    ) {
        content()
    }
}

/**
 * Global Glitch Overlay – hängt auf Root-Ebene der App.
 * Leichte Scanlines (5% opacity) alle 1.8s auf allen Screens.
 * Bei Aktivierung: volle Intensität.
 */
@Composable
fun GlobalGlitchOverlay(
    isActive: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .backgroundScanlineGlitch(
                opacityPercent = if (isActive) 0.25f else 0.05f,
                intervalMs = if (isActive) 400 else 1800
            )
            .then(
                if (isActive) Modifier.hardGlitch(active = true, intensity = 1.5f)
                else Modifier
            )
    ) {
        content()
    }
}

/**
 * Level-Up / Verify Animations bei Verifizierung.
 * Maske bekommt neon-Krone aus 150 Partikeln + Crown-Glow.
 */
@Composable
fun LevelUpVerifyEffect(
    trigger: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var particleBursts by remember { mutableStateOf<List<ParticleBurstConfig>>(emptyList()) }

    LaunchedEffect(trigger) {
        if (!trigger) return@LaunchedEffect
        // Crown particle burst
        particleBursts = listOf(
            androidx.compose.ui.geometry.Offset(540f, 400f).let { center ->
                ParticleBurstConfig(
                    count = 150,
                    center = center,
                    colors = listOf(
                        androidx.compose.ui.graphics.Color(0xFFFFEE00),
                        ToxicGreenParticle,
                        NeonPinkParticle
                    ),
                    type = ParticleType.NEON_SPARK,
                    shape = BurstShape.CONE_UP,
                    coneAngle = 90f,
                    maxSpeed = 16f,
                    maxSize = 10f,
                    gravity = -0.2f     // floats upward like crown
                )
            }
        )
        delay(2500)
        particleBursts = emptyList()
    }

    Box(modifier = modifier.fillMaxSize()) {
        content()
        if (particleBursts.isNotEmpty()) {
            ParticleCanvas(
                bursts = particleBursts,
                modifier = Modifier.fillMaxSize(),
                onAllDead = { particleBursts = emptyList() }
            )
        }
    }
}
