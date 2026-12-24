package dev.moonvisual.gui;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.MoonVisualClient;
import dev.moonvisual.module.InterfaceSettings;
import dev.moonvisual.module.MainMenu;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

/** Night forest under a full moon, drawn entirely in code. */
public final class MoonTitleScreen extends Screen {
    private static final String[] BUTTONS = {"Singleplayer", "Multiplayer", "Settings", "Mods", "Quit Game"};
    private final float[] hover = new float[BUTTONS.length];
    private long last = System.nanoTime();

    public MoonTitleScreen() { super(Text.literal("Moon Visual")); }

    @Override public boolean shouldCloseOnEsc() { return false; }

    private int buttonY(int i) { return height / 2 - 30 + i * 24; }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        double time = MainMenu.ANIMATIONS.get() ? (System.currentTimeMillis() % 1_000_000) / 1000.0 : 0;
        float glow = (float) (MainMenu.GLOW.get() / 100);

        ctx.fillGradient(0, 0, width, height, 0xFF02030A, 0xFF141A33);
        Random rnd = new Random(7);
        for (int i = 0; i < 140; i++) {
            int x = rnd.nextInt(width), y = rnd.nextInt(height * 2 / 3 + 1);
            int a = (int) (110 + 100 * Math.sin(time * 1.5 + i));
            ctx.fill(x, y, x + 1, y + 1, (Math.max(20, a) << 24) | 0xFFFFFF);
        }
        moon(ctx, width * 4 / 5, height / 4, Math.max(18, height / 8), glow);
        forest(ctx, height * 68 / 100, 34, 0xFF121A2E, 11);
        fog(ctx, height * 66 / 100, time);
        forest(ctx, height * 80 / 100, 46, 0xFF0A1020, 23);
        fog(ctx, height * 80 / 100, -time);
        forest(ctx, height * 96 / 100, 62, 0xFF03060D, 37);

        logo(ctx, time, glow);
        for (int i = 0; i < BUTTONS.length; i++) {
            int w = 150, x = width / 2 - w / 2, y = buttonY(i);
            boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 20;
            hover[i] += ((over ? 1 : 0) - hover[i]) * Math.min(1, MainMenu.ANIMATIONS.get() ? dt * 12 : 1);
            int grow = Math.round(hover[i] * 4);
            for (int g = 3; g >= 1; g--) {
                int a = (int) (glow * hover[i] * 40 / g);
                if (a > 0) Draw.rect(ctx, x - grow - g * 2, y - g * 2, w + (grow + g * 2) * 2, 20 + g * 4, 8,
                        (a << 24) | 0xFFFFFF);
            }
            Draw.rect(ctx, x - grow, y, w + grow * 2, 20, 6, Draw.mix(0xB00C1020, 0xF0F4F2FF, hover[i]));
            String label = tr(BUTTONS[i]);
            Draw.text(ctx, label, width / 2 - Draw.width(label) / 2, y + 6,
                    Draw.mix(0xFFF0EEFF, 0xFF14122A, hover[i]));
        }
        String language = InterfaceSettings.LANGUAGE.get();
        Draw.text(ctx, language, width - Draw.width(language) - 8, height - 14, 0xFFC8C4E0);
    }

    private void moon(DrawContext ctx, int cx, int cy, int r, float glow) {
        for (int g = 6; g >= 1; g--) disc(ctx, cx, cy, r + g * r / 7, ((int) (glow * 14) << 24) | 0xC8D4FF);
        disc(ctx, cx, cy, r, 0xFFE9ECF6);
        disc(ctx, cx - r / 3, cy - r / 4, r / 5, 0xFFCDD2E2);
        disc(ctx, cx + r / 4, cy + r / 3, r / 4, 0xFFD2D7E6);
        disc(ctx, cx + r / 3, cy - r / 3, r / 8, 0xFFC6CBDD);
        disc(ctx, cx - r / 4, cy + r / 3, r / 9, 0xFFC9CEDF);
    }
    private static void disc(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int y = -r; y <= r; y++) {
            int half = (int) Math.sqrt(r * r - y * y);
            ctx.fill(cx - half, cy + y, cx + half, cy + y + 1, color);
        }
    }
    private void forest(DrawContext ctx, int ground, int tall, int color, long seed) {
        Random rnd = new Random(seed);
        int size = Math.max(tall / 2, tall * height / 300);
        for (int x = -10; x < width + 20; x += size / 4 + rnd.nextInt(6)) {
            int h = size / 2 + rnd.nextInt(size / 2 + 1);
            for (int y = 0; y < h; y += 2) {
                int half = y * size / (h * 4) + (y % 8) / 2;
                ctx.fill(x - half, ground - h + y, x + half + 1, ground - h + y + 2, color);
            }
        }
        ctx.fill(0, ground, width, height, color);
    }
    private void fog(DrawContext ctx, int y, double time) {
        int a = (int) (26 + 10 * Math.sin(time * 0.6));
        int color = (a << 24) | 0x9AA8D8;
        ctx.fillGradient(0, y - 22, width, y, 0x009AA8D8, color);
        ctx.fillGradient(0, y, width, y + 18, color, 0x009AA8D8);
    }
    private void logo(DrawContext ctx, double time, float glow) {
        String title = "MOON VISUAL";
        float scale = 2.6f + 0.05f * (float) Math.sin(time * 2);
        int w = Draw.width(title);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f - 62, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        int a = (int) (glow * (60 + 30 * Math.sin(time * 2)));
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
            if ((dx | dy) != 0 && a >= 8) Draw.text(ctx, title, -w / 2 + dx, dy, (a << 24) | 0xB49CFF);
        }
        Draw.text(ctx, title, -w / 2, 0, 0xFFFFFFFF);
        ctx.getMatrices().pop();
        Draw.logo(ctx, width / 2 - 16, height / 2 - 100, 32, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        if (mouseY >= height - 18 && mouseX >= width - 80) {
            var options = InterfaceSettings.LANGUAGE.options;
            InterfaceSettings.LANGUAGE.read(options.get((options.indexOf(InterfaceSettings.LANGUAGE.get()) + 1) % options.size()));
            MoonVisualClient.config.save();
            return true;
        }
        for (int i = 0; i < BUTTONS.length; i++) {
            int x = width / 2 - 75, y = buttonY(i);
            if (mouseX < x || mouseX >= x + 150 || mouseY < y || mouseY >= y + 20) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                case 3 -> client.setScreen(new ModListScreen(this));
                default -> client.scheduleStop();
            }
            return true;
        }
        return false;
    }
}
