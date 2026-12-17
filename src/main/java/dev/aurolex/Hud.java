package dev.aurolex;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;

public final class Hud {
    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        if (Config.Option.VIGNETTE.on) vignette(g);
        if (Config.Option.HIT.on) hitMarker(g);
        if (Config.Option.HUD.on) info(g, mc, player);
        if (Config.Option.KEYS.on) keys(g, mc);
    }

    /** Название с переливающимся кровавым градиентом */
    public static void title(GuiGraphics g, Font font, String text, int x, int y) {
        double time = System.currentTimeMillis() / 250.0;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            float wave = (float) (Math.sin(time - i * 0.45) * 0.5 + 0.5);
            int red = 140 + (int) (115 * wave);
            int other = (int) (50 * wave * wave);
            g.drawString(font, ch, x, y, 0xFF000000 | red << 16 | other << 8 | other, true);
            x += font.width(ch);
        }
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fillGradient(x, y, x + w, y + h, 0xC0180002, 0xC0050000);
        g.fill(x, y, x + 2, y + h, 0xFFD0101C);
        g.fill(x + 2, y, x + w, y + 1, 0x80D0101C);
    }

    private static void info(GuiGraphics g, Minecraft mc, LocalPlayer player) {
        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo entry = mc.getConnection().getPlayerInfo(player.getUUID());
            if (entry != null) ping = entry.getLatency();
        }
        String stats = "FPS " + mc.getFps() + "  |  " + ping + " ms";
        String pos = "XYZ " + (int) Math.floor(player.getX()) + " " + (int) Math.floor(player.getY())
                + " " + (int) Math.floor(player.getZ());
        int w = Math.max(mc.font.width(stats), mc.font.width(pos));
        w = Math.max(w, mc.font.width("AUROLEX CLIENT")) + 14;
        panel(g, 4, 4, w, 38);
        title(g, mc.font, "AUROLEX CLIENT", 11, 9);
        g.drawString(mc.font, stats, 11, 21, 0xFFE8C8C8, true);
        g.drawString(mc.font, pos, 11, 31, 0xFFB08080, true);
    }

    private static void keys(GuiGraphics g, Minecraft mc) {
        int x = 6;
        int y = 48;
        key(g, mc.font, "W", x + 22, y, 20, mc.options.keyUp.isDown());
        key(g, mc.font, "A", x, y + 22, 20, mc.options.keyLeft.isDown());
        key(g, mc.font, "S", x + 22, y + 22, 20, mc.options.keyDown.isDown());
        key(g, mc.font, "D", x + 44, y + 22, 20, mc.options.keyRight.isDown());
        key(g, mc.font, "SPACE", x, y + 44, 64, mc.options.keyJump.isDown());
    }

    private static void key(GuiGraphics g, Font font, String name, int x, int y, int w, boolean down) {
        g.fill(x, y, x + w, y + 20, down ? 0xE0C00818 : 0xA0100000);
        g.fill(x, y + 19, x + w, y + 20, 0xFFD0101C);
        g.drawString(font, name, x + (w - font.width(name)) / 2, y + 6, down ? 0xFFFFFFFF : 0xFFC08080, true);
    }

    /** Мягкие красные края экрана после удара */
    private static void vignette(GuiGraphics g) {
        float power = Effects.hitPower();
        if (power <= 0) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        int layers = 24;
        for (int i = 0; i < layers; i++) {
            float k = 1f - (float) i / layers;
            int color = (int) (110 * power * k * k) << 24 | 0x9A0010;
            int s = 2;
            int o = i * s;
            g.fill(o, o, w - o, o + s, color);
            g.fill(o, h - o - s, w - o, h - o, color);
            g.fill(o, o + s, o + s, h - o - s, color);
            g.fill(w - o - s, o + s, w - o, h - o - s, color);
        }
    }

    /** Крестик вокруг прицела, при крите крупнее */
    private static void hitMarker(GuiGraphics g) {
        float power = Effects.hitPower();
        if (power <= 0) return;
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int color = (int) (255 * power) << 24 | (Effects.lastCrit() ? 0xFF4040 : 0xD0101C);
        int gap = 4 + (int) ((1 - power) * 4);
        int len = Effects.lastCrit() ? 6 : 4;
        for (int i = gap; i < gap + len; i++) {
            g.fill(cx - i - 1, cy - i - 1, cx - i, cy - i, color);
            g.fill(cx + i, cy - i - 1, cx + i + 1, cy - i, color);
            g.fill(cx - i - 1, cy + i, cx - i, cy + i + 1, color);
            g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
        }
    }
}
