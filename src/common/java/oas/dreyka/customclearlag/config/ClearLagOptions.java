package oas.dreyka.customclearlag.config;

import java.util.List;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.oascore.api.OasConfig;
import oas.dreyka.oascore.api.OasOptions;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.api.option.list.IdKind;

/** Every setting of the mod. {@code time} and {@code command} keep the names they had in the first published versions. */
public final class ClearLagOptions {
    static final String CLEANING_CATEGORY = "cleaning";

    private static final OasOptions OPTIONS = OasConfig.define(ClearLag.MOD_ID);

    private static final OptionGroup CLEANING = OPTIONS.rules(CLEANING_CATEGORY);
    /** Minutes between two clean-ups. */
    public static final IntOption TIME = CLEANING.integer("time", 5, 1, 1440);
    public static final ChoiceOption<ItemMode> ITEM_MODE = CLEANING.choice("itemMode", ItemMode.ONLY_LISTED);
    /** Empty: every dropped item is meant, so that the mod works as soon as it is installed. */
    public static final ListOption<String> ITEMS = CLEANING.idList("items", IdKind.ITEM, List.of(), ListOption.MOST_ENTRIES);
    /** Empty: a fresh install must never remove pets or villagers. */
    public static final ListOption<String> CREATURES = CLEANING.idList("creatures", IdKind.ENTITY, List.of(), ListOption.MOST_ENTRIES);
    /** Run after the removal; several commands are separated by {@code &&}. */
    public static final TextOption COMMAND = CLEANING.text("command", "", 1024);

    private static final OptionGroup MESSAGES = OPTIONS.rules("messages");
    public static final BoolOption SHOW_MESSAGES = MESSAGES.bool("showMessages", true);
    /** Seconds between the warning and the clean-up, 0 for no warning. */
    public static final IntOption WARNING_SECONDS = MESSAGES.integer("warningSeconds", 60, 0, 600);

    private ClearLagOptions() {
    }

    public static void register() {
        OasConfig.register(OPTIONS);
    }

    /** Which dropped items a clean-up removes. */
    public enum ItemMode {
        ONLY_LISTED,
        ALL_BUT_LISTED,
        NONE
    }
}
