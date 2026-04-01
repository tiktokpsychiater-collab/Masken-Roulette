package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — PROFILE HEADER ANIMATION
//  Maske rotiert langsam | Tap → Hart-Glitch + Stats-CounterUp
//  5x Tap → Mafia-Mode (blood-red + 8s)
//  Verify-Animation: Krone aus 150 Partikeln
// ──────────────────────────────────────────────────────────────────────────

/**
 * Animierter Profil-Header mit rotierender Maske, Glow-Aura und Stats.
 */
@Composable
fun ProfileHeaderAnimation(
    username: String = "MaskenfickerPro",
    followerCount: Long = 420_000L,
    likeCount: Long = 6_900_000L,
    isVerified: Boolean = true,
    modifier: Modifier = Modifier,
    onMafiaMode: (() -> Unit)? = null
) {
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTap  by remember { mutableStateOf(0L) }
    var mafiaMode by remember { mutableStateOf(false) }
    var glitching by remember { mutableStateOf(false) }
    var particleBursts by remember { mutableStateOf<List<ParticleBurstConfig>>(emptyList()) }
    var showVerifyBurst by remember { mutableStateOf(false) }

    // Slow rotation of mask
    val inf = rememberInfiniteTransition(label = "profileRot")
    val slowRot by inf.animateFloat(
        initialValue = -5f,
        targetValue  = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "maskRot"
    )

    // Aura pulse
    val auraPulse by inf.animateFloat(
        initialValue = 0.6f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    // Stats CounterUp
    val displayFollowers = remember { Animatable(0f) }
    val displayLikes     = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        displayFollowers.animateTo(followerCount.toFloat(), tween(1400, easing = FastOutSlowInEasing))
        displayLikes.animateTo(likeCount.toFloat(), tween(1600, easing = FastOutSlowInEasing))
    }

    // Mafia-Mode timer
    LaunchedEffect(mafiaMode) {
        if (!mafiaMode) return@LaunchedEffect
        onMafiaMode?.invoke()
        delay(8000)
        mafiaMode = false
        tapCount = 0
    }

    // Verify burst
    LaunchedEffect(showVerifyBurst) {
        if (!showVerifyBurst) return@LaunchedEffect
        particleBursts = listOf(verifyPartikleBurst(Offset(540f, 400f)))
        delay(2000)
        showVerifyBurst = false
        particleBursts = emptyList()
    }

    val accentColor = if (mafiaMode) Color(0xFFCC0020) else NeonPinkParticle
    val auraColor   = if (mafiaMode) Color(0xFF880011) else accentColor

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black, Color(0xFF0A0A0A))
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // MASK AVATAR
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .pointerInput(mafiaMode) {
                    detectTapGestures {
                        val now = System.currentTimeMillis()
                        tapCount = if (now - lastTap < 500) tapCount + 1 else 1
                        lastTap = now
                        glitching = true

                        if (tapCount >= 5) {
                            mafiaMode = true
                            tapCount = 0
                        }
                    }
                }
        ) {
            // Aura glow
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                auraColor.copy(alpha = auraPulse * 0.5f),
                                Color.Transparent
                            ),
                            radius = 260f
                        )
                    )
            )

            // Rotating mask
            PirateClownMask(
                modifier = Modifier.graphicsLayer {
                    rotationZ = slowRot
                    if (mafiaMode) rotationY = slowRot * 4f
                },
                size = 100.dp,
                pulsate = true,
                glitch = glitching || mafiaMode,
                showBloodDrip = mafiaMode,
                eyeGlowColor = accentColor
            )

            // Verified badge
            if (isVerified) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ToxicGreenParticle)
                        .border(2.dp, Color.Black, CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures { showVerifyBurst = true }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }

        // Reset glitch after short delay
        LaunchedEffect(glitching) {
            if (!glitching) return@LaunchedEffect
            delay(300)
            glitching = false
        }

        Spacer(Modifier.height(8.dp))

        // Username
        Text(
            text = "@$username",
            color = if (mafiaMode) Color(0xFFFF3333) else NeonPinkParticle,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(4.dp))

        // Mafia Mode tag
        if (mafiaMode) {
            Text(
                text = "⚰ MAFIA-MODE AKTIV ⚰",
                color = Color(0xFFCC0020),
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(4.dp))
        }

        // Stats row
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatPill(
                label = "MASKENFICKER",
                value = formatCount(displayFollowers.value.toLong()),
                color = accentColor
            )
            Spacer(Modifier.width(16.dp))
            StatPill(
                label = "HATE",
                value = formatCount(displayLikes.value.toLong()),
                color = ToxicGreenParticle
            )
        }

        // Particle overlay for verify
        if (particleBursts.isNotEmpty()) {
            Box(Modifier.size(200.dp, 100.dp)) {
                ParticleCanvas(
                    bursts = particleBursts,
                    modifier = Modifier.matchParentSize(),
                    onAllDead = { particleBursts = emptyList() }
                )
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp
        )
        Text(
            text = label,
            color = color.copy(alpha = 0.7f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

private fun formatCount(n: Long): String = when {
    n >= 1_000_000 -> String.format("%.1fM", n / 1_000_000f)
    n >= 1_000     -> String.format("%.1fK", n / 1_000f)
    else           -> n.toString()
}
