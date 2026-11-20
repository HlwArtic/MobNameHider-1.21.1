package com.mobnamehider;

import com.mobnamehider.config.Config;
import com.mobnamehider.gui.MainScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MobNameHiderClient implements ClientModInitializer {
    public static final String MOD_ID = "mobnamehider";
    private static KeyBinding toggleKey;
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobnamehider.toggle", GLFW.GLFW_KEY_UNKNOWN, "category.mobnamehider"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobnamehider.open", GLFW.GLFW_KEY_UNKNOWN, "category.mobnamehider"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                Config.get().setEnabled(!Config.get().enabled);
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("[MobNameHider] Name hiding is now " +
                            (Config.get().enabled ? "ON" : "OFF")), false);
                }
            }
            while (openKey.wasPressed()) open(client);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            // All aliases open the same configuration screen. Use client.execute so the
            // screen change is safely queued on the Minecraft client thread.
            dispatcher.register(ClientCommandManager.literal("mobnamehider")
                    .executes(ctx -> { openQueued(); return 1; })
                    .then(ClientCommandManager.literal("toggle")
                            .executes(ctx -> { toggle(); return 1; })));
            dispatcher.register(ClientCommandManager.literal("mnh")
                    .executes(ctx -> { openQueued(); return 1; }));
            dispatcher.register(ClientCommandManager.literal("mobname")
                    .executes(ctx -> { openQueued(); return 1; }));
        });
    }

    private static void openQueued() {
        MinecraftClient client = MinecraftClient.getInstance();
        client.execute(() -> open(client));
    }

    private static void toggle() {
        Config.get().setEnabled(!Config.get().enabled);
        MinecraftClient client = MinecraftClient.getInstance();
        client.execute(() -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("[MobNameHider] Name hiding is now " +
                        (Config.get().enabled ? "ON" : "OFF")), false);
            }
        });
    }

    public static void open(MinecraftClient client) {
        client.setScreen(new MainScreen());
    }
}
