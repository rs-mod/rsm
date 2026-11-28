package com.ricedotwho.rsm.module.impl.render.hud;

import com.ricedotwho.rsm.event.api.SubscribeEvent;
import com.ricedotwho.rsm.event.impl.game.TickEvent;
import com.ricedotwho.rsm.event.impl.player.PlayerInputEvent;
import com.ricedotwho.rsm.managers.EventDispatcher;
import com.ricedotwho.rsm.module.api.SubModule;
import com.ricedotwho.rsm.module.api.SubModuleInfo;
import com.ricedotwho.rsm.module.api.settings.impl.HudSetting;
import com.ricedotwho.rsm.type.Color;
import lombok.Getter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.List;

@Getter
@SubModuleInfo(name = "CPS", alwaysDisabled = false)
public class CPSHud extends SubModule<Hud> {
    private final List<Long> left = new ArrayList<>();
    private final List<Long> right = new ArrayList<>();
    private final HudSetting timeHudPos = new HudSetting("Time", new Vector2f(50, 50)) {
        @Override
        protected @NotNull Vector2f render(GuiGraphicsExtractor gfx, boolean example) {
            var content = "${(left.size())} | ${(right.size())}";
            return dims(this.text(gfx, content,0, 0, Color.WHITE));
        }
    };

    public CPSHud(Hud hud) {
        super(hud);
    }

    @SubscribeEvent
    private void onTick(TickEvent.Start event) {
        var t = event.getTime() - 20;
        left.removeIf(it -> it < t);
        right.removeIf(it -> it < t);
    }

    @SubscribeEvent
    private void onTick(PlayerInputEvent.Attack event) {
        left.add(EventDispatcher.getClientLifeTime());
    }

    @SubscribeEvent
    private void onTick(PlayerInputEvent.Use event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        right.add(EventDispatcher.getClientLifeTime());
    }
}
