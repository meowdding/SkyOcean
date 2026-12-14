package me.owdding.skyocean.config.features.combat

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import com.teamresourceful.resourcefulconfigkt.api.builders.TypeBuilder

object SlayerConfig : CategoryKt("slayer") {
    override val name = Translated("skyocean.config.slayer")
    override val baseTranslation: String = name.translation

    var enableBlazeHighlight by boolean(true) {
        translation = "highlights.blaze"
        applyRenderChestCondition()
    }

    var highlightOwnBoss by boolean(true) {
        translation = "highlights.own_boss"
        applyRenderChestCondition()
    }

    var highlightMini by boolean(true) {
        translation = "highlights.minis"
        applyRenderChestCondition()
    }

    var highlightBigBoys by boolean(true) {
        translation = "highlights.minis.big_boys"
        applyRenderChestCondition()
    }

    private fun TypeBuilder.applyRenderChestCondition() {
        //? if renderchest {
        condition = { true }
        //?} else {
        //condition = { false }
        //?}
    }
}
