package com.ricedotwho.rsm.module.impl.render;

import com.ricedotwho.rsm.module.api.Category;
import com.ricedotwho.rsm.module.api.Module;
import com.ricedotwho.rsm.module.api.ModuleInfo;
import com.ricedotwho.rsm.module.api.settings.impl.ColorSetting;
import com.ricedotwho.rsm.module.api.settings.impl.EnumSetSetting;
import com.ricedotwho.rsm.module.api.settings.impl.NumberSetting;
import com.ricedotwho.rsm.type.Color;
import lombok.AllArgsConstructor;
import lombok.Getter;
import manifold.ext.rt.api.auto;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.GameType;

import java.util.function.BooleanSupplier;

@ModuleInfo(aliases = "Crosshair", id = "crosshair", category = Category.RENDER)
public class Crosshair extends Module {
    @Getter
    private static final Crosshair instance = new Crosshair();

    private final auto condition = new EnumSetSetting<>("Disable when", Condition.class);
    private final auto colour = new ColorSetting("Colour", Color.WHITE);
    private final auto scale = new NumberSetting<>("Scale", 1, 5, 1, 1);
    private final auto dot = new NumberSetting<>("Dot", 0, 10, 0, 1);
    private final auto width = new NumberSetting<>("Width", 0, 50, 4, 1);
    private final auto height = new NumberSetting<>("Height", 0, 50, 4, 1);
    private final auto gap = new NumberSetting<>("Gap", 0, 50, 2, 1);
    private final auto thickness = new NumberSetting<>("Thickness", 1, 10, 1, 1);
    private final auto outline = new NumberSetting<>("Outline", 0, 5, 0, 1);
    private final auto outlineColour = new ColorSetting("Outline Colour", Color.fromRGB(32, 32, 32));

    public void extractCrosshair(GuiGraphicsExtractor gfx) {
        if (condition.getValue().anyMatch(it -> it.supplier.getAsBoolean())) return;
        var pose = gfx.pose();
        gfx.push();
        pose.scale(this.scale.getValue().floatValue() / mc.getWindow().getGuiScale());
        var factor = this.scale.getValue();
        int x = mc.getWindow().getWidth() / 2 / factor, y = mc.getWindow().getHeight() / 2 / factor;

        if (dot.getValue() > 0) {
            fill(gfx,
                    x - dot.getValue(),
                    y - dot.getValue(),
                    x + dot.getValue(),
                    y + dot.getValue()
            );
        }

        if (height.getValue() > 0) {
            // top
            fill(gfx,
                    x - thickness.getValue(),
                    y - (gap.getValue() + height.getValue()),
                    x + thickness.getValue(),
                    y - gap.getValue()
            );

            // bottom
            fill(gfx,
                    x - thickness.getValue(),
                    y + gap.getValue(),
                    x + thickness.getValue(),
                    y + gap.getValue() + height.getValue()
            );
        }

        if (width.getValue() > 0) {
            // right
            fill(gfx,
                    x + gap.getValue(),
                    y - thickness.getValue(),
                    x + gap.getValue() + width.getValue(),
                    y + thickness.getValue()
            );

            // left
            fill(gfx,
                    x - (gap.getValue() + width.getValue()),
                    y - thickness.getValue(),
                    x - gap.getValue(),
                    y + thickness.getValue()
            );
        }

        gfx.pop();
    }

    private void fill(GuiGraphicsExtractor gfx, int x, int y, int x0, int y0) {
        var o = outline.getValue();
        if (o > 0) {
            gfx.fill(
                    x - o,
                    y - o,
                    x0 + o,
                    y0 + o,
                    outlineColour.getValue().getARGB()
            );
        }

        gfx.fill(
                x,
                y,
                x0,
                y0,
                colour.getValue().getARGB()
        );
    }

    public static boolean showIfHidden() {
        return instance.isEnabled() && !instance.condition.contains(Condition.F1);
    }

    public static boolean shouldHideDebugCrosshair() {
        return instance.isEnabled() && !instance.condition.contains(Condition.F3);
    }

    @AllArgsConstructor
    private enum Condition {
        SPECTATOR(() -> mc.player != null && mc.player.gameMode() == GameType.SPECTATOR),
        // this is null when it starts?
        F3(() -> mc.debugEntries != null && mc.debugEntries.isOverlayVisible()),
        THIRD_PERSON(() -> mc.options.getCameraType() != CameraType.FIRST_PERSON),
        F1(() -> false)
        ;

        final BooleanSupplier supplier;
    }
}
