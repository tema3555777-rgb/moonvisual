package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Depth tested: boxes are never drawn through walls. */
public final class Hitboxes extends Module {
    private final ModeSetting preset = add(new ModeSetting("Outline color", "White", "Red", "Blue", "Gray", "Green", "Violet", "Custom"));
    private final ColorSetting custom = add(new ColorSetting("Custom color", 0xFFFF9A3C));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 2, 1, 8, 1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 100, 10, 100, 5));
    private final BooleanSetting fill = add(new BooleanSetting("Fill", false));
    private final ColorSetting fillColor = add(new ColorSetting("Fill color", 0x408C6CFF));
    private final BooleanSetting playersOnly = add(new BooleanSetting("Players only", false));

    public Hitboxes() { super("Hitboxes", Category.VISUALS, true); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        int line = Canvas.alpha(switch (preset.get()) {
            case "Red" -> 0xFFFF4050;
            case "Blue" -> 0xFF4080FF;
            case "Gray" -> 0xFF909090;
            case "Green" -> 0xFF40E070;
            case "Violet" -> 0xFF9A5CFF;
            case "Custom" -> custom.get();
            default -> 0xFFFFFFFF;
        }, (float) (opacity.get() / 100));
        double width = thickness.get() * 0.006;
        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e.isInvisible() || e.squaredDistanceTo(client.player) > 48 * 48) continue;
            if (playersOnly.get() && !(e instanceof PlayerEntity)) continue;
            if (e == client.player && client.options.getPerspective().isFirstPerson()) continue;
            Vec3d base = e.getLerpedPos(c.tickDelta);
            double r = e.getWidth() / 2, h = e.getHeight();
            Vec3d[] v = new Vec3d[8];
            for (int i = 0; i < 8; i++) {
                double x = (i & 3) == 1 || (i & 3) == 2 ? r : -r, z = (i & 3) >= 2 ? r : -r;
                v[i] = base.add(x, i < 4 ? 0 : h, z);
            }
            for (int i = 0; i < 4; i++) {
                int n = (i + 1) % 4;
                c.line(v[i], v[n], width, line);
                c.line(v[i + 4], v[n + 4], width, line);
                c.line(v[i], v[i + 4], width, line);
                if (fill.get()) c.quad(v[i], v[n], v[n + 4], v[i + 4], fillColor.get());
            }
            if (fill.get()) {
                c.quad(v[0], v[1], v[2], v[3], fillColor.get());
                c.quad(v[4], v[5], v[6], v[7], fillColor.get());
            }
        }
    }
}
