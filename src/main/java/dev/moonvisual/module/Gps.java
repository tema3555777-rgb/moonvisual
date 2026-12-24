package dev.moonvisual.module;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Waypoints;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class Gps extends Module {
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
    private final NumberSetting x = add(new NumberSetting("Position X %", 99, 0, 100, 0.5));
    private final NumberSetting y = add(new NumberSetting("Position Y %", 4, 0, 100, 0.5));
    private final BooleanSetting showCoords = add(new BooleanSetting("Show coordinates", true));
    private final ColorSetting background = add(new ColorSetting("Background", 0xC0101018));

    public Gps() { super("GPS", Category.HUD, true); }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        var p = client.player;
        String dimension = client.world.getRegistryKey().getValue().toString();
        var list = Waypoints.all().stream().filter(w -> w.visible && dimension.equals(w.dimension)).toList();
        int width = 170, height = showCoords.get() ? 26 : 15;
        int left = (int) ((ctx.getScaledWindowWidth() - width) * x.get() / 100);
        int top = (int) ((ctx.getScaledWindowHeight() - Math.max(1, list.size()) * (height + 2)) * y.get() / 100);
        for (var w : list) {
            double dx = w.x + 0.5 - p.getX(), dy = w.y - p.getY(), dz = w.z + 0.5 - p.getZ();
            double bearing = Math.toDegrees(Math.atan2(-dx, dz));
            float relative = MathHelper.wrapDegrees((float) bearing - p.getYaw());
            String arrow = ARROWS[Math.floorMod(Math.round(relative / 45f), 8)];
            Draw.rect(ctx, left, top, width, height, 5, background.get());
            Draw.text(ctx, arrow, left + 5, top + 3, w.color);
            Draw.text(ctx, w.name, left + 18, top + 3, w.color);
            String distance = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " " + tr("m");
            Draw.text(ctx, distance, left + width - Draw.width(distance) - 5, top + 3, 0xFFFFFFFF);
            if (showCoords.get()) Draw.text(ctx, w.x + " " + w.y + " " + w.z, left + 18, top + 14, 0xFFB8B4D0);
            top += height + 2;
        }
    }
}
