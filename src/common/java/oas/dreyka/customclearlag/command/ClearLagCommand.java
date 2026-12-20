package oas.dreyka.customclearlag.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.Texts;
import oas.dreyka.customclearlag.clean.Cleaner;
import oas.dreyka.customclearlag.compat.Arguments;
import oas.dreyka.customclearlag.compat.CommandCheck;
import oas.dreyka.customclearlag.compat.Permission;
import oas.dreyka.customclearlag.config.Settings;

/**
 * {@code /cclearlag}: alone it opens the settings screen. The screen sends its changes through {@code set}, so the
 * rights of this command protect the settings whichever way they are changed.
 */
public final class ClearLagCommand {
    private static final String VALUE = "value";
    private static final String OLD_STOP = "stopped";
    private static final String OLD_RESET = "restart";

    private final ClearLag mod;

    private ClearLagCommand(ClearLag mod) {
        this.mod = mod;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, ClearLag mod) {
        ClearLagCommand command = new ClearLagCommand(mod);
        dispatcher.register(Commands.literal("cclearlag")
            .requires(Permission.owner())
            .executes(command::openScreen)
            .then(Commands.literal("status").executes(command::status))
            .then(Commands.literal("now").executes(command::cleanNow))
            .then(Commands.literal("stop")
                .then(Commands.argument(VALUE, Arguments.bool())
                    .executes(context -> command.stop(context, context.getArgument(VALUE, Boolean.class)))))
            .then(Commands.literal("reset")
                .executes(command::reset)
                .then(Commands.argument(VALUE, Arguments.bool()).executes(command::reset)))
            .then(command.settings())
            // The form versions up to 1.1.0 really understood: "<stop>", or "<stop> <reset>" which only resets.
            // Its arguments need names of their own: the game merges an argument with a word of the same name.
            .then(Commands.argument(OLD_STOP, Arguments.bool())
                .executes(context -> command.stop(context, context.getArgument(OLD_STOP, Boolean.class)))
                .then(Commands.argument(OLD_RESET, Arguments.bool())
                    .executes(context -> context.getArgument(OLD_RESET, Boolean.class) ? command.reset(context) : 0))));
    }

    private LiteralArgumentBuilder<CommandSourceStack> settings() {
        return Commands.literal("set")
            .then(Commands.literal("time")
                .then(Commands.argument(VALUE, Arguments.integer(Settings.MIN_TIME, Settings.MAX_TIME))
                    .executes(context -> change(context, current().withTime(context.getArgument(VALUE, Integer.class))))))
            .then(Commands.literal("command")
                .then(Commands.argument(VALUE, Arguments.line()).executes(this::changeCommand)))
            .then(Commands.literal("show_messages")
                .then(Commands.argument(VALUE, Arguments.bool())
                    .executes(context -> change(context, current().withShowMessages(context.getArgument(VALUE, Boolean.class))))))
            .then(Commands.literal("warning_seconds")
                .then(Commands.argument(VALUE, Arguments.integer(0, Settings.MAX_WARNING))
                    .executes(context -> change(context, current().withWarningSeconds(context.getArgument(VALUE, Integer.class))))));
    }

    private int openScreen(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        return player != null && mod.openScreen(player) ? Command.SINGLE_SUCCESS : status(context);
    }

    private int status(CommandContext<CommandSourceStack> context) {
        Cleaner cleaner = mod.cleaner();
        int left = cleaner.secondsLeft();
        Component state = cleaner.isStopped() ? Texts.of("status.stopped") : Texts.of("status.next", left / 60, left % 60);
        return say(context, Texts.of("status", state, current().time(), current().command()));
    }

    private int cleanNow(CommandContext<CommandSourceStack> context) {
        mod.cleaner().clean();
        return say(context, Texts.of("command.now"));
    }

    private int stop(CommandContext<CommandSourceStack> context, boolean stopped) {
        mod.cleaner().setStopped(stopped);
        return say(context, Texts.of(stopped ? "command.stopped" : "command.started"));
    }

    private int reset(CommandContext<CommandSourceStack> context) {
        mod.cleaner().reset();
        return say(context, Texts.of("command.reset"));
    }

    /** A clean-up runs silently, so a command the game would refuse is refused here, with the reason. */
    private int changeCommand(CommandContext<CommandSourceStack> context) {
        String line = context.getArgument(VALUE, String.class);
        CommandSourceStack source = context.getSource();
        for (String command : Cleaner.commands(line)) {
            String plain = command.startsWith("/") ? command.substring(1) : command;
            try {
                CommandCheck.check(source, plain);
            } catch (CommandSyntaxException error) {
                source.sendFailure(Texts.of("command.invalid", plain, ComponentUtils.fromMessage(error.getRawMessage())));
                if (error.getContext() != null) {
                    // The place of the mistake, which the reason of the game often points to.
                    source.sendFailure(Component.literal(error.getContext()));
                }
                return 0;
            }
        }
        return change(context, current().withCommand(line));
    }

    private int change(CommandContext<CommandSourceStack> context, Settings changed) {
        mod.file().save(changed);
        return say(context, Texts.of("command.saved"));
    }

    private Settings current() {
        return mod.file().settings();
    }

    private static int say(CommandContext<CommandSourceStack> context, Component text) {
        context.getSource().sendSuccess(() -> text, false);
        return Command.SINGLE_SUCCESS;
    }
}
