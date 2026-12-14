package me.owdding.skyocean.config.features.fishing

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.requiresChunkRebuild

object FishingConfig : CategoryKt("fishing") {
    override val name = Translated("skyocean.config.fishing")
    override val baseTranslation: String = name.translation
    
    var enableTrophyNumbers by boolean(false) {
        translation = "trophy_numbers"
    }

    var hookTextScaleToggle by boolean(false) {
        translation = "hook_text_scale_toggle"
    }

    var hookTextScale by float(1f) {
        range = 0.25f..5f
        slider = true
        translation = "hook_text_scale"
    }

    var lavaReplacement by requiresChunkRebuild(
        boolean(false) {
            translation = "lava_replacement"
        },
    )

    var fixBobber by boolean(true) {
        translation = "bobber_fix"
    }

    var bobberTime by boolean(false) {
        translation = "bobber_time"
    }

    var hideOtherBobbers by boolean(false) {
        translation = "hide_other_bobbers"
    }

    init {
        obj("hotspot", HotspotFeaturesConfig) {
            translation = "$baseTranslation.hotspot"
        }
        obj("wormhole", WormholeFeaturesConfig) {
            translation = "$baseTranslation.wormhole"
        }
    }

}
