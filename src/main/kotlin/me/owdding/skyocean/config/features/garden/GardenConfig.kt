package me.owdding.skyocean.config.features.garden

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.features.garden.PestWarning
import me.owdding.skyocean.helpers.InventorySideGui

object GardenConfig : CategoryKt("garden") {
    override val name = Translated("skyocean.config.garden")
    override val baseTranslation: String = name.translation

    var pestBaitType by boolean(true) {
        translation = "pest_bait_type"
    }

    var pestBaitAlignment by enum(InventorySideGui.Alignment.RIGHT_OF_INVENTORY) {
        translation = "pest_bait_alignment"
    }

    var deskPestHighlight by boolean(true) {
        translation = "desk_pest_highlight"
    }

    var pestWarning by boolean(true) {
        translation = "pest_warning"
    }

    var pestWarningAmount by enum(PestWarning.PestWarningAmountOptions.AUTO) {
        translation = "pest_warning_amount"
    }

    var pestWarningDelay by long(30) {
        translation = "pest_warning_delay"
        slider = true
        range = 1L..60L
    }.duration(SECONDS)

    init {
        obj("crop_fever_effect", CropFeverEffectsConfig) { translation = "$baseTranslation.crop_fever_effect" }
    }
}

