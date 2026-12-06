package com.ricedotwho.rsm.managers;

import com.mojang.blaze3d.platform.InputConstants;
import com.ricedotwho.rsm.event.api.Register;
import com.ricedotwho.rsm.event.api.SubscribeEvent;
import com.ricedotwho.rsm.event.impl.client.KeyInputEvent;
import com.ricedotwho.rsm.event.impl.client.MouseInputEvent;
import com.ricedotwho.rsm.type.Keybind;
import com.ricedotwho.rsm.utils.ChatUtils;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ricedotwho.rsm.type.Accessor.mc;


@UtilityClass
@Register
public class KeybindManager {
    private final Map<InputConstants.Key, KeyList> KEYBINDS = new HashMap<>();

    public void register(Keybind keybind) {
        if (isRegistered(keybind)) {
            ChatUtils.chat("Tried to register a keybind thats already registered!");
            return;
        }
        KEYBINDS.computeIfAbsent(keybind.getKey(), _ -> new KeyList()).add(keybind);
    }

    public void deregister(Keybind keybind) {
        KeyList list = KEYBINDS.get(keybind.getKey());
        if (list != null) {
            list.remove(keybind);
        }
    }

    public boolean isRegistered(Keybind keybind) {
        KeyList list = KEYBINDS.get(keybind.getKey());
        if (list == null) return false;
        return list.contains(keybind);
    }

    public void update(Keybind keybind, InputConstants.Key newKey) {
        if (newKey == keybind.getKey()) return;
        KeyList list = KEYBINDS.get(keybind.getKey());
        if (list == null) return;
        if (list.remove(keybind)) {
            KEYBINDS.computeIfAbsent(newKey, _ -> new KeyList()).add(keybind);
        }
    }

    @SubscribeEvent
    private void onKeyInput(KeyInputEvent.Press event) {
        event.setCancelled(checkKeybinds(mc.gui.screen() != null, event.getKey()));
    }

    @SubscribeEvent
    private void onMouseInput(MouseInputEvent.Click event) {
        if (event.isDown()) event.setCancelled(checkKeybinds(mc.gui.screen() != null, InputConstants.Type.MOUSE.getOrCreate(event.getButton())));
    }

    private boolean checkKeybinds(boolean gui, InputConstants.Key key) {
        if (mc.player == null || mc.level == null || key.equals(InputConstants.UNKNOWN)) return false;
        KeyList list = KEYBINDS.get(key);
        if (list == null) return false;
        return list.trigger(gui);
    }

    private class KeyList {
        private final List<Keybind> keybinds = new ArrayList<>();

        private void add(Keybind keybind) {
            this.keybinds.add(keybind);
        }

        private boolean remove(Keybind keybind) {
            return this.keybinds.remove(keybind);
        }

        private boolean contains(Keybind keybind) {
            return this.keybinds.contains(keybind);
        }

        private boolean trigger(boolean gui) {
            boolean bl = false;
            for (Keybind key : this.keybinds) {
                if (gui && !key.isAllowGui()) continue;
                if (key.run()) bl = true;
            }
            return bl;
        }
    }
}
