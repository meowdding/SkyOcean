package me.owdding.skyocean.config.features.misc

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.lib.utils.KnownMods
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.config.features.inventory.SackValueConfig
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.item.search.highlight.ItemHighlightMode
import me.owdding.skyocean.utils.MinecraftColor
import me.owdding.skyocean.utils.transparency
import kotlin.time.DurationUnit.SECONDS

object MiscConfig : CategoryKt("misc") {
    override val name = Translated("skyocean.config.misc")
    override val baseTranslation: String = name.translation

    const val ITEM_SEARCH_SECTION = "itemSearch"
    const val TRANSPARENT_ARMOR_SECTION = "transparentArmor"

    var ministerInCalendar by boolean(true) {
        translation = "ministerInCalendar"
    }

    var previousServer by boolean(false) {
        translation = "previousServer"
    }

    var previousServerTime by int(360) {
        translation = "previousServerTime"
    }

    var anvilHelper by boolean(false) {
        translation = "anvilHelper"
    }

    var itemStarStacksize by boolean(false) {
        translation = "itemStarStacksize"
    }

    var revertMasterStars by boolean(false) {
        translation = "revertMasterStars"
    }

    var quickJoinButton by boolean(false) {
        translation = "quickJoinButton"
        searchTerms = listOf("hypixel", "quick", "join", "server")
    }

    var quickJoinText by string("Join {ip}") {
        translation = "quickJoinText"
    }

    var quickJoinIp by string("mc.hypixel.net") {
        translation = "quickJoinIp"
    }

    var fullTextShadow by boolean(false) {
        translation = "fullTextShadow"
    }

    var showHiddenPetCandy by boolean(true) {
        translation = "showHiddenPetCandy"
    }

    var hideEntityFire by boolean(false) {
        translation = "hideEntityFire"
    }

    var showOwnNameTag by boolean(false) {
        translation = "showOwnNameTag"
        searchTerms = listOf("nametag", "name", "tag", "third", "person", "self")
    }

    var hideImplosions by boolean(false) {
        translation = "hideImplosions"
    }

    var museumArmourPieces by boolean(true) {
        translation = "museumArmourPieces"
    }

    var customizationVanillaIntegration by boolean(false) {
        this.translation = "customization_vanilla_integration"
    }

    var totemAnimation by boolean(false) {
        translation = "totemAnimation"
        searchTerms = listOf("bonzo", "spirit", "mask", "phoenix", "pet", "remnant", "eye")
    }

    var queueEstimation by boolean(true) {
        translation = "queueEstimation"
    }

    var ratHitbox by boolean(false) {
        translation = "ratHitbox"
    }

    var stereoPantsMute by boolean(false) {
        translation = "stereoPantsMute"
    }

    init {
        separator(ITEM_SEARCH_SECTION)
    }

    var itemSearchKeybindOnHover by boolean(false) {
        translation = "$ITEM_SEARCH_SECTION.keybindOnHover"
    }

    var itemSearchItemHighlight by enum(MinecraftColor.RED) {
        translation = "$ITEM_SEARCH_SECTION.itemHighlight"
    }

    var itemSearchHighlightMode by enum(ItemHighlightMode.GLASS_PANE) {
        translation = "$ITEM_SEARCH_SECTION.highlightMode"
    }

    var highlightTime by long(10) {
        translation = "$ITEM_SEARCH_SECTION.highlightTime"
        slider = true
        range = 10L..60L
    }.duration(SECONDS)

    var priceSource by enum(SackValueConfig.PriceSource.BAZAAR) {
        translation = "$ITEM_SEARCH_SECTION.priceSource"
    }

    var showTotalValue by boolean(true) {
        translation = "$ITEM_SEARCH_SECTION.showTotalValue"
    }

    var useReiSearchBar by boolean(false) {
        translation = "$ITEM_SEARCH_SECTION.useReiSearchBar"
        condition = KnownMods.REI::installed
    }

    var preserveLastSearch by boolean(false) {
        translation = "$ITEM_SEARCH_SECTION.preserve_search"
    }

    var itemSearchWarpToIsland by boolean(false) {
        translation = "$ITEM_SEARCH_SECTION.warp_to_island"
    }

    var itemSearchMuseumIntegration by boolean(false) {
        translation = "$ITEM_SEARCH_SECTION.museumIntegration"
    }

    init {
        separator(TRANSPARENT_ARMOR_SECTION)
    }

    var transparentArmorSelf by transparency(100) {
        translation = "$TRANSPARENT_ARMOR_SECTION.self"
    }

    var transparentArmorOthers by transparency(100) {
        translation = "$TRANSPARENT_ARMOR_SECTION.others"
    }
}
