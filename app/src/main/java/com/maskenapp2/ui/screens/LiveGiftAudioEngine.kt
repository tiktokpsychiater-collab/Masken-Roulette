package com.maskenapp2.ui.screens

import android.content.Context
import android.media.SoundPool
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.maskenapp2.R

class LiveGiftAudioEngine(context: Context) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .build()

    private val soundIds: Map<String, Int>

    init {
        val tier1 = load(context, R.raw.sfx_tier1_click)
        val tier2 = load(context, R.raw.sfx_tier2_swish)
        val tier3 = load(context, R.raw.sfx_tier3_impact)
        val tier4 = load(context, R.raw.sfx_tier4_boss)

        soundIds = mapOf(
            "sfx_teamherz" to tier1,
            "sfx_rose" to tier1,
            "sfx_kabel_krone" to tier2,
            "sfx_neon_kuss" to tier1,
            "sfx_sticker_bombe" to tier1,
            "sfx_flamme" to tier2,
            "sfx_bass_kabel" to tier2,
            "sfx_maskenblitz" to tier2,
            "sfx_wurfstern" to tier2,
            "sfx_neon_wolf" to tier2,
            "sfx_mafia_siegel" to tier2,
            "sfx_kabel_drill" to tier2,
            "sfx_roast_kanone" to tier3,
            "sfx_mafia_krone" to tier3,
            "sfx_skull_eq" to tier3,
            "sfx_doppel_maske" to tier3,
            "sfx_signal_raptor" to tier3,
            "sfx_neon_panzer" to tier3,
            "sfx_kabel_tornado" to tier3,
            "sfx_boss_convoy" to tier3,
            "sfx_verhoer_thron" to tier4,
            "sfx_daten_haifisch" to tier4,
            "sfx_mafia_orbit" to tier4,
            "sfx_xlr_apokalypse" to tier4
        )
    }

    fun play(soundKey: String) {
        val soundId = soundIds[soundKey] ?: return
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }

    private fun load(context: Context, @RawRes resId: Int): Int {
        return soundPool.load(context, resId, 1)
    }
}

@Composable
fun rememberLiveGiftAudioEngine(): LiveGiftAudioEngine {
    val context = LocalContext.current
    val engine = remember(context) { LiveGiftAudioEngine(context) }
    DisposableEffect(engine) {
        onDispose { engine.release() }
    }
    return engine
}
