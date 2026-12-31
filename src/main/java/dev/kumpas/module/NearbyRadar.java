package dev.kumpas.module;

import dev.kumpas.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Yalnız görüş hattındaki canlılar gösterilir. */
public class NearbyRadar extends Module {
    private static final int RANGE = 32, R = 32;

    public NearbyRadar() { super("nearbyradar", Category.SIGHT); }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        int cx = g.guiWidth() - R - 8, cy = R + 20;
        Draw.rounded(g, cx - R, cy - R, R * 2 + 1, R * 2 + 1, 0xA01E1E1E);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, Draw.WHITE);
        double yaw = Math.toRadians(mc.player.getYRot());
        for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(RANGE),
                e -> e != mc.player && !(e instanceof ArmorStand) && !e.isInvisible() && mc.player.hasLineOfSight(e))) {
            double dx = e.getX() - mc.player.getX(), dz = e.getZ() - mc.player.getZ();
            double right = -dx * Math.cos(yaw) - dz * Math.sin(yaw);
            double front = -dx * Math.sin(yaw) + dz * Math.cos(yaw);
            int x = cx + Mth.clamp((int) (right / RANGE * R), -R + 2, R - 2);
            int y = cy - Mth.clamp((int) (front / RANGE * R), -R + 2, R - 2);
            int color = e instanceof Enemy ? 0xFFFF4040 : e instanceof Player ? Draw.ORANGE : 0xFF55DD55;
            g.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }
}
