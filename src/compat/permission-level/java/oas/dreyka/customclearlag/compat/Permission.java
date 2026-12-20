package oas.dreyka.customclearlag.compat;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;

/** Who may use the command, up to Minecraft 1.21.10: rights are a number. */
public final class Permission {
    private static final int OWNER = 4;

    private Permission() {
    }

    public static Predicate<CommandSourceStack> owner() {
        return source -> source.hasPermission(OWNER);
    }
}
