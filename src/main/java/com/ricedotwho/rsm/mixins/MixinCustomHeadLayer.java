package com.ricedotwho.rsm.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ricedotwho.rsm.IMixin.LivingEntityRenderStateStorage;
import com.ricedotwho.rsm.module.impl.render.HidePlayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomHeadLayer.class)
public class MixinCustomHeadLayer {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("HEAD"))
    public void rsm$submitCustomLayer(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            HidePlayers.extractingSkull = storage.rsm$getAlpha();
        }
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("TAIL"))
    public void rsm$submitCustomLayerTail(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            HidePlayers.extractingSkull = null;
        }
    }
}
