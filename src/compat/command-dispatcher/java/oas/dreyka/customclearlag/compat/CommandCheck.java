package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** Tells whether the game accepts a command, up to Minecraft 26.3. */
public final class CommandCheck {
    private CommandCheck() {
    }

    /** @throws CommandSyntaxException what is wrong with the command */
    public static void check(CommandSourceStack source, String command) throws CommandSyntaxException {
        CommandSyntaxException error = Commands.getParseException(source.getServer().getCommands().getDispatcher().parse(command, source));
        if (error != null) {
            throw error;
        }
    }
}
