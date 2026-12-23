package dev.moonvisual.config;

import com.google.gson.*;
import dev.moonvisual.module.Module;
import dev.moonvisual.setting.Setting;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.LoggerFactory;

/** Main config plus named profiles stored as JSON. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final List<Module> modules;
    private final Path main, profiles;

    public ConfigManager(Path configDir, List<Module> modules) {
        this.modules = modules;
        this.main = configDir.resolve("moonvisual/config.json");
        this.profiles = configDir.resolve("moonvisual/profiles");
    }
    public void save() { write(main); }
    public void load() { read(main); }
    public boolean saveProfile(String name) { return !clean(name).isEmpty() && write(file(name)); }
    public boolean loadProfile(String name) { boolean ok = read(file(name)); if (ok) save(); return ok; }
    public void deleteProfile(String name) {
        try { Files.deleteIfExists(file(name)); } catch (IOException e) { log(e); }
    }
    public List<String> profileNames() {
        if (!Files.isDirectory(profiles)) return List.of();
        try (Stream<Path> files = Files.list(profiles)) {
            return files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).sorted().toList();
        } catch (IOException e) { log(e); return List.of(); }
    }
    private static String clean(String name) { return name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim(); }
    private Path file(String name) { return profiles.resolve(clean(name) + ".json"); }

    private boolean write(Path path) {
        JsonObject root = new JsonObject();
        for (Module m : modules) {
            JsonObject o = new JsonObject();
            if (m.enabled != null) o.addProperty(m.enabled.name, m.enabled.write());
            for (Setting s : m.settings) o.addProperty(s.name, s.write());
            if (m.enabled != null) o.addProperty("Bind", m.key);
            root.add(m.name, o);
        }
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
            return true;
        } catch (IOException e) { log(e); return false; }
    }
    private boolean read(Path path) {
        if (!Files.exists(path)) return false;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            for (Module m : modules) {
                m.reset();
                if (!(root.get(m.name) instanceof JsonObject o)) continue;
                if (m.enabled != null) apply(o, m.enabled);
                for (Setting s : m.settings) apply(o, s);
                if (m.enabled != null && o.get("Bind") instanceof JsonPrimitive p && p.isNumber()) m.key = p.getAsInt();
            }
            return true;
        } catch (IOException | RuntimeException e) { log(e); return false; }
    }
    private static void apply(JsonObject o, Setting s) {
        if (o.get(s.name) instanceof JsonPrimitive p) s.read(p.getAsString());
    }
    private static void log(Exception e) { LoggerFactory.getLogger("moonvisual").warn("Config error", e); }
}
