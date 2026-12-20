package oas.dreyka.customclearlag.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import oas.dreyka.customclearlag.ClearLag;

/** Tells a client to open the settings screen, with the settings of the server as JSON. */
public record OpenScreenPayload(String settings) implements CustomPacketPayload {
    public static final Type<OpenScreenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ClearLag.MOD_ID, "open_screen"));
    public static final StreamCodec<FriendlyByteBuf, OpenScreenPayload> CODEC =
        ByteBufCodecs.STRING_UTF8.<FriendlyByteBuf>cast().map(OpenScreenPayload::new, OpenScreenPayload::settings);

    @Override
    public Type<OpenScreenPayload> type() {
        return TYPE;
    }
}
