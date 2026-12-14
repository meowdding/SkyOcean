package me.owdding.skyocean.config.features.inventory

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.inventory.accessories.AccessoriesHelper
import me.owdding.skyocean.features.inventory.accessories.AccessoriesHelperScreen
import me.owdding.skyocean.features.inventory.buttons.ButtonConfigScreen
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McScreen

object InventoryConfig : CategoryKt("inventory") {
    override val name = Translated("skyocean.config.inventory")
    override val baseTranslation: String = name.translation

    init {
        obj("sackValue", SackValueConfig) { this.translation = "$baseTranslation.sack_value.enabled" }
        obj("sackHud", SackHudConfig) { this.translation = "$baseTranslation.sack_hud.enabled" }
    }

    var minionHelper by boolean(true) {
        translation = "minion_helper"
    }

    init {
        separator("accessories_helper.info")
    }

    var accessoriesHelper by boolean(true) {
        translation = "accessories_helper"
    }

    var disabledAccessoryIcons by select(*AccessoriesHelper.AccessoryResult.defaultDisabled.toTypedArray()) {
        translation = "accessories_helper.disabled_icons"
    }

    init {
        button {
            title = "accessories_helper.open_screen"
            description = "accessories_helper.open_screen.desc"
            text = "${baseTranslation}.accessories_helper.open_screen.text"

            onClick {
                if (LocationAPI.isOnSkyBlock && !SkyBlockIsland.THE_RIFT.inIsland()) {
                    McClient.setScreen(AccessoriesHelperScreen)
                }
            }
        }
    }

    init {
        separator { title = "inventory_buttons" }
    }

    var inventoryButtons by boolean(false) {
        translation = "inventory_buttons.enabled"
    }

    var renderBehindBackgroundIfInactive by boolean(true) {
        translation = "inventory_buttons.render_behind_background"
    }

    init {
        button {
            title = "inventory_buttons.edit"
            description = "inventory_buttons.edit.desc"
            text = "$baseTranslation.inventory_buttons.open"
            onClick {
                McClient.setScreen(McScreen.self?.let { ButtonConfigScreen(it) })
            }
        }

        separator {
            title = "salvaging_helper"
        }
    }

    var salvagingHelper by boolean(false) {
        translation = "salvaging_helper.enabled"
        this.searchTerms += listOf("salvage", "salvaging", "helper")
    }

    var salvagingHelperHighlight by boolean(true) {
        translation = "salvaging_helper.highlight"
        this.searchTerms += listOf("salvage", "salvaging", "helper")
    }

    var salvagingHelperBlockSalvage by boolean(false) {
        translation = "salvaging_helper.block_salvage"
        this.searchTerms += listOf("salvage", "salvaging", "helper")
    }
}
