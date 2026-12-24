package dev.moonvisual.gui;

import dev.moonvisual.module.InterfaceSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Draw {
    private static final Identifier LOGO = Identifier.of("moonvisual", "textures/logo.png");
    private static final Style UI = Style.EMPTY.withFont(Identifier.of("moonvisual", "ui"));
    private Draw() { }

    private static Text styled(String s) {
        return Text.literal(s).setStyle(InterfaceSettings.FONT.get() ? UI : Style.EMPTY);
    }
    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(styled(s)); }

    public static void text(DrawContext ctx, String s, int x, int y, int color) {
        // The text renderer treats nearly transparent colors as opaque, so skip them.
        if ((color >>> 24) < 8) return;
        ctx.drawText(MinecraftClient.getInstance().textRenderer, styled(s), x, y, color, false);
    }
    public static void rect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }
    public static void logo(DrawContext ctx, int x, int y, int size, int color) {
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO, x, y, 0, 0, size, size, size, size, color);
    }
    public static void image(DrawContext ctx, Identifier id, int x, int y, int size) {
        ctx.drawTexture(RenderLayer::getGuiTextured, id, x, y, 0, 0, size, size, size, size);
    }
    public static int fade(int color, float alpha) {
        return (Math.round((color >>> 24) * alpha) << 24) | (color & 0xFFFFFF);
    }
    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int from = (a >>> shift) & 255, to = (b >>> shift) & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }
}
