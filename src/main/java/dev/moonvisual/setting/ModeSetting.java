package dev.moonvisual.setting;

import java.util.List;

public final class ModeSetting extends Setting {
    public final List<String> options;
    private String value;
    public ModeSetting(String name, String... options) {
        super(name); this.options = List.of(options); this.value = options[0];
    }
    public String get() { return value; }
    public boolean is(String o) { return value.equals(o); }
    @Override public String write() { return value; }
    @Override public void read(String t) { if (t != null && options.contains(t)) value = t; }
    @Override public void reset() { value = options.get(0); }
}
