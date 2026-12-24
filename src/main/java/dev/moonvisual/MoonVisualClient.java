package dev.moonvisual;

import dev.moonvisual.config.ConfigManager;
import dev.moonvisual.gui.MoonScreen;
import dev.moonvisual.gui.MoonTitleScreen;
import dev.moonvisual.module.MainMenu;
import net.minecraft.client.gui.screen.TitleScreen;
import dev.moonvisual.module.Module;
import dev.moonvisual.module.ModuleManager;
import dev.moonvisual.render.Canvas;
import dev.moonvisual.util.Targets;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.world.ClientWorld;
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

    private ClientWorld lastWorld;

    private void tickModules(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            Targets.clear();
            for (Module m : MODULES.all) { m.onWorldChange(client); m.wasActive = false; }
        }
        if (client.player == null || client.world == null) return;
        Targets.tick(client);
        long window = client.getWindow().getHandle();
        for (Module m : MODULES.all) {
            // Binds toggle on the key press edge and only while no screen is open.
            boolean down = m.key >= 0 && InputUtil.isKeyPressed(window, m.key);
            if (down && !m.keyDown && client.currentScreen == null && m.enabled != null) {
                m.enabled.toggle();
                config.save();
            }
            m.keyDown = down;
            boolean active = m.isEnabled();
            if (m.wasActive && !active) m.onDisable(client);
            if (active && !client.isPaused()) m.onTick(client);
            m.wasActive = m.isEnabled();
        }
    }

    @Override public void onInitializeClient() {
        config = new ConfigManager(FabricLoader.getInstance().getConfigDir(), MODULES.all);
        config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.moonvisual.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.moonvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MoonScreen());
            }
            tickModules(client);
            if (MainMenu.CUSTOM.get() && client.currentScreen instanceof TitleScreen) {
                client.setScreen(new MoonTitleScreen());
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || context.consumers() == null) return;
            Canvas canvas = new Canvas(context);
            for (Module m : MODULES.all) if (m.isEnabled()) m.onWorld(canvas, client);
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            for (Module m : MODULES.all) if (m.isEnabled()) m.onHud(ctx, client);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient && player == client.player) {
                Targets.select(entity);
                for (Module m : MODULES.all) if (m.isEnabled()) m.onAttack(client, entity);
            }
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());
    }
}
