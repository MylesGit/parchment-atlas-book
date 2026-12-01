package io.github.mylesgit.parchmentatlas.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Compile-time stand-in for Parchment Atlas's map screen. Never packaged; the real class is used at runtime.
 */
public class AtlasScreen extends Screen {
	public AtlasScreen() {
		super(Component.empty());
	}
}
