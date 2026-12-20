package oas.dreyka.customclearlag.forge;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.client.ConfigScreen;

/** Sends the settings to the screen of a player, with the channels of Forge for Minecraft 1.20.1. */
final class ScreenNetwork {
    private static final String VERSION = "1";
    // Any version of the other side is fine, none included: players without the mod may still join.
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ClearLag.MOD_ID, "open_screen"), () -> VERSION, version -> true, version -> true);

    private ScreenNetwork() {
    }

    static void register() {
        CHANNEL.registerMessage(0, String.class, (settings, buffer) -> buffer.writeUtf(settings), FriendlyByteBuf::readUtf,
            (settings, context) -> {
                // Only ever runs on a client, so a dedicated server never loads the screen class.
                context.get().enqueueWork(() -> ConfigScreen.open(settings));
                context.get().setPacketHandled(true);
            }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static boolean open(ServerPlayer player, String settings) {
        if (!CHANNEL.isRemotePresent(player.connection.connection)) {
            return false;
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), settings);
        return true;
    }
}
