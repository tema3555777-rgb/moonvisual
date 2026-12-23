package dev.moonvisual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Something worn by the local player, drawn only when the body is visible. */
public abstract class Cosmetic extends Module {
    protected Cosmetic(String name, Category category) { super(name, category, true); }

    protected static ClientPlayerEntity visibleBody(MinecraftClient client) {
        var p = client.player;
        if (client.options.getPerspective().isFirstPerson() || p.isInvisible() || p.isSpectator()
                || p.isSleeping() || p.isGliding() || p.isInSwimmingPose()) return null;
        return p;
    }
}
