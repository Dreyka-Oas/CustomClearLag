package oas.dreyka.customclearlag.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import oas.dreyka.customclearlag.ClearLag;
import oas.dreyka.customclearlag.client.ConfigScreen;
import oas.dreyka.customclearlag.command.ClearLagCommand;
import oas.dreyka.customclearlag.network.OpenScreenPayload;

/** Entry point on NeoForge. */
@Mod(ClearLag.MOD_ID)
public final class ClearLagNeoForge {
    public ClearLagNeoForge(IEventBus modBus) {
        modBus.addListener(ClearLagNeoForge::registerPayloads);
        ClearLag mod = new ClearLag(FMLPaths.CONFIGDIR.get(), ClearLagNeoForge::openScreen);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ClearLagCommand.register(event.getDispatcher(), mod));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> mod.serverStarted(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> mod.serverTick());
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> mod.serverStopping());
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Optional: players without the mod may still join. The handler only ever runs on a client, so the screen class is
        // never loaded on a dedicated server.
        event.registrar("1").optional()
            .playToClient(OpenScreenPayload.TYPE, OpenScreenPayload.CODEC, (payload, context) -> ConfigScreen.open(payload.settings()));
    }

    private static boolean openScreen(ServerPlayer player, String settings) {
        if (!player.connection.hasChannel(OpenScreenPayload.TYPE)) {
            return false;
        }
        PacketDistributor.sendToPlayer(player, new OpenScreenPayload(settings));
        return true;
    }
}
