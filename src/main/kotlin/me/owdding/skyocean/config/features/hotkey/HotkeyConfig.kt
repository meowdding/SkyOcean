package me.owdding.skyocean.config.features.hotkey

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.features.hotkeys.ConditionalHotkeyScreen
import tech.thatgravyboat.skyblockapi.helpers.McClient

object HotkeyConfig : CategoryKt("hotkeys") {
    override val name = Translated("skyocean.config.hotkeys")
    override val baseTranslation: String = name.translation

    val enabled by boolean(true) {
        translation = "enabled"
    }

    val sequenceInputDelay by long(250) {
        translation = "sequence_input_delay"
        slider = true
        // 1t <-> 2s
        range = 50L..2000L
    }

    init {
        button {
            title = "edit"
            description = "edit.desc"
            text = "$baseTranslation.edit.text"
            onClick {
                McClient.setScreen(ConditionalHotkeyScreen)
            }
        }
    }

    val disabled get() = !enabled

}
