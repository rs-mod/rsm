package com.ricedotwho.rsm.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.ricedotwho.rsm.module.impl.render.Crosshair;
import com.ricedotwho.rsm.module.impl.render.ElementHider;
import com.ricedotwho.rsm.module.impl.render.ManaStar;
import com.ricedotwho.rsm.module.impl.render.ScreenTint;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class MixinHud {
    @Shadow private boolean isHidden;

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    public void rsm$renderFood(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
        if (ManaStar.shouldHideFood() || ElementHider.getInstance().isEnabled() && ElementHider.getInstance().getHideHunger().getValue()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
    private static void rsm$renderArmour(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
        if (ElementHider.getInstance().isEnabled() && ElementHider.getInstance().getHideArmour().getValue()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractRenderState", at = @At(value = "HEAD"))
    public void rsm$onRenderHudPre(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ScreenTint.getEnabled()) ScreenTint.drawTint(graphics);
    }

    @WrapMethod(method = "extractCrosshair")
    public void rsm$onExtractCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        if (Crosshair.getInstance().isEnabled()) {
            Crosshair.getInstance().extractCrosshair(graphics);
        } else {
            original.call(graphics, deltaTracker);
        }
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    void preRender(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.isHidden && Crosshair.showIfHidden()) {
            Crosshair.getInstance().extractCrosshair(graphics);
        }
    }
}
