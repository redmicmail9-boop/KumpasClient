package dev.kumpas.util;

import dev.kumpas.core.ConfigManager;
import net.minecraft.client.Minecraft;

public final class WorldInfo {
    public static String key(Minecraft mc) {
        if (mc.getSingleplayerServer() != null) {
            return "sp:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        }
        return mc.getCurrentServer() != null ? "mp:" + mc.getCurrentServer().ip : "unknown";
    }

    /** Tek oyunculuda gerçek seed, aksi halde kullanıcının girdiği seed (yoksa null). */
    public static Long seed(Minecraft mc) {
        if (mc.getSingleplayerServer() != null) return mc.getSingleplayerServer().overworld().getSeed();
        return ConfigManager.data.seeds.get(key(mc));
    }
}
