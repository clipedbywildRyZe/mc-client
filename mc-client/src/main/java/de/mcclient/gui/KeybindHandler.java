package de.mcclient.gui;

import de.mcclient.McClient;
import de.mcclient.modules.render.Zoom;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {

    private static KeyBinding openMenu;
    private static KeyBinding zoomKey;

    public static void register() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mcclient.openmenu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mcclient"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mcclient.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.mcclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Open/close mod menu
            while (openMenu.wasPressed()) {
                if (client.currentScreen instanceof ClientScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new ClientScreen());
                }
            }

            // Zoom toggle
            var zoomMod = McClient.getInstance().getModuleManager().getByName("Zoom");
            if (zoomMod != null && zoomMod.isEnabled()) {
                Zoom.isZooming = InputUtil.isKeyPressed(
                        client.getWindow().getHandle(),
                        GLFW.GLFW_KEY_C
                );
            } else {
                Zoom.isZooming = false;
            }

            // Tick all modules
            if (client.player != null) {
                McClient.getInstance().getModuleManager().tickAll();
            }
        });
    }
}
