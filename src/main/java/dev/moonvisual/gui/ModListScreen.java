package dev.moonvisual.gui;

import static dev.moonvisual.util.Lang.tr;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Installed mods; Fabric API submodules are left out. */
public final class ModListScreen extends Screen {
    private final Screen parent;
    private int scroll;

    public ModListScreen(Screen parent) {
        super(Text.literal("Mods"));
        this.parent = parent;
    }
    @Override public void close() { client.setScreen(parent); }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal(tr("Back")), b -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) Math.signum(vertical));
        return true;
    }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        var mods = FabricLoader.getInstance().getAllMods().stream().map(m -> m.getMetadata())
                .filter(m -> !m.getId().startsWith("fabric-"))
                .map(m -> m.getName() + "  " + m.getVersion().getFriendlyString()).sorted().toList();
        Draw.text(ctx, tr("Mods") + ": " + mods.size(), width / 2 - 100, 14, 0xFFFFFFFF);
        int rows = Math.max(1, (height - 70) / 13);
        scroll = Math.max(0, Math.min(scroll, mods.size() - rows));
        for (int i = 0; i < rows && i + scroll < mods.size(); i++) {
            Draw.text(ctx, mods.get(i + scroll), width / 2 - 100, 32 + i * 13, 0xFFD8D4F0);
        }
    }
}
