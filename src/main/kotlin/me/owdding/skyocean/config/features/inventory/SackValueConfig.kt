package me.owdding.skyocean.config.features.inventory

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import me.owdding.skyocean.helpers.InventorySideGui

object SackValueConfig : ObjectKt(), Translatable {
    override val baseTranslation: String = "skyocean.config.inventory.sack_value"
    override fun getTranslationKey(): String = "$baseTranslation.edit"

    var enabled by boolean(true) {
        this.translation = "enabled"
    }

    var alignment by enum(InventorySideGui.Alignment.RIGHT_OF_INVENTORY) {
        this.translation = "alignment"
    }

    var priceSource by enum(PriceSource.BAZAAR) {
        this.translation = "price_source"
    }

    var showInSackOfSacks by boolean(true) {
        this.translation = "show_in_sack_of_sacks"
    }

    var hideItemsWithNoValue by boolean(true) {
        this.translation = "hide_items_with_no_value"
    }

    var showTotalValue by boolean(true) {
        this.translation = "show_total_value"
    }

    enum class PriceSource : Translatable {
        BAZAAR,
        NPC,
        ;

        override fun getTranslationKey() = "$baseTranslation.price_source.${this.name.lowercase()}"
    }
}
