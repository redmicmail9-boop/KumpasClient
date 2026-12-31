package dev.kumpas.module;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class AutoSwap extends Module {
    public AutoSwap() { super("autoswap", Category.AUTO); }

    @Override
    public boolean attackBlock(Minecraft mc, BlockPos pos) {
        if (ModuleManager.isEnabled("shortfreecam")) return false;
        BlockState state = mc.level.getBlockState(pos);
        int best = -1;
        float bestScore = score(mc.player.getMainHandItem(), state);
        for (int i = 0; i < 9; i++) {
            float s = score(mc.player.getInventory().getItem(i), state);
            if (s > bestScore) {
                bestScore = s;
                best = i;
            }
        }
        if (best >= 0) mc.player.getInventory().setSelectedSlot(best);
        return false;
    }

    /** 1 = çıplak elden farksız veya neredeyse kırık. */
    private static float score(ItemStack s, BlockState state) {
        if (!s.isDamageableItem() || ToolSaver.worn(s)) return 1F;
        float speed = s.getDestroySpeed(state);
        return speed > 1F && s.isCorrectToolForDrops(state) ? speed + 1000F : speed;
    }
}
