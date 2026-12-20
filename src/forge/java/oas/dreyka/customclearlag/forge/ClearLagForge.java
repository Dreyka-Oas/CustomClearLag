package oas.dreyka.customclearlag.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import oas.dreyka.customclearlag.ClearLag;

/** Entry point on Forge. */
@Mod(ClearLag.MOD_ID)
public final class ClearLagForge {
    public ClearLagForge() {
        ScreenNetwork.register();
        ServerEvents.listen(new ClearLag(FMLPaths.CONFIGDIR.get(), ScreenNetwork::open));
    }
}
