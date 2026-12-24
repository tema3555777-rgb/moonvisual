package dev.moonvisual.util;

import dev.moonvisual.MoonVisualClient;
import dev.moonvisual.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class Binds {
    private Binds() { }

    public static String name(int key) {
        if (key >= 'A' && key <= 'Z' || key >= '0' && key <= '9') return String.valueOf((char) key);
        String special = switch (key) {
            case 32 -> "Space";
            case 258 -> "Tab";
            case 257 -> "Enter";
            case 340 -> "Left Shift";
            case 344 -> "Right Shift";
            case 341 -> "Left Ctrl";
            case 345 -> "Right Ctrl";
            case 342 -> "Left Alt";
            case 346 -> "Right Alt";
            case 280 -> "Caps Lock";
            case 260 -> "Insert";
            case 268 -> "Home";
            case 269 -> "End";
            case 266 -> "Page Up";
            case 267 -> "Page Down";
            case 265 -> "Up";
            case 264 -> "Down";
            case 263 -> "Left arrow";
            case 262 -> "Right arrow";
            default -> null;
        };
        return special != null ? Lang.tr(special) : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }
    /** Returns null when the key is free, otherwise what already uses it. */
    public static String conflict(MinecraftClient client, Module owner, int key, int scan) {
        for (KeyBinding binding : client.options.allKeys) {
            if (binding.matchesKey(key, scan)) return title(binding);
        }
        for (Module m : MoonVisualClient.MODULES.all) {
            if (m != owner && m.key == key) return m.name;
        }
        return null;
    }
    private static String title(KeyBinding binding) {
        return net.minecraft.text.Text.translatable(binding.getTranslationKey()).getString();
    }
}
