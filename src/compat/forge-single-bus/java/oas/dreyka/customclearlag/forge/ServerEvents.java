package oas.dreyka.customclearlag.forge;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.command.ClearLagCommand;

/** Server events up to Minecraft 1.21.5, all on one bus. */
final class ServerEvents {
    private ServerEvents() {
    }

    static void listen(ClearLag mod) {
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ClearLagCommand.register(event.getDispatcher(), mod));
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> mod.serverStarted(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            // The same event is sent at the start and at the end of a tick.
            if (event.phase == TickEvent.Phase.END) {
                mod.serverTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> mod.serverStopping());
    }
}
