package me.owdding.skyocean.config.features.misc.crafthelper

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.item.sources.ItemSources
import me.owdding.skyocean.features.recipe.crafthelper.display.CraftHelperFormat
import me.owdding.skyocean.features.recipe.crafthelper.display.CraftHelperLocation

object CraftHelperConfig : CategoryKt("crafthelper") {
    override val name = Translated("skyocean.config.misc.crafthelper")
    override var baseTranslation: String = name.translation

    init {
        separator("separator")
    }


    var enabled by boolean(true) {
        translation = "enabled"
    }

    var quickSet by boolean(true) {
        translation = "quick_set"
    }

    var hideCompleted by boolean(true) {
        translation = "hideCompleted"
    }

    var parentAmount by boolean(true) {
        translation = "parentAmount"
    }

    var noRootItems by boolean(false) {
        translation = "disableRootItems"
    }

    var disallowedSources by select<ItemSources> {
        translation = "disallowedItemSources"
    }

    var position by enum(CraftHelperLocation.LEFT_OF_INVENTORY) {
        translation = "position"
    }

    var margin by int(10) {
        translation = "margin"
    }

    val doneNotificationConfig by obj(CraftHelperNotificationsConfig) {
        translation = "${baseTranslation}.done_notifications"
    }

    var formatter by enum(CraftHelperFormat.TREE) {
        translation = "tree_formatter"
    }

    var rawFormatterHideCompleted by boolean(false) {
        translation = "raw_formatter_hide_completed"
    }

    var enableOverlay by boolean(false) {
        translation = "enable_hud_overlay"
    }

    var overlayBackground by boolean(false) {
        translation = "overlay_background"
    }

    var countdown by boolean(false) {
        translation = "skyocean.config.misc.crafthelper.countdown"
    }

    init {
        separator("transformers")
    }

    var compactedCutoffDegree by int(0) {
        translation = "transformers.compacted_cutoff_degree"
        range = 0..5
        slider = true
    }
}
