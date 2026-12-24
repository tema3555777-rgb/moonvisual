package dev.moonvisual.module;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.gui.Anim;
import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.effect.StatusEffectInstance;

/** Active effects with icon, level and remaining time. */
public final class PotionHud extends Module {
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private final NumberSetting x = add(new NumberSetting("Position X %", 1, 0, 100, 0.5));
    private final NumberSetting y = add(new NumberSetting("Position Y %", 35, 0, 100, 0.5));
    private final NumberSetting size = add(new NumberSetting("Scale", 1, 0.7, 2, 0.1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 90, 20, 100, 5));
    private final ColorSetting text = add(new ColorSetting("Text color", 0xFFFFFFFF));
    private final ColorSetting background = add(new ColorSetting("Background", 0xC0101018));
    private final Map<String, Anim> appear = new HashMap<>();
    private long last = System.nanoTime();

    public PotionHud() { super("Potion Effects", Category.HUD, true); }

    private static String id(StatusEffectInstance effect) {
        return effect.getEffectType().getKey().map(k -> k.getValue().getPath()).orElse("effect");
    }
    /** "fire_resistance" becomes "Fire resistance", which is also the translation key. */
    private static String title(String id) {
        String s = id.replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        var effects = client.player.getStatusEffects();
        Set<String> present = new HashSet<>();
        float s = (float) size.get();
        int width = 150, row = 0;
        float left = (float) ((ctx.getScaledWindowWidth() - width * s) * x.get() / 100);
        float top = (float) ((ctx.getScaledWindowHeight() - Math.max(1, effects.size()) * 23 * s) * y.get() / 100);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(left, top, 0);
        ctx.getMatrices().scale(s, s, 1);
        for (StatusEffectInstance effect : effects) {
            String id = id(effect);
            present.add(id);
            float a = appear.computeIfAbsent(id, k -> new Anim(0)).update(1, dt);
            float alpha = a * (float) (opacity.get() / 100);
            int px = Math.round((a - 1) * 20), py = row++ * 23;
            Draw.rect(ctx, px, py, width, 21, 6, Draw.fade(background.get(), alpha));
            var sprite = client.getStatusEffectSpriteManager().getSprite(effect.getEffectType());
            ctx.drawSpriteStretched(RenderLayer::getGuiTextured, sprite, px + 3, py + 2, 17, 17,
                    Draw.fade(0xFFFFFFFF, alpha));
            int level = effect.getAmplifier();
            String name = tr(title(id)) + (level > 0 && level < ROMAN.length ? " " + ROMAN[level] : "");
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "∞" : String.format("%02d:%02d", seconds / 60, seconds % 60);
            Draw.text(ctx, name, px + 24, py + 6, Draw.fade(text.get(), alpha));
            Draw.text(ctx, time, px + width - Draw.width(time) - 5, py + 6, Draw.fade(0xFFC8C4E0, alpha));
        }
        ctx.getMatrices().pop();
        appear.keySet().retainAll(present);
    }

    @Override public void onDisable(MinecraftClient client) { appear.clear(); }
    @Override public void onWorldChange(MinecraftClient client) { appear.clear(); }
}
