package com.ricedotwho.rsm.mixins;

import com.ricedotwho.rsm.module.impl.movement.Ether;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = Camera.class)
public abstract class MixinCamera {

    @Shadow private @Nullable Entity entity;

    @Shadow @Final private Minecraft minecraft;

    @ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(Lnet/minecraft/world/phys/Vec3;)V"), index = 0)
    private Vec3 edc$modifyPosition(Vec3 pos) {
        if (Ether.getInstance().shouldOverridePosition() && this.entity == this.minecraft.player) {
            var vec3 = Ether.getInstance().getCameraPosition();
            if (vec3 == null) return pos;
            return vec3;
        }
        return pos;
    }

    @ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
    private void edc$modifyPosition(Args args) {
        if (Ether.getInstance().shouldOverridePosition() && this.entity == this.minecraft.player) {
            var pos = Ether.getInstance().getCameraPosition();
            if (pos == null) return;
            args.setAll(pos.x, pos.y, pos.z);
        }
    }
}
