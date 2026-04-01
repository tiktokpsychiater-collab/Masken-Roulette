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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ──────────────────────────────────────────────────────────────────────────
//  MASKENROULETTE — ROULETTE WHEEL COMPOSABLE
//  12 Segmente | Physics Spring-Spin | Partikel-Burst | dripping Text
//  Damping 0.28 | Stiffness 400 | neon glow | Gewinner-Popup
// ──────────────────────────────────────────────────────────────────────────

private val MaskSegments = listOf(
    "PIRATE\nCLOWN"   to Color(0xFFFF00AA),
    "BLOOD\nCLOWN"    to Color(0xFFCC0020),
    "GLITCH\nHACKER"  to Color(0xFF00FF9F),
    "ANON\nNEON"      to Color(0xFF00CCFF),
    "TROLL\nGRIN"     to Color(0xFFFFEE00),
    "SKULL\nLAUGH"    to Color(0xFF9900FF),
    "MEME\nFACE"      to Color(0xFFFF6600),
    "RAGE\nCLOWN"     to Color(0xFFFF1122),
    "CYBER\nJOKER"    to Color(0xFF00FFCC),
    "GORE\nMASKE"     to Color(0xFF881122),
    "NEON\nPIRATE"    to Color(0xFFFF44CC),
    "MAFIA\nCLOWN"    to Color(0xFF33FF44),
)

private const val SEGMENT_COUNT = 12
private const val TWO_PI = (Math.PI * 2).toFloat()
private const val SEGMENT_ANGLE = 360f / SEGMENT_COUNT

data class RouletteResult(
    val segmentIndex: Int,
    val segmentName: String,
    val segmentColor: Color
)

/**
 * Masken-Roulette Wheel – das brutale Spin-UI.
 * Physics-Spring, Partikel-Trail, Gewinner-Burst, dripping Text.
 */
@Composable
fun RouletteWheelComposable(
    modifier: Modifier = Modifier,
    onResult: (RouletteResult) -> Unit = {}
) {
    val rotation   = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var winner     by remember { mutableStateOf<RouletteResult?>(null) }
    var showWinner by remember { mutableStateOf(false) }
    var burstBursts by remember { mutableStateOf<List<ParticleBurstConfig>>(emptyList()) }

    val inf = rememberInfiniteTransition(label = "wheel")

    // Arrow glow pulse
    val arrowGlow by inf.animateFloat(
        initialValue = 0.6f,
        targetValue  = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowGlow"
    )

    // Winner scale pop
    val winnerScale = remember { Animatable(0f) }

    LaunchedEffect(showWinner) {
        if (showWinner) {
            winnerScale.snapTo(0f)
            winnerScale.animateTo(1.2f, tween(300, easing = FastOutSlowInEasing))
            winnerScale.animateTo(1.0f, tween(150))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isSpinning) {
                detectTapGestures {
                    if (!isSpinning) {
                        isSpinning = true
                        showWinner = false
                        winner = null
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // ── Roulette Canvas ──────────────────────────────────────
        Canvas(modifier = Modifier.size(320.dp)) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            rotate(degrees = rotation.value, pivot = center) {
                // Segmente zeichnen
                MaskSegments.forEachIndexed { i, (_, color) ->
                    val startAngle = i * SEGMENT_ANGLE - 90f
                    // Arc fill
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.9f), color.copy(alpha = 0.5f), Color.Black),
                            center = center,
                            radius = r
                        ),
                        startAngle = startAngle,
                        sweepAngle = SEGMENT_ANGLE - 1f,
                        useCenter = true
                    )
                    // Segment border / glow
                    drawArc(
                        color = color.copy(alpha = 0.8f),
                        startAngle = startAngle,
                        sweepAngle = SEGMENT_ANGLE - 1f,
                        useCenter = true,
                        style = Stroke(width = 2f)
                    )

                    // Segment label position
                    val midAngleRad = Math.toRadians((startAngle + SEGMENT_ANGLE / 2.0)).toFloat()
                    val labelR = r * 0.65f
                    val labelX = center.x + cos(midAngleRad) * labelR
                    val labelY = center.y + sin(midAngleRad) * labelR

                    // Segment number dot center
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.5f),
                        radius = r * 0.08f,
                        center = Offset(labelX, labelY)
                    )
                }

                // Outer ring glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NeonPinkParticle.copy(alpha = 0.4f)),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center,
                    blendMode = BlendMode.Screen
                )

                // Outer circle border
                drawCircle(
                    color = NeonPinkParticle,
                    radius = r,
                    center = center,
                    style = Stroke(width = 4f)
                )
            }

            // Center hub
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPinkParticle, Color(0xFF880066)),
                    center = center,
                    radius = r * 0.12f
                ),
                radius = r * 0.12f,
                center = center
            )
            drawCircle(
                color = Color.Black,
                radius = r * 0.10f,
                center = center
            )

            // Neon Arrow (pointing up = top = winner position)
            val arrowTip  = Offset(center.x, center.y - r - 8f)
            val arrowBase = Offset(center.x, center.y - r + 24f)
            val arrowLeft = Offset(center.x - 14f, center.y - r + 22f)
            val arrowRight= Offset(center.x + 14f, center.y - r + 22f)

            // Arrow glow
            drawLine(
                color = NeonPinkParticle.copy(alpha = arrowGlow * 0.5f),
                start = arrowBase,
                end = arrowTip,
                strokeWidth = 18f,
                cap = StrokeCap.Round
            )
            // Arrow body
            drawLine(
                color = NeonPinkParticle,
                start = arrowBase,
                end = arrowTip,
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            // Arrow head
            drawLine(color = NeonPinkParticle, start = arrowTip, end = arrowLeft, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = NeonPinkParticle, start = arrowTip, end = arrowRight, strokeWidth = 5f, cap = StrokeCap.Round)

            // Blood drips on arrow
            repeat(3) { d ->
                val drip = Offset(arrowTip.x + (d - 1) * 4f, arrowTip.y + 4f + d * 5f)
                drawLine(
                    color = BloodRed,
                    start = drip,
                    end = Offset(drip.x + (if (d % 2 == 0) 2f else -2f), drip.y + 8f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        // ── CENTER DRIPPING TEXT ─────────────────────────────────
        Box(
            modifier = Modifier
                .size(320.dp)
                .padding(8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            DrippingNeonText(
                text = "DREH ODER STIRB",
                fontSize = 14.sp,
                textColor = NeonPinkParticle
            )
        }

        // ── WINNER POPUP ─────────────────────────────────────────
        winner?.let { w ->
            Box(
                modifier = Modifier
                    .size(260.dp, 140.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(w.segmentColor.copy(alpha = 0.3f), Color.Black)
                        )
                    )
                    .graphicsLayer {
                        scaleX = winnerScale.value
                        scaleY = winnerScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DEINE MASKE:\n${w.segmentName}",
                    color = w.segmentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
            }
        }

        // ── PARTICLE LAYER ───────────────────────────────────────
        if (burstBursts.isNotEmpty()) {
            ParticleCanvas(
                bursts = burstBursts,
                modifier = Modifier.fillMaxSize(),
                onAllDead = { burstBursts = emptyList() }
            )
        }

        // ── TAP HINT ─────────────────────────────────────────────
        if (!isSpinning && winner == null) {
            Box(
                modifier = Modifier.size(320.dp).padding(bottom = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "MASKEN-ROULETTE",
                    color = ToxicGreenParticle,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 2.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(320.dp)
                    .padding(top = 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "[ TIPPEN = SPIN ]",
                    color = NeonPinkParticle.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }

    // ── SPIN PHYSICS ──────────────────────────────────────────────────────────
    LaunchedEffect(isSpinning) {
        if (!isSpinning) return@LaunchedEffect

        val targetSpins = 3 + Random.nextInt(5)        // 3–7 full rotations
        val targetAngle = rotation.value + 360f * targetSpins + Random.nextFloat() * 360f

        rotation.animateTo(
            targetValue = targetAngle,
            animationSpec = spring(
                dampingRatio = 0.28f,
                stiffness    = 400f
            )
        )

        // Determine winner segment
        val normalizedAngle = ((rotation.value % 360f) + 360f) % 360f
        // Arrow points up (-90°), so winning segment = at top
        val winnerAngle     = (360f - normalizedAngle + 270f) % 360f
        val winnerIdx       = ((winnerAngle / SEGMENT_ANGLE).toInt()) % SEGMENT_COUNT
        val (name, color)   = MaskSegments[winnerIdx]

        winner = RouletteResult(winnerIdx, name.replace("\n", " "), color)
        showWinner = true

        // 300-particle burst
        burstBursts = listOf(
            ParticleBurstConfig(
                count  = 300,
                center = Offset(540f, 960f), // approx screen center
                colors = listOf(color, NeonPinkParticle, ToxicGreenParticle, BloodRed),
                type   = ParticleType.NEON_SPARK,
                shape  = BurstShape.RADIAL,
                maxSpeed = 22f,
                maxSize  = 11f
            )
        )

        winner?.let(onResult)
        isSpinning = false
    }
}

// ─── Dripping Neon Text ──────────────────────────────────────────────────────

@Composable
fun DrippingNeonText(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit = 24.sp,
    textColor: Color = NeonPinkParticle,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "drip")
    val dripPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "dripPhase"
    )

    Box(modifier = modifier) {
        // Glow layer
        Text(
            text = text,
            color = textColor.copy(alpha = 0.3f),
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = 1.5.sp,
            modifier = Modifier.graphicsLayer {
                shadowElevation = 0f
                // glow via alpha trick with translationY
                translationY = sin(dripPhase * Math.PI.toFloat()) * 1.5f
            }
        )
        // Solid text
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = 1.5.sp
        )
    }
}
