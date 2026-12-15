package me.owdding.skyocean.config.features.inventory

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import me.owdding.skyocean.features.inventory.sackhud.SackHudEditScreen
import tech.thatgravyboat.skyblockapi.helpers.McClient

object SackHudConfig : ObjectKt(), Translatable {
    override val baseTranslation: String = "skyocean.config.inventory.sack_hud"
    override fun getTranslationKey(): String = "$baseTranslation.edit"

    var enabled by boolean(true) {
        translation = "enabled"
    }

    var background by boolean(true) {
        translation = "background"
    }

    var editorTheme by enum(EditorTheme.DARK) {
        translation = "editor_theme"
    }

    init {
        button {
            title = "open_editor"
            description = "open_editor.desc"
            text = "$baseTranslation.open_editor.text"
            onClick {
                McClient.setScreenAsync { SackHudEditScreen() }
            }
        }
    }

    enum class EditorTheme : Translatable {
        LIGHT,
        DARK,
        ;

        override fun getTranslationKey() = "$baseTranslation.editor_theme.${this.name.lowercase()}"
    }
}
