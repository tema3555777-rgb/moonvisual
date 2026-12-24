package dev.moonvisual.module;

import dev.moonvisual.setting.*;

/** Settings of the custom title screen. */
public final class MainMenu extends Module {
    public static final BooleanSetting CUSTOM = new BooleanSetting("Custom main menu", true);
    public static final BooleanSetting ANIMATIONS = new BooleanSetting("Animations", true);
    public static final NumberSetting GLOW = new NumberSetting("Glow %", 70, 0, 100, 5);

    public MainMenu() {
        super("Main Menu", Category.SETTINGS, false);
        add(CUSTOM); add(ANIMATIONS); add(GLOW);
    }
}
