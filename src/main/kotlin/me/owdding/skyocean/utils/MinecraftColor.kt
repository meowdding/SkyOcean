package me.owdding.skyocean.utils

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import me.owdding.skyocean.utils.Utils.unsafeCast
import net.minecraft.util.CommonColors
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.ColorCollection

private fun interface ColorCollectionGetter<Type : Any> {
    fun apply(collection: ColorCollection<Type>): Type
}

enum class MinecraftColor(val dye: DyeColor, private val getter: ColorCollectionGetter<*>) : Translatable {
    WHITE(DyeColor.WHITE, ColorCollection<*>::white),
    ORANGE(DyeColor.ORANGE, ColorCollection<*>::orange),
    MAGENTA(DyeColor.MAGENTA, ColorCollection<*>::magenta),
    LIGHT_BLUE(DyeColor.LIGHT_BLUE, ColorCollection<*>::lightBlue),
    YELLOW(DyeColor.YELLOW, ColorCollection<*>::yellow),
    LIME(DyeColor.LIME, ColorCollection<*>::lime),
    PINK(DyeColor.PINK, ColorCollection<*>::pink),
    GRAY(DyeColor.GRAY, ColorCollection<*>::gray),
    LIGHT_GRAY(DyeColor.LIGHT_GRAY, ColorCollection<*>::lightGray),
    CYAN(DyeColor.CYAN, ColorCollection<*>::cyan),
    PURPLE(DyeColor.PURPLE, ColorCollection<*>::purple),
    BLUE(DyeColor.BLUE, ColorCollection<*>::blue),
    BROWN(DyeColor.BROWN, ColorCollection<*>::brown),
    GREEN(DyeColor.GREEN, ColorCollection<*>::green),
    RED(DyeColor.RED, ColorCollection<*>::red),
    BLACK(DyeColor.BLACK, ColorCollection<*>::black),
    ;

    val paneItem = getColored(Items.STAINED_GLASS_PANE)
    //? if >= 26.4
    val color: Int = getColored(CommonColors.TEXTURE_TINT_COLORS)
    //? else
    //val color: Int = dye.textureDiffuseColor

    fun <Type : Any> getColored(colorCollection: ColorCollection<Type>): Type {
        return getter.unsafeCast<ColorCollectionGetter<Type>>().apply(colorCollection)
    }

    val paneStack: ItemStack by lazy { paneItem.defaultInstance }

    override fun getTranslationKey(): String = "skyocean.minecraft_colors.${name.lowercase()}"

}
