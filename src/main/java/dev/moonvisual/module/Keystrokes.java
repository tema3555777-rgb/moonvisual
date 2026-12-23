package dev.moonvisual.module;

import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

public final class Keystrokes extends Module {
    private final NumberSetting x = add(new NumberSetting("Position X %", 1, 0, 100, 0.5));
    private final NumberSetting y = add(new NumberSetting("Position Y %", 70, 0, 100, 0.5));
    private final ModeSetting layout = add(new ModeSetting("Layout", "WASD + Space", "WASD"));
    private final ColorSetting idle = add(new ColorSetting("Idle color", 0x90101018));
    private final ColorSetting pressed = add(new ColorSetting("Pressed color", 0xE08C6CFF));

    public Keystrokes() { super("Keystrokes", Category.HUD, true); }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        int px = (int) ((ctx.getScaledWindowWidth() - 62) * x.get() / 100);
        int py = (int) ((ctx.getScaledWindowHeight() - 56) * y.get() / 100);
        var o = client.options;
        key(ctx, o.forwardKey, "W", px + 21, py, 20);
        key(ctx, o.leftKey, "A", px, py + 21, 20);
        key(ctx, o.backKey, "S", px + 21, py + 21, 20);
        key(ctx, o.rightKey, "D", px + 42, py + 21, 20);
        if (layout.is("WASD + Space")) key(ctx, o.jumpKey, "—", px, py + 42, 62);
    }
    private void key(DrawContext ctx, KeyBinding binding, String label, int x, int y, int w) {
        int h = w > 20 ? 14 : 20;
        Draw.rect(ctx, x, y, w, h, 4, binding.isPressed() ? pressed.get() : idle.get());
        Draw.text(ctx, label, x + (w - Draw.width(label)) / 2, y + h / 2 - 4, 0xFFFFFFFF);
    }
}
