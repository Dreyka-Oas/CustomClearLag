package oas.dreyka.customclearlag.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.customclearlag.ClearLag;

/**
 * {@code config/oas/custom_clear_lag.json}. The file is parsed when it changes, never on every tick, so an edit made by
 * hand works without a restart and costs one date check per second.
 */
public final class SettingsFile {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /** What versions up to 1.1.0 wrote by default. It removes every entity, players included. */
    private static final String OLD_DEFAULT_COMMAND = "kill @e";

    private final Path file;
    private Settings settings = Settings.DEFAULT;
    private FileTime readAt;

    public SettingsFile(Path configFolder) {
        file = configFolder.resolve("oas").resolve(ClearLag.MOD_ID + ".json");
        if (Files.exists(file)) {
            loadOrReplace();
        } else {
            save(readOldFile(configFolder.resolve("oas_work").resolve("clear_lag.json")));
        }
    }

    public Settings settings() {
        return settings;
    }

    public void save(Settings changed) {
        settings = changed;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(changed.toJson()) + "\n");
            readAt = Files.getLastModifiedTime(file);
        } catch (IOException e) {
            ClearLag.LOGGER.error("Cannot write {}", file, e);
        }
    }

    /** Takes over what was changed by hand. A file caught half edited keeps the settings in use until it is valid. */
    public void reloadIfChanged() {
        if (!Files.exists(file)) {
            save(settings);
            return;
        }
        try {
            FileTime changedAt = Files.getLastModifiedTime(file);
            if (!changedAt.equals(readAt)) {
                readAt = changedAt;
                settings = Settings.fromJson(parse(file));
                ClearLag.LOGGER.info("Settings read again from {}", file);
            }
        } catch (IOException | RuntimeException e) {
            ClearLag.LOGGER.warn("{} is not valid, the settings in use are kept: {}", file, e.getMessage());
        }
    }

    private void loadOrReplace() {
        try {
            // Written back, so that a file made by an older version shows the settings added since.
            save(Settings.fromJson(parse(file)));
        } catch (IOException | RuntimeException e) {
            Path broken = file.resolveSibling(file.getFileName() + ".broken");
            ClearLag.LOGGER.warn("{} is not valid, it is moved to {} and replaced by the defaults", file, broken, e);
            try {
                Files.move(file, broken, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                ClearLag.LOGGER.error("Cannot move {}", file, moveError);
            }
            save(Settings.DEFAULT);
        }
    }

    /** The settings of versions up to 1.1.0, which wrote another file; that file is left as it is. */
    private static Settings readOldFile(Path oldFile) {
        if (!Files.exists(oldFile)) {
            return Settings.DEFAULT;
        }
        try {
            JsonObject json = parse(oldFile);
            Settings old = Settings.fromJson(json);
            // The very first version listed entity types (entities0, entities1...) instead of holding a command.
            List<String> kills = new ArrayList<>();
            for (int i = 0; json.has("entities" + i); i++) {
                kills.add("kill @e[type=" + json.get("entities" + i).getAsString() + "]");
            }
            ClearLag.LOGGER.info("Settings taken over from {}", oldFile);
            if (!kills.isEmpty()) {
                return old.withCommand(String.join(" && ", kills));
            }
            // Nobody chose this one, it was only never changed: it must not go on killing players.
            return old.command().equals(OLD_DEFAULT_COMMAND) ? old.withCommand(Settings.DEFAULT.command()) : old;
        } catch (IOException | RuntimeException e) {
            ClearLag.LOGGER.warn("{} is not valid, the defaults are used", oldFile, e);
            return Settings.DEFAULT;
        }
    }

    private static JsonObject parse(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
}
