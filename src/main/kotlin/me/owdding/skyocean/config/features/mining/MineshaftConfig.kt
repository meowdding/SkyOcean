package me.owdding.skyocean.config.features.mining

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.features.mining.mineshaft.MineshaftAnnouncement.ShaftAnnounceType

object MineshaftConfig : CategoryKt("mineshaft") {
    override val name = Translated("skyocean.config.mining.mineshaft")
    override val baseTranslation: String = name.translation

    var mineshaftFoundPity by boolean(true) {
        translation = "pity_message"
    }

    init {
        separator {
            this.title = "announce.title"
        }
    }

    var shaftAnnouncement by boolean(true) {
        translation = "announce"
    }

    var shaftAnnounceType by enum(ShaftAnnounceType.PARTY) {
        translation = "announce-type"
    }

    var showTitle by boolean(false) {
        translation = "show_title"
    }

    init {
        separator {
            this.title = "waypoint.title"
        }
    }

    var corpseWaypoint by boolean(true) {
        translation = "waypoint"
    }

    init {
        separator {
            this.title = "key-announce.title"
        }
    }

    var keyAnnouncement by boolean(true) {
        translation = "key-announce"
    }


}
