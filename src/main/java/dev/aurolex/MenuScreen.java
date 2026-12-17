package dev.aurolex;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Aurolex Client"));
    }

    @Override
    protected void init() {
        int y = height / 2 - 80;
        for (Config.Option option : Config.Option.values()) {
            addRenderableWidget(Button.builder(label(option), button -> {
                option.on = !option.on;
                button.setMessage(label(option));
                Config.save();
            }).bounds(width / 2 - 90, y, 180, 20).build());
            y += 24;
        }
    }

    private static Component label(Config.Option o) {
        return Component.literal(o.title + ": " + (o.on ? "§cВКЛ" : "§8ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0x90200000, 0xE0600008);
        super.render(g, mouseX, mouseY, delta);
        Hud.title(g, font, "AUROLEX CLIENT", width / 2 - font.width("AUROLEX CLIENT") / 2, height / 2 - 100);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
