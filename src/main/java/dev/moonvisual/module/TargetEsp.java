package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Targets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/** Highlights the target. Depth tested: it is not visible through walls. */
public final class TargetEsp extends Module {
    private final ModeSetting style = add(new ModeSetting("Style", "Ring", "Orbit stars", "Corners", "Moon orbit"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xE0A48CFF));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1, 0.2, 3, 0.1));

    public TargetEsp() { super("Target ESP", Category.VISUALS, true); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        var target = Targets.get();
        if (target == null) return;
        Vec3d base = target.getLerpedPos(c.tickDelta);
        double w = target.getWidth(), h = target.getHeight();
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0 * speed.get();
        int solid = color.get(), clear = color.get() & 0xFFFFFF;
        switch (style.get()) {
            case "Orbit stars" -> {
                for (int i = 0; i < 8; i++) {
                    double a = time * 2 + i * Math.PI / 4;
                    Shape.STAR.draw(c, base.add(Math.cos(a) * w, h * 0.5 + Math.sin(a * 2) * 0.2, Math.sin(a) * w),
                            0.09, a, solid);
                }
            }
            case "Moon orbit" -> {
                // A rotating crescent-shaped orbital arc around the selected target.
                double radius = Math.max(0.55, w * 0.95);
                double centerY = h * 0.58;
                double rotation = time * 1.35;
                for (int i = 0; i < 48; i++) {
                    double a = rotation + i * (Math.PI * 1.62 / 48.0);
                    double b = rotation + (i + 1) * (Math.PI * 1.62 / 48.0);
                    Vec3d p = base.add(Math.cos(a) * radius, centerY + Math.sin(a) * 0.22,
                            Math.sin(a) * radius);
                    Vec3d q = base.add(Math.cos(b) * radius, centerY + Math.sin(b) * 0.22,
                            Math.sin(b) * radius);
                    float fade = 0.35f + 0.65f * (i / 48.0f);
                    c.line(p, q, 0.045, Canvas.alpha(solid, fade));
                }
                // Small orbiting moon marker.
                double a = -rotation * 1.8;
                Vec3d moon = base.add(Math.cos(a) * radius, centerY + 0.32,
                        Math.sin(a) * radius);
                double r = 0.13;
                for (int i = 0; i < 18; i++) {
                    double u = i * Math.PI * 2 / 18, v = (i + 1) * Math.PI * 2 / 18;
                    Vec3d p = moon.add(Math.cos(u) * r, Math.sin(u) * r, 0);
                    Vec3d q = moon.add(Math.cos(v) * r, Math.sin(v) * r, 0);
                    c.line(p, q, 0.035, 0xFFE8E4FF);
                }
            }
            case "Corners" -> {
                double r = w * 0.75, len = 0.2;
                for (int ix = -1; ix <= 1; ix += 2) for (int iz = -1; iz <= 1; iz += 2) for (int iy = 0; iy <= 1; iy++) {
                    Vec3d p = base.add(ix * r, iy * h, iz * r);
                    c.line(p, p.add(-ix * len, 0, 0), 0.03, solid);
                    c.line(p, p.add(0, iy == 0 ? len : -len, 0), 0.03, solid);
                    c.line(p, p.add(0, 0, -iz * len), 0.03, solid);
                }
            }
            default -> {
                double wave = (Math.sin(time * 2.5) + 1) / 2, y = wave * h;
                double trail = Math.cos(time * 2.5) > 0 ? -0.3 : 0.3;
                for (int i = 0; i < 40; i++) {
                    double a = i * Math.PI / 20, b = (i + 1) * Math.PI / 20, r = w * 0.85;
                    Vec3d p = base.add(Math.cos(a) * r, y, Math.sin(a) * r);
                    Vec3d q = base.add(Math.cos(b) * r, y, Math.sin(b) * r);
                    c.line(p, q, 0.035, solid);
                    Vec3d p2 = p.add(0, trail, 0), q2 = q.add(0, trail, 0);
                    // Gradient: split into two bands so the edge fades out.
                    c.quad(p, q, q.add(0, trail / 2, 0), p.add(0, trail / 2, 0), Canvas.alpha(solid, 0.35f));
                    c.quad(p.add(0, trail / 2, 0), q.add(0, trail / 2, 0), q2, p2, clear | (0x20 << 24));
                }
            }
        }
    }
}
