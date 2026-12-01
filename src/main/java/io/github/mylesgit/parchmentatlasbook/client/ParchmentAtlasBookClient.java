package io.github.mylesgit.parchmentatlasbook.client;

import io.github.mylesgit.parchmentatlasbook.ParchmentAtlasBook;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Client entrypoint. Everything that touches Parchment Atlas lives in {@link AtlasGate}, loaded only when it's installed. */
public class ParchmentAtlasBookClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BookConfig.load();
		if (!FabricLoader.getInstance().isModLoaded("parchment_atlas")) {
			ParchmentAtlasBook.LOGGER.warn("[Parchment Atlas Book] Parchment Atlas isn't installed: the Atlas item exists but has no map to open.");
			return;
		}
		AtlasGate.register();
	}
}
