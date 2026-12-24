package dev.moonvisual.module;

import dev.moonvisual.gui.Anim;
import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Models;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Targets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Translucent ghosts circling the target. */
public final class GhostEsp extends Module {
    private final NumberSetting count = add(new NumberSetting("Ghost count", 3, 1, 8, 1));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1, 0.2, 3, 0.1));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 2.5, 0.1));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFB9A8FF));
    private final ColorSetting second = add(new ColorSetting("Second color", 0xFF7FE8FF));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 55, 10, 100, 5));
    private final BooleanSetting glow = add(new BooleanSetting("Glow", true));
    private final Anim fade = new Anim(0);
    private LivingEntity shown;
    private long last = System.nanoTime();

    public GhostEsp() { super("Ghost ESP", Category.VISUALS, true); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        var target = Targets.get();
        if (target != null) shown = target;
        float appear = fade.update(target == null ? 0 : 1, dt);
        if (shown == null) return;
        if (target == null && appear < 0.03f) { shown = null; return; }
        if (shown.squaredDistanceTo(client.player) > 64 * 64) return;

        Vec3d base = shown.getLerpedPos(c.tickDelta);
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        double radius = shown.getWidth() + 0.35;
        int n = count.getInt();
        for (int i = 0; i < n; i++) {
            double a = time * speed.get() * 2 + i * Math.PI * 2 / n;
            int tint = Canvas.alpha(i % 2 == 0 ? color.get() : second.get(), appear * (float) (opacity.get() / 100));
            double s = 0.2 * size.get() * (0.6 + 0.4 * appear);
            // Fading wisps behind each ghost.
            if (glow.get()) {
                for (int t = 1; t <= 6; t++) {
                    Vec3d p = orbit(base, a - t * 0.14, radius, shown.getHeight(), time, i);
                    Shape.DOT.draw(c, p.add(0, -s * 0.4, 0), s * (0.75 - t * 0.09), 0, Canvas.alpha(tint, 0.3f - t * 0.04f));
                }
            }
            Vec3d at = orbit(base, a, radius, shown.getHeight(), time, i);
            // Face along the direction of flight.
            Models.ghost(c, at, a, s, time + i, tint);
            if (glow.get()) Shape.DOT.draw(c, at, s * 1.35, 0, Canvas.alpha(tint, 0.14f));
        }
    }
    private static Vec3d orbit(Vec3d base, double a, double radius, double height, double time, int i) {
        double y = height * 0.55 + Math.sin(time * 2 + i * 2.1) * height * 0.28;
        return base.add(Math.cos(a) * radius, y, Math.sin(a) * radius);
    }
    @Override public void onWorldChange(MinecraftClient client) { shown = null; fade.set(0); }
    @Override public void onDisable(MinecraftClient client) { onWorldChange(client); }
}
