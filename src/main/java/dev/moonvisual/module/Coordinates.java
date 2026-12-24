package dev.moonvisual.module;

import static dev.moonvisual.util.Lang.tr;

import net.minecraft.client.MinecraftClient;

public final class Coordinates extends HudModule {
    public Coordinates() { super("Coordinates", 1, 20); }
    @Override protected String text(MinecraftClient client) {
        var p = client.player;
        return tr("XYZ") + " " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()
                + "  " + tr(p.getHorizontalFacing().asString());
    }
}
