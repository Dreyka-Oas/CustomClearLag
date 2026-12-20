package oas.dreyka.customclearlag.clean;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Removes the selected entities from every loaded place of every dimension. Used on the server thread only. */
final class Sweeper {
    private Sweeper() {
    }

    /** @return how many were removed */
    static int sweep(MinecraftServer server, Selection selection) {
        // Listed first: the game does not allow removing an entity while its list is being read.
        List<Entity> found = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (selection.removes(entity)) {
                    found.add(entity);
                }
            }
        }
        found.forEach(Entity::discard);
        return found.size();
    }
}
