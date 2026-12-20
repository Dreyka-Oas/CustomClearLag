package oas.dreyka.customclearlag.clean;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.Texts;
import oas.dreyka.customclearlag.compat.CommandCheck;
import oas.dreyka.customclearlag.config.ClearLagOptions;
import oas.dreyka.customclearlag.config.ClearLagOptions.ItemMode;
import oas.dreyka.oascore.game.Players;

/** The countdown of a running server, and the clean-up at its end. Used on the server thread only. */
public final class Cleaner {
    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_MINUTE = 60 * TICKS_PER_SECOND;

    private final MinecraftServer server;
    private int elapsed;
    private boolean stopped;

    public Cleaner(MinecraftServer server) {
        this.server = server;
        WorldState state = WorldState.load(server);
        elapsed = state.elapsedTicks();
        stopped = state.stopped();
    }

    public void tick() {
        if (stopped) {
            return;
        }
        elapsed++;
        int left = ticksLeft();
        if (left <= 0) {
            clean();
        } else if (ClearLagOptions.SHOW_MESSAGES.get() && left == ClearLagOptions.WARNING_SECONDS.get() * TICKS_PER_SECOND) {
            broadcast("message.warning", ClearLagOptions.WARNING_SECONDS.get());
        }
    }

    /**
     * Runs the clean-up now and starts the countdown again.
     *
     * @return how many items and creatures were removed, without those the command removed
     */
    public int clean() {
        elapsed = 0;
        if (ClearLagOptions.SHOW_MESSAGES.get()) {
            broadcast("message.cleaning");
        }
        ItemMode mode = ClearLagOptions.ITEM_MODE.get();
        int removed = Sweeper.sweep(server, new Selection(mode, ClearLagOptions.ITEMS.get(), ClearLagOptions.CREATURES.get()));
        for (String command : commands()) {
            server.getCommands().performPrefixedCommand(commandSource().withSuppressedOutput(), command);
        }
        return removed;
    }

    /** A clean-up runs silently, so a command the game would refuse is told to the operators as soon as it is written. */
    public void checkCommands() {
        for (String command : commands()) {
            try {
                CommandCheck.check(commandSource(), command);
            } catch (CommandSyntaxException error) {
                Component reason = ComponentUtils.fromMessage(error.getRawMessage());
                ClearLag.LOGGER.warn("The game refuses the command \"{}\": {}", command, reason.getString());
                server.getPlayerList().getPlayers().stream().filter(Players::isOperator).forEach(operator -> operator.sendSystemMessage(
                    Texts.of(operator).get("command.invalid", command, reason).withStyle(ChatFormatting.RED)));
            }
        }
    }

    /** From 0 0 0 of the overworld, as always: the selectors players wrote with a distance count from there. */
    private CommandSourceStack commandSource() {
        return server.createCommandSourceStack().withPosition(Vec3.ZERO);
    }

    private static List<String> commands() {
        return Stream.of(ClearLagOptions.COMMAND.get().split("&&")).map(String::trim)
            .map(command -> command.startsWith("/") ? command.substring(1) : command)
            .filter(command -> !command.isEmpty()).toList();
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
        return ClearLagOptions.TIME.get() * TICKS_PER_MINUTE - elapsed;
    }

    private void broadcast(String name, Object... values) {
        Texts.broadcast(server, texts -> texts.get(name, values).withStyle(ChatFormatting.RED));
    }
}
