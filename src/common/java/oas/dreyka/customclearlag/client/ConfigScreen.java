package oas.dreyka.customclearlag.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.network.chat.Component;
import oas.dreyka.customclearlag.Texts;
import oas.dreyka.customclearlag.compat.BackgroundScreen;
import oas.dreyka.customclearlag.compat.ScreenSwitch;
import oas.dreyka.customclearlag.config.Settings;

/**
 * The settings screen, laid out like those of the other Oas mods: a search field across the top, the categories down
 * the left, one row per setting on the right. There is no save button, every change leaves as a command.
 */
public final class ConfigScreen extends BackgroundScreen {
    private static final int MARGIN = 20;
    private static final int TITLE_Y = 14;
    private static final int SEARCH_Y = 28;
    private static final int SEARCH_HEIGHT = 16;
    private static final int LIST_Y = 54;
    private static final int CATEGORY_WIDTH = 90;
    private static final int CATEGORY_GAP = 2;
    private static final int GAP = 8;
    private static final List<String> CATEGORIES = List.of("cleaning", "messages");

    private final Settings settings;
    private final boolean stopped;
    private final List<ConfigRow> rows = new ArrayList<>();
    private final List<Button> categoryButtons = new ArrayList<>();
    private String category = CATEGORIES.get(0);
    private String query = "";

    private ConfigScreen(JsonObject values) {
        super(Texts.of("screen.title"));
        settings = Settings.fromJson(values);
        stopped = values.get("stop").getAsBoolean();
    }

    /** Called on the client thread with what the server sent. */
    public static void open(String values) {
        ScreenSwitch.show(new ConfigScreen(JsonParser.parseString(values).getAsJsonObject()));
    }

    @Override
    protected void init() {
        // Kept when the window changes size, so a value being typed is not lost.
        if (rows.isEmpty()) {
            createRows();
        }
        int titleWidth = font.width(title);
        addRenderableWidget(new StringWidget((width - titleWidth) / 2, TITLE_Y, titleWidth, font.lineHeight, title, font));

        Component hint = Texts.of("screen.search");
        EditBox search = new EditBox(font, MARGIN, SEARCH_Y, width - MARGIN * 2, SEARCH_HEIGHT, hint);
        search.setHint(hint);
        search.setValue(query);
        search.setResponder(text -> {
            query = text.toLowerCase(Locale.ROOT).trim();
            refresh();
        });
        addRenderableWidget(search);

        categoryButtons.clear();
        int y = LIST_Y;
        for (String name : CATEGORIES) {
            categoryButtons.add(addRenderableWidget(Button.builder(Texts.of("category." + name), button -> {
                category = name;
                refresh();
            }).bounds(MARGIN, y, CATEGORY_WIDTH, ConfigRow.CONTROL_HEIGHT).build()));
            y += ConfigRow.CONTROL_HEIGHT + CATEGORY_GAP;
        }
        refresh();
    }

    private void createRows() {
        Settings defaults = Settings.DEFAULT;
        // The command behind this row says "stop", a player reads the opposite: "automatic clean-up".
        rows.add(ConfigRow.toggle(font, "cleaning", "automatic", !stopped, true, on -> send("stop " + !on)));
        rows.add(ConfigRow.number(font, "cleaning", "time", settings.time(), defaults.time(), Settings.MIN_TIME, Settings.MAX_TIME, this::sendSetting));
        rows.add(ConfigRow.text(font, "cleaning", "command", settings.command(), defaults.command(), this::sendSetting));
        rows.add(ConfigRow.toggle(font, "messages", "show_messages", settings.showMessages(), defaults.showMessages(),
            on -> sendSetting("show_messages", String.valueOf(on))));
        rows.add(ConfigRow.number(font, "messages", "warning_seconds", settings.warningSeconds(), defaults.warningSeconds(), 0, Settings.MAX_WARNING,
            this::sendSetting));
    }

    /** Shows the rows of the chosen category, or those found by the search, whatever their category. */
    private void refresh() {
        for (int i = 0; i < CATEGORIES.size(); i++) {
            categoryButtons.get(i).active = !query.isEmpty() || !CATEGORIES.get(i).equals(category);
        }
        int left = MARGIN + CATEGORY_WIDTH + GAP;
        int y = LIST_Y;
        for (ConfigRow row : rows) {
            row.widgets().forEach(this::removeWidget);
            if (query.isEmpty() ? row.category().equals(category) : row.matches(query)) {
                row.place(left, y, width - MARGIN - left);
                row.widgets().forEach(this::addRenderableWidget);
                y += ConfigRow.HEIGHT;
            } else {
                row.leave();
            }
        }
    }

    @Override
    public void tick() {
        rows.forEach(ConfigRow::sendIfLeft);
    }

    /** A value typed just before Escape is sent too. */
    @Override
    public void removed() {
        rows.forEach(ConfigRow::sendIfChanged);
    }

    private void sendSetting(String name, String value) {
        send("set " + name + " " + value);
    }

    private void send(String command) {
        // No connection left when the screen is closed by a disconnection.
        if (minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand("cclearlag " + command);
        }
    }
}
