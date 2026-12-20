package me.owdding.skyocean.features.item

import com.mojang.blaze3d.buffers.Std140Builder
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.buffers.GpuBuffer
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.UniformType
import me.owdding.ktmodules.Module
import me.owdding.lib.accessor.RenderPipelineBuilderAccessor
import me.owdding.lib.extensions.withOverrideLocation
import me.owdding.lib.utils.MemoizeUtil
import me.owdding.skyocean.SkyOcean.id
import me.owdding.skyocean.config.features.inventory.RarityOutlinesConfig
import me.owdding.skyocean.utils.extensions.getRealRarity
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.state.gui.GuiItemRenderState
import net.minecraft.util.ARGB
import net.minecraft.util.Util
import net.minecraft.world.item.ItemStack
import org.lwjgl.system.MemoryStack
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.datatype.getData
import java.util.OptionalInt
import java.util.function.BiFunction

//? if >= 26.4
import net.minecraft.client.gui.GuiPipeline

/*
Maybe add Leather color as outline color sometime
 */
@Module
object RarityOutlines {
    fun RenderPipeline.Builder.withShaderDefineColor(name: String, color: Int): RenderPipeline.Builder {
        val accessor = this as RenderPipelineBuilderAccessor
        accessor.`meowddinglib$define`(name, "vec4(${ARGB.redFloat(color)}, ${ARGB.greenFloat(color)}, ${ARGB.blueFloat(color)}, ${ARGB.alphaFloat(color)})")
        return this
    }

    @JvmStatic
    //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
    fun createPipeline(item: GuiItemRenderState, base: GuiPipeline): GuiPipeline {
        if (!RarityOutlinesConfig.enabled) return base
        val rarity = item.itemStackRenderState().getData(RARITY) ?: return base
        val baseRarity = item.itemStackRenderState().getData(BASE_RARITY).asOptionalInt()

        //~ if >= 26.4 'GUI_TEXTURED_PREMULTIPLIED_ALPHA_OUTLINED.apply' -> 'guiTexturedPremultipliedAlphaOutlined'
        val pipeline = guiTexturedPremultipliedAlphaOutlined(rarity, baseRarity)
        // pipeline hasn't finished compiling yet
        //? if 26.3
        //if (RenderSystem.getCompiledPipelineNullable(pipeline) == null) return base

        return pipeline
    }

    fun Int?.asOptionalInt(): OptionalInt = OptionalInt.of(this ?: return OptionalInt.empty())

    @JvmStatic
    fun attachData(output: ItemStackRenderState, item: ItemStack) {
        val modifiedRarity = RarityOutlinesConfig.color(item.getData(DataTypes.RARITY))
        val baseRarity = RarityOutlinesConfig.color(item.getRealRarity())
        modifiedRarity?.let { output.setData(RARITY, it) }

        if (RarityOutlinesConfig.baseRarityGlint && baseRarity != modifiedRarity) {
            baseRarity?.let { output.setData(BASE_RARITY, it) }
        }
    }

    private val RARITY_BIND_GROUP: BindGroupLayout = BindGroupLayout.builder()
        .withUniform(Buffer.NAME, UniformType.UNIFORM_BUFFER)
        .build()

    //? if < 26.4 {
    /*@JvmField
    val GUI_TEXTURED_PREMULTIPLIED_ALPHA_OUTLINED: BiFunction<Int, OptionalInt, RenderPipeline> = Util.memoize { color, baseRarity ->
        RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(id("rarity_outlines/$color"))
            .withVertexShader(id("core/rarity_outlines"))
            .withFragmentShader(id("core/rarity_outlines"))
            .withShaderDefineColor("RARITY_COLOR", color)
            .apply {
                if (baseRarity.isPresent) {
                    withShaderDefine("IS_RARITY_UPGRADE").withShaderDefineColor("BASE_RARITY_COLOR", baseRarity.asInt)
                }

                //? < 26.3
                //withShaderDefine("NO_LAYOUT")
            }
            .withBindGroupLayout(RARITY_BIND_GROUP)
            .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
            .build()
    }
    *///? } else {

    val pipelineCache = MemoizeUtil.memoize { pipeline: RenderPipeline -> GuiPipeline.of { pipeline } }
    fun guiTexturedPremultipliedAlphaOutlined(color: Int, baseRarity: OptionalInt): GuiPipeline {
        return pipelineCache(RenderPipelines.dynamicPipeline(color to baseRarity, "meowdding/skyocean/rarity-outlines") { [color, baseRarity] ->
            RenderPipelines.finishDynamicPipeline(
                RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)

                    // gui textured things
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)

                    .withOverrideLocation(id("rarity_outlines/$color"))
                    .withVertexShader(id("core/rarity_outlines"))
                    .withFragmentShader(id("core/rarity_outlines"))
                    .withShaderDefineColor("RARITY_COLOR", color)
                    .apply {
                        if (baseRarity.isPresent) {
                            withShaderDefine("IS_RARITY_UPGRADE").withShaderDefineColor("BASE_RARITY_COLOR", baseRarity.asInt)
                        }
                    }
                    .withBindGroupLayout(RARITY_BIND_GROUP)
                    .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)),
                "skyocean/rarity_outlines", false, null
            ) {}
        })
    }
    //? }

    @JvmField
    val RARITY: RenderStateDataKey<Int> = RenderStateDataKey.create { id("rarity").toString() }

    @JvmField
    val BASE_RARITY: RenderStateDataKey<Int> = RenderStateDataKey.create { id("base_rarity").toString() }

    object Buffer {

        const val NAME = "SkyoceanRarityUniform"

        @JvmStatic
        private val UBO_SIZE = Std140SizeCalculator()
            .putFloat()   // width.toFloat()
            .putFloat()   // slotSize.toFloat()
            .putFloat()   // RarityOutlinesConfig.sampleAmount
            .putFloat()   // RarityOutlinesConfig.sampleDistance
            .putFloat()   // RarityOutlinesConfig.alphaCutoff
            .putFloat()   // RarityOutlinesConfig.outlineAlpha
            .putInt()     // 0 = Square, 1 = Circle
            .putInt()     // Selected gui scale
            .get()

        private var buffer: GpuBuffer? = null

        fun update(width: Int, slotSize: Int, guiScale: Int) {
            val currentBuffer = buffer
            if (currentBuffer == null || currentBuffer.isClosed) buffer = RenderSystem.getDevice().createBuffer(
                { "SkyOcean Rarity UBO" },
                GpuBuffer.USAGE_UNIFORM or GpuBuffer.USAGE_COPY_DST,
                UBO_SIZE.toLong(),
            )
            MemoryStack.stackPush().use {
                val data = Std140Builder.onStack(it, UBO_SIZE)
                    .putFloat(width.toFloat())
                    .putFloat(slotSize.toFloat())
                    .putFloat(RarityOutlinesConfig.sampleAmount)
                    .putFloat(RarityOutlinesConfig.sampleDistance)
                    .putFloat(RarityOutlinesConfig.alphaCutoff)
                    .putFloat(RarityOutlinesConfig.outlineAlpha)
                    .putInt(RarityOutlinesConfig.kernelType)
                    .putInt(guiScale)
                    .get()
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer!!.slice(), data)
            }
        }

        @JvmStatic
        fun getGpuBuffer(): GpuBuffer? = buffer
    }
}
