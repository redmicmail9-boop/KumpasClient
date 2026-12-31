package dev.kumpas.module;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Trajectories extends Module {
    public Trajectories() { super("trajectories", Category.SIGHT); }

    @Override
    public void world(Minecraft mc) {
        ItemStack stack = mc.player.getMainHandItem();
        double speed, gravity = 0.05;
        if (stack.is(Items.BOW) && mc.player.isUsingItem()) {
            double t = mc.player.getTicksUsingItem() / 20.0;
            speed = 3.0 * Math.min(1.0, (t * t + 2 * t) / 3.0);
        } else if (stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) {
            speed = 3.15;
        } else if (stack.is(Items.TRIDENT) && mc.player.isUsingItem()) {
            speed = 2.5;
        } else if (stack.is(Items.SNOWBALL) || stack.is(Items.ENDER_PEARL) || stack.is(Items.EGG)) {
            speed = 1.5;
            gravity = 0.03;
        } else {
            return;
        }
        Vec3 pos = mc.player.getEyePosition().add(0, -0.1, 0);
        Vec3 velocity = mc.player.getLookAngle().scale(speed);
        for (int i = 0; i < 100; i++) {
            Vec3 next = pos.add(velocity);
            HitResult hit = mc.level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, mc.player));
            Vec3 end = hit.getType() == HitResult.Type.MISS ? next : hit.getLocation();
            // İlk parça kameranın içinden geçmesin diye atlanır.
            if (i > 0) Gizmos.line(pos, end, 0xFFFF6B00);
            if (hit.getType() != HitResult.Type.MISS) {
                Gizmos.line(end.add(-0.3, 0, 0), end.add(0.3, 0, 0), 0xFFFF6B00);
                Gizmos.line(end.add(0, 0, -0.3), end.add(0, 0, 0.3), 0xFFFF6B00);
                return;
            }
            pos = next;
            velocity = velocity.scale(0.99).add(0, -gravity, 0);
        }
    }
}
