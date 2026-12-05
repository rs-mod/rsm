package com.ricedotwho.rsm.mixins;

import com.ricedotwho.rsm.module.impl.render.NoFrontCamera;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CameraType.class)
public class MixinCameraType {

    @Inject(method = "cycle()Lnet/minecraft/client/CameraType;", at = @At("HEAD"), cancellable = true)
    void rsm$cycleCameraType(CallbackInfoReturnable<CameraType> cir) {
        if (!NoFrontCamera.getInstance().isEnabled()) return;
        int ordinal = ((CameraType) (Object) this).ordinal();
        if (ordinal == 0) {
            cir.setReturnValue(CameraType.THIRD_PERSON_BACK);
        } else if (ordinal == 1) {
            cir.setReturnValue(CameraType.FIRST_PERSON);
        }
    }
}