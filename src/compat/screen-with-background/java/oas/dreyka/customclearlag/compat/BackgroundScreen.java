package oas.dreyka.customclearlag.compat;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Since Minecraft 1.20.2 the game draws the background of a screen by itself. */
public abstract class BackgroundScreen extends Screen {
    protected BackgroundScreen(Component title) {
        super(title);
    }
}
