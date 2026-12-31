package dev.kumpas.module;

import dev.kumpas.gui.SeedMapScreen;
import net.minecraft.client.Minecraft;

public class SeedMapModule extends Module {
    public SeedMapModule() { super("seedmap", Category.MAP); }

    /** Açılışta kayıtlı durum yüzünden ekran açılmasın diye tick kullanılır. */
    @Override
    public void tick(Minecraft mc) {
        if (mc.gui.screen() == null) mc.gui.setScreen(new SeedMapScreen(null));
    }
}
