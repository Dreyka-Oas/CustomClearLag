package oas.dreyka.customclearlag.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.Texts;
import oas.dreyka.customclearlag.clean.Cleaner;
import oas.dreyka.customclearlag.compat.Arguments;
import oas.dreyka.customclearlag.compat.Permission;
import oas.dreyka.customclearlag.config.ClearLagOptions;

/** {@code /cclearlag}: the countdown and the clean-up. The settings have a screen of their own, {@code /oas}. */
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
            .executes(command::status)
            .then(Commands.literal("status").executes(command::status))
            .then(Commands.literal("now").executes(command::cleanNow))
            .then(Commands.literal("stop")
                .then(Commands.argument(VALUE, Arguments.bool())
                    .executes(context -> command.stop(context, context.getArgument(VALUE, Boolean.class)))))
            .then(Commands.literal("reset")
                .executes(command::reset)
                .then(Commands.argument(VALUE, Arguments.bool()).executes(command::reset)))
            // The form versions up to 1.1.0 really understood: "<stop>", or "<stop> <reset>" which only resets.
            // Its arguments need names of their own: the game merges an argument with a word of the same name.
            .then(Commands.argument(OLD_STOP, Arguments.bool())
                .executes(context -> command.stop(context, context.getArgument(OLD_STOP, Boolean.class)))
                .then(Commands.argument(OLD_RESET, Arguments.bool())
                    .executes(context -> context.getArgument(OLD_RESET, Boolean.class) ? command.reset(context) : 0))));
    }

    private int status(CommandContext<CommandSourceStack> context) {
        Cleaner cleaner = mod.cleaner();
        Texts texts = texts(context);
        int left = cleaner.secondsLeft();
        Component state = cleaner.isStopped() ? texts.get("status.stopped") : texts.get("status.next", left / 60, left % 60);
        return say(context, texts.get("status", state, ClearLagOptions.TIME.get(), "/oas " + ClearLag.MOD_ID));
    }

    private int cleanNow(CommandContext<CommandSourceStack> context) {
        return say(context, texts(context).get("command.now", mod.cleaner().clean()));
    }

    private int stop(CommandContext<CommandSourceStack> context, boolean stopped) {
        mod.cleaner().setStopped(stopped);
        return say(context, texts(context).get(stopped ? "command.stopped" : "command.started"));
    }

    private int reset(CommandContext<CommandSourceStack> context) {
        mod.cleaner().reset();
        return say(context, texts(context).get("command.reset"));
    }

    private static Texts texts(CommandContext<CommandSourceStack> context) {
        return Texts.of(context.getSource().getPlayer());
    }

    private static int say(CommandContext<CommandSourceStack> context, Component text) {
        context.getSource().sendSuccess(() -> text, false);
        return Command.SINGLE_SUCCESS;
    }
}
