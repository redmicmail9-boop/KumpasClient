package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.item.ItemEntity;

/** Vanilla parlama duvar arkasından görünür; bu yüzden derinlik testli kutu kullanılır. */
public class ItemGlow extends Module {
    public ItemGlow() { super("itemglow", Category.SIGHT); }

    @Override
    public void world(Minecraft mc) {
        for (ItemEntity e : mc.level.getEntitiesOfClass(ItemEntity.class, mc.player.getBoundingBox().inflate(16),
                e -> mc.player.hasLineOfSight(e))) {
            Draw.box(e.getBoundingBox().inflate(0.05), 0xFFFFFF55);
        }
    }
}
