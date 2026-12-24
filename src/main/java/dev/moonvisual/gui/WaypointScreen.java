package dev.moonvisual.gui;

import static dev.moonvisual.util.Lang.tr;

import dev.moonvisual.util.Waypoints;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class WaypointScreen extends Screen {
    private static final int[] COLORS = {0xFFB49CFF, 0xFFFF5A6A, 0xFF5AA8FF, 0xFF50E080, 0xFFFFD050, 0xFFFFFFFF};
    private static final String[] COLOR_NAMES = {"Violet", "Red", "Blue", "Green", "Yellow", "White"};
    private static final int PER_PAGE = 4;
    private final Screen parent;
    private final String[] values = {"", "", "", ""};
    private final TextFieldWidget[] fields = new TextFieldWidget[4];
    private int color, page;
    private String status = "";

    public WaypointScreen(Screen parent) {
        super(Text.literal("GPS"));
        this.parent = parent;
    }
    @Override public void close() { client.setScreen(parent); }

    @Override protected void init() {
        int left = width / 2 - 150;
        String[] hints = {"Name", "X", "Y", "Z"};
        int[] widths = {120, 56, 56, 56};
        int fx = left;
        for (int i = 0; i < 4; i++) {
            int index = i;
            fields[i] = new TextFieldWidget(textRenderer, fx, 34, widths[i], 18, Text.literal(tr(hints[i])));
            fields[i].setPlaceholder(Text.literal(tr(hints[i])));
            fields[i].setText(values[i]);
            fields[i].setChangedListener(v -> values[index] = v);
            addDrawableChild(fields[i]);
            fx += widths[i] + 4;
        }
        button(tr("Color") + ": " + tr(COLOR_NAMES[color]), left, 56, 120, () -> {
            color = (color + 1) % COLORS.length;
            clearAndInit();
        });
        button(tr("My position"), left + 124, 56, 86, () -> {
            var p = client.player;
            if (p == null) return;
            values[1] = String.valueOf(p.getBlockX());
            values[2] = String.valueOf(p.getBlockY());
            values[3] = String.valueOf(p.getBlockZ());
            clearAndInit();
        });
        button(tr("Add"), left + 214, 56, 86, this::addPoint);

        var points = Waypoints.all();
        page = Math.max(0, Math.min(page, (points.size() - 1) / PER_PAGE));
        for (int i = page * PER_PAGE, row = 0; i < points.size() && row < PER_PAGE; i++, row++) {
            var w = points.get(i);
            int y = 96 + row * 22;
            button(tr(w.visible ? "On" : "Off"), left + 184, y, 54, () -> {
                w.visible = !w.visible;
                Waypoints.save();
                clearAndInit();
            });
            button(tr("Delete"), left + 242, y, 58, () -> {
                points.remove(w);
                Waypoints.save();
                clearAndInit();
            });
        }
        button("<", left, 188, 24, () -> { page--; clearAndInit(); });
        button(">", left + 28, 188, 24, () -> { page++; clearAndInit(); });
        button(tr("Back"), left + 214, 188, 86, this::close);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    private void addPoint() {
        if (client.world == null) {
            status = tr("Join a world first");
            return;
        }
        try {
            var w = new Waypoints.Point();
            w.x = Integer.parseInt(values[1].trim());
            w.y = Integer.parseInt(values[2].trim());
            w.z = Integer.parseInt(values[3].trim());
            w.name = values[0].isBlank() ? tr("Point") + " " + (Waypoints.all().size() + 1) : values[0].trim();
            w.color = COLORS[color];
            w.dimension = client.world.getRegistryKey().getValue().toString();
            Waypoints.all().add(w);
            Waypoints.save();
            values[0] = "";
            status = tr("Saved");
            clearAndInit();
        } catch (NumberFormatException e) {
            status = tr("X, Y and Z must be whole numbers");
        }
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = width / 2 - 150;
        Draw.text(ctx, "GPS", left, 18, 0xFFFFFFFF);
        Draw.text(ctx, status, left, 80, 0xFFB49CFF);
        var points = Waypoints.all();
        for (int i = page * PER_PAGE, row = 0; i < points.size() && row < PER_PAGE; i++, row++) {
            var w = points.get(i);
            Draw.text(ctx, w.name + "  " + w.x + " " + w.y + " " + w.z, left, 101 + row * 22, w.color);
        }
    }
}
