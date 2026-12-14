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
        separator("itemSearch")
    }

    var itemSearchKeybindOnHover by boolean(false) {
        translation = "itemSearch.keybindOnHover"
    }

    var itemSearchItemHighlight by enum(MinecraftColor.RED) {
        translation = "itemSearch.itemHighlight"
    }

    var itemSearchHighlightMode by enum(ItemHighlightMode.GLASS_PANE) {
        translation = "itemSearch.highlightMode"
    }

    var highlightTime by long(10) {
        translation = "itemSearch.highlightTime"
        slider = true
        range = 10L..60L
    }.duration(SECONDS)

    var priceSource by enum(SackValueConfig.PriceSource.BAZAAR) {
        translation = "itemSearch.priceSource"
    }

    var showTotalValue by boolean(true) {
        translation = "itemSearch.showTotalValue"
    }

    var useReiSearchBar by boolean(false) {
        translation = "itemSearch.useReiSearchBar"
        condition = KnownMods.REI::installed
    }

    var preserveLastSearch by boolean(false) {
        translation = "itemSearch.preserve_search"
    }

    var itemSearchWarpToIsland by boolean(false) {
        translation = "itemSearch.warp_to_island"
    }

    var itemSearchMuseumIntegration by boolean(false) {
        translation = "itemSearch.museumIntegration"
    }

    init {
        separator("transparentArmor")
    }

    var transparentArmorSelf by transparency(100) {
        translation = "transparentArmor.self"
    }

    var transparentArmorOthers by transparency(100) {
        translation = "transparentArmor.others"
    }
}
