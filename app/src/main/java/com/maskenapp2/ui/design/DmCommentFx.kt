package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — DM / COMMENT FX
//  Mini-Masken fliegen über Feed/DM bei neuem Kommentar oder Hate-DM
//  "DU LAPPEN" Text hinterlässt sich selbst + verschwindet mit Glitch
//  Spam-Limit-Break: 50 Kommentare in 10s → Bildschirm voller Mini-Masken
// ──────────────────────────────────────────────────────────────────────────

data class FlyingMask(
    val id: Int,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val rotation: Float = Random.nextFloat() * 720f - 360f,
    val scale: Float = Random.nextFloat() * 0.4f + 0.3f,
    val hateText: String = hateTexts.random(),
    val animY: Animatable<Float, *> = Animatable(0f),
    val animAlpha: Animatable<Float, *> = Animatable(1f)
)

private val hateTexts = listOf(
    "DU LAPPEN",  "MASKENFICKER", "FIX DICH",  "TRAG DIE MASKE",
    "FICK DICH",  "CRINGE",       "LAPPEN",    "NOOB",
    "SKILL ISSUE","MAFIA FAM",    "ROULETTE",  "LOW-TIER"
)

/**
 * Overlay für Feed/DM-Screen: Bei neuem Kommentar/DM fliegt eine Mini-Maske.
 * Muss als Box über dem Content-Screen gelegt werden.
 */
@Composable
fun CommentDmFxOverlay(
    newEventTrigger: Int,    // incrementiere bei jedem neuen Kommentar/DM
    isSpamLimitBreak: Boolean = false,
    modifier: Modifier = Modifier
) {
    val flyingMasks = remember { mutableStateListOf<FlyingMask>() }
    var maskIdCounter by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    // Normal trigger: eine Maske pro Event
    LaunchedEffect(newEventTrigger) {
        if (newEventTrigger == 0) return@LaunchedEffect
        val startX = Random.nextFloat() * 900f + 50f
        val mask = FlyingMask(
            id = maskIdCounter++,
            startX = startX,
            startY = 1100f,
            targetX = startX + (Random.nextFloat() * 300f - 150f),
            targetY = Random.nextFloat() * 400f + 100f
        )
        flyingMasks.add(mask)

        // Animate this mask
        launch {
            mask.animY.animateTo(
                targetValue = mask.targetY - mask.startY,
                animationSpec = tween(900 + Random.nextInt(400), easing = LinearEasing)
            )
            delay(300)
            mask.animAlpha.animateTo(0f, tween(400))
            flyingMasks.remove(mask)
        }
    }

    // Spam-Limit-Break: 50+ Kommentare → MINI-MASKEN-REGEN
    LaunchedEffect(isSpamLimitBreak) {
        if (!isSpamLimitBreak) return@LaunchedEffect
        repeat(50) { i ->
            val startX = Random.nextFloat() * 1080f
            val mask = FlyingMask(
                id = maskIdCounter++,
                startX = startX,
                startY = -60f,
                targetX = startX + (Random.nextFloat() * 200f - 100f),
                targetY = 1400f
            )
            flyingMasks.add(mask)
            launch {
                delay(i * 60L)
                mask.animY.animateTo(
                    targetValue = 1400f,
                    animationSpec = tween(1200 + i * 20, easing = LinearEasing)
                )
                mask.animAlpha.animateTo(0f, tween(300))
                flyingMasks.remove(mask)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        flyingMasks.forEach { mask ->
            val currentY = mask.startY + mask.animY.value

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = mask.startX.toInt(),
                            y = currentY.toInt()
                        )
                    }
                    .graphicsLayer {
                        alpha = mask.animAlpha.value
                        rotationZ = mask.rotation * (mask.animY.value / 1000f)
                        scaleX = mask.scale
                        scaleY = mask.scale
                    }
            ) {
                // Mini Mask
                PirateClownMask(
                    size = 48.dp,
                    pulsate = false,
                    glitch = false
                )
                // Hate text below mask
                Text(
                    text = mask.hateText,
                    color = NeonPinkParticle.copy(alpha = mask.animAlpha.value),
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    modifier = Modifier.offset(y = 50.dp)
                )
            }
        }
    }
}

/**
 * Inline-Comment Entry Animation:
 * Wenn ein neuer Kommentar im LazyColumn erscheint, fliegt kurz eine Icon-Maske drüber.
 */
@Composable
fun CommentEntryMaskFx(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val flyIn = remember { Animatable(-60f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        flyIn.snapTo(-60f)
        alphaAnim.snapTo(0f)
        launch { flyIn.animateTo(0f, tween(350, easing = LinearEasing)) }
        launch { alphaAnim.animateTo(1f, tween(200)) }
        delay(600)
        alphaAnim.animateTo(0f, tween(250))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = flyIn.value
                alpha = alphaAnim.value
            }
    ) {
        AnimatedMaskIcon(size = 28.dp)
    }
}
