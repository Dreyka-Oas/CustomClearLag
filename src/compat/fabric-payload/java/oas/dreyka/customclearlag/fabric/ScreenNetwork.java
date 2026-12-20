package oas.dreyka.customclearlag.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.customclearlag.network.OpenScreenPayload;

/** Sends the settings to the screen of a player. */
final class ScreenNetwork {
    private ScreenNetwork() {
    }

    static void register() {
        PayloadTypes.toClient().register(OpenScreenPayload.TYPE, OpenScreenPayload.CODEC);
    }

    static boolean open(ServerPlayer player, String settings) {
        if (!ServerPlayNetworking.canSend(player, OpenScreenPayload.TYPE)) {
            return false;
        }
        ServerPlayNetworking.send(player, new OpenScreenPayload(settings));
        return true;
    }
}
