package oas.dreyka.customclearlag.clean;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import oas.dreyka.customclearlag.Texts;
import oas.dreyka.customclearlag.config.Settings;
import oas.dreyka.customclearlag.config.SettingsFile;

/** The countdown of a running server, and the clean-up at its end. Used on the server thread only. */
public final class Cleaner {
    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_MINUTE = 60 * TICKS_PER_SECOND;

    private final MinecraftServer server;
    private final SettingsFile file;
    private int elapsed;
    private boolean stopped;
    private int ticksToFileCheck = TICKS_PER_SECOND;

    public Cleaner(MinecraftServer server, SettingsFile file) {
        this.server = server;
        this.file = file;
        WorldState state = WorldState.load(server);
        elapsed = state.elapsedTicks();
        stopped = state.stopped();
    }

    public void tick() {
        if (--ticksToFileCheck <= 0) {
            ticksToFileCheck = TICKS_PER_SECOND;
            file.reloadIfChanged();
        }
        if (stopped) {
            return;
        }
        elapsed++;
        Settings settings = file.settings();
        int left = ticksLeft();
        if (left <= 0) {
            clean();
        } else if (settings.showMessages() && left == settings.warningSeconds() * TICKS_PER_SECOND) {
            broadcast(Texts.of("message.warning", settings.warningSeconds()));
        }
    }

    /** Runs the clean-up now and starts the countdown again. */
    public void clean() {
        elapsed = 0;
        Settings settings = file.settings();
        if (settings.showMessages()) {
            broadcast(Texts.of("message.cleaning"));
        }
        // From 0 0 0 of the overworld, as always: the selectors players wrote with a distance count from there.
        CommandSourceStack source = server.createCommandSourceStack().withPosition(Vec3.ZERO).withSuppressedOutput();
        for (String command : commands(settings.command())) {
            server.getCommands().performPrefixedCommand(source, command);
        }
    }

    public static String[] commands(String line) {
        return line.trim().split("\\s*&&\\s*");
    }

    public void reset() {
        elapsed = 0;
    }

    public void setStopped(boolean stopped) {
        this.stopped = stopped;
        save();
    }

    public boolean isStopped() {
        return stopped;
    }

    public int secondsLeft() {
        return Math.max(0, ticksLeft()) / TICKS_PER_SECOND;
    }

    public void save() {
        new WorldState(elapsed, stopped).save(server);
    }

    private int ticksLeft() {
        return file.settings().time() * TICKS_PER_MINUTE - elapsed;
    }

    private void broadcast(MutableComponent text) {
        server.getPlayerList().broadcastSystemMessage(text.withStyle(ChatFormatting.RED), false);
    }
}
