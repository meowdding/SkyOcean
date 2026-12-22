package me.owdding.skyocean.utils.rendering

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.UniformType
import earth.terrarium.olympus.client.utils.Orientation
import me.owdding.skyocean.SkyOcean
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import org.joml.Matrix3x2f
import org.joml.Vector2i

object InventoryRenderer {

    //~ if >= 26.4 'GUI_TEXTURED_SNIPPET' -> 'GLOBALS_SNIPPET'
    val INVENTORY_BACKGROUND = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 *they inlined the gui textured snippet, this is just what it did* {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .withVertexShader("core/position_tex_color")
        //? }

        .withLocation(SkyOcean.id("inventory"))
        .withFragmentShader(SkyOcean.id("core/inventory"))
        .withCull(false)
        //? < 26.3
        //.withShaderDefine("NO_LAYOUT")
        .withBindGroupLayout(
            BindGroupLayout.builder()
                .withUniform(POLY_UNIFORM_NAME, UniformType.UNIFORM_BUFFER)
                .build(),
        )
        .build()

    //~ if >= 26.4 'GUI_TEXTURED_SNIPPET' -> 'GLOBALS_SNIPPET'
    val MONO_INVENTORY_BACKGROUND: RenderPipeline = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 *they inlined the gui textured snippet, this is just what it did* {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .withVertexShader("core/position_tex_color")
        //? }

        .withLocation(SkyOcean.id("mono_inventory"))
        .withFragmentShader(SkyOcean.id("core/mono_inventory"))
        .withCull(false)
        //? < 26.3
        //.withShaderDefine("NO_LAYOUT")
        .withBindGroupLayout(
            BindGroupLayout.builder()
                .withUniform(MONO_UNIFORM_NAME, UniformType.UNIFORM_BUFFER)
                .build(),
        )
        .build()


    fun renderMonoInventory(graphics: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, size: Int, orientation: Orientation, color: Int) {
        graphics.guiRenderState.addPicturesInPictureState(
            MonoInventoryPipState(
                x,
                y,
                x + width,
                y + height,
                graphics.scissorStack.peek(),
                Matrix3x2f(graphics.pose()),
                size,
                color,
                orientation == Orientation.VERTICAL,
            ),
        )
    }

    fun renderNormalInventory(graphics: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, columns: Int, rows: Int, color: Int) {
        graphics.guiRenderState.addPicturesInPictureState(
            PolyInventoryPipState(
                x,
                y,
                x + width,
                y + height,
                graphics.scissorStack.peek(),
                Matrix3x2f(graphics.pose()),
                Vector2i(columns, rows),
                color,
            ),
        )
    }
}
