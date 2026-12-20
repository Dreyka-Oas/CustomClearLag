package oas.dreyka.customclearlag.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.customclearlag.client.ConfigScreen;

/** Opens the settings screen when the server asks for it. */
final class ScreenNetworkClient {
    private ScreenNetworkClient() {
    }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ScreenNetwork.OPEN_SCREEN, (client, listener, buffer, sender) -> {
            // Read here, on the network thread: the buffer is freed as soon as this method ends.
            String settings = buffer.readUtf();
            client.execute(() -> ConfigScreen.open(settings));
        });
    }
}
