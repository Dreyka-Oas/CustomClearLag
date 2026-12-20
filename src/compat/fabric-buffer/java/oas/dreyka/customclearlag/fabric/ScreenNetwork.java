package oas.dreyka.customclearlag.fabric;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.customclearlag.ClearLag;

/** Sends the settings to the screen of a player, as a plain buffer: Minecraft 1.20.1 has no typed payloads. */
final class ScreenNetwork {
    static final ResourceLocation OPEN_SCREEN = new ResourceLocation(ClearLag.MOD_ID, "open_screen");

    private ScreenNetwork() {
    }

    /** Nothing to declare on this version. */
    static void register() {
    }

    static boolean open(ServerPlayer player, String settings) {
        if (!ServerPlayNetworking.canSend(player, OPEN_SCREEN)) {
            return false;
        }
        FriendlyByteBuf buffer = PacketByteBufs.create();
        buffer.writeUtf(settings);
        ServerPlayNetworking.send(player, OPEN_SCREEN, buffer);
        return true;
    }
}
