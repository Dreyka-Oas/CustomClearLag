package oas.dreyka.customclearlag;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.game.Players;

/**
 * The texts of the mod in one language. Each carries its wording along with its key, so that players who join without
 * the mod read it in their own language too.
 */
public final class Texts {
    private static final Texts ENGLISH = new Texts("en_us");
    private static final Texts FRENCH = new Texts("fr_fr");

    private final JsonObject wordings;

    private Texts(String language) {
        try (InputStream in = Texts.class.getResourceAsStream("/assets/" + ClearLag.MOD_ID + "/lang/" + language + ".json")) {
            wordings = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** @param player null for the console, which reads English */
    public static Texts of(ServerPlayer player) {
        return player != null && Players.language(player).equals("fr_fr") ? FRENCH : ENGLISH;
    }

    /** Tells every player, each in their language, and the console. */
    public static void broadcast(MinecraftServer server, Function<Texts, Component> message) {
        server.sendSystemMessage(message.apply(ENGLISH));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message.apply(of(player)));
        }
    }

    public MutableComponent get(String name, Object... values) {
        String key = ClearLag.MOD_ID + "." + name;
        return Component.translatableWithFallback(key, wordings.get(key).getAsString(), values);
    }
}
