package com.militarycompass;

import com.militarycompass.config.CompassConfig;
import com.militarycompass.config.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MilitaryCompassClient implements ClientModInitializer {
    private static KeyBinding toggleCompassKey;
    private static KeyBinding openConfigKey;
    
    @Override
    public void onInitializeClient() {
        // Load config
        CompassConfig config = CompassConfig.getInstance();
        
        // Register keybindings
        toggleCompassKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.militarycompass.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.militarycompass"
        ));
        
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.militarycompass.config",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            "category.militarycompass"
        ));
        
        // Register HUD render callback
        HudRenderCallback.EVENT.register(new CompassHudRenderer());
        
        // Register tick event for keybindings
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleCompassKey.wasPressed()) {
                CompassConfig cfg = CompassConfig.getInstance();
                cfg.enabled = !cfg.enabled;
                cfg.save();
                
                if (client.player != null) {
                    client.player.sendMessage(
                        net.minecraft.text.Text.literal("Military Compass: " + (cfg.enabled ? "Enabled" : "Disabled")),
                        true
                    );
                }
            }
            
            while (openConfigKey.wasPressed()) {
                client.setScreen(new ConfigScreen(client.currentScreen));
            }
        });
    }
}
