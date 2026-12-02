package com.ricedotwho.rsm.ui.api;

import com.mojang.blaze3d.platform.InputConstants;
import com.ricedotwho.rsm.core.UniversalSettings;
import com.ricedotwho.rsm.ui.impl.popups.Popup;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import static com.ricedotwho.rsm.type.Accessor.mc;

public abstract class Gui extends Screen implements AutoCloseable {
    protected enum GuiAlignment {
        TopLeft,
        TopMiddle,
        TopRight,
        CenterLeft,
        CenterMiddle,
        CenterRight,
        BottomLeft,
        BottomMiddle,
        BottomRight;

        private float calculateX(float screenWidth) {
            return switch (this) {
                case TopLeft, CenterLeft, BottomLeft -> 0f;
                case TopMiddle, CenterMiddle, BottomMiddle -> 0.5f * screenWidth;
                case TopRight, CenterRight, BottomRight -> screenWidth;
            };
        }

        private float calculateY(float screenHeight) {
            return switch (this) {
                case TopLeft, TopMiddle, TopRight -> 0f;
                case CenterLeft, CenterMiddle, CenterRight -> screenHeight * 0.5f;
                case BottomLeft, BottomMiddle, BottomRight -> screenHeight;
            };
        }

        private float getXMultiplier(float scale) {
            return switch (this) {
                case TopLeft , CenterLeft, BottomLeft -> 0f * scale;
                case TopMiddle, CenterMiddle, BottomMiddle -> -0.5f * scale;
                case TopRight, CenterRight, BottomRight -> -1f * scale;
            };
        }
        private float getYMultiplier(float scale) {
            return switch (this) {
                case TopLeft, TopMiddle, TopRight -> 0f * scale;
                case CenterLeft, CenterMiddle, CenterRight -> -0.5f * scale;
                case BottomLeft, BottomMiddle, BottomRight -> -1f * scale;
            };
        }
    }

    @Getter
    protected float scale = 1.0f;

    @Setter
    @Getter
    float xOffset = 0;

    @Setter
    @Getter
    float yOffset = 0;

    @Getter
    private static final ArrayList<Popup> popups = new ArrayList<>();
    public static void registerPopup(Popup popup) {
        popups.add(popup);
    }

    @Override
    public final void extractRenderState(@NonNull GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        Palette.updateColors();
        var pose = gfx.pose();
        gfx.push();
        pose.scale(1F / mc.getWindow().getGuiScale());
        frame.calculateLayout(mc.getWindow().getWidth(), mc.getWindow().getHeight());
        pose.translate(originX(), originY());
        pose.scale(scale, scale);
        gfx.push();
        for (UiElement popup : popups) {
            popup.dispatchFrame(gfx, 0f, 0f, this.mouseX(), this.mouseY(), 0f);
        }
        gfx.pop();

        frame.dispatchFrame(gfx, 0, 0, this.mouseX(), this.mouseY(), 0f);

        for (UiElement popup : popups) {
            popup.calculateLayout(Float.NaN, Float.NaN);
            popup.dispatchFrame(gfx, 0, 0, this.mouseX(), this.mouseY(), 0f);
        }

        gfx.pop();
        super.extractRenderState(gfx, mouseX, mouseY, partialTicks);
    }

    public float originX() {
        float width = mc.getWindow().getWidth();
        return Math.round(alignment.calculateX(width) + frame.layoutWidth() * alignment.getXMultiplier(scale));
    }

    public float originY() {
        float height = mc.getWindow().getHeight();
        return Math.round(alignment.calculateY(height) + frame.layoutHeight() * alignment.getYMultiplier(scale));
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        boolean cancelClick = false;
        for (UiElement popup : popups) {
            popup.dispatchMouseClickedUncancelable(event.button(), 0, 0, mouseX(), mouseY(), 0f);

            if (!cancelClick) {
                if (popup.dispatchMouseClicked(event.button(), 0, 0, mouseX(), mouseY(), 0f)) cancelClick = true;
            }
        }
        frame.dispatchMouseClickedUncancelable(event.button(), 0, 0, mouseX(), mouseY(), 0f);
        if (!cancelClick) frame.dispatchMouseClicked(event.button(), 0, 0, mouseX(), mouseY(), 0f);
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        frame.dispatchMouseReleased(event.button(), 0, 0, mouseX(), mouseY(), 0f);
        for (UiElement popup : popups) {
            popup.dispatchMouseReleased(event.button(), 0, 0, mouseX(), mouseY(), 0f);
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        for (UiElement popup : popups) {
            if (!popup.dispatchMouseScrolled((float) scrollY, 0, 0, mouseX(), mouseY(), 0f)) continue;
            return super.mouseScrolled(x, y, scrollX, scrollY);
        }

        frame.dispatchMouseScrolled((float) scrollY, 0, 0, mouseX(), mouseY(), 0f);
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        for (UiElement popup : popups) {
            if (popup.dispatchKeyPressed(event.key(), mouseX(), mouseY(), 0f)) return true;
        }
        if (frame.dispatchKeyPressed(event.key(), mouseX(), mouseY(), 0f)) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(@NotNull CharacterEvent event) {
        for (UiElement popup : popups) {
            if (popup.dispatchCharTyped(event.codepointAsString(), mouseX(), mouseY(), 0f)) return true;
        }
        if (frame.dispatchCharTyped(event.codepointAsString(), mouseX(), mouseY(), 0f)) return true;
        return super.charTyped(event);
    }

    public float mouseX() {
        float w = mc.getWindow().getWidth();
        return ((float) mc.mouseHandler.xpos() - alignment.calculateX(w) - frame.layoutWidth() * alignment.getXMultiplier(scale)) / scale;
    }

    public float mouseY() {
        float h = mc.getWindow().getHeight();
        return ((float) mc.mouseHandler.ypos() - alignment.calculateY(h) - frame.layoutHeight() * alignment.getYMultiplier(scale)) / scale;
    }

    private final GuiAlignment alignment;

    public Node frame;

    protected Gui(Component title, @NonNull GuiAlignment alignment, @NonNull Node frame) {
        super(title);
        this.alignment = alignment;
        this.frame = frame;
    }

    public static boolean hasShiftDown() {
        return mc.hasShiftDown();
    }

    public static boolean hasControlDown() {
        return Util.getPlatform() == Util.OS.OSX ?
                InputConstants.isKeyDown(InputConstants.KEY_LGUI) || InputConstants.isKeyDown(InputConstants.KEY_RGUI)
                :
                InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);

    }

    @SuppressWarnings("unused")
    public static boolean hasAltDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LALT) || InputConstants.isKeyDown(InputConstants.KEY_RALT);
    }

    @Override
    public void extractBackground(@org.jspecify.annotations.NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void close() { frame.close(); }

    @Override
    public void onClose() {
        super.onClose();
        UniversalSettings.saveFavoriteColors();
        for (Popup popup : popups) {
            popup.onGuiClose();
        }
    }
}
