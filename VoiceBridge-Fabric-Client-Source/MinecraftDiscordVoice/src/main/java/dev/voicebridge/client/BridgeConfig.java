package dev.voicebridge.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BridgeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("voicebridge.json");
    public static Config CONFIG = new Config();

    private BridgeConfig() {}

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Config loaded = GSON.fromJson(reader, Config.class);
                    if (loaded != null) CONFIG = loaded;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            VoiceBridgeClient.LOGGER.error("Could not load voicebridge.json; using defaults.", e);
            CONFIG = new Config();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(CONFIG, writer);
            }
        } catch (Exception e) {
            VoiceBridgeClient.LOGGER.error("Could not save voicebridge.json.", e);
        }
    }

    public static boolean isAllowed(String username) {
        return CONFIG.players.stream().anyMatch(p -> p.equalsIgnoreCase(username));
    }

    public static final class Config {
        public boolean enabled = true;
        public String websocketUri = "ws://127.0.0.1:8765";
        public String sharedSecret = "CHANGE_THIS_TO_A_LONG_RANDOM_SECRET";
        public int maxMessageLength = 300;
        public List<String> players = new ArrayList<>(List.of("YourMinecraftName", "FriendMinecraftName"));
    }
}
