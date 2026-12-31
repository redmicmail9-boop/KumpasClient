package dev.kumpas.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Draw {
    public static final int ORANGE = 0xFFFF6B00;
    public static final int PANEL = 0xFF1E1E1E;
    public static final int CARD = 0xFF252525;
    public static final int BUTTON = 0xFF333333;
    public static final int GRAY = 0xFF9A9A9A;
    public static final int WHITE = 0xFFFFFFFF;

    /** Ortalanmış metin; sığmazsa küçültülür (uzun çeviriler için). */
    public static void fitted(GuiGraphicsExtractor g, String text, int cx, int y, int maxWidth, int color) {
        var font = Minecraft.getInstance().font;
        float scale = Math.min(1F, (float) maxWidth / Math.max(1, font.width(text)));
        g.pose().pushMatrix();
        g.pose().translate(cx, y + 4 - 4 * scale);
        g.pose().scale(scale);
        g.centeredText(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    /** Derinlik testli (duvar arkasında görünmeyen) kutu çerçevesi. */
    public static void box(AABB b, int color) {
        Vec3[] v = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            v[i] = new Vec3((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
        }
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) == 0) Gizmos.line(v[i], v[i | bit], color);
            }
        }
    }

    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
