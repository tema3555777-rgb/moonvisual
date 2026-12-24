package dev.moonvisual.gui;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.MoonVisualClient;
import dev.moonvisual.module.*;
import dev.moonvisual.module.Module;
import dev.moonvisual.setting.*;
import dev.moonvisual.util.Binds;
import java.util.*;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Immediate-mode menu: each frame draws the rows and records their click areas. */
public final class MoonScreen extends Screen {
    private static final int W = 380, H = 238, SIDE = 96;

    private interface Action { void run(double mouseX); }
    private record Hit(int x, int y, int w, int h, Action action) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final Map<Object, Anim> anims = new HashMap<>();
    private final Anim open = new Anim(0), page = new Anim(0);
    private Category category = Category.HUD;
    private Module expanded, binding, reveal;
    private String search = "";
    private boolean searching;
    private int jumpTo = -1;
    private Setting openSetting;
    private Action drag;
    private List<String> profiles = List.of();
    private String profileName = "";
    private String status = "";
    private boolean closing, listeningKey;
    private int scroll, contentHeight;
    private long lastFrame = System.nanoTime();
    private float dt, alpha;
    private int mx, my;

    public MoonScreen() { super(Text.literal("Moon Visual")); }

    @Override public boolean shouldPause() { return false; }
    @Override public void close() { closing = true; }
    @Override public void removed() { MoonVisualClient.config.save(); }

    private int px() { return (width - W) / 2; }
    private int py() { return (height - H) / 2 + Math.round((1 - open.get()) * 14); }
    private boolean light() { return InterfaceSettings.THEME.is("Light"); }
    private int ink() { return light() ? 0xFF1B1830 : 0xFFF0EEFF; }
    private int card() { return light() ? 0xFFFFFFFF : 0xFF1C1A2A; }

    private void box(DrawContext c, int x, int y, int w, int h, int r, int color) {
        Draw.rect(c, x, y, w, h, r, Draw.fade(color, alpha));
    }
    private void label(DrawContext c, String s, int x, int y, int color) {
        Draw.text(c, s, x, y, Draw.fade(color, alpha));
    }
    private float hover(Object key, boolean on) {
        return anims.computeIfAbsent(key, k -> new Anim(0)).update(on ? 1 : 0, dt);
    }
    private boolean over(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void button(DrawContext c, Object key, String text, int x, int y, int w, int h, boolean active, Action a) {
        float t = hover(key, over(x, y, w, h));
        int base = active ? Palette.accent() : card();
        box(c, x, y, w, h, 5, Draw.mix(base, Palette.accent(), t * 0.35f));
        label(c, text, x + 7, y + h / 2 - 4, active ? 0xFFFFFFFF : ink());
        hits.add(new Hit(x, y, w, h, a));
    }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        mx = mouseX; my = mouseY;
        alpha = open.update(closing ? 0 : 1, dt);
        if (closing && alpha < 0.04f) { client.setScreen(null); return; }
        hits.clear();

        int x = px(), y = py();
        c.fill(0, 0, width, height, Draw.fade(0x80000008, alpha));
        box(c, x, y, W, H, 8, light() ? 0xF5ECEAF8 : 0xF5100F19);
        Draw.logo(c, x + 8, y + 8, 24, Draw.fade(0xFFFFFFFF, alpha));
        label(c, "MOON VISUAL", x + 35, y + 16, ink());

        int ty = y + 36;

        for (Category cat : Category.values()) {
            button(c, cat, tr(cat.title), x + 8, ty, SIDE - 16, 16, cat == category, m -> {
                search = ""; searching = false; category = cat; binding = null; status = ""; expanded = null; openSetting = null; scroll = 0; page.set(0);
                if (cat == Category.PROFILES) profiles = MoonVisualClient.config.profileNames();
            });
            ty += 18;
        }

        int cx = x + SIDE + Math.round((1 - page.update(1, dt)) * 18), cw = W - SIDE - 8;
        boolean find = over(cx, y + 8, cw, 16);
        box(c, cx, y + 8, cw, 16, 5, searching ? Draw.mix(card(), Palette.accent(), 0.35f) : find ? Draw.mix(card(), Palette.accent(), 0.2f) : card());
        label(c, search.isEmpty() && !searching ? tr("Search") : search + (searching ? "_" : ""), cx + 7, y + 12, ink());
        hits.add(new Hit(cx, y + 8, cw, 16, a -> searching = true));
        int top = y + 28, bottom = y + H - 8;
        c.enableScissor(x + SIDE, top, x + W - 4, bottom);
        int sideHits = hits.size();
        int row = top - scroll;
        if (!search.isBlank()) row = drawSearch(c, cx, row, cw);
        else if (category == Category.PROFILES) row = drawProfiles(c, cx, row, cw);
        else if (category == Category.KEYBINDS) row = drawBinds(c, cx, row, cw);
        else {
            for (Module m : MoonVisualClient.MODULES.all) {
                if (m.category == category) row = drawModule(c, m, cx, row, cw);
            }
            if (category == Category.SETTINGS) row = drawKeyRow(c, cx, row, cw);
        }
        c.disableScissor();
        if (category != Category.KEYBINDS && category != Category.PROFILES && !status.isEmpty()) {
            box(c, x + SIDE, y + H + 3, W - SIDE, 14, 4, card());
            label(c, status, x + SIDE + 5, y + H + 6, ink());
        }
        contentHeight = row + scroll - top;
        scroll = Math.max(0, Math.min(scroll, contentHeight - (bottom - top)));
        // Rows scrolled out of view must not be clickable.
        if (jumpTo >= 0) { scroll = jumpTo; jumpTo = -1; }
        hits.subList(sideHits, hits.size()).removeIf(h -> h.y() + h.h() <= top || h.y() >= bottom);
    }

    private int drawModule(DrawContext c, Module m, int x, int y, int w) {
        boolean opened = expanded == m || m.enabled == null;
        if (reveal == m) { jumpTo = Math.max(0, y + scroll - (py() + 28)); reveal = null; }
        float t = hover(m, over(x, y, w, 24));
        box(c, x, y, w, 24, 6, Draw.mix(card(), Palette.accent(), t * 0.2f));
        label(c, tr(m.name), x + 9, y + 8, ink());
        if (m.enabled != null) {
            bindButton(c, m, x + w - 98, y + 4);
            hits.add(new Hit(x, y, w - 102, 24, a -> { expanded = expanded == m ? null : m; openSetting = null; }));
            toggle(c, m.enabled, x + w - 32, y + 6);
        }
        y += 27;
        if (opened) {
            for (Setting s : m.settings) y = drawSetting(c, s, x + 6, y, w - 12);
            if (m instanceof KillEffects kill) {
                button(c, "killtest", tr("Preview"), x + 6, y, 100, 16, false, a -> kill.preview(client));
            }
            if (m instanceof SwordSkins swords) {
                box(c, x + 6, y, 40, 40, 6, card());
                if (alpha > 0.9f) Draw.image(c, swords.preview(), x + 10, y + 4, 32);
                y += 24;
            }
            if (m instanceof Gps) {
                button(c, "points", tr("Points"), x + 6, y, 100, 16, false,
                        a -> client.setScreen(new WaypointScreen(this)));
            }
            if (m instanceof HitSounds sounds) {
                button(c, "hear", tr("Play normal"), x + 6, y, 96, 16, false, a -> sounds.preview(client, false));
                button(c, "hearCrit", tr("Play critical"), x + 106, y, 100, 16, false, a -> sounds.preview(client, true));
            }
            if (m instanceof TargetHud hud && client.player != null) {
                button(c, "drag", tr("Drag with mouse"), x + 6, y, 100, 16, false,
                        a -> client.setScreen(new HudEditScreen(hud, this)));
            }
            button(c, "reset" + m.name, tr("Reset"), x + w - 56, y, 50, 16, false, a -> m.reset());
            y += 21;
        }
        return y;
    }

    private int drawSearch(DrawContext c, int x, int y, int w) {
        String query = search.trim().toLowerCase(Locale.ROOT);
        int found = 0;
        for (Module m : MoonVisualClient.MODULES.all) {
            // Matches the translated and the English names of the function and its category.
            String text = (tr(m.name) + " " + m.name + " " + tr(m.category.title) + " " + m.category.title)
                    .toLowerCase(Locale.ROOT);
            if (!text.contains(query)) continue;
            found++;
            float t = hover("find" + m.name, over(x, y, w, 20));
            box(c, x, y, w, 20, 5, Draw.mix(card(), Palette.accent(), t * 0.3f));
            label(c, tr(m.name), x + 8, y + 6, ink());
            String where = tr(m.category.title);
            label(c, where, x + w - Draw.width(where) - 8, y + 6, Draw.fade(ink(), 0.6f));
            hits.add(new Hit(x, y, w, 20, a -> {
                category = m.category;
                expanded = m;
                reveal = m;
                openSetting = null;
                search = "";
                searching = false;
                scroll = 0;
            }));
            y += 23;
        }
        if (found == 0) label(c, tr("Nothing found"), x + 8, y + 4, ink());
        return y;
    }

    private void bindButton(DrawContext c, Module m, int x, int y) {
        String text = binding == m ? tr("Press...") : m.key < 0 ? tr("Bind") : Binds.name(m.key);
        while (text.length() > 1 && Draw.width(text) > 48) text = text.substring(0, text.length() - 1);
        button(c, "bind" + m.name, text, x, y, 60, 16, binding == m, a -> {
            binding = m;
            status = tr("Press a key. Delete removes, Esc cancels");
        });
    }

    private int drawBinds(DrawContext c, int x, int y, int w) {
        label(c, status.isEmpty() ? tr("Click a button, then press a key") : status, x + 3, y + 3, ink());
        y += 17;
        for (Module m : MoonVisualClient.MODULES.all) {
            if (m.enabled == null) continue;
            box(c, x, y, w, 20, 5, card());
            label(c, tr(m.name), x + 8, y + 6, ink());
            bindButton(c, m, x + w - 64, y + 2);
            y += 23;
        }
        return y;
    }

    private void toggle(DrawContext c, BooleanSetting s, int x, int y) {
        float t = hover(s, s.get());
        box(c, x, y, 24, 12, 6, Draw.mix(0xFF6B6880, Palette.accent(), t));
        box(c, x + 2 + Math.round(12 * t), y + 2, 8, 8, 4, 0xFFFFFFFF);
        hits.add(new Hit(x - 4, y - 4, 32, 20, a -> s.toggle()));
    }

    private void slider(DrawContext c, String name, String value, double fraction, int x, int y, int w,
                        DoubleConsumer set) {
        label(c, tr(name), x + 3, y + 2, ink());
        label(c, value, x + w - Draw.width(value) - 3, y + 2, ink());
        box(c, x + 3, y + 13, w - 6, 4, 2, 0xFF55526A);
        box(c, x + 3, y + 13, Math.max(4, (int) ((w - 6) * fraction)), 4, 2, Palette.accent());
        hits.add(new Hit(x, y + 9, w, 11, mouse -> {
            Action a = m -> set.accept(Math.max(0, Math.min(1, (m - x - 3) / (w - 6))));
            a.run(mouse);
            drag = a;
        }));
    }

    private int drawSetting(DrawContext c, Setting s, int x, int y, int w) {
        if (s instanceof NumberSetting n) {
            String v = n.step >= 1 ? String.valueOf(n.getInt()) : String.format("%.1f", n.get());
            slider(c, n.name, v, n.fraction(), x, y, w, n::setFraction);
            return y + 22;
        }
        label(c, tr(s.name), x + 3, y + 4, ink());
        if (s instanceof BooleanSetting b) {
            toggle(c, b, x + w - 26, y + 2);
            return y + 18;
        }
        if (s instanceof ModeSetting mode) {
            button(c, s, tr(mode.get()), x + w - 100, y, 100, 16, false,
                    a -> openSetting = openSetting == s ? null : s);
            y += 19;
            if (openSetting == s) {
                for (String option : mode.options) {
                    button(c, s.name + option, tr(option), x + w - 100, y, 100, 15, mode.is(option),
                            a -> { mode.read(option); openSetting = null; status = ""; });
                    y += 16;
                }
            }
            return y;
        }
        ColorSetting color = (ColorSetting) s;
        box(c, x + w - 28, y + 1, 28, 13, 4, color.get());
        hits.add(new Hit(x, y, w, 16, a -> openSetting = openSetting == s ? null : s));
        y += 19;
        if (openSetting == s) {
            String[] parts = {"Hue", "Saturation", "Brightness", "Opacity"};
            for (int i = 0; i < 4; i++) {
                int part = i;
                slider(c, parts[i], Math.round(color.part(i) * 100) + "%", color.part(i), x + 8, y, w - 8,
                        v -> color.setPart(part, (float) v));
                y += 22;
            }
        }
        return y;
    }

    private int drawKeyRow(DrawContext c, int x, int y, int w) {
        String key = listeningKey ? tr("Press a key...") : Binds.name(InputUtil.fromTranslationKey(MoonVisualClient.menuKey.getBoundKeyTranslationKey()).getCode());
        label(c, tr("Menu key"), x + 9, y + 5, ink());
        button(c, "bind", key, x + w - 100, y, 100, 18, listeningKey, a -> listeningKey = true);
        return y + 22;
    }

    private int drawProfiles(DrawContext c, int x, int y, int w) {
        var config = MoonVisualClient.config;
        box(c, x, y, w - 62, 20, 5, card());
        label(c, profileName.isEmpty() ? tr("Type a name...") : profileName + "_", x + 7, y + 6, ink());
        button(c, "save", tr("Save"), x + w - 58, y, 58, 20, false, a -> {
            status = config.saveProfile(profileName) ? tr("Saved") : tr("Enter a valid name");
            profiles = config.profileNames();
        });
        y += 23;
        label(c, status, x + 3, y, ink());
        y += 13;
        for (String name : profiles) {
            box(c, x, y, w, 22, 5, card());
            label(c, name, x + 8, y + 7, ink());
            button(c, "load" + name, tr("Load"), x + w - 98, y + 3, 44, 16, false,
                    a -> status = config.loadProfile(name) ? tr("Loaded") + " " + name : tr("Could not load"));
            button(c, "del" + name, tr("Delete"), x + w - 50, y + 3, 46, 16, false, a -> {
                config.deleteProfile(name);
                profiles = config.profileNames();
                status = tr("Deleted") + " " + name;
            });
            y += 25;
        }
        return y;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (closing || button != 0) return false;
        searching = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            if (hits.get(i).has(x, y)) { hits.get(i).action().run(x); return true; }
        }
        return false;
    }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (drag == null) return false;
        drag.run(x);
        return true;
    }
    @Override public boolean mouseReleased(double x, double y, int button) { drag = null; return true; }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) (vertical * 18));
        return true;
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (binding != null) {
            if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
                binding.key = -1;
                status = tr("Removed");
            } else if (key != GLFW.GLFW_KEY_ESCAPE && key >= 0) {
                String used = Binds.conflict(client, binding, key, scan);
                if (used == null) { binding.key = key; status = tr("Saved"); }
                else status = tr("Key is used by:") + " " + tr(used);
            } else status = "";
            binding = null;
            MoonVisualClient.config.save();
            return true;
        }
        if (searching) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                scroll = 0;
            } else if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
                search = "";
                searching = false;
            }
            return true;
        }
        if (listeningKey) {
            boolean taken = MoonVisualClient.MODULES.all.stream().anyMatch(m -> m.key == key);
            if (key != GLFW.GLFW_KEY_ESCAPE && !taken) {
                MoonVisualClient.menuKey.setBoundKey(InputUtil.fromKeyCode(key, scan));
                net.minecraft.client.option.KeyBinding.updateKeysByCode();
                client.options.write();
            }
            listeningKey = false;
            return true;
        }
        if (category == Category.PROFILES && key == GLFW.GLFW_KEY_BACKSPACE && !profileName.isEmpty()) {
            profileName = profileName.substring(0, profileName.length() - 1);
            return true;
        }
        if (MoonVisualClient.menuKey.matchesKey(key, scan) && category != Category.PROFILES) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }
    @Override public boolean charTyped(char chr, int mods) {
        if (searching) {
            if (search.length() < 24 && (Character.isLetterOrDigit(chr) || " _-’'".indexOf(chr) >= 0)) {
                search += chr;
                scroll = 0;
            }
            return true;
        }
        if (category == Category.PROFILES && profileName.length() < 24
                && (Character.isLetterOrDigit(chr) || " _-".indexOf(chr) >= 0)) {
            profileName += chr;
            return true;
        }
        return false;
    }
}
