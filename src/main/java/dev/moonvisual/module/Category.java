package dev.moonvisual.module;

public enum Category {
    HUD("HUD"), VISUALS("Visuals"), PARTICLES("Particles"), TRAILS("Trails"), PETS("Animals"), WORLD("World"), WINGS("Cosmetics"), KEYBINDS("Keybinds"),
    COLORS("Colors"), SETTINGS("Settings"), PROFILES("Profiles");
    public final String title;
    Category(String title) { this.title = title; }
}
