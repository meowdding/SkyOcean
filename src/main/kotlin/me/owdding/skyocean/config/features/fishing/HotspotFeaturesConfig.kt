package me.owdding.skyocean.config.features.fishing

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import me.owdding.skyocean.utils.transparency
import tech.thatgravyboat.skyblockapi.api.profile.party.PartyAPI
import tech.thatgravyboat.skyblockapi.helpers.McClient

object HotspotFeaturesConfig : ObjectKt() {
    override val baseTranslation: String = "skyocean.config.fishing.hotspot"

    var warning by boolean(false) {
        translation = "warning"
    }

    init {
        separator {
            title = "highlight"
        }
    }

    var circleSurface by boolean(true) {
        translation = "circle_surface"
    }

    var circleOutline by boolean(true) {
        translation = "circle_outline"
    }

    var circleColumn by boolean(false) {
        translation = "circle_column"
    }

    var circleMatchesPlayerY by boolean(false) {
        translation = "circle_matches_player_y"
    }

    var hideParticles by boolean(true) {
        translation = "hide_particles"
    }

    var surfaceTransparency by transparency(50) {
        translation = "surface_transparency"
    }

    var outlineTransparency by transparency(100) {
        translation = "outline_transparency"
    }

    var columnTransparency by transparency(25) {
        translation = "column_transparency"
    }

    init {
        separator {
            title = "announcements"
        }
    }

    var announce by enum(AnnouncementType.OFF) {
        translation = "announcements.announce"
    }

    var chatType by enum(ChatType.PARTY_ONLY) {
        translation = "announcements.chat_type"
    }

    enum class AnnouncementType {
        OFF,
        MANUAL,
        AUTOMATIC,
        ;
    }

    enum class ChatType(val announce: (String) -> Unit) {
        PARTY_ONLY(
            { chat ->
                if (PartyAPI.inParty) {
                    McClient.sendCommand("pc $chat")
                }
            },
        ),
        CURRENT({ McClient.connection?.sendChat(it) }),
        ;
    }
}
