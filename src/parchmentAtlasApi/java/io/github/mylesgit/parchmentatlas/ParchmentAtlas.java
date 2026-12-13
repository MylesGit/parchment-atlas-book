package io.github.mylesgit.parchmentatlas;

import net.minecraft.client.KeyMapping;

/**
 * Compile-time stand-in for Parchment Atlas's client entrypoint. Only the members Parchment Atlas Book uses are here;
 * this class is never packaged, so at runtime the real one from Parchment Atlas is used.
 */
public class ParchmentAtlas {
	public static KeyMapping openKey;
	public static KeyMapping minimapKey, minimapZoomInKey, minimapZoomOutKey;
}
