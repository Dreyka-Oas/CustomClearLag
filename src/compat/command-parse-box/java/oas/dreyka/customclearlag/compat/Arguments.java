package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;

/** The kinds of value a command takes, from Minecraft 26.4, which refuses those of Brigadier. */
public final class Arguments {
    private Arguments() {
    }

    public static ArgumentType<Boolean> bool() {
        return BooleanArgument.bool();
    }

    public static ArgumentType<Integer> integer(int min, int max) {
        return IntegerArgument.integer(min, max);
    }

    /** All the rest of the line. */
    public static ArgumentType<String> line() {
        return StringArgument.greedyString();
    }
}
