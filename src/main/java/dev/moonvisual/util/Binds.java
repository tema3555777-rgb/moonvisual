package dev.moonvisual.util;

import dev.moonvisual.MoonVisualClient;
import dev.moonvisual.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class Binds {
    private Binds() { }

    public static String name(int key) {
        return key < 0 ? "Bind" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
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
