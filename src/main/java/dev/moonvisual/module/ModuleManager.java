package dev.moonvisual.module;

import dev.moonvisual.render.Shape;
import java.util.List;

public final class ModuleManager {
    public final TimeChanger time = new TimeChanger();
    public final ClearWeather weather = new ClearWeather();
    public final Crosshair crosshair = new Crosshair();
    public final FullBright fullBright = new FullBright();
    public final SwordSkins swordSkins = new SwordSkins();
    public final List<Module> all = List.of(
            new ScreenTint(), new Watermark(), new FpsDisplay(), new Coordinates(), new Keystrokes(),
            crosshair, new Trail(), new HitParticles(), time, weather,
            fullBright, new TargetHud(), new TargetEsp(), new ChineseHat(), new Wings(), swordSkins, new GhostEsp(), new KillEffects(), new Pet(),
            new PlayerTrail("Rainbow Trail", PlayerTrail.Kind.RAINBOW, 0xFFFF70C0),
            new PlayerTrail("Moon Trail", PlayerTrail.Kind.MOON, 0xFFE4DAFF),
            new PlayerTrail("Star Trail", PlayerTrail.Kind.STAR, 0xFFFFE070),
            new PlayerTrail("Water Trail", PlayerTrail.Kind.WATER, 0xFF3FA8FF),
            new PlayerTrail("Neon Trail", PlayerTrail.Kind.NEON, 0xFF9B6CFF),
            new PlayerTrail("Particle Trail", PlayerTrail.Kind.PARTICLE, 0xFF70F0FF),
            new PlayerTrail("Simple Trail", PlayerTrail.Kind.SIMPLE, 0xFFB49CFF), new PotionHud(), new Gps(), new HitSounds(), new MainMenu(),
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
