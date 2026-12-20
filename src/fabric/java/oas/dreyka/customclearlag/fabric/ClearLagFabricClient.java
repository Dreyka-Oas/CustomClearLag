package oas.dreyka.customclearlag.fabric;

import net.fabricmc.api.ClientModInitializer;

/** Entry point on a Fabric client. */
public final class ClearLagFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenNetworkClient.register();
    }
}
