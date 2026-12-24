package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.render.Models;
import dev.moonvisual.render.Shape;
import dev.moonvisual.setting.*;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Plays when something you hit a moment ago dies (health reported as zero). */
public final class KillEffects extends Module {
    private record Hit(LivingEntity entity, long time) { }
    private record Effect(Vec3d pos, long start, int seed) { }

    private final ModeSetting mode = add(new ModeSetting("Effect", "Ghost fall", "Moon explosion", "Star explosion",
            "Soul", "Lightning", "Particles"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xE0C0A8FF));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 2.5, 0.1));
    private final NumberSetting duration = add(new NumberSetting("Duration", 1.5, 0.5, 4, 0.1));
    private final NumberSetting count = add(new NumberSetting("Count", 30, 5, 80, 5));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1, 0.3, 3, 0.1));
    private final Map<Integer, Hit> hits = new HashMap<>();
    private final ArrayDeque<Effect> effects = new ArrayDeque<>();

    public KillEffects() { super("Kill Effects", Category.VISUALS, true); }

    @Override public void onAttack(MinecraftClient client, Entity target) {
        if (target instanceof LivingEntity living && !living.isDead()) {
            hits.put(target.getId(), new Hit(living, System.currentTimeMillis()));
        }
    }

    public void preview(MinecraftClient client) {
        var p = client.player;
        if (p != null) spawn(p.getPos().add(p.getRotationVector().multiply(3, 0, 3)));
    }
    private void spawn(Vec3d pos) {
        effects.add(new Effect(pos, System.currentTimeMillis(), pos.hashCode()));
        while (effects.size() > 8) effects.removeFirst();
    }

    @Override public void onTick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        hits.values().removeIf(hit -> {
            if (hit.entity().isDead()) {
                spawn(hit.entity().getPos());
                return true;
            }
            return now - hit.time() > 5000 || hit.entity().isRemoved();
        });
    }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        long now = System.currentTimeMillis();
        double life = duration.get() * 1000;
        effects.removeIf(e -> now - e.start() > life);
        for (Effect e : effects) {
            if (e.pos().squaredDistanceTo(client.player.getPos()) > 80 * 80) continue;
            float t = (float) ((now - e.start()) / life);
            draw(c, e, t, (now - e.start()) / 1000.0 * speed.get());
        }
    }

    private void draw(Canvas c, Effect e, float t, double time) {
        float alpha = Math.min(1, (1 - t) * 2);
        int tint = Canvas.alpha(color.get(), alpha);
        double s = size.get();
        Vec3d center = e.pos().add(0, 1, 0);
        // Seeded, so every frame sees the same directions without storing particles.
        Random rnd = new Random(e.seed());
        switch (mode.get()) {
            case "Ghost fall" -> {
                double y = 1.6 - Math.min(1, time) * 1.2;
                Models.ghost(c, e.pos().add(Math.sin(time * 6) * 0.15, y, 0), time * 3, 0.35 * s, time,
                        Canvas.alpha(tint, 0.7f));
            }
            case "Soul" -> {
                Vec3d soul = e.pos().add(0, 0.8 + time * 1.2, 0);
                Models.ghost(c, soul, time * 4, 0.25 * s, time, Canvas.alpha(tint, 0.55f));
                for (int i = 0; i < 18; i++) {
                    double a = i * 0.7 + time * 5, r = 0.5 * s;
                    Shape.DOT.draw(c, e.pos().add(Math.cos(a) * r, (i / 18.0) * (time * 1.2 + 0.8), Math.sin(a) * r),
                            0.05 * s, 0, Canvas.alpha(tint, i / 18f));
                }
            }
            case "Lightning" -> {
                Random jag = new Random(e.seed() + (long) (time * 12));
                for (int bolt = 0; bolt < 3; bolt++) {
                    Vec3d from = e.pos().add(0, 5 * s, 0);
                    for (int i = 1; i <= 8; i++) {
                        Vec3d to = e.pos().add((jag.nextDouble() - 0.5) * s * (i == 8 ? 0.1 : 1), 5 * s * (1 - i / 8.0),
                                (jag.nextDouble() - 0.5) * s * (i == 8 ? 0.1 : 1));
                        c.line(from, to, 0.18 * s, Canvas.alpha(tint, 0.25f));
                        c.line(from, to, 0.04 * s, Canvas.alpha(0xFFFFFFFF, alpha));
                        from = to;
                    }
                }
                Shape.DOT.draw(c, e.pos().add(0, 0.1, 0), 0.8 * s * t + 0.2, 0, Canvas.alpha(tint, 0.3f));
            }
            default -> {
                Shape shape = mode.is("Moon explosion") ? Shape.MOON : mode.is("Star explosion") ? Shape.STAR : Shape.DOT;
                double travel = 1 - Math.pow(1 - Math.min(1, t * speed.get()), 3);
                for (int i = 0; i < count.getInt(); i++) {
                    double a = rnd.nextDouble() * Math.PI * 2, y = rnd.nextDouble() * 2 - 1;
                    double flat = Math.sqrt(1 - y * y), reach = (1 + rnd.nextDouble()) * 1.3 * s;
                    Vec3d p = center.add(Math.cos(a) * flat * reach * travel, y * reach * travel - t * t * 0.8,
                            Math.sin(a) * flat * reach * travel);
                    double part = (mode.is("Particles") ? 0.06 : 0.15) * s * (1 - t * 0.5);
                    shape.draw(c, p, part, time * 4 + i, tint);
                }
                Shape.DOT.draw(c, center, 0.5 * s + t * 1.5, 0, Canvas.alpha(tint, 0.2f * (1 - t)));
            }
        }
    }

    @Override public void onDisable(MinecraftClient client) { hits.clear(); effects.clear(); }
    @Override public void onWorldChange(MinecraftClient client) { hits.clear(); effects.clear(); }
}
