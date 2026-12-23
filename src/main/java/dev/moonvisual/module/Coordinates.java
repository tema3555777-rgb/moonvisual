package dev.moonvisual.module;

import net.minecraft.client.MinecraftClient;

public final class Coordinates extends HudModule {
    public Coordinates() { super("Coordinates", 1, 20); }
    @Override protected String text(MinecraftClient client) {
        var p = client.player;
        return "XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()
                + "  " + p.getHorizontalFacing().asString();
    }
}
