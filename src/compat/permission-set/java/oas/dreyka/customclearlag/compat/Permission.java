package oas.dreyka.customclearlag.compat;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

/** Who may use the command, from Minecraft 1.21.11: rights are named. */
public final class Permission {
    private Permission() {
    }

    /** The game's own check and not a lambda: Minecraft 26.4 refuses a command guarded by anything else. */
    public static Predicate<CommandSourceStack> owner() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_OWNER));
    }
}
