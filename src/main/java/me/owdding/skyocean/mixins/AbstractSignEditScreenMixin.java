package me.owdding.skyocean.mixins;

//? if < 26.4 *it now uses a normal edit box* {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.owdding.skyocean.features.text.TextReplacements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.util.TriState;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractSignEditScreen.class)
public class AbstractSignEditScreenMixin {

    @WrapMethod(method = "extractSignText")
    private void disableTextReplacements(GuiGraphicsExtractor graphics, Vector2f cursorPosOutput, Operation<Void> original) {
        TextReplacements.setOverride(TriState.FALSE, () -> original.call(graphics, cursorPosOutput));
    }


}
*///? }
