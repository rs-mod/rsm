package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.ricedotwho.rsm.IMixin.LivingEntityRenderStateStorage;
import com.ricedotwho.rsm.module.impl.render.HidePlayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer {
    @Shadow
    public abstract Identifier getTextureLocation(LivingEntityRenderState state);

    @WrapOperation(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;multiply(II)I")
    )
    public int rsm$submit(int lhs, int rhs, Operation<Integer> original, @Local(argsOnly = true) LivingEntityRenderState state) {
        var colour = original.call(lhs, rhs);
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            return (colour & 0x00FFFFFF) | (storage.rsm$getAlpha() << 24);
        }
        return colour;
    }

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    public void rsm$getRenderType(LivingEntityRenderState state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing, CallbackInfoReturnable<RenderType> cir) {
        if (state instanceof LivingEntityRenderStateStorage storage && storage.rsm$getAlpha() != null) {
            cir.setReturnValue(RenderTypes.entityTranslucent(this.getTextureLocation(state)));
        }
    }

    @ModifyArg(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V"),
            index = 1
    )
    public EntityRenderState rsm$extractRenderState(EntityRenderState state, @Local(argsOnly = true) LivingEntity entity) {
        if (state instanceof LivingEntityRenderStateStorage storage) {
            storage.rsm$setAlpha(HidePlayers.getAlpha(entity));
        }
        return state;
    }
}
