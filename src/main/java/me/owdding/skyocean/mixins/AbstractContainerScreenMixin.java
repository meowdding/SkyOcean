package me.owdding.skyocean.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.skyocean.features.inventory.buttons.InvButtons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @Inject(
        method = "extractContents",
        at = @At("TAIL")
    )
    public void onBackgroundDrawEnd(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        InvButtons.INSTANCE.onScreenBackgroundAfter((AbstractContainerScreen<?>) (Object) this, graphics);
    }
}
