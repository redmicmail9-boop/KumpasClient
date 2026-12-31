package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;

public class TargetHud extends Module {
    public TargetHud() { super("targethud", Category.SIGHT); }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity e)
                || e instanceof ArmorStand || e.isInvisible()) return;
        String name = e.getDisplayName().getString();
        String hp = String.format("%.1f / %.1f ❤", e.getHealth(), e.getMaxHealth());
        int w = Math.max(100, Math.max(mc.font.width(name), mc.font.width(hp)) + 16);
        int x = (g.guiWidth() - w) / 2, y = 40;
        Draw.rounded(g, x, y, w, 36, 0xD01E1E1E);
        g.fill(x + 2, y, x + w - 2, y + 2, Draw.ORANGE);
        g.centeredText(mc.font, name, x + w / 2, y + 5, Draw.WHITE);
        g.centeredText(mc.font, hp, x + w / 2, y + 16, Draw.GRAY);
        float ratio = Mth.clamp(e.getHealth() / e.getMaxHealth(), 0F, 1F);
        g.fill(x + 8, y + 28, x + w - 8, y + 32, 0xFF444444);
        g.fill(x + 8, y + 28, x + 8 + Math.round((w - 16) * ratio), y + 32, Draw.ORANGE);
    }
}
