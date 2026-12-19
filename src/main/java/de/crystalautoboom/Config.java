package de.crystalautoboom;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Einfache JSON-Config: .minecraft/config/crystal-auto-boom.json */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crystal-auto-boom.json");

    /** Mod an/aus */
    public boolean enabled = true;
    /** Ticks Pause zwischen zwei Schlaegen (20 Ticks = 1 Sekunde). 3 = ca. 6-7 Schlaege/Sek. */
    public int attackDelayTicks = 3;
    /** Maximal so viele Kristalle warten gleichzeitig in der Schlange. Rest wird ignoriert. */
    public int maxQueue = 3;

    public static Config load() {
        Config c = new Config();
        try {
            if (Files.exists(FILE)) {
                Config read = GSON.fromJson(Files.readString(FILE), Config.class);
                if (read != null) c = read;
            }
            // Werte begrenzen, damit nichts kaputt konfiguriert werden kann
            c.attackDelayTicks = Math.max(1, Math.min(40, c.attackDelayTicks));
            c.maxQueue = Math.max(1, Math.min(10, c.maxQueue));
            Files.writeString(FILE, GSON.toJson(c));
        } catch (Exception e) {
            CrystalAutoBoom.LOGGER.warn("Config konnte nicht gelesen/geschrieben werden, nutze Standardwerte", e);
        }
        return c;
    }
}
