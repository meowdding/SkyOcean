package me.owdding.skyocean.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.owdding.skyocean.features.text.TextReplacements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.util.TriState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MultiLineEditBox.class)
public class MultiLineEditBoxMixin {

    @WrapMethod(method = "extractContents")
    private void disableTextReplacements(
        GuiGraphicsExtractor graphics,
        //? if < 26.4
        //int mouseX, int mouseY, float a,
        Operation<Void> original
    ) {
        TextReplacements.setOverride(TriState.FALSE, () -> original.call(graphics/*? if < 26.4 >> ')'*//*, mouseX, mouseY, a*/));
    }

}
