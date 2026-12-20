package oas.dreyka.customclearlag.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Shows a screen: Minecraft 26.2 moved this from the game to its interface. */
public final class ScreenSwitch {
    private ScreenSwitch() {
    }

    public static void show(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }
}
