package me.owdding.skyocean.mixins.features.customize;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.owdding.skyocean.features.item.custom.CustomItemsHelper;
import net.minecraft.Optionull;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {

    @WrapOperation(
        //~ if >= 26.4 ')V' -> ')I'
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )
    )
    public <T> T replaceArmorTrim(ItemStack instance, DataComponentType<T> type, Operation<T> original) {
        return CustomItemsHelper.replace(instance, type, original);
    }

    @WrapMethod(
        //~ if >= 26.4 ')V' -> ')I'
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I"
    )
    //~ if >= 26.4 'void' -> 'int'
    public int replaceArmorTrim(
        EquipmentClientInfo.LayerType layerType,
        ResourceKey<EquipmentAsset> equipmentAssetId,
        Model<?> model,
        Object state,
        ItemStack itemStack,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        Identifier playerTextureOverride,
        int outlineColor,
        int order,
        //~ if >= 26.4 'Void' -> 'Integer'
        Operation<Integer> original
    ) {
        var equippable = Optionull.map(
            CustomItemsHelper.getData(itemStack, DataComponents.EQUIPPABLE),
            it -> it.assetId().orElse(null)
        );
        //? if >= 26.4 >>+ 'return'
        return original.call(layerType,
            equippable != null ? equippable : equipmentAssetId,
            model,
            state,
            itemStack,
            poseStack,
            submitNodeCollector,
            lightCoords,
            playerTextureOverride,
            outlineColor,
            order);
    }

}
