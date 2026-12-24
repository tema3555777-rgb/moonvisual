package dev.moonvisual.render;

import net.minecraft.util.math.Vec3d;

/** Small shaded 3D figures built from quads: ghosts, spheres and boxes. */
public final class Models {
    private Models() { }

    private static int shade(int color, double light) {
        int r = (int) Math.min(255, ((color >> 16) & 255) * light);
        int g = (int) Math.min(255, ((color >> 8) & 255) * light);
        int b = (int) Math.min(255, (color & 255) * light);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
    /** Turns a local offset (x right, y up, z forward) by yaw. */
    public static Vec3d at(Vec3d origin, double yaw, double x, double y, double z) {
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        return origin.add(-x * cos - z * sin, y, -x * sin + z * cos);
    }

    public static void box(Canvas c, Vec3d origin, double yaw, double x, double y, double z,
                           double w, double h, double d, int color) {
        Vec3d[] v = new Vec3d[8];
        for (int i = 0; i < 8; i++) {
            v[i] = at(origin, yaw, x + ((i & 1) == 0 ? -w : w) / 2, y + ((i & 2) == 0 ? -h : h) / 2,
                    z + ((i & 4) == 0 ? -d : d) / 2);
        }
        c.quad(v[2], v[3], v[7], v[6], shade(color, 1.12));
        c.quad(v[0], v[1], v[5], v[4], shade(color, 0.55));
        c.quad(v[4], v[5], v[7], v[6], shade(color, 0.95));
        c.quad(v[0], v[1], v[3], v[2], shade(color, 0.7));
        c.quad(v[0], v[4], v[6], v[2], shade(color, 0.82));
        c.quad(v[1], v[5], v[7], v[3], shade(color, 0.82));
    }

    public static void sphere(Canvas c, Vec3d center, double radius, int color) {
        int rings = 8, parts = 12;
        for (int r = 0; r < rings; r++) {
            double a = -Math.PI / 2 + Math.PI * r / rings, b = -Math.PI / 2 + Math.PI * (r + 1) / rings;
            for (int p = 0; p < parts; p++) {
                double s = Math.PI * 2 * p / parts, t = Math.PI * 2 * (p + 1) / parts;
                c.quad(onSphere(center, radius, a, s), onSphere(center, radius, a, t),
                        onSphere(center, radius, b, t), onSphere(center, radius, b, s),
                        shade(color, 0.72 + 0.3 * r / rings + 0.08 * Math.cos(s)));
            }
        }
    }
    private static Vec3d onSphere(Vec3d c, double r, double lat, double lon) {
        return c.add(Math.cos(lat) * Math.cos(lon) * r, Math.sin(lat) * r, Math.cos(lat) * Math.sin(lon) * r);
    }

    // Height and radius of the ghost body, from the hem to the top of the head.
    private static final double[][] PROFILE = {
            {-1.0, 0.78}, {-0.65, 0.66}, {-0.25, 0.64}, {0.15, 0.68}, {0.5, 0.64}, {0.78, 0.46}, {0.95, 0.22}, {1.0, 0}};

    /** A ghost about 2*size tall with a waving hem, facing the given yaw. */
    public static void ghost(Canvas c, Vec3d center, double yaw, double size, double time, int color) {
        int parts = 14;
        for (int row = 0; row + 1 < PROFILE.length; row++) {
            for (int p = 0; p < parts; p++) {
                double a = Math.PI * 2 * p / parts, b = Math.PI * 2 * (p + 1) / parts;
                // The lower rows fade out so the tail dissolves into the air.
                float alpha = row == 0 ? 0.35f : row == 1 ? 0.7f : 1f;
                c.quad(ghostPoint(center, size, time, row, a), ghostPoint(center, size, time, row, b),
                        ghostPoint(center, size, time, row + 1, b), ghostPoint(center, size, time, row + 1, a),
                        Canvas.alpha(shade(color, 0.8 + 0.25 * row / PROFILE.length + 0.1 * Math.cos(a - yaw)), alpha));
            }
        }
        int eye = (Math.min(255, (color >>> 24) * 2) << 24) | 0x0C0A18;
        for (int side = -1; side <= 1; side += 2) {
            box(c, center, yaw, side * 0.22 * size, 0.38 * size, 0.64 * size,
                    0.15 * size, 0.24 * size, 0.06 * size, eye);
        }
        // Little arms.
        for (int side = -1; side <= 1; side += 2) {
            box(c, center, yaw, side * 0.74 * size, (-0.05 + Math.sin(time * 4 + side) * 0.08) * size, 0.15 * size,
                    0.28 * size, 0.18 * size, 0.2 * size, color);
        }
    }
    private static Vec3d ghostPoint(Vec3d c, double size, double time, int row, double a) {
        double y = PROFILE[row][0], r = PROFILE[row][1];
        if (row == 0) y += Math.sin(a * 4 + time * 5) * 0.16;
        if (row < 2) r += Math.sin(a * 3 - time * 4) * 0.06;
        return c.add(Math.cos(a) * r * size, y * size, Math.sin(a) * r * size);
    }
}
