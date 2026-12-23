package dev.moonvisual.module;

import dev.moonvisual.setting.*;

/** Raises the ambient light used for the lightmap (see LightmapMixin). Does not touch the brightness option. */
public final class FullBright extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Full", "Soft"));
    private final NumberSetting level = add(new NumberSetting("Level %", 100, 10, 100, 5));
    private float current;
    private long last = System.nanoTime();

    public FullBright() { super("Full Bright", Category.VISUALS, true); }

    /** Fades smoothly both when switching on and off. */
    public float apply(float vanilla) {
        long now = System.nanoTime();
        float step = Math.min(0.1f, (now - last) / 1e9f) * 2;
        last = now;
        float target = isEnabled() ? (float) (level.get() / 100) * (mode.is("Soft") ? 0.5f : 1f) : 0f;
        current += Math.max(-step, Math.min(step, target - current));
        return vanilla + (1 - vanilla) * current;
    }
}
