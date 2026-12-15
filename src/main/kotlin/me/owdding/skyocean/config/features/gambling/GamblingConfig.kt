package me.owdding.skyocean.config.features.gambling

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.gambling.vanguard.VanguardGambling
import kotlin.time.DurationUnit

object GamblingConfig : CategoryKt("gambling") {
    override val name = Translated("skyocean.config.gambling")
    override val baseTranslation: String = name.translation

    const val DUNGEONS_SECTION = "dungeons"
    const val VANGUARDS_SECTION = "vanguard"

    init {
        separator("$DUNGEONS_SECTION.separator")
    }


    var dungeonsGambling by boolean(false) {
        translation = DUNGEONS_SECTION
    }

    var gamblingInCroesus by boolean(true) {
        translation = "$DUNGEONS_SECTION.croesus"
    }

    var dungeonTime by long(5) {
        translation = "$DUNGEONS_SECTION.time"
        slider = true
        range = 1L..10
    }.duration(DurationUnit.SECONDS)

    init {
        separator("$VANGUARDS_SECTION.separator")
    }

    var vanguardGambling by boolean(false) {
        translation = VANGUARDS_SECTION
    }

    var vanguardHideChat by boolean(true) {
        translation = "$VANGUARDS_SECTION.hide_chat"
    }

    var vanguardMode by enum(VanguardGambling.VanguardMode.PREDEFINED) {
        translation = "$VANGUARDS_SECTION.mode"
    }

    var vanguardTime by long(3) {
        translation = "$VANGUARDS_SECTION.time"
        slider = true
        range = 1L..10
    }.duration(DurationUnit.SECONDS)

    init {
        separator("credits")
    }
}
