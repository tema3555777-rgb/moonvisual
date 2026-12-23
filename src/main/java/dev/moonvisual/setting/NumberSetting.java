package dev.moonvisual.setting;

public final class NumberSetting extends Setting {
    public final double min, max, step;
    private final double def;
    private double value;
    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name); this.def = def; this.min = min; this.max = max; this.step = step; this.value = def;
    }
    public double get() { return value; }
    public int getInt() { return (int) Math.round(value); }
    public void set(double v) {
        if (Double.isFinite(v)) value = Math.max(min, Math.min(max, min + Math.round((v - min) / step) * step));
    }
    public double fraction() { return (value - min) / (max - min); }
    public void setFraction(double f) { set(min + f * (max - min)); }
    @Override public String write() { return Double.toString(value); }
    @Override public void read(String t) { try { set(Double.parseDouble(t)); } catch (NumberFormatException ignored) { } }
    @Override public void reset() { value = def; }
}
