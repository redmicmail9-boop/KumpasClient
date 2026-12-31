package dev.kumpas.gui;

import dev.kumpas.Kumpas;
import dev.kumpas.util.Draw;
import dev.kumpas.util.Lang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class AboutScreen extends Screen {
    private final Screen parent;

    public AboutScreen(Screen parent) {
        super(Lang.text("screen.kumpas-client.about"));
        this.parent = parent;
    }

    private Button2 back() {
        return new Button2(width / 2 - 50, height / 2 + 36, 100, 20, Lang.get("button.kumpas-client.back"), true, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xC0121212);
        g.centeredText(font, "Kumpas Client v" + Kumpas.VERSION, width / 2, height / 2 - 36, Draw.ORANGE);
        for (int i = 1; i <= 3; i++) {
            g.centeredText(font, Lang.get("about.kumpas-client.line" + i), width / 2, height / 2 - 30 + i * 12, i == 1 ? Draw.WHITE : Draw.GRAY);
        }
        back().draw(g, mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (back().over(event.x(), event.y())) {
            Button2.click();
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
