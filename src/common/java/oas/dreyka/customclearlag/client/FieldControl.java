package oas.dreyka.customclearlag.client;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** A number or a text, checked then sent when the player leaves it. */
final class FieldControl implements Control {
    /** Longest command line every supported version lets a client send, less "cclearlag set command ". */
    private static final int MAX_LENGTH = 230;

    private final EditBox box;
    private final boolean fillsRow;
    private final String defaultValue;
    private final UnaryOperator<String> check;
    private final Consumer<String> sender;
    private String sent;

    /** @param width 0 to take all the room left by the name */
    FieldControl(Font font, int width, String value, String defaultValue, UnaryOperator<String> check, Consumer<String> sender) {
        this.fillsRow = width == 0;
        this.defaultValue = defaultValue;
        this.check = check;
        this.sender = sender;
        box = new EditBox(font, 0, 0, width, ConfigRow.CONTROL_HEIGHT, Component.empty());
        box.setMaxLength(MAX_LENGTH);
        show(value);
        sent = value;
    }

    private void show(String value) {
        box.setValue(value);
        // Long values are read from their start.
        box.setCursorPosition(0);
        box.setHighlightPos(0);
    }

    @Override
    public AbstractWidget widget() {
        return box;
    }

    @Override
    public void reset() {
        show(defaultValue);
        send();
    }

    @Override
    public void send() {
        if (box.getValue().equals(sent)) {
            return;
        }
        String checked = check.apply(box.getValue());
        // Nothing usable was typed: the value the server has comes back.
        show(checked.isEmpty() ? sent : checked);
        if (!box.getValue().equals(sent)) {
            sent = box.getValue();
            sender.accept(sent);
        }
    }

    @Override
    public boolean fillsRow() {
        return fillsRow;
    }
}
