package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

/** The kinds of value a command takes, up to Minecraft 26.3. */
public final class Arguments {
    private Arguments() {
    }

    public static ArgumentType<Boolean> bool() {
        return BoolArgumentType.bool();
    }

    public static ArgumentType<Integer> integer(int min, int max) {
        return IntegerArgumentType.integer(min, max);
    }

    /** All the rest of the line. */
    public static ArgumentType<String> line() {
        return StringArgumentType.greedyString();
    }
}
