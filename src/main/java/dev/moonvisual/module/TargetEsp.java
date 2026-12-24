package dev.moonvisual.module;

import dev.moonvisual.gui.Anim;
import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Targets;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Highlights the target. Depth tested: it is not visible through walls. */
public final class TargetEsp extends Module {
    private final ModeSetting style = add(new ModeSetting("Style", "Ring", "Orbit stars", "Corners",
            "Square", "Big moon", "Little moons", "Ground circle", "Cosmic particles", "Lightning"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xE0A48CFF));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1, 0.2, 3, 0.1));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 2, 0.1));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 3, 1, 8, 1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 100, 10, 100, 5));
    private final BooleanSetting glow = add(new BooleanSetting("Glow", true));
    private final ModeSetting square = add(new ModeSetting("Square design", "Flat", "Double", "Brackets", "Facing camera"));

    private final Anim fade = new Anim(0);
    private LivingEntity shown;
    private long last = System.nanoTime();

    public TargetEsp() { super("Target ESP", Category.VISUALS, true); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        var target = Targets.get();
        if (target != null) shown = target;
        float appear = fade.update(target == null ? 0 : 1, dt);
        if (shown == null) return;
        if (target == null && appear < 0.03f) { shown = null; return; }

        Vec3d base = shown.getLerpedPos(c.tickDelta);
        double w = shown.getWidth() * size.get(), h = shown.getHeight();
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0 * speed.get();
        int solid = Canvas.alpha(color.get(), appear * (float) (opacity.get() / 100));
        double line = thickness.get() * 0.01;
        switch (style.get()) {
            case "Orbit stars", "Little moons" -> {
                Shape shape = style.is("Orbit stars") ? Shape.STAR : Shape.MOON;
                for (int i = 0; i < 6; i++) {
                    double a = time * 2 + i * Math.PI / 3;
                    Vec3d at = base.add(Math.cos(a) * w, h * 0.5 + Math.sin(a * 2) * 0.2, Math.sin(a) * w);
                    if (glow.get()) Shape.DOT.draw(c, at, 0.17 * size.get(), 0, Canvas.alpha(solid, 0.2f));
                    shape.draw(c, at, 0.1 * size.get(), a, solid);
                }
            }
            case "Big moon" -> {
                double a = time * 1.6;
                Vec3d at = base.add(Math.cos(a) * w * 1.2, h * 0.75, Math.sin(a) * w * 1.2);
                if (glow.get()) Shape.DOT.draw(c, at, 0.4 * size.get(), 0, Canvas.alpha(solid, 0.18f));
                Shape.MOON.draw(c, at, 0.25 * size.get(), 1, solid);
            }
            case "Square" -> square(c, base.add(0, h * 0.5, 0), w * (1.6 - 0.6 * appear), h, time, line, solid);
            case "Ground circle" -> {
                polygon(c, base.add(0, 0.03, 0), w * 1.1, time, 32, line, solid);
                polygon(c, base.add(0, 0.03, 0), w * 0.8, -time * 1.5, 6, line * 0.6, solid);
            }
            case "Cosmic particles" -> {
                for (int i = 0; i < 24; i++) {
                    double t = (time * 0.4 + i / 24.0) % 1, a = i * 2.4 + time;
                    Vec3d at = base.add(Math.cos(a) * w, t * h * 1.2, Math.sin(a) * w);
                    Shape.SPARKLE.draw(c, at, 0.07 * size.get(), 0, Canvas.alpha(solid, (float) Math.sin(t * Math.PI)));
                }
            }
            case "Lightning" -> {
                // A new jagged path about ten times a second.
                Random rnd = new Random((long) (time * 10));
                for (int bolt = 0; bolt < 3; bolt++) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    Vec3d from = base.add(Math.cos(a) * w, h * 1.1, Math.sin(a) * w);
                    for (int i = 1; i <= 6; i++) {
                        a += rnd.nextDouble() - 0.5;
                        Vec3d to = base.add(Math.cos(a) * w * (0.7 + rnd.nextDouble() * 0.6), h * 1.1 * (1 - i / 6.0),
                                Math.sin(a) * w);
                        if (glow.get()) c.line(from, to, line * 3, Canvas.alpha(solid, 0.2f));
                        c.line(from, to, line, solid);
                        from = to;
                    }
                }
            }
            case "Corners" -> {
                double r = w * 0.75, len = 0.2;
                for (int ix = -1; ix <= 1; ix += 2) for (int iz = -1; iz <= 1; iz += 2) for (int iy = 0; iy <= 1; iy++) {
                    Vec3d p = base.add(ix * r, iy * h, iz * r);
                    c.line(p, p.add(-ix * len, 0, 0), line, solid);
                    c.line(p, p.add(0, iy == 0 ? len : -len, 0), line, solid);
                    c.line(p, p.add(0, 0, -iz * len), line, solid);
                }
            }
            default -> {
                double y = (Math.sin(time * 2.5) + 1) / 2 * h;
                polygon(c, base.add(0, y, 0), w * 0.85, 0, 40, line, solid);
            }
        }
    }

    private void square(Canvas c, Vec3d center, double radius, double h, double time, double line, int color) {
        switch (square.get()) {
            case "Facing camera" -> {
                Vec3d[] v = new Vec3d[4];
                for (int i = 0; i < 4; i++) {
                    double a = time * 2 + i * Math.PI / 2, r = radius * (1.25 + 0.08 * Math.sin(time * 5));
                    v[i] = center.add(c.right.multiply(Math.cos(a) * r)).add(c.up.multiply(Math.sin(a) * r));
                }
                for (int i = 0; i < 4; i++) {
                    Vec3d p = v[i], q = v[(i + 1) % 4];
                    // Only the corners are drawn, so the target stays visible.
                    edge(c, p, p.lerp(q, 0.3), line, color);
                    edge(c, q, q.lerp(p, 0.3), line, color);
                }
            }
            case "Double" -> {
                double y = Math.sin(time * 2) * h * 0.4;
                polygon(c, center.add(0, y, 0), radius, time * 2, 4, line, color);
                polygon(c, center.add(0, -y, 0), radius, -time * 2, 4, line, color);
            }
            case "Brackets" -> {
                Vec3d mid = center.add(0, Math.sin(time * 2) * h * 0.4, 0);
                for (int i = 0; i < 4; i++) {
                    double a = time * 2 + i * Math.PI / 2;
                    Vec3d p = mid.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
                    for (int side = -1; side <= 1; side += 2) {
                        double b = a + side * Math.PI / 2;
                        edge(c, p, p.lerp(mid.add(Math.cos(b) * radius, 0, Math.sin(b) * radius), 0.28), line, color);
                    }
                }
            }
            default -> polygon(c, center.add(0, Math.sin(time * 2) * h * 0.4, 0), radius, time * 2, 4, line, color);
        }
    }
    private void edge(Canvas c, Vec3d p, Vec3d q, double line, int color) {
        if (glow.get()) c.line(p, q, line * 3, Canvas.alpha(color, 0.2f));
        c.line(p, q, line, color);
    }

    private void polygon(Canvas c, Vec3d center, double radius, double turn, int sides, double line, int color) {
        for (int i = 0; i < sides; i++) {
            double a = turn + i * Math.PI * 2 / sides, b = turn + (i + 1) * Math.PI * 2 / sides;
            Vec3d p = center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
            Vec3d q = center.add(Math.cos(b) * radius, 0, Math.sin(b) * radius);
            if (glow.get()) c.line(p, q, line * 3, Canvas.alpha(color, 0.2f));
            c.line(p, q, line, color);
        }
    }

    @Override public void onWorldChange(MinecraftClient client) { shown = null; fade.set(0); }
    @Override public void onDisable(MinecraftClient client) { onWorldChange(client); }
}
