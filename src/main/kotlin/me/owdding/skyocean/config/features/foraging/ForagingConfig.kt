package me.owdding.skyocean.config.features.foraging

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.duration
import kotlin.time.DurationUnit

object ForagingConfig : CategoryKt("foraging") {
    override val name = Translated("skyocean.config.foraging")
    override val baseTranslation: String = name.translation

    var hotfStackSize by boolean(true) {
        translation = "hotf.stackSize"
    }

    var hotfTotalProgress by boolean(true) {
        translation = "hotf.totalProgress"
    }

    var hotfDisplayShiftCost by boolean(true) {
        translation = "hotf.shiftCost"
    }

    var hotfDisplayTotalLeft by boolean(true) {
        translation = "hotf.totalLeft"
    }

    var hotfReminder by boolean(true) {
        translation = "hotf.reminder"
    }

    var reminderTitle by boolean(true) {
        translation = "hotf.reminderTitle"
    }

    var hotfRepeatReminder by boolean(false) {
        translation = "hotf.repeatReminder"
    }
    var hotfReminderInterval by long(30) {
        translation = "hotf.reminderInterval"
        slider = true
        range = 5L..180L
    }.duration(DurationUnit.SECONDS)

}
