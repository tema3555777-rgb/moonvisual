package dev.moonvisual.module;

import static dev.moonvisual.util.Lang.tr;

import net.minecraft.client.MinecraftClient;

public final class FpsDisplay extends HudModule {
    public FpsDisplay() { super("FPS", 1, 12); }
    @Override protected String text(MinecraftClient client) { return client.getCurrentFps() + " " + tr("FPS"); }
}
