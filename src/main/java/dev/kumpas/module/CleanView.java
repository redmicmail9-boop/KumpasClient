package dev.kumpas.module;

import dev.kumpas.core.ConfigManager;
import dev.kumpas.util.Options;
import net.minecraft.client.Minecraft;

/** Sarsıntı burada; su/ateş/balkabağı kaplamaları dev.kumpas.mixin paketinde. */
public class CleanView extends Module {
    public CleanView() { super("cleanview", Category.SIGHT); }

    @Override
    public void onEnable(Minecraft mc) {
        double current = mc.options.damageTiltStrength().get();
        if (current > 0.25) ConfigManager.data.previousTilt = current;
        Options.force(mc.options.damageTiltStrength(), Math.min(current, 0.25));
    }

    @Override
    public void onDisable(Minecraft mc) {
        Options.force(mc.options.damageTiltStrength(), ConfigManager.data.previousTilt);
    }
}
