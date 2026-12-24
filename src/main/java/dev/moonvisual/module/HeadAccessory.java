package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Halo, horns and crown: one class, each instance has its own settings. */
public final class HeadAccessory extends Cosmetic {
    public enum Kind { HALO, HORNS, CROWN }

    private final Kind kind;
    private final ColorSetting color;
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.6, 2, 0.1));
    private final NumberSetting lift = add(new NumberSetting("Height offset", 0, -0.2, 0.4, 0.02));
    private final NumberSetting turn = add(new NumberSetting("Rotation", 0, 0, 360, 15));
    private final BooleanSetting glow = add(new BooleanSetting("Glow", true));
    private final BooleanSetting animate = add(new BooleanSetting("Animation", true));

    public HeadAccessory(String name, Kind kind, int defaultColor) {
        super(name, Category.WINGS);
        this.kind = kind;
        this.color = add(new ColorSetting("Color", defaultColor));
    }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        var p = visibleBody(client);
        if (p == null) return;
        float td = c.tickDelta;
        double yaw = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevHeadYaw, p.headYaw) + turn.get());
        double pitch = Math.toRadians(p.getPitch(td));
        double headYaw = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevHeadYaw, p.headYaw));
        Vec3d up = new Vec3d(-Math.sin(headYaw), 0, Math.cos(headYaw)).multiply(Math.sin(pitch)).add(0, Math.cos(pitch), 0);
        Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d front = up.crossProduct(side).normalize();
        Vec3d head = p.getLerpedPos(td).add(0, p.getStandingEyeHeight() - 0.22, 0).add(up.multiply(0.5 + lift.get()));
        double time = animate.get() ? (System.currentTimeMillis() % 1_000_000) / 1000.0 : 0;
        double s = size.get();
        int tint = color.get();
        switch (kind) {
            case HALO -> {
                Vec3d center = head.add(up.multiply(0.2 + Math.sin(time * 2) * 0.03));
                ring(c, center, side, front, 0.27 * s, 0.035, tint);
            }
            case HORNS -> {
                for (int sign = -1; sign <= 1; sign += 2) {
                    Vec3d root = head.add(side.multiply(sign * 0.17)).add(up.multiply(-0.04));
                    Vec3d bend = root.add(side.multiply(sign * 0.1 * s)).add(up.multiply(0.13 * s));
                    Vec3d tip = bend.add(front.multiply(0.04 * s)).add(up.multiply(0.14 * s));
                    c.line(root, bend, 0.085 * s, tint);
                    c.line(bend, tip, 0.045 * s, tint);
                    if (glow.get()) c.line(root, tip, 0.14 * s, Canvas.alpha(tint, 0.18f));
                }
            }
            case CROWN -> {
                double r = 0.27 * s;
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8 + time * 0.3, b = (i + 1) * Math.PI / 8 + time * 0.3;
                    Vec3d x = head.add(side.multiply(Math.cos(a) * r)).add(front.multiply(Math.sin(a) * r));
                    Vec3d y = head.add(side.multiply(Math.cos(b) * r)).add(front.multiply(Math.sin(b) * r));
                    Vec3d xTop = x.add(up.multiply((i % 2 == 0 ? 0.18 : 0.07) * s));
                    Vec3d yTop = y.add(up.multiply((i % 2 == 0 ? 0.07 : 0.18) * s));
                    c.quad(x, y, yTop, xTop, Canvas.alpha(tint, i % 2 == 0 ? 1f : 0.8f));
                }
                if (glow.get()) ring(c, head, side, front, r * 1.05, 0.02, tint);
            }
        }
    }

    private void ring(Canvas c, Vec3d center, Vec3d side, Vec3d front, double r, double width, int color) {
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
            Vec3d p = center.add(side.multiply(Math.cos(a) * r)).add(front.multiply(Math.sin(a) * r));
            Vec3d q = center.add(side.multiply(Math.cos(b) * r)).add(front.multiply(Math.sin(b) * r));
            if (glow.get()) c.line(p, q, width * 3, Canvas.alpha(color, 0.2f));
            c.line(p, q, width, color);
        }
    }
}
