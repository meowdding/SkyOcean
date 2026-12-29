package me.owdding.skyocean.features.recipe.crafthelper

import com.mojang.blaze3d.platform.InputConstants
import me.owdding.ktmodules.Module
import me.owdding.lib.events.ItemListEvent
import me.owdding.skyocean.ApiDebug
import me.owdding.skyocean.config.SkyOceanKeybind
import me.owdding.skyocean.config.features.misc.crafthelper.CraftHelperConfig
import me.owdding.skyocean.config.features.misc.crafthelper.CraftHelperNotificationType
import me.owdding.skyocean.data.profile.CraftHelperStorage
import me.owdding.skyocean.data.profile.CraftHelperStorage.setSelected
import me.owdding.skyocean.features.item.sources.ItemSources
import me.owdding.skyocean.features.recipe.RepoApiRecipe
import me.owdding.skyocean.features.recipe.crafthelper.data.NormalCraftHelperRecipe
import me.owdding.skyocean.features.recipe.crafthelper.data.RepoLibRecipeTree
import me.owdding.skyocean.features.recipe.crafthelper.eval.ItemTracker
import me.owdding.skyocean.features.recipe.crafthelper.views.CraftHelperState
import me.owdding.skyocean.features.recipe.crafthelper.views.SimpleRecipeView
import me.owdding.skyocean.features.recipe.crafthelper.visitors.CompactedResourceCutoffTreeTransformer
import me.owdding.skyocean.utils.Utils.refreshScreen
import me.owdding.skyocean.utils.Utils.text
import me.owdding.skyocean.utils.chat.ChatUtils
import me.owdding.skyocean.utils.chat.ChatUtils.sendWithPrefix
import me.owdding.skyocean.utils.debug.DebugBuilder
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.TimePassed
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenKeyReleasedEvent
import tech.thatgravyboat.skyblockapi.api.events.time.TickEvent
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId.Companion.getSkyBlockId
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McScreen
import tech.thatgravyboat.skyblockapi.utils.extentions.getHoveredSlot
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.bold
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import java.util.concurrent.atomic.AtomicReference
import java.util.function.UnaryOperator

@Module
object CraftHelperManager {
    var lastData: CraftHelperRecipe? = null
    var hasBeenNotified = false
    var lastEvaluatedRoot: AtomicReference<CraftHelperState?> = AtomicReference()
    private val keybind = SkyOceanKeybind("crafthelper", InputConstants.KEY_V)

    fun clear() {
        CraftHelperStorage.clear()
        CraftHelperStorage.save()
    }

    fun resolve(resetLayout: () -> Unit, clear: () -> Unit): CraftHelperTree? {
        val tree = try {
            CraftHelperStorage.data?.resolve(resetLayout, clear)
        } catch (_: ArithmeticException) {
            text("Craft Helper amount is too large. Please choose a smaller amount.")
                .withColor(TextColor.RED).sendWithPrefix()
            clear()
            resetLayout()
            lastEvaluatedRoot.set(null)
            null
        } ?: return null
        return getTransformers().fold(tree) { tree, op -> op.apply(tree) }
    }

    fun getTransformers(): List<UnaryOperator<CraftHelperTree>> = buildList {
        CraftHelperConfig.compactedCutoffDegree.takeIf { it > 0 }?.let {
            add { tree -> CompactedResourceCutoffTreeTransformer.apply(it, tree) }
        }
    }

    @Subscription(TickEvent::class)
    @TimePassed("5t")
    private fun onTick() {
        if (lastData != CraftHelperStorage.data) {
            this.lastData = CraftHelperStorage.data
            hasBeenNotified = false
            lastEvaluatedRoot.set(null)
        }
        val tree = resolve({}, ::clear) ?: return
        SimpleRecipeView {
            if (it.path != "root") return@SimpleRecipeView
            lastEvaluatedRoot.set(it)
            if (!it.childrenDone) return@SimpleRecipeView
            if (hasBeenNotified) return@SimpleRecipeView
            hasBeenNotified = true
            CraftHelperConfig.doneNotificationConfig.doneTypes.forEach(::doneNotification)
        }.visit(tree, ItemTracker(ItemSources.craftHelperSources - CraftHelperConfig.disallowedSources.toSet()))
    }

    fun doneNotification(type: CraftHelperNotificationType) {
        when (type) {
            CraftHelperNotificationType.DONE_MESSAGE -> {
                text("You have all materials to craft ") {
                    CraftHelperStorage.selectedItem?.toItem()?.hoverName?.let { item ->
                        append("${CraftHelperStorage.selectedAmount}x ") { color = TextColor.GREEN }
                        append(item)
                    } ?: append("your selected craft helper tree")
                    append("!")
                }.sendWithPrefix()
            }

            CraftHelperNotificationType.DONE_TITLE -> {
                val title = CraftHelperStorage.selectedItem?.let {
                    Text.of {
                        append(ChatUtils.ICON_WITH_SPACE)
                        append("${CraftHelperStorage.selectedAmount}x ") { color = TextColor.GREEN }
                        append(it.toItem().hoverName)
                        append(" Craftable!") { color = TextColor.GREEN }
                    }
                } ?: Text.of {
                    append("CraftHelper Item Craftable!") { this.color = TextColor.GREEN }
                }
                McClient.setTitle(title, null, 0f, 3f, 0.5f)
            }

            CraftHelperNotificationType.DONE_SOUND -> {
                McClient.playSound(CraftHelperConfig.doneNotificationConfig.soundEvent)
            }
        }
    }

    @Subscription
    @OnlyOnSkyBlock
    private fun onItemListKeybind(event: ScreenKeyReleasedEvent.Pre) {
        if (!keybind.matches(event)) return
        setItem(McScreen.asMenu?.getHoveredSlot()?.item)
    }

    @Subscription
    @OnlyOnSkyBlock
    private fun onItemListKeybind(event: ItemListEvent.HoveredItemKeyPress) {
        if (!keybind.key.matches(event.event)) return
        setItem(event.stack)
    }

    @Subscription
    @OnlyOnSkyBlock
    private fun onItemListWidget(event: ItemListEvent.RecipeButtonAdd) {
        event.itemStack.getSkyBlockId() ?: return
        event.register(
            Button.builder(Text.of("\uD83E\uDE93")) {
                if (McScreen.isShiftDown) {
                    CraftHelperStorage.addToIngredientRecipe(RepoLibRecipeTree(RepoApiRecipe(event.recipe)))
                    Text.of("Appended ") {
                        append(event.itemStack.hoverName) {
                            this.bold = true
                        }
                        append(" to current CraftHelper Recipe.")
                    }.sendWithPrefix()
                } else {
                    CraftHelperStorage.setRepoLibRecipe(RepoApiRecipe(event.recipe))
                    Text.of("Set selected Crafthelper item to ") {
                        append(event.itemStack.hoverName) {
                            this.bold = true
                        }
                    }.sendWithPrefix()
                }
            }.apply {
                tooltip(Tooltip.create(Text.multiline("Set as SkyOcean CraftHelper Item", Text.of("Shift to append", TextColor.GRAY))))
                size(12, 12)
            }.build(),
        )
    }

    fun setItem(item: ItemStack?) {
        val item = item?.takeUnless { it.isEmpty } ?: return

        if (item.getSkyBlockId() == null) {
            Text.of("Item ") {
                append(item.hoverName)
                append(" does not have a SkyBlockId, cannot be selected as CraftHelper item")
                color = TextColor.RED
            }.sendWithPrefix("crafthelper_no_id")
            return
        }

        if (McScreen.isShiftDown) {
            CraftHelperStorage.addToIngredientRecipe(NormalCraftHelperRecipe(SkyBlockId.fromItem(item)))
            McScreen.refreshScreen()

            Text.of("Appended ") {
                append(item.hoverName) {
                    this.bold = true
                }
                append(" to current CraftHelper Recipe.")
            }.sendWithPrefix()
        } else {
            setSelected(SkyBlockId.fromItem(item))
            McScreen.refreshScreen()

            Text.of("Set selected Crafthelper item to ") {
                append(item.hoverName) {
                    this.bold = true
                }
            }.sendWithPrefix()
        }
    }

    @ApiDebug("Craft Helper")
    internal fun debug(builder: DebugBuilder) = with(builder) {
        field("Selected", CraftHelperStorage.selectedItem)
        field("Amount", CraftHelperStorage.selectedAmount)
        iterable("Allowed Sources", ItemSources.craftHelperSources - CraftHelperConfig.disallowedSources.toSet()) {
            literal(it.name)
        }
        val itemTracker = ItemTracker(ItemSources.craftHelperSources - CraftHelperConfig.disallowedSources.toSet())
        field(
            "Total Items Tracked", itemTracker.items.values.flatten().sumOf { it.amount },
            copyValue = buildString {
                appendLine("Currencies")
                appendLine()
                itemTracker.currencies.entries.sortedByDescending { [_, amount] -> amount }.forEach { [type, amount] ->
                    appendLine("- $type: ${amount.toFormattedString()}")
                }
                appendLine()
                appendLine("Items")
                itemTracker.items.entries.sortedByDescending { [_, value] -> value.sumOf { it.amount } }.forEach { [id, sources] ->
                    append("- ")
                    append(id)
                    append(": ")
                    append(sources.sumOf { it.amount }.toFormattedString())
                    append(" (")
                    append(sources.map { 1 shl it.source.ordinal }.reduce(Int::or).toString(32))
                    append(")")
                    appendLine()
                }

            },
        )
    }
}
