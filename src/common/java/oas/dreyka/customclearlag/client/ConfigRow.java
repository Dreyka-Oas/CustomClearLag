package oas.dreyka.customclearlag.client;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.customclearlag.Texts;

/** One setting on one line: its name, the values it accepts, the control that changes it and the one that resets it. */
final class ConfigRow {
    static final int HEIGHT = 22;
    static final int CONTROL_HEIGHT = 20;
    static final int SMALL_CONTROL = 68;
    private static final int GAP = 4;

    private final String category;
    private final Component name;
    private final StringWidget label;
    private final StringWidget hint;
    private final Control control;
    private final Button reset;

    private ConfigRow(Font font, String category, String setting, Component range, Control control, String defaultValue) {
        this.category = category;
        this.name = Texts.of("setting." + setting);
        this.control = control;
        Tooltip description = Tooltip.create(Texts.of("setting." + setting + ".description"));
        label = new StringWidget(0, 0, font.width(name), CONTROL_HEIGHT, name, font);
        label.setTooltip(description);
        hint = new StringWidget(0, 0, font.width(range), CONTROL_HEIGHT, range, font);
        control.widget().setTooltip(description);
        reset = Button.builder(Component.literal("\u21BA"), button -> control.reset())
            .bounds(0, 0, CONTROL_HEIGHT, CONTROL_HEIGHT)
            .tooltip(Tooltip.create(Texts.of("screen.reset", defaultValue)))
            .build();
    }

    static ConfigRow toggle(Font font, String category, String setting, boolean value, boolean defaultValue, Consumer<Boolean> send) {
        return new ConfigRow(font, category, setting, Component.empty(), new ToggleControl(value, defaultValue, send),
            CommonComponents.optionStatus(defaultValue).getString());
    }

    static ConfigRow number(Font font, String category, String setting, int value, int defaultValue, int min, int max, BiConsumer<String, String> send) {
        Component range = Texts.of("screen.range", min, max).withStyle(ChatFormatting.GRAY);
        UnaryOperator<String> clamp = typed -> {
            try {
                return String.valueOf(Math.max(min, Math.min(max, Long.parseLong(typed.trim()))));
            } catch (NumberFormatException e) {
                return "";
            }
        };
        Control field = new FieldControl(font, SMALL_CONTROL, String.valueOf(value), String.valueOf(defaultValue), clamp, typed -> send.accept(setting, typed));
        return new ConfigRow(font, category, setting, range, field, String.valueOf(defaultValue));
    }

    static ConfigRow text(Font font, String category, String setting, String value, String defaultValue, BiConsumer<String, String> send) {
        Control field = new FieldControl(font, 0, value, defaultValue, String::trim, typed -> send.accept(setting, typed));
        return new ConfigRow(font, category, setting, Component.empty(), field, defaultValue);
    }

    String category() {
        return category;
    }

    boolean matches(String query) {
        return name.getString().toLowerCase(Locale.ROOT).contains(query);
    }

    List<AbstractWidget> widgets() {
        return List.of(label, hint, control.widget(), reset);
    }

    /** A row taken off the screen must not look as if it were still being typed in: its value would never be sent. */
    void leave() {
        control.widget().setFocused(false);
    }

    /** Placed from the right edge, so the controls line up whatever the length of the names. */
    void place(int x, int y, int width) {
        label.setPosition(x, y);
        reset.setPosition(x + width - CONTROL_HEIGHT, y);
        AbstractWidget widget = control.widget();
        if (control.fillsRow()) {
            widget.setWidth(width - label.getWidth() - CONTROL_HEIGHT - GAP * 3);
        }
        widget.setPosition(reset.getX() - GAP - widget.getWidth(), y);
        hint.setPosition(widget.getX() - GAP - hint.getWidth(), y);
    }

    /** Sends what was typed once the field is left: a half-typed command must never be the one a clean-up runs. */
    void sendIfLeft() {
        if (!control.widget().isFocused()) {
            control.send();
        }
    }

    void sendIfChanged() {
        control.send();
    }
}
