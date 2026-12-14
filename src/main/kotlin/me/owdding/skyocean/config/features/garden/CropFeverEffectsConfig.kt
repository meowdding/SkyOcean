package me.owdding.skyocean.config.features.garden

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import com.teamresourceful.resourcefulconfigkt.api.builders.EntriesBuilder
import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.config.translation
import me.owdding.skyocean.features.garden.cropfever.CropFeverEffects
import kotlin.time.DurationUnit

object CropFeverEffectsConfig : ObjectKt(), Translatable {
    override val baseTranslation: String = "skyocean.config.garden.crop_fever_effect"
    override fun getTranslationKey(): String = "$baseTranslation.config_title"

    const val SOUND_SECTION = "sound_section"
    const val VISUAL_SECTION = "visual_section"

    var enabled by observable(
        boolean(false) {
            translation = "enabled"
        },
    ) { _, new ->
        if (!new && CropFeverEffects.isFeverActive) CropFeverEffects.turnOff()
    }

    init {
        separator(SOUND_SECTION)
    }

    var startingSound by boolean(true) {
        translation = "$SOUND_SECTION.startingSound"
    }

    var rngSound by boolean(true) {
        translation = "$SOUND_SECTION.rngSound"
    }

    var backgroundMusic by boolean(true) {
        translation = "$SOUND_SECTION.backgroundMusic"
    }

    var useRegularSounds by boolean(false) {
        translation = "$SOUND_SECTION.useRegularSounds"
    }

    init {
        separator(VISUAL_SECTION)
    }

    var hueShiftingShader by boolean(true) {
        translation = "$VISUAL_SECTION.hueShiftingShader"
    }

    var shiftingShaderSpeed by enum(CropFeverEffects.ShiftingSpeedOptions.NORMAL) {
        translation = "$VISUAL_SECTION.hueShiftingShader.shiftingSpeed"
    }

    var coinRain by boolean(true) {
        translation = "$VISUAL_SECTION.coinRain"
    }

    var coinRainDuration by long(3) {
        translation = "$VISUAL_SECTION.coinRain.duration"
        slider = true
        range = 1L..60
    }.duration(DurationUnit.SECONDS)

    var coinRainSpawnMultiplier by enum(CropFeverEffects.CoinRainSpawnMultiplierOptions.AUTO) {
        translation = "$VISUAL_SECTION.coinRain.spawnMultiplier"
    }

    init {
        separator("credits")
    }

    private fun EntriesBuilder.separator(translation: String) = separator {
        this.translation = translation
    }
}
