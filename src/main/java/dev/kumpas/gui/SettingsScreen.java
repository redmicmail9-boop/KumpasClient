package dev.kumpas.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kumpas.core.ConfigManager;
import dev.kumpas.core.ModuleManager;
import dev.kumpas.module.Module;
import dev.kumpas.util.Draw;
import dev.kumpas.util.Lang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final List<Button2> buttons = new ArrayList<>();
    private String waiting;
    private int page;
    private String conflict = "";

    public SettingsScreen(Screen parent) {
        super(Lang.text("button.kumpas-client.settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuild();
    }

    private String keyName(String id) {
        int code = ConfigManager.data.keys.getOrDefault(id, InputConstants.UNKNOWN.getValue());
        if (code == InputConstants.UNKNOWN.getValue()) return "NONE";
        return InputConstants.Type.KEYBOARD.getOrCreate(code).getDisplayName().getString();
    }

    private int perPage() {
        return Math.max(1, (height - 130) / 18) * 2;
    }

    private void rebuild() {
        buttons.clear();
        var c = ConfigManager.data;
        String lang = switch (c.language) {
            case "tr_tr" -> "Türkçe";
            case "en_us" -> "English";
            default -> "Auto";
        };
        buttons.add(new Button2(width / 2 - 100, 6, 200, 18, "Language / Dil: " + lang, true,
                () -> c.language = c.language.equals("auto") ? "tr_tr" : c.language.equals("tr_tr") ? "en_us" : "auto"));

        var modules = ModuleManager.all();
        int size = perPage();
        int pages = (modules.size() + size - 1) / size;
        page = Math.floorMod(page, pages);
        for (int i = 0; i < size && page * size + i < modules.size(); i++) {
            Module m = modules.get(page * size + i);
            int x = width / 2 + (i % 2 == 0 ? -152 : 4);
            int y = 52 + (i / 2) * 18;
            String label = m.name() + ": " + (m.id.equals(waiting) ? Lang.get("settings.kumpas-client.press_key") : keyName(m.id));
            buttons.add(new Button2(x, y, 148, 16, label, m.id.equals(waiting), () -> waiting = m.id));
        }
        int y = height - 70;
        buttons.add(new Button2(width / 2 - 152, y, 148, 16, Lang.get("settings.kumpas-client.creeper_sound", onOff(c.creeperSound)),
                false, () -> c.creeperSound = !c.creeperSound));
        buttons.add(new Button2(width / 2 + 4, y, 148, 16, Lang.get("settings.kumpas-client.creeper_text", onOff(c.creeperText)),
                false, () -> c.creeperText = !c.creeperText));
        buttons.add(new Button2(width / 2 - 152, y + 18, 148, 16,
                Lang.get("settings.kumpas-client.zoom_mode", Lang.get(c.zoomHold ? "option.kumpas-client.hold" : "option.kumpas-client.toggle")),
                false, () -> c.zoomHold = !c.zoomHold));
        buttons.add(new Button2(width / 2 + 4, y + 18, 148, 16,
                Lang.get("settings.kumpas-client.page", page + 1, pages), false, () -> page++));
        buttons.add(new Button2(width / 2 - 74, y + 38, 148, 16, Lang.get("button.kumpas-client.back"), true, this::onClose));
    }

    private static String onOff(boolean v) {
        return Lang.get(v ? "option.kumpas-client.on" : "option.kumpas-client.off");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xC0121212);
        Draw.fitted(g, Lang.get("settings.kumpas-client.title"), width / 2, 29, width - 8, Draw.ORANGE);
        g.centeredText(font, conflict, width / 2, 40, 0xFFFF5555);
        for (Button2 b : buttons) b.draw(g, mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Button2 b : buttons) {
            if (b.over(event.x(), event.y())) {
                Button2.click();
                b.action().run();
                ConfigManager.save();
                rebuild();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting == null) return super.keyPressed(event);
        int code = InputConstants.getKey(event).getValue();
        conflict = "";
        if (code == InputConstants.KEY_ESCAPE) {
            ConfigManager.data.keys.remove(waiting);
        } else if (code == InputConstants.KEY_RSHIFT || ConfigManager.data.keys.entrySet().stream()
                .anyMatch(e -> e.getValue() == code && !e.getKey().equals(waiting))) {
            conflict = Lang.get("settings.kumpas-client.conflict");
        } else {
            ConfigManager.data.keys.put(waiting, code);
        }
        waiting = null;
        ConfigManager.save();
        rebuild();
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
