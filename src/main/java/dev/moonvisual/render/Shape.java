package dev.moonvisual.render;

import net.minecraft.util.math.Vec3d;

/** Flat particle shapes that always face the camera. */
public enum Shape {
    DOT, STAR, SPARKLE, HEART, SNOWFLAKE, MOON;

    public void draw(Canvas c, Vec3d center, double size, double rotation, int color) {
        switch (this) {
            case DOT -> fan(c, center, size, rotation, color, 8, a -> 1);
            case STAR -> fan(c, center, size, rotation, color, 10, a -> Math.round(a / (Math.PI / 5)) % 2 == 0 ? 1 : 0.42);
            case SPARKLE -> fan(c, center, size, rotation, color, 8, a -> Math.round(a / (Math.PI / 4)) % 2 == 0 ? 1.2 : 0.18);
            case HEART -> {
                Vec3d previous = heart(c, center, size, 0);
                for (int i = 1; i <= 16; i++) {
                    Vec3d next = heart(c, center, size, i * Math.PI / 8);
                    c.triangle(center, previous, next, color);
                    previous = next;
                }
            }
            case SNOWFLAKE -> {
                for (int i = 0; i < 6; i++) {
                    double a = rotation + i * Math.PI / 3;
                    Vec3d tip = point(c, center, Math.cos(a) * size, Math.sin(a) * size);
                    c.line(center, tip, size * 0.16, color);
                    Vec3d mid = point(c, center, Math.cos(a) * size * 0.55, Math.sin(a) * size * 0.55);
                    for (int side = -1; side <= 1; side += 2) {
                        double b = a + side * 0.55;
                        c.line(mid, point(c, center, Math.cos(b) * size * 0.85, Math.sin(b) * size * 0.85), size * 0.1, color);
                    }
                }
            }
            case MOON -> {
                Vec3d outer = null, inner = null;
                for (int i = 0; i <= 12; i++) {
                    double t = -Math.PI / 2 + i * Math.PI / 12;
                    double y = Math.sin(t), ox = -Math.cos(t), ix = -Math.cos(t) * 0.35;
                    Vec3d o = turned(c, center, ox * size, y * size, rotation * 0.3);
                    Vec3d n = turned(c, center, ix * size, y * size, rotation * 0.3);
                    if (outer != null) c.quad(outer, o, n, inner, color);
                    outer = o; inner = n;
                }
            }
        }
    }
    private interface Radius { double at(double angle); }

    private static void fan(Canvas c, Vec3d center, double size, double rotation, int color, int points, Radius radius) {
        Vec3d previous = null;
        for (int i = 0; i <= points; i++) {
            double a = i * Math.PI * 2 / points, r = radius.at(a) * size;
            Vec3d next = point(c, center, Math.cos(a + rotation) * r, Math.sin(a + rotation) * r);
            if (previous != null) c.triangle(center, previous, next, color);
            previous = next;
        }
    }
    private static Vec3d heart(Canvas c, Vec3d center, double size, double t) {
        double x = 16 * Math.pow(Math.sin(t), 3);
        double y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
        return point(c, center, x * size / 16, y * size / 16);
    }
    private static Vec3d turned(Canvas c, Vec3d center, double x, double y, double a) {
        return point(c, center, x * Math.cos(a) - y * Math.sin(a), x * Math.sin(a) + y * Math.cos(a));
    }
    private static Vec3d point(Canvas c, Vec3d center, double x, double y) {
        return center.add(c.right.multiply(x)).add(c.up.multiply(y));
    }
}
