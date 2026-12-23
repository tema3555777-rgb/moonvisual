package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** One falling effect. Each instance has its own settings and particle list. */
public final class AmbientParticles extends Module {
    private static final class Particle {
        double x, y, z, oldX, oldY, oldZ, phase, scale;
        int age, life;
    }
    private final Shape shape;
    private final boolean glow;
    private final ColorSetting color;
    private final NumberSetting count = add(new NumberSetting("Count", 80, 10, 250, 10));
    private final NumberSetting fall = add(new NumberSetting("Fall speed", 1, 0.1, 4, 0.1));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.3, 3, 0.1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 90, 10, 100, 5));
    private final NumberSetting range = add(new NumberSetting("Range", 16, 6, 40, 1));
    private final NumberSetting animation = add(new NumberSetting("Animation speed", 1, 0, 4, 0.1));
    private final List<Particle> particles = new ArrayList<>();

    public AmbientParticles(String name, Shape shape, int defaultColor, boolean glow) {
        super(name, Category.PARTICLES, true);
        this.shape = shape;
        this.glow = glow;
        this.color = add(new ColorSetting("Color", defaultColor));
    }

    @Override public void onTick(MinecraftClient client) {
        var rnd = ThreadLocalRandom.current();
        Vec3d center = client.player.getPos();
        double r = range.get();
        var pos = new BlockPos.Mutable();
        particles.removeIf(p -> {
            p.oldX = p.x; p.oldY = p.y; p.oldZ = p.z;
            double t = p.age * 0.05 + p.phase;
            p.x += Math.sin(t) * 0.01;
            p.z += Math.cos(t * 0.8) * 0.01;
            p.y -= 0.04 * fall.get();
            return ++p.age > p.life || center.squaredDistanceTo(p.x, p.y, p.z) > r * r * 3
                    || !client.world.getBlockState(pos.set(p.x, p.y, p.z)).isAir();
        });
        int wanted = count.getInt();
        while (particles.size() > wanted) particles.remove(particles.size() - 1);
        for (int i = 0; i < wanted / 40 + 2 && particles.size() < wanted; i++) {
            Particle p = new Particle();
            p.x = p.oldX = center.x + rnd.nextDouble(-r, r);
            p.y = p.oldY = center.y + rnd.nextDouble(0, 9);
            p.z = p.oldZ = center.z + rnd.nextDouble(-r, r);
            p.phase = rnd.nextDouble(Math.PI * 2);
            p.scale = rnd.nextDouble(0.7, 1.3);
            p.life = rnd.nextInt(80, 200);
            particles.add(p);
        }
    }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        float td = c.tickDelta;
        for (Particle p : particles) {
            double time = (p.age + td) * animation.get();
            float fade = Math.max(0, Math.min(1, Math.min((p.age + td) / 20f, (p.life - p.age - td) / 20f)));
            if (shape == Shape.SPARKLE) fade *= 0.55f + 0.45f * (float) Math.sin(time * 0.35 + p.phase);
            int tint = Canvas.alpha(color.get(), fade * (float) (opacity.get() / 100));
            Vec3d at = new Vec3d(p.oldX + (p.x - p.oldX) * td, p.oldY + (p.y - p.oldY) * td,
                    p.oldZ + (p.z - p.oldZ) * td);
            double s = 0.09 * size.get() * p.scale;
            double rotation = time * 0.04 + p.phase;
            if (glow) Shape.DOT.draw(c, at, s * 1.6, 0, Canvas.alpha(tint, 0.18f));
            shape.draw(c, at, s, rotation, tint);
        }
    }

    @Override public void onDisable(MinecraftClient client) { particles.clear(); }
    @Override public void onWorldChange(MinecraftClient client) { particles.clear(); }
}
