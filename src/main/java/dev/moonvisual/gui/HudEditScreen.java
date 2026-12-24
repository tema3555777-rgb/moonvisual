package dev.moonvisual.gui;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.module.TargetHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag the Target HUD with the mouse; Escape returns to the menu. */
public final class HudEditScreen extends Screen {
    private final TargetHud hud;
    private final Screen parent;
    private boolean dragging;
    private double grabX, grabY;

    public HudEditScreen(TargetHud hud, Screen parent) {
        super(Text.literal("Target HUD"));
        this.hud = hud;
        this.parent = parent;
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { client.setScreen(parent); }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000008);
        String hint = tr("Drag the panel. Esc to finish.");
        Draw.text(ctx, hint, (width - Draw.width(hint)) / 2, 12, 0xFFFFFFFF);
        hud.draw(ctx, client, client.player, 1, 0.05f);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        grabX = x - hud.left(width);
        grabY = y - hud.top(height);
        dragging = button == 0 && grabX >= 0 && grabY >= 0
                && grabX < TargetHud.WIDTH * hud.scale() && grabY < TargetHud.HEIGHT * hud.scale();
        return true;
    }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragging) hud.moveTo(x - grabX, y - grabY, width, height);
        return true;
    }
    @Override public boolean mouseReleased(double x, double y, int button) { dragging = false; return true; }
}
