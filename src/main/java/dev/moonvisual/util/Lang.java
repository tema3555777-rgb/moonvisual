package dev.moonvisual.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.moonvisual.module.InterfaceSettings;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.LoggerFactory;

/**
 * Menu translation, independent of the game language. The English text is the key, so configs stay
 * the same in every language. A new language needs a JSON file and an entry in InterfaceSettings.
 */
public final class Lang {
    private static final Map<String, Map<String, String>> CACHE = new HashMap<>();
    private Lang() { }

    public static String tr(String english) {
        String code = switch (InterfaceSettings.LANGUAGE.get()) {
            case "Русский" -> "ru";
            case "Українська" -> "uk";
            default -> null;
        };
        return code == null ? english : CACHE.computeIfAbsent(code, Lang::load).getOrDefault(english, english);
    }
    private static Map<String, String> load(String code) {
        Map<String, String> map = new HashMap<>();
        String path = "/assets/moonvisual/menu_lang/" + code + ".json";
        try (InputStream in = Lang.class.getResourceAsStream(path)) {
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            json.entrySet().forEach(e -> map.put(e.getKey(), e.getValue().getAsString()));
        } catch (Exception e) {
            LoggerFactory.getLogger("moonvisual").warn("Cannot load language {}", code, e);
        }
        return map;
    }
}
