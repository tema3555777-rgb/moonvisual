package dev.moonvisual.setting;

public final class BooleanSetting extends Setting {
    private final boolean def;
    private boolean value;
    public BooleanSetting(String name, boolean def) { super(name); this.def = def; this.value = def; }
    public boolean get() { return value; }
    public void toggle() { value = !value; }
    @Override public String write() { return Boolean.toString(value); }
    @Override public void read(String t) { if ("true".equals(t) || "false".equals(t)) value = Boolean.parseBoolean(t); }
    @Override public void reset() { value = def; }
}
