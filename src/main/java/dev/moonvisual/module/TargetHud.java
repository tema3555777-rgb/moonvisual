package dev.moonvisual.module;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.gui.Anim;
import dev.moonvisual.gui.Draw;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Targets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class TargetHud extends Module {
    public static final int WIDTH = 132, HEIGHT = 42;
    private final ModeSetting style = add(new ModeSetting("Style", "Moon", "Minimal", "Neon"));
    private final BooleanSetting playersOnly = add(new BooleanSetting("Players only", false));
    private final NumberSetting size = add(new NumberSetting("Scale", 1, 0.7, 1.8, 0.1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 90, 20, 100, 5));
    private final ColorSetting color = add(new ColorSetting("Health color", 0xFF8C6CFF));
    private final ColorSetting background = add(new ColorSetting("Background", 0xD0101018));
    private final NumberSetting x = add(new NumberSetting("Position X %", 60, 0, 100, 0.5));
    private final NumberSetting y = add(new NumberSetting("Position Y %", 58, 0, 100, 0.5));

    private final Anim fade = new Anim(0), health = new Anim(0);
    private LivingEntity shown;
    private long last = System.nanoTime();

    public TargetHud() { super("Target HUD", Category.HUD, true); }

    public int left(int screenWidth) { return (int) ((screenWidth - WIDTH * size.get()) * x.get() / 100); }
    public int top(int screenHeight) { return (int) ((screenHeight - HEIGHT * size.get()) * y.get() / 100); }
    public double scale() { return size.get(); }
    public void moveTo(double left, double top, int screenWidth, int screenHeight) {
        x.set(left * 100 / Math.max(1, screenWidth - WIDTH * size.get()));
        y.set(top * 100 / Math.max(1, screenHeight - HEIGHT * size.get()));
    }

    @Override public void onHud(DrawContext ctx, MinecraftClient client) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        LivingEntity target = Targets.get();
        if (target != null && playersOnly.get() && !(target instanceof PlayerEntity)) target = null;
        if (target != null) {
            if (target != shown) health.set(target.getHealth() / target.getMaxHealth());
            shown = target;
        }
        float alpha = fade.update(target == null ? 0 : 1, dt);
        if (shown == null) return;
        if (target == null && alpha < 0.03f) { shown = null; return; }
        draw(ctx, client, shown, alpha, dt);
    }

    /** Also used by the drag editor to show a preview. */
    public void draw(DrawContext ctx, MinecraftClient client, LivingEntity entity, float appear, float dt) {
        float a = appear * (float) (opacity.get() / 100);
        float hp = Math.max(0, Math.min(1, entity.getHealth() / entity.getMaxHealth()));
        float bar = health.update(hp, dt);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(left(ctx.getScaledWindowWidth()), top(ctx.getScaledWindowHeight()) + (1 - appear) * 6, 0);
        ctx.getMatrices().scale((float) scale(), (float) scale(), 1);

        if (style.is("Neon")) Draw.rect(ctx, -1, -1, WIDTH + 2, HEIGHT + 2, 8, Draw.fade(color.get(), a));
        if (!style.is("Minimal")) Draw.rect(ctx, 0, 0, WIDTH, HEIGHT, 7, Draw.fade(background.get(), a));

        String name = entity.getName().getString();
        if (entity instanceof AbstractClientPlayerEntity player) {
            PlayerSkinDrawer.draw(ctx, player.getSkinTextures(), 6, 6, 30, Draw.fade(0xFFFFFFFF, a));
        } else {
            Draw.rect(ctx, 6, 6, 30, 30, 5, Draw.fade(0xFF2A2740, a));
            String letter = name.isEmpty() ? "?" : name.substring(0, 1);
            Draw.text(ctx, letter, 21 - Draw.width(letter) / 2, 17, Draw.fade(0xFFFFFFFF, a));
        }
        String cut = name;
        while (cut.length() > 1 && Draw.width(cut) > WIDTH - 48) cut = cut.substring(0, cut.length() - 1);
        Draw.text(ctx, cut, 42, 6, Draw.fade(0xFFFFFFFF, a));
        String info = String.format("%.1f %s  %.1f %s", entity.getHealth() + entity.getAbsorptionAmount(), tr("HP"),
                client.player.distanceTo(entity), tr("m"));
        Draw.text(ctx, info, 42, 18, Draw.fade(0xFFC8C4E0, a));
        int barWidth = WIDTH - 48;
        Draw.rect(ctx, 42, 31, barWidth, 5, 2, Draw.fade(0xFF3A3752, a));
        if (bar > 0.01f) Draw.rect(ctx, 42, 31, Math.max(4, (int) (barWidth * bar)), 5, 2, Draw.fade(color.get(), a));
        ctx.getMatrices().pop();
    }

    @Override public void onWorldChange(MinecraftClient client) { shown = null; fade.set(0); }
    @Override public void onDisable(MinecraftClient client) { onWorldChange(client); }
}
