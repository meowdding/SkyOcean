package me.owdding.skyocean.features.garden.cropfever

import me.owdding.lib.displays.Displays
import me.owdding.lib.overlays.Position
import me.owdding.lib.overlays.Rect
import me.owdding.skyocean.config.features.garden.CropFeverEffectsConfig
import me.owdding.skyocean.config.hidden.OverlayPositions
import me.owdding.skyocean.utils.TickTracker
import me.owdding.skyocean.utils.Utils.unaryPlus
import me.owdding.skyocean.utils.items.ItemStackBlueprint
import me.owdding.skyocean.utils.levelBound
import me.owdding.skyocean.utils.rendering.Overlay
import me.owdding.skyocean.utils.rendering.SkyOceanOverlay
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.platform.pushPop
import tech.thatgravyboat.skyblockapi.platform.scale
import tech.thatgravyboat.skyblockapi.platform.translate
import tech.thatgravyboat.skyblockapi.utils.extentions.currentInstant
import java.util.concurrent.ThreadLocalRandom
import kotlin.time.Instant

@Overlay
object CoinRainOverlay : SkyOceanOverlay() {

    override val name: Component = +"overlays.crop_fever_effects.coin_rain"
    override val position: Position = OverlayPositions.cropFeverCoinRain
    override val bounds: Pair<Int, Int> get() = McClient.window.guiScaledWidth to McClient.window.guiScaledHeight
    override val editBounds: Rect get() = Rect(0, 0, 0, 0)
    override val enabled: Boolean get() = CropFeverEffects.isFeverActive

    data class FallingCoin(val x: Float, val spawnTime: Instant, val speed: Float, val item: ItemStack)

    val fallingCoinsList = mutableListOf<FallingCoin>()
    private val random = ThreadLocalRandom.current()
    private val ticktracker = TickTracker()

    fun headBlueprintFromIdentifier(model: Identifier): ItemStackBlueprint {
        val stack = ItemStack(Items.PAPER)
        stack.set(DataComponents.ITEM_MODEL, model)
        return ItemStackBlueprint(stack)
    }

    private val coinRainBlueprints by lazy {
        fun hypixelId(str: String): Identifier = Identifier.fromNamespaceAndPath("hypixel_skyblock", "item/uncategorized/$str")
        listOf(
            hypixelId("1_coin"),
            hypixelId("10_coin"),
            hypixelId("100_coin"),
            hypixelId("1000_coin"),
            hypixelId("10000_coin"),
            hypixelId("100000_coin"),
            hypixelId("1000000_coin"),
            hypixelId("10000000_coin"),
            hypixelId("100000000_coin"),
        ).map { headBlueprintFromIdentifier(it) }
    }

    private val coinRainItems by lazy { levelBound { coinRainBlueprints.map { it.create() } } }

    override fun extract(graphics: GuiGraphicsExtractor/*, mouseX, mouseY*/) {
        val now = currentInstant()
        val width = McClient.window.guiScaledWidth
        val height = McClient.window.guiScaledHeight
        val minFallSpeed = height * 0.9f
        val maxFallSpeed = height * 1.1f

        val iterator = fallingCoinsList.iterator()
        while (iterator.hasNext()) {
            val coin = iterator.next()
            val y = coin.speed * ((now - coin.spawnTime).inWholeMilliseconds / 1000f)

            if (y > height * 1.2f) {
                iterator.remove()
                continue
            }

            graphics.pushPop {
                graphics.translate(coin.x, y)
                graphics.scale(3, 3)
                Displays.item(coin.item).extract(graphics, -8, -(height * 0.05).toInt())
            }
        }

        val shouldCoinsKeepSpawning = (now - CropFeverEffects.startTime) < CropFeverEffectsConfig.coinRainDuration
        val coinMultiplier = if (CropFeverEffectsConfig.coinRainSpawnMultiplier.ordinal > 0) {
            CropFeverEffectsConfig.coinRainSpawnMultiplier.mult
        } else {
            val referenceArea = 480f * 270f //1920x1080 at GUI Scale 4
            val scaledArea = width * height
            (scaledArea / referenceArea).coerceAtLeast(1f).toInt()
        }
        if (shouldCoinsKeepSpawning && ticktracker.consume()) {
            repeat(coinMultiplier) { // this might cause a performance issues at high resolutions, im not sure
                fallingCoinsList.add(
                    FallingCoin(
                        x = random.nextFloat() * width,
                        spawnTime = now,
                        speed = minFallSpeed + random.nextFloat() * (maxFallSpeed - minFallSpeed),
                        item = coinRainItems.getValue().random(),
                    ),
                )
            }
        }
    }
}
