package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Models;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** A client-only companion drawn next to the player. It is not an entity. */
public final class Pet extends Module {
    private final ModeSetting type = add(new ModeSetting("Pet", "Little moon", "Ghost", "Cat", "Dog", "Dragon",
            "Slime", "Little star", "Cube satellite"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFC9BCFF));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 2.5, 0.1));
    private final NumberSetting height = add(new NumberSetting("Height", 1.4, 0.2, 3, 0.1));
    private final NumberSetting distance = add(new NumberSetting("Distance", 1.4, 0.6, 4, 0.2));

    private Vec3d position;
    private double yaw;
    private long last = System.nanoTime();

    public Pet() { super("Pet", Category.PETS, true); }

    private boolean walks() { return type.is("Cat") || type.is("Dog") || type.is("Slime"); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1e9);
        last = now;
        var p = client.player;
        if (p.isSpectator()) return;
        Vec3d owner = p.getLerpedPos(c.tickDelta);
        double body = Math.toRadians(MathHelper.lerpAngleDegrees(c.tickDelta, p.prevBodyYaw, p.bodyYaw));
        // Beside and slightly behind, so it never covers the crosshair.
        Vec3d goal = Models.at(owner, body, distance.get(), walks() ? 0 : height.get(), -0.6);
        if (position == null || position.squaredDistanceTo(owner) > 256) position = goal;
        Vec3d before = position;
        position = position.lerp(goal, 1 - Math.exp(-4 * dt));
        Vec3d moved = position.subtract(before);
        double pace = Math.min(1, moved.horizontalLength() / Math.max(dt, 0.001) / 3);
        double wanted = pace > 0.08 ? Math.atan2(-moved.x, moved.z) : body;
        yaw += Math.IEEEremainder(wanted - yaw, Math.PI * 2) * (1 - Math.exp(-8 * dt));
        draw(c, position, (System.currentTimeMillis() % 1_000_000) / 1000.0, pace);
    }

    private void draw(Canvas c, Vec3d at, double time, double pace) {
        double s = size.get();
        int main = color.get(), dark = 0xFF1A1730, light = 0xFFF4F1FF;
        double bob = Math.sin(time * 2.5) * 0.08;
        Vec3d fly = at.add(0, bob, 0);
        switch (type.get()) {
            case "Little moon" -> {
                Models.sphere(c, fly, 0.24 * s, main);
                Shape.DOT.draw(c, fly, 0.42 * s, 0, Canvas.alpha(main, 0.15f));
                for (int side = -1; side <= 1; side += 2) Models.box(c, fly, yaw, side * 0.09 * s, 0.03 * s, 0.23 * s,
                        0.05 * s, 0.07 * s, 0.03 * s, dark);
                Shape.SPARKLE.draw(c, fly.add(Math.cos(time * 2) * 0.45 * s, 0.1, Math.sin(time * 2) * 0.45 * s),
                        0.07 * s, 0, light);
            }
            case "Ghost" -> Models.ghost(c, fly, yaw, 0.28 * s, time, Canvas.alpha(main, 0.7f));
            case "Cat", "Dog" -> quadruped(c, at, time, pace, s, main, dark, type.is("Cat"));
            case "Dragon" -> {
                Models.box(c, fly, yaw, 0, 0, 0, 0.26 * s, 0.24 * s, 0.46 * s, main);
                Models.box(c, fly, yaw, 0, 0.18 * s, 0.32 * s, 0.24 * s, 0.22 * s, 0.26 * s, main);
                for (int side = -1; side <= 1; side += 2) {
                    Models.box(c, fly, yaw, side * 0.07 * s, 0.33 * s, 0.27 * s, 0.05 * s, 0.12 * s, 0.05 * s, light);
                    Models.box(c, fly, yaw, side * 0.07 * s, 0.22 * s, 0.455 * s, 0.05 * s, 0.05 * s, 0.02 * s, dark);
                    double flap = Math.sin(time * 9) * 0.3;
                    Vec3d root = Models.at(fly, yaw, side * 0.13 * s, 0.08 * s, 0);
                    Vec3d tip = Models.at(fly, yaw, side * 0.65 * s, (0.15 + flap) * s, 0.05 * s);
                    Vec3d back = Models.at(fly, yaw, side * 0.45 * s, (flap * 0.5 - 0.05) * s, -0.3 * s);
                    c.triangle(root, tip, back, Canvas.alpha(main, 0.8f));
                    c.line(root, tip, 0.03 * s, dark);
                }
                for (int i = 1; i <= 3; i++) {
                    double w = (0.18 - i * 0.04) * s;
                    Models.box(c, fly, yaw, Math.sin(time * 4 - i) * 0.05 * i * s, 0, (-0.2 - 0.14 * i) * s,
                            w, w, 0.15 * s, main);
                }
            }
            case "Slime" -> {
                double hop = pace > 0.08 ? Math.abs(Math.sin(time * 8)) * 0.25 : 0;
                double squash = 1 + Math.sin(time * (pace > 0.08 ? 16 : 3)) * 0.08;
                double w = 0.42 * s / Math.sqrt(squash), h = 0.38 * s * squash;
                Vec3d base = at.add(0, hop + h / 2, 0);
                for (int side = -1; side <= 1; side += 2) Models.box(c, base, yaw, side * 0.1 * s, 0.05 * s, w / 2,
                        0.07 * s, 0.08 * s, 0.02 * s, dark);
                Models.box(c, base, yaw, 0, 0, 0, w * 0.6, h * 0.6, w * 0.6, main);
                Models.box(c, base, yaw, 0, 0, 0, w, h, w, Canvas.alpha(main, 0.45f));
            }
            case "Little star" -> {
                Shape.DOT.draw(c, fly, 0.45 * s, 0, Canvas.alpha(main, 0.15f));
                Shape.STAR.draw(c, fly, 0.28 * s, time, main);
                Shape.STAR.draw(c, fly, 0.13 * s, time, light);
                for (int i = 0; i < 3; i++) {
                    double a = time * 3 + i * 2.1;
                    Shape.SPARKLE.draw(c, fly.add(Math.cos(a) * 0.4 * s, Math.sin(a * 2) * 0.15, Math.sin(a) * 0.4 * s),
                            0.06 * s, 0, main);
                }
            }
            default -> {
                Models.box(c, fly, time, 0, 0, 0, 0.28 * s, 0.28 * s, 0.28 * s, main);
                Models.box(c, fly, time, 0, 0, 0.142 * s, 0.14 * s, 0.05 * s, 0.01 * s, light);
                for (int i = 0; i < 3; i++) {
                    Models.box(c, fly, -time * 2 + i * Math.PI * 2 / 3, 0.4 * s, 0, 0, 0.08 * s, 0.08 * s, 0.08 * s, light);
                }
            }
        }
    }

    private void quadruped(Canvas c, Vec3d at, double time, double pace, double s, int main, int dark, boolean cat) {
        double step = Math.sin(time * 11) * 0.09 * pace;
        for (int x = -1; x <= 1; x += 2) {
            for (int z = -1; z <= 1; z += 2) {
                Models.box(c, at, yaw, x * 0.09 * s, 0.09 * s, (z * 0.16 + step * x * z) * s,
                        0.08 * s, 0.18 * s, 0.08 * s, main);
            }
        }
        Models.box(c, at, yaw, 0, 0.27 * s, 0, 0.28 * s, 0.2 * s, 0.46 * s, main);
        Models.box(c, at, yaw, 0, 0.43 * s, 0.28 * s, 0.28 * s, 0.25 * s, 0.22 * s, main);
        Models.box(c, at, yaw, 0, 0.38 * s, (cat ? 0.4 : 0.44) * s, 0.13 * s, 0.09 * s, (cat ? 0.03 : 0.11) * s, 0xFFF4F1FF);
        Models.box(c, at, yaw, 0, 0.41 * s, (cat ? 0.42 : 0.5) * s, 0.05 * s, 0.04 * s, 0.02 * s, dark);
        for (int side = -1; side <= 1; side += 2) {
            Models.box(c, at, yaw, side * 0.07 * s, 0.47 * s, 0.395 * s, 0.045 * s, 0.05 * s, 0.015 * s, dark);
            if (cat) Models.box(c, at, yaw, side * 0.09 * s, 0.59 * s, 0.26 * s, 0.08 * s, 0.09 * s, 0.05 * s, main);
            else Models.box(c, at, yaw, side * 0.17 * s, 0.41 * s, 0.26 * s, 0.07 * s, 0.2 * s, 0.1 * s, dark);
        }
        double wag = Math.sin(time * (cat ? 2.5 : 10)) * 0.08;
        for (int i = 1; i <= (cat ? 4 : 2); i++) {
            Models.box(c, at, yaw, wag * i * 0.5 * s, (0.3 + 0.07 * i) * s, (-0.22 - 0.06 * i) * s,
                    0.06 * s, 0.1 * s, 0.07 * s, main);
        }
    }

    @Override public void onDisable(MinecraftClient client) { position = null; }
    @Override public void onWorldChange(MinecraftClient client) { position = null; }
}
