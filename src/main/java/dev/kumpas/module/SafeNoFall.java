package dev.kumpas.module;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Su kovası ile MLG; yalnız normal eşya kullanımı, paket hilesi yok. Başarı garanti değildir. */
public class SafeNoFall extends Module {
    private int previous = -1, wait;
    private float pitch;
    private boolean placed;

    public SafeNoFall() { super("nofall", Category.AUTO); }

    @Override
    public void tick(Minecraft mc) {
        var inv = mc.player.getInventory();
        if (placed) {
            if ((mc.player.onGround() || mc.player.isInWater()) && ++wait >= 4) {
                mc.player.setXRot(90F);
                if (mc.player.getMainHandItem().is(Items.BUCKET)) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                restore(mc);
            } else if (wait == 0 && mc.player.fallDistance == 0 && !mc.player.onGround()) {
                restore(mc);
            }
            return;
        }
        if (previous >= 0 && (mc.player.onGround() || mc.player.isInWater())) {
            restore(mc);
            return;
        }
        if (mc.level.dimension() == Level.NETHER || mc.player.fallDistance <= 4 || mc.player.isFallFlying()
                || mc.player.getAbilities().flying || ModuleManager.isEnabled("shortfreecam")) return;
        int bucket = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).is(Items.WATER_BUCKET)) bucket = i;
        }
        if (bucket < 0) return;
        if (previous < 0) {
            previous = inv.getSelectedSlot();
            pitch = mc.player.getXRot();
        }
        inv.setSelectedSlot(bucket);
        mc.player.setXRot(90F);
        double reach = 3.0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int d = 0; d <= (int) reach; d++) {
            p.set(mc.player.getX(), mc.player.getY() - d - 0.1, mc.player.getZ());
            if (!mc.level.getBlockState(p).getCollisionShape(mc.level, p).isEmpty()) {
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                placed = true;
                wait = 0;
                return;
            }
        }
    }

    private void restore(Minecraft mc) {
        mc.player.getInventory().setSelectedSlot(previous);
        mc.player.setXRot(pitch);
        previous = -1;
        placed = false;
        wait = 0;
    }

    @Override
    public void onDisable(Minecraft mc) {
        previous = -1;
        placed = false;
    }
}
