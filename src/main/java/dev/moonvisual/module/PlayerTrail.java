package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import java.awt.Color;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/** A trail that follows the player and fades. One instance per style. */
public final class PlayerTrail extends Module {
    public enum Kind { RAINBOW, MOON, STAR, WATER, NEON, PARTICLE, SIMPLE }
    private record Point(Vec3d pos, long born, int serial) { }

    private final Kind kind;
    private final ColorSetting color;
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.3, 2.5, 0.1));
    private final NumberSetting length = add(new NumberSetting("Length", 30, 5, 100, 5));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 80, 10, 100, 5));
    private final NumberSetting fade = add(new NumberSetting("Fade speed", 1, 0.3, 3, 0.1));
    private final ModeSetting animation = add(new ModeSetting("Animation type", "Wave", "Pulse", "Static"));
    private final ArrayDeque<Point> points = new ArrayDeque<>();
    private int serial;

    public PlayerTrail(String name, Kind kind, int defaultColor) {
        super(name, Category.TRAILS, true);
        this.kind = kind;
        this.color = add(new ColorSetting("Color", defaultColor));
    }

    private double lifeMillis() { return length.get() * 50 / fade.get(); }

    @Override public void onTick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        points.removeIf(p -> now - p.born() > lifeMillis());
        Vec3d pos = client.player.getPos();
        Point newest = points.peekLast();
        if (newest != null && newest.pos().squaredDistanceTo(pos) > 64) points.clear();   // teleport
        else if (newest == null || newest.pos().squaredDistanceTo(pos) > 0.01) points.add(new Point(pos, now, serial++));
        while (points.size() > length.getInt()) points.removeFirst();
    }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        if (points.isEmpty()) return;
        long now = System.currentTimeMillis();
        double time = (now % 1_000_000) / 1000.0, life = lifeMillis(), s = size.get();
        Vec3d previous = null;
        float previousAlpha = 0;
        int index = 0, total = points.size();
        var iterator = points.iterator();
        for (int k = 0; k <= total; k++) {
            boolean head = k == total;
            Point point = head ? null : iterator.next();
            // The head of the ribbon is glued to the player for smooth movement.
            Vec3d pos = head ? client.player.getLerpedPos(c.tickDelta) : point.pos();
            float left = head ? 1f : (float) Math.max(0, 1 - (now - point.born()) / life);
            float alpha = left * (float) (opacity.get() / 100);
            int id = head ? serial : point.serial();
            double wave = animation.is("Wave") ? Math.sin(time * 5 + id * 0.5) * 0.07 : 0;
            double pulse = animation.is("Pulse") ? 1 + 0.35 * Math.sin(time * 7 + id * 0.7) : 1;
            Vec3d at = pos.add(0, wave, 0);
            if (previous != null) segment(c, previous, at, previousAlpha, alpha, s * pulse * (0.4 + 0.6 * left), index, time);
            if (!head) decorate(c, at, alpha, s * pulse, id, time);
            previous = at;
            previousAlpha = alpha;
            index++;
        }
    }

    private void segment(Canvas c, Vec3d a, Vec3d b, float alphaA, float alphaB, double s, int index, double time) {
        float alpha = (alphaA + alphaB) / 2;
        switch (kind) {
            case SIMPLE -> c.quad(a.add(0, 0.1, 0), b.add(0, 0.1, 0), b.add(0, 0.1 + 0.35 * s, 0),
                    a.add(0, 0.1 + 0.35 * s, 0), Canvas.alpha(color.get(), alpha));
            case NEON -> {
                Vec3d u = a.add(0, 0.6, 0), v = b.add(0, 0.6, 0);
                c.line(u, v, 0.3 * s, Canvas.alpha(color.get(), alpha * 0.18f));
                c.line(u, v, 0.12 * s, Canvas.alpha(color.get(), alpha * 0.55f));
                c.line(u, v, 0.035 * s, Canvas.alpha(0xFFFFFFFF, alpha));
            }
            case RAINBOW -> {
                for (int band = 0; band < 6; band++) {
                    float hue = (float) ((band / 7.0 + time * 0.1) % 1);
                    int rgb = 0xFF000000 | (Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF);
                    double low = 0.15 + band * 0.12 * s, high = low + 0.12 * s;
                    c.quad(a.add(0, low, 0), b.add(0, low, 0), b.add(0, high, 0), a.add(0, high, 0),
                            Canvas.alpha(rgb, alpha));
                }
            }
            case WATER -> {
                double r = Math.sin(time * 6 + index) * 0.08;
                c.line(a.add(0, 0.15 + r, 0), b.add(0, 0.15 - r, 0), 0.45 * s, Canvas.alpha(color.get(), alpha * 0.4f));
                c.line(a.add(0, 0.22 - r, 0), b.add(0, 0.22 + r, 0), 0.06 * s, Canvas.alpha(0xFFE8FBFF, alpha * 0.8f));
            }
            default -> { }
        }
    }

    private void decorate(Canvas c, Vec3d at, float alpha, double s, int id, double time) {
        double sway = Math.sin(id * 12.9) * 0.3, lift = 0.35 + Math.sin(id * 7.3) * 0.25;
        Vec3d p = at.add(sway, lift, Math.cos(id * 4.1) * 0.3);
        int tint = Canvas.alpha(color.get(), alpha);
        switch (kind) {
            case MOON -> { if (id % 2 == 0) Shape.MOON.draw(c, p, 0.12 * s, time + id, tint); }
            case STAR -> { if (id % 2 == 0) Shape.STAR.draw(c, at.add(sway * 0.5, 0.12, 0), 0.14 * s, time * 2 + id, tint); }
            case WATER -> { if (id % 3 == 0) Shape.DOT.draw(c, p.add(0, -((time * 0.8 + id * 0.37) % 1) * 0.3, 0), 0.04 * s, 0, tint); }
            case PARTICLE -> {
                Shape.DOT.draw(c, p, 0.05 * s, 0, tint);
                Shape.SPARKLE.draw(c, at.add(-sway, 1.1 - lift, sway), 0.08 * s, 0,
                        Canvas.alpha(tint, 0.5f + 0.5f * (float) Math.sin(time * 6 + id)));
            }
            default -> { }
        }
    }

    @Override public void onDisable(MinecraftClient client) { points.clear(); }
    @Override public void onWorldChange(MinecraftClient client) { points.clear(); }
}
