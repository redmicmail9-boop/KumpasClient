package dev.kumpas.module;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;

import java.util.Random;

/** Mantarın ani batışını (dikey hız) izler; yalnız oyuncunun attığı olta için çalışır. */
public class LegitAutoFish extends Module {
    private final Random random = new Random();
    private int settled, reelIn = -1, castIn = -1;

    public LegitAutoFish() { super("autofish", Category.AUTO); }

    @Override
    public void tick(Minecraft mc) {
        if (!mc.player.getMainHandItem().is(Items.FISHING_ROD) || mc.gui.screen() != null
                || ModuleManager.isEnabled("shortfreecam")) {
            reset();
            return;
        }
        FishingHook hook = mc.player.fishing;
        if (castIn > 0 && --castIn == 0) {
            castIn = -1;
            if (hook == null) use(mc);
            return;
        }
        if (hook == null || !hook.isInWater()) {
            settled = 0;
            reelIn = -1;
            return;
        }
        if (reelIn > 0) {
            if (--reelIn == 0) {
                reelIn = -1;
                settled = 0;
                use(mc);
                castIn = 20;
            }
        } else if (++settled > 40 && hook.getDeltaMovement().y < -0.08) {
            reelIn = 3 + random.nextInt(5); // 150-350 ms
        }
    }

    private static void use(Minecraft mc) {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getInteractAnimation(), false);
    }

    private void reset() {
        settled = 0;
        reelIn = -1;
        castIn = -1;
    }

    @Override
    public void onDisable(Minecraft mc) {
        reset();
    }
}
