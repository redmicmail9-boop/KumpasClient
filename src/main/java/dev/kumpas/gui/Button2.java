package dev.kumpas.gui;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Ekranların ortak düz düğmesi. */
record Button2(int x, int y, int w, int h, String label, boolean accent, Runnable action) {
    boolean over(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    void draw(GuiGraphicsExtractor g, int mx, int my) {
        int base = accent ? Draw.ORANGE : Draw.BUTTON;
        int hover = accent ? 0xFFFF8630 : 0xFF444444;
        Draw.rounded(g, x, y, w, h, over(mx, my) ? hover : base);
        Draw.fitted(g, label, x + w / 2, y + (h - 8) / 2, w - 6, Draw.WHITE);
    }

    static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
