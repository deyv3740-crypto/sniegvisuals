package pl.xmas.snow;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SnowConfig {
    public enum Density {
        // attempts = ile platkow probujemy stworzyc na tick
        LOW("screen.xmassnow.low", 3),
        MEDIUM("screen.xmassnow.medium", 9),
        HIGH("screen.xmassnow.high", 22);

        public final String translationKey;
        public final int attempts;

        Density(String translationKey, int attempts) {
            this.translationKey = translationKey;
            this.attempts = attempts;
        }
    }

    public static boolean enabled = true;
    public static Density density = Density.MEDIUM;

    private SnowConfig() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("xmassnow.json");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(f)) {
            JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
            if (o.has("enabled")) {
                enabled = o.get("enabled").getAsBoolean();
            }
            if (o.has("density")) {
                density = Density.valueOf(o.get("density").getAsString());
            }
        } catch (Exception ignored) {
            // zostaja wartosci domyslne
        }
    }

    public static void save() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        o.addProperty("density", density.name());
        try {
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (IOException ignored) {
        }
    }
}
