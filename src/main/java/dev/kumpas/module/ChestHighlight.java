package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class ChestHighlight extends Module {
    private List<BlockPos> found = List.of();
    private int timer;

    public ChestHighlight() { super("chesthighlight", Category.SIGHT); }

    @Override
    public void tick(Minecraft mc) {
        if (++timer % 20 != 0) return;
        List<BlockPos> out = new ArrayList<>();
        BlockPos c = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-16, -8, -16), c.offset(16, 8, 16))) {
            Block b = mc.level.getBlockState(p).getBlock();
            if (b instanceof ChestBlock || b instanceof EnderChestBlock || b instanceof BarrelBlock
                    || b instanceof ShulkerBoxBlock) out.add(p.immutable());
        }
        found = out;
    }

    @Override
    public void world(Minecraft mc) {
        for (BlockPos p : found) Draw.box(new AABB(p).inflate(0.004), 0xFFFFB300);
    }

    @Override
    public void onDisable(Minecraft mc) {
        found = List.of();
    }
}
