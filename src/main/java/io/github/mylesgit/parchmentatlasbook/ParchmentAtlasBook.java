package io.github.mylesgit.parchmentatlasbook;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint (runs on both the client and the server): registers the Atlas item and the presence channel
 * that tells clients this server has the mod.
 */
public class ParchmentAtlasBook implements ModInitializer {
	public static final String MOD_ID = "parchment_atlas_book";
	public static final Logger LOGGER = LoggerFactory.getLogger("Parchment Atlas Book");

	public static final ResourceKey<Item> ATLAS_KEY = ResourceKey.create(Registries.ITEM, id("atlas"));
	public static final Item ATLAS = Registry.register(BuiltInRegistries.ITEM, ATLAS_KEY,
		new AtlasItem(new Item.Properties().stacksTo(1).setId(ATLAS_KEY)));

	/** Items that count as an atlas. Holds this mod's Atlas; data packs can add others. */
	public static final TagKey<Item> ATLASES = TagKey.create(Registries.ITEM, id("atlases"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static boolean isAtlas(ItemStack stack) {
		return !stack.isEmpty() && (stack.is(ATLAS) || stack.is(ATLASES));
	}

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(ATLAS));

		// The server never sends anything on this channel. Registering a receiver for it is enough: the channel list is
		// exchanged on join, so a client can tell whether the server has this mod (and so whether Atlases can be obtained
		// there) without any extra packets.
		PayloadTypeRegistry.serverboundPlay().register(PresencePayload.TYPE, PresencePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(PresencePayload.TYPE, (payload, context) -> { });
	}
}
