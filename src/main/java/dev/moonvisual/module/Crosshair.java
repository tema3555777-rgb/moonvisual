package dev.moonvisual.module;

import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Replaces the vanilla crosshair (see CrosshairMixin). */
public final class Crosshair extends Module {
    private final ModeSetting shape = add(new ModeSetting("Shape", "Cross", "Dot", "Ring"));
    private final NumberSetting size = add(new NumberSetting("Size", 5, 2, 15, 1));
    private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 8, 1));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFB49CFF));

    public Crosshair() { super("Crosshair", Category.VISUALS, true); }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        if (!client.options.getPerspective().isFirstPerson()) return;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int s = size.getInt(), g = gap.getInt(), c = color.get();
        switch (shape.get()) {
            case "Dot" -> Draw.rect(ctx, cx - s / 2, cy - s / 2, s, s, s / 2, c);
            case "Ring" -> {
                for (int a = 0; a < 48; a++) {
                    double r = a * Math.PI / 24;
                    int x = cx + (int) Math.round(Math.cos(r) * s), y = cy + (int) Math.round(Math.sin(r) * s);
                    ctx.fill(x, y, x + 1, y + 1, c);
                }
            }
            default -> {
                ctx.fill(cx - g - s, cy, cx - g, cy + 1, c);
                ctx.fill(cx + g + 1, cy, cx + g + s + 1, cy + 1, c);
                ctx.fill(cx, cy - g - s, cx + 1, cy - g, c);
                ctx.fill(cx, cy + g + 1, cx + 1, cy + g + s + 1, c);
            }
        }
    }
}
