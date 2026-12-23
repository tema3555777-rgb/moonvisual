package dev.moonvisual.module;

import dev.moonvisual.setting.*;

/** Hides rain and thunder on the client (see WeatherMixin). */
public final class ClearWeather extends Module {
    private final ModeSetting mode = add(new ModeSetting("Weather", "Clear", "Always rain"));
    private final NumberSetting strength = add(new NumberSetting("Rain strength", 1, 0.1, 1, 0.1));
    public ClearWeather() { super("Weather", Category.WORLD, true); }
    public float rain() { return mode.is("Clear") ? 0f : (float) strength.get(); }
}
