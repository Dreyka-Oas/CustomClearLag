package oas.dreyka.customclearlag.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.customclearlag.client.ConfigScreen;
import oas.dreyka.customclearlag.network.OpenScreenPayload;

/** Opens the settings screen when the server asks for it. */
final class ScreenNetworkClient {
    private ScreenNetworkClient() {
    }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(OpenScreenPayload.TYPE, (payload, context) -> ConfigScreen.open(payload.settings()));
    }
}
