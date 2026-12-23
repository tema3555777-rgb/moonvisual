package dev.moonvisual.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** The entity last attacked or looked at, shared by Target HUD and Target ESP. */
public final class Targets {
    private static LivingEntity target;
    private static int ticks;
    private Targets() { }

    public static void select(Entity entity) {
        if (entity instanceof LivingEntity living && !living.isInvisible()) {
            target = living;
            ticks = 100;
        }
    }
    public static void tick(MinecraftClient client) {
        select(client.targetedEntity);
        if (target != null && (target.isRemoved() || !target.isAlive() || target.isInvisible() || --ticks <= 0)) clear();
    }
    public static LivingEntity get() { return target; }
    public static void clear() { target = null; ticks = 0; }
}
