package dev.kumpas.util;

import com.google.gson.Gson;
import dev.kumpas.Kumpas;
import dev.kumpas.core.ConfigManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** "auto": Minecraft'ın çeviri sistemi. Aksi halde jar içindeki seçilen dil dosyası. */
public final class Lang {
    private static final Map<String, Map<?, ?>> CACHE = new HashMap<>();

    public static MutableComponent text(String key, Object... args) {
        String code = ConfigManager.data.language;
        if (!"auto".equals(code)) {
            Object value = CACHE.computeIfAbsent(code, Lang::load).get(key);
            if (value != null) return Component.literal(String.format(value.toString(), args));
        }
        return Component.translatable(key, args);
    }

    public static String get(String key, Object... args) {
        return text(key, args).getString();
    }

    private static Map<?, ?> load(String code) {
        String path = "/assets/kumpas-client/lang/" + code + ".json";
        try (InputStream in = Lang.class.getResourceAsStream(path)) {
            if (in == null) return Map.of();
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return new Gson().fromJson(reader, Map.class);
            }
        } catch (Exception e) {
            Kumpas.LOG.error("Language file could not be read: {}", path, e);
            return Map.of();
        }
    }
}
