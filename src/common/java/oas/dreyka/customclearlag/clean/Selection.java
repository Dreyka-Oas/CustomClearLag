package oas.dreyka.customclearlag.clean;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import oas.dreyka.customclearlag.config.ClearLagOptions.ItemMode;

/**
 * What a clean-up removes. The names are turned into game objects once, so that looking at an entity costs one set
 * lookup. A name the game does not know, left by a mod since removed, is skipped.
 */
final class Selection {
    /** Never removed, even when written in the file by hand. By name: its constant moved between versions. */
    private static final String PLAYER = "minecraft:player";

    private final Set<Item> items = new HashSet<>();
    private final Set<EntityType<?>> creatures = new HashSet<>();
    private final ItemMode mode;

    /**
     * @param itemNames     the items the mode speaks of, none of them: every dropped item goes
     * @param creatureNames the only creatures removed
     */
    Selection(ItemMode mode, Collection<String> itemNames, Collection<String> creatureNames) {
        Set<String> wantedItems = Set.copyOf(itemNames);
        Set<String> wantedCreatures = Set.copyOf(creatureNames);
        for (Item item : BuiltInRegistries.ITEM) {
            if (wantedItems.contains(BuiltInRegistries.ITEM.getKey(item).toString())) {
                items.add(item);
            }
        }
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            if (!name.equals(PLAYER) && wantedCreatures.contains(name)) {
                creatures.add(type);
            }
        }
        // Judged on what was asked, not on what was found: a list of unknown items must not mean "every item".
        this.mode = mode == ItemMode.ONLY_LISTED && wantedItems.isEmpty() ? ItemMode.ALL_BUT_LISTED : mode;
    }

    boolean removes(Entity entity) {
        if (entity instanceof ItemEntity dropped) {
            return switch (mode) {
                case ONLY_LISTED -> items.contains(dropped.getItem().getItem());
                case ALL_BUT_LISTED -> !items.contains(dropped.getItem().getItem());
                case NONE -> false;
            };
        }
        // A creature someone named is a pet or a decoration.
        return creatures.contains(entity.getType()) && !entity.hasCustomName();
    }
}
