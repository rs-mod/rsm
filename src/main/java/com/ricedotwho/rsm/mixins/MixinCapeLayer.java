package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.ricedotwho.rsm.IMixin.LivingEntityRenderStateStorage;
import com.ricedotwho.rsm.type.Color;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CapeLayer.class)
public class MixinCapeLayer {
    @WrapOperation(method = "submit*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entitySolid(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType rsm$modifyCapeRenderType(Identifier texture, Operation<RenderTypes> original, @Local AvatarRenderState state) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return RenderTypes.entityTranslucent(texture);
        }
        return RenderTypes.armorCutoutNoCull(texture);
    }

    @WrapOperation(method = "submit*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V"))
    private void asd(SubmitNodeCollector submitNodeCollector, Model<?> m, Object o, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original) {
        var state = (AvatarRenderState) o;
        var model = (HumanoidModel<AvatarRenderState>) m;
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            var argb = (Color.WHITE.getARGB() & 0x00FFFFFF) | (storage.rsm$getAlpha() << 24);
            submitNodeCollector.submitModel(model, state, poseStack, renderType, state.lightCoords, overlayCoords, argb, null, state.outlineColor);
        } else {
            submitNodeCollector.submitModel(model, state, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
