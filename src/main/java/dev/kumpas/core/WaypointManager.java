package dev.kumpas.core;

import dev.kumpas.util.Draw;
import dev.kumpas.util.WorldInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class WaypointManager {
    /** Koordinatlar Overworld bloğu cinsindendir. */
    public record Waypoint(String world, String name, int x, int z) {}

    public static List<Waypoint> current(Minecraft mc) {
        String key = WorldInfo.key(mc);
        return ConfigManager.data.waypoints.stream().filter(w -> w.world().equals(key)).toList();
    }

    public static void add(Minecraft mc, String name, int x, int z) {
        ConfigManager.data.waypoints.add(new Waypoint(WorldInfo.key(mc), name, x, z));
        ConfigManager.save();
    }

    public static void remove(Waypoint w) {
        ConfigManager.data.waypoints.remove(w);
        ConfigManager.save();
    }

    public static void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (!ModuleManager.isEnabled("waypoints") || mc.level.dimension() == Level.END) return;
        double scale = mc.level.dimension() == Level.NETHER ? 0.125 : 1.0;
        Vec3 eye = mc.player.getEyePosition();
        float yaw = mc.player.getYRot() * Mth.DEG_TO_RAD;
        float pitch = mc.player.getXRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(forward);
        int width = g.guiWidth();
        int height = g.guiHeight();
        double focal = (height / 2.0) / Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);

        for (Waypoint w : current(mc)) {
            Vec3 d = new Vec3(w.x() * scale + 0.5 - eye.x, 0, w.z() * scale + 0.5 - eye.z);
            int distance = (int) Math.sqrt(d.x * d.x + d.z * d.z);
            double depth = d.dot(forward);
            double sx = width / 2.0 + d.dot(right) / Math.max(depth, 0.1) * focal;
            double sy = height / 2.0 - d.dot(up) / Math.max(depth, 0.1) * focal;
            if (depth <= 0.1) {
                sx = d.dot(right) >= 0 ? width : 0;
                sy = height / 2.0;
            }
            String label = w.name() + "  " + distance + "m";
            int half = mc.font.width(label) / 2 + 4;
            int x = Mth.clamp((int) sx, half, Math.max(half, width - half));
            int y = Mth.clamp((int) sy, 16, height - 48);
            g.fill(x - 2, y - 2, x + 2, y + 2, Draw.ORANGE);
            g.fill(x - half, y + 4, x + half, y + 16, 0xB0151515);
            g.centeredText(mc.font, label, x, y + 6, Draw.WHITE);
        }
    }
}
