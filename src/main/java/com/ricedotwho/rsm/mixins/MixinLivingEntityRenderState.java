package com.ricedotwho.rsm.mixins;

import com.ricedotwho.rsm.IMixin.LivingEntityRenderStateStorage;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class MixinLivingEntityRenderState implements LivingEntityRenderStateStorage {
    @Unique
    private Byte alpha = null;

    @Override
    public Byte rsm$getAlpha() {
        return this.alpha;
    }

    @Override
    public void rsm$setAlpha(Byte alpha) {
        this.alpha = alpha;
    }
}
