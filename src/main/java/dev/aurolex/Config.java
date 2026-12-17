package dev.aurolex;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Настройки из меню, хранятся в config/aurolex.properties */
public final class Config {
    public enum Option {
        HUD("Панель инфо"),
        KEYS("Клавиши WASD"),
        HIT("Эффекты удара"),
        VIGNETTE("Красная вспышка"),
        JUMP("Эффекты прыжка"),
        TRAIL("Шлейф при беге"),
        AURA("Кровавая аура");

        public final String title;
        public boolean on = true;

        Option(String title) {
            this.title = title;
        }
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aurolex.properties");

    public static void load() {
        Option.AURA.on = false;
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Option o : Option.values()) {
            o.on = Boolean.parseBoolean(p.getProperty(o.name(), String.valueOf(o.on)));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Option o : Option.values()) p.setProperty(o.name(), String.valueOf(o.on));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Aurolex Client");
        } catch (IOException e) {
            System.err.println("[Aurolex] не удалось сохранить настройки: " + e.getMessage());
        }
    }
}
