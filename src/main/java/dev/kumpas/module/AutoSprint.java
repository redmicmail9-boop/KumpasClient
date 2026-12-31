package dev.kumpas.module;

import net.minecraft.client.Minecraft;

public class AutoSprint extends Module {
    public AutoSprint() { super("autosprint", Category.AUTO); }

    @Override
    public void tick(Minecraft mc) {
        if (mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown() && !mc.player.isUsingItem()
                && !mc.player.horizontalCollision && mc.player.getFoodData().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
    }
}
