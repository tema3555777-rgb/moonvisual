package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.setting.*;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class ChineseHat extends Cosmetic {
    private final ModeSetting mode = add(new ModeSetting("Coloring", "Single color", "Rainbow"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xB08C6CFF));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.6, 2, 0.1));
    private final NumberSetting lift = add(new NumberSetting("Height offset", 0, -0.2, 0.4, 0.02));

    public ChineseHat() { super("Chinese Hat", Category.VISUALS); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        var p = visibleBody(client);
        if (p == null) return;
        float td = c.tickDelta;
        double yaw = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevHeadYaw, p.headYaw));
        double pitch = Math.toRadians(p.getPitch(td));
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        // Head axis: tilts forward when looking down.
        Vec3d up = forward.multiply(Math.sin(pitch)).add(0, Math.cos(pitch), 0);
        Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d front = up.crossProduct(side).normalize();
        Vec3d neck = p.getLerpedPos(td).add(0, p.getStandingEyeHeight() - 0.22, 0);
        Vec3d base = neck.add(up.multiply(0.49 + lift.get()));
        double radius = 0.55 * size.get();
        Vec3d apex = base.add(up.multiply(0.27 * size.get()));
        int segments = 48;
        for (int i = 0; i < segments; i++) {
            double a = i * Math.PI * 2 / segments, b = (i + 1) * Math.PI * 2 / segments;
            Vec3d r1 = base.add(side.multiply(Math.cos(a) * radius)).add(front.multiply(Math.sin(a) * radius));
            Vec3d r2 = base.add(side.multiply(Math.cos(b) * radius)).add(front.multiply(Math.sin(b) * radius));
            int tint = color.get();
            if (mode.is("Rainbow")) {
                float hue = (float) i / segments + (System.currentTimeMillis() % 4000) / 4000f;
                tint = (tint & 0xFF000000) | (Color.HSBtoRGB(hue, 0.6f, 1f) & 0xFFFFFF);
            }
            c.triangle(apex, r1, r2, Canvas.alpha(tint, 0.75f + 0.25f * (float) Math.cos(a)));
            c.line(r1, r2, 0.012, tint | 0xFF000000);
        }
    }
}
