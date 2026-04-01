package com.maskenapp2.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GiftFxStage(
    val startMs: Int,
    val endMs: Int,
    val action: String
)

@Serializable
data class LiveGiftFxSpec(
    val gift: LiveGift,
    val visualTheme: String,
    val particlePlan: String,
    val glitchPlan: String,
    val shakePlan: String,
    val stages: List<GiftFxStage>,
    val sceneCallout: String,
    val lottieAssetPath: String,
    val lottieJsonSuggestion: String
)

object LiveGiftCatalog {
    val allFxSpecs: List<LiveGiftFxSpec> = listOf(
        fx("gift-01", "Teamherz", 1, 1.5f, "Neon-Herz-Ping", "sfx_teamherz"),
        fx("gift-02", "Rose", 10, 2.5f, "Rose-Spin mit Samt-Glow", "sfx_rose"),
        fx("gift-03", "Kabel-Krone", 100, 4f, "XLR-Krone + Boss-Blitz", "sfx_kabel_krone"),
        fx("gift-04", "Neon-Kuss", 25, 2.8f, "Lip-Stamp + Neon-Trail", "sfx_neon_kuss"),
        fx("gift-05", "Sticker-Bombe", 30, 3f, "Sticker-Rain + Glitch-Pop", "sfx_sticker_bombe"),
        fx("gift-06", "Giftgruene Flamme", 45, 3.2f, "Acid-Flame + Heat-Warp", "sfx_flamme"),
        fx("gift-07", "Bass-Kabel", 55, 3.2f, "Kabel-Sweep + Bass-Ripple", "sfx_bass_kabel"),
        fx("gift-08", "Maskenblitz", 70, 3.5f, "Maske-Split + Flash", "sfx_maskenblitz"),
        fx("gift-09", "XLR-Wurfstern", 90, 3.6f, "Drehstern + Funkenring", "sfx_wurfstern"),
        fx("gift-10", "Neon-Wolf", 120, 4f, "Wolf-Holo + Howl-Wave", "sfx_neon_wolf"),
        fx("gift-11", "Mafia-Siegel", 150, 4.2f, "Wax-Stomp + Crack-Glow", "sfx_mafia_siegel"),
        fx("gift-12", "Kabel-Drill", 180, 4.4f, "Spiral-Drill + Screen-Tilt", "sfx_kabel_drill"),
        fx("gift-13", "Roast-Kanone", 220, 4.8f, "Text-Volley + Shockwave", "sfx_roast_kanone"),
        fx("gift-14", "Mafia-Krone", 260, 5f, "Boss-Crown + Gold-Noise", "sfx_mafia_krone"),
        fx("gift-15", "Skull-Equalizer", 300, 5.2f, "Skull-Bars + Beat-Strobe", "sfx_skull_eq"),
        fx("gift-16", "Doppel-Maske", 350, 5.6f, "Dual-Morph + Rift", "sfx_doppel_maske"),
        fx("gift-17", "Signal-Raptor", 420, 5.8f, "Raptor-Dive + Static-Claw", "sfx_signal_raptor"),
        fx("gift-18", "Neon-Panzer", 500, 6f, "Armor-Lock + Impact-Ring", "sfx_neon_panzer"),
        fx("gift-19", "Kabel-Tornado", 650, 6.2f, "Cable-Vortex + Debris", "sfx_kabel_tornado"),
        fx("gift-20", "Boss-Convoy", 800, 6.5f, "Convoy-Lights + Asphalt-Shake", "sfx_boss_convoy"),
        fx("gift-21", "Verhoer-Thron", 1000, 7f, "Thron-Rise + Jury-Laser", "sfx_verhoer_thron"),
        fx("gift-22", "Daten-Haifisch", 1300, 7.2f, "Data-Shark + Byte-Splash", "sfx_daten_haifisch"),
        fx("gift-23", "Mafia-Orbit", 1700, 7.5f, "Orbital-Ring + Time-Skip", "sfx_mafia_orbit"),
        fx("gift-24", "XLR-Apokalypse", 2400, 8f, "Total-Blackout + Neon-Reboot", "sfx_xlr_apokalypse")
    )

    val gifts: List<LiveGift> = allFxSpecs.map { it.gift }

    fun byId(id: String): LiveGiftFxSpec? = allFxSpecs.firstOrNull { it.gift.id == id }

    private fun fx(
        id: String,
        name: String,
        coins: Int,
        duration: Float,
        theme: String,
        sound: String
    ): LiveGiftFxSpec {
        val gift = LiveGift(
            id = id,
            name = name,
            coinCost = coins,
            effectLabel = theme,
            durationSeconds = duration,
            animationKey = "fx_$id",
            soundTrigger = sound
        )

        val totalMs = (duration * 1000).toInt()
        val stageAEnd = (totalMs * 0.25f).toInt()
        val stageBEnd = (totalMs * 0.62f).toInt()

        return LiveGiftFxSpec(
            gift = gift,
            visualTheme = "$theme | Neon-Pink #FF00AA vs Giftgruen #00FF9F",
            particlePlan = "Sparks ${(coins / 2).coerceIn(8, 90)}, Trailing bits ${(coins / 8).coerceIn(4, 50)}, Bloom ${(coins / 40).coerceIn(1, 12)}",
            glitchPlan = "RGB-Split 2 Frames alle ${(320 - (duration * 18)).toInt().coerceAtLeast(120)}ms, Noise-Gate in Peak-Phase.",
            shakePlan = "Micro ${(coins / 150f).coerceIn(0.3f, 2.4f)}dp, Peak ${(coins / 65f).coerceIn(0.6f, 5.8f)}dp",
            stages = listOf(
                GiftFxStage(0, stageAEnd, "Spawn + Trajectory lock auf Stream-Mitte"),
                GiftFxStage(stageAEnd, stageBEnd, "Impact-Phase mit Partikelring und kurzen Glitch-Cuts"),
                GiftFxStage(stageBEnd, totalMs, "Decay + Fadeout mit Restfunken und Soft-Shake")
            ),
            sceneCallout = sceneCalloutFor(id),
            lottieAssetPath = "lottie/$id.json",
            lottieJsonSuggestion = lottieJson(
                title = name,
                durationSeconds = duration,
                coins = coins
            )
        )
    }

        private fun sceneCalloutFor(id: String): String = when (id) {
          "gift-01" -> "Herz-Ping mit schnellen Pulse-Ringen"
          "gift-02" -> "Petal-Drift mit weichem Samt-Glow"
          "gift-03" -> "Krone-Assembly und Laser-Spokes"
          "gift-04" -> "Lip-Stamp mit Neon-Schweif"
          "gift-05" -> "Sticker-Splash mit Cutout-Shards"
          "gift-06" -> "Flammenkern mit Heat-Warp-Rand"
          "gift-07" -> "Bass-Box-Stamp mit Beat-Bars"
          "gift-08" -> "Mask-Crack + Strobe-Flash"
          "gift-09" -> "Wurfstern-Orbit mit Funkenbogen"
          "gift-10" -> "Howl-Aura mit Ring-Resonanz"
          "gift-11" -> "Siegel-Press mit Wachs-Kante"
          "gift-12" -> "Drill-Arc in Spiral-Lock"
          "gift-13" -> "Roast-Blast mit Typo-Shock"
          "gift-14" -> "Goldkrone mit Boss-Flares"
          "gift-15" -> "Equalizer-Block im Heavy-Bounce"
          "gift-16" -> "Dual-Mask-Morph mit Split-Blend"
          "gift-17" -> "Raptor-Claw mit Signal-Scratch"
          "gift-18" -> "Panzer-Stamp mit Armor-Frame"
          "gift-19" -> "Tornado-Ring mit Vortex-Trail"
          "gift-20" -> "Convoy-Lights mit Asphalt-Rumble"
          "gift-21" -> "Thron-Lift mit Jury-Arc"
          "gift-22" -> "Data-Shark mit Byte-Wake"
          "gift-23" -> "Orbit-Rotator mit Time-Slice"
          "gift-24" -> "Apokalypse-Rift mit Reboot-Flare"
          else -> "Neon-Impact Szene"
        }

    private fun lottieJson(title: String, durationSeconds: Float, coins: Int): String {
        val op = (durationSeconds * 60f).toInt()
        val accent = when {
            coins >= 1000 -> "#00FF9F"
            coins >= 200 -> "#FF00AA"
            else -> "#FFE15A"
        }
        return """
{
  "v": "5.9.6",
  "fr": 60,
  "ip": 0,
  "op": $op,
  "w": 1080,
  "h": 1080,
  "nm": "Masken-App_$title",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "pulse_ring",
      "ks": {
        "o": { "a": 0, "k": 100 },
        "r": { "a": 0, "k": 0 },
        "p": { "a": 0, "k": [540, 540, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": { "a": 1, "k": [
          { "t": 0, "s": [20, 20, 100] },
          { "t": ${op / 2}, "s": [100, 100, 100] },
          { "t": $op, "s": [140, 140, 100] }
        ] }
      },
      "shapes": [
        { "ty": "el", "p": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [300, 300] }, "nm": "ellipse" },
        { "ty": "st", "c": { "a": 0, "k": "$accent" }, "o": { "a": 0, "k": 100 }, "w": { "a": 0, "k": 16 }, "lc": 2, "lj": 2, "nm": "stroke" },
        { "ty": "tr", "p": { "a": 0, "k": [0, 0] }, "a": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [100, 100] }, "r": { "a": 0, "k": 0 }, "o": { "a": 1, "k": [
          { "t": 0, "s": [100] },
          { "t": $op, "s": [0] }
        ] } }
      ],
      "ip": 0,
      "op": $op,
      "st": 0,
      "bm": 0
    }
  ]
}
""".trimIndent()
    }
}
