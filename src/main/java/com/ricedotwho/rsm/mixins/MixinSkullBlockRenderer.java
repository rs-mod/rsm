package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.ricedotwho.rsm.module.impl.render.HidePlayers;
import com.ricedotwho.rsm.type.Color;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SkullBlockRenderer.class)
public class MixinSkullBlockRenderer {
    @WrapOperation(method = "submitSkull", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V"))
    private static <S> void rsm$submitSkull(SubmitNodeCollector instance, Model<S> model, S state, PoseStack poseStack, RenderType renderType, int lightCoords, int overCoords, int outlineColor, Operation<Void> original) {
        if (HidePlayers.extractingSkull != null) {
            instance.submitModel(model, state, poseStack, renderType, lightCoords, overCoords, (Color.WHITE.getARGB() & 0x00FFFFFF) | (HidePlayers.extractingSkull << 24), null, outlineColor);
        } else {
            original.call(instance, model, state, poseStack, renderType, lightCoords, overCoords, outlineColor);
        }
    }
}
