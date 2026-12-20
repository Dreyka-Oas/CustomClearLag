package oas.dreyka.customclearlag.neoforge;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.command.ClearLagCommand;

/** Entry point on NeoForge. */
@Mod(ClearLag.MOD_ID)
public final class ClearLagNeoForge {
    public ClearLagNeoForge() {
        ClearLag mod = new ClearLag(FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ClearLagCommand.register(event.getDispatcher(), mod));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> mod.serverStarted(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> mod.serverTick());
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> mod.serverStopping());
    }
}
