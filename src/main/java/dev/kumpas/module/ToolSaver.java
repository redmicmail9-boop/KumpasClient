package dev.kumpas.module;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/** Dayanıklılığı 5 veya altındaki aletle blok kırmayı engeller. */
public class ToolSaver extends Module {
    public ToolSaver() { super("toolsaver", Category.AUTO); }

    public static boolean worn(ItemStack s) {
        return s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= 5;
    }

    @Override
    public void preTick(Minecraft mc) {
        if (mc.gui.screen() == null && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK
                && worn(mc.player.getMainHandItem())) {
            while (mc.options.keyAttack.consumeClick()) {}
            mc.options.keyAttack.setDown(false);
        }
    }

    @Override
    public boolean attackBlock(Minecraft mc, BlockPos pos) {
        return worn(mc.player.getMainHandItem());
    }
}
