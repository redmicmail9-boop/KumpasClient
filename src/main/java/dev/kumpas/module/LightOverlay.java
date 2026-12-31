package dev.kumpas.module;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class LightOverlay extends Module {
    private static final int RADIUS = 12;
    private List<BlockPos> spots = List.of();
    private int timer;

    public LightOverlay() { super("lightoverlay", Category.MAP); }

    @Override
    public void tick(Minecraft mc) {
        if (++timer % 10 != 0) return;
        List<BlockPos> out = new ArrayList<>();
        BlockPos center = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-RADIUS, -4, -RADIUS), center.offset(RADIUS, 4, RADIUS))) {
            BlockPos below = p.below();
            if (mc.level.getBlockState(p).isAir()
                    && mc.level.getBlockState(below).isFaceSturdy(mc.level, below, Direction.UP)
                    && mc.level.getBrightness(LightLayer.BLOCK, p) == 0) {
                out.add(p.immutable());
            }
        }
        spots = out;
    }

    @Override
    public void onDisable(Minecraft mc) {
        spots = List.of();
    }

    @Override
    public void world(Minecraft mc) {
        for (BlockPos p : spots) {
            double y = p.getY() + 0.02;
            Gizmos.line(new Vec3(p.getX() + 0.25, y, p.getZ() + 0.25), new Vec3(p.getX() + 0.75, y, p.getZ() + 0.75), 0xFFFF2020);
            Gizmos.line(new Vec3(p.getX() + 0.75, y, p.getZ() + 0.25), new Vec3(p.getX() + 0.25, y, p.getZ() + 0.75), 0xFFFF2020);
        }
    }
}
