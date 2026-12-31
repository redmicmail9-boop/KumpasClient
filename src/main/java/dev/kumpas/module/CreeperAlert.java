package dev.kumpas.module;

import dev.kumpas.core.ConfigManager;
import dev.kumpas.util.Lang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.monster.Creeper;

import java.util.*;

public class CreeperAlert extends Module {
    private static final double RADIUS = 8.0;
    private final Map<UUID, Long> lastAlert = new HashMap<>();
    private Set<UUID> near = new HashSet<>();
    private Set<UUID> swelling = new HashSet<>();
    private long warnUntil;

    public CreeperAlert() { super("creeperalert", Category.INFO); }

    @Override
    public void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        Set<UUID> nowNear = new HashSet<>();
        Set<UUID> nowSwelling = new HashSet<>();
        for (Creeper c : mc.level.getEntitiesOfClass(Creeper.class, mc.player.getBoundingBox().inflate(RADIUS),
                c -> c.isAlive() && c.distanceToSqr(mc.player) <= RADIUS * RADIUS && mc.player.hasLineOfSight(c))) {
            UUID id = c.getUUID();
            boolean fuse = c.getSwellDir() > 0;
            nowNear.add(id);
            if (fuse) nowSwelling.add(id);
            boolean fresh = !near.contains(id) || (fuse && !swelling.contains(id));
            if (fresh && now - lastAlert.getOrDefault(id, 0L) >= 4000) {
                lastAlert.put(id, now);
                warnUntil = now + 2000;
                if (ConfigManager.data.creeperSound) {
                    mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 1.8F));
                }
            }
        }
        near = nowNear;
        swelling = nowSwelling;
        lastAlert.values().removeIf(t -> now - t > 60_000);
    }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (!ConfigManager.data.creeperText || System.currentTimeMillis() >= warnUntil) return;
        String text = Lang.get("alert.kumpas-client.creeper");
        int w = mc.font.width(text) + 16;
        int x = g.guiWidth() / 2;
        g.fill(x - w / 2, 18, x + w / 2, 36, 0xE0C62828);
        g.outline(x - w / 2, 18, w, 18, 0xFFFF6B00);
        g.centeredText(mc.font, text, x, 23, 0xFFFFFFFF);
    }
}
