package com.maskenapp2.ui.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — FEED DOUBLE-TAP EFFECT
//  Neon-Pink Herz → Pirate-Clown-Maske → Glitch-Fade + Partikel-Trail
//  80 kleine Masken zerplatzen aus dem Herz
// ──────────────────────────────────────────────────────────────────────────

/**
 * Wrapper für einen TikTok-Style Post-Container.
 * Wrapping this around any post enables the double-tap-to-like animation.
 */
@Composable
fun DoubleTapLikeWrapper(
    modifier: Modifier = Modifier,
    onLike: () -> Unit = {},
    content: @Composable () -> Unit
) {
    var tapCount by remember { mutableStateOf(0) }
    var lastTap  by remember { mutableStateOf(0L) }
    var showHeart by remember { mutableStateOf(false) }
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    var particleBursts by remember { mutableStateOf<List<ParticleBurstConfig>>(emptyList()) }

    LaunchedEffect(showHeart) {
        if (!showHeart) return@LaunchedEffect
        delay(1200)
        // Trigger 80-heart-particle burst
        particleBursts = listOf(
            doubleTapHeartBurst(tapPosition)
        )
        delay(600)
        showHeart = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val now = System.currentTimeMillis()
                    tapPosition = offset
                    if (now - lastTap < 350) {
                        // Double tap!
                        showHeart = true
                        onLike()
                        tapCount = 0
                    } else {
                        tapCount++
                    }
                    lastTap = now
                }
            }
    ) {
        content()

        // Particle burst layer
        if (particleBursts.isNotEmpty()) {
            ParticleCanvas(
                bursts = particleBursts,
                modifier = Modifier.fillMaxSize(),
                onAllDead = { particleBursts = emptyList() }
            )
        }

        // Heart → Mask animation
        AnimatedVisibility(
            visible = showHeart,
            enter = scaleIn(tween(180, easing = FastOutSlowInEasing)) + fadeIn(tween(120)),
            exit  = scaleOut(tween(200)) + fadeOut(tween(350)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            HeartToMaskAnimation(
                modifier = Modifier.size(180.dp)
            )
        }
    }
}

/**
 * Das Herz, das sich in eine Pirate-Clown-Maske verwandelt.
 * Phase 0→0.5: Neon-Pink Herz skaliert auf
 * Phase 0.5→1: Übergang zu Maske + Glitch-Fade
 */
@Composable
private fun HeartToMaskAnimation(modifier: Modifier = Modifier) {
    val phase = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        phase.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (phase.value < 0.55f) {
            // Show pulsing neon heart
            val heartScale = if (phase.value < 0.3f) {
                phase.value / 0.3f
            } else {
                1f + (1f - (phase.value - 0.3f) / 0.25f) * 0.2f
            }
            NeonHeartCanvas(
                modifier = Modifier
                    .size(160.dp)
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                    }
            )
        } else {
            // Transition to mask with glitch
            val maskAlpha = ((phase.value - 0.55f) / 0.45f).coerceIn(0f, 1f)
            val glitchIntensity = (1f - maskAlpha) * 2f
            PirateClownMask(
                modifier = Modifier
                    .size(160.dp)
                    .graphicsLayer { alpha = maskAlpha },
                size = 160.dp,
                pulsate = false,
                glitch = phase.value < 0.85f,
                showBloodDrip = false
            )
        }
    }
}

@Composable
private fun NeonHeartCanvas(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f * 1.1f

        // Outer glow
        drawCircle(
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                colors = listOf(NeonPinkParticle.copy(alpha = 0.4f), androidx.compose.ui.graphics.Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(cx, cy),
                radius = w * 0.7f
            ),
            radius = w * 0.7f,
            center = androidx.compose.ui.geometry.Offset(cx, cy),
            blendMode = androidx.compose.ui.graphics.BlendMode.Screen
        )

        // Heart path
        val heartPath = androidx.compose.ui.graphics.Path().apply {
            val s = w * 0.38f
            moveTo(cx, cy + s * 0.8f)
            cubicTo(cx - s * 1.5f, cy - s * 0.3f, cx - s * 1.5f, cy - s * 1.2f, cx, cy - s * 0.5f)
            cubicTo(cx + s * 1.5f, cy - s * 1.2f, cx + s * 1.5f, cy - s * 0.3f, cx, cy + s * 0.8f)
        }

        // Glow heart
        drawPath(
            heartPath,
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                colors = listOf(NeonPinkParticle, NeonPinkParticle.copy(alpha = 0.5f)),
                center = androidx.compose.ui.geometry.Offset(cx, cy),
                radius = w * 0.5f
            )
        )

        // Highlight
        drawPath(
            heartPath,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )
    }
}
