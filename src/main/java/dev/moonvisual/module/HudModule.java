package dev.moonvisual.module;

import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Text panel with its own position, colors and style. */
public abstract class HudModule extends Module {
    private final NumberSetting x, y, radius;
    private final ModeSetting style = add(new ModeSetting("Style", "Panel", "Text only", "Accent line"));
    private final ColorSetting textColor = add(new ColorSetting("Text color", 0xFFFFFFFF));
    private final ColorSetting background = add(new ColorSetting("Background", 0xA0101018));

    protected HudModule(String name, double defX, double defY) {
        super(name, Category.HUD, true);
        x = add(new NumberSetting("Position X %", defX, 0, 100, 0.5));
        y = add(new NumberSetting("Position Y %", defY, 0, 100, 0.5));
        radius = add(new NumberSetting("Corner radius", 5, 0, 8, 1));
    }
    protected abstract String text(MinecraftClient client);

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        String s = text(client);
        int w = Draw.width(s) + 12, h = 16;
        int px = (int) ((ctx.getScaledWindowWidth() - w) * x.get() / 100);
        int py = (int) ((ctx.getScaledWindowHeight() - h) * y.get() / 100);
        if (!style.is("Text only")) Draw.rect(ctx, px, py, w, h, radius.getInt(), background.get());
        if (style.is("Accent line")) Draw.rect(ctx, px + 4, py + h - 2, w - 8, 2, 1, Palette.accent());
        Draw.text(ctx, s, px + 6, py + 4, textColor.get());
    }
}
