package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — AR CAMERA FILTER PREVIEW COMPOSABLE
//  TikTok-Style Selfie-Overlay | Face-Tracking Simulation
//  Pirate-Clown-Maske, Neck-Venen, Eye-Glow, Head-Movement-Delay
//  „MASKEN-ROULETTE MAFIA FILTER – TRAG DIE MASKE ODER STIRB" dripping
// ──────────────────────────────────────────────────────────────────────────

/**
 * AR Camera Filter Preview – zeigt das Selfie-Overlay wie im Live/Upload Screen.
 * Simuliert Face-Tracking mit 0.15s Delay + Squash/Stretch.
 * ML-Kit ready: Übergib faceOffsetX/Y für echtes Face-Tracking.
 */
@Composable
fun ArFilterPreview(
    modifier: Modifier = Modifier,
    faceOffsetX: Float = 0f,    // from ML Kit face landmark
    faceOffsetY: Float = 0f,    // from ML Kit face landmark
    isSmiling: Boolean = false, // from ML Kit face classifier
    isCameraActive: Boolean = true,
    content: @Composable () -> Unit = {}   // actual camera preview composable
) {
    // Delayed face follow (0.15s lag = natural mask attachment feel)
    val delayedX = remember { Animatable(0f) }
    val delayedY = remember { Animatable(0f) }
    LaunchedEffect(faceOffsetX, faceOffsetY) {
        delayedX.animateTo(faceOffsetX, tween(150, easing = FastOutSlowInEasing))
        delayedY.animateTo(faceOffsetY, tween(150, easing = FastOutSlowInEasing))
    }

    // Squash/Stretch on smile
    val squash = remember { Animatable(1f) }
    LaunchedEffect(isSmiling) {
        squash.animateTo(
            if (isSmiling) 1.08f else 1.0f,
            tween(200, easing = FastOutSlowInEasing)
        )
    }

    // Eye glow pulse
    val inf = rememberInfiniteTransition(label = "arEye")
    val eyeGlow by inf.animateFloat(
        initialValue = 0.7f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            tween(700, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "eye"
    )

    // Vein grow on smile
    val veinGrow by inf.animateFloat(
        initialValue = 0.3f,
        targetValue  = if (isSmiling) 1.0f else 0.5f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "vein"
    )

    // Neon grid background pulse
    val gridAlpha by inf.animateFloat(
        initialValue = 0.04f,
        targetValue  = 0.09f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "grid"
    )

    // Text drip animation
    val dripOffset by inf.animateFloat(
        initialValue = 0f,
        targetValue  = 6f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "drip"
    )

    Box(
        modifier = modifier.fillMaxSize().background(Color.Black)
    ) {
        // Camera preview layer
        content()

        // Neon Grid Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 60f
            val col = ToxicGreenParticle.copy(alpha = gridAlpha)
            var x = 0f
            while (x < size.width) {
                drawLine(col, Offset(x, 0f), Offset(x, size.height), 1f)
                x += gridSpacing
            }
            var y = 0f
            while (y < size.height) {
                drawLine(col, Offset(0f, y), Offset(size.width, y), 1f)
                y += gridSpacing
            }
            // Corner neon frames
            val frameColor = NeonPinkParticle.copy(alpha = 0.6f)
            val frameLen = 40f
            val frameW = 4f
            // Top-left
            drawLine(frameColor, Offset(0f, 0f), Offset(frameLen, 0f), frameW, StrokeCap.Round)
            drawLine(frameColor, Offset(0f, 0f), Offset(0f, frameLen), frameW, StrokeCap.Round)
            // Top-right
            drawLine(frameColor, Offset(size.width, 0f), Offset(size.width - frameLen, 0f), frameW, StrokeCap.Round)
            drawLine(frameColor, Offset(size.width, 0f), Offset(size.width, frameLen), frameW, StrokeCap.Round)
            // Bottom-left
            drawLine(frameColor, Offset(0f, size.height), Offset(frameLen, size.height), frameW, StrokeCap.Round)
            drawLine(frameColor, Offset(0f, size.height), Offset(0f, size.height - frameLen), frameW, StrokeCap.Round)
            // Bottom-right
            drawLine(frameColor, Offset(size.width, size.height), Offset(size.width - frameLen, size.height), frameW, StrokeCap.Round)
            drawLine(frameColor, Offset(size.width, size.height), Offset(size.width, size.height - frameLen), frameW, StrokeCap.Round)
        }

        // MASK OVERLAY – follows face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = delayedX.value
                    translationY = delayedY.value
                    scaleX = squash.value
                    scaleY = 2f - squash.value   // opposite axis for squash feel
                },
            contentAlignment = Alignment.Center
        ) {
            // Neck vein glow
            Canvas(modifier = Modifier.size(300.dp)) {
                val cx = size.width / 2f
                val cy = size.height * 0.72f
                // Left neck vein
                val leftVein = Path().apply {
                    moveTo(cx - 60f, cy)
                    cubicTo(cx - 80f, cy + 40f, cx - 100f, cy + 60f, cx - 90f, cy + 100f)
                    cubicTo(cx - 85f, cy + 130f, cx - 70f, cy + 150f, cx - 60f, cy + 180f)
                }
                val rightVein = Path().apply {
                    moveTo(cx + 60f, cy)
                    cubicTo(cx + 80f, cy + 40f, cx + 100f, cy + 60f, cx + 90f, cy + 100f)
                    cubicTo(cx + 85f, cy + 130f, cx + 70f, cy + 150f, cx + 60f, cy + 180f)
                }
                val veinColor = lerpColor(NeonPinkParticle, ToxicGreenParticle, veinGrow)
                listOf(leftVein, rightVein).forEach { vein ->
                    drawPath(
                        vein,
                        color = veinColor.copy(alpha = veinGrow * 0.6f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        vein,
                        color = veinColor.copy(alpha = veinGrow * 0.2f),
                        style = Stroke(width = 18f, cap = StrokeCap.Round)
                    )
                }
            }

            // The mask itself
            PirateClownMask(
                size = 280.dp,
                pulsate = true,
                glitch = false,
                showBloodDrip = isSmiling,
                eyeGlowColor = lerpColor(
                    NeonPinkParticle, ToxicGreenParticle,
                    (delayedX.value / 60f + 0.5f).coerceIn(0f, 1f)
                )
            )
        }

        // LIVE tag
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFCC0020), Color(0xFF880011))
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                "● LIVE",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        }

        // Dripping Filter Name at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp + dripOffset.dp)
        ) {
            Text(
                text = "MASKEN-ROULETTE MAFIA FILTER\nTRAG DIE MASKE ODER STIRB",
                color = NeonPinkParticle,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                letterSpacing = 1.sp
            )
        }

        // Scanline Overlay on camera
        Canvas(modifier = Modifier.fillMaxSize()) {
            var y = 0f
            while (y < size.height) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.06f),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 1.5f)
                )
                y += 5f
            }
        }
    }
}
