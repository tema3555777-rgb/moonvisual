package dev.moonvisual.setting;

/** ARGB color edited as hue, saturation, brightness and alpha. */
public final class ColorSetting extends Setting {
    private final int def;
    private final float[] hsba = new float[4];
    public ColorSetting(String name, int argb) { super(name); this.def = argb; set(argb); }

    public void set(int argb) {
        float r = ((argb >> 16) & 255) / 255f, g = ((argb >> 8) & 255) / 255f, b = (argb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), d = max - Math.min(r, Math.min(g, b));
        float h = 0;
        if (d > 0) {
            if (max == r) h = ((g - b) / d + 6) % 6;
            else if (max == g) h = (b - r) / d + 2;
            else h = (r - g) / d + 4;
        }
        hsba[0] = h / 6; hsba[1] = max == 0 ? 0 : d / max; hsba[2] = max; hsba[3] = (argb >>> 24) / 255f;
    }
    public float part(int i) { return hsba[i]; }
    public void setPart(int i, float v) { hsba[i] = Math.max(0, Math.min(1, v)); }
    public int get() {
        float h = (hsba[0] % 1) * 6, s = hsba[1], v = hsba[2];
        return (Math.round(hsba[3] * 255) << 24) | (channel(5, h, s, v) << 16) | (channel(3, h, s, v) << 8) | channel(1, h, s, v);
    }
    private static int channel(int n, float h, float s, float v) {
        float k = (n + h) % 6;
        return Math.round((v - v * s * Math.max(0, Math.min(1, Math.min(k, 4 - k)))) * 255);
    }
    @Override public String write() { return String.format("#%08X", get()); }
    @Override public void read(String t) {
        if (t != null && t.matches("#[0-9A-Fa-f]{8}")) set((int) Long.parseLong(t.substring(1), 16));
    }
    @Override public void reset() { set(def); }
}
