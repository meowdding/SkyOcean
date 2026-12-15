package me.owdding.skyocean.config.features.mining

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.duration
import me.owdding.skyocean.config.separator
import me.owdding.skyocean.features.mining.ForgeReminder
import kotlin.time.DurationUnit

object MiningConfig : CategoryKt("mining") {

    override val name = Translated("skyocean.config.mining")
    override val baseTranslation: String = name.translation

    var modifyCommissions by boolean(true) {
        translation = "modifyCommissions"
    }

    var chAreaWalls by boolean(false) {
        translation = "ch.area_walls"
    }

    var puzzlerSolver by boolean(true) {
        translation = "puzzler"
    }

    var fetchurHelper by boolean(true) {
        translation = "fetchur"
    }

    var forgeReminder by boolean(true) {
        translation = "forge_reminder"
    }

    var forgeReminderDelay by int(1) {
        translation = "forge_reminder_delay"
        slider = true
        range = 1..30
    }

    var forgeReminderAction by enum(ForgeReminder.ForgeReminderAction.WARP) {
        translation = "forge_reminder_action"
        searchTerms += listOf("call", "fred", "warp")
    }

    var forgeReminderBusy by boolean(false) {
        translation = "forge_reminder_busy"
    }

    init {
        separator("hotm")
    }

    var hotmStackSize by boolean(true) {
        translation = "hotm.stackSize"
    }

    var hotmTotalProgress by boolean(true) {
        translation = "hotm.totalProgress"
    }

    var hotmDisplayShiftCost by boolean(true) {
        translation = "hotm.shiftCost"
    }

    var hotmDisplayTotalLeft by boolean(true) {
        translation = "hotm.totalLeft"
    }

    var hotmReminder by boolean(true) {
        translation = "hotm.reminder"
    }

    var reminderTitle by boolean(true) {
        translation = "hotm.reminderTitle"
    }

    var hotmRepeatReminder by boolean(false) {
        translation = "hotm.repeatReminder"
    }
    var hotmReminderInterval by long(30) {
        translation = "hotm.reminderInterval"
        slider = true
        range = 5L..180L
    }.duration(DurationUnit.SECONDS)

    init {
        separator("metal_detector")
    }

    var metalDetectorSolver by boolean(false) {
        translation = "metal_detector.metalDetector"
    }

    var playDingOnFind by boolean(true) {
        translation = "metal_detector.playDingOnFind"
    }

    var showTitleOnFind by boolean(true) {
        translation = "metal_detector.showTitleOnFind"
    }
}
