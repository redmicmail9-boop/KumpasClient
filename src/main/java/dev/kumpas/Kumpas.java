package dev.kumpas;

import dev.kumpas.core.ConfigManager;
import dev.kumpas.core.ModuleManager;
import dev.kumpas.core.WaypointManager;
import dev.kumpas.gui.KumpasScreen;
import dev.kumpas.module.Module;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Modun ortak giriş noktası. Fabric olayları buraya bağlanır. */
public final class Kumpas {
    public static final String ID = "kumpas-client";
    public static final String VERSION = "1.0.0";
    public static final Logger LOG = LoggerFactory.getLogger(ID);
    private static boolean started;
    private static boolean worldErrorLogged;

    public static void init() {
        ConfigManager.load();
        ModuleManager.init();
    }

    /** Tick başı: tuş girdileri oyun tarafından işlenmeden önce. */
    public static void preTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        for (Module m : ModuleManager.all()) {
            if (m.enabled()) m.preTick(mc);
        }
    }

    public static void tick(KeyMapping menu) {
        Minecraft mc = Minecraft.getInstance();
        if (!started) {
            started = true;
            ModuleManager.applySaved(mc);
        }
        while (menu.consumeClick()) {
            if (mc.gui.screen() == null) mc.gui.setScreen(new KumpasScreen());
        }
        ModuleManager.tick(mc);
    }

    public static void hud(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        for (Module m : ModuleManager.all()) {
            m.frame(mc);
            if (m.enabled()) m.hud(mc, g);
        }
        WaypointManager.hud(mc, g);
    }

    /** Gizmo toplayıcısı açıkken çağrılmalıdır. */
    public static void world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        try {
            for (Module m : ModuleManager.all()) {
                if (m.enabled()) m.world(mc);
            }
        } catch (IllegalStateException e) {
            if (!worldErrorLogged) LOG.error("World rendering failed", e);
            worldErrorLogged = true;
        }
    }

    /** true: blok kırma engellenmeli. */
    public static boolean attackBlock(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return false;
        boolean cancel = false;
        for (Module m : ModuleManager.all()) {
            if (m.enabled()) cancel |= m.attackBlock(mc, pos);
        }
        return cancel;
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        ModuleManager.shutdown(mc);
        ConfigManager.save();
    }
}
