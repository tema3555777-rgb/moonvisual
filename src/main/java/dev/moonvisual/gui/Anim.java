package dev.moonvisual.gui;

import dev.moonvisual.module.InterfaceSettings;

/** Frame-rate independent easing toward a target. */
public final class Anim {
    private float value;
    public Anim(float start) { value = start; }
    public float update(float target, float seconds) {
        value += (target - value) * (float) (1 - Math.exp(-14 * InterfaceSettings.SPEED.get() * seconds));
        return value;
    }
    public float get() { return value; }
    public void set(float v) { value = v; }
}
