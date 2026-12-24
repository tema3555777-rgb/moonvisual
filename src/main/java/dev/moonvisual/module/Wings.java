package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Wings extends Cosmetic {
    private final ModeSetting model = add(new ModeSetting("Model",
            "Angel white", "Black", "Neon", "Blue", "Violet", "Demon", "Moon cosmic", "Galaxy", "Ice", "Fire"));
    private final BooleanSetting custom = add(new BooleanSetting("Use custom color", false));
    private final ColorSetting color = add(new ColorSetting("Custom color", 0xFFFF78C8));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.6, 2, 0.1));
    private final NumberSetting speed = add(new NumberSetting("Flap speed", 1, 0, 3, 0.1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 90, 10, 100, 5));

    public Wings() { super("Wings", Category.WINGS); }

    private int tint() {
        if (custom.get()) return color.get();
        return switch (model.get()) {
            case "Black" -> 0xFF17151F;
            case "Neon" -> 0xFF39F5D0;
            case "Blue" -> 0xFF55AAFF;
            case "Violet" -> 0xFF9A5CFF;
            case "Demon" -> 0xFF8A1528;
            case "Moon cosmic" -> 0xFF2B2466;
            case "Galaxy" -> 0xFF4A1E7A;
            case "Ice" -> 0xFFB5F0FF;
            case "Fire" -> 0xFFFF6A1E;
            default -> 0xFFF4F4FF;
        };
    }

    // Outline points of one wing: x goes outward, y goes up.
    private static final double[][] FEATHERS = {
            {0.35, 0.42}, {0.7, 0.55}, {1.05, 0.5}, {0.98, 0.24}, {0.9, 0.02}, {0.76, -0.2},
            {0.58, -0.38}, {0.4, -0.52}, {0.24, -0.45}, {0.12, -0.25}};
    private static final double[][] MEMBRANE = {
            {0.38, 0.5}, {0.75, 0.68}, {1.15, 0.42}, {0.82, 0.22}, {0.9, -0.2}, {0.55, -0.08},
            {0.46, -0.48}, {0.24, -0.18}};

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        var p = visibleBody(client);
        if (p == null) return;
        float td = c.tickDelta;
        double yaw = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw));
        Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        boolean sneaking = p.isInSneakingPose();
        Vec3d anchor = p.getLerpedPos(td).add(back.multiply(sneaking ? 0.3 : 0.18)).add(0, sneaking ? 0.95 : 1.25, 0);
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        double flap = 0.55 + 0.35 * Math.sin(time * 4 * speed.get());
        int main = Canvas.alpha(tint(), (float) (opacity.get() / 100));
        boolean demon = model.is("Demon");
        double[][] outline = demon ? MEMBRANE : FEATHERS;
        double s = size.get();

        for (int sign = -1; sign <= 1; sign += 2) {
            Vec3d out = right.multiply(sign * Math.cos(flap)).add(back.multiply(Math.sin(flap)));
            Vec3d root = anchor.add(right.multiply(sign * 0.08));
            Vec3d[] pts = new Vec3d[outline.length];
            for (int i = 0; i < outline.length; i++) {
                pts[i] = root.add(out.multiply(outline[i][0] * s)).add(0, outline[i][1] * s, 0);
            }
            for (int i = 0; i + 1 < pts.length; i++) {
                float shade = i % 2 == 0 ? 1f : 0.75f;
                if (model.is("Fire")) shade *= 0.75f + 0.25f * (float) Math.sin(time * 11 + i * 2);
                c.triangle(root, pts[i], pts[i + 1], Canvas.alpha(main, shade));
                if (model.is("Fire")) c.line(pts[i], pts[i + 1], 0.04, 0xFFFFD040);
                if (model.is("Ice")) c.line(root, pts[i], 0.015, 0xE0FFFFFF);
                if (model.is("Neon")) c.line(pts[i], pts[i + 1], 0.025, tint() | 0xFF000000);
                if (demon) c.line(root, pts[i], 0.025, Canvas.alpha(0xFF2A0A10, (float) (opacity.get() / 100)));
            }
            if (demon) {
                c.line(root, pts[1], 0.06, 0xFF1A060A);
                c.line(pts[1], pts[2], 0.045, 0xFF1A060A);
            }
            if (model.is("Moon cosmic") || model.is("Galaxy")) {
                for (int i = 1; i < pts.length; i += 2) {
                    float twinkle = 0.5f + 0.5f * (float) Math.sin(time * 3 + i + sign);
                    Vec3d star = root.lerp(pts[i], 0.7).add(back.multiply(0.02));
                    Shape.SPARKLE.draw(c, star, 0.05 * s, 0, Canvas.alpha(0xFFE8DCFF, twinkle));
                }
            }
        }
    }
}
