package dev.kumpas.gui;

import dev.kumpas.core.ModuleManager;
import dev.kumpas.module.Module;
import dev.kumpas.module.Category;
import dev.kumpas.core.ConfigManager;
import dev.kumpas.util.Lang;
import dev.kumpas.Kumpas;
import dev.kumpas.util.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KumpasScreen extends Screen {
    private static final int HEADER = 46;
    private static final int ROW = 24;
    /** Category = başlık satırı, Module = modül satırı. */
    private final List<Object> rows = new ArrayList<>();
    private final Map<String, Float> anim = new HashMap<>();
    private final List<Button2> buttons = new ArrayList<>();
    private int px, py, pw, ph, listW;
    private double scroll;
    private long last;

    public KumpasScreen() {
        super(Component.literal("Kumpas"));
    }

    @Override
    protected void init() {
        pw = Math.min(360, width - 16);
        ph = Math.min(250, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        listW = pw - 124;
        int bx = px + pw - 108;
        int by = py + HEADER + 8;
        buttons.clear();
        buttons.add(new Button2(bx, by, 98, 24, Lang.get("button.kumpas-client.settings"), true, () -> minecraft.gui.setScreen(new SettingsScreen(this))));
        buttons.add(new Button2(bx, by + 30, 98, 24, Lang.get("button.kumpas-client.seedmap"), false, () -> minecraft.gui.setScreen(new SeedMapScreen(this))));
        buttons.add(new Button2(bx, by + 60, 98, 24, Lang.get("button.kumpas-client.about"), false, () -> minecraft.gui.setScreen(new AboutScreen(this))));
        buttons.add(new Button2(bx, by + 90, 98, 24, Lang.get("button.kumpas-client.close"), false, this::onClose));
        for (Module m : ModuleManager.all()) anim.put(m.id, m.enabled() ? 1F : 0F);
        buildRows();
        clampScroll();
    }

    private void buildRows() {
        rows.clear();
        for (Category c : Category.values()) {
            rows.add(c);
            if (ConfigManager.data.collapsed.contains(c.name())) continue;
            for (Module m : ModuleManager.all()) {
                if (m.category == c) rows.add(m);
            }
        }
    }

    private int listTop() { return py + HEADER + 6; }
    private int listBottom() { return py + ph - 8; }

    private void clampScroll() {
        double max = Math.max(0, rows.size() * ROW - (listBottom() - listTop()));
        scroll = Mth.clamp(scroll, 0, max);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1.0e9F, 0.1F);
        last = now;

        Draw.rounded(g, px, py, pw, ph, Draw.PANEL);
        g.pose().pushMatrix();
        g.pose().translate(px + 10, py + 8);
        g.pose().scale(2.0F);
        g.text(font, Component.literal("Kumpas").withStyle(s -> s.withBold(true)), 0, 0, Draw.ORANGE, true);
        g.pose().popMatrix();
        g.text(font, Lang.text("gui.kumpas-client.subtitle").withStyle(s -> s.withItalic(true)),
                px + 10, py + 30, Draw.GRAY, false);
        drawCompass(g, px + pw - 22, py + 17);
        g.centeredText(font, "v" + Kumpas.VERSION, px + pw - 22, py + 32, Draw.GRAY);
        g.fill(px, py + HEADER - 2, px + pw, py + HEADER, Draw.ORANGE);

        g.enableScissor(px + 8, listTop(), px + 8 + listW, listBottom());
        int y = listTop() - (int) scroll;
        Module hovered = null;
        for (Object row : rows) {
            if (row instanceof Category c) {
                Draw.rounded(g, px + 8, y, listW - 6, ROW - 4, 0xFF33241A);
                g.fill(px + 8, y + 2, px + 11, y + ROW - 6, Draw.ORANGE);
                String mark = ConfigManager.data.collapsed.contains(c.name()) ? "▶ " : "▼ ";
                g.text(font, font.plainSubstrByWidth(mark + Lang.get(c.key()), listW - 22), px + 16, y + 6, Draw.ORANGE, false);
            } else {
                Module m = (Module) row;
                Draw.rounded(g, px + 8, y, listW - 6, ROW - 4, Draw.CARD);
                g.text(font, font.plainSubstrByWidth(m.name(), listW - 52), px + 16, y + 6, Draw.WHITE, false);
                float target = m.enabled() ? 1F : 0F;
                float a = anim.getOrDefault(m.id, target);
                a += (target - a) * (1F - (float) Math.exp(-18F * dt));
                anim.put(m.id, a);
                int sx = px + listW - 34;
                Draw.rounded(g, sx, y + 4, 26, 12, ARGB.linearLerp(a, 0xFF555555, Draw.ORANGE));
                Draw.rounded(g, sx + 2 + Math.round(14 * a), y + 6, 8, 8, Draw.WHITE);
                if (mouseX >= px + 8 && mouseX < sx && mouseY >= Math.max(y, listTop())
                        && mouseY < Math.min(y + ROW - 4, listBottom())) hovered = m;
            }
            y += ROW;
        }
        g.disableScissor();

        int track = listBottom() - listTop();
        int content = rows.size() * ROW;
        if (content > track) {
            int thumb = track * track / content;
            int ty = listTop() + (int) ((track - thumb) * scroll / (content - track));
            g.fill(px + listW + 5, ty, px + listW + 7, ty + thumb, Draw.ORANGE);
        }
        for (Button2 b : buttons) b.draw(g, mouseX, mouseY);
        if (hovered != null) tooltip(g, hovered.description(), mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void tooltip(GuiGraphicsExtractor g, String text, int mx, int my) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (font.width(next) > 180 && !line.isEmpty()) {
                lines.add(line);
                line = word;
            } else {
                line = next;
            }
        }
        lines.add(line);
        int w = 8;
        for (String l : lines) w = Math.max(w, font.width(l) + 8);
        int h = lines.size() * 10 + 5;
        int x = Math.max(2, Math.min(mx + 8, width - w - 2)), y = Math.max(2, Math.min(my + 8, height - h - 2));
        g.nextStratum();
        g.fill(x, y, x + w, y + h, 0xF0101010);
        g.outline(x, y, w, h, Draw.ORANGE);
        for (int i = 0; i < lines.size(); i++) g.text(font, lines.get(i), x + 4, y + 4 + i * 10, Draw.WHITE, false);
    }

    private void drawCompass(GuiGraphicsExtractor g, int cx, int cy) {
        for (int i = -10; i <= 10; i++) {
            int half = 10 - Math.abs(i);
            g.fill(cx - half / 3, cy + i, cx + half / 3 + 1, cy + i + 1, i < 0 ? Draw.ORANGE : Draw.GRAY);
        }
        g.outline(cx - 12, cy - 12, 25, 25, Draw.BUTTON);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (Button2 b : buttons) {
            if (b.over(mx, my)) {
                Button2.click();
                b.action().run();
                return true;
            }
        }
        if (my >= listTop() && my < listBottom() && mx >= px + 8 && mx < px + listW) {
            int index = (int) ((my - listTop() + scroll) / ROW);
            if (index >= 0 && index < rows.size()) {
                if (rows.get(index) instanceof Category c) {
                    Button2.click();
                    if (!ConfigManager.data.collapsed.remove(c.name())) ConfigManager.data.collapsed.add(c.name());
                    ConfigManager.save();
                    buildRows();
                    clampScroll();
                    return true;
                }
                if (mx >= px + listW - 34 && rows.get(index) instanceof Module m) {
                    Button2.click();
                    m.setEnabled(minecraft, !m.enabled());
                    if (m.id.equals("seedmap") && m.enabled()) minecraft.gui.setScreen(new SeedMapScreen(this));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll -= dy * 14;
        clampScroll();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
