package dev.mango.client;

import dev.mango.client.module.ModuleManager;
import dev.mango.client.ui.MangoScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MangoClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mangoclient.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MangoScreen());
            }
            MODULES.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
            MODULES.renderHud(MinecraftClient.getInstance(), drawContext)
        );
    }
}
