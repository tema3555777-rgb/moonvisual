package dev.moonvisual.module;

import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class ScreenTint extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Vignette", "Full screen", "Cinema bars"));
    private final ColorSetting color = add(new ColorSetting("Color", 0x60503090));
    private final NumberSetting size = add(new NumberSetting("Size %", 12, 3, 30, 1));

    public ScreenTint() { super("Screen Tint", Category.VISUALS, true); }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int c = color.get(), band = (int) (h * size.get() / 100);
        if (mode.is("Full screen")) {
            ctx.fill(0, 0, w, h, c);
        } else if (mode.is("Cinema bars")) {
            ctx.fill(0, 0, w, band, c);
            ctx.fill(0, h - band, w, h, c);
        } else {
            ctx.fillGradient(0, 0, w, band * 2, c, c & 0xFFFFFF);
            ctx.fillGradient(0, h - band * 2, w, h, c & 0xFFFFFF, c);
        }
    }
}
