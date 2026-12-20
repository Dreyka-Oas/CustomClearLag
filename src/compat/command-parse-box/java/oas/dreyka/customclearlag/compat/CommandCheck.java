package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;

/** Tells whether the game accepts a command, from Minecraft 26.4, which hides its command dispatcher. */
public final class CommandCheck {
    private CommandCheck() {
    }

    /** @throws CommandSyntaxException what is wrong with the command */
    public static void check(CommandSourceStack source, String command) throws CommandSyntaxException {
        source.getServer().getCommands().parseBox().parse(command, ParseContext.of(source)).unpack();
    }
}
