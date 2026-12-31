package dev.kumpas.module;

import dev.kumpas.util.Draw;
import dev.kumpas.util.Lang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class CoordinatesHud extends Module {
    private static final String[] FACING = {"south", "west", "north", "east"};
    private List<String> lines = List.of();

    public CoordinatesHud() { super("coordinates", Category.MAP); }

    @Override
    public void tick(Minecraft mc) {
        BlockPos p = mc.player.blockPosition();
        List<String> out = new ArrayList<>();
        out.add("XYZ: " + p.getX() + " / " + p.getY() + " / " + p.getZ());
        if (mc.level.dimension() == Level.NETHER) {
            out.add("Overworld: " + p.getX() * 8 + " / " + p.getZ() * 8);
        } else if (mc.level.dimension() == Level.OVERWORLD) {
            out.add("Nether: " + Math.floorDiv(p.getX(), 8) + " / " + Math.floorDiv(p.getZ(), 8));
        }
        out.add(Lang.get("hud.kumpas-client.facing", Lang.get("direction.kumpas-client." + FACING[Math.floorMod(Mth.floor(mc.player.getYRot() / 90.0F + 0.5F), 4)])));
        String biome = mc.level.getBiome(p).unwrapKey()
                .map(k -> Component.translatable("biome." + k.identifier().getNamespace() + "." + k.identifier().getPath()).getString())
                .orElse("?");
        out.add(Lang.get("hud.kumpas-client.biome", biome));
        lines = out;
    }

    @Override
    public void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (lines.isEmpty()) return;
        int w = 0;
        for (String s : lines) w = Math.max(w, mc.font.width(s));
        Draw.rounded(g, 4, 4, w + 12, lines.size() * 11 + 8, 0xB01E1E1E);
        g.fill(4, 6, 6, 4 + lines.size() * 11 + 6, Draw.ORANGE);
        for (int i = 0; i < lines.size(); i++) {
            g.text(mc.font, lines.get(i), 10, 9 + i * 11, Draw.WHITE, true);
        }
    }
}
