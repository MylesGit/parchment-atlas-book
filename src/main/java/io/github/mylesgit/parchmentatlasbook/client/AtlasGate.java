package io.github.mylesgit.parchmentatlasbook.client;

import io.github.mylesgit.parchmentatlas.ParchmentAtlas;
import io.github.mylesgit.parchmentatlas.gui.AtlasScreen;
import io.github.mylesgit.parchmentatlasbook.AtlasItem;
import io.github.mylesgit.parchmentatlasbook.ParchmentAtlasBook;
import io.github.mylesgit.parchmentatlasbook.PresencePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Puts Parchment Atlas's map behind the Atlas item.
 *
 * <p>Parchment Atlas opens its map in an end-of-tick handler that drains its "open" key. Key presses arrive between
 * ticks, so draining that key at the <em>start</em> of the tick, when the player has no Atlas, stops the map from
 * opening without any mixins. As a safety net, an open map is closed if the player stops carrying an Atlas.
 *
 * <p>Parchment Atlas's minimap is a Fabric HUD element, so it's wrapped to draw only while the player has an Atlas,
 * and its show/hide and zoom keys are swallowed the same way as the open key.
 *
 * <p>Only loaded when Parchment Atlas is installed: this class refers to its classes directly.
 */
final class AtlasGate {
	/** The id Parchment Atlas registers its minimap HUD element under. */
	private static final Identifier MINIMAP = Identifier.fromNamespaceAndPath("parchment_atlas", "minimap");

	/** Parchment Atlas's minimap keys, or null if this version of Parchment Atlas has no minimap. */
	private static KeyMapping minimapKey, minimapZoomInKey, minimapZoomOutKey;

	private AtlasGate() { }

	static void register() {
		AtlasItem.openMap = AtlasGate::openFromItem;
		ClientTickEvents.START_CLIENT_TICK.register(AtlasGate::beforeTick);
		ClientTickEvents.END_CLIENT_TICK.register(AtlasGate::afterTick);
		// By the time the client has started every mod's client entrypoint has run, so Parchment Atlas's minimap and
		// keys exist whichever order the two mods loaded in. The HUD reads its element list every frame, so wrapping
		// the minimap here still takes effect.
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> gateMinimap());
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.is(ParchmentAtlasBook.ATLAS)) {
				lines.add(Component.translatable("item.parchment_atlas_book.atlas.tooltip").withStyle(ChatFormatting.GRAY));
			}
		});
	}

	/** Draws Parchment Atlas's minimap only while the player can use the map. */
	private static void gateMinimap() {
		try {
			minimapKey = ParchmentAtlas.minimapKey;
			minimapZoomInKey = ParchmentAtlas.minimapZoomInKey;
			minimapZoomOutKey = ParchmentAtlas.minimapZoomOutKey;
		} catch (NoSuchFieldError e) {
			// An older Parchment Atlas from before the minimap.
			return;
		}
		try {
			HudElementRegistry.replaceElement(MINIMAP, minimap -> (graphics, delta) -> {
				LocalPlayer player = Minecraft.getInstance().player;
				if (player == null || !BookConfig.get().hideMinimapWithoutAtlas || canUseMap(player)) {
					minimap.extractRenderState(graphics, delta);
				}
			});
		} catch (IllegalArgumentException e) {
			ParchmentAtlasBook.LOGGER.warn("[Parchment Atlas Book] Couldn't find Parchment Atlas's minimap, so it isn't locked behind the Atlas.");
		}
	}

	/** Swallows Parchment Atlas's open-key presses while the player has no Atlas. */
	private static void beforeTick(Minecraft client) {
		LocalPlayer player = client.player;
		KeyMapping openKey = ParchmentAtlas.openKey;
		// With a screen open, Parchment Atlas ignores the key anyway.
		if (player == null || openKey == null || client.gui.screen() != null) return;
		if (canUseMap(player)) return;
		boolean pressed = drain(openKey);
		if (BookConfig.get().hideMinimapWithoutAtlas) {
			// Turning the minimap on or zooming it would change a setting you can't see the effect of.
			pressed |= drain(minimapKey);
			drain(minimapZoomInKey);
			drain(minimapZoomOutKey);
		}
		if (pressed) player.sendOverlayMessage(Component.translatable("message.parchment_atlas_book.need_atlas"));
	}

	/** Swallows a key's queued presses; true if there were any. */
	private static boolean drain(KeyMapping key) {
		if (key == null) return false;
		boolean pressed = false;
		while (key.consumeClick()) pressed = true;
		return pressed;
	}

	/** Closes the map if the player is no longer carrying an Atlas (or it was opened some other way). */
	private static void afterTick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || !BookConfig.get().closeMapWhenLost) return;
		if (client.gui.screen() instanceof AtlasScreen && !canUseMap(player)) {
			client.gui.setScreen(null);
			player.sendOverlayMessage(Component.translatable("message.parchment_atlas_book.lost_atlas"));
		}
	}

	/** Right-clicking an Atlas. */
	private static void openFromItem() {
		Minecraft client = Minecraft.getInstance();
		if (client.level != null && client.player != null && client.gui.screen() == null) {
			client.gui.setScreen(new AtlasScreen());
		}
	}

	static boolean canUseMap(LocalPlayer player) {
		// On a server without this mod there's no way to get an Atlas, so don't lock the map there.
		if (!ClientPlayNetworking.canSend(PresencePayload.TYPE)) return true;
		BookConfig config = BookConfig.get();
		if (config.spectatorsBypass && player.isSpectator()) return true;
		if (ParchmentAtlasBook.isAtlas(player.getMainHandItem()) || ParchmentAtlasBook.isAtlas(player.getOffhandItem())) return true;
		if (config.requirement == BookConfig.Requirement.HAND) return false;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (ParchmentAtlasBook.isAtlas(inventory.getItem(i))) return true;
		}
		return false;
	}
}
