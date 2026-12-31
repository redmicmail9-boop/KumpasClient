package dev.kumpas.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.kumpas.Kumpas;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class ConfigManager {
    public static final class Data {
        public Map<String, Boolean> modules = new HashMap<>();
        public Map<String, Integer> keys = new HashMap<>();
        public Map<String, Long> seeds = new HashMap<>();
        public List<WaypointManager.Waypoint> waypoints = new ArrayList<>();
        public boolean creeperSound = true;
        public boolean creeperText = true;
        public boolean zoomHold = false;
        public double previousGamma = 0.5;
        public double previousTilt = 1.0;
        /** auto, tr_tr veya en_us */
        public String language = "auto";
        public Set<String> collapsed = new HashSet<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Data data = new Data();

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("kumpas-client.json");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(file()), Data.class);
            if (loaded != null) data = loaded;
        } catch (IOException | RuntimeException e) {
            Kumpas.LOG.error("Config okunamadı, yedekleniyor", e);
            try {
                Files.move(file(), file().resolveSibling("kumpas-client.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                Kumpas.LOG.warn("Yedek alınamadı");
            }
        }
    }

    public static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(data));
        } catch (IOException e) {
            Kumpas.LOG.error("Config kaydedilemedi", e);
        }
    }
}
