package oas.dreyka.customclearlag.forge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.client.ConfigScreen;

/** Sends the settings to the screen of a player. */
final class ScreenNetwork {
    // Optional: players without the mod may still join.
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(ClearLag.MOD_ID + ":open_screen").optional().simpleChannel()
        .play().clientbound()
        // Only ever runs on a client, so a dedicated server never loads the screen class.
        .addMain(String.class, ByteBufCodecs.STRING_UTF8.<RegistryFriendlyByteBuf>cast(), (settings, context) -> ConfigScreen.open(settings))
        .build();

    private ScreenNetwork() {
    }

    /** Loads this class, hence the channel, while channels may still be declared. */
    static void register() {
    }

    static boolean open(ServerPlayer player, String settings) {
        if (!CHANNEL.isRemotePresent(player.connection.getConnection())) {
            return false;
        }
        CHANNEL.send(settings, PacketDistributor.PLAYER.with(player));
        return true;
    }
}
