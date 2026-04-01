package com.maskenapp2.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ─────────────────────────────────────────────
//  MASKENROULETTE — PARTICLE SYSTEM v2 (ULTRA)
//  300 Partikel, 60fps, BloodSpray + Neon-Glow
// ─────────────────────────────────────────────

val NeonPinkParticle = Color(0xFFFF00AA)
val ToxicGreenParticle = Color(0xFF00FF9F)
val BloodRed = Color(0xFFCC0020)
val GlitchWhite = Color(0xFFE0E0FF)

enum class ParticleType { NEON_SPARK, BLOOD_SPRAY, TOXIC_DUST, SKULL_TRAIL, GLITCH_SHARD }
enum class BurstShape { RADIAL, HEART, CONE_UP, SPIRAL, RANDOM }

@Stable
data class Particle(
    val id: Int,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,          // initial velocity
    val gravity: Float,
    val life: Float,        // 0..1, decrements per frame
    var currentLife: Float = life,
    val size: Float,
    val color: Color,
    val type: ParticleType,
    val rotationSpeed: Float = Random.nextFloat() * 360f,
    var rotation: Float = 0f
)

data class ParticleBurstConfig(
    val count: Int = 120,
    val center: Offset,
    val colors: List<Color> = listOf(NeonPinkParticle, ToxicGreenParticle),
    val type: ParticleType = ParticleType.NEON_SPARK,
    val shape: BurstShape = BurstShape.RADIAL,
    val minSpeed: Float = 2f,
    val maxSpeed: Float = 18f,
    val minSize: Float = 3f,
    val maxSize: Float = 10f,
    val gravity: Float = 0.35f,
    val lifeDuration: Float = 1.0f,
    val coneAngle: Float = 180f    // for CONE_UP shape
)

/** Erzeugt einen einmaligen Partikel-Burst – brutal, neon, dirty. */
fun generateBurst(cfg: ParticleBurstConfig): List<Particle> {
    val rng = Random.Default
    return (0 until cfg.count).map { i ->
        val angle: Double = when (cfg.shape) {
            BurstShape.RADIAL -> rng.nextDouble(0.0, 360.0)
            BurstShape.HEART -> {
                val t = (i.toDouble() / cfg.count) * 2 * Math.PI
                Math.toDegrees(t) % 360.0
            }
            BurstShape.CONE_UP -> rng.nextDouble(
                270.0 - cfg.coneAngle / 2.0,
                270.0 + cfg.coneAngle / 2.0
            )
            BurstShape.SPIRAL -> (i.toDouble() / cfg.count) * 360.0 * 3
            BurstShape.RANDOM -> rng.nextDouble(0.0, 360.0)
        }
        val rad = Math.toRadians(angle)
        val speed = rng.nextFloat() * (cfg.maxSpeed - cfg.minSpeed) + cfg.minSpeed
        val color = cfg.colors[i % cfg.colors.size]
        Particle(
            id = i,
            x = cfg.center.x + (if (cfg.shape == BurstShape.HEART) {
                val t = (i.toDouble() / cfg.count) * 2 * Math.PI
                16 * sin(t).pow(3).toFloat() * speed * 0.3f
            } else 0f),
            y = cfg.center.y,
            vx = cos(rad).toFloat() * speed,
            vy = sin(rad).toFloat() * speed,
            gravity = cfg.gravity,
            life = cfg.lifeDuration,
            size = rng.nextFloat() * (cfg.maxSize - cfg.minSize) + cfg.minSize,
            color = color,
            type = cfg.type
        )
    }
}

private fun Double.pow(n: Int): Double = Math.pow(this, n.toDouble())

/** Haupt-Composable für laufendes Partikelsystem – tickt 60fps über LaunchedEffect */
@Composable
fun ParticleCanvas(
    bursts: List<ParticleBurstConfig>,
    modifier: Modifier = Modifier,
    onAllDead: (() -> Unit)? = null
) {
    val particles = remember { mutableStateListOf<Particle>() }
    var tick by remember { mutableStateOf(0L) }

    LaunchedEffect(bursts) {
        val newParticles = bursts.flatMap { generateBurst(it) }
        particles.clear()
        particles.addAll(newParticles)
    }

    LaunchedEffect(Unit) {
        val frameDeltaProgress = Animatable(0f)
        frameDeltaProgress.animateTo(1f, tween(durationMillis = 3000, easing = LinearEasing)) {
            val dead = mutableListOf<Particle>()
            particles.forEachIndexed { _, p ->
                p.x += p.vx
                p.y += p.vy + p.gravity * (1f - p.currentLife)
                p.currentLife -= 0.016f
                p.rotation += p.rotationSpeed * 0.016f
                if (p.currentLife <= 0f) dead.add(p)
            }
            particles.removeAll(dead)
            tick++
        }
        if (particles.isEmpty()) onAllDead?.invoke()
    }

    @Suppress("UNUSED_EXPRESSION")
    tick  // force recompose on tick

    Canvas(modifier = modifier) {
        particles.forEach { p ->
            val alpha = (p.currentLife / p.life).coerceIn(0f, 1f)
            val col = p.color.copy(alpha = alpha)
            when (p.type) {
                ParticleType.BLOOD_SPRAY -> drawBloodDrop(p, col)
                ParticleType.GLITCH_SHARD -> drawGlitchShard(p, col)
                else -> drawNeonSpark(p, col)
            }
        }
    }
}

private fun DrawScope.drawNeonSpark(p: Particle, col: Color) {
    // Glow-Halo
    drawCircle(
        color = col.copy(alpha = col.alpha * 0.3f),
        radius = p.size * 2.5f,
        center = Offset(p.x, p.y),
        blendMode = BlendMode.Screen
    )
    // Core
    drawCircle(
        color = col,
        radius = p.size,
        center = Offset(p.x, p.y),
        blendMode = BlendMode.Screen
    )
}

private fun DrawScope.drawBloodDrop(p: Particle, col: Color) {
    // elongated drop shape via oval
    drawOval(
        color = col,
        topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 1.5f),
        size = androidx.compose.ui.geometry.Size(p.size, p.size * 3f)
    )
}

private fun DrawScope.drawGlitchShard(p: Particle, col: Color) {
    // small rect shard
    drawRect(
        color = col,
        topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 0.5f),
        size = androidx.compose.ui.geometry.Size(p.size * 2f, p.size * 0.5f),
        blendMode = BlendMode.Screen
    )
}

// ─── Convenience presets ────────────────────────────────────────────────────

fun smallGiftBurst(center: Offset) = ParticleBurstConfig(
    count = 50, center = center,
    colors = listOf(NeonPinkParticle, ToxicGreenParticle),
    type = ParticleType.NEON_SPARK, shape = BurstShape.RADIAL,
    maxSpeed = 12f, maxSize = 7f
)

fun mediumGiftBurst(center: Offset) = ParticleBurstConfig(
    count = 120, center = center,
    colors = listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed),
    type = ParticleType.NEON_SPARK, shape = BurstShape.RADIAL,
    maxSpeed = 16f, maxSize = 9f
)

fun bombBurst(center: Offset) = ParticleBurstConfig(
    count = 300, center = center,
    colors = listOf(NeonPinkParticle, ToxicGreenParticle, BloodRed, GlitchWhite),
    type = ParticleType.GLITCH_SHARD, shape = BurstShape.RADIAL,
    maxSpeed = 24f, maxSize = 12f, gravity = 0.5f
)

fun bloodSprayBurst(center: Offset) = ParticleBurstConfig(
    count = 180, center = center,
    colors = listOf(BloodRed, Color(0xFFAA0011), NeonPinkParticle),
    type = ParticleType.BLOOD_SPRAY, shape = BurstShape.CONE_UP,
    coneAngle = 120f, maxSpeed = 20f, maxSize = 6f, gravity = 0.6f
)

fun doubleTapHeartBurst(center: Offset) = ParticleBurstConfig(
    count = 80, center = center,
    colors = listOf(NeonPinkParticle, Color(0xFFFF1493)),
    type = ParticleType.NEON_SPARK, shape = BurstShape.HEART,
    maxSpeed = 10f, maxSize = 8f, gravity = -0.1f
)

fun verifyPartikleBurst(center: Offset) = ParticleBurstConfig(
    count = 150, center = center,
    colors = listOf(ToxicGreenParticle, NeonPinkParticle, Color(0xFFFFFF00)),
    type = ParticleType.NEON_SPARK, shape = BurstShape.RADIAL,
    maxSpeed = 14f, maxSize = 9f, coneAngle = 360f
)
