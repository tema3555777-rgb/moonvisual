package dev.moonvisual.module;

import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Watermark extends Module {
    private final NumberSetting size = add(new NumberSetting("Logo size", 20, 12, 48, 1));
    private final ModeSetting mode = add(new ModeSetting("Content", "Logo and name", "Logo only"));
    private final ColorSetting color = add(new ColorSetting("Text color", 0xFFFFFFFF));
    public Watermark() { super("Watermark", Category.HUD, true); }
    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        int s = size.getInt();
        Draw.logo(ctx, 5, 5, s, 0xFFFFFFFF);
        if (mode.is("Logo and name")) Draw.text(ctx, "MOON VISUAL", 9 + s, 5 + s / 2 - 4, color.get());
    }
}
