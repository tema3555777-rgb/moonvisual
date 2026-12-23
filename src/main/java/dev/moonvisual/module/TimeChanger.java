package dev.moonvisual.module;

import dev.moonvisual.setting.*;

/** Client-side only: the server time is untouched (see TimeMixin). */
public final class TimeChanger extends Module {
    private final ModeSetting preset = add(new ModeSetting("Time", "Night", "Day", "Sunset", "Custom"));
    private final NumberSetting custom = add(new NumberSetting("Custom ticks", 6000, 0, 23900, 100));
    public TimeChanger() { super("Time Changer", Category.WORLD, true); }
    public long time() {
        return switch (preset.get()) {
            case "Day" -> 6000L;
            case "Sunset" -> 12600L;
            case "Night" -> 18000L;
            default -> (long) custom.get();
        };
    }
}
