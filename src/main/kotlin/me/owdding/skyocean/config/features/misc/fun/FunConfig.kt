package me.owdding.skyocean.config.features.misc.`fun`

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.utils.GenericDropdown.Companion.entityTypeDropdown
import me.owdding.skyocean.features.misc.`fun`.TimberSoundOption
import me.owdding.skyocean.features.misc.`fun`.TimberTextureOption
import me.owdding.skyocean.features.misc.`fun`.animal.PlayerAnimals
import me.owdding.skyocean.utils.tags.EntityTagKey
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntityTypes

object FunConfig : CategoryKt("fun") {
    override val name get() = Translated("skyocean.config.misc.fun")
    override val baseTranslation: String = name.translation
    
    var playerAnimals by enum(PlayerAnimals.PlayerAnimalState.NONE) {
        this.translation = "player_animals"
    }

    val entityType: EntityType<*> by entityTypeDropdown(
        EntityTypes.CAT,
        BuiltInRegistries.ENTITY_TYPE.toList().filter { it in EntityTagKey.LIVING_ENTITIES },
    ) {
        this.translation = "player_animals.type"
    }

    val outsideSkyblock by boolean(false) {
        this.translation = "player_animals.outside_skyblock"
    }

    init {
        obj("player_animals_config", PlayerAnimalConfig) {
            this.translation = "$baseTranslation.player_animals.config"
        }
        PlayerAnimals.registerModifiers()
    }

    var timberSilly by boolean(false) {
        this.translation = "timberSilly"
    }

    var timberTexture by enum(TimberTextureOption.SUGARCOAT) {
        this.translation = "timber_texture"
    }

    var timberSound by enum(TimberSoundOption.TIMBER) {
        this.translation = "timber_sound"
    }
}
