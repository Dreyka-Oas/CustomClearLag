package oas.dreyka.customclearlag.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.config.ClearLagOptions.ItemMode;

/**
 * Takes over {@code config/oas_work/clear_lag.json}, the settings of versions up to 1.1.0, the first time this version
 * starts. The old file is left as it is.
 */
public final class OldSettings {
    private static final String DROPPED_ITEM = "minecraft:item";

    /** Commands that only meant "remove the dropped items", or were never changed: the first one also killed players. */
    private static final Set<String> REPLACED = Set.of("", "kill @e", "kill @e[type=item]", "kill @e[type=minecraft:item]");

    private OldSettings() {
    }

    public static void takeOver(Path configFolder) {
        Path oldFile = configFolder.resolve("oas_work").resolve("clear_lag.json");
        Path newFile = configFolder.resolve("oas").resolve(ClearLag.MOD_ID).resolve(ClearLag.MOD_ID + ".json");
        if (!Files.exists(oldFile) || Files.exists(newFile)) {
            return;
        }
        try {
            JsonObject old = JsonParser.parseString(Files.readString(oldFile)).getAsJsonObject();
            JsonObject root = new JsonObject();
            root.add(ClearLagOptions.CLEANING_CATEGORY, cleaning(old));
            Files.createDirectories(newFile.getParent());
            Files.writeString(newFile, new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root) + "\n");
            ClearLag.LOGGER.info("Settings taken over from {}", oldFile);
        } catch (IOException | RuntimeException e) {
            ClearLag.LOGGER.warn("{} cannot be taken over, the defaults are used", oldFile, e);
        }
    }

    /** Only what the old settings removed is still removed. */
    static JsonObject cleaning(JsonObject old) {
        JsonObject cleaning = new JsonObject();
        if (old.has("time")) {
            cleaning.add(ClearLagOptions.TIME.key(), old.get("time"));
        }
        // The very first version listed entity types (entities0, entities1...) instead of holding a command.
        if (old.has("entities0")) {
            addEntities(cleaning, old);
            return cleaning;
        }
        JsonElement command = old.get("command");
        String line = command == null ? "" : command.getAsString().trim();
        if (!REPLACED.contains(line)) {
            cleaning.addProperty(ClearLagOptions.COMMAND.key(), line);
            addItemMode(cleaning, ItemMode.NONE);
        }
        return cleaning;
    }

    private static void addEntities(JsonObject cleaning, JsonObject old) {
        JsonArray creatures = new JsonArray();
        boolean items = false;
        for (int i = 0; old.has("entities" + i); i++) {
            String name = old.get("entities" + i).getAsString().trim();
            String id = name.contains(":") ? name : "minecraft:" + name;
            if (id.equals(DROPPED_ITEM)) {
                items = true;
            } else {
                creatures.add(id);
            }
        }
        cleaning.add(ClearLagOptions.CREATURES.key(), creatures);
        addItemMode(cleaning, items ? ItemMode.ONLY_LISTED : ItemMode.NONE);
    }

    private static void addItemMode(JsonObject cleaning, ItemMode mode) {
        cleaning.addProperty(ClearLagOptions.ITEM_MODE.key(), mode.name().toLowerCase(Locale.ROOT));
    }
}
