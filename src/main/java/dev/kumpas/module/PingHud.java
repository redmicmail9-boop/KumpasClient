package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class PingHud extends Module {
    public PingHud() { super("pinghud", Category.INFO); }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (mc.getConnection() == null) return;
        var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        if (info == null) return;
        String text = "Ping: " + info.getLatency() + " ms";
        int x = g.guiWidth() - mc.font.width(text) - 8;
        Draw.rounded(g, x - 4, 3, mc.font.width(text) + 8, 13, 0xA01E1E1E);
        g.text(mc.font, text, x, 6, Draw.WHITE, true);
    }
}
