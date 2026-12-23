package dev.moonvisual.module;

import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class Trail extends Module {
    private final ModeSetting type = add(new ModeSetting("Type", "Colored dust", "End rod", "Hearts"));
    private final ColorSetting color = add(new ColorSetting("Dust color", 0xFF9B7BFF));
    private final NumberSetting amount = add(new NumberSetting("Amount", 2, 1, 8, 1));
    private final NumberSetting scale = add(new NumberSetting("Dust size", 1, 0.4, 2, 0.1));

    public Trail() { super("Trail", Category.PARTICLES, true); }

    @Override public void onTick(MinecraftClient client) {
        var p = client.player;
        // Only while moving, so standing still does not fill the screen.
        if (p.getVelocity().horizontalLengthSquared() < 0.001) return;
        ParticleEffect effect = switch (type.get()) {
            case "End rod" -> ParticleTypes.END_ROD;
            case "Hearts" -> ParticleTypes.HEART;
            default -> new DustParticleEffect(color.get() & 0xFFFFFF, (float) scale.get());
        };
        var rnd = p.getRandom();
        for (int i = 0; i < amount.getInt(); i++) {
            client.world.addParticle(effect, p.getX() + rnd.nextDouble() * 0.6 - 0.3, p.getY() + 0.1,
                    p.getZ() + rnd.nextDouble() * 0.6 - 0.3, 0, 0, 0);
        }
    }
}
