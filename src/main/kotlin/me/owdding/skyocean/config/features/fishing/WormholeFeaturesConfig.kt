package me.owdding.skyocean.config.features.fishing

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import me.owdding.skyocean.utils.transparency

object WormholeFeaturesConfig : ObjectKt() {
    override val baseTranslation: String = "skyocean.config.fishing.wormhole"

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

    var color by color(0xAA00AA) {
        translation = "color"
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
}
