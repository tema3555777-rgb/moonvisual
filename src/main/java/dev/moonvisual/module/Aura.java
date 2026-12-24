package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class Aura extends Cosmetic {
    private final ModeSetting mode = add(new ModeSetting("Type", "Head moons", "Cosmic spiral", "Star belt"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFE4DAFF));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 2, 0.1));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1, 0.2, 3, 0.1));

    public Aura() { super("Moon Aura", Category.WINGS); }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        var p = visibleBody(client);
        if (p == null) return;
        Vec3d base = p.getLerpedPos(c.tickDelta);
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0 * speed.get();
        int count = mode.is("Cosmic spiral") ? 30 : mode.is("Star belt") ? 12 : 4;
        for (int i = 0; i < count; i++) {
            double a = time * 2 + i * Math.PI * 2 / count;
            double y = 2.1 + Math.sin(a * 2) * 0.05, r = 0.5;
            Shape shape = Shape.MOON;
            if (mode.is("Cosmic spiral")) {
                double t = (i / 30.0 + time * 0.15) % 1;
                a = t * Math.PI * 6 + time;
                y = t * 2;
                r = 0.7;
                shape = Shape.SPARKLE;
            } else if (mode.is("Star belt")) {
                y = 0.95;
                r = 0.75;
                shape = Shape.STAR;
            }
            Vec3d at = base.add(Math.cos(a) * r, y, Math.sin(a) * r);
            Shape.DOT.draw(c, at, 0.12 * size.get(), 0, Canvas.alpha(color.get(), 0.15f));
            shape.draw(c, at, 0.075 * size.get(), a, color.get());
        }
    }
}
