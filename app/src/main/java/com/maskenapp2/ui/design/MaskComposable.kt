package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ──────────────────────────────────────────────────────────────────
//  MASKENROULETTE — PIRATE-CLOWN MASK COMPOSABLE
//  Vektorgrafik: weiße Haut, grüne Schatten, rote Nase, fieser Grin
//  Neon-Pink Augen-Pulse, Glitch-Hut-Rand, 3D-Rotation, blood-drip
// ──────────────────────────────────────────────────────────────────

// Farben der Maske (exakt nach Referenzbild)
private val MaskFaceWhite   = Color(0xFFF0F0E8)
private val MaskShadowGreen = Color(0xFF1A6B3C)
private val MaskHatBlack    = Color(0xFF1A0030)
private val MaskHatRimGreen = Color(0xFF9CFF00)
private val MaskNoseRed     = Color(0xFFFF0044)
private val MaskGrinWhite   = Color(0xFFE8E8E8)
private val MaskGumPink     = Color(0xFFCC0055)
private val MaskEyeGlow     = Color(0xFFFF00AA)
private val MaskTeethLine   = Color(0xFF222222)
private val MaskOutline     = Color(0xFF0A0A0A)

/**
 * Vollständige Pirate-Clown-Maske als Canvas-Composable.
 * Pulsiert, glitcht, dripped – 60fps ready.
 */
@Composable
fun PirateClownMask(
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    pulsate: Boolean = true,
    glitch: Boolean = false,
    showBloodDrip: Boolean = false,
    rotation3D: Float = 0f,
    eyeGlowColor: Color = MaskEyeGlow,
    onMaskClick: (() -> Unit)? = null
) {
    val inf = rememberInfiniteTransition(label = "maskPulse")

    // Eye-pulse: scale 1.0 → 1.6 (800ms FastOutSlowIn)
    val eyePulse by inf.animateFloat(
        initialValue = 1.0f,
        targetValue  = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyePulse"
    )

    // Eye color shift pink ↔ green
    val colorPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colorPhase"
    )

    // Hat rim glitch offset
    val hatGlitch by inf.animateFloat(
        initialValue = -1f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hatGlitch"
    )

    // Blood drip animation
    val drip by inf.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing)
        ),
        label = "drip"
    )

    val lerpedEyeColor = lerpColor(eyeGlowColor, ToxicGreenParticle, colorPhase)

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationY = rotation3D
                cameraDistance = 12f * density
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // ── 1. HAT ───────────────────────────────────────────────
        drawPirateHat(cx, cy, w, h, hatGlitch.takeIf { glitch } ?: 0f)

        // ── 2. FACE BASE ─────────────────────────────────────────
        drawFaceBase(cx, cy, w, h)

        // ── 3. SHADOW / GREEN ACCENTS ────────────────────────────
        drawFaceShadows(cx, cy, w, h)

        // ── 4. EYES ──────────────────────────────────────────────
        val ePulse = if (pulsate) eyePulse else 1f
        drawEyes(cx, cy, w, h, ePulse, lerpedEyeColor)

        // ── 5. NOSE ──────────────────────────────────────────────
        drawNose(cx, cy, w, h, ePulse)

        // ── 6. GRIN + TEETH ──────────────────────────────────────
        drawGrinAndTeeth(cx, cy, w, h)

        // ── 7. HAT RIM NEON GREEN ────────────────────────────────
        drawHatRim(cx, cy, w, h, hatGlitch.takeIf { glitch } ?: 0f)

        // ── 8. NEON VEIN GLOW TENDRILS ───────────────────────────
        drawNeonVeins(cx, cy, w, h, colorPhase)

        // ── 9. BLOOD DRIP ────────────────────────────────────────
        if (showBloodDrip) {
            drawBloodDrips(cx, cy, w, h, drip)
        }
    }
}

private fun DrawScope.drawPirateHat(cx: Float, cy: Float, w: Float, h: Float, glitchX: Float) {
    val hatPath = Path().apply {
        // Hat brim
        moveTo(cx - w * 0.48f, cy - h * 0.1f)
        quadraticTo(cx, cy - h * 0.08f, cx + w * 0.48f, cy - h * 0.1f)
        lineTo(cx + w * 0.38f, cy - h * 0.12f)
        // Hat body – pirate tri-corn shape
        lineTo(cx + w * 0.28f + glitchX, cy - h * 0.42f)
        quadraticTo(cx + w * 0.15f, cy - h * 0.52f, cx, cy - h * 0.50f)
        quadraticTo(cx - w * 0.15f, cy - h * 0.52f, cx - w * 0.28f - glitchX, cy - h * 0.42f)
        lineTo(cx - w * 0.38f, cy - h * 0.12f)
        close()
    }
    drawPath(hatPath, color = MaskHatBlack)
    // subtle glow around hat
    drawPath(hatPath, color = ToxicGreenParticle.copy(alpha = 0.12f), style = Stroke(width = 4f))
}

private fun DrawScope.drawHatRim(cx: Float, cy: Float, w: Float, h: Float, glitchX: Float) {
    val rimPath = Path().apply {
        moveTo(cx - w * 0.48f, cy - h * 0.10f)
        quadraticTo(cx + glitchX, cy - h * 0.07f, cx + w * 0.48f, cy - h * 0.10f)
    }
    drawPath(
        rimPath,
        color = MaskHatRimGreen,
        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
    )
    // Neon glow of rim
    drawPath(
        rimPath,
        color = MaskHatRimGreen.copy(alpha = 0.5f),
        style = Stroke(width = w * 0.05f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawFaceBase(cx: Float, cy: Float, w: Float, h: Float) {
    // Main oval face
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(MaskFaceWhite, MaskFaceWhite.copy(alpha = 0.9f)),
            center = Offset(cx, cy * 0.8f),
            radius = w * 0.5f
        ),
        topLeft = Offset(cx - w * 0.38f, cy - h * 0.12f),
        size = Size(w * 0.76f, h * 0.64f)
    )
    // Outline
    drawOval(
        color = MaskOutline,
        topLeft = Offset(cx - w * 0.38f, cy - h * 0.12f),
        size = Size(w * 0.76f, h * 0.64f),
        style = Stroke(width = w * 0.012f)
    )
}

private fun DrawScope.drawFaceShadows(cx: Float, cy: Float, w: Float, h: Float) {
    // Cheek shadows – green tinted
    drawOval(
        color = MaskShadowGreen.copy(alpha = 0.30f),
        topLeft = Offset(cx - w * 0.38f, cy + h * 0.05f),
        size = Size(w * 0.28f, h * 0.20f)
    )
    drawOval(
        color = MaskShadowGreen.copy(alpha = 0.30f),
        topLeft = Offset(cx + w * 0.10f, cy + h * 0.05f),
        size = Size(w * 0.28f, h * 0.20f)
    )
    // Forehead shadow
    drawOval(
        color = MaskShadowGreen.copy(alpha = 0.18f),
        topLeft = Offset(cx - w * 0.18f, cy - h * 0.12f),
        size = Size(w * 0.36f, h * 0.14f)
    )
}

private fun DrawScope.drawEyes(cx: Float, cy: Float, w: Float, h: Float, pulse: Float, glowColor: Color) {
    val eyeY = cy - h * 0.04f
    val leftEyeX  = cx - w * 0.15f
    val rightEyeX = cx + w * 0.15f
    val baseRadius = w * 0.065f
    val pulseRadius = baseRadius * pulse

    listOf(leftEyeX, rightEyeX).forEach { eyeX ->
        // Outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.8f), Color.Transparent),
                center = Offset(eyeX, eyeY),
                radius = pulseRadius * 2.2f
            ),
            radius = pulseRadius * 2.2f,
            center = Offset(eyeX, eyeY),
            blendMode = BlendMode.Screen
        )
        // Iris
        drawCircle(
            color = glowColor,
            radius = pulseRadius,
            center = Offset(eyeX, eyeY)
        )
        // Pupil
        drawCircle(
            color = Color.Black,
            radius = pulseRadius * 0.45f,
            center = Offset(eyeX, eyeY)
        )
        // Highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = pulseRadius * 0.18f,
            center = Offset(eyeX - pulseRadius * 0.25f, eyeY - pulseRadius * 0.25f)
        )
    }
}

private fun DrawScope.drawNose(cx: Float, cy: Float, w: Float, h: Float, pulse: Float) {
    val noseY = cy + h * 0.06f
    val noseR = w * 0.072f * (0.9f + pulse * 0.1f)
    // Glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MaskNoseRed.copy(alpha = 0.7f), Color.Transparent),
            center = Offset(cx, noseY),
            radius = noseR * 2f
        ),
        radius = noseR * 2f,
        center = Offset(cx, noseY),
        blendMode = BlendMode.Screen
    )
    // Main nose ball
    drawCircle(
        color = MaskNoseRed,
        radius = noseR,
        center = Offset(cx, noseY)
    )
    // Shine
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = noseR * 0.3f,
        center = Offset(cx - noseR * 0.3f, noseY - noseR * 0.3f)
    )
}

private fun DrawScope.drawGrinAndTeeth(cx: Float, cy: Float, w: Float, h: Float) {
    val mouthY = cy + h * 0.16f
    val mouthW = w * 0.58f

    // Mouth - wide evil grin  
    val mouthPath = Path().apply {
        moveTo(cx - mouthW / 2f, mouthY)
        quadraticTo(cx, mouthY + h * 0.14f, cx + mouthW / 2f, mouthY)
        quadraticTo(cx + mouthW / 2f - w * 0.04f, mouthY + h * 0.004f, cx + mouthW / 2f, mouthY)
    }
    // Gum fill
    val gumPath = Path().apply {
        moveTo(cx - mouthW / 2f, mouthY)
        quadraticTo(cx, mouthY + h * 0.14f, cx + mouthW / 2f, mouthY)
        lineTo(cx + mouthW / 2f, mouthY + h * 0.005f)
        quadraticTo(cx, mouthY + h * 0.06f, cx - mouthW / 2f, mouthY + h * 0.005f)
        close()
    }
    drawPath(gumPath, color = MaskGumPink)

    // Teeth
    val toothCount = 7
    val toothW = mouthW * 0.13f
    for (i in 0 until toothCount) {
        val t = i.toFloat() / (toothCount - 1)
        val tx = cx - mouthW / 2f + t * mouthW
        val ty = mouthY + quadBezierY(t, 0f, h * 0.14f, 0f)
        drawRect(
            color = MaskGrinWhite,
            topLeft = Offset(tx - toothW / 2f + 1f, ty),
            size = Size(toothW - 2f, h * 0.05f)
        )
        drawRect(
            color = MaskTeethLine,
            topLeft = Offset(tx - toothW / 2f + 1f, ty),
            size = Size(1.5f, h * 0.05f)
        )
    }

    // Mouth outline
    drawPath(mouthPath, color = MaskOutline, style = Stroke(width = w * 0.014f, cap = StrokeCap.Round))

    // Neon-pink lip glow
    drawPath(
        mouthPath,
        color = NeonPinkParticle.copy(alpha = 0.35f),
        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
    )
}

private fun quadBezierY(t: Float, y0: Float, ym: Float, y1: Float): Float {
    val mt = 1f - t
    return mt * mt * y0 + 2 * mt * t * ym + t * t * y1
}

private fun DrawScope.drawNeonVeins(cx: Float, cy: Float, w: Float, h: Float, phase: Float) {
    val veinColor = lerpColor(NeonPinkParticle, ToxicGreenParticle, phase)
    // Left vein from chin
    val leftVein = Path().apply {
        moveTo(cx - w * 0.25f, cy + h * 0.28f)
        cubicTo(
            cx - w * 0.35f, cy + h * 0.38f,
            cx - w * 0.45f, cy + h * 0.32f,
            cx - w * 0.50f, cy + h * 0.45f
        )
    }
    val rightVein = Path().apply {
        moveTo(cx + w * 0.25f, cy + h * 0.28f)
        cubicTo(
            cx + w * 0.35f, cy + h * 0.38f,
            cx + w * 0.45f, cy + h * 0.32f,
            cx + w * 0.50f, cy + h * 0.45f
        )
    }
    listOf(leftVein, rightVein).forEach { path ->
        drawPath(
            path, color = veinColor.copy(alpha = 0.5f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
        drawPath(
            path, color = veinColor.copy(alpha = 0.15f),
            style = Stroke(width = 10f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBloodDrips(cx: Float, cy: Float, w: Float, h: Float, phase: Float) {
    val positions = listOf(
        cx - w * 0.18f to cy - h * 0.12f,
        cx to cy - h * 0.10f + 2f,
        cx + w * 0.15f to cy - h * 0.11f
    )
    val maxDrip = h * 0.22f * phase
    positions.forEachIndexed { i, (bx, by) ->
        val dripLen = maxDrip * (0.7f + i * 0.15f)
        val dripPath = Path().apply {
            moveTo(bx, by)
            cubicTo(
                bx - w * 0.01f, by + dripLen * 0.3f,
                bx + w * 0.01f, by + dripLen * 0.7f,
                bx + (if (i % 2 == 0) w * 0.005f else -w * 0.005f),
                by + dripLen
            )
        }
        drawPath(
            dripPath,
            color = BloodRed,
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = BloodRed,
            radius = w * 0.02f,
            center = Offset(bx + (if (i % 2 == 0) w * 0.005f else -w * 0.005f), by + dripLen)
        )
    }
}

/** Lineares Interpolieren zwischen zwei Colors */
fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red   = a.red   + (b.red   - a.red)   * t,
    green = a.green + (b.green - a.green) * t,
    blue  = a.blue  + (b.blue  - a.blue)  * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)

// ─── Icon-Variant mit Loop-Rotation ──────────────────────────────────────────

@Composable
fun AnimatedMaskIcon(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    slowRotate: Boolean = false
) {
    val inf = rememberInfiniteTransition(label = "iconRot")
    val rot by inf.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rot"
    )
    Box(modifier = modifier.graphicsLayer { rotationZ = rot }) {
        PirateClownMask(size = size, pulsate = true, glitch = false)
    }
}

// ─── Spin-Variant (1080°, spring physics) ────────────────────────────────────

@Composable
fun SpinningMask(
    triggerSpin: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    onSpinComplete: (() -> Unit)? = null
) {
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(triggerSpin) {
        if (!triggerSpin) return@LaunchedEffect
        rotation.animateTo(
            targetValue = rotation.value + 1080f,
            animationSpec = spring(
                dampingRatio = 0.3f,
                stiffness = 400f
            )
        )
        onSpinComplete?.invoke()
    }

    Box(modifier = modifier.graphicsLayer { rotationZ = rotation.value }) {
        PirateClownMask(size = size, pulsate = true, showBloodDrip = false)
    }
}
