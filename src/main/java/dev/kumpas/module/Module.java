package dev.kumpas.module;

import dev.kumpas.core.ConfigManager;
import dev.kumpas.core.ModuleManager;
import dev.kumpas.util.Lang;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class Module {
    public final String id;
    public final Category category;

    protected Module(String id, Category category) {
        this.id = id;
        this.category = category;
    }

    public String name() {
        return Lang.get("module.kumpas-client." + id);
    }

    public String description() {
        return Lang.get("module.kumpas-client." + id + ".desc");
    }

    public boolean enabled() {
        return ModuleManager.isEnabled(id);
    }

    public void setEnabled(Minecraft mc, boolean value) {
        if (value == enabled()) return;
        ConfigManager.data.modules.put(id, value);
        if (value) onEnable(mc); else onDisable(mc);
        ConfigManager.save();
    }

    public void onEnable(Minecraft mc) {}
    /** Tick başında, oyun tuşları işlemeden önce. */
    public void preTick(Minecraft mc) {}
    /** true dönerse blok kırma iptal edilir. */
    public boolean attackBlock(Minecraft mc, BlockPos pos) { return false; }
    public void onDisable(Minecraft mc) {}
    /** Modül açık ve dünya yüklüyken her istemci tick'inde. */
    public void tick(Minecraft mc) {}
    /** Modül kapalı olsa da her tick'te. */
    public void always(Minecraft mc) {}
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {}
    public void world(Minecraft mc) {}
    /** Modül kapalı olsa da her karede. */
    public void frame(Minecraft mc) {}
    /** Oyun kapanırken. */
    public void shutdown(Minecraft mc) {
        if (enabled()) onDisable(mc);
    }
}
