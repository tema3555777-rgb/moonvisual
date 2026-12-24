package dev.moonvisual.module;

import dev.moonvisual.render.Canvas;
import dev.moonvisual.setting.*;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/** Expanding rings where the player jumps and lands. */
public final class JumpRings extends Module {
    private record Ring(Vec3d center, long start) { }

    private final ColorSetting color = add(new ColorSetting("Color", 0xFFB49CFF));
    private final NumberSetting size = add(new NumberSetting("Size", 1, 0.5, 3, 0.1));
    private final BooleanSetting landing = add(new BooleanSetting("On landing", true));
    private final ArrayDeque<Ring> rings = new ArrayDeque<>();
    private boolean grounded = true;

    public JumpRings() { super("Jump Rings", Category.VISUALS, true); }

    @Override public void onTick(MinecraftClient client) {
        var p = client.player;
        boolean now = p.isOnGround();
        boolean jumped = grounded && !now && p.getVelocity().y > 0;
        boolean landed = !grounded && now && landing.get();
        if (jumped || landed) rings.add(new Ring(p.getPos(), System.currentTimeMillis()));
        grounded = now;
        while (rings.size() > 8) rings.removeFirst();
    }

    @Override public void onWorld(Canvas c, MinecraftClient client) {
        long now = System.currentTimeMillis();
        rings.removeIf(r -> now - r.start() > 700);
        for (Ring ring : rings) {
            float t = (now - ring.start()) / 700f;
            double radius = (0.2 + t) * size.get();
            int tint = Canvas.alpha(color.get(), 1 - t);
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
                c.line(ring.center().add(Math.cos(a) * radius, 0.05, Math.sin(a) * radius),
                        ring.center().add(Math.cos(b) * radius, 0.05, Math.sin(b) * radius), 0.04, tint);
            }
        }
    }

    @Override public void onDisable(MinecraftClient client) { rings.clear(); }
    @Override public void onWorldChange(MinecraftClient client) { rings.clear(); grounded = true; }
}
