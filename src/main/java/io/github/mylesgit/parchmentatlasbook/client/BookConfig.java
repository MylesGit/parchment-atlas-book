package io.github.mylesgit.parchmentatlasbook.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.mylesgit.parchmentatlasbook.ParchmentAtlasBook;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Client settings, stored in config/parchment_atlas_book.json. */
public final class BookConfig {
	public enum Requirement {
		/** The Atlas can be anywhere in your inventory, including the offhand. */
		INVENTORY,
		/** The Atlas has to be in your main hand or offhand. */
		HAND
	}

	public Requirement requirement = Requirement.INVENTORY;
	/** Close the map if you stop carrying an Atlas while it's open (dropped, stored in a chest, lost on death). */
	public boolean closeMapWhenLost = true;
	/** Hide Parchment Atlas's minimap while you aren't carrying an Atlas. */
	public boolean hideMinimapWithoutAtlas = true;
	/** Spectators have no inventory, so let them open the map without an Atlas. */
	public boolean spectatorsBypass = true;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static BookConfig instance = new BookConfig();

	public static BookConfig get() {
		return instance;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(ParchmentAtlasBook.MOD_ID + ".json");
		BookConfig loaded = null;
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				loaded = GSON.fromJson(reader, BookConfig.class);
			} catch (Exception e) {
				ParchmentAtlasBook.LOGGER.warn("[Parchment Atlas Book] Couldn't read {}, using defaults", path, e);
			}
		}
		instance = loaded != null ? loaded : new BookConfig();
		// An unknown value in the file (a typo) reads as null; fall back instead of crashing later.
		if (instance.requirement == null) instance.requirement = Requirement.INVENTORY;
		// Write the file back so new options appear in it with their defaults.
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			ParchmentAtlasBook.LOGGER.warn("[Parchment Atlas Book] Couldn't write {}", path, e);
		}
	}
}
