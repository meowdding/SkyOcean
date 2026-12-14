package me.owdding.skyocean.config.features.gambling

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.gambling.vanguard.VanguardGambling
import kotlin.time.DurationUnit

object GamblingConfig : CategoryKt("gambling") {
    override val name = Translated("skyocean.config.gambling")
    override val baseTranslation: String = name.translation

    init {
        separator("dungeons.separator")
    }

    var dungeonsGambling by boolean(false) {
        translation = "dungeons"
    }

    var gamblingInCroesus by boolean(true) {
        translation = "dungeons.croesus"
    }

    var dungeonTime by long(5) {
        translation = "dungeons.time"
        slider = true
        range = 1L..10
    }.duration(DurationUnit.SECONDS)

    init {
        separator("vanguard.separator")
    }

    var vanguardGambling by boolean(false) {
        translation = "vanguard"
    }

    var vanguardHideChat by boolean(true) {
        translation = "vanguard.hide_chat"
    }

    var vanguardMode by enum(VanguardGambling.VanguardMode.PREDEFINED) {
        translation = "vanguard.mode"
    }

    var vanguardTime by long(3) {
        translation = "vanguard.time"
        slider = true
        range = 1L..10
    }.duration(DurationUnit.SECONDS)

    init {
        separator("credits")
    }
}
