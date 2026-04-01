package com.maskenapp2.ui.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — LIVE GIFT OVERLAY SYSTEM
//  5 Stufen: Small (50P) | Medium (120P) | Bomb (300P+shake) | Mega | Ultra
//  Pirate-Clown fliegt über Stream, explodiert, hinterlässt Hate-Text
// ──────────────────────────────────────────────────────────────────────────

enum class GiftLevel {
    SMALL,      // 50  Partikel
    MEDIUM,     // 120 Partikel
    BOMB,       // 300 Partikel + Screen-Shake
    MEGA_BOMB,  // Maske bleibt 3s + lacht + 400 Partikel
    ULTRA       // Alles + screen-fill + "HATE ACCEPTED"
}

private val giftMessages = mapOf(
    GiftLevel.SMALL     to "GIFT ACCEPTED",
    GiftLevel.MEDIUM    to "FICK DICH, LAPPEN",
    GiftLevel.BOMB      to "HATE ACCEPTED – FICK DICH",
    GiftLevel.MEGA_BOMB to "MEGA-FICK – DANKE BRUDER",
    GiftLevel.ULTRA     to "ULTRA-HATE 💀 DU BIST ERLEDIGT"
)

private val giftColors = mapOf(
    GiftLevel.SMALL     to listOf(NeonPinkParticle, ToxicGreenParticle),
    GiftLevel.MEDIUM    to listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed),
    GiftLevel.BOMB      to listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed, GlitchWhite),
    GiftLevel.MEGA_BOMB to listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed, GlitchWhite, Color(0xFFFFEE00)),
    GiftLevel.ULTRA     to listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed, GlitchWhite, Color(0xFFFFEE00), Color(0xFFAA00FF))
)

private val particleCounts = mapOf(
    GiftLevel.SMALL     to 50,
    GiftLevel.MEDIUM    to 120,
    GiftLevel.BOMB      to 300,
    GiftLevel.MEGA_BOMB to 400,
    GiftLevel.ULTRA     to 500
)

/**
 * Live-Gift Overlay – hängt über dem Stream-Content.
 * Triggert je nach Level verschiedene Effekte.
 */
@Composable
fun LiveGiftOverlay(
    visible: Boolean,
    level: GiftLevel,
    giftCount: Int = 1,
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    var maskVisible    by remember { mutableStateOf(false) }
    var particleBursts by remember { mutableStateOf<List<ParticleBurstConfig>>(emptyList()) }
    var showText       by remember { mutableStateOf(false) }
    var screenShake    by remember { mutableStateOf(false) }
    val maskFlyX       = remember { Animatable(-200f) }
    val maskFlyY       = remember { Animatable(200f) }
    val maskScale      = remember { Animatable(0f) }

    LaunchedEffect(visible, level) {
        if (!visible) { maskVisible = false; return@LaunchedEffect }

        val pCount = (particleCounts[level] ?: 50) * giftCount.coerceAtMost(3)
        val colors = giftColors[level] ?: listOf(NeonPinkParticle)

        when (level) {
            GiftLevel.SMALL -> {
                maskScale.snapTo(0f)
                maskVisible = true
                maskScale.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
                delay(800)
                triggerParticles(pCount, Offset(540f, 960f), colors) { particleBursts = it }
                delay(600)
                maskVisible = false
                showText = false
                onComplete()
            }
            GiftLevel.MEDIUM -> {
                maskVisible = true
                maskScale.snapTo(0f)
                maskScale.animateTo(1.2f, tween(250, easing = FastOutSlowInEasing))
                maskScale.animateTo(1.0f, tween(150))
                delay(1000)
                triggerParticles(pCount, Offset(540f, 960f), colors) { particleBursts = it }
                showText = true
                delay(1200)
                maskVisible = false
                showText = false
                onComplete()
            }
            GiftLevel.BOMB -> {
                screenShake = true
                maskVisible = true
                maskScale.snapTo(0f)
                maskScale.animateTo(1.4f, tween(200, easing = FastOutSlowInEasing))
                maskScale.animateTo(1.0f, spring(dampingRatio = 0.3f))
                delay(800)
                triggerParticles(pCount, Offset(540f, 960f), colors) { particleBursts = it }
                showText = true
                delay(1500)
                screenShake = false
                maskVisible = false
                showText = false
                onComplete()
            }
            GiftLevel.MEGA_BOMB -> {
                screenShake = true
                maskVisible = true
                maskScale.snapTo(0f)
                maskScale.animateTo(1.6f, tween(300, easing = FastOutSlowInEasing))
                maskScale.animateTo(1.0f, spring(dampingRatio = 0.25f, stiffness = 300f))
                delay(3000) // Maske bleibt 3s und lacht
                triggerParticles(pCount, Offset(540f, 960f), colors) { particleBursts = it }
                showText = true
                delay(2000)
                screenShake = false
                maskVisible = false
                showText = false
                onComplete()
            }
            GiftLevel.ULTRA -> {
                screenShake = true
                maskVisible = true
                maskScale.snapTo(0f)
                maskScale.animateTo(2.0f, tween(400, easing = FastOutSlowInEasing))
                maskScale.animateTo(1.0f, spring(dampingRatio = 0.2f, stiffness = 200f))
                delay(3000)
                // Multiple burst waves
                repeat(3) { wave ->
                    val waveOffset = Offset(
                        540f + (wave - 1) * 200f,
                        960f + (wave % 2) * 100f
                    )
                    triggerParticles(pCount / 3, waveOffset, colors) { particleBursts = it }
                    delay(200)
                }
                showText = true
                delay(2500)
                screenShake = false
                maskVisible = false
                showText = false
                onComplete()
            }
        }
    }

    val shakeModifier = rememberScreenShake(
        active = screenShake,
        magnitude = when(level) {
            GiftLevel.BOMB      -> 14f
            GiftLevel.MEGA_BOMB -> 20f
            GiftLevel.ULTRA     -> 28f
            else                -> 6f
        },
        durationMs = 500
    )

    Box(modifier = modifier.fillMaxSize().then(shakeModifier)) {
        // Particle layer
        if (particleBursts.isNotEmpty()) {
            ParticleCanvas(
                bursts = particleBursts,
                modifier = Modifier.fillMaxSize(),
                onAllDead = { particleBursts = emptyList() }
            )
        }

        // Mask floating
        AnimatedVisibility(
            visible = maskVisible,
            enter = scaleIn(tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
            exit  = scaleOut(tween(200)) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = maskScale.value
                    scaleY = maskScale.value
                },
                contentAlignment = Alignment.Center
            ) {
                PirateClownMask(
                    size = when(level) {
                        GiftLevel.SMALL     -> 100.dp
                        GiftLevel.MEDIUM    -> 140.dp
                        GiftLevel.BOMB      -> 180.dp
                        GiftLevel.MEGA_BOMB -> 220.dp
                        GiftLevel.ULTRA     -> 260.dp
                    },
                    pulsate = level >= GiftLevel.MEDIUM,
                    showBloodDrip = level >= GiftLevel.BOMB,
                    glitch = level >= GiftLevel.BOMB
                )
            }
        }

        // Hate-Text
        AnimatedVisibility(
            visible = showText,
            enter = scaleIn(spring(dampingRatio = 0.4f)) + fadeIn(tween(150)),
            exit  = fadeOut(tween(400)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)
        ) {
            val msg = giftMessages[level] ?: "GIFT ACCEPTED"
            val col = when(level) {
                GiftLevel.BOMB, GiftLevel.MEGA_BOMB, GiftLevel.ULTRA -> NeonPinkParticle
                else -> ToxicGreenParticle
            }
            Text(
                text = msg,
                color = col,
                fontWeight = FontWeight.Black,
                fontSize = when(level) {
                    GiftLevel.SMALL  -> 18.sp
                    GiftLevel.MEDIUM -> 22.sp
                    GiftLevel.BOMB   -> 26.sp
                    else             -> 30.sp
                },
                textAlign = TextAlign.Center
            )
        }

        // Icon-Repeat für ULTRA (Mini-Masken-Regen)
        if (level == GiftLevel.ULTRA && maskVisible) {
            GiftIconRain(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun GiftIconRain(modifier: Modifier) {
    val density = LocalDensity.current
    val iconCount = 12
    Box(modifier = modifier) {
        repeat(iconCount) { i ->
            val startX = (i * 90f + Random.nextFloat() * 60f)
            val animY = remember { Animatable(-50f) }
            LaunchedEffect(Unit) {
                delay(i * 80L)
                animY.animateTo(1300f, tween(1500 + i * 100, easing = LinearEasing))
            }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = with(density) { startX.dp.roundToPx() },
                            y = animY.value.toInt()
                        )
                    }
                    .size(32.dp)
            ) {
                AnimatedMaskIcon(size = 32.dp)
            }
        }
    }
}

private fun triggerParticles(
    count: Int,
    center: Offset,
    colors: List<Color>,
    onBursts: (List<ParticleBurstConfig>) -> Unit
) {
    onBursts(
        listOf(
            ParticleBurstConfig(
                count  = count,
                center = center,
                colors = colors,
                type   = ParticleType.NEON_SPARK,
                shape  = BurstShape.RADIAL,
                maxSpeed = 20f,
                maxSize  = 10f,
                gravity  = 0.4f
            )
        )
    )
}
