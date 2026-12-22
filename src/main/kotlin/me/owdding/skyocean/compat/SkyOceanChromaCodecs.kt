package me.owdding.skyocean.compat

import com.mojang.serialization.MapCodec
import me.owdding.chroma.ChromaCodecEntrypoint
import me.owdding.chroma.gradient.TextShader
import me.owdding.skyocean.utils.chat.OceanGradients
import net.minecraft.resources.Identifier
import net.minecraft.util.ExtraCodecs

object SkyOceanChromaCodecs : ChromaCodecEntrypoint{
    override fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>) {
        idMapper.put(OceanGradients.ID, OceanGradients.CODEC)
    }
}
