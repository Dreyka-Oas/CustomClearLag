package oas.dreyka.customclearlag.client;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;

/** On or off, sent at each press. */
final class ToggleControl implements Control {
    private final Button button;
    private final boolean defaultValue;
    private final Consumer<Boolean> sender;
    private boolean on;

    ToggleControl(boolean on, boolean defaultValue, Consumer<Boolean> sender) {
        this.on = on;
        this.defaultValue = defaultValue;
        this.sender = sender;
        button = Button.builder(CommonComponents.optionStatus(on), pressed -> set(!this.on)).size(ConfigRow.SMALL_CONTROL, ConfigRow.CONTROL_HEIGHT).build();
    }

    private void set(boolean value) {
        on = value;
        button.setMessage(CommonComponents.optionStatus(value));
        sender.accept(value);
    }

    @Override
    public AbstractWidget widget() {
        return button;
    }

    @Override
    public void reset() {
        set(defaultValue);
    }

    /** Nothing waits to be sent, each press already was. */
    @Override
    public void send() {
    }
}
