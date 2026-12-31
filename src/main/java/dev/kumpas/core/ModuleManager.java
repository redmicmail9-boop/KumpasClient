package dev.kumpas.core;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kumpas.module.*;
import dev.kumpas.module.Module;
import net.minecraft.client.Minecraft;

import java.util.*;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Set<String> HELD = new HashSet<>();

    public static void init() {
        // Sıra, menüdeki sıradır.
        MODULES.addAll(List.of(
                new SeedMapModule(), new WaypointsModule(), new CoordinatesHud(), new ChunkBorders(),
                new LightOverlay(), new ShortFreecam(),
                new CaveOreHighlight(), new Trajectories(), new NearbyRadar(), new TargetHud(), new ItemGlow(),
                new ChestHighlight(), new Fullbright(), new Zoom(), new CleanView(),
                new AutoSwap(), new ToolSaver(), new LegitAutoFish(), new SmartAutoEat(), new SafeNoFall(),
                new AutoSprint(),
                new CreeperAlert(), new ArmorStatus(), new PingHud()));
    }

    public static List<Module> all() {
        return MODULES;
    }

    public static boolean isEnabled(String id) {
        return ConfigManager.data.modules.getOrDefault(id, false);
    }

    public static void applySaved(Minecraft mc) {
        for (Module m : MODULES) {
            if (m.enabled()) m.onEnable(mc);
        }
    }

    public static void tick(Minecraft mc) {
        for (Module m : MODULES) {
            int key = ConfigManager.data.keys.getOrDefault(m.id, InputConstants.UNKNOWN.getValue());
            if (key != InputConstants.UNKNOWN.getValue()) {
                boolean down = mc.gui.screen() == null && InputConstants.isKeyDown(key);
                if (m instanceof Zoom && ConfigManager.data.zoomHold) {
                    if (down != m.enabled()) m.setEnabled(mc, down);
                } else if (down && !HELD.contains(m.id)) {
                    m.setEnabled(mc, !m.enabled());
                }
                if (down) HELD.add(m.id); else HELD.remove(m.id);
            }
            if (mc.player != null && mc.level != null && m.enabled()) m.tick(mc);
            m.always(mc);
        }
    }

    /** Oyun ayarlarını eski haline getirir; kayıtlı aç/kapa durumu değişmez. */
    public static void shutdown(Minecraft mc) {
        for (Module m : MODULES) {
            m.shutdown(mc);
        }
    }
}
