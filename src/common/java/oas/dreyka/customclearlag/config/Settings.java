package oas.dreyka.customclearlag.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Every setting of the mod. {@code time} and {@code command} keep the names they had in the first published versions.
 *
 * @param time           minutes between two clean-ups
 * @param command        what a clean-up runs; several commands are separated by {@code &&}
 * @param showMessages   whether players are told about the clean-ups
 * @param warningSeconds how long before a clean-up players are warned, 0 for no warning
 */
public record Settings(int time, String command, boolean showMessages, int warningSeconds) {
    public static final int MIN_TIME = 1;
    public static final int MAX_TIME = 1440;
    public static final int MAX_WARNING = 600;

    /** Dropped items only: a fresh install must never remove players, pets or villagers. */
    public static final Settings DEFAULT = new Settings(5, "kill @e[type=minecraft:item]", true, 60);

    public Settings {
        time = clamp(time, MIN_TIME, MAX_TIME);
        warningSeconds = clamp(warningSeconds, 0, MAX_WARNING);
        if (command.isBlank()) {
            command = DEFAULT.command;
        }
    }

    public Settings withTime(int value) {
        return new Settings(value, command, showMessages, warningSeconds);
    }

    public Settings withCommand(String value) {
        return new Settings(time, value, showMessages, warningSeconds);
    }

    public Settings withShowMessages(boolean value) {
        return new Settings(time, command, value, warningSeconds);
    }

    public Settings withWarningSeconds(int value) {
        return new Settings(time, command, showMessages, value);
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("time", time);
        json.addProperty("command", command);
        json.addProperty("show_messages", showMessages);
        json.addProperty("warning_seconds", warningSeconds);
        return json;
    }

    /** A missing key takes its default. A value of the wrong kind throws, as a broken file does. */
    public static Settings fromJson(JsonObject json) {
        JsonElement time = json.get("time");
        JsonElement command = json.get("command");
        JsonElement showMessages = json.get("show_messages");
        JsonElement warningSeconds = json.get("warning_seconds");
        return new Settings(
            time == null ? DEFAULT.time : time.getAsInt(),
            command == null ? DEFAULT.command : command.getAsString(),
            showMessages == null ? DEFAULT.showMessages : showMessages.getAsBoolean(),
            warningSeconds == null ? DEFAULT.warningSeconds : warningSeconds.getAsInt());
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
