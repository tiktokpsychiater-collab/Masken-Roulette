package com.maskenapp2.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// =====================================================================
// ANIMATION REGISTRY – MASKEN-ROULETTE MAFIA ENGINE
// Pate, hier wird entschieden, welche Reaction wann explodiert.
// 12 Sticker, 1 Cache, 0 Toleranz für Lag.
// =====================================================================

enum class LottieReactionKey(val fileName: String, val displayName: String) {
    DU_MASKENFICKER(
        "lottie_reaction_du_maskenficker_v2.json",
        "DU MASKENFICKER"
    ),
    GLITCH_HATE(
        "lottie_reaction_glitch_hate_v2.json",
        "GLITCH HATE"
    ),
    EYE_PULSE_LAUGH(
        "lottie_reaction_eye_pulse_laugh_v2.json",
        "EYE PULSE LAUGH"
    ),
    ROULETTE_SPIN(
        "lottie_reaction_roulette_spin_v2.json",
        "ROULETTE SPIN"
    ),
    BLOOD_DRIP_BURST(
        "lottie_reaction_blood_drip_burst_v2.json",
        "BLOOD DRIP BURST"
    ),
    ANONYMOUS_HACKER(
        "lottie_reaction_anonymous_hacker_v2.json",
        "ANONYMOUS HACKER"
    ),
    TROLL_MEME_EXPLOSION(
        "lottie_reaction_troll_meme_explosion_v2.json",
        "TROLL MEME EXPLOSION"
    ),
    COHOST_GIFT_RAIN(
        "lottie_reaction_cohost_gift_rain_v2.json",
        "COHOST GIFT RAIN"
    ),
    FEED_DOUBLE_TAP(
        "lottie_reaction_feed_double_tap_v2.json",
        "FEED DOUBLE TAP"
    ),
    PROFILE_VERIFY(
        "lottie_reaction_profile_verify_v2.json",
        "PROFILE VERIFY"
    ),
    LIVE_BOMB(
        "lottie_reaction_live_bomb_v2.json",
        "LIVE BOMB"
    ),
    EASTER_EGG_RAGE(
        "lottie_reaction_easter_egg_rage_v2.json",
        "EASTER EGG RAGE"
    );

    val assetPath: String get() = "lottie/$fileName"
}

// Mafia-Kategorien für die Reaction-Picker-UI
enum class ReactionCategory(val label: String, val keys: List<LottieReactionKey>) {
    AGGRESSION(
        "AGGRESSION",
        listOf(
            LottieReactionKey.DU_MASKENFICKER,
            LottieReactionKey.GLITCH_HATE,
            LottieReactionKey.TROLL_MEME_EXPLOSION,
            LottieReactionKey.LIVE_BOMB,
            LottieReactionKey.EASTER_EGG_RAGE
        )
    ),
    MASKE(
        "MASKE",
        listOf(
            LottieReactionKey.ROULETTE_SPIN,
            LottieReactionKey.ANONYMOUS_HACKER,
            LottieReactionKey.PROFILE_VERIFY,
            LottieReactionKey.FEED_DOUBLE_TAP
        )
    ),
    CRINGE(
        "CRINGE",
        listOf(
            LottieReactionKey.EYE_PULSE_LAUGH,
            LottieReactionKey.BLOOD_DRIP_BURST,
            LottieReactionKey.COHOST_GIFT_RAIN
        )
    )
}

// =====================================================================
// ViewModel – hält den Composition-Cache im RAM
// =====================================================================

data class AnimRegistryState(
    val loadedCount: Int = 0,
    val totalCount: Int = LottieReactionKey.entries.size,
    val isReady: Boolean = false,
    val cachedSpecs: Map<LottieReactionKey, LottieCompositionSpec> = emptyMap()
)

class AnimationRegistryViewModel : ViewModel() {

    private val _state = MutableStateFlow(AnimRegistryState())
    val state: StateFlow<AnimRegistryState> = _state.asStateFlow()

    // Vorgefertigte Specs – werden beim ersten Access gebaut und gecacht
    private val specCache = mutableMapOf<LottieReactionKey, LottieCompositionSpec>()

    init {
        preloadAll()
    }

    // Baut alle 12 LottieCompositionSpec-Objekte vor –
    // kostet nichts, die echte Composition läuft per rememberLottieComposition
    private fun preloadAll() {
        viewModelScope.launch {
            LottieReactionKey.entries.forEachIndexed { index, key ->
                val spec = LottieCompositionSpec.Asset(key.assetPath)
                specCache[key] = spec
                _state.value = _state.value.copy(
                    loadedCount = index + 1,
                    cachedSpecs = specCache.toMap()
                )
            }
            _state.value = _state.value.copy(isReady = true)
        }
    }

    fun getSpec(key: LottieReactionKey): LottieCompositionSpec {
        return specCache.getOrPut(key) {
            LottieCompositionSpec.Asset(key.assetPath)
        }
    }

    fun getSpecsForCategory(category: ReactionCategory): List<Pair<LottieReactionKey, LottieCompositionSpec>> {
        return category.keys.map { key -> key to getSpec(key) }
    }
}

// =====================================================================
// Composable – ReactionSticker: Drop-in überall nutzbar
// =====================================================================

@Composable
fun ReactionSticker(
    key: LottieReactionKey,
    modifier: Modifier = Modifier,
    loop: Boolean = false,
    speed: Float = 1f,
    onComplete: (() -> Unit)? = null
) {
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.Asset(key.assetPath)
    )

    val iterations = if (loop) LottieConstants.IterateForever else 1
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations,
        speed = speed
    )

    if (!loop && progress == 1f) {
        LaunchedEffect(progress) {
            onComplete?.invoke()
        }
    }

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
    )
}

// Looping-Variante fürs Feed / Chat
@Composable
fun ReactionStickerLoop(
    key: LottieReactionKey,
    modifier: Modifier = Modifier,
    speed: Float = 1f
) {
    ReactionSticker(
        key = key,
        modifier = modifier,
        loop = true,
        speed = speed,
        onComplete = null
    )
}

// Alle 12 Reactions als Vorschau-Grid – für den Reaction-Picker in der UI
@Composable
fun ReactionPickerPreview(
    onReactionSelected: (LottieReactionKey) -> Unit,
    modifier: Modifier = Modifier
) {
    // Nutzung der Kategorie-Struktur
    // Implementierung liegt im Screen-Layer –
    // hier wird nur der key-zugang definiert.
    // Jede Cell ruft ReactionSticker(key, loop=true) auf
    // und bei Tap: onReactionSelected(key)
}
