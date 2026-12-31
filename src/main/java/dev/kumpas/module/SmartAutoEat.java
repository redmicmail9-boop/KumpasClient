package dev.kumpas.module;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public class SmartAutoEat extends Module {
    private static final Set<Item> NEVER = Set.of(Items.ROTTEN_FLESH, Items.POISONOUS_POTATO, Items.GOLDEN_APPLE,
            Items.ENCHANTED_GOLDEN_APPLE, Items.SPIDER_EYE, Items.PUFFERFISH, Items.CHORUS_FRUIT,
            Items.SUSPICIOUS_STEW, Items.CHICKEN);
    private int previous = -1, slot, ticks;

    public SmartAutoEat() { super("autoeat", Category.AUTO); }

    @Override
    public void preTick(Minecraft mc) {
        var inv = mc.player.getInventory();
        boolean busy = mc.gui.screen() != null || mc.options.keyAttack.isDown() || mc.player.hurtTime > 0
                || ModuleManager.isEnabled("shortfreecam");
        if (previous >= 0) {
            ItemStack held = mc.player.getMainHandItem();
            if (busy || ++ticks > 200 || inv.getSelectedSlot() != slot || !edible(held)
                    || mc.player.getFoodData().getFoodLevel() >= 18 || (ticks > 5 && !mc.player.isUsingItem())) {
                stop(mc);
            } else {
                mc.options.keyUse.setDown(true);
            }
            return;
        }
        if (busy || mc.player.isUsingItem() || mc.options.keyUse.isDown()
                || mc.player.getFoodData().getFoodLevel() > 12) return;
        for (int i = 0; i < 9; i++) {
            if (!edible(inv.getItem(i))) continue;
            previous = inv.getSelectedSlot();
            slot = i;
            ticks = 0;
            inv.setSelectedSlot(i);
            mc.options.keyUse.setDown(true);
            // Doğrudan eşya kullanımı: bakılan sandık/kapı açılmaz.
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            return;
        }
    }

    private static boolean edible(ItemStack s) {
        return !s.isEmpty() && s.has(DataComponents.FOOD) && !NEVER.contains(s.getItem());
    }

    private void stop(Minecraft mc) {
        mc.options.keyUse.setDown(false);
        if (previous >= 0 && mc.player != null) mc.player.getInventory().setSelectedSlot(previous);
        previous = -1;
    }

    @Override
    public void onDisable(Minecraft mc) {
        if (previous >= 0) stop(mc);
    }
}
