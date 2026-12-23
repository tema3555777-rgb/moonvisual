package dev.moonvisual.module;

import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class HitParticles extends Module {
    private final ModeSetting type = add(new ModeSetting("Type", "Colored dust", "Crit", "Enchant hit"));
    private final ColorSetting color = add(new ColorSetting("Dust color", 0xFF78CDFF));
    private final NumberSetting amount = add(new NumberSetting("Amount", 16, 4, 60, 1));

    public HitParticles() { super("Hit Particles", Category.PARTICLES, true); }

    @Override public void onAttack(MinecraftClient client, Entity target) {
        ParticleEffect effect = switch (type.get()) {
            case "Crit" -> ParticleTypes.CRIT;
            case "Enchant hit" -> ParticleTypes.ENCHANTED_HIT;
            default -> new DustParticleEffect(color.get() & 0xFFFFFF, 1f);
        };
        var rnd = client.player.getRandom();
        for (int i = 0; i < amount.getInt(); i++) {
            client.world.addParticle(effect, target.getParticleX(0.8), target.getRandomBodyY(), target.getParticleZ(0.8),
                    rnd.nextDouble() - 0.5, rnd.nextDouble() - 0.5, rnd.nextDouble() - 0.5);
        }
    }
}
