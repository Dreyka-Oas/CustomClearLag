package oas.dreyka.customclearlag;

import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import oas.dreyka.customclearlag.clean.Cleaner;
import oas.dreyka.customclearlag.config.ClearLagOptions;
import oas.dreyka.customclearlag.config.OldSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The mod itself, the same on every loader: each loader only forwards its events here. */
public final class ClearLag {
    public static final String MOD_ID = "custom_clear_lag";
    public static final Logger LOGGER = LoggerFactory.getLogger("Custom Clear Lag");

    private Cleaner cleaner;

    public ClearLag(Path configFolder) {
        OldSettings.takeOver(configFolder);
        ClearLagOptions.COMMAND.onChange(this::commandChanged);
        ClearLagOptions.register();
    }

    public void serverStarted(MinecraftServer server) {
        cleaner = new Cleaner(server);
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

    public Cleaner cleaner() {
        return cleaner;
    }

    private void commandChanged() {
        if (cleaner != null) {
            cleaner.checkCommands();
        }
    }
}
