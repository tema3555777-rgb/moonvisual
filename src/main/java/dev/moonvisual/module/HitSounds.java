package dev.moonvisual.module;

import dev.moonvisual.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class HitSounds extends Module {
    private static final String[] NAMES = {"Bell", "Classic hit", "Critical", "Mouse click", "Electric", "Metal", "Space", "None"};
    private static final String[] FILES = {"bell", "classic", "critical", "mouse", "electric", "metal", "space"};
    private final ModeSetting normal = add(new ModeSetting("Normal hit sound", NAMES));
    private final ModeSetting critical = add(new ModeSetting("Critical hit sound", "Critical", "Bell", "Classic hit",
            "Mouse click", "Electric", "Metal", "Space", "None"));
    private final NumberSetting volume = add(new NumberSetting("Volume %", 80, 0, 100, 5));
    private long last;

    public HitSounds() { super("Hit Sounds", Category.SETTINGS, true); }

    public void preview(MinecraftClient client, boolean crit) { play(client, (crit ? critical : normal).get()); }

    @Override public void onAttack(MinecraftClient client, Entity target) {
        long now = System.currentTimeMillis();
        if (!(target instanceof LivingEntity) || now - last < 150) return;
        last = now;
        var p = client.player;
        // The vanilla conditions for a critical hit, checked on the client.
        boolean crit = p.getAttackCooldownProgress(0.5f) > 0.9f && p.fallDistance > 0 && !p.isOnGround()
                && !p.isClimbing() && !p.isTouchingWater() && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle() && !p.isSprinting();
        play(client, (crit ? critical : normal).get());
    }

    private void play(MinecraftClient client, String name) {
        for (int i = 0; i < FILES.length; i++) {
            if (NAMES[i].equals(name)) {
                var event = SoundEvent.of(Identifier.of("moonvisual", "hit." + FILES[i]));
                client.getSoundManager().play(PositionedSoundInstance.master(event, 1f, (float) (volume.get() / 100)));
            }
        }
    }
}
