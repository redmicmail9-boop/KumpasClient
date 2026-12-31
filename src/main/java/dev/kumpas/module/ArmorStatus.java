package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorStatus extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.OFFHAND, EquipmentSlot.MAINHAND,
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    public ArmorStatus() { super("armorstatus", Category.INFO); }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        int x = g.guiWidth() - 62;
        int y = g.guiHeight() - 22;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            float left = 1.0F - (float) stack.getDamageValue() / stack.getMaxDamage();
            int color = left > 0.5F ? 0xFF55DD55 : left > 0.25F ? 0xFFFFC030 : 0xFFFF4040;
            Draw.rounded(g, x, y, 58, 20, 0xA01E1E1E);
            g.item(stack, x + 2, y + 2);
            g.text(mc.font, Math.round(left * 100) + "%", x + 22, y + 4, color, true);
            g.fill(x + 22, y + 15, x + 54, y + 17, 0xFF444444);
            g.fill(x + 22, y + 15, x + 22 + Math.round(32 * left), y + 17, color);
            y -= 22;
        }
    }
}
