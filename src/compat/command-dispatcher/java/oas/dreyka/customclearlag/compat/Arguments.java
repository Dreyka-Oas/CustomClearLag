package oas.dreyka.customclearlag.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;

/** The kinds of value a command takes, up to Minecraft 26.3. */
public final class Arguments {
    private Arguments() {
    }

    public static ArgumentType<Boolean> bool() {
        return BoolArgumentType.bool();
    }
}
