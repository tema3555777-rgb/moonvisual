package dev.moonvisual.module;

import dev.moonvisual.render.Shape;
import java.util.List;

public final class ModuleManager {
    public final TimeChanger time = new TimeChanger();
    public final ClearWeather weather = new ClearWeather();
    public final Crosshair crosshair = new Crosshair();
    public final FullBright fullBright = new FullBright();
    public final List<Module> all = List.of(
            new ScreenTint(), new Watermark(), new FpsDisplay(), new Coordinates(), new Keystrokes(),
            crosshair, new Trail(), new HitParticles(), time, weather,
            fullBright, new TargetHud(), new TargetEsp(), new ChineseHat(), new Wings(), new PotionHud(), new Gps(), new HitSounds(), new MainMenu(),
            new Hitboxes(), new Aura(), new JumpRings(),
            new HeadAccessory("Halo", HeadAccessory.Kind.HALO, 0xFFFFE9A0),
            new HeadAccessory("Horns", HeadAccessory.Kind.HORNS, 0xFFB01830),
            new HeadAccessory("Crown", HeadAccessory.Kind.CROWN, 0xFFFFC93C),
            new AmbientParticles("Neon Stars", Shape.STAR, 0xFFB9A0FF, true),
            new AmbientParticles("Neon Snowflakes", Shape.SNOWFLAKE, 0xFF6FF0FF, true),
            new AmbientParticles("White Snow", Shape.DOT, 0xFFFFFFFF, false),
            new AmbientParticles("Pink Particles", Shape.DOT, 0xFFFF7AC8, true),
            new AmbientParticles("Blue Particles", Shape.DOT, 0xFF5AA8FF, true),
            new AmbientParticles("Hearts", Shape.HEART, 0xFFFF5C8A, false),
            new AmbientParticles("Sparkles", Shape.SPARKLE, 0xFFFFF0B0, true),
            new AmbientParticles("Moon Particles", Shape.MOON, 0xFFE4DAFF, true),
            new Palette(), new InterfaceSettings());
}
