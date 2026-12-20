package oas.dreyka.customclearlag.forge;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.command.ClearLagCommand;

/** Server events from Minecraft 1.21.6, where each event has its own bus. */
final class ServerEvents {
    private ServerEvents() {
    }

    static void listen(ClearLag mod) {
        RegisterCommandsEvent.BUS.addListener(event -> ClearLagCommand.register(event.getDispatcher(), mod));
        ServerStartedEvent.BUS.addListener(event -> mod.serverStarted(event.getServer()));
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> mod.serverTick());
        ServerStoppingEvent.BUS.addListener(event -> mod.serverStopping());
    }
}
