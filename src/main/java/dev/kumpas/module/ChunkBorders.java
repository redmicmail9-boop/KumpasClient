package dev.kumpas.module;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

public class ChunkBorders extends Module {
    private static final int COLOR = 0xFFFF6B00;

    public ChunkBorders() { super("chunkborders", Category.MAP); }

    @Override
    public void world(Minecraft mc) {
        int x0 = mc.player.chunkPosition().getMinBlockX();
        int z0 = mc.player.chunkPosition().getMinBlockZ();
        int y0 = Math.floorDiv(mc.player.getBlockY(), 4) * 4 - 16;
        int y1 = y0 + 36;
        for (int i = 0; i <= 16; i += 4) {
            line(x0 + i, y0, z0, x0 + i, y1, z0);
            line(x0 + i, y0, z0 + 16, x0 + i, y1, z0 + 16);
            if (i > 0 && i < 16) {
                line(x0, y0, z0 + i, x0, y1, z0 + i);
                line(x0 + 16, y0, z0 + i, x0 + 16, y1, z0 + i);
            }
        }
        for (int y = y0; y <= y1; y += 4) {
            line(x0, y, z0, x0 + 16, y, z0);
            line(x0 + 16, y, z0, x0 + 16, y, z0 + 16);
            line(x0 + 16, y, z0 + 16, x0, y, z0 + 16);
            line(x0, y, z0 + 16, x0, y, z0);
        }
    }

    private static void line(double ax, double ay, double az, double bx, double by, double bz) {
        Gizmos.line(new Vec3(ax, ay, az), new Vec3(bx, by, bz), COLOR);
    }
}
