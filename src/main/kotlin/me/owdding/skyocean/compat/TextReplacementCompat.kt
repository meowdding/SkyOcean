package me.owdding.skyocean.compat

import me.owdding.skyocean.features.text.TextReplacements
import net.minecraft.network.chat.Component
import java.util.function.UnaryOperator

object TextReplacementCompat {

    // the minecraft dev plugin doesn't properly work with getting fields with the Kotlin language adapter
    @Suppress("unused")
    val replacer: UnaryOperator<Component> = {
        TextReplacements.ignoringDisabledScreen {
            TextReplacements.apply(it)
        }
    }

}
