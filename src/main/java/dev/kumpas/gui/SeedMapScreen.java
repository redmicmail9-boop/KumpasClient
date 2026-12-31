package dev.kumpas.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kumpas.core.ConfigManager;
import dev.kumpas.core.ModuleManager;
import dev.kumpas.core.WaypointManager;
import dev.kumpas.seed.*;
import dev.kumpas.util.Draw;
import dev.kumpas.util.Lang;
import dev.kumpas.util.WorldInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.*;

public class SeedMapScreen extends Screen {
    private static final int TOP = 48;
    private static final int CELL = 4;
    private static final int BUDGET = 1500;

    private final Screen parent;
    private final Map<Long, String> biomes = new HashMap<>();
    private final Set<Structures.Type> shown = EnumSet.allOf(Structures.Type.class);
    private final List<Button2> buttons = new ArrayList<>();
    private EditBox seedBox, gotoBox, nameBox;
    private BiomeSampler sampler;
    private Long seed;
    private double centerX, centerZ, blocksPerPixel = 4;
    private int cachedStep;
    private boolean slime = true;
    private int[] pending;

    public SeedMapScreen(Screen parent) {
        super(Lang.text("module.kumpas-client.seedmap"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (seed == null && centerX == 0 && minecraft.player != null) {
            boolean nether = minecraft.level.dimension() == Level.NETHER;
            centerX = minecraft.player.getX() * (nether ? 8 : 1);
            centerZ = minecraft.player.getZ() * (nether ? 8 : 1);
        }
        seedBox = new EditBox(font, 6, 6, 150, 18, Component.literal("Seed"));
        seedBox.setMaxLength(64);
        seedBox.setHint(Component.literal("Seed"));
        gotoBox = new EditBox(font, 204, 6, 100, 18, Component.literal("X Z"));
        gotoBox.setHint(Component.literal("X Z"));
        nameBox = new EditBox(font, width / 2 - 80, height / 2 - 10, 160, 20, Lang.text("seedmap.kumpas-client.name"));
        nameBox.setMaxLength(32);
        nameBox.visible = false;
        boolean singleplayer = minecraft.getSingleplayerServer() != null;
        seedBox.setEditable(!singleplayer);
        addRenderableWidget(seedBox);
        addRenderableWidget(gotoBox);
        pending = null;
        load(WorldInfo.seed(minecraft));
        if (seed != null) seedBox.setValue(Long.toString(seed));
        rebuildButtons();
    }

    private void load(Long value) {
        seed = value;
        biomes.clear();
        sampler = seed == null ? null : BiomeSampler.create(minecraft, seed);
    }

    private void rebuildButtons() {
        buttons.clear();
        buttons.add(new Button2(159, 6, 40, 18, Lang.get("button.kumpas-client.apply"), true, this::applySeed));
        buttons.add(new Button2(308, 6, 28, 18, Lang.get("button.kumpas-client.go"), false, this::goTo));
        buttons.add(new Button2(width - 46, 6, 40, 18, Lang.get("button.kumpas-client.back"), false, this::onClose));
        int x = 6;
        buttons.add(new Button2(x, 27, 44, 16, "Slime", slime, () -> slime = !slime));
        x += 47;
        for (Structures.Type t : Structures.Type.values()) {
            int w = font.width(t.label()) + 10;
            buttons.add(new Button2(x, 27, w, 16, t.label(), shown.contains(t), () -> {
                if (!shown.remove(t)) shown.add(t);
            }));
            x += w + 3;
        }
    }

    private void applySeed() {
        if (minecraft.getSingleplayerServer() != null) return;
        String text = seedBox.getValue().trim();
        if (text.isEmpty()) return;
        long value;
        try {
            value = Long.parseLong(text);
        } catch (NumberFormatException e) {
            value = text.hashCode(); // vanilla'nın yazılı seed davranışı
        }
        ConfigManager.data.seeds.put(WorldInfo.key(minecraft), value);
        ConfigManager.save();
        load(value);
    }

    private void goTo() {
        String[] parts = gotoBox.getValue().trim().split("[,\\s]+");
        if (parts.length != 2) return;
        try {
            int x = Integer.parseInt(parts[0]);
            int z = Integer.parseInt(parts[1]);
            centerX = x;
            centerZ = z;
        } catch (NumberFormatException e) {
            gotoBox.setValue("");
        }
    }

    private int worldX(double sx) { return Mth.floor(centerX + (sx - width / 2.0) * blocksPerPixel); }
    private int worldZ(double sy) { return Mth.floor(centerZ + (sy - (TOP + height) / 2.0) * blocksPerPixel); }
    private int screenX(double wx) { return (int) Math.round(width / 2.0 + (wx - centerX) / blocksPerPixel); }
    private int screenY(double wz) { return (int) Math.round((TOP + height) / 2.0 + (wz - centerZ) / blocksPerPixel); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xFF121212);
        g.enableScissor(0, TOP, width, height);
        if (seed == null) {
            g.centeredText(font, Lang.get("seedmap.kumpas-client.enter_seed"), width / 2, height / 2, Draw.GRAY);
        } else {
            drawBiomes(g);
            if (slime) drawSlime(g);
            drawStructures(g, mouseX, mouseY);
        }
        for (WaypointManager.Waypoint w : WaypointManager.current(minecraft)) {
            int x = screenX(w.x()), y = screenY(w.z());
            g.fill(x - 3, y - 3, x + 3, y + 3, Draw.ORANGE);
            g.centeredText(font, w.name(), x, y - 13, Draw.WHITE);
        }
        drawPlayer(g);
        g.disableScissor();

        g.fill(0, 0, width, TOP, Draw.PANEL);
        g.fill(0, TOP - 2, width, TOP, Draw.ORANGE);
        for (Button2 b : buttons) b.draw(g, mouseX, mouseY);
        if (mouseY > TOP && pending == null) {
            int x = worldX(mouseX), z = worldZ(mouseY);
            String biome = seed != null && sampler != null ? biomeName(sampler.biome(x, 64, z)) : "?";
            tooltip(g, mouseX, mouseY, biome + "  X: " + x + "  Z: " + z);
        }
        g.text(font, Lang.get("seedmap.kumpas-client.help"),
                6, height - 11, Draw.GRAY, true);
        if (seed != null && sampler == null) {
            g.text(font, Lang.get("seedmap.kumpas-client.no_biome"), 6, TOP + 4, 0xFFFF5555, true);
        }
        if (pending != null) {
            Draw.rounded(g, width / 2 - 90, height / 2 - 30, 180, 48, Draw.PANEL);
            g.centeredText(font, Lang.get("seedmap.kumpas-client.waypoint_prompt"), width / 2, height / 2 - 23, Draw.ORANGE);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawBiomes(GuiGraphicsExtractor g) {
        if (sampler == null) return;
        int step = 4;
        while (step < blocksPerPixel * CELL) step *= 2;
        if (step != cachedStep) {
            biomes.clear();
            cachedStep = step;
        }
        if (biomes.size() > 200_000) biomes.clear();
        int budget = BUDGET;
        for (int z = Math.floorDiv(worldZ(TOP), step) * step; z <= worldZ(height); z += step) {
            for (int x = Math.floorDiv(worldX(0), step) * step; x <= worldX(width); x += step) {
                long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
                String biome = biomes.get(key);
                if (biome == null) {
                    if (budget-- <= 0) continue;
                    biome = sampler.biome(x + step / 2, 64, z + step / 2);
                    biomes.put(key, biome);
                }
                g.fill(screenX(x), screenY(z), screenX(x + step), screenY(z + step), color(biome));
            }
        }
    }

    private void drawSlime(GuiGraphicsExtractor g) {
        if (blocksPerPixel > 8) return;
        for (int cz = worldZ(TOP) >> 4; cz <= worldZ(height) >> 4; cz++) {
            for (int cx = worldX(0) >> 4; cx <= worldX(width) >> 4; cx++) {
                if (!SlimeChunks.isSlime(seed, cx, cz)) continue;
                int x = screenX(cx * 16), y = screenY(cz * 16);
                int w = screenX(cx * 16 + 16) - x, h = screenY(cz * 16 + 16) - y;
                g.fill(x, y, x + w, y + h, 0x6033FF55);
                g.outline(x, y, w, h, 0xFF33FF55);
            }
        }
    }

    private void drawStructures(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        for (Structures.Type t : shown) {
            int size = t.spacing * 16;
            int x0 = Math.floorDiv(worldX(0), size), x1 = Math.floorDiv(worldX(width), size);
            int z0 = Math.floorDiv(worldZ(TOP), size), z1 = Math.floorDiv(worldZ(height), size);
            if ((long) (x1 - x0 + 1) * (z1 - z0 + 1) > 600) continue;
            for (int rz = z0; rz <= z1; rz++) {
                for (int rx = x0; rx <= x1; rx++) {
                    int[] c = Structures.candidate(t, seed, rx, rz);
                    int bx = c[0] * 16 + 8, bz = c[1] * 16 + 8;
                    if (sampler != null && !matches(t, bx, bz)) continue;
                    int x = screenX(bx), y = screenY(bz);
                    g.fill(x - 4, y - 4, x + 4, y + 4, 0xFF000000);
                    g.fill(x - 3, y - 3, x + 3, y + 3, t.color);
                    if (Math.abs(mouseX - x) <= 4 && Math.abs(mouseY - y) <= 4) {
                        g.centeredText(font, Lang.get("seedmap.kumpas-client.estimate", t.label(), c[0], c[1]), x, y - 24, t.color);
                    }
                }
            }
        }
    }

    private final Map<String, Boolean> structureCache = new HashMap<>();

    private boolean matches(Structures.Type t, int x, int z) {
        return structureCache.computeIfAbsent(seed + ":" + t + ":" + x + ":" + z,
                k -> t.biomes.contains(sampler.biome(x, t.sampleY(), z)));
    }

    private void drawPlayer(GuiGraphicsExtractor g) {
        if (minecraft.player == null || minecraft.level.dimension() == Level.END) return;
        int scale = minecraft.level.dimension() == Level.NETHER ? 8 : 1;
        int x = screenX(minecraft.player.getX() * scale), y = screenY(minecraft.player.getZ() * scale);
        double yaw = Math.toRadians(minecraft.player.getYRot());
        for (int i = 0; i <= 12; i++) {
            int ax = x + (int) Math.round(-Math.sin(yaw) * i), ay = y + (int) Math.round(Math.cos(yaw) * i);
            int r = i > 8 ? 1 : 2;
            g.fill(ax - r + 1, ay - r + 1, ax + r, ay + r, Draw.WHITE);
        }
        g.fill(x - 3, y - 3, x + 4, y + 4, 0xFFE53935);
    }

    private void tooltip(GuiGraphicsExtractor g, int mx, int my, String text) {
        int w = font.width(text) + 8;
        int x = Math.min(mx + 10, width - w - 2), y = Math.min(my + 10, height - 28);
        g.fill(x, y, x + w, y + 13, 0xE0101010);
        g.text(font, text, x + 4, y + 3, Draw.WHITE, false);
    }

    private static String biomeName(String path) {
        return Component.translatable("biome.minecraft." + path).getString();
    }

    private static int color(String b) {
        if (b.contains("frozen") || b.contains("snowy") || b.contains("ice")) return 0xFFC8DCE8;
        if (b.contains("ocean")) return b.startsWith("deep") ? 0xFF1F3C88 : 0xFF2F5FB3;
        if (b.contains("river")) return 0xFF4A86D8;
        if (b.contains("desert") || b.contains("beach")) return 0xFFE3D28A;
        if (b.contains("badlands")) return 0xFFC2632F;
        if (b.contains("savanna")) return 0xFFA9A24C;
        if (b.contains("jungle")) return 0xFF3C8C1E;
        if (b.contains("swamp")) return 0xFF4C6B45;
        if (b.contains("dark_forest") || b.contains("pale")) return 0xFF33502A;
        if (b.contains("cherry")) return 0xFFE8A0C0;
        if (b.contains("taiga")) return 0xFF2F6655;
        if (b.contains("forest") || b.contains("grove")) return 0xFF3F7A33;
        if (b.contains("peaks") || b.contains("hills") || b.contains("slopes") || b.contains("stony")) return 0xFF8C8C8C;
        if (b.contains("mushroom")) return 0xFF9B6FA8;
        if (b.contains("cave") || b.contains("deep_dark")) return 0xFF3A3A4A;
        return 0xFF7DB455;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (pending != null) return super.mouseClicked(event, doubleClick);
        for (Button2 b : buttons) {
            if (b.over(event.x(), event.y())) {
                Button2.click();
                b.action().run();
                rebuildButtons();
                return true;
            }
        }
        if (event.y() > TOP && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            for (WaypointManager.Waypoint w : WaypointManager.current(minecraft)) {
                if (Math.abs(screenX(w.x()) - event.x()) <= 5 && Math.abs(screenY(w.z()) - event.y()) <= 5) {
                    WaypointManager.remove(w);
                    return true;
                }
            }
            pending = new int[] {worldX(event.x()), worldZ(event.y())};
            nameBox.setValue("");
            nameBox.visible = true;
            addRenderableWidget(nameBox);
            setFocused(nameBox);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (pending == null && event.y() > TOP && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            centerX -= dx * blocksPerPixel;
            centerZ -= dy * blocksPerPixel;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (dy == 0 || my <= TOP) return false;
        int x = worldX(mx), z = worldZ(my);
        blocksPerPixel = Mth.clamp(blocksPerPixel * (dy > 0 ? 0.8 : 1.25), 0.5, 32);
        centerX += x - worldX(mx);
        centerZ += z - worldZ(my);
        return true;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int code = InputConstants.getKey(event).getValue();
        boolean enter = code == InputConstants.KEY_RETURN;
        if (pending != null) {
            if (enter) {
                String name = nameBox.getValue().isBlank() ? Lang.get("seedmap.kumpas-client.waypoint") : nameBox.getValue().trim();
                WaypointManager.add(minecraft, name, pending[0], pending[1]);
                ModuleManager.all().stream().filter(m -> m.id.equals("waypoints"))
                        .forEach(m -> m.setEnabled(minecraft, true));
            }
            if (enter || code == InputConstants.KEY_ESCAPE) {
                removeWidget(nameBox);
                pending = null;
                return true;
            }
        } else if (enter && getFocused() == gotoBox) {
            goTo();
            return true;
        } else if (enter && getFocused() == seedBox) {
            applySeed();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ModuleManager.all().stream().filter(m -> m.id.equals("seedmap"))
                .forEach(m -> m.setEnabled(minecraft, false));
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
