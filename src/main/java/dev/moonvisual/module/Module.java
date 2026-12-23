package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.setting.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

public abstract class Module {
    public final String name;
    public final Category category;
    /** Null for pages that are always active (palette, interface). */
    public final BooleanSetting enabled;
    public final List<Setting> settings = new ArrayList<>();

    /** GLFW key code, or -1 when not bound. */
    public int key = -1;
    public boolean keyDown, wasActive;

    protected Module(String name, Category category, boolean toggleable) {
        this.name = name;
        this.category = category;
        this.enabled = toggleable ? new BooleanSetting("Enabled", false) : null;
    }
    protected <T extends Setting> T add(T setting) { settings.add(setting); return setting; }
    public boolean isEnabled() { return enabled == null || enabled.get(); }
    public void reset() {
        key = -1;
        if (enabled != null) enabled.reset();
        settings.forEach(Setting::reset);
    }
    public void onWorld(Canvas canvas, MinecraftClient client) { }
    public void onDisable(MinecraftClient client) { }
    public void onWorldChange(MinecraftClient client) { }
    public void onTick(MinecraftClient client) { }
    public void onHud(DrawContext ctx, MinecraftClient client) { }
    public void onAttack(MinecraftClient client, Entity target) { }
}
