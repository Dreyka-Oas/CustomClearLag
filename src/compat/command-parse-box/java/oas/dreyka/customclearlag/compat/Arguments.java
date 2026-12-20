package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.BooleanArgument;

/** The kinds of value a command takes, from Minecraft 26.4, which refuses those of Brigadier. */
public final class Arguments {
    private Arguments() {
    }

    public static ArgumentType<Boolean> bool() {
        return BooleanArgument.bool();
    }
}
