package me.owdding.skyocean.features.recipe.crafthelper.display

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import me.owdding.skyocean.config.features.misc.crafthelper.CraftHelperConfig

enum class CraftHelperFormat : Translatable {
    TREE,
    RAW,
    ;

    override fun getTranslationKey(): String = "${CraftHelperConfig.baseTranslation}.tree_formatter.${name.lowercase()}"
}
