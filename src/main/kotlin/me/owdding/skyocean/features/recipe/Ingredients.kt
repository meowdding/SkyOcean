package me.owdding.skyocean.features.recipe

import com.mojang.serialization.Codec
import me.owdding.ktcodecs.GenerateCodec
import me.owdding.ktcodecs.GenerateDispatchCodec
import me.owdding.ktcodecs.IncludedCodec
import me.owdding.skyocean.features.item.custom.CustomItems
import me.owdding.skyocean.features.item.custom.data.CustomItemData
import me.owdding.skyocean.features.item.custom.data.CustomItemDataComponents
import me.owdding.skyocean.features.item.custom.data.RotatingModel
import me.owdding.skyocean.features.item.custom.data.UuidKey
import me.owdding.skyocean.features.recipe.crafthelper.data.FetchurCraftHelperRecipe
import me.owdding.skyocean.features.recipe.crafthelper.data.IngredientCraftHelperRecipe
import me.owdding.skyocean.generated.DispatchHelper
import me.owdding.skyocean.generated.SkyOceanCodecs
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.CustomData
import tech.thatgravyboat.repolib.api.recipes.ingredient.CraftingIngredient
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.api.remote.id
import tech.thatgravyboat.skyblockapi.utils.builders.ItemBuilder
import tech.thatgravyboat.skyblockapi.utils.extentions.compoundTag
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import kotlin.reflect.KClass
import kotlin.uuid.Uuid
import tech.thatgravyboat.repolib.api.recipes.ingredient.AttributeIngredient as RepoAttributeIngredient
import tech.thatgravyboat.repolib.api.recipes.ingredient.EnchantmentIngredient as RepoEnchantmentIngredient
import tech.thatgravyboat.repolib.api.recipes.ingredient.ItemIngredient as RepoItemIngredient
import tech.thatgravyboat.repolib.api.recipes.ingredient.PetIngredient as RepoPetIngredient
import tech.thatgravyboat.repolib.api.recipes.ingredient.CurrencyIngredient as RepoCurrencyIngredient

@GenerateDispatchCodec(Ingredient::class)
enum class IngredientType(override val type: KClass<out Ingredient>) : DispatchHelper<Ingredient> {
    ITEM(SkyOceanItemIngredient::class),
    CURRENCY(CurrencyIngredient::class)
    ;

    companion object {
        fun getType(id: String) = IngredientType.entries.firstOrNull { it.id.equals(id, true) } ?: ITEM

        @IncludedCodec
        val ITEM_LIKE: Codec<ItemLikeIngredient> = SkyOceanCodecs.IngredientCodec.codec().xmap({ it as ItemLikeIngredient }, { it })
    }
}

interface Ingredient {
    val amount: Int
    val type: IngredientType

    fun withAmount(amount: Int): Ingredient
    operator fun plus(other: Ingredient): Ingredient {
        return this.withAmount(this.amount + other.amount)
    }
}

interface ItemLikeIngredient : Ingredient {
    val skyblockId: String
    val id: SkyBlockId
    val item: ItemStack
    val itemName: Component

    fun getRecipe() = SimpleRecipeApi.getBestRecipe(id)
}

data class CustomRecipeIngredient(val parents: List<Ingredient>, val name: Component) : ItemLikeIngredient {
    constructor(parent: IngredientCraftHelperRecipe) : this(parent.inputs, Text.of("Custom Recipe"))
    constructor(parent: FetchurCraftHelperRecipe) : this(parent.inputs, Text.of("Fetchur Item") { if (parent.inputs.size > 1) append("s - Any") })

    override val amount: Int = 1
    override val type: IngredientType = IngredientType.ITEM

    private val uuid = UuidKey(Uuid.random())
    override fun withAmount(amount: Int): Ingredient = this
    override val skyblockId: String = "bedrock"
    override val id: SkyBlockId = SkyBlockId.item(skyblockId)
    override val item: ItemStack
        get() = ItemBuilder(Items.PAPER) {
            set(
                DataComponents.CUSTOM_DATA,
                CustomData.of(
                    compoundTag {
                        putString("skyocean:static_item", uuid.uuid.toString())
                    },
                ),
            )
            CustomItems.staticMap[uuid] = CustomItemData(uuid, mutableMapOf()).apply {
                this[CustomItemDataComponents.MODEL] = RotatingModel(
                    parents.filterIsInstance<ItemLikeIngredient>().takeUnless { it.isEmpty() } ?:
                    listOf(SkyOceanItemIngredient(SkyBlockId.item("crafting_table"))),
                )
            }
            name(name)
        }
    override val itemName: Component get() = item.hoverName
}

@GenerateCodec
data class SkyOceanItemIngredient(override val id: SkyBlockId, override val amount: Int = 1) : ItemLikeIngredient {
    override val skyblockId: String = id.skyblockId
    override val item: ItemStack by lazy { id.toItem() }
    override val itemName: Component by lazy { item.hoverName }
    override val type: IngredientType = IngredientType.ITEM

    override fun withAmount(amount: Int) = copy(amount = amount)
}

enum class CurrencyType(val displayName: Component) {
    COIN(Text.of("Coin") { this.color = TextColor.GOLD }),
    BIT(Text.of("Bit") { this.color = TextColor.AQUA }),
    BRASS(Text.of("Brass") { this.color = TextColor.RED }),
    @Deprecated("Was replaced by brass")
    COPPER(Text.of("Brass") { this.color = TextColor.RED }),
    //FOSSIL_DUST(Text.of("Fossil Dust") { this.color = TextColor.WHITE }),
    BRONZE_MEDAL(Text.of("Bronze Medal") { this.color = TextColor.RED }),
    SILVER_MEDAL(Text.of("Silver Medal") { this.color = TextColor.WHITE }),
    GOLD_MEDAL(Text.of("Gold Medal") { this.color = TextColor.GOLD }),
    MOTE(Text.of("Motes") { this.color = TextColor.PINK }),
    NORTH_STAR(Text.of("North Stars") { this.color = TextColor.PINK }),
    PELT(Text.of("Pelt") { this.color = TextColor.MAGENTA }),
    GEM(Text.of("Gems") { this.color = TextColor.GREEN }),
    CHOCOLATE(Text.of("Chocolate") { this.color = TextColor.GOLD }),
    // BINGO_POINT(Text.of("Bingo Point") { this.color = TextColor.GOLD}),
    CARNIVAL_POINT(Text.of("Carnival Token") { this.color = TextColor.YELLOW}),
    KERNEL(Text.of("Kernel") { this.color = TextColor.GOLD}),
    // PEST(Text.of("Pest") { this.color = TextColor.DARK_GREEN}),
    ;

    @Suppress("DEPRECATION")
    fun normalize() = when (this) {
        COPPER -> BRASS
        else -> this
    }

}

@GenerateCodec
data class CurrencyIngredient(override val amount: Int, val currency: CurrencyType) : ItemLikeIngredient {
    override fun withAmount(amount: Int): Ingredient = CurrencyIngredient(amount, currency)
    val displayName: Component get() = currency.displayName
    override val type: IngredientType = IngredientType.CURRENCY
    private val uuid = UuidKey(Uuid.random())
    override val skyblockId: String = "ocean:${currency.name.lowercase()}"
    override val id: SkyBlockId = SkyBlockId.unsafe(skyblockId)
    override val item: ItemStack
        get() = ItemBuilder(Items.PAPER) {
            set(
                DataComponents.CUSTOM_DATA,
                CustomData.of(
                    compoundTag {
                        putString("skyocean:static_item", uuid.uuid.toString())
                    },
                ),
            )
            name(displayName)
        }
    override val itemName: Component get() = item.hoverName

    companion object {
        fun coins(amount: Int) = CurrencyIngredient(amount, CurrencyType.COIN)
    }
}

fun Ingredient.serialize(): String = when (this) {
    is CurrencyIngredient -> "ocean:${currency.name.lowercase()}"
    is ItemLikeIngredient -> this.id.id
    else -> throw UnsupportedOperationException("Can't serialize $this")
}

fun Ingredient.serializeWithAmount(): String = "${serialize()}:$amount"
fun Iterable<Ingredient>.mergeSameTypes(): Iterable<Ingredient> = this.groupBy { it.serialize() }
    .mapValues { (_, ingredient) -> ingredient.first().withAmount(ingredient.sumOf { it.amount }) }
    .values


fun CraftingIngredient.toSkyOceanIngredient(): Ingredient? {
    return when (this) {
        is RepoItemIngredient -> SkyOceanItemIngredient(SkyBlockId.item(this.id()), this.count())
        is RepoPetIngredient -> SkyOceanItemIngredient(SkyBlockId.pet(this.id(), this.tier()), this.count())
        is RepoEnchantmentIngredient -> SkyOceanItemIngredient(SkyBlockId.enchantment(this.id(), this.level()), this.count())
        is RepoAttributeIngredient -> SkyOceanItemIngredient(SkyBlockId.attribute(this.id()), this.count())
        is RepoCurrencyIngredient -> CurrencyIngredient(this.count(), CurrencyType.entries.firstOrNull { it.name == this.currency() } ?: return null)
        else -> null
    }
}

fun Ingredient.toCraftingIngredient(): CraftingIngredient? {
    return when (this) {
        is SkyOceanItemIngredient if this.id.isItem -> RepoItemIngredient(this.id.skyblockId, this.amount)
        is SkyOceanItemIngredient if this.id.isPet -> RepoPetIngredient(this.id.skyblockId, this.id.cleanId.substringAfter(':'), this.amount)
        is SkyOceanItemIngredient if this.id.isEnchantment -> RepoEnchantmentIngredient(
            this.id.skyblockId,
            this.id.cleanId.substringAfter(':').toInt(),
            this.amount,
        )

        is SkyOceanItemIngredient if this.id.isAttribute -> RepoAttributeIngredient(this.id.skyblockId, this.amount)
        else -> null
    }
}
