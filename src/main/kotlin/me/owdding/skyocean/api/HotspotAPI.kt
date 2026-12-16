package me.owdding.skyocean.api

import com.teamresourceful.resourcefullib.common.color.Color
import earth.terrarium.olympus.client.constants.MinecraftColors
import me.owdding.ktmodules.Module
import me.owdding.lib.extensions.ceil
import me.owdding.skyocean.events.RegisterSkyOceanCommandEvent
import me.owdding.skyocean.events.fishing.FishCatchEvent
import me.owdding.skyocean.events.fishing.HotspotEvent
import me.owdding.skyocean.features.fishing.HotspotFeatures
import me.owdding.skyocean.utils.RemoteStrings
import me.owdding.skyocean.utils.Utils.hasMaxSpeed
import me.owdding.skyocean.utils.Utils.roundToHalf
import me.owdding.skyocean.utils.chat.ChatUtils.sendWithPrefix
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket
import net.minecraft.world.phys.Vec3
import org.intellij.lang.annotations.Language
import org.joml.Vector2d
import org.joml.Vector3f
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.entity.EntityRemovedEvent
import tech.thatgravyboat.skyblockapi.api.events.entity.NameChangedEvent
import tech.thatgravyboat.skyblockapi.api.events.hypixel.ServerChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.level.PacketReceivedEvent
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McLevel
import tech.thatgravyboat.skyblockapi.utils.extentions.currentInstant
import tech.thatgravyboat.skyblockapi.utils.extentions.forEachBelow
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedName
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.asComponent
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.time.Instant

@Module
object HotspotAPI {

    private val PARTICLE_COLOR = Vector3f(1.0f, 0.4117647f, 0.7058824f)

    private val _hotspots = mutableMapOf<Vector2d, HotspotData>()
    val hotspots: Collection<HotspotData> get() = _hotspots.values

    var lastHotspotFish = Instant.DISTANT_PAST
        private set

    @Subscription
    @OnlyOnSkyBlock
    private fun onNameChanged(event: NameChangedEvent) {
        val pos = event.infoLineEntity.position()
        val type = HotspotType.getType(event.literalComponent) ?: return
        val hotspot = _hotspots.getOrPut(pos.toVec2d()) {
            HotspotData(id = event.infoLineEntity.id, type = type)
        }

        BlockPos.containing(pos).forEachBelow(3) {
            val fluid = McLevel[it].fluidState

            if (!fluid.isEmpty) {
                hotspot.pos = Vector3f(pos.x.toFloat(), it.y + fluid.getHeight(event.infoLineEntity.level(), it) + 0.1f, pos.z.toFloat())
                HotspotEvent.Spawn(hotspot).post(SkyBlockAPI.eventBus)
                return
            }
        }
    }

    @Subscription
    private fun onCatch(event: FishCatchEvent) {
        val hookY = event.hookPos.y
        val hookPosD = event.hookPos.toVector3f()
        _hotspots.values.filter {
            val y = it.pos?.y ?: return@filter false
            abs(hookY - y) < 3
        }.minByOrNull { it.pos?.distanceSquared(hookPosD) ?: Float.MAX_VALUE }?.let {
            it.fishedIn = true
            lastHotspotFish = currentInstant()
        }
    }

    @Subscription(ServerChangeEvent::class)
    private fun onServerChange() = _hotspots.clear()

    @Subscription
    @OnlyOnSkyBlock
    private fun onEntityRemoved(event: EntityRemovedEvent) {
        val pos = event.entity.position().toVec2d()
        val hotspot = _hotspots[pos] ?: return
        if (hotspot.id == event.entity.id) {
            _hotspots.remove(pos)
            HotspotEvent.Despawn(hotspot).post(SkyBlockAPI.eventBus)
        }
    }

    @Subscription
    @OnlyOnSkyBlock
    private fun onParticle(event: PacketReceivedEvent) {
        val packet = event.packet as? ClientboundLevelParticlesPacket ?: return
        if (!packet.isHotSpotParticle()) return

        val maxHotspotSize = when (LocationAPI.island) {
            SkyBlockIsland.CRIMSON_ISLE, SkyBlockIsland.TORRHUS_CANYON -> 25.0
            SkyBlockIsland.JERRYS_WORKSHOP, SkyBlockIsland.LOTUS_ATOLL, SkyBlockIsland.HUB -> 16.0
            else -> 9.0
        }

        val maxDistanceSquared = maxHotspotSize + 0.5

        val match = _hotspots.values.asSequence().mapNotNull { entry ->
            val pos = entry.pos ?: return@mapNotNull null

            val distanceSquared = (packet.x - pos.x).pow(2) + (packet.z - pos.z).pow(2)
            if (distanceSquared > maxDistanceSquared) return@mapNotNull null

            entry to distanceSquared
        }.minByOrNull { it.second } ?: return

        val radius = sqrt(match.second).roundToHalf()

        // Count how often a specific radius was calculated and use the most common one
        // Should fix stuff like Crab Pets making it flicker
        val counts = match.first.radiusCounts
        counts[radius] = (counts[radius] ?: 0) + 1
        match.first.radius = counts.maxByOrNull { it.value }?.key

        calcDepth(match.first)

        // particles canceled
        if (HotspotFeatures.shouldHideParticles()) event.cancel()
    }

    private fun ClientboundLevelParticlesPacket.isHotSpotParticle(): Boolean {
        if (LocationAPI.island == SkyBlockIsland.CRIMSON_ISLE) {
            return this.particle.type == ParticleTypes.SMOKE && (this.count == 5 || this.count == 2)
        }

        val options = this.particle as? DustParticleOptions ?: return false
        if (options.color != PARTICLE_COLOR) return false

        // (a bit less) strict bs :-D
        if (this.count != 0) return false
        if (this.xDist != 1f) return false
        if (!this.hasMaxSpeed(1f)) return false

        return true
    }

    @Subscription
    private fun onCommand(event: RegisterSkyOceanCommandEvent) {
        event.registerWithCallback("reset_hotspots") {
            _hotspots.clear()
            Text.of("Cleared Hotspot locations").sendWithPrefix()
        }
    }

    private fun Vec3.toVec2d(): Vector2d = Vector2d(this.x, this.z)

    private fun BlockPos.isFluid(): Boolean = !McLevel[this].fluidState.isEmpty

    fun calcDepth(hotspotData: HotspotData) {
        if (hotspotData.depth != null) return

        val pos: Vector3f = hotspotData.pos ?: return
        val r: Double = hotspotData.radius ?: return

        val centerX = pos.x
        val centerY = pos.y
        val centerZ = pos.z

        val blockPosInHotspot: MutableSet<BlockPos> = mutableSetOf()

        val minX = floor(centerX - r).toInt()
        val minZ = floor(centerZ - r).toInt()
        val maxX = centerX.toInt()
        val maxZ = centerZ.toInt()

        for (x in minX..maxX) {
            for (z in minZ..maxZ) {
                val distX = centerX - x
                val distZ = centerZ - z

                if (distX * distX + distZ * distZ <= (r * r) + 1) {
                    val symX = (centerX - (x - centerX)).toInt()
                    val symZ = (centerZ - (z - centerZ)).toInt()

                    val y = centerY.ceil()

                    blockPosInHotspot.add(BlockPos(x, y, z))
                    blockPosInHotspot.add(BlockPos(x, y, symZ))
                    blockPosInHotspot.add(BlockPos(symX, y, z))
                    blockPosInHotspot.add(BlockPos(symX, y, symZ))
                }
            }
        }

        var depth = 1

        // in theory the height check could fail early if hypixel ever starts using negative y coordinates but i dont think this matters for now
        while (depth <= centerY.ceil() && blockPosInHotspot.isNotEmpty()) {
            blockPosInHotspot.removeAll { pos -> !pos.below(depth).isFluid() }
            if (blockPosInHotspot.isEmpty()) {
                hotspotData.depth = depth - 1
                break
            }
            depth++
        }
    }
}

data class HotspotData(
    internal val id: Int,
    val type: HotspotType,
    var pos: Vector3f? = null,
    var radius: Double? = null,
    var depth: Int? = null,
    var fishedIn: Boolean = false,
    val prompt: HotspotPromptData = HotspotPromptData(),
) {
    val radiusCounts = mutableMapOf<Double, Int>()
}

data class HotspotPromptData(
    var prompted: Boolean = false,
    var announced: Boolean = false,
)

private val hotspotGroup = RemoteStrings.resolve("HotspotType")

enum class HotspotType(val color: Color, @Language("regexp") regex: String, val announcementName: String) {
    SEA_CREATURE(MinecraftColors.DARK_AQUA, "\\+\\d+. Sea Creature Chance", "Sea Creature Chance"),
    FISHING_SPEED(MinecraftColors.AQUA, "\\+\\d+. Fishing Speed", "Fishing Speed"),
    DOUBLE_HOOK(MinecraftColors.BLUE, "\\+\\d+. Double Hook Chance", "Double Hook Chance"),
    TREASURE(MinecraftColors.GOLD, "\\+\\d+. Treasure Chance", "Treasure Chance"),
    TROPHY_FISH(MinecraftColors.GOLD, "\\+\\d+. Trophy Chance", "Trophy Chance"),
    SHARD(MinecraftColors.YELLOW, "Chance of .+ Shard", "Shard Chance"),
    UNKNOWN(MinecraftColors.LIGHT_PURPLE, "", ""),
    ;

    private val displayName = toFormattedName()
    val displayComponent: Component = displayName.asComponent { this.color = this@HotspotType.color.value }
    override fun toString(): String = displayName

    val regex: Regex by hotspotGroup.regex(regex, name.lowercase() + "_regex")

    companion object {

        fun getType(input: String): HotspotType? {
            for (type in entries) {
                if (type == UNKNOWN) continue
                if (type.regex.matches(input)) return type
            }
            return null
        }
    }
}
