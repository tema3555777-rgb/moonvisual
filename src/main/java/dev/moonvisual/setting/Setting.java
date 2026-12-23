package dev.moonvisual.setting;

/** A named value that can be saved as text and reset to its default. */
public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }
    public abstract String write();
    /** Ignores broken input so a damaged config never crashes the game. */
    public abstract void read(String text);
    public abstract void reset();
}
