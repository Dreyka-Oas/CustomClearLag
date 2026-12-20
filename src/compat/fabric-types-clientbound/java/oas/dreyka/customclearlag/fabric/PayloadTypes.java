package oas.dreyka.customclearlag.fabric;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;

/** Where payloads for the client are declared: Fabric API renamed it in Minecraft 26.1. */
final class PayloadTypes {
    private PayloadTypes() {
    }

    static PayloadTypeRegistry<RegistryFriendlyByteBuf> toClient() {
        return PayloadTypeRegistry.clientboundPlay();
    }
}
