package oas.dreyka.customclearlag.client;

import net.minecraft.client.gui.components.AbstractWidget;

/** What changes the value of a row. */
interface Control {
    AbstractWidget widget();

    void reset();

    /** Sends the value when it is not the one the server already has. */
    void send();

    default boolean fillsRow() {
        return false;
    }
}
