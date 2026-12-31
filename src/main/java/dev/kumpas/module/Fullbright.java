package dev.kumpas.module;

import dev.kumpas.core.ConfigManager;
import dev.kumpas.util.Options;
import net.minecraft.client.Minecraft;

public class Fullbright extends Module {
    public Fullbright() { super("fullbright", Category.SIGHT); }

    @Override
    public void onEnable(Minecraft mc) {
        double current = mc.options.gamma().get();
        if (current <= 1.0) ConfigManager.data.previousGamma = current;
        Options.force(mc.options.gamma(), 16.0);
    }

    @Override
    public void onDisable(Minecraft mc) {
        Options.force(mc.options.gamma(), ConfigManager.data.previousGamma);
    }
}
