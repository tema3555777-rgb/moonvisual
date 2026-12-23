package dev.moonvisual.module;

import java.util.List;

public final class ModuleManager {
    public final TimeChanger time = new TimeChanger();
    public final ClearWeather weather = new ClearWeather();
    public final Crosshair crosshair = new Crosshair();
    public final List<Module> all = List.of(
            new ScreenTint(), new Watermark(), new FpsDisplay(), new Coordinates(), new Keystrokes(),
            crosshair, new Trail(), new HitParticles(), time, weather,
            new Palette(), new InterfaceSettings());
}
