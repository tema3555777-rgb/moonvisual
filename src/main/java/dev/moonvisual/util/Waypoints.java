package dev.moonvisual.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/** GPS points, stored in their own file so profiles do not overwrite them. */
public final class Waypoints {
    public static final class Point {
        public String name, dimension;
        public int x, y, z, color;
        public boolean visible = true;
    }
    private static List<Point> points;
    private Waypoints() { }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("moonvisual/waypoints.json"); }

    public static List<Point> all() {
        if (points == null) {
            points = new ArrayList<>();
            try {
                if (Files.exists(file())) {
                    List<Point> read = new Gson().fromJson(Files.readString(file()),
                            new TypeToken<List<Point>>() { }.getType());
                    if (read != null) points.addAll(read);
                }
            } catch (IOException | RuntimeException e) {
                LoggerFactory.getLogger("moonvisual").warn("Cannot read waypoints", e);
            }
        }
        return points;
    }
    public static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), new Gson().toJson(all()));
        } catch (IOException e) {
            LoggerFactory.getLogger("moonvisual").warn("Cannot save waypoints", e);
        }
    }
}
