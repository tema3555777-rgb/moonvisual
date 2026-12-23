package dev.moonvisual;

import dev.moonvisual.config.ConfigManager;
import dev.moonvisual.gui.MoonScreen;
import dev.moonvisual.module.Module;
import dev.moonvisual.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public final class MoonVisualClient implements ClientModInitializer {
    /** Created eagerly so mixins can never see null. */
    public static final ModuleManager MODULES = new ModuleManager();
    public static ConfigManager config;
    public static KeyBinding menuKey;

    @Override public void onInitializeClient() {
        config = new ConfigManager(FabricLoader.getInstance().getConfigDir(), MODULES.all);
        config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.moonvisual.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.moonvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MoonScreen());
            }
            if (client.player == null || client.world == null || client.isPaused()) return;
            for (Module m : MODULES.all) if (m.isEnabled()) m.onTick(client);
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            for (Module m : MODULES.all) if (m.isEnabled()) m.onHud(ctx, client);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient && player == client.player) {
                for (Module m : MODULES.all) if (m.isEnabled()) m.onAttack(client, entity);
            }
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());
    }
}
