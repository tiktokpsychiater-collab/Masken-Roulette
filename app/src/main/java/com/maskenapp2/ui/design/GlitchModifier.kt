package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.random.Random

// ──────────────────────────────────────────────────────────
//  MASKENROULETTE — GLITCH MODIFIER v3 (MAFIA-HARDCODE)
//  ChromaticAberration 2–4px | Scanlines | Random Offset Layers
//  Screen-Shake | ColorMatrix-Shift | Mafia-Flicker
// ──────────────────────────────────────────────────────────

/** Dauerhafter Background-Glitch (5% opacity Scanlines, alle 1.8s) */
fun Modifier.backgroundScanlineGlitch(
    opacityPercent: Float = 0.05f,
    intervalMs: Int = 1800
): Modifier = composed {
    val trigger = rememberInfiniteTransition(label = "scanline")
    val phase by trigger.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(intervalMs, easing = LinearEasing)),
        label = "scanlinePhase"
    )
    drawWithContent {
        drawContent()
        // Light scanline sweep
        val lineHeight = 2f
        val spacing = 8f
        var y = (phase * spacing) % spacing
        while (y < size.height) {
            drawRect(
                color = Color.White.copy(alpha = opacityPercent),
                topLeft = Offset(0f, y),
                size = Size(size.width, lineHeight)
            )
            y += spacing
        }
    }
}

/** Harter Glitch-Modifier: 4 Layer mit Random-Offset + Chromatic Aberration */
fun Modifier.hardGlitch(
    active: Boolean = true,
    intensity: Float = 1f
): Modifier = composed {
    var offset1 by remember { mutableStateOf(Offset.Zero) }
    var offset2 by remember { mutableStateOf(Offset.Zero) }
    var colorShiftR by remember { mutableFloatStateOf(0f) }
    var colorShiftG by remember { mutableFloatStateOf(0f) }
    var flickerAlpha by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(active, intensity) {
        if (!active) return@LaunchedEffect
        while (true) {
            val glitchMagnitude = (2f + intensity * 4f)
            offset1 = Offset(
                Random.nextFloat() * glitchMagnitude * (if (Random.nextBoolean()) 1 else -1),
                Random.nextFloat() * glitchMagnitude * 0.5f * (if (Random.nextBoolean()) 1 else -1)
            )
            offset2 = Offset(
                Random.nextFloat() * -glitchMagnitude * (if (Random.nextBoolean()) 1 else -1),
                Random.nextFloat() * glitchMagnitude * 0.3f
            )
            colorShiftR = Random.nextFloat() * 4f * intensity
            colorShiftG = Random.nextFloat() * -3f * intensity
            flickerAlpha = if (Random.nextFloat() > 0.85f) 0.7f else 1f
            kotlinx.coroutines.delay(40L + (Random.nextLong(60L)))
        }
    }

    if (!active) return@composed this

    drawWithContent {
        drawContent()

        drawRect(
            color = Color.Red.copy(alpha = 0.05f * intensity * flickerAlpha),
            topLeft = offset1,
            size = size,
            blendMode = BlendMode.Screen
        )

        drawRect(
            color = Color.Green.copy(alpha = 0.04f * intensity * flickerAlpha),
            topLeft = offset2,
            size = size,
            blendMode = BlendMode.Screen
        )

        // Random horizontal glitch bar
        if (Random.nextFloat() > 0.7f) {
            val barY = Random.nextFloat() * size.height
            drawRect(
                color = NeonPinkParticle.copy(alpha = 0.15f * intensity),
                topLeft = Offset(0f, barY),
                size = Size(size.width, Random.nextFloat() * 8f + 1f),
                blendMode = BlendMode.Screen
            )
        }
    }.graphicsLayer { alpha = flickerAlpha }
}

/** Pulsierender Neon-Glow Modifier – für Icons, Text, Masken */
fun Modifier.neonGlowPulse(
    glowColor: Color = NeonPinkParticle,
    pulseMs: Int = 800,
    minAlpha: Float = 0.4f,
    maxAlpha: Float = 1.0f,
    blurRadius: Float = 24f
): Modifier = composed {
    val inf = rememberInfiniteTransition(label = "glowPulse")
    val glowAlpha by inf.animateFloat(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    drawWithContent {
        drawContent()
        drawRect(
            color = glowColor.copy(alpha = glowAlpha * 0.18f),
            size = size,
            blendMode = BlendMode.Screen
        )
    }
}

/** Screen-Shake Modifier (bei Gift-Bomb, Rage-Events) */
@Composable
fun rememberScreenShake(
    active: Boolean,
    magnitude: Float = 12f,
    durationMs: Int = 400
): Modifier {
    val shakeX = remember { Animatable(0f) }
    val shakeY = remember { Animatable(0f) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val steps = 8
        repeat(steps) { i ->
            val decay = 1f - i / steps.toFloat()
            shakeX.snapTo(Random.nextFloat() * magnitude * decay * (if (Random.nextBoolean()) 1 else -1))
            shakeY.snapTo(Random.nextFloat() * magnitude * decay * 0.5f * (if (Random.nextBoolean()) 1 else -1))
            kotlinx.coroutines.delay(durationMs.toLong() / steps)
        }
        shakeX.snapTo(0f); shakeY.snapTo(0f)
    }

    return Modifier.graphicsLayer {
        translationX = shakeX.value
        translationY = shakeY.value
    }
}

/** Chromatic aberration als standalone drawWithContent-Extension */
fun DrawScope.drawChromaticAberration(
    drawContent: DrawScope.() -> Unit,
    offsetPx: Float = 3f
) {
    // Red
    withTransform({
        translate(offsetPx, 0f)
    }) {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(
                androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                Paint().also {
                    it.colorFilter = ColorMatrixColorFilter(
                        ColorMatrix(floatArrayOf(
                            1f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0.6f, 0f
                        ))
                    )
                }
            )
            drawContent()
            canvas.restore()
        }
    }
    // Green
    withTransform({ translate(-offsetPx, 0f) }) {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(
                androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                Paint().also {
                    it.colorFilter = ColorMatrixColorFilter(
                        ColorMatrix(floatArrayOf(
                            0f, 0f, 0f, 0f, 0f,
                            0f, 1f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0.6f, 0f
                        ))
                    )
                }
            )
            drawContent()
            canvas.restore()
        }
    }
    // Base
    drawContent()
}

/** Glitch-Mode für 5 Sekunden (Triple-Tap triggered) */
fun Modifier.fullScreenGlitchMode(
    active: Boolean,
    onFinished: () -> Unit = {}
): Modifier = composed {
    var ticker by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val total = 5000L
        val frameMs = 33L
        var elapsed = 0L
        while (elapsed < total) {
            ticker++
            kotlinx.coroutines.delay(frameMs)
            elapsed += frameMs
        }
        onFinished()
    }

    if (!active) return@composed this

    @Suppress("UNUSED_EXPRESSION")
    ticker

    drawWithContent {
        drawContent()
        // Aggressive scanlines
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.Black.copy(alpha = 0.4f),
                topLeft = Offset(0f, y),
                size = Size(size.width, 2f)
            )
            y += 4f
        }
        // Random color bars
        repeat(3) {
            val barY = Random.nextFloat() * size.height
            val barColor = if (Random.nextBoolean()) NeonPinkParticle else ToxicGreenParticle
            drawRect(
                color = barColor.copy(alpha = 0.25f),
                topLeft = Offset(Random.nextFloat() * size.width * 0.5f, barY),
                size = Size(Random.nextFloat() * size.width, Random.nextFloat() * 6f + 1f),
                blendMode = BlendMode.Screen
            )
        }
    }.graphicsLayer {
        val offset = if (ticker % 5 == 0) Random.nextFloat() * 8f - 4f else 0f
        translationX = offset
    }
}
