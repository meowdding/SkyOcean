package me.owdding.skyocean.config.features.mining

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt

object ScathaConfig : CategoryKt("scatha") {
    override val name = Translated("skyocean.config.mining.scatha")
    override val baseTranslation: String = name.translation

    var wormAnnouncer by boolean(true) {
        translation = "wormAnnouncer"
    }

    var wormCooldown by boolean(true) {
        translation = "wormCooldown"
    }

    var petDropTitle by boolean(true) {
        translation = "wormPetTitle"
    }
}
