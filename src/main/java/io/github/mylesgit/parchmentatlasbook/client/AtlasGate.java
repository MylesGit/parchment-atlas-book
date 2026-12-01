package io.github.mylesgit.parchmentatlasbook.client;

import io.github.mylesgit.parchmentatlas.ParchmentAtlas;
import io.github.mylesgit.parchmentatlas.gui.AtlasScreen;
import io.github.mylesgit.parchmentatlasbook.AtlasItem;
import io.github.mylesgit.parchmentatlasbook.ParchmentAtlasBook;
import io.github.mylesgit.parchmentatlasbook.PresencePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Puts Parchment Atlas's map behind the Atlas item.
 *
 * <p>Parchment Atlas opens its map in an end-of-tick handler that drains its "open" key. Key presses arrive between
 * ticks, so draining that key at the <em>start</em> of the tick, when the player has no Atlas, stops the map from
 * opening without any mixins. As a safety net, an open map is closed if the player stops carrying an Atlas.
 *
 * <p>Only loaded when Parchment Atlas is installed: this class refers to its classes directly.
 */
final class AtlasGate {
	private AtlasGate() { }

	static void register() {
		AtlasItem.openMap = AtlasGate::openFromItem;
		ClientTickEvents.START_CLIENT_TICK.register(AtlasGate::beforeTick);
		ClientTickEvents.END_CLIENT_TICK.register(AtlasGate::afterTick);
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.is(ParchmentAtlasBook.ATLAS)) {
				lines.add(Component.translatable("item.parchment_atlas_book.atlas.tooltip").withStyle(ChatFormatting.GRAY));
			}
		});
	}

	/** Swallows Parchment Atlas's open-key presses while the player has no Atlas. */
	private static void beforeTick(Minecraft client) {
		LocalPlayer player = client.player;
		KeyMapping openKey = ParchmentAtlas.openKey;
		// With a screen open, Parchment Atlas ignores the key anyway.
		if (player == null || openKey == null || client.gui.screen() != null) return;
		if (canUseMap(player)) return;
		boolean pressed = false;
		while (openKey.consumeClick()) pressed = true;
		if (pressed) player.sendOverlayMessage(Component.translatable("message.parchment_atlas_book.need_atlas"));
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
