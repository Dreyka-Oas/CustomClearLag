package oas.dreyka.customclearlag.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.command.ClearLagCommand;

/** Entry point on Fabric. */
public final class ClearLagFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ScreenNetwork.register();
        ClearLag mod = new ClearLag(FabricLoader.getInstance().getConfigDir(), ScreenNetwork::open);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> ClearLagCommand.register(dispatcher, mod));
        ServerLifecycleEvents.SERVER_STARTED.register(mod::serverStarted);
        ServerTickEvents.END_SERVER_TICK.register(server -> mod.serverTick());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> mod.serverStopping());
    }
}
