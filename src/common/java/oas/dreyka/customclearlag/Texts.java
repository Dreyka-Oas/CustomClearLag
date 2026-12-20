package oas.dreyka.customclearlag;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The texts of the mod. Each carries its English wording, for the players who join without the mod. */
public final class Texts {
    private static final JsonObject ENGLISH = readEnglish();

    private Texts() {
    }

    public static MutableComponent of(String name, Object... values) {
        String key = ClearLag.MOD_ID + "." + name;
        return Component.translatableWithFallback(key, ENGLISH.get(key).getAsString(), values);
    }

    private static JsonObject readEnglish() {
        try (InputStream in = Texts.class.getResourceAsStream("/assets/" + ClearLag.MOD_ID + "/lang/en_us.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
