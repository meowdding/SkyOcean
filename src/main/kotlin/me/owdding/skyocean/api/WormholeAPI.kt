package me.owdding.skyocean.api

import me.owdding.ktmodules.Module
import me.owdding.lib.extensions.ceil
import me.owdding.skyocean.events.RegisterSkyOceanCommandEvent
import me.owdding.skyocean.events.fishing.FishCatchEvent
import me.owdding.skyocean.events.fishing.WormholeEvent
import me.owdding.skyocean.features.fishing.WormholeFeatures
import me.owdding.skyocean.utils.Utils.hasMaxSpeed
import me.owdding.skyocean.utils.Utils.roundToHalf
import me.owdding.skyocean.utils.chat.ChatUtils.sendWithPrefix
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket
import org.joml.Vector3f
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.hypixel.ServerChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.level.PacketReceivedEvent
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McLevel
import tech.thatgravyboat.skyblockapi.utils.extentions.currentInstant
import tech.thatgravyboat.skyblockapi.utils.extentions.since
import tech.thatgravyboat.skyblockapi.utils.text.Text
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@Module
object WormholeAPI {

    val wormholes: List<WormholeData>
        field = mutableListOf<WormholeData>()

    var lastWormholeFish = Instant.DISTANT_PAST
        private set

    private const val MAX_RADIUS = 9 // squared
    private val islands = listOf(SkyBlockIsland.LOTUS_ATOLL, SkyBlockIsland.CRIMSON_ISLE)

    @Subscription
    private fun onCatch(event: FishCatchEvent) {
        val hookY = event.hookPos.y
        val hookPosD = event.hookPos.toVector3f()

        wormholes.filter {
            val y = it.pos?.y ?: return@filter false
            abs(hookY - y) < 3
        }.minByOrNull { it.pos?.distanceSquared(hookPosD) ?: Float.MAX_VALUE }?.let {
            it.fishedIn = true
            lastWormholeFish = currentInstant()
        }
    }

    @Subscription(ServerChangeEvent::class)
    private fun onServerChange() {
        wormholes.clear()
    }

    @Subscription
    @OnlyOnSkyBlock
    private fun onParticle(event: PacketReceivedEvent) {
        if (!inWormholeIsland()) return

        val packet = event.packet as? ClientboundLevelParticlesPacket ?: return
        if (!packet.isHotSpotParticle()) return

        val iterator = wormholes.iterator()
        while (iterator.hasNext()) {
            val wormhole = iterator.next()
            if (wormhole.lastParticleTime.since() > 3.seconds) {
                iterator.remove()
                WormholeEvent.Despawn(wormhole).post(SkyBlockAPI.eventBus)
            }
        }

        val searchRadius = MAX_RADIUS * 2

        val closestMatch = wormholes.asSequence().mapNotNull { entry ->
            val pos = entry.pos ?: return@mapNotNull null
            val distanceSq = (packet.x - pos.x).pow(2) + (packet.z - pos.z).pow(2)

            if (distanceSq > searchRadius) return@mapNotNull null
            entry to distanceSq
        }.minByOrNull { it.second }?.first

        val isNew = closestMatch == null
        val wormhole = closestMatch ?: WormholeData().also { wormholes.add(it) }

        wormhole.addParticle(packet.x, packet.y, packet.z)

        if (isNew) {
            WormholeEvent.Spawn(wormhole).post(SkyBlockAPI.eventBus)
        }

        calcDepth(wormhole)

        if (WormholeFeatures.shouldHideParticles()) event.cancel()
    }

    private fun ClientboundLevelParticlesPacket.isHotSpotParticle(): Boolean {
        return when (this.particle.type) {
            ParticleTypes.ENCHANT -> this.count == 4 && this.hasMaxSpeed(-1.2f)
            ParticleTypes.PORTAL -> this.count == 5 && this.hasMaxSpeed(0.25f)
            else -> false
        }
    }

    @Subscription
    private fun onCommand(event: RegisterSkyOceanCommandEvent) {
        event.registerWithCallback("reset_wormholes") {
            wormholes.clear()
            Text.of("Cleared Wormhole locations").sendWithPrefix()
        }
    }

    fun inWormholeIsland() = SkyBlockIsland.inAnyIsland(islands)

    private fun BlockPos.isFluid(): Boolean = !McLevel[this].fluidState.isEmpty

    fun calcDepth(wormholeData: WormholeData) {
        if (wormholeData.depth != null) return

        val pos: Vector3f = wormholeData.pos ?: return
        val r: Double = wormholeData.radius ?: return

        val centerX = pos.x
        val centerY = pos.y
        val centerZ = pos.z

        val blockPosInWormhole: MutableSet<BlockPos> = mutableSetOf()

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

                    blockPosInWormhole.add(BlockPos(x, y, z))
                    blockPosInWormhole.add(BlockPos(x, y, symZ))
                    blockPosInWormhole.add(BlockPos(symX, y, z))
                    blockPosInWormhole.add(BlockPos(symX, y, symZ))
                }
            }
        }

        var depth = 1

        // in theory the height check could fail early if hypixel ever starts using negative y coordinates but i dont think this matters for now
        while (depth <= centerY.ceil() && blockPosInWormhole.isNotEmpty()) {
            blockPosInWormhole.removeAll { pos -> !pos.below(depth).isFluid() }
            if (blockPosInWormhole.isEmpty()) {
                wormholeData.depth = depth - 1
                break
            }
            depth++
        }
    }


}

data class WormholeData(
    var pos: Vector3f? = null,
    var radius: Double? = null,
    var depth: Int? = null,
    var fishedIn: Boolean = false,
) {
    var lastParticleTime: Instant = currentInstant()

    private var minX: Double = Double.MAX_VALUE
    private var maxX: Double = -Double.MAX_VALUE
    private var minZ: Double = Double.MAX_VALUE
    private var maxZ: Double = -Double.MAX_VALUE

    fun addParticle(x: Double, y: Double, z: Double) {
        lastParticleTime = currentInstant()

        if (x < minX) minX = x
        if (x > maxX) maxX = x
        if (z < minZ) minZ = z
        if (z > maxZ) maxZ = z

        val centerX = (minX + maxX) / 2.0
        val centerZ = (minZ + maxZ) / 2.0
        this.pos = Vector3f(centerX.toFloat(), y.toFloat(), centerZ.toFloat())

        this.radius = ((maxX - minX) / 2.0).roundToHalf() // Hopefully good enough and we don't need to consider Z direction
    }
}
