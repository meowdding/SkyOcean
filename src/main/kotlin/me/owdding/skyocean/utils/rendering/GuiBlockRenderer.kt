package me.owdding.skyocean.utils.rendering

import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import me.owdding.lib.rendering.MeowddingPipState
import me.owdding.skyocean.repo.models.SkyOceanModel
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.gizmos.ArrowGizmo
import net.minecraft.util.LightCoordsUtil
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3x2f
import org.joml.Vector3ic
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.extentions.pushPop
import java.util.function.Supplier

class GuiBlockRenderer : PictureInPictureRenderer<GuiBlockRenderState>() {

    override fun getRenderStateClass(): Class<GuiBlockRenderState> = GuiBlockRenderState::class.java

    override fun renderToTexture(
        renderState: GuiBlockRenderState,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
    ) {
        poseStack.pushPop {
            with(renderState) {
                poseStack.scale(scale, scale, scale)

                poseStack.rotate(Axis.XP.rotationDegrees(rotation.x.toFloat()))
                poseStack.rotate(Axis.YP.rotationDegrees(rotation.y.toFloat()))
                poseStack.rotate(Axis.ZP.rotationDegrees(rotation.z.toFloat()))
                poseStack.translate(-0.5f, 0.5f, 0.5f)

                val gizmos = DrawableGizmoPrimitives()
                ArrowGizmo(Vec3.ZERO, Vec3(0.0, 10.0, 0.0), -1, 2.5f).emit(gizmos, 0f)
                gizmos.submit(submitNodeCollector, CameraRenderState(), true)

                blocks.forEach { (pos, model) ->
                    poseStack.pushPop {
                        poseStack.translate(
                            pos.x().toFloat(),
                            -pos.y().toFloat(),
                            -pos.z().toFloat(),
                        )


                        McClient.self.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT)
                        model.render(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY)
                    }
                }
            }
        }
    }

    override fun getTextureLabel(): String = "skyocean_gui_block_renderer"
    override fun getTranslateY(height: Int, guiScale: Int): Float = height * 0.55f
}

data class GuiBlockRenderState(
    val blocks: Map<Vector3ic, SkyOceanModel>,
    val rotation: Vec3 = Vec3(22.5, 45.0, 0.0),
    override val scale: Float = 20f,
    override val bounds: ScreenRectangle,
    override val scissorArea: ScreenRectangle?,
    override val pose: Matrix3x2f,
) : MeowddingPipState<GuiBlockRenderState>() {
    override fun getFactory(): Supplier<PictureInPictureRenderer<GuiBlockRenderState>> = Supplier { GuiBlockRenderer() }

    override val shrinkToScissor: Boolean
        get() = false

    override val x0: Int = bounds.left()
    override val x1: Int = bounds.right()
    override val y0: Int = bounds.top()
    override val y1: Int = bounds.bottom()
}
