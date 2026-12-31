package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Yalnız hava/su/lava ile temas eden cevherler; çizim derinlik testlidir. */
public class CaveOreHighlight extends Module {
    private static final int RADIUS = 16;
    private record Ore(BlockPos pos, int color) {}
    private List<Ore> ores = List.of();
    private int timer;

    public CaveOreHighlight() { super("caveore", Category.SIGHT); }

    @Override
    public void tick(Minecraft mc) {
        if (++timer % 10 != 0) return;
        List<Ore> out = new ArrayList<>();
        BlockPos c = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-RADIUS, -RADIUS, -RADIUS), c.offset(RADIUS, RADIUS, RADIUS))) {
            int color = color(mc.level.getBlockState(p).getBlock());
            if (color != 0 && exposed(mc, p)) out.add(new Ore(p.immutable(), color));
        }
        ores = out;
    }

    private static boolean exposed(Minecraft mc, BlockPos p) {
        for (Direction d : Direction.values()) {
            BlockState n = mc.level.getBlockState(p.relative(d));
            if (n.isAir() || !n.getFluidState().isEmpty()) return true;
        }
        return false;
    }

    private static int color(Block b) {
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) return 0xFF00E5FF;
        if (b == Blocks.ANCIENT_DEBRIS) return 0xFFFF6B00;
        if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) return 0xFF00E676;
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE) return 0xFFFFD600;
        if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) return 0xFFD7A17A;
        return 0;
    }

    @Override
    public void world(Minecraft mc) {
        for (Ore o : ores) Draw.box(new AABB(o.pos()).inflate(0.004), o.color());
    }

    @Override
    public void onDisable(Minecraft mc) {
        ores = List.of();
    }
}
