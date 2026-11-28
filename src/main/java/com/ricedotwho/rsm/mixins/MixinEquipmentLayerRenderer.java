package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.ricedotwho.rsm.IMixin.LivingEntityRenderStateStorage;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EquipmentLayerRenderer.class)
public class MixinEquipmentLayerRenderer {
    @WrapOperation(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;getColorForLayer(Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;I)I")
    )
    public <S> int rsm$modifyColour(EquipmentClientInfo.Layer layer, int dyeColor, Operation<Integer> original, @Local(argsOnly = true) S state) {
        var colour = original.call(layer, dyeColor);
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return (colour & 0x00FFFFFF) | (storage.rsm$getAlpha() << 24);
        }
        return colour;
    }

    @ModifyExpressionValue(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "CONSTANT", args = "intValue=-1")
    )
    public <S> int rsm$modifyColour(int original, @Local(argsOnly = true) S state) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return (original & 0x00FFFFFF) | (storage.rsm$getAlpha() << 24);
        }
        return original;
    }

    @WrapOperation(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    public <S> RenderType rsm$modifyRenderLayer(Identifier texture, Operation<RenderType> original, @Local(argsOnly = true) S state) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture);
    }

    @WrapOperation(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCullGlint(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    public <S> RenderType rsm$modifyRenderLayerGlint(Identifier texture, Operation<RenderType> original, @Local(argsOnly = true) S state) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture);
    }

    @WrapOperation(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorTrim(Lnet/minecraft/resources/Identifier;Z)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    public <S> RenderType rsm$modifyRenderLayer(Identifier texture, boolean decal, Operation<RenderType> original, @Local(argsOnly = true) S state) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture, decal);
    }
}
