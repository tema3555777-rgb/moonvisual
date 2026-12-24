package dev.moonvisual.module;

import dev.moonvisual.setting.*;

public final class InterfaceSettings extends Module {
    public static final ModeSetting THEME = new ModeSetting("Theme", "Dark", "Light");
    public static final NumberSetting SPEED = new NumberSetting("Animation speed", 1, 0.5, 3, 0.1);
    public static final BooleanSetting FONT = new BooleanSetting("Smooth font", true);
    public static final ModeSetting LANGUAGE = new ModeSetting("Language", "English", "Русский", "Українська");
    public InterfaceSettings() {
        super("Interface", Category.SETTINGS, false);
        add(LANGUAGE); add(THEME); add(SPEED); add(FONT);
    }
}
