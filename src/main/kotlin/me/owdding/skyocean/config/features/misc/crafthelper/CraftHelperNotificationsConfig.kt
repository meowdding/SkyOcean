package me.owdding.skyocean.config.features.misc.crafthelper

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import me.owdding.skyocean.config.utils.GenericDropdown.Companion.soundDropdown
import net.minecraft.sounds.SoundEvents

object CraftHelperNotificationsConfig : ObjectKt() {
    override val baseTranslation: String = "skyocean.config.misc.crafthelper.done_notifications"

    var doneTypes by select<CraftHelperNotificationType> {
        translation = "types"
    }

    var soundEvent by soundDropdown(SoundEvents.PLAYER_LEVELUP) {
        translation = "sound_event"
        condition = { CraftHelperNotificationType.DONE_SOUND in doneTypes }
    }
}
