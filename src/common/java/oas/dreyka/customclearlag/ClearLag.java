package oas.dreyka.customclearlag;

import com.google.gson.JsonObject;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.customclearlag.clean.Cleaner;
import oas.dreyka.customclearlag.config.SettingsFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The mod itself, the same on every loader: each loader only forwards its events here. */
public final class ClearLag {
    public static final String MOD_ID = "custom_clear_lag";
    public static final Logger LOGGER = LoggerFactory.getLogger("Custom Clear Lag");

    private final SettingsFile file;
    private final ScreenOpener screens;
    private Cleaner cleaner;

    public ClearLag(Path configFolder, ScreenOpener screens) {
        this.file = new SettingsFile(configFolder);
        this.screens = screens;
    }

    public void serverStarted(MinecraftServer server) {
        cleaner = new Cleaner(server, file);
    }

    public void serverTick() {
        // Some loaders tick the server once before they say it has started.
        if (cleaner != null) {
            cleaner.tick();
        }
    }

    public void serverStopping() {
        if (cleaner != null) {
            cleaner.save();
            cleaner = null;
        }
    }

    public SettingsFile file() {
        return file;
    }

    public Cleaner cleaner() {
        return cleaner;
    }

    /** Shows the settings screen to a player. False when their game does not have the mod. */
    public boolean openScreen(ServerPlayer player) {
        JsonObject values = file.settings().toJson();
        values.addProperty("stop", cleaner.isStopped());
        return screens.open(player, values.toString());
    }

    /** How a loader sends the settings, as JSON, to the screen of a player. */
    @FunctionalInterface
    public interface ScreenOpener {
        boolean open(ServerPlayer player, String settings);
    }
}
