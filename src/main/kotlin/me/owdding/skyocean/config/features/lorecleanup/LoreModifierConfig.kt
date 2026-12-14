package me.owdding.skyocean.config.features.lorecleanup

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.features.item.lore.DyeHexLoreModifier

object LoreModifierConfig : CategoryKt("lore_modifiers") {
    override val name = Translated("skyocean.config.lore_modifiers")
    override val baseTranslation: String = name.translation

    init {
        separator {
            title = "modifications"
            description = "modifications.desc"
        }
    }

    var enableDrillCleanup by boolean(false) {
        this.translation = "drill_modifications"
    }

    var dungeonQuality by boolean(false) {
        this.translation = "dungeon_quality"
    }

    var compactLevelBars by boolean(false) {
        this.translation = "compact_level_bars"
    }

    var prehistoryEggBlocksWalked by boolean(false) {
        this.translation = "armadillo_blocks_walked"
    }

    var enableStoragePreview by boolean(false) {
        this.translation = "storage_preview"
    }

    var museumDonation by boolean(false) {
        this.translation = "museum_donation"
    }

    var dyeHex by boolean(false) {
        this.translation = "dye_hex"
    }

    var dyePosition by enum(DyeHexLoreModifier.DyePosition.LEFT) {
        this.translation = "dye_pos"
        searchTerms += listOf("left", "middle", "right")
    }

    var midasBidBreakdown by boolean(false) {
        this.translation = "midas_bid_breakdown"
    }
}
