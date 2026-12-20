package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.ricedotwho.rsm.module.impl.movement.Ether;
import com.ricedotwho.rsm.module.impl.player.CrouchSpeed;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = Camera.class)
public abstract class MixinCamera {

    @Shadow private @Nullable Entity entity;

    @Shadow @Final private Minecraft minecraft;

    @Shadow private float eyeHeight;

    @Shadow private float eyeHeightOld;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;)V", shift = At.Shift.BEFORE))
    public void rsm$modifyCrouchSpeed(CallbackInfo ci) {
        Float factor = CrouchSpeed.getFactor();
        if (factor == null || this.entity == null) return;
        this.eyeHeight = this.eyeHeightOld + ((this.entity.getEyeHeight() - this.eyeHeightOld) * factor);
    }

    @ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(Lnet/minecraft/world/phys/Vec3;)V"), index = 0)
    private Vec3 rsm$modifyPosition(Vec3 pos, @Local float partialTicks) {
        if (Ether.getInstance().shouldOverridePosition() && this.entity == this.minecraft.player) {
            var vec3 = Ether.getInstance().getCameraPosition();
            if (vec3 == null) return pos;
            return vec3.add(0, Mth.lerp(partialTicks, eyeHeightOld, eyeHeight), 0);
        }
        return pos;
    }

    @ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
    private void rsm$modifyPosition(Args args, @Local float partialTicks) {
        if (Ether.getInstance().shouldOverridePosition() && this.entity == this.minecraft.player) {
            var pos = Ether.getInstance().getCameraPosition();
            if (pos == null) return;
            args.setAll(pos.x, pos.y + Mth.lerp(partialTicks, eyeHeightOld, eyeHeight), pos.z);
        }
    }
}
