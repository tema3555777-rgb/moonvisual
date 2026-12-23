package dev.moonvisual.module;

import dev.moonvisual.setting.*;

public final class Palette extends Module {
    private static final ColorSetting ACCENT = new ColorSetting("Accent", 0xFF8C6CFF);
    public Palette() { super("Palette", Category.COLORS, false); add(ACCENT); }
    public static int accent() { return ACCENT.get(); }
}
